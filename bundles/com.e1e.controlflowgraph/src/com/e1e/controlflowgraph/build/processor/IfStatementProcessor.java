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

import com._1c.g5.v8.dt.bsl.model.Conditional;
import com._1c.g5.v8.dt.bsl.model.IfStatement;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com.e1e.controlflowgraph.build.CfgBuildContext;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.google.inject.Singleton;

/**
 * 
 * @author Artem Samohvalov
 */
@Singleton
public class IfStatementProcessor
    implements StatementProcessor
{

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
            falsePath.getBlockProcessor().process(ifStatement.getElseStatements(), falsePath);
        }

        exitContext.mergeFrom(falsePath);
        context.clearFlow();
        context.mergeFrom(exitContext);
    }

    private CfgBuildContext processConditional(Conditional conditional, CfgBuildContext conditionalPath,
        CfgBuildContext exitPath)
    {
        CfgVertex conditionalVertex = conditionalPath.addVertex(conditional);

        CfgBuildContext truePath = conditionalPath.fork();
        truePath.addPendingEdge(conditionalVertex, CfgEdgeType.TRUE_BRANCH);

        truePath.getBlockProcessor().process(conditional.getStatements(), truePath);
        exitPath.mergeFrom(truePath);

        CfgBuildContext falsePath = conditionalPath.fork();
        falsePath.addPendingEdge(conditionalVertex, CfgEdgeType.FALSE_BRANCH);

        return falsePath;
    }
}
