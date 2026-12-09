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
package com.e1e.controlflowgraph.build;

import com._1c.g5.v8.dt.bsl.model.Method;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.CfgVertexType;
import com.e1e.controlflowgraph.model.ControlFlowGraph;
import com.google.inject.Inject;

/**
 * Control flow graph builder.
 *
 * @author Artem Samohvalov
 */
public class ControlFlowGraphBuilder
{
    private final BlockProcessor blockProcessor;

    @Inject
    public ControlFlowGraphBuilder(BlockProcessor blockProcessor)
    {
        this.blockProcessor = blockProcessor;
    }

    public ControlFlowGraph build(Method method)
    {
        ControlFlowGraph graph = new ControlFlowGraph();

        CfgVertex entry = new CfgVertex(CfgVertexType.ENTRY);
        CfgVertex exit = new CfgVertex(CfgVertexType.EXIT);

        graph.setEntry(entry);
        graph.setExit(exit);

        CfgBuildContext context = new CfgBuildContext(graph);

        blockProcessor.process(method, context);

        return graph;
    }
}
