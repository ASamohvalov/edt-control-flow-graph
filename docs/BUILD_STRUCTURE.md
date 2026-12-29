# Полный цикл построения графа потока управления

Документ описывает, что происходит от вызова `ControlFlowGraphBuilder.build(...)` до готового
графа: какие компоненты участвуют, в каком порядке, и как каждый процессор влияет на поток.
Структуру самого графа см. в `GRAPH_STRUCTURE.md`.

## 0. Карта компонентов

```
ControlFlowGraphBuilder            точка входа
   └── CfgBuildContext             состояние сборки (frontier, циклы, выходы, исключения)
         ├── CfgBuildFlowFrontier  «где сейчас поток»: текущие вершины + отложенные рёбра
         ├── CfgBuildLoopContext   стек циклов: заголовок (для Continue) и Break-источники
         ├── CfgBuildExitJumps     вершины, которым нужен JUMP в EXIT
         └── CfgBuildExceptionContext  стек обработчиков исключений
   └── ICfgBlockProcessor          обход коллекции элементов
         └── BlockCollector        «что считать элементами блока»
         └── ICfgElementProcessorRegistry  выбор процессора по типу элемента
               └── ICfgElementProcessor    процессоры конкретных конструкций
```

Пакеты: `com.e1e.controlflowgraph.build` (интерфейсы и builder),
`build.impl` (блок-процессор и реестр), `build.impl.processor` (процессоры),
`build.context` (контексты), `internal` (коллектор, Guice-модуль), `model` (граф).

## 1. Точка входа: `ControlFlowGraphBuilder.build(Method)`

```java
ControlFlowGraph graph = new ControlFlowGraph();
CfgBuildContext context = new CfgBuildContext(graph);

CfgVertex entry = context.addEmptyVertex(CfgVertexType.ENTRY);

blockProcessor.process(method, context);

CfgVertex exit = context.addEmptyVertex(CfgVertexType.EXIT);
context.getExitJumps().flushTo(exit, graph);

graph.setEntry(entry);
graph.setExit(exit);
```

Ключевые моменты:

- `ENTRY` создаётся **до** обработки тела и сразу становится текущей вершиной потока — все
  первые операторы метода подключаются к ней.
- `EXIT` создаётся **после** тела: к этому моменту поток уже прошёл все операторы, и `EXIT`
  подключается к последним «живым» вершинам обычными `DIRECT`-рёбрами.
- `flushTo(exit)` добивает отложенные `JUMP`-рёбра от `Return` и `Raise`, которые были
  зарегистрированы в процессе обхода (на тот момент `EXIT` ещё не существовал).
- Граф всегда содержит ровно одну `ENTRY` и одну `EXIT`, даже если тело пустое.

## 2. `CfgBuildContext` — состояние сборки

Композиция из четырёх частей плюс ссылка на граф:

| Часть | Что хранит |
|---|---|
| `CfgBuildFlowFrontier` | текущие вершины потока и отложенные рёбра |
| `CfgBuildLoopContext` | стек кадров циклов: вершина-заголовок и список `Break`-вершин |
| `CfgBuildExitJumps` | вершины, которым в конце нужен `JUMP` в `EXIT` |
| `CfgBuildExceptionContext` | стек списков «источников исключений» (по одному на `Try`) |

Методы:

- `addVertex(element)` / `addVertex(element, type)` — создать вершину, подключить её к текущим
  вершинам `DIRECT`-ребром, сделать текущей и зарегистрировать в контексте исключений
  (если элемент может бросить).
- `addEmptyVertex(type)` — то же для пустой вершины, но без регистрации в исключениях.
- `fork()` — создать **новый** контекст: новый `frontier`, но **общие** `loopContext`,
  `exitJumps` и `exceptionContext`.

`fork()` — это способ развести поток на две ветки: каждая ветка получает свой frontier,
но циклы, выходы и обработчики остаются общими, потому что они относятся ко всему методу,
а не к ветке.

## 3. `CfgBuildFlowFrontier` — сердце сборки

Хранит два поля: `currentVertices` (набор вершин, «в которых сейчас находится поток»)
и `pendingEdges` (рёбра, у которых пока нет цели).

