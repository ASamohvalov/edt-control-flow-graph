# Структура графа потока управления

Граф строится для одного метода BSL (процедуры или функции) и описывает все пути исполнения
от входа в метод до выхода из него. Модель лежит в пакете `com.e1e.controlflowgraph.model`.

## 1. Основа

`ControlFlowGraph` наследует `org.jgrapht.graph.DirectedPseudograph<CfgVertex, CfgEdge>`:

- граф ориентированный;
- псевдограф: разрешены кратные рёбра между одной парой вершин и петли (self-loop) —
  петля нужна, например, для цикла с пустым телом;
- граф без весов.

Дополнительно хранятся две служебные вершины — `getEntry()` и `getExit()`.

## 2. Вершины

Вершина — это `CfgVertex`: тип (`CfgVertexType`) и необязательный элемент AST (`Optional<EObject>`).

| Тип (`CfgVertexType`) | Элемент AST | Назначение |
|---|---|---|
| `ENTRY` | нет | единственная точка входа в метод |
| `EXIT` | нет | единственная точка выхода из метода |
| `AST_ELEMENT` | да | конкретный оператор или часть конструкции |

### Какие элементы модели становятся вершинами

| Элемент модели | Кто создаёт | Что означает вершина |
|---|---|---|
| `SimpleStatement` (присваивание, вызов процедуры) | `ElementProcessorImpl` (процессор по умолчанию) | обычный оператор |
| `DeclareStatement` (`Var A;`) | `ElementProcessorImpl` | объявление переменной; попадает в граф намеренно — нужно для анализа переменных |
| `Conditional` (ветка `If` / `ElsIf`) | `AbstractConditionalProcessor` | условие ветки: из неё расходятся `TRUE_BRANCH` и `FALSE_BRANCH` |
| `PreprocessorIfConditional` (ветка `#If` / `#ElsIf` / `#Else`) | `AbstractConditionalProcessor` | условие директивы препроцессора |
| `LoopStatement` (`While` / `For` / `For Each`) | `AbstractLoopStatementProcessor` | заголовок цикла: `TRUE_BRANCH` — тело, `FALSE_BRANCH` — выход, `JUMP` — возврат из тела и `Continue` |
| `TryExceptStatement` | `TryExceptStatementProcessor` | начало блока `Try` |
| `ReturnStatement` | `AbstractJumpStatementProcessor` | `Return` |
| `RaiseStatement` | `RaiseStatementProcessor` | `Raise` (`ВызватьИсключение`) |
| `BreakStatement` | `BreakStatementProcessor` | `Break` |
| `ContinueStatement` | `ContinueStatementProcessor` | `Continue` |

Вершин **не** создают:

| Элемент модели | Поведение |
|---|---|
| `RegionPreprocessor` (`#Region`, `#Insert`, `#Delete`) | прозрачный контейнер: содержимое обрабатывается как обычный блок, сама директива в граф не попадает |
| `#Delete`-регион | пропускается целиком вместе с содержимым |
| `EmptyStatement` | пропускается |
| выражения, условия как выражения, литералы | вершин нет — выражения не являются точками потока |

## 3. Рёбра

Ребро — `CfgEdge`, наследник `org.jgrapht.graph.DefaultEdge`, с типом `CfgEdgeType`.

| Тип | Откуда → куда | Смысл |
|---|---|---|
| `DIRECT` | любой оператор → следующий за ним | обычное последовательное исполнение |
| `TRUE_BRANCH` | вершина условия или заголовок цикла → первый оператор ветки/тела | истинная ветка |
| `FALSE_BRANCH` | вершина условия → первая часть следующего `ElsIf` или `Else`/оператор после `EndIf`; заголовок цикла → оператор после цикла | ложная ветка |
| `JUMP` | `Break` → оператор после цикла; `Continue` → заголовок цикла; последний оператор тела цикла → заголовок цикла; `Return` → `EXIT`; `Raise` без обработчика → `EXIT` | безусловный переход |
| `EXCEPTION` | вершина, которая может выбросить исключение → первый оператор `Except` | передача управления в обработчик |

Тип ребра — это **причина** перехода, а не «истинность». Поэтому у `Break` и `Continue` один
и тот же тип `JUMP`: чтобы различить их, смотрите на тип вершины-источника.

## 4. Инварианты

