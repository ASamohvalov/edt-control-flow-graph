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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.eclipse.emf.ecore.EObject;

import com._1c.g5.v8.dt.bsl.model.BreakStatement;
import com._1c.g5.v8.dt.bsl.model.Conditional;
import com._1c.g5.v8.dt.bsl.model.ContinueStatement;
import com._1c.g5.v8.dt.bsl.model.IfPreprocessorStatement;
import com._1c.g5.v8.dt.bsl.model.ReturnStatement;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com._1c.g5.v8.dt.bsl.model.TryExceptStatement;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;

/**
 * The cfg build exception context.
 *
 * @author Artem Samohvalov
 */
public class CfgBuildExceptionContext
{
    private final Deque<List<CfgVertex>> exceptionSources = new ArrayDeque<>();

    /**
     * Begin.
     */
    public void begin()
    {
        exceptionSources.push(new ArrayList<>());
    }

    /**
     * End.
     *
     * @return the list, never be {@code null}
     */
    public List<CfgVertex> end()
    {
        return exceptionSources.pop();
    }

    /**
     * Checks for handler.
     *
     * @return true, if successful
     */
    public boolean hasHandler()
    {
        return exceptionSources.peek() != null;
    }

    /**
     * Register.
     *
     * @param vertex the vertex, cannot be {@code null}
     */
    public void register(CfgVertex vertex)
    {
        if (vertex.getElement().isPresent() && canThrow(vertex.getElement().get()))
        {
            List<CfgVertex> current = exceptionSources.peek();
            if (current != null)
                current.add(vertex);
        }
    }

    /**
     * Flush to.
     *
     * @param frontier the frontier, cannot be {@code null}
     * @param sources the sources, cannot be {@code null}
     */
    public void flushTo(CfgBuildFlowFrontier frontier, List<CfgVertex> sources)
    {
        for (CfgVertex source : sources)
            frontier.addPendingEdge(source, CfgEdgeType.EXCEPTION);
    }

    public boolean canThrow(EObject element)
    {
        if (element instanceof Conditional)
            return true;

        if (!(element instanceof Statement statement))
            return false;

        return !(statement instanceof BreakStatement || statement instanceof ContinueStatement
            || statement instanceof TryExceptStatement || statement instanceof IfPreprocessorStatement
            || (statement instanceof ReturnStatement returnStatement && returnStatement.getExpression() == null));
    }
}
