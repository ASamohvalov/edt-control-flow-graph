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

import static org.junit.Assert.assertFalse;

import java.io.IOException;
import java.util.Optional;

import org.eclipse.core.runtime.CoreException;
import org.junit.Test;

import com._1c.g5.v8.dt.bsl.model.IfStatement;
import com._1c.g5.v8.dt.bsl.model.Method;
import com.e1e.controlflowgraph.build.impl.processor.BreakStatementProcessor;
import com.e1e.controlflowgraph.itests.internal.AbstractCfgBuildTest;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The test for {@link BreakStatementProcessor}
 * 
 * @author Artem Samohvalov
 */
public class BreakStatementProcessorTest
    extends AbstractCfgBuildTest
{

    @Test
    public void testBreakInWhile() throws CoreException, IOException
    {
        String bsl = """
            While True Do
                Break;
                A = 1;
            EndDo;
            """;

        loadProcedureCode(bsl);

        Optional<Method> method = getCommonMethod();
        assertFalse(method.isEmpty());
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method.get());

        CfgVertex whileVertex = getVertex(cfg, method.get(), 0);
        CfgVertex breakVertex = getVertex(cfg, getLoopStatements(whileVertex), 0);
        CfgVertex assignmentVertex = getVertex(cfg, getLoopStatements(whileVertex), 1);

        assertEdge(cfg, cfg.getEntry(), whileVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, whileVertex, breakVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, whileVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, breakVertex, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, breakVertex, assignmentVertex, CfgEdgeType.JUMP);
    }

    @Test
    public void testWhileBreak() throws CoreException, IOException
    {
        String bsl = """
            While True Do
                If A = 1 Then
                    Break;
                EndIf;
                A = 2;
            EndDo;
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex whileVertex = getVertex(cfg, method, 0);
        CfgVertex conditional = getVertex(cfg, getLoopStatements(whileVertex), 0);
        IfStatement ifStatement = (IfStatement)getLoopStatements(whileVertex).get(0);
        CfgVertex breakVertex = cfg.getVertex(ifStatement.getIfPart().getStatements().get(0)).get();
        CfgVertex bodySecond = cfg.getVertex(getLoopStatements(whileVertex).get(1)).get();
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, whileVertex, conditional, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, breakVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, bodySecond, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, breakVertex, after, CfgEdgeType.JUMP);
        assertNoEdge(cfg, breakVertex, bodySecond, CfgEdgeType.DIRECT);
        assertNoEdge(cfg, breakVertex, whileVertex, CfgEdgeType.JUMP);

        assertEdge(cfg, bodySecond, whileVertex, CfgEdgeType.JUMP);
        assertEdge(cfg, whileVertex, after, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testBreakInFor() throws CoreException, IOException
    {
        String bsl = """
            For Counter = 1 To 10 Do
                Break;
                A = 1;
            EndDo;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex forVertex = getVertex(cfg, method, 0);
        CfgVertex breakVertex = getVertex(cfg, getLoopStatements(forVertex), 0);
        CfgVertex unreachable = getVertex(cfg, getLoopStatements(forVertex), 1);
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, cfg.getEntry(), forVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, forVertex, breakVertex, CfgEdgeType.TRUE_BRANCH);

        assertEdge(cfg, breakVertex, after, CfgEdgeType.JUMP);
        assertNoEdge(cfg, breakVertex, forVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, breakVertex, unreachable, CfgEdgeType.DIRECT);

        assertEdge(cfg, forVertex, after, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testBreakInForEach() throws CoreException, IOException
    {
        String bsl = """
            For Each Item In Array Do
                If A = 1 Then
                    A = 2;
                Else
                    Break;
                EndIf;
            EndDo
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex forEachVertex = getVertex(cfg, method, 0);
        IfStatement ifStatement = (IfStatement)getLoopStatements(forEachVertex).get(0);
        CfgVertex conditional = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex thenLoop = cfg.getVertex(ifStatement.getIfPart().getStatements().get(0)).get();
        CfgVertex breakVertex = cfg.getVertex(ifStatement.getElseStatements().get(0)).get();
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, forEachVertex, conditional, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, thenLoop, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, breakVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, breakVertex, after, CfgEdgeType.JUMP);
        assertNoEdge(cfg, breakVertex, forEachVertex, CfgEdgeType.JUMP);

        assertEdge(cfg, thenLoop, forEachVertex, CfgEdgeType.JUMP);
        assertEdge(cfg, forEachVertex, after, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testBreakInNestedLoop() throws CoreException, IOException
    {
        String bsl = """
            For Counter = 1 To 10 Do
                While True Do
                    Break;
                EndDo;
                A = 1;
            EndDo
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex forVertex = getVertex(cfg, method, 0);
        CfgVertex whileVertex = getVertex(cfg, getLoopStatements(forVertex), 0);
        CfgVertex breakVertex = getVertex(cfg, getLoopStatements(whileVertex), 0);
        CfgVertex afterInner = cfg.getVertex(getLoopStatements(forVertex).get(1)).get();
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, forVertex, whileVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, whileVertex, breakVertex, CfgEdgeType.TRUE_BRANCH);

        assertEdge(cfg, breakVertex, afterInner, CfgEdgeType.JUMP);
        assertNoEdge(cfg, breakVertex, after, CfgEdgeType.JUMP);

        assertEdge(cfg, afterInner, forVertex, CfgEdgeType.JUMP);
        assertEdge(cfg, forVertex, after, CfgEdgeType.FALSE_BRANCH);
    }
}
