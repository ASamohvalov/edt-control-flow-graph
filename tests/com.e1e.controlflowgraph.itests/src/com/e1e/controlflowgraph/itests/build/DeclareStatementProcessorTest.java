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
package com.e1e.controlflowgraph.itests.build;

import java.io.IOException;

import org.eclipse.core.runtime.CoreException;
import org.junit.Test;

import com._1c.g5.v8.dt.bsl.model.Method;
import com.e1e.controlflowgraph.build.DeclareStatementProcessor;
import com.e1e.controlflowgraph.itests.internal.AbstractCfgBuildTest;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The test for {@link DeclareStatementProcessor}
 * 
 * @author Artem Samohvalov
 */
public class DeclareStatementProcessorTest
    extends AbstractCfgBuildTest
{

    @Test
    public void testVarProcess() throws CoreException, IOException
    {
        String bsl = """
            Var A;
            A = 1;
            B = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex declareStatement = getVertex(cfg, method.getDeclareStatements(), 0);
        CfgVertex simpleStatement1 = getVertex(cfg, method, 0);
        CfgVertex simpleStatement2 = getVertex(cfg, method, 1);

        assertEdge(cfg, cfg.getEntry(), declareStatement, CfgEdgeType.DIRECT);
        assertEdge(cfg, declareStatement, simpleStatement1, CfgEdgeType.DIRECT);
        assertEdge(cfg, simpleStatement1, simpleStatement2, CfgEdgeType.DIRECT);
        assertEdge(cfg, simpleStatement2, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testVarMultiProcess() throws CoreException, IOException
    {
        String bsl = """
            Var A, B, C;
            Var D, E;
            Var F;
            A = 1;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex firstDS = getVertex(cfg, method.getDeclareStatements(), 0);
        CfgVertex secondDS = getVertex(cfg, method.getDeclareStatements(), 1);
        CfgVertex thridDS = getVertex(cfg, method.getDeclareStatements(), 2);
        CfgVertex simpleStatement = getVertex(cfg, method, 0);

        assertEdge(cfg, cfg.getEntry(), firstDS, CfgEdgeType.DIRECT);
        assertEdge(cfg, firstDS, secondDS, CfgEdgeType.DIRECT);
        assertEdge(cfg, secondDS, thridDS, CfgEdgeType.DIRECT);
        assertEdge(cfg, thridDS, simpleStatement, CfgEdgeType.DIRECT);
        assertEdge(cfg, simpleStatement, cfg.getExit(), CfgEdgeType.DIRECT);
    }

}
