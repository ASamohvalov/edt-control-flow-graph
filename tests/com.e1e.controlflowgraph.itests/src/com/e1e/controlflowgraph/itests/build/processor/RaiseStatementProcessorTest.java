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

import java.io.IOException;

import org.eclipse.core.runtime.CoreException;
import org.junit.Test;

import com._1c.g5.v8.dt.bsl.model.IfStatement;
import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.TryExceptStatement;
import com.e1e.controlflowgraph.build.impl.processor.RaiseStatementProcessor;
import com.e1e.controlflowgraph.itests.internal.AbstractCfgBuildTest;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The test for {@link RaiseStatementProcessor}
 * 
 * @author Artem Samohvalov
 */
public class RaiseStatementProcessorTest
    extends AbstractCfgBuildTest
{

    @Test
    public void testRaise() throws CoreException, IOException
    {
        String bsl = """
            A = 1;
            Raise "Error";
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex init = getVertex(cfg, method.allStatements(), 0);
        CfgVertex raiseStatement = getVertex(cfg, method.allStatements(), 1);
        CfgVertex assignment = getVertex(cfg, method.allStatements(), 2);

        assertEdge(cfg, cfg.getEntry(), init, CfgEdgeType.DIRECT);
        assertEdge(cfg, init, raiseStatement, CfgEdgeType.DIRECT);
        assertNoEdge(cfg, raiseStatement, assignment, CfgEdgeType.DIRECT);
        assertEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);
    }

    @Test
    public void testRaiseAtEnd() throws CoreException, IOException
    {
        String bsl = """
            A = 1;
            Raise "Error";
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex assignment = getVertex(cfg, method.allStatements(), 0);
        CfgVertex raiseStatement = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, cfg.getEntry(), assignment, CfgEdgeType.DIRECT);
        assertEdge(cfg, assignment, raiseStatement, CfgEdgeType.DIRECT);

        assertEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testRaiseFirstStatement() throws CoreException, IOException
    {
        String bsl = """
            Raise "Error";
            A = 1;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex raiseStatement = getVertex(cfg, method.allStatements(), 0);
        CfgVertex assignment = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, cfg.getEntry(), raiseStatement, CfgEdgeType.DIRECT);
        assertEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);

        assertNoEdge(cfg, raiseStatement, assignment, CfgEdgeType.DIRECT);
        assertNoEdge(cfg, cfg.getEntry(), assignment, CfgEdgeType.DIRECT);
    }

    @Test
    public void testRaiseWithMultipleUnreachableStatements() throws CoreException, IOException
    {
        String bsl = """
            Raise "Error";
            A = 1;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex raiseStatement = getVertex(cfg, method.allStatements(), 0);
        CfgVertex first = getVertex(cfg, method.allStatements(), 1);
        CfgVertex second = getVertex(cfg, method.allStatements(), 2);

        assertEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);

        assertNoEdge(cfg, raiseStatement, first, CfgEdgeType.DIRECT);
        assertNoEdge(cfg, cfg.getEntry(), first, CfgEdgeType.DIRECT);
        assertEdge(cfg, first, second, CfgEdgeType.DIRECT);
    }

    @Test
    public void testRaiseInIfThen() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                Raise "Error";
            EndIf;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        CfgVertex conditional = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex raiseStatement = cfg.getVertex(ifStatement.getIfPart().getStatements().get(0)).get();
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, cfg.getEntry(), conditional, CfgEdgeType.DIRECT);
        assertEdge(cfg, conditional, raiseStatement, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, after, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, after, CfgEdgeType.DIRECT);
        assertNoEdge(cfg, raiseStatement, after, CfgEdgeType.JUMP);
    }

    @Test
    public void testRaiseInIfElse() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                Raise "Error";
            Else
                A = 2;
            EndIf;
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        CfgVertex conditional = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex raiseStatement = cfg.getVertex(ifStatement.getIfPart().getStatements().get(0)).get();
        CfgVertex elseBody = cfg.getVertex(ifStatement.getElseStatements().get(0)).get();
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, conditional, raiseStatement, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, elseBody, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, after, CfgEdgeType.DIRECT);

        assertEdge(cfg, elseBody, after, CfgEdgeType.DIRECT);
        assertEdge(cfg, after, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testRaiseInElsIf() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                A = 2;
            ElsIf A = 3 Then
                Raise "Error";
            Else
                A = 4;
            EndIf;
            A = 5;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        CfgVertex ifVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex elsIfVertex = cfg.getVertex(ifStatement.getElsIfParts().get(0)).get();
        CfgVertex thenBody = cfg.getVertex(ifStatement.getIfPart().getStatements().get(0)).get();
        CfgVertex raiseStatement = cfg.getVertex(ifStatement.getElsIfParts().get(0).getStatements().get(0)).get();
        CfgVertex elseBody = cfg.getVertex(ifStatement.getElseStatements().get(0)).get();
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, ifVertex, thenBody, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, elsIfVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, elsIfVertex, raiseStatement, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, elsIfVertex, elseBody, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, after, CfgEdgeType.DIRECT);

        assertEdge(cfg, thenBody, after, CfgEdgeType.DIRECT);
        assertEdge(cfg, elseBody, after, CfgEdgeType.DIRECT);
    }

    @Test
    public void testRaiseInBothIfBranches() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                Raise "Error";
            Else
                Raise "Другая ошибка";
            EndIf;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        CfgVertex conditional = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex thenRaise = cfg.getVertex(ifStatement.getIfPart().getStatements().get(0)).get();
        CfgVertex elseRaise = cfg.getVertex(ifStatement.getElseStatements().get(0)).get();
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, conditional, thenRaise, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, elseRaise, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, thenRaise, cfg.getExit(), CfgEdgeType.JUMP);
        assertEdge(cfg, elseRaise, cfg.getExit(), CfgEdgeType.JUMP);

        assertNoEdge(cfg, conditional, after, CfgEdgeType.TRUE_BRANCH);
        assertNoEdge(cfg, conditional, after, CfgEdgeType.FALSE_BRANCH);
        assertNoEdge(cfg, thenRaise, after, CfgEdgeType.DIRECT);
        assertNoEdge(cfg, elseRaise, after, CfgEdgeType.DIRECT);
    }

    @Test
    public void testRaiseInWhile() throws CoreException, IOException
    {
        String bsl = """
            While True Do
                Raise "Error";
                A = 1;
            EndDo;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex whileVertex = getVertex(cfg, method, 0);
        CfgVertex raiseStatement = getVertex(cfg, getLoopStatements(whileVertex), 0);
        CfgVertex unreachable = getVertex(cfg, getLoopStatements(whileVertex), 1);
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, cfg.getEntry(), whileVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, whileVertex, raiseStatement, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, whileVertex, after, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, whileVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, unreachable, CfgEdgeType.DIRECT);
    }

    @Test
    public void testRaiseInFor() throws CoreException, IOException
    {
        String bsl = """
            For Counter = 1 To 10 Do
                Raise "Error";
                A = 1;
            EndDo;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex forVertex = getVertex(cfg, method, 0);
        CfgVertex raiseStatement = getVertex(cfg, getLoopStatements(forVertex), 0);
        CfgVertex unreachable = getVertex(cfg, getLoopStatements(forVertex), 1);
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, forVertex, raiseStatement, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, forVertex, after, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, forVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, unreachable, CfgEdgeType.DIRECT);
    }

    @Test
    public void testRaiseInForEachWithIf() throws CoreException, IOException
    {
        String bsl = """
            For Each Item In Array Do
                If A = 1 Then
                    Raise "Error";
                EndIf;
                A = 2;
            EndDo;
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex forEachVertex = getVertex(cfg, method, 0);
        IfStatement ifStatement = (IfStatement)getLoopStatements(forEachVertex).get(0);
        CfgVertex conditional = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex raiseStatement = cfg.getVertex(ifStatement.getIfPart().getStatements().get(0)).get();
        CfgVertex bodySecond = cfg.getVertex(getLoopStatements(forEachVertex).get(1)).get();
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, forEachVertex, conditional, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, raiseStatement, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, bodySecond, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, forEachVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, bodySecond, CfgEdgeType.DIRECT);

        assertEdge(cfg, bodySecond, forEachVertex, CfgEdgeType.JUMP);
        assertEdge(cfg, forEachVertex, after, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testRaiseInNestedLoop() throws CoreException, IOException
    {
        String bsl = """
            While True Do
                For Counter = 1 To 10 Do
                    Raise "Error";
                EndDo;
                A = 1;
            EndDo;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex whileVertex = getVertex(cfg, method, 0);
        CfgVertex forVertex = getVertex(cfg, getLoopStatements(whileVertex), 0);
        CfgVertex raiseStatement = getVertex(cfg, getLoopStatements(forVertex), 0);
        CfgVertex afterInner = cfg.getVertex(getLoopStatements(whileVertex).get(1)).get();
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, whileVertex, forVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, forVertex, raiseStatement, CfgEdgeType.TRUE_BRANCH);

        assertEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, forVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, whileVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, afterInner, CfgEdgeType.DIRECT);

        assertEdge(cfg, forVertex, afterInner, CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, whileVertex, after, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testRaiseAfterLoop() throws CoreException, IOException
    {
        String bsl = """
            While True Do
                A = 1;
            EndDo;
            Raise "Error";
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex whileVertex = getVertex(cfg, method, 0);
        CfgVertex body = getVertex(cfg, getLoopStatements(whileVertex), 0);
        CfgVertex raiseStatement = getVertex(cfg, method, 1);
        CfgVertex unreachable = getVertex(cfg, method, 2);

        assertEdge(cfg, body, whileVertex, CfgEdgeType.JUMP);
        assertEdge(cfg, whileVertex, raiseStatement, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, unreachable, CfgEdgeType.DIRECT);
        assertNoEdge(cfg, whileVertex, unreachable, CfgEdgeType.DIRECT);
    }

    @Test
    public void testRaiseInTryExcept() throws CoreException, IOException
    {
        String bsl = """
            Try
                Raise "Error";
            Except
                A = 1;
            EndTry
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex tryVertex = getVertex(cfg, method, 0);
        CfgVertex raiseStatement =
            getVertex(cfg, tryVertex.getElement(TryExceptStatement.class).get().getTryStatements(), 0);
        CfgVertex exceptAssignment =
            getVertex(cfg, tryVertex.getElement(TryExceptStatement.class).get().getExceptStatements(), 0);
        CfgVertex afterAssignment = getVertex(cfg, method, 1);

        assertEdge(cfg, cfg.getEntry(), tryVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, tryVertex, raiseStatement, CfgEdgeType.DIRECT);
        assertNoEdge(cfg, raiseStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, raiseStatement, afterAssignment, CfgEdgeType.DIRECT);
        assertEdge(cfg, raiseStatement, exceptAssignment, CfgEdgeType.EXCEPTION);
    }
}
