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
package com.e1e.controlflowgraph.build.context;

import java.util.ArrayList;
import java.util.List;

import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The Class CfgBuildExitJumps.
 *
 * @author Artem Samohvalov
 */
public class CfgBuildExitJumps
{
    private final List<CfgBuildPendingEdge> pendingExitEdges = new ArrayList<>();

    /**
     * Adds the pending edge.
     *
     * @param vertex the vertex, cannot be {@code null}
     */
    public void addPendingEdge(CfgVertex vertex)
    {
        pendingExitEdges.add(new CfgBuildPendingEdge(vertex, CfgEdgeType.JUMP));
    }

    /**
     * Flush to.
     *
     * @param exit the exit, cannot be {@code null}
     * @param graph the graph, cannot be {@code null}
     */
    public void flushTo(CfgVertex exit, ControlFlowGraph graph)
    {
        for (CfgBuildPendingEdge edge : pendingExitEdges)
        {
            graph.addEdge(edge.source(), exit, edge.type());
        }
        pendingExitEdges.clear();
    }
}
