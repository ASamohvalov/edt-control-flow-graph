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

import com._1c.g5.v8.dt.bsl.model.Method;
import com.e1e.controlflowgraph.build.impl.processor.StatementProcessorImpl;
import com.e1e.controlflowgraph.itests.internal.AbstractCfgBuildTest;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The test for {@link StatementProcessorImpl}
 * 
 * @author Artem Samohvalov
 */
public class StatementProcessorImplTest
    extends AbstractCfgBuildTest
{

    @Test
    public void testProcess() throws CoreException, IOException
    {
        String bsl = """
            A = 1;
            B = 2;

            B = A + 1;
            A = B + 2;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        // @formatter:off
        GraphMap graphMap = new GraphMap(0, 3, List.of(
            new GraphView(0, 1, CfgEdgeType.DIRECT),
            new GraphView(1, 2, CfgEdgeType.DIRECT),
            new GraphView(2, 3, CfgEdgeType.DIRECT)
        ));
        // @formatter:on

        assertGraphView(cfg, method, graphMap);
    }

}