| Метод | Поведение |
|---|---|
| `linkToCurrent(vertex)` | из **всех** текущих вершин провести `DIRECT` в `vertex`; сделать `vertex` единственной текущей; выпустить отложенные рёбра в `vertex` |
| `addPendingEdge(source, type)` | отложить ребро «к следующей вершине» |
| `connectTo(target, type)` | из всех текущих вершин провести рёбра заданного типа в `target`, выпустить отложенные рёбра в `target`, очистить поток |
| `mergeFrom(other)` | добавить текущие вершины и отложенные рёбра другого frontier-а |
| `clearFlow()` | очистить и вершины, и отложенные рёбра (поток «умер») |

Два механизма, которые нужно держать в голове:

1. **Текущих вершин может быть несколько.** После ветвления в frontier лежит набор вершин
   (концы всех веток), и следующий оператор подключается ко всем сразу — так строится слияние.
2. **Отложенное ребро** нужно там, где цель ещё неизвестна: например, `If` знает, что
   из условия идёт `FALSE_BRANCH`, но не знает, какой оператор окажется первым на ложном пути.
   Он кладёт pending-ребро, а `linkToCurrent` следующей вершины его выпускает — с сохранением
   типа.

`clearFlow()` — это «после этой точки поток не продолжается»: так обрабатываются
`Return`, `Break`, `Continue`, `Raise`.

## 4. `BlockCollector` — что считать элементами блока

```java
collect(Block)               // объявления + операторы
collect(List<EObject>)       // произвольный список
collectItem(PreprocessorItem) // содержимое директивы препроцессора
```

Правила:

- `collect(Block)` = `getDeclareStatements()` + `getStatements()`, в этом порядке.
- Для `Preprocessor` в списке коллектор добавляет **саму директиву**, а сразу за ней —
  элементы её `getItemAfter()` (операторы, идущие после конструкции в том же блоке).
  Благодаря этому процессору директивы не нужно самому разворачивать «хвост» блока.
- `collectItem(item)` разворачивает `PreprocessorItemDeclareStatement` (объявления)
  и `PreprocessorItemStatements` (операторы). `null` → пустой список.
- `EmptyStatement` не отфильтровывается здесь — это делает блок-процессор.

Практическое правило для новых процессоров: элементы тела берите через `BlockCollector`,
а не через `getStatements()` напрямую — иначе операторы, лежащие в `item`/`itemAfter`
директив препроцессора, выпадут из графа.

## 5. `CfgBlockProcessorImpl` — обход

```java
process(Method method, context)  ->  process(blockCollector.collect(method), context)

process(Collection<EObject> elements, context):
    for element in elements:
        if element instanceof EmptyStatement: continue
        registry.getProcessor(element).process(element, context)
```

То есть блок-процессор — это просто «пройти по элементам по порядку и отдать каждый
подходящему процессору». Никакой своей логики потока у него нет.

## 6. `ElementProcessorRegistryImpl` — выбор процессора

Реестр — `Map<Class, ICfgElementProcessor>`, заполняемый в конструкторе:

| Класс элемента | Процессор |
|---|---|
| `IfStatement` | `IfStatementProcessor` |
| `IfPreprocessor` | `IfPreprocessorProcessor` |
| `TryExceptStatement` | `TryExceptStatementProcessor` |
| `WhileStatement` / `ForStatement` / `ForEachStatement` | `*StatementProcessor` (наследники `AbstractLoopStatementProcessor`) |
| `BreakStatement` | `BreakStatementProcessor` |
| `ContinueStatement` | `ContinueStatementProcessor` |
| `ReturnStatement` | `ReturnStatementProcessor` |
| `RaiseStatement` | `RaiseStatementProcessor` |
| `RegionPreprocessor` | `RegionPreprocessorProcessor` |
| всё остальное | `ElementProcessorImpl` (по умолчанию) |

`getProcessor(element)` выбирает **самый конкретный** зарегистрированный класс, который
является предком класса элемента (`isAssignableFrom`). Поэтому регистрация на базовом типе
не перекрывает регистрацию на наследнике: `IfPreprocessor` и `RegionPreprocessor` всегда
выигрывают у общего `Preprocessor`.

