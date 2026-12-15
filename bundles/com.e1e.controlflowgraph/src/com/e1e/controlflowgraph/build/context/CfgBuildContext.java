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

import org.eclipse.emf.ecore.EObject;

import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.CfgVertexType;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The Class CfgBuildContext.
 *
 * @author Artem Samohvalov
 */
public class CfgBuildContext
{
    private final CfgBuildFlowFrontier frontier;
    private final CfgBuildLoopContext loopContext;
    private final CfgBuildExitJumps exitJumps;
    private final CfgBuildExceptionContext exceptionContext;

    private final ControlFlowGraph controlFlowGraph;

    /**
     * Instantiates a new cfg build context.
     *
     * @param controlFlowGraph the control flow graph, cannot be {@code null}
     */
    public CfgBuildContext(ControlFlowGraph controlFlowGraph)
    {
        this(controlFlowGraph, new CfgBuildFlowFrontier(controlFlowGraph), new CfgBuildLoopContext(),
            new CfgBuildExitJumps(), new CfgBuildExceptionContext());
    }

    public CfgBuildContext fork()
    {
        return new CfgBuildContext(controlFlowGraph, new CfgBuildFlowFrontier(controlFlowGraph), loopContext, exitJumps,
            exceptionContext);
    }

    /**
     * Adds the vertex.
     *
     * @param element the element, cannot be {@code null}
     * @return the cfg vertex, never be {@code null}
     */
    public CfgVertex addVertex(EObject element)
    {
        return addVertex(element, CfgVertexType.AST_ELEMENT);
    }

    /**
     * Adds the vertex.
     *
     * @param element the element, cannot be {@code null}
     * @param type the type, cannot be {@code null}
     * @return the cfg vertex, never be {@code null}
     */
    public CfgVertex addVertex(EObject element, CfgVertexType type)
    {
        CfgVertex vertex = frontier.linkToCurrent(controlFlowGraph.addElementVertex(element, type));
        exceptionContext.register(vertex);
        return vertex;
    }

    /**
     * Adds the empty vertex.
     *
     * @param type the type, cannot be {@code null}
     * @return the cfg vertex, never be {@code null}
     */
    public CfgVertex addEmptyVertex(CfgVertexType type)
    {
        CfgVertex vertex = controlFlowGraph.addEmptyElementVertex(type);
        return frontier.linkToCurrent(vertex);
    }

    /**
     * Gets the frontier.
     *
     * @return the frontier, never be {@code null}
     */
    public CfgBuildFlowFrontier getFrontier()
    {
        return frontier;
    }

    /**
     * Gets the loop context stack.
     *
     * @return the loop context stack, never be {@code null}
     */
    public CfgBuildLoopContext getLoopContext()
    {
        return loopContext;
    }

    /**
     * Gets the exit jumps.
     *
     * @return the exit jumps, never be {@code null}
     */
    public CfgBuildExitJumps getExitJumps()
    {
        return exitJumps;
    }

    /**
     * Gets the control flow graph.
     *
     * @return the control flow graph, never be {@code null}
     */
    public ControlFlowGraph getControlFlowGraph()
    {
        return controlFlowGraph;
    }

    /**
     * Gets the exception context.
     *
     * @return the exception context, never be {@code null}
     */
    public CfgBuildExceptionContext getExceptionContext()
    {
        return exceptionContext;
    }

    private CfgBuildContext(ControlFlowGraph controlFlowGraph, CfgBuildFlowFrontier frontier,
        CfgBuildLoopContext loopContext, CfgBuildExitJumps exitJumps, CfgBuildExceptionContext exceptionContext)
    {
        this.controlFlowGraph = controlFlowGraph;
        this.frontier = frontier;
        this.loopContext = loopContext;
        this.exitJumps = exitJumps;
        this.exceptionContext = exceptionContext;
    }
}
