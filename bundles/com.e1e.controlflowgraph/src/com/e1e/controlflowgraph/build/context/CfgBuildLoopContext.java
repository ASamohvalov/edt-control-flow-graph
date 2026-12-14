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
import java.util.Optional;

import com.e1e.controlflowgraph.model.CfgVertex;

/**
 * The build loop context
 * 
 * @author Artem Samohvalov
 */
public class CfgBuildLoopContext
{
    private final Deque<LoopFrame> frames = new ArrayDeque<>();

    public void enter(CfgVertex loopVertex)
    {
        frames.push(new LoopFrame(loopVertex));
    }

    public List<CfgVertex> exit()
    {
        return frames.pop().breakSources();
    }

    public Optional<CfgVertex> getContinueTarget()
    {
        LoopFrame frame = frames.peek();
        return frame == null ? Optional.empty() : Optional.of(frame.loopVertex());
    }

    public void addBreakSource(CfgVertex vertex)
    {
        LoopFrame frame = frames.peek();
        if (frame != null)
            frame.breakSources().add(vertex);
    }

    private record LoopFrame(CfgVertex loopVertex, List<CfgVertex> breakSources)
    {
        LoopFrame(CfgVertex loopVertex)
        {
            this(loopVertex, new ArrayList<>());
        }
    }
}
