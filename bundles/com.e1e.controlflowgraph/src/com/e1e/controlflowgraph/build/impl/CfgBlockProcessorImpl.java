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
package com.e1e.controlflowgraph.build.impl;

import java.util.Collection;

import com._1c.g5.v8.dt.bsl.model.DeclareStatement;
import com._1c.g5.v8.dt.bsl.model.EmptyStatement;
import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com.e1e.controlflowgraph.build.DeclareStatementProcessor;
import com.e1e.controlflowgraph.build.ICfgBlockProcessor;
import com.e1e.controlflowgraph.build.IStatementProcessorRegistry;
import com.e1e.controlflowgraph.build.ICfgStatementProcessor;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;
import com.google.inject.Inject;
import com.google.inject.Singleton;

/**
 * The Class BlockProcessor.
 *
 * @author Artem Samohvalov
 */
@Singleton
public class CfgBlockProcessorImpl
    implements ICfgBlockProcessor
{
    private final IStatementProcessorRegistry registry;
    private final DeclareStatementProcessor declareProcessor;

    @Inject
    public CfgBlockProcessorImpl(IStatementProcessorRegistry registry, DeclareStatementProcessor declareProcessor)
    {
        this.registry = registry;
        this.declareProcessor = declareProcessor;
    }

    @Override
    public void process(Method method, CfgBuildContext context)
    {
        if (method == null)
            return;

        for (DeclareStatement declaration : method.getDeclareStatements())
            declareProcessor.process(declaration, context);

        process(method.getStatements(), context);
    }

    @Override
    public void process(Collection<? extends Statement> statements, CfgBuildContext context)
    {
        for (Statement statement : statements)
        {
            if (statement instanceof EmptyStatement)
                continue;

            ICfgStatementProcessor statementProcessor = registry.getProcessor(statement.getClass());
            statementProcessor.process(statement, context);
        }
    }
}
