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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.eclipse.emf.ecore.EObject;

import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.CfgVertexType;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * 
 * @author Artem Samohvalov
 */
public class CfgBuildContext
{
    private final ControlFlowGraph controlFlowGraph;
    private final BlockProcessor blockProcessor;

    private final Set<CfgVertex> currentVertices = new LinkedHashSet<>();
    private final List<PendingEdge> pendingEdges = new ArrayList<>();
    private final Deque<CfgBuildLoopContext> loopContexts = new ArrayDeque<>();

    private final List<PendingEdge> pendingExitEdges;

    public CfgBuildContext(ControlFlowGraph controlFlowGraph, BlockProcessor blockProcessor)
    {
        this(controlFlowGraph, blockProcessor, new ArrayList<>());
    }

    public ControlFlowGraph getControlFlowGraph()
    {
        return controlFlowGraph;
    }

    public CfgVertex getCurrentVertex()
    {
        return currentVertices.stream().findFirst().orElse(null);
    }

    public void setCurrentVertex(CfgVertex vertex)
    {
        currentVertices.clear();

        if (vertex != null)
            currentVertices.add(vertex);
    }

    public BlockProcessor getBlockProcessor()
    {
        return blockProcessor;
    }

    public void addPendingEdge(CfgVertex source, CfgEdgeType type)
    {
        pendingEdges.add(new PendingEdge(source, type));
    }

    public CfgVertex addVertex(EObject element)
    {
        return addVertex(element, CfgVertexType.AST_ELEMENT);
    }

    public CfgVertex addVertex(EObject element, CfgVertexType type)
    {
        return linkToCurrent(controlFlowGraph.addElementVertex(element, type));
    }

    public CfgVertex addEmptyVertex(CfgVertexType type)
    {
        CfgVertex vertex = controlFlowGraph.addEmptyElementVertex(type);
        if (type == CfgVertexType.EXIT)
        {
            processPending(vertex, pendingExitEdges);
        }
        return linkToCurrent(vertex);
    }

    private CfgVertex linkToCurrent(CfgVertex vertex)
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

    public CfgBuildContext fork()
    {
        CfgBuildContext fork = new CfgBuildContext(controlFlowGraph, blockProcessor, pendingExitEdges);

        fork.loopContexts.addAll(loopContexts);

        return fork;
    }

    public void mergeFrom(CfgBuildContext other)
    {
        currentVertices.addAll(other.currentVertices);
        pendingEdges.addAll(other.pendingEdges);
    }

    public void clearFlow()
    {
        currentVertices.clear();
        pendingEdges.clear();
    }

    public void connectLoopBack(CfgVertex loopVertex)
    {
        for (CfgVertex current : currentVertices)
        {
            controlFlowGraph.addEdge(current, loopVertex, CfgEdgeType.JUMP);
        }

        for (PendingEdge pending : pendingEdges)
        {
            controlFlowGraph.addEdge(pending.source(), loopVertex, pending.type());
        }

        clearFlow();
    }

    public CfgBuildLoopContext getCurrentLoopContext()
    {
        return loopContexts.peek();
    }

    public void pushLoopContext(CfgBuildLoopContext loopContext)
    {
        loopContexts.push(loopContext);
    }

    public void popLoopContext()
    {
        loopContexts.pop();
    }

    public void addPendingExitEdge(CfgVertex vertex)
    {
        pendingExitEdges.add(new PendingEdge(vertex, CfgEdgeType.JUMP));
    }

    public record PendingEdge(CfgVertex source, CfgEdgeType type)
    {
    }

    private CfgBuildContext(ControlFlowGraph controlFlowGraph, BlockProcessor blockProcessor,
        List<PendingEdge> pendingExitEdges)
    {
        this.controlFlowGraph = controlFlowGraph;
        this.blockProcessor = blockProcessor;
        this.pendingExitEdges = pendingExitEdges;
    }

    private void processPending(CfgVertex vertex)
    {
        processPending(vertex, pendingEdges);
    }

    private void processPending(CfgVertex vertex, List<PendingEdge> source)
    {
        for (PendingEdge pending : source)
        {
            controlFlowGraph.addEdge(pending.source(), vertex, pending.type());
        }

        source.clear();
    }
}
