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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The Class CfgBuildFlowFrontier.
 *
 * @author Artem Samohvalov
 */
public class CfgBuildFlowFrontier
{
    private final List<CfgBuildPendingEdge> pendingEdges = new ArrayList<>();
    private final Set<CfgVertex> currentVertices = new LinkedHashSet<>();

    private final ControlFlowGraph controlFlowGraph;

    /**
     * Instantiates a new cfg build flow frontier.
     *
     * @param controlFlowGraph the control flow graph, cannot be {@code null}
     */
    public CfgBuildFlowFrontier(ControlFlowGraph controlFlowGraph)
    {
        this.controlFlowGraph = controlFlowGraph;
    }

    /**
     * Adds the pending edge.
     *
     * @param source the source, cannot be {@code null}
     * @param type the type, cannot be {@code null}
     */
    public void addPendingEdge(CfgVertex source, CfgEdgeType type)
    {
        pendingEdges.add(new CfgBuildPendingEdge(source, type));
    }

    /**
     * Merge from.
     *
     * @param other the other, cannot be {@code null}
     */
    public void mergeFrom(CfgBuildFlowFrontier other)
    {
        currentVertices.addAll(other.currentVertices);
        pendingEdges.addAll(other.pendingEdges);
    }

    /**
     * Clear flow.
     */
    public void clearFlow()
    {
        currentVertices.clear();
        pendingEdges.clear();
    }

    /**
     * Connect to.
     *
     * @param target the target, cannot be {@code null}
     * @param typeForCurrent the type for current, cannot be {@code null}
     */
    public void connectTo(CfgVertex target, CfgEdgeType typeForCurrent)
    {
        for (CfgVertex current : currentVertices)
        {
            controlFlowGraph.addEdge(current, target, typeForCurrent);
        }
        processPending(target);
        clearFlow();
    }

    /**
     * Link to current.
     *
     * @param vertex the vertex, cannot be {@code null}
     * @return the cfg vertex, never be {@code null}
     */
    public CfgVertex linkToCurrent(CfgVertex vertex)
    {
        for (CfgVertex current : currentVertices)
        {
            controlFlowGraph.addEdge(current, vertex, CfgEdgeType.DIRECT);
        }

        currentVertices.clear();
        currentVertices.add(vertex);

        processPending(vertex);

        return vertex;
    }

    private void processPending(CfgVertex vertex)
    {
        processPending(vertex, pendingEdges);
    }

    private void processPending(CfgVertex vertex, List<CfgBuildPendingEdge> source)
    {
        for (CfgBuildPendingEdge pending : source)
        {
            controlFlowGraph.addEdge(pending.source(), vertex, pending.type());
        }

        source.clear();
    }
}
