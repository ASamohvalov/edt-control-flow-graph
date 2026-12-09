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

import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * 
 * @author Artem Samohvalov
 */
public class CfgBuildContext
{
    private final ControlFlowGraph controlFlowGraph;
    private CfgVertex currentVertex;

    public CfgBuildContext(ControlFlowGraph controlFlowGraph)
    {
        this.controlFlowGraph = controlFlowGraph;
    }

    public ControlFlowGraph getControlFlowGraph()
    {
        return controlFlowGraph;
    }

    public CfgVertex getCurrentVertex()
    {
        return currentVertex;
    }

    public void setCurrentVertex(CfgVertex currentVertex)
    {
        this.currentVertex = currentVertex;
    }

}
