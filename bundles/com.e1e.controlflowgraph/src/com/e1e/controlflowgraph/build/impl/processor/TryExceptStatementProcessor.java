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

import java.util.List;

import com._1c.g5.v8.dt.bsl.model.Statement;
import com._1c.g5.v8.dt.bsl.model.TryExceptStatement;
import com.e1e.controlflowgraph.build.ICfgBlockProcessor;
import com.e1e.controlflowgraph.build.ICfgStatementProcessor;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;

/**
 * Processor of the Try-Except statement.
 *
 * @author Artem Samohvalov
 */
@Singleton
public class TryExceptStatementProcessor
    implements ICfgStatementProcessor
{
    private final Provider<ICfgBlockProcessor> blockProcessor;

    @Inject
    public TryExceptStatementProcessor(Provider<ICfgBlockProcessor> blockProcessor)
    {
        this.blockProcessor = blockProcessor;
    }

    @Override
    public void process(Statement statement, CfgBuildContext context)
    {
        TryExceptStatement tryExceptStatement = (TryExceptStatement)statement;

        context.addVertex(tryExceptStatement);

        context.getExceptionContext().begin();
        blockProcessor.get().process(tryExceptStatement.getTryStatements(), context);
        List<CfgVertex> trySources = context.getExceptionContext().end();

        CfgBuildContext normalPath = context.fork();
        normalPath.getFrontier().mergeFrom(context.getFrontier());

        CfgBuildContext exceptPath = context.fork();
        context.getExceptionContext().flushTo(exceptPath.getFrontier(), trySources);
        blockProcessor.get().process(tryExceptStatement.getExceptStatements(), exceptPath);

        context.getFrontier().clearFlow();
        context.getFrontier().mergeFrom(normalPath.getFrontier());
        context.getFrontier().mergeFrom(exceptPath.getFrontier());
    }
}
