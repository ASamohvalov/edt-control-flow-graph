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
import com.e1e.controlflowgraph.build.CfgBuildLoopContext;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.google.inject.Singleton;

/**
 * Processor of the Continue statement.
 *
 * @author Artem Samohvalov
 */
@Singleton
public class ContinueStatementProcessor
    extends AbstractJumpStatementProcessor
{
    @Override
    public void process(Statement statement, CfgBuildContext context)
    {
        CfgVertex continueVertex = context.addVertex(statement);

        CfgBuildLoopContext loop = context.getCurrentLoopContext();
        if (loop != null)
            context.getControlFlowGraph().addEdge(continueVertex, loop.getContinueTarget(), CfgEdgeType.JUMP);

        context.clearFlow();
    }

}