`ElementProcessorImpl` — процессор по умолчанию: просто `context.addVertex(element)`.
Им обрабатываются простые операторы, объявления переменных, а также любой элемент,
для которого нет специализированного процессора.

## 7. Процессоры: что каждый делает с потоком

### 7.1. `ElementProcessorImpl` (по умолчанию)

Одна вершина, подключённая `DIRECT` к текущим. Ничего больше.

### 7.2. `AbstractConditionalProcessor` (`IfStatementProcessor`, `IfPreprocessorProcessor`)

Шаблонный метод `final process`:

1. `skipElement(element)` → если `true`, выйти (для `IfPreprocessorExpression` — не обрабатываем).
2. `exitContext = context.fork()` — контекст-«приёмник» для слияния всех веток.
3. Для каждой части (`getParts`: `If`-часть, затем все `ElsIf` в порядке исходника):
   - `conditionalVertex = falsePath.addVertex(part)` — вершина условия;
   - `truePath = fork()`; pending `TRUE_BRANCH` от `conditionalVertex`; обработка тела части
     (`getPartElements`); `exitContext.mergeFrom(truePath)`;
   - `falsePath = fork()`; pending `FALSE_BRANCH` от `conditionalVertex`.
4. `Else`: если `getElseElements` не пуст — обработать их в последнем `falsePath`.
5. `exitContext.mergeFrom(falsePath)`; `context.clearFlow()`; `context.mergeFrom(exitContext)`.

Итог: вершина на каждую ветку-условие, `TRUE_BRANCH` в тело, `FALSE_BRANCH` в следующую часть
или в оператор после `EndIf`, слияние всех веток в одном frontier-е.

### 7.3. `AbstractLoopStatementProcessor` (`While`, `For`, `For Each`)

1. `loopVertex = context.addVertex(loopStatement)` — заголовок цикла.
2. `truePath = context.fork()`; `loopContext.enter(loopVertex)` — заголовок нужен `Continue`.
3. pending `TRUE_BRANCH` от `loopVertex`; обработка тела.
4. `truePath.connectTo(loopVertex, JUMP)` — обратное ребро из конца тела в заголовок.
   Если поток в теле «умер» (`Break`/`Return`/`Continue`), рёбер не будет.
5. `breakSources = loopContext.exit()`.
6. В исходном контексте: `clearFlow()`, pending `FALSE_BRANCH` от `loopVertex` (выход из цикла)
   и `JUMP` от каждой `Break`-вершины.

Итог: заголовок — единственная вершина цикла; `FALSE_BRANCH` и `JUMP` от `Break` сходятся
на первом операторе после цикла.

### 7.4. `TryExceptStatementProcessor`

1. `context.addVertex(tryExceptStatement)` — вершина начала `Try` (исключений сама не даёт).
2. `exceptionContext.begin()`; обработка тела `Try` в текущем контексте;
   `trySources = exceptionContext.end()` — все вершины тела, которые могли бросить.
3. `normalPath = fork()` + `mergeFrom(context.frontier)` — нормальный выход из `Try`.
4. `exceptPath = fork()`; `exceptionContext.flushTo(exceptPath.frontier, trySources)` —
   pending `EXCEPTION`-рёбра из всех источников; обработка тела `Except`.
5. `context.clearFlow()`; `mergeFrom(normalPath)`; `mergeFrom(exceptPath)`.

Итог: два пути исполнения, сходящихся после `EndTry`; обработчик входит через `EXCEPTION`.

### 7.5. `AbstractJumpStatementProcessor` (`ReturnStatementProcessor`)

`processJumpToExit`: вершина + `exitJumps.addPendingEdge(vertex)` + `clearFlow()`.
Ребро `JUMP` в `EXIT` появится только в конце сборки, когда `EXIT` будет создан.

### 7.6. `RaiseStatementProcessor`

- есть обработчик (`exceptionContext.hasHandler()`) → вершина + `clearFlow()`;
  `EXCEPTION`-ребро в обработчик будет выпущено через `exceptionContext` (вершина
  регистрируется в `addVertex` автоматически, так как `RaiseStatement` «может бросить»);
- обработчика нет → `processJumpToExit` (`JUMP` в `EXIT`).

### 7.7. `BreakStatementProcessor` / `ContinueStatementProcessor`