- **Один элемент AST — не более одной вершины.** `addVertex` бросает
  `IllegalArgumentException("Vertex for this EObject already exists")`, если вершина для этого
  `EObject` уже есть. Индекс — `IdentityHashMap`, то есть элементы сравниваются по `==`,
  а не через `equals`.
- **Пустые вершины не индексируются**: `ENTRY` и `EXIT` не привязаны к элементам, поэтому
  `getVertex` для них ничего не вернёт.
- `removeVertex` снимает запись из индекса, после чего тот же элемент можно добавить снова.
- Кратные рёбра и петли — легальны, это не ошибка построения.
- Из `ENTRY` нет входящих рёбер, из `EXIT` — исходящих (по построению, см. `BUILD_STRUCTURE.md`).

## 5. API графа

| Метод | Назначение |
|---|---|
| `addVertex(CfgVertex)` | добавить готовую вершину; проверяет уникальность элемента |
| `addElementVertex(EObject)` / `addElementVertex(EObject, CfgVertexType)` | создать вершину для элемента (по умолчанию `AST_ELEMENT`) |
| `addEmptyElementVertex(CfgVertexType)` | создать вершину без элемента (`ENTRY`/`EXIT`) |
| `addEdge(src, dst)` / `addEdge(src, dst, CfgEdgeType)` | добавить ребро, по умолчанию `DIRECT` |
| `getVertex(EObject)` → `Optional<CfgVertex>` | найти вершину по элементу AST |
| `getEntry()` / `setEntry(CfgVertex)` | вершина входа |
| `getExit()` / `setExit(CfgVertex)` | вершина выхода |

Плюс всё, что даёт JGraphT: `vertexSet()`, `edgeSet()`, `incomingEdgesOf(v)`, `outgoingEdgesOf(v)`,
`getEdgeSource(e)`, `getEdgeTarget(e)`.

## 6. Как это выглядит на практике

### Ветвление

```bsl
If A Then
    B = 1;
Else
    B = 2;
EndIf;
C = 3;
```

```
ENTRY --DIRECT--> If(A) --TRUE_BRANCH--> B = 1 --DIRECT--> C = 3 --DIRECT--> EXIT
                    \--FALSE_BRANCH--> B = 2 --DIRECT--> /
```

Отдельной вершины для `EndIf` нет: обе ветки сходятся сразу на следующем операторе.

### Цикл

```bsl
While A Do
    B = 1;
EndDo;
C = 2;
```

```
ENTRY --DIRECT--> While(A) --TRUE_BRANCH--> B = 1 --JUMP--> While(A)
                     \--FALSE_BRANCH--> C = 2 --DIRECT--> EXIT
```

### Цикл с Break и Continue

```bsl
While A Do
    If B Then
        Break;
    EndIf;
    Continue;
EndDo;
C = 1;
```

```
While(A) --TRUE_BRANCH--> If(B) --TRUE_BRANCH--> Break --JUMP--> C = 1
                              \--FALSE_BRANCH--> Continue --JUMP--> While(A)
While(A) --FALSE_BRANCH--> C = 1 --DIRECT--> EXIT
```

Обратите внимание: после `Break` и `Continue` поток «умирает» (frontier очищается), поэтому
рёбер «в следующий оператор» от них нет — только целевые `JUMP`.

### Обработка исключений

```bsl
Try
    A = 1;
Except
    A = 2;
EndTry;
B = 3;
```

```
ENTRY --DIRECT--> TryExcept --DIRECT--> A = 1 --DIRECT-----> B = 3 --DIRECT--> EXIT
                                            \--EXCEPTION--> A = 2 --DIRECT--> /
```

`A = 1` может выбросить исключение, поэтому из неё есть `EXCEPTION`-ребро в первый оператор
`Except`; нормальный путь идёт мимо обработчика. `TryExcept`-вершина сама исключений не даёт.

## 7. Чего в графе нет

- Вершин для выражений и подвыражений.
- Отдельного типа ребра для `Return` / `Raise`: и то и другое — `JUMP` в `EXIT`.
- Поддержки `Goto` (`Перейти`) — сознательно не реализована.
- Информации о вызовах: граф не межпроцедурный, вызов процедуры — обычный `SimpleStatement`.
- Асинхронности: `Await`/`Ждать` не меняет структуру потока.
