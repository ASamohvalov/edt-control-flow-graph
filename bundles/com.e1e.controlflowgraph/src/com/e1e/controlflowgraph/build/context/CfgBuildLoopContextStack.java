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
import java.util.Deque;

/**
 * The Class CfgBuildLoopContextStack.
 *
 * @author Artem Samohvalov
 */
public class CfgBuildLoopContextStack
{
    private final Deque<CfgBuildLoopContext> loopContexts = new ArrayDeque<>();

    /**
     * Gets the current loop context.
     *
     * @return the current loop context
     */
    public CfgBuildLoopContext peek()
    {
        return loopContexts.peek();
    }

    /**
     * Copy.
     *
     * @return the cfg build loop context stack, never be {@code null}
     */
    public CfgBuildLoopContextStack copy()
    {
        CfgBuildLoopContextStack loopContextStack = new CfgBuildLoopContextStack();
        loopContextStack.loopContexts.addAll(loopContexts);
        return loopContextStack;
    }

    /**
     * Push loop context.
     *
     * @param loopContext the loop context
     */
    public void push(CfgBuildLoopContext loopContext)
    {
        loopContexts.push(loopContext);
    }

    /**
     * Pop loop context.
     */
    public void pop()
    {
        loopContexts.pop();
    }
}
