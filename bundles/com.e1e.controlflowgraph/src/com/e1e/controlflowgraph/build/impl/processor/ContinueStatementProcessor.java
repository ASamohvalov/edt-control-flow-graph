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
package com.e1e.controlflowgraph.build.impl.processor;

import com._1c.g5.v8.dt.bsl.model.ContinueStatement;
import com.e1e.controlflowgraph.build.ICfgElementProcessor;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;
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
    implements ICfgElementProcessor<ContinueStatement>
{
    @Override
    public void process(ContinueStatement statement, CfgBuildContext context)
    {
        CfgVertex continueVertex = context.addVertex(statement);

        context.getLoopContext()
            .getContinueTarget()
            .ifPresent(target -> context.getControlFlowGraph().addEdge(continueVertex, target, CfgEdgeType.JUMP));

        context.getFrontier().clearFlow();
    }

}
