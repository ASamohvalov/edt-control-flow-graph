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
import com.e1e.controlflowgraph.build.impl.processor.ReturnStatementProcessor;
import com.e1e.controlflowgraph.itests.internal.AbstractCfgBuildTest;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The test for {@link ReturnStatementProcessor}
 * 
 * @author Artem Samohvalov
 */
public class ReturnStatementProcessorTest
    extends AbstractCfgBuildTest
{

    @Test
    public void testUnreachable() throws CoreException, IOException
    {
        String bsl = """
            A = 1;
            Return;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex init = getVertex(cfg, method.allStatements(), 0);
        CfgVertex returnStatement = getVertex(cfg, method.allStatements(), 1);
        CfgVertex assignment = getVertex(cfg, method.allStatements(), 2);

        assertEdge(cfg, cfg.getEntry(), init, CfgEdgeType.DIRECT);
        assertEdge(cfg, init, returnStatement, CfgEdgeType.DIRECT);
        assertNoEdge(cfg, returnStatement, assignment, CfgEdgeType.DIRECT);
        assertEdge(cfg, returnStatement, cfg.getExit(), CfgEdgeType.JUMP);
    }

    @Test
    public void testReturnAtEnd() throws CoreException, IOException
    {
        String bsl = """
            A = 1;
            Return;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex assignment = getVertex(cfg, method.allStatements(), 0);
        CfgVertex returnStatement = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, cfg.getEntry(), assignment, CfgEdgeType.DIRECT);
        assertEdge(cfg, assignment, returnStatement, CfgEdgeType.DIRECT);

        assertEdge(cfg, returnStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnStatement, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testReturnFirstStatement() throws CoreException, IOException
    {
        String bsl = """
            Return;
            A = 1;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex returnStatement = getVertex(cfg, method.allStatements(), 0);
        CfgVertex assignment = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, cfg.getEntry(), returnStatement, CfgEdgeType.DIRECT);
        assertEdge(cfg, returnStatement, cfg.getExit(), CfgEdgeType.JUMP);

        assertNoEdge(cfg, returnStatement, assignment, CfgEdgeType.DIRECT);
        assertNoEdge(cfg, cfg.getEntry(), assignment, CfgEdgeType.DIRECT);
    }

    @Test
    public void testReturnWithMultipleUnreachableStatements() throws CoreException, IOException
    {
        String bsl = """
            Return;
            A = 1;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex returnStatement = getVertex(cfg, method.allStatements(), 0);
        CfgVertex first = getVertex(cfg, method.allStatements(), 1);
        CfgVertex second = getVertex(cfg, method.allStatements(), 2);

        assertEdge(cfg, returnStatement, cfg.getExit(), CfgEdgeType.JUMP);

        assertNoEdge(cfg, returnStatement, first, CfgEdgeType.DIRECT);
        assertNoEdge(cfg, cfg.getEntry(), first, CfgEdgeType.DIRECT);
        assertEdge(cfg, first, second, CfgEdgeType.DIRECT);
    }

    @Test
    public void testReturnInIfThen() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                Return;
            EndIf;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        CfgVertex conditional = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex returnStatement = cfg.getVertex(ifStatement.getIfPart().getStatements().get(0)).get();
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, cfg.getEntry(), conditional, CfgEdgeType.DIRECT);
        assertEdge(cfg, conditional, returnStatement, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, after, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, returnStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnStatement, after, CfgEdgeType.DIRECT);
        assertNoEdge(cfg, returnStatement, after, CfgEdgeType.JUMP);
    }

    @Test
    public void testReturnInIfElse() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                Return;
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
        CfgVertex returnStatement = cfg.getVertex(ifStatement.getIfPart().getStatements().get(0)).get();
        CfgVertex elseBody = cfg.getVertex(ifStatement.getElseStatements().get(0)).get();
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, conditional, returnStatement, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, elseBody, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, returnStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnStatement, after, CfgEdgeType.DIRECT);

        assertEdge(cfg, elseBody, after, CfgEdgeType.DIRECT);
        assertEdge(cfg, after, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testReturnInElsIf() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                A = 2;
            ElsIf A = 3 Then
                Return;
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
        CfgVertex returnStatement = cfg.getVertex(ifStatement.getElsIfParts().get(0).getStatements().get(0)).get();
        CfgVertex elseBody = cfg.getVertex(ifStatement.getElseStatements().get(0)).get();
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, ifVertex, thenBody, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, elsIfVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, elsIfVertex, returnStatement, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, elsIfVertex, elseBody, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, returnStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnStatement, after, CfgEdgeType.DIRECT);

        assertEdge(cfg, thenBody, after, CfgEdgeType.DIRECT);
        assertEdge(cfg, elseBody, after, CfgEdgeType.DIRECT);
    }

    @Test
    public void testReturnInBothIfBranches() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                Return;
            Else
                Return;
            EndIf;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        CfgVertex conditional = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex thenReturn = cfg.getVertex(ifStatement.getIfPart().getStatements().get(0)).get();
        CfgVertex elseReturn = cfg.getVertex(ifStatement.getElseStatements().get(0)).get();
        CfgVertex after = getVertex(cfg, method.allStatements(), 1);

        assertEdge(cfg, conditional, thenReturn, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, elseReturn, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, thenReturn, cfg.getExit(), CfgEdgeType.JUMP);
        assertEdge(cfg, elseReturn, cfg.getExit(), CfgEdgeType.JUMP);

        assertNoEdge(cfg, conditional, after, CfgEdgeType.TRUE_BRANCH);
        assertNoEdge(cfg, conditional, after, CfgEdgeType.FALSE_BRANCH);
        assertNoEdge(cfg, thenReturn, after, CfgEdgeType.DIRECT);
        assertNoEdge(cfg, elseReturn, after, CfgEdgeType.DIRECT);
    }

    @Test
    public void testReturnInWhile() throws CoreException, IOException
    {
        String bsl = """
            While True Do
                Return;
                A = 1;
            EndDo;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex whileVertex = getVertex(cfg, method, 0);
        CfgVertex returnStatement = getVertex(cfg, getLoopStatements(whileVertex), 0);
        CfgVertex unreachable = getVertex(cfg, getLoopStatements(whileVertex), 1);
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, cfg.getEntry(), whileVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, whileVertex, returnStatement, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, whileVertex, after, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, returnStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnStatement, whileVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnStatement, unreachable, CfgEdgeType.DIRECT);
    }

    @Test
    public void testReturnInFor() throws CoreException, IOException
    {
        String bsl = """
            For Counter = 1 To 10 Do
                Return;
                A = 1;
            EndDo;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex forVertex = getVertex(cfg, method, 0);
        CfgVertex returnStatement = getVertex(cfg, getLoopStatements(forVertex), 0);
        CfgVertex unreachable = getVertex(cfg, getLoopStatements(forVertex), 1);
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, forVertex, returnStatement, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, forVertex, after, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, returnStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnStatement, forVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnStatement, unreachable, CfgEdgeType.DIRECT);
    }

    @Test
    public void testReturnInForEachWithIf() throws CoreException, IOException
    {
        String bsl = """
            For Each Item In Array Do
                If A = 1 Then
                    Return;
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
        CfgVertex returnStatement = cfg.getVertex(ifStatement.getIfPart().getStatements().get(0)).get();
        CfgVertex bodySecond = cfg.getVertex(getLoopStatements(forEachVertex).get(1)).get();
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, forEachVertex, conditional, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, returnStatement, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, bodySecond, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, returnStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnStatement, forEachVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnStatement, bodySecond, CfgEdgeType.DIRECT);

        assertEdge(cfg, bodySecond, forEachVertex, CfgEdgeType.JUMP);
        assertEdge(cfg, forEachVertex, after, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testReturnInNestedLoop() throws CoreException, IOException
    {
        String bsl = """
            While True Do
                For Counter = 1 To 10 Do
                    Return;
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
        CfgVertex returnStatement = getVertex(cfg, getLoopStatements(forVertex), 0);
        CfgVertex afterInner = cfg.getVertex(getLoopStatements(whileVertex).get(1)).get();
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, whileVertex, forVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, forVertex, returnStatement, CfgEdgeType.TRUE_BRANCH);

        assertEdge(cfg, returnStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnStatement, forVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnStatement, whileVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnStatement, afterInner, CfgEdgeType.DIRECT);

        assertEdge(cfg, forVertex, afterInner, CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, whileVertex, after, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testReturnAfterLoop() throws CoreException, IOException
    {
        String bsl = """
            While True Do
                A = 1;
            EndDo;
            Return;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getAndAssertCommonMethod();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex whileVertex = getVertex(cfg, method, 0);
        CfgVertex body = getVertex(cfg, getLoopStatements(whileVertex), 0);
        CfgVertex returnStatement = getVertex(cfg, method, 1);
        CfgVertex unreachable = getVertex(cfg, method, 2);

        assertEdge(cfg, body, whileVertex, CfgEdgeType.JUMP);
        assertEdge(cfg, whileVertex, returnStatement, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, returnStatement, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnStatement, unreachable, CfgEdgeType.DIRECT);
        assertNoEdge(cfg, whileVertex, unreachable, CfgEdgeType.DIRECT);
    }
}
