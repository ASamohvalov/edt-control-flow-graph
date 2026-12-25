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

import com._1c.g5.v8.dt.bsl.model.ForStatement;
import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com.e1e.controlflowgraph.build.impl.processor.ForStatementProcessor;
import com.e1e.controlflowgraph.itests.internal.AbstractCfgBuildTest;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The test for {@link ForStatementProcessor}
 * 
 * @author Artem Samohvalov
 */
public class ForStatementProcessorTest
    extends AbstractCfgBuildTest
{

    @Test
    public void testFor() throws CoreException, IOException
    {
        String bsl = """
            For Counter = 1 To 10 Do
                A = 1;
            EndDo;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex forVertex = getVertex(cfg, method, 0);
        CfgVertex body = getVertex(cfg, getStatements(forVertex), 0);

        assertEdge(cfg, cfg.getEntry(), forVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, forVertex, body, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, body, forVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, body, cfg.getExit(), CfgEdgeType.DIRECT);
        assertEdge(cfg, forVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testForEmpty() throws CoreException, IOException
    {
        String bsl = """
            For Counter = 1 To 10 Do
            EndDo;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex forVertex = getVertex(cfg, method, 0);

        assertEdge(cfg, cfg.getEntry(), forVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, forVertex, forVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, forVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testForMultipleStatementsInBody() throws CoreException, IOException
    {
        String bsl = """
            For Counter = 1 To 10 Do
                A = 1;
                A = 2;
                A = 3;
            EndDo;
            A = 4;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex forVertex = getVertex(cfg, method, 0);
        CfgVertex first = getVertex(cfg, getStatements(forVertex), 0);
        CfgVertex second = getVertex(cfg, getStatements(forVertex), 1);
        CfgVertex third = getVertex(cfg, getStatements(forVertex), 2);
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, forVertex, first, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, first, second, CfgEdgeType.DIRECT);
        assertEdge(cfg, second, third, CfgEdgeType.DIRECT);

        assertEdge(cfg, third, forVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, first, forVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, second, forVertex, CfgEdgeType.JUMP);

        assertNoEdge(cfg, third, after, CfgEdgeType.DIRECT);
        assertEdge(cfg, forVertex, after, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testNestedFor() throws CoreException, IOException
    {
        String bsl = """
            For Counter = 1 To 10 Do
                For Inner = 1 To 3 Do
                    A = 1;
                EndDo;
            EndDo;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex outer = getVertex(cfg, method, 0);
        CfgVertex inner = getVertex(cfg, getStatements(outer), 0);
        CfgVertex body = getVertex(cfg, getStatements(inner), 0);

        assertEdge(cfg, cfg.getEntry(), outer, CfgEdgeType.DIRECT);
        assertEdge(cfg, outer, inner, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, inner, body, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, body, inner, CfgEdgeType.JUMP);
        assertEdge(cfg, inner, outer, CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, outer, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
    }

    private List<Statement> getStatements(CfgVertex forVertex)
    {
        return forVertex.getElement(ForStatement.class).get().getStatements();
    }
}
