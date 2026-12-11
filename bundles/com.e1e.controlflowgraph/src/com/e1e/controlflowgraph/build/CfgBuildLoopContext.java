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

import java.util.ArrayList;
import java.util.List;

import com.e1e.controlflowgraph.model.CfgVertex;

/**
 * The build loop context
 * 
 * @author Artem Samohvalov
 */
public class CfgBuildLoopContext
{
    private final CfgVertex continueTarget;
    private final List<CfgVertex> breakSources = new ArrayList<>();

    /**
     * Instantiates a new cfg build loop context.
     *
     * @param continuneTarget the continune target, cannot be {@code null}
     */
    public CfgBuildLoopContext(CfgVertex continueTarget)
    {
        this.continueTarget = continueTarget;
    }

    /**
     * Gets the continune target.
     *
     * @return the continune target, never be {@code null}
     */
    public CfgVertex getContinueTarget()
    {
        return continueTarget;
    }

    /**
     * Gets the break sources.
     *
     * @return the break sources
     */
    public List<CfgVertex> getBreakSources()
    {
        return breakSources;
    }

    /**
     * Adds the break source.
     *
     * @param breakSource the break source, cannot be {@code null}
     */
    public void addBreakSource(CfgVertex breakSource)
    {
        breakSources.add(breakSource);
    }
}
