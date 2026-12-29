package com.e1e.controlflowgraph.itests.internal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.List;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.emf.ecore.EObject;
import org.junit.Test;

import com._1c.g5.v8.dt.bsl.model.DeclareStatement;
import com._1c.g5.v8.dt.bsl.model.EmptyStatement;
import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.Preprocessor;
import com._1c.g5.v8.dt.bsl.model.PreprocessorItemDeclareStatement;
import com._1c.g5.v8.dt.bsl.model.PreprocessorItemStatements;
import com._1c.g5.v8.dt.bsl.model.RegionPreprocessor;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com.e1e.controlflowgraph.internal.BlockCollector;
import com.e1e.controlflowgraph.internal.CfgModule;
import com.google.inject.Guice;
import com.google.inject.Injector;

/**
 * The test for {@link BlockCollector}
 * 
 * @author Artem Samohvalov
 */
public class BlockCollectorTest
    extends AbstractSingleModuleTestBase
{
    private final BlockCollector blockCollector;

    public BlockCollectorTest()
    {
        super();

        Injector injector = Guice.createInjector(new CfgModule());
        blockCollector = injector.getInstance(BlockCollector.class);
    }

    @Test
    public void testPreprocessorBetweenStatements() throws CoreException, IOException
    {
        Method block = load("""
            A = 1;
            #If Server Then
                B = 1;
            #EndIf
            C = 1;
            """);

        assertNames(blockCollector.collect(block), "SimpleStatement", "IfPreprocessorStatement", "SimpleStatement");
    }

    @Test
    public void testPreprocessorAtBlockStart() throws CoreException, IOException
    {
        Method block = load("""
            #If Server Then
                B = 1;
            #EndIf
            C = 1;
            """);

        assertNames(blockCollector.collect(block), "IfPreprocessorDeclareStatement", "SimpleStatement");
    }

    @Test
    public void testPreprocessorWithElse() throws CoreException, IOException
    {
        Method block = load("""
            #If Server Then
                A = 1;
            #Else
                B = 1;
            #EndIf
            """);

        assertNames(blockCollector.collect(block), "IfPreprocessorDeclareStatement");
    }

    @Test
    public void testStatementsInsidePreprocessorNotCollected() throws CoreException, IOException
    {
        Method block = load("""
            A = 1;
            #If Server Then
                B = 1;
            #EndIf
            C = 1;
            """);

        List<EObject> collected = blockCollector.collect(block);

        assertEquals(3, collected.size());
        assertSame("Statement before preprocessor", block.allStatements().get(0), collected.get(0));
        assertSame("Statement after preprocessor", block.allStatements().get(2), collected.get(2));
    }

    @Test
    public void testNestedPreprocessorFirstLevelOnly() throws CoreException, IOException
    {
        Method block = load("""
            #If Server Then
                #If Client Then
                    A = 1;
                #EndIf
            #EndIf
            """);

        List<EObject> collected = blockCollector.collect(block);

        assertEquals("Only the outer preprocessor should be collected", 1, collected.size());
    }

    @Test
    public void testPreprocessorNotDuplicated() throws CoreException, IOException
    {
        Method block = load("""
            A = 1;
            #If Server Then
                B = 1;
            #EndIf
            C = 1;
            """);

        List<EObject> collected = blockCollector.collect(block);

        for (EObject element : collected)
        {
            assertEquals("Element was added more than once: " + element, 1, count(collected, element));
        }
    }

    @Test
    public void testRegionStatementsCollected() throws CoreException, IOException
    {
        Method block = load("""
            #Region Test
            A = 1;
            #EndRegion
            """);

        List<EObject> collected = blockCollector.collect(block);

        assertFalse("Model did not return the region statement", block.getDeclareStatements().isEmpty());
        assertTrue("Region statement is missing", collected.contains(block.getDeclareStatements().get(0)));
    }

    @Test
    public void testEmptyBlock() throws CoreException, IOException
    {
        Method block = load("");

        assertTrue(meaningful(blockCollector.collect(block)).isEmpty());
    }

    @Test
    public void testSingleStatement() throws CoreException, IOException
    {
        Method block = load("""
            A = 1;
            """);

        assertNames(blockCollector.collect(block), "SimpleStatement");
    }

    @Test
    public void testThreeStatements() throws CoreException, IOException
    {
        Method block = load("""
            A = 1;
            A = 2;
            A = 3;
            """);

        assertNames(blockCollector.collect(block), "SimpleStatement", "SimpleStatement", "SimpleStatement");
    }

    @Test
    public void testStatementsOrderPreserved() throws CoreException, IOException
    {
        Method block = load("""
            A = 1;
            A = 2;
            A = 3;
            """);

        List<EObject> collected = meaningful(blockCollector.collect(block));
        List<Statement> statements = block.getStatements();

        assertEquals(3, collected.size());
        for (int i = 0; i < statements.size(); i++)
        {
            assertSame("Order violated at index " + i, statements.get(i), collected.get(i));
        }
    }

    @Test
    public void testIfStatementCollected() throws CoreException, IOException
    {
        Method block = load("""
            If A = 1 Then
                A = 2;
            Else
                A = 3;
            EndIf;
            """);

        assertNames(blockCollector.collect(block), "IfStatement");
    }

    @Test
    public void testWhileStatementCollected() throws CoreException, IOException
    {
        Method block = load("""
            While True Do
                A = 1;
                A = 2;
            EndDo;
            """);

        assertNames(blockCollector.collect(block), "WhileStatement");
    }

    @Test
    public void testForStatementCollected() throws CoreException, IOException
    {
        Method block = load("""
            For Counter = 1 To 10 Do
                A = 1;
            EndDo;
            """);

        assertNames(blockCollector.collect(block), "ForToStatement");
    }

    @Test
    public void testForEachStatementCollected() throws CoreException, IOException
    {
        Method block = load("""
            For Each Item In Array Do
                A = 1;
            EndDo;
            """);

        assertNames(blockCollector.collect(block), "ForEachStatement");
    }

    @Test
    public void testTryExceptStatementCollected() throws CoreException, IOException
    {
        Method block = load("""
            Try
                A = 1;
            Except
                A = 2;
            EndTry;
            """);

        assertNames(blockCollector.collect(block), "TryExceptStatement");
    }

    @Test
    public void testReturnStatementCollected() throws CoreException, IOException
    {
        Method block = load("""
            Return;
            """);

        assertNames(blockCollector.collect(block), "ReturnStatement");
    }

    @Test
    public void testBreakContinueInLoopNotCollected() throws CoreException, IOException
    {
        Method block = load("""
            While True Do
                Break;
                Continue;
            EndDo;
            """);

        assertNames(blockCollector.collect(block), "WhileStatement");
    }

    @Test
    public void testSingleDeclaration() throws CoreException, IOException
    {
        Method block = load("""
            Var A;
            """);

        List<EObject> collected = meaningful(blockCollector.collect(block));

        assertEquals(1, block.getDeclareStatements().size());
        assertEquals(1, collected.size());
        assertSame(block.getDeclareStatements().get(0), collected.get(0));
    }

    @Test
    public void testMultipleVariablesInOneDeclaration() throws CoreException, IOException
    {
        Method block = load("""
            Var A, B, C;
            """);

        List<EObject> collected = meaningful(blockCollector.collect(block));

        assertEquals("Var A, B, C should produce a single declaration", 1, block.getDeclareStatements().size());
        assertEquals(1, collected.size());
        assertSame(block.getDeclareStatements().get(0), collected.get(0));
    }

    @Test
    public void testSeveralDeclarations() throws CoreException, IOException
    {
        Method block = load("""
            Var A;
            Var B;
            """);

        List<EObject> collected = meaningful(blockCollector.collect(block));
        List<DeclareStatement> declarations = block.getDeclareStatements();

        assertEquals(2, collected.size());
        assertSame(declarations.get(0), collected.get(0));
        assertSame(declarations.get(1), collected.get(1));
    }

    @Test
    public void testDeclarationGoesBeforeStatements() throws CoreException, IOException
    {
        Method block = load("""
            Var A;
            B = 1;
            """);

        List<EObject> collected = meaningful(blockCollector.collect(block));

        assertEquals(2, collected.size());
        assertSame(block.getDeclareStatements().get(0), collected.get(0));
        assertSame(block.getStatements().get(0), collected.get(1));
    }

    @Test
    public void testSizeMatchesModelWithoutPreprocessors() throws CoreException, IOException
    {
        Method block = load("""
            Var A;
            A = 1;
            If A = 2 Then
                A = 3;
            EndIf;
            """);

        List<EObject> collected = blockCollector.collect(block);

        assertEquals(block.getDeclareStatements().size() + block.getStatements().size(), collected.size());
    }

    @Test
    public void testNoDuplicates() throws CoreException, IOException
    {
        Method block = load("""
            Var A;
            A = 1;
            A = 2;
            """);

        List<EObject> collected = blockCollector.collect(block);

        for (EObject element : collected)
        {
            assertEquals("Element was added more than once: " + element, 1, count(collected, element));
        }
    }

    @Test
    public void testDeletePreprocessor() throws CoreException, IOException
    {
        Method block = load("""
            A = 1;
            #Delete
            B = 1;
            #EndDelete
            C = 1;
            """);

        List<EObject> collected = meaningful(blockCollector.collect(block));

        assertEquals("Expeced element, preprocessor and statement", 3, collected.size());
        assertEquals("Expected only one preprocessor", 1, preprocessorNames(collected).size());

        assertSame(block.getStatements().get(0), collected.get(0));
        assertSame(getStatementsFromPreprocessor(block.getStatements().get(1)).get(0), collected.get(2));
    }

    @Test
    public void testInsertPreprocessor() throws CoreException, IOException
    {
        Method block = load("""
            A = 1;
            #Insert
            B = 1;
            #EndInsert
            C = 1;
            """);

        List<EObject> collected = meaningful(blockCollector.collect(block));

        assertEquals("Expeced element, preprocessor and statement", 3, collected.size());
        assertEquals("Expected only one preprocessor", 1, preprocessorNames(collected).size());

        assertSame(block.getStatements().get(0), collected.get(0));
        assertSame(getStatementsFromPreprocessor(block.getStatements().get(1)).get(0), collected.get(2));
    }

    @Test
    public void testManyMixedStatements() throws CoreException, IOException
    {
        Method block = load("""
            Var A;
            A = 1;
            If A = 2 Then
                A = 3;
            EndIf;
            While True Do
                Break;
            EndDo;
            For Counter = 1 To 3 Do
                A = 4;
            EndDo;
            For Each Item In Array Do
                A = 5;
            EndDo;
            Try
                A = 6;
            Except
                A = 7;
            EndTry;
            A = 8;
            Return;
            """);

        List<EObject> collected = meaningful(blockCollector.collect(block));

        assertEquals(9, collected.size());
        assertSame("The declaration must be the first", block.getDeclareStatements().get(0), collected.get(0));

        assertNamesFrom(collected, 1, "SimpleStatement", "IfStatement", "WhileStatement", "ForToStatement",
            "ForEachStatement", "TryExceptStatement", "SimpleStatement", "ReturnStatement");
    }

    @Test
    public void testManyPreprocessorsBetweenStatements() throws CoreException, IOException
    {
        Method block = load("""
            A = 1;
            #If Server Then
                B = 1;
            #EndIf
            C = 1;
            #If Client Then
                D = 1;
            #EndIf
            E = 1;
            #If ThinClient Then
                F = 1;
            #EndIf
            G = 1;
            """);

        assertNames(blockCollector.collect(block), "SimpleStatement", "IfPreprocessorStatement", "SimpleStatement",
            "IfPreprocessorStatement", "SimpleStatement", "IfPreprocessorStatement", "SimpleStatement");
    }

    @Test
    public void testManyStatementsInOrder() throws CoreException, IOException
    {
        Method block = load("""
            A = 1;
            A = 2;
            A = 3;
            A = 4;
            A = 5;
            A = 6;
            A = 7;
            A = 8;
            A = 9;
            A = 10;
            A = 11;
            A = 12;
            """);

        List<EObject> collected = meaningful(blockCollector.collect(block));
        List<Statement> statements = block.getStatements();

        assertEquals(12, collected.size());
        for (int i = 0; i < statements.size(); i++)
        {
            assertSame("Order violated at index " + i, statements.get(i), collected.get(i));
        }
    }

    @Test
    public void testPreprocessorItemAfterStatementsCollected() throws CoreException, IOException
    {
        Method block = load("""
            A = 1;
            #If Server Then
                B = 1;
            #EndIf
            C = 1;
            """);

        List<EObject> collected = blockCollector.collect(block);

        assertNames(collected, "SimpleStatement", "IfPreprocessorStatement", "SimpleStatement");

        assertSame(block.getStatements().get(0), collected.get(0));
        assertSame(getStatementsFromPreprocessor(block.getStatements().get(1)).get(0), collected.get(2));
    }

    @Test
    public void testPreprocessorAtEndOfBlock() throws CoreException, IOException
    {
        Method block = load("""
            A = 1;
            #If Server Then
                B = 1;
            #EndIf
            """);

        List<EObject> collected = blockCollector.collect(block);

        assertNames(collected, "SimpleStatement", "IfPreprocessorStatement");
    }

    @Test
    public void testPreprocessorWithoutFollowingStatements() throws CoreException, IOException
    {
        Method block = load("""
            #If Server Then
                A = 1;
            #EndIf
            """);

        List<EObject> collected = blockCollector.collect(block);

        assertEquals(1, collected.size());
    }

    @Test
    public void testRegionItemCollectsStatementsAndDeclarations() throws CoreException, IOException
    {
        Method block = load("""
            #Region Test
                Var A;
                A = 1;
            #EndRegion
            """);

        List<EObject> collected = blockCollector.collect(block);

        assertEquals("The region must be the only collected element", 1, collected.size());
        assertTrue("Expected region, actually: " + collected.get(0).eClass().getName(),
            collected.get(0) instanceof RegionPreprocessor);

        List<EObject> content = blockCollector.collectItem(((RegionPreprocessor)collected.get(0)).getItem());

        assertEquals("Declaration and statement inside the region", 2, content.size());
        assertNames(content, "DeclareStatement", "SimpleStatement");
    }

    private static void assertNames(List<EObject> collected, String... expected)
    {
        assertEquals(List.of(expected), names(collected));
    }

    private static List<String> names(List<EObject> elements)
    {
        return meaningful(elements).stream().map(element -> element.eClass().getName()).toList();
    }

    private static List<EObject> meaningful(List<EObject> elements)
    {
        return elements.stream().filter(element -> !(element instanceof EmptyStatement)).toList();
    }

    private static int count(List<EObject> elements, EObject element)
    {
        return (int)elements.stream().filter(candidate -> candidate == element).count();
    }

    private static void assertNamesFrom(List<EObject> collected, int fromIndex, String... expected)
    {
        List<String> actual = names(collected);
        assertEquals(List.of(expected), actual.subList(fromIndex, actual.size()));
    }

    private static List<String> preprocessorNames(List<EObject> elements)
    {
        return meaningful(elements).stream()
            .map(element -> element.eClass().getName())
            .filter(name -> name.contains("Preprocessor"))
            .toList();
    }

    private List<? extends EObject> getStatementsFromPreprocessor(EObject element)
    {
        if (!(element instanceof Preprocessor preprocessor) || preprocessor.getItemAfter() == null)
            return List.of();

        if (preprocessor.getItemAfter() instanceof PreprocessorItemDeclareStatement declarations)
        {
            return declarations.getDeclareStatements();
        }

        if (preprocessor.getItemAfter() instanceof PreprocessorItemStatements statements)
        {
            return statements.getStatements();
        }

        return List.of();
    }
}
