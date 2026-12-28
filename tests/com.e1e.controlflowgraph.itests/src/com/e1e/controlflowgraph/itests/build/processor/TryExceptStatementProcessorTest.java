/*******************************************************************************
 * Copyright (C) 2026, 1C-Soft LLC and others.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     1C-Soft LLC - initial API and implementation
 *******************************************************************************/
package com.e1e.controlflowgraph.itests.build.processor;

import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.emf.ecore.EObject;
import org.junit.Test;

import com._1c.g5.v8.dt.bsl.model.IfPreprocessorStatement;
import com._1c.g5.v8.dt.bsl.model.IfStatement;
import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com._1c.g5.v8.dt.bsl.model.TryExceptStatement;
import com.e1e.controlflowgraph.build.impl.processor.TryExceptStatementProcessor;
import com.e1e.controlflowgraph.itests.internal.AbstractCfgBuildTest;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The test for {@link TryExceptStatementProcessor}
 * 
 * @author Artem Samohvalov
 */
public class TryExceptStatementProcessorTest
    extends AbstractCfgBuildTest
{

    @Test
    public void testTryExcept() throws CoreException, IOException
    {
        String bsl = """
            Try
                A = 1;
                A = 2;
            Except
                A = 3;
            EndTry;
            A = 4;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex tryVertex = getVertex(cfg, method.allStatements(), 0);
        CfgVertex first = getVertex(cfg, getTryStatements(tryVertex), 0);
        CfgVertex second = getVertex(cfg, getTryStatements(tryVertex), 1);
        CfgVertex exceptFirst = getVertex(cfg, getExceptStatements(tryVertex), 0);
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, cfg.getEntry(), tryVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, tryVertex, first, CfgEdgeType.DIRECT);
        assertEdge(cfg, first, second, CfgEdgeType.DIRECT);

        assertEdge(cfg, first, exceptFirst, CfgEdgeType.EXCEPTION);
        assertEdge(cfg, second, exceptFirst, CfgEdgeType.EXCEPTION);

        assertNoEdge(cfg, tryVertex, exceptFirst, CfgEdgeType.EXCEPTION);

        assertEdge(cfg, second, after, CfgEdgeType.DIRECT);
        assertEdge(cfg, exceptFirst, after, CfgEdgeType.DIRECT);
        assertEdge(cfg, after, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testTryExceptSingleStatementInTry() throws CoreException, IOException
    {
        String bsl = """
            Try
                A = 1;
            Except
                A = 2;
            EndTry;
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex tryVertex = getVertex(cfg, method.allStatements(), 0);
        CfgVertex tryBody = getVertex(cfg, getTryStatements(tryVertex), 0);
        CfgVertex exceptFirst = getVertex(cfg, getExceptStatements(tryVertex), 0);
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, tryVertex, tryBody, CfgEdgeType.DIRECT);
        assertEdge(cfg, tryBody, exceptFirst, CfgEdgeType.EXCEPTION);
        assertEdge(cfg, tryBody, after, CfgEdgeType.DIRECT);
        assertEdge(cfg, exceptFirst, after, CfgEdgeType.DIRECT);
    }

    @Test
    public void testTryExceptEmptyExcept() throws CoreException, IOException
    {
        String bsl = """
            Try
                A = 1;
                A = 2;
            Except
            EndTry;
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex tryVertex = getVertex(cfg, method.allStatements(), 0);
        CfgVertex first = getVertex(cfg, getTryStatements(tryVertex), 0);
        CfgVertex second = getVertex(cfg, getTryStatements(tryVertex), 1);
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, first, after, CfgEdgeType.EXCEPTION);
        assertEdge(cfg, second, after, CfgEdgeType.EXCEPTION);
        assertEdge(cfg, second, after, CfgEdgeType.DIRECT);
        assertEdge(cfg, after, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testTryExceptEmptyTry() throws CoreException, IOException
    {
        String bsl = """
            Try
            Except
                A = 1;
            EndTry;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex tryVertex = getVertex(cfg, method.allStatements(), 0);
        CfgVertex exceptFirst = getVertex(cfg, getExceptStatements(tryVertex), 0);
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertNoEdge(cfg, tryVertex, exceptFirst, CfgEdgeType.EXCEPTION);
        assertNoEdge(cfg, tryVertex, exceptFirst, CfgEdgeType.DIRECT);

        assertEdge(cfg, tryVertex, after, CfgEdgeType.DIRECT);
        assertEdge(cfg, exceptFirst, after, CfgEdgeType.DIRECT);
    }

    @Test
    public void testTryExceptWithIfInTry() throws CoreException, IOException
    {
        String bsl = """
            Try
                If A = 1 Then
                    A = 2;
                EndIf;
            Except
                A = 3;
            EndTry;
            A = 4;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex tryVertex = getVertex(cfg, method.allStatements(), 0);
        IfStatement ifStatement = (IfStatement)getTryStatements(tryVertex).get(0);
        CfgVertex conditional = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex thenBody = cfg.getVertex(ifStatement.getIfPart().getStatements().get(0)).get();
        CfgVertex exceptFirst = getVertex(cfg, getExceptStatements(tryVertex), 0);
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, tryVertex, conditional, CfgEdgeType.DIRECT);
        assertEdge(cfg, conditional, thenBody, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, after, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, thenBody, exceptFirst, CfgEdgeType.EXCEPTION);
        assertEdge(cfg, conditional, exceptFirst, CfgEdgeType.EXCEPTION);

        assertEdge(cfg, thenBody, after, CfgEdgeType.DIRECT);
        assertEdge(cfg, exceptFirst, after, CfgEdgeType.DIRECT);
    }

    @Test
    public void testTryExceptWithLoopInTry() throws CoreException, IOException
    {
        String bsl = """
            Try
                While True Do
                    A = 1;
                EndDo;
            Except
                A = 2;
            EndTry;
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex tryVertex = getVertex(cfg, method.allStatements(), 0);
        CfgVertex whileVertex = getVertex(cfg, getTryStatements(tryVertex), 0);
        CfgVertex loopBody = getVertex(cfg, getLoopStatements(whileVertex), 0);
        CfgVertex exceptFirst = getVertex(cfg, getExceptStatements(tryVertex), 0);
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, tryVertex, whileVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, whileVertex, loopBody, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, loopBody, whileVertex, CfgEdgeType.JUMP);

        assertEdge(cfg, whileVertex, exceptFirst, CfgEdgeType.EXCEPTION);
        assertEdge(cfg, loopBody, exceptFirst, CfgEdgeType.EXCEPTION);

        assertEdge(cfg, whileVertex, after, CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, exceptFirst, after, CfgEdgeType.DIRECT);
    }

    @Test
    public void testTryExceptWithReturnWithoutExpressionInTry() throws CoreException, IOException
    {
        String bsl = """
            Try
                Return;
            Except
                A = 1;
            EndTry;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex tryVertex = getVertex(cfg, method.allStatements(), 0);
        CfgVertex returnStatement = getVertex(cfg, getTryStatements(tryVertex), 0);
        CfgVertex exceptFirst = getVertex(cfg, getExceptStatements(tryVertex), 0);
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, tryVertex, returnStatement, CfgEdgeType.DIRECT);
        assertEdge(cfg, returnStatement, cfg.getExit(), CfgEdgeType.JUMP);

        assertNoEdge(cfg, returnStatement, exceptFirst, CfgEdgeType.EXCEPTION);
        assertNoEdge(cfg, returnStatement, after, CfgEdgeType.DIRECT);

        assertEdge(cfg, exceptFirst, after, CfgEdgeType.DIRECT);
    }

    @Test
    public void testTryExceptWithReturnExpressionInTry() throws CoreException, IOException
    {
        String bsl = """
            Try
                Return A + 1;
            Except
                A = 1;
            EndTry;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex tryVertex = getVertex(cfg, method.allStatements(), 0);
        CfgVertex returnStatement = getVertex(cfg, getTryStatements(tryVertex), 0);
        CfgVertex exceptFirst = getVertex(cfg, getExceptStatements(tryVertex), 0);

        assertEdge(cfg, returnStatement, exceptFirst, CfgEdgeType.EXCEPTION);
        assertEdge(cfg, returnStatement, cfg.getExit(), CfgEdgeType.JUMP);
    }

    @Test
    public void testTryExceptWithRaiseInTry() throws CoreException, IOException
    {
        String bsl = """
            Try
                Raise "Ошибка";
            Except
                A = 1;
            EndTry;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex tryVertex = getVertex(cfg, method.allStatements(), 0);
        CfgVertex raiseStatement = getVertex(cfg, getTryStatements(tryVertex), 0);
        CfgVertex exceptFirst = getVertex(cfg, getExceptStatements(tryVertex), 0);
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, raiseStatement, exceptFirst, CfgEdgeType.EXCEPTION);
        assertNoEdge(cfg, raiseStatement, after, CfgEdgeType.DIRECT);

        assertNoEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);

        assertEdge(cfg, exceptFirst, after, CfgEdgeType.DIRECT);
    }

    @Test
    public void testRaiseWithoutHandlerGoesToExit() throws CoreException, IOException
    {
        String bsl = """
            A = 1;
            Raise "Ошибка";
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex assignment = getVertex(cfg, method.allStatements(), 0);
        CfgVertex raiseStatement = getVertex(cfg, method.allStatements(), 1);
        CfgVertex unreachable = getVertex(cfg, method.allStatements(), 2);

        assertEdge(cfg, assignment, raiseStatement, CfgEdgeType.DIRECT);
        assertEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, unreachable, CfgEdgeType.DIRECT);
    }

    @Test
    public void testNestedTryExcept() throws CoreException, IOException
    {
        String bsl = """
            Try
                Try
                    A = 1;
                Except
                    A = 2;
                EndTry;
                A = 3;
            Except
                A = 4;
            EndTry;
            A = 5;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex outerTry = getVertex(cfg, method.allStatements(), 0);
        CfgVertex innerTry = getVertex(cfg, getTryStatements(outerTry), 0);
        CfgVertex innerBody = getVertex(cfg, getTryStatements(innerTry), 0);
        CfgVertex innerExcept = getVertex(cfg, getExceptStatements(innerTry), 0);
        CfgVertex outerBodySecond = getVertex(cfg, getTryStatements(outerTry), 1);
        CfgVertex outerExcept = getVertex(cfg, getExceptStatements(outerTry), 0);
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, cfg.getEntry(), outerTry, CfgEdgeType.DIRECT);
        assertEdge(cfg, outerTry, innerTry, CfgEdgeType.DIRECT);
        assertEdge(cfg, innerTry, innerBody, CfgEdgeType.DIRECT);

        assertEdge(cfg, innerBody, innerExcept, CfgEdgeType.EXCEPTION);
        assertEdge(cfg, innerBody, outerBodySecond, CfgEdgeType.DIRECT);
        assertEdge(cfg, innerExcept, outerBodySecond, CfgEdgeType.DIRECT);

        assertNoEdge(cfg, innerBody, outerExcept, CfgEdgeType.EXCEPTION);

        assertEdge(cfg, innerExcept, outerExcept, CfgEdgeType.EXCEPTION);
        assertEdge(cfg, outerBodySecond, outerExcept, CfgEdgeType.EXCEPTION);
        assertEdge(cfg, outerBodySecond, after, CfgEdgeType.DIRECT);

        assertNoEdge(cfg, innerTry, outerExcept, CfgEdgeType.EXCEPTION);
    }

    @Test
    public void testBreakInTryInsideLoop() throws CoreException, IOException
    {
        String bsl = """
            While True Do
                Try
                    Break;
                Except
                    A = 1;
                EndTry;
                A = 2;
            EndDo;
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex whileVertex = getVertex(cfg, method.allStatements(), 0);
        CfgVertex tryVertex = getVertex(cfg, getLoopStatements(whileVertex), 0);
        CfgVertex breakStatement = getVertex(cfg, getTryStatements(tryVertex), 0);
        CfgVertex exceptFirst = getVertex(cfg, getExceptStatements(tryVertex), 0);
        CfgVertex bodySecond = getVertex(cfg, getLoopStatements(whileVertex), 1);
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, whileVertex, tryVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, tryVertex, breakStatement, CfgEdgeType.DIRECT);

        assertNoEdge(cfg, breakStatement, exceptFirst, CfgEdgeType.EXCEPTION);
        assertEdge(cfg, breakStatement, after, CfgEdgeType.JUMP);
        assertNoEdge(cfg, breakStatement, bodySecond, CfgEdgeType.DIRECT);

        assertEdge(cfg, exceptFirst, bodySecond, CfgEdgeType.DIRECT);
        assertEdge(cfg, bodySecond, whileVertex, CfgEdgeType.JUMP);
        assertEdge(cfg, whileVertex, after, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testReraiseInInnerExceptGoesToOuterExcept() throws CoreException, IOException
    {
        String bsl = """
            Try
                Try
                    A = 1;
                Except
                    Raise "Error";
                EndTry;
            Except
                A = 2;
            EndTry;
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex outerTry = getVertex(cfg, method.allStatements(), 0);
        CfgVertex innerTry = getVertex(cfg, getTryStatements(outerTry), 0);
        CfgVertex innerBody = getVertex(cfg, getTryStatements(innerTry), 0);
        CfgVertex raiseStatement = getVertex(cfg, getExceptStatements(innerTry), 0);
        CfgVertex outerExcept = getVertex(cfg, getExceptStatements(outerTry), 0);
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, innerTry, innerBody, CfgEdgeType.DIRECT);

        assertEdge(cfg, innerBody, raiseStatement, CfgEdgeType.EXCEPTION);
        assertNoEdge(cfg, innerBody, outerExcept, CfgEdgeType.EXCEPTION);

        assertEdge(cfg, raiseStatement, outerExcept, CfgEdgeType.EXCEPTION);
        assertNoEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);

        assertEdge(cfg, outerExcept, after, CfgEdgeType.DIRECT);
    }

    @Test
    public void testTryExceptWithElsIfInTry() throws CoreException, IOException
    {
        String bsl = """
            Try
                If A = 1 Then
                    A = 2;
                ElsIf A = 3 Then
                    A = 4;
                EndIf;
            Except
                A = 5;
            EndTry;
            A = 6;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex tryVertex = getVertex(cfg, method.allStatements(), 0);
        IfStatement ifStatement = (IfStatement)getTryStatements(tryVertex).get(0);
        CfgVertex ifCondition = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex elsIfCondition = cfg.getVertex(ifStatement.getElsIfParts().get(0)).get();
        CfgVertex exceptFirst = getVertex(cfg, getExceptStatements(tryVertex), 0);

        assertEdge(cfg, ifCondition, exceptFirst, CfgEdgeType.EXCEPTION);
        assertEdge(cfg, elsIfCondition, exceptFirst, CfgEdgeType.EXCEPTION);
    }

    @Test
    public void testContinueInTryInsideLoop() throws CoreException, IOException
    {
        String bsl = """
            While True Do
                Try
                    Continue;
                Except
                    A = 1;
                EndTry;
                A = 2;
            EndDo;
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex whileVertex = getVertex(cfg, method.allStatements(), 0);
        CfgVertex tryVertex = getVertex(cfg, getLoopStatements(whileVertex), 0);
        CfgVertex continueStatement = getVertex(cfg, getTryStatements(tryVertex), 0);
        CfgVertex exceptFirst = getVertex(cfg, getExceptStatements(tryVertex), 0);
        CfgVertex bodySecond = getVertex(cfg, getLoopStatements(whileVertex), 1);
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, whileVertex, tryVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, tryVertex, continueStatement, CfgEdgeType.DIRECT);

        assertNoEdge(cfg, continueStatement, exceptFirst, CfgEdgeType.EXCEPTION);
        assertNoEdge(cfg, tryVertex, exceptFirst, CfgEdgeType.EXCEPTION);

        assertEdge(cfg, continueStatement, whileVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, continueStatement, bodySecond, CfgEdgeType.DIRECT);

        assertEdge(cfg, exceptFirst, bodySecond, CfgEdgeType.DIRECT);
        assertEdge(cfg, bodySecond, whileVertex, CfgEdgeType.JUMP);
        assertEdge(cfg, whileVertex, after, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testTryExceptWithEmptyIfBranchInTry() throws CoreException, IOException
    {
        String bsl = """
            Try
                If A = 1 Then
                EndIf;
            Except
                A = 2;
            EndTry;
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex tryVertex = getVertex(cfg, method.allStatements(), 0);
        IfStatement ifStatement = (IfStatement)getTryStatements(tryVertex).get(0);
        CfgVertex conditional = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex exceptFirst = getVertex(cfg, getExceptStatements(tryVertex), 0);
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, tryVertex, conditional, CfgEdgeType.DIRECT);

        assertEdge(cfg, conditional, exceptFirst, CfgEdgeType.EXCEPTION);
        assertNoEdge(cfg, tryVertex, exceptFirst, CfgEdgeType.EXCEPTION);

        assertEdge(cfg, conditional, after, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, after, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, exceptFirst, after, CfgEdgeType.DIRECT);
    }

    @Test
    public void testPreprocessorInTryBlock() throws CoreException, IOException
    {
        String bsl = """
            Try
                #If Server Then
                #EndIf
                A = 1;
            Except
                A = 2;
            EndTry;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        TryExceptStatement tryStatement = (TryExceptStatement)method.allStatements().get(0);
        IfPreprocessorStatement preprocessor = (IfPreprocessorStatement)tryStatement.getTryStatements().get(0);
        EObject trailing = getElementsFromItem(preprocessor.getItemAfter()).get(0);

        CfgVertex tryVertex = cfg.getVertex(tryStatement).get();
        CfgVertex preprocessorVertex = cfg.getVertex(preprocessor.getIfPart()).get();

        Optional<CfgVertex> trailingVertex = cfg.getVertex(trailing);
        assertTrue("Statement after #EndIf must be a vertex", trailingVertex.isPresent());

        assertEdge(cfg, tryVertex, preprocessorVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, preprocessorVertex, trailingVertex.get(), CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, preprocessorVertex, trailingVertex.get(), CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, trailingVertex.get(), cfg.getExit(), CfgEdgeType.DIRECT);
        assertNoEdge(cfg, preprocessorVertex, trailingVertex.get(), CfgEdgeType.EXCEPTION);
    }

    @Test
    public void testPreprocessorInExceptBlock() throws CoreException, IOException
    {
        String bsl = """
            Try
                A = 1;
            Except
                #If Server Then
                #EndIf
                A = 2;
            EndTry;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        TryExceptStatement tryStatement = (TryExceptStatement)method.allStatements().get(0);
        IfPreprocessorStatement preprocessor = (IfPreprocessorStatement)tryStatement.getExceptStatements().get(0);
        EObject trailing = getElementsFromItem(preprocessor.getItemAfter()).get(0);

        CfgVertex preprocessorVertex = cfg.getVertex(preprocessor.getIfPart()).get();

        Optional<CfgVertex> trailingVertex = cfg.getVertex(trailing);
        assertTrue("Statement after #EndIf must be a vertex", trailingVertex.isPresent());

        assertEdge(cfg, preprocessorVertex, trailingVertex.get(), CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, trailingVertex.get(), cfg.getExit(), CfgEdgeType.DIRECT);
    }

    private List<Statement> getTryStatements(CfgVertex vertex)
    {
        return vertex.getElement(TryExceptStatement.class).get().getTryStatements();
    }

    private List<Statement> getExceptStatements(CfgVertex vertex)
    {
        return vertex.getElement(TryExceptStatement.class).get().getExceptStatements();
    }
}
