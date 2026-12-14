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

import java.util.Collection;

import com._1c.g5.v8.dt.bsl.model.EmptyStatement;
import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;
import com.e1e.controlflowgraph.build.processor.StatementProcessor;
import com.google.inject.Inject;
import com.google.inject.Singleton;

/**
 * The Class BlockProcessor.
 *
 * @author Artem Samohvalov
 */
@Singleton
public class BlockProcessor
{
    private final IStatementProcessorRegistry registry;

    @Inject
    public BlockProcessor(IStatementProcessorRegistry registry)
    {
        this.registry = registry;
    }

    /**
     * Process.
     *
     * @param method the method, can be {@code null}
     */
    public void process(Method method, CfgBuildContext context)
    {
        if (method == null)
            return;

        process(method.allStatements(), context);
    }

    /**
     * Process.
     *
     * @param statements the statements, cannot be {@code null}
     */
    public void process(Collection<Statement> statements, CfgBuildContext context)
    {
        for (Statement statement : statements)
        {
            if (statement instanceof EmptyStatement)
                continue;

            StatementProcessor statementProcessor = registry.getProcessor(statement.getClass());
            statementProcessor.process(statement, context);
        }
    }
}
