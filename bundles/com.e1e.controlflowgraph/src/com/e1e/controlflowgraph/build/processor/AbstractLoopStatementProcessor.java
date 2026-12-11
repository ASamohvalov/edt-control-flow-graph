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

import com._1c.g5.v8.dt.bsl.model.LoopStatement;
import com.e1e.controlflowgraph.build.CfgBuildContext;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;

/**
 * 
 * @author Artem Samohvalov
 */
public abstract class AbstractLoopStatementProcessor
    implements StatementProcessor
{
    protected void processLoop(LoopStatement loopStatement, CfgBuildContext context)
    {
        CfgVertex whileVertex = context.addVertex(loopStatement);

        CfgBuildContext truePath = context.fork();
        truePath.addPendingEdge(whileVertex, CfgEdgeType.TRUE_BRANCH);

        context.getBlockProcessor().process(loopStatement.getStatements(), truePath);

        truePath.connectLoopBack(whileVertex);

        context.clearFlow();
        context.addPendingEdge(whileVertex, CfgEdgeType.FALSE_BRANCH);
    }
}
