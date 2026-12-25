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

import com._1c.g5.v8.dt.bsl.model.Conditional;
import com._1c.g5.v8.dt.bsl.model.IfStatement;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com.e1e.controlflowgraph.build.ICfgBlockProcessor;
import com.e1e.controlflowgraph.build.ICfgStatementProcessor;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;

/**
 * The processor for the IfStatement.
 * 
 * @author Artem Samohvalov
 */
@Singleton
public class IfStatementProcessor
    implements ICfgStatementProcessor
{
    private Provider<ICfgBlockProcessor> blockProcessor;

    @Inject
    public IfStatementProcessor(Provider<ICfgBlockProcessor> blockProcessor)
    {
        this.blockProcessor = blockProcessor;
    }

    @Override
    public void process(Statement statement, CfgBuildContext context)
    {
        IfStatement ifStatement = (IfStatement)statement;

        CfgBuildContext exitContext = context.fork();
        CfgBuildContext falsePath = processConditional(ifStatement.getIfPart(), context, exitContext);

        for (Conditional elsif : ifStatement.getElsIfParts())
        {
            falsePath = processConditional(elsif, falsePath, exitContext);
        }

        if (!ifStatement.getElseStatements().isEmpty())
        {
            blockProcessor.get().process(ifStatement.getElseStatements(), falsePath);
        }

        exitContext.getFrontier().mergeFrom(falsePath.getFrontier());
        context.getFrontier().clearFlow();
        context.getFrontier().mergeFrom(exitContext.getFrontier());
    }

    private CfgBuildContext processConditional(Conditional conditional, CfgBuildContext conditionalPath,
        CfgBuildContext exitPath)
    {
        CfgVertex conditionalVertex = conditionalPath.addVertex(conditional);

        CfgBuildContext truePath = conditionalPath.fork();
        truePath.getFrontier().addPendingEdge(conditionalVertex, CfgEdgeType.TRUE_BRANCH);

        blockProcessor.get().process(conditional.getStatements(), truePath);
        exitPath.getFrontier().mergeFrom(truePath.getFrontier());

        CfgBuildContext falsePath = conditionalPath.fork();
        falsePath.getFrontier().addPendingEdge(conditionalVertex, CfgEdgeType.FALSE_BRANCH);

        return falsePath;
    }
}
