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
import java.util.List;

import org.eclipse.core.runtime.CoreException;
import org.junit.Test;

import com._1c.g5.v8.dt.bsl.model.ForEachStatement;
import com._1c.g5.v8.dt.bsl.model.ForStatement;
import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com.e1e.controlflowgraph.build.impl.processor.ForEachStatementProcessor;
import com.e1e.controlflowgraph.itests.internal.AbstractCfgBuildTest;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The test for {@link ForEachStatementProcessor}
 *
 * @author Artem Samohvalov
 */
public class ForEachStatementProcessorTest
    extends AbstractCfgBuildTest
{
    @Test
    public void testForEach() throws CoreException, IOException
    {
        String bsl = """
            For Each Item In Array Do
                A = 1;
            EndDo;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex forEachVertex = getVertex(cfg, method, 0);
        CfgVertex body = getVertex(cfg, getStatements(forEachVertex), 0);

        assertEdge(cfg, cfg.getEntry(), forEachVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, forEachVertex, body, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, body, forEachVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, body, cfg.getExit(), CfgEdgeType.DIRECT);
        assertEdge(cfg, forEachVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testForEachEmpty() throws CoreException, IOException
    {
        String bsl = """
            For Each Item In Array Do
            EndDo;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex forEachVertex = getVertex(cfg, method, 0);

        assertEdge(cfg, cfg.getEntry(), forEachVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, forEachVertex, forEachVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, forEachVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testForEachMultipleStatementsInBody() throws CoreException, IOException
    {
        String bsl = """
            For Each Item In Array Do
                A = 1;
                A = 2;
            EndDo;
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex forEachVertex = getVertex(cfg, method, 0);
        CfgVertex first = getVertex(cfg, getStatements(forEachVertex), 0);
        CfgVertex second = getVertex(cfg, getStatements(forEachVertex), 1);
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, forEachVertex, first, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, first, second, CfgEdgeType.DIRECT);
        assertEdge(cfg, second, forEachVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, first, forEachVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, second, after, CfgEdgeType.DIRECT);
        assertEdge(cfg, forEachVertex, after, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testForEachInFor() throws CoreException, IOException
    {
        String bsl = """
            For Counter = 1 To 10 Do
                For Each Item In Array Do
                    A = 1;
                EndDo;
            EndDo;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex forVertex = getVertex(cfg, method, 0);
        CfgVertex forEachVertex = getVertex(cfg, getForStatements(forVertex), 0);
        CfgVertex body = getVertex(cfg, getStatements(forEachVertex), 0);

        assertEdge(cfg, forVertex, forEachVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, forEachVertex, body, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, body, forEachVertex, CfgEdgeType.JUMP);
        assertEdge(cfg, forEachVertex, forVertex, CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, forVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
    }

    private List<Statement> getStatements(CfgVertex forVertex)
    {
        return forVertex.getElement(ForEachStatement.class).get().getStatements();
    }

    private List<Statement> getForStatements(CfgVertex forVertex)
    {
        return forVertex.getElement(ForStatement.class).get().getStatements();
    }
}
