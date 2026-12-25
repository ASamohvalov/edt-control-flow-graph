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

import com._1c.g5.v8.dt.bsl.model.ForEachStatement;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com.e1e.controlflowgraph.build.ICfgBlockProcessor;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;
import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;

/**
 * Processor of the For Each loop statement.
 *
 * @author Artem Samohvalov
 */
@Singleton
public class ForEachStatementProcessor
    extends AbstractLoopStatementProcessor
{
    @Inject
    public ForEachStatementProcessor(Provider<ICfgBlockProcessor> blockProcessor)
    {
        super(blockProcessor);
    }

    @Override
    public void process(Statement statement, CfgBuildContext context)
    {
        ForEachStatement forEachStatement = (ForEachStatement)statement;
        processLoop(forEachStatement, context);
    }
}
