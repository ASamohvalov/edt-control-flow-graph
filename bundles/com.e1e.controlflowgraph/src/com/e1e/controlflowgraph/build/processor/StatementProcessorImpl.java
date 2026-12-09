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
package com.e1e.controlflowgraph.build.processor;

import com._1c.g5.v8.dt.bsl.model.Statement;
import com.e1e.controlflowgraph.build.CfgBuildContext;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * 
 * @author Artem Samohvalov
 */
public class StatementProcessorImpl
    implements StatementProcessor
{

    @Override
    public void process(Statement statement, CfgBuildContext context)
    {
        ControlFlowGraph cfg = context.getControlFlowGraph();

        CfgVertex current = context.getCurrentVertex();
        CfgVertex next = cfg.addElementVertex(statement);

        if (current != null)
        {
            cfg.addEdge(current, next);
        }

        context.setCurrentVertex(next);
    }
}