- `Break`: вершина + `loopContext.addBreakSource(vertex)` + `clearFlow()`.
  Цель (`JUMP`) подставит процессор цикла при выходе из него.
- `Continue`: вершина + `JUMP` в `loopContext.getContinueTarget()` (заголовок ближайшего цикла)
  + `clearFlow()`.

### 7.8. `RegionPreprocessorProcessor`

- обрабатывает только `RegionPreprocessorStatement` / `RegionPreprocessorDeclareStatement`;
- `#Delete`-регион пропускается целиком (определяется по первой грамматической директиве:
  `BEGIN_DELETE`, скрытые листья пропускаются);
- остальные регионы (`#Region`, `#Insert`) — прозрачны: рекурсивно обрабатывается `getItem()`,
  вершины для самой директивы нет.

### 7.9. `CfgBuildExceptionContext.canThrow`

Определяет, из каких вершин может уходить `EXCEPTION`:

- `Conditional` — может;
- `Statement`, кроме `Break`, `Continue`, `TryExceptStatement`, `IfPreprocessorStatement`
  и `Return` без выражения, — может;
- объявления (`DeclareStatement`) и пустые вершины — не могут.

Регистрация происходит в `CfgBuildContext.addVertex`, то есть автоматически для всех вершин,
созданных обычным путём.

## 8. Трасса построения

```bsl
If A Then
    Return;
EndIf;
B = 1;
```

| Шаг | Действие | Поток (current) | Рёбра |
|---|---|---|---|
| 1 | `ENTRY` | `{ENTRY}` | — |
| 2 | `IfStatementProcessor`: `fork` для выхода | `{ENTRY}` | — |
| 3 | вершина `If(A)` | `{If}` | `ENTRY →DIRECT→ If` |
| 4 | тело: `Return` | `{}` | `If →TRUE_BRANCH→ Return`; `Return` в `exitJumps` |
| 5 | `fork` ложного пути: pending `FALSE_BRANCH` | `{}` + pending | — |
| 6 | слияние веток обратно в контекст | `{}` + pending `FALSE_BRANCH` | — |
| 7 | `B = 1` | `{B=1}` | `If →FALSE_BRANCH→ B=1` (выпуск pending) |
| 8 | `EXIT` | `{EXIT}` | `B=1 →DIRECT→ EXIT` |
| 9 | `flushTo(EXIT)` | — | `Return →JUMP→ EXIT` |

## 9. Как добавить новый процессор

1. Класс в `com.e1e.controlflowgraph.build.impl.processor`, аннотация `@Singleton`,
   реализация `ICfgElementProcessor<X>`.
2. Для рекурсивной обработки тела инжектить `Provider<ICfgBlockProcessor>` (а не
   `ICfgBlockProcessor` напрямую) — иначе получится циклическая зависимость Guice.
3. Элементы тела брать через `BlockCollector.collect(...)` / `collectItem(...)`.
4. Если конструкция не должна быть узлом графа — не создавать для неё вершину
   (см. `RegionPreprocessorProcessor`).
5. Зарегистрировать: добавить параметр в конструктор `ElementProcessorRegistryImpl`
   и строку `set(X.class, processor)`.
6. Тест: `tests/.../build/processor/XxxProcessorTest` на базе `AbstractCfgBuildTest`
   (`loadProcedureCode(...)`, `getCommonMethod().get()`, `controlFlowGraphBuilder.build(method)`,
   проверки `assertEdge` / `assertNoEdge` с типом ребра).
7. Отдельно проверить, что вершина не создаётся дважды: `ControlFlowGraph.addVertex`
   бросает исключение на дубликат элемента.

## 10. Известные ограничения

- `#Region`, `#Insert` и `#Delete` различаются только по грамматике: модель отдаёт их одним
  типом `RegionPreprocessor`, поэтому проверяется первая директива узла.
- Элемент, для которого нет специализированного процессора, попадает в `ElementProcessorImpl`
  и становится вершиной, а его содержимое в граф не попадает. Внутри метода таких
  элементов сейчас нет: все директивы покрыты `IfPreprocessor` и `RegionPreprocessor`.
- Граф строится по одному методу: вызовы не разворачиваются, межпроцедурного анализа нет.
