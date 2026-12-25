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

import java.util.HashMap;
import java.util.Map;

import com._1c.g5.v8.dt.bsl.model.BreakStatement;
import com._1c.g5.v8.dt.bsl.model.ContinueStatement;
import com._1c.g5.v8.dt.bsl.model.ForEachStatement;
import com._1c.g5.v8.dt.bsl.model.ForStatement;
import com._1c.g5.v8.dt.bsl.model.IfPreprocessorStatement;
import com._1c.g5.v8.dt.bsl.model.IfStatement;
import com._1c.g5.v8.dt.bsl.model.RaiseStatement;
import com._1c.g5.v8.dt.bsl.model.ReturnStatement;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com._1c.g5.v8.dt.bsl.model.TryExceptStatement;
import com._1c.g5.v8.dt.bsl.model.WhileStatement;
import com.e1e.controlflowgraph.build.IStatementProcessorRegistry;
import com.e1e.controlflowgraph.build.ICfgStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.BreakStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.ContinueStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.ForEachStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.ForStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.IfPreprocessorStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.IfStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.RaiseStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.ReturnStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.StatementProcessorImpl;
import com.e1e.controlflowgraph.build.impl.processor.TryExceptStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.WhileStatementProcessor;
import com.google.inject.Inject;
import com.google.inject.Singleton;

/**
 * Registry of statement processors.
 *
 * @author Artem Samohvalov
 */
@Singleton
public class StatementProcessorRegistryImpl
    implements IStatementProcessorRegistry
{
    private final Map<Class<? extends Statement>, ICfgStatementProcessor> PROCESSORS = new HashMap<>();
    private final StatementProcessorImpl defaultProcessor;

    @Inject
    public StatementProcessorRegistryImpl(IfStatementProcessor ifProcessor,
        IfPreprocessorStatementProcessor ifPreprocessorProcessor, TryExceptStatementProcessor tryExceptProcessor,
        BreakStatementProcessor breakProcessor, ReturnStatementProcessor returnProcessor,
        RaiseStatementProcessor raiseProcessor, ContinueStatementProcessor continueProcessor,
        ForEachStatementProcessor forEachProcessor, ForStatementProcessor forProcessor,
        WhileStatementProcessor whileProcessor, StatementProcessorImpl statementProcessorImpl)
    {
        set(IfStatement.class, ifProcessor);
        set(IfPreprocessorStatement.class, ifPreprocessorProcessor);
        set(TryExceptStatement.class, tryExceptProcessor);
        set(BreakStatement.class, breakProcessor);
        set(ReturnStatement.class, returnProcessor);
        set(RaiseStatement.class, raiseProcessor);
        set(ContinueStatement.class, continueProcessor);
        set(ForEachStatement.class, forEachProcessor);
        set(ForStatement.class, forProcessor);
        set(WhileStatement.class, whileProcessor);

        defaultProcessor = statementProcessorImpl;
    }

    /**
     * Gets the processor.
     *
     * @param statement the statement, can be {@code null}
     * @return the processor, never be {@code null}
     */
    @Override
    public ICfgStatementProcessor getProcessor(Statement statement)
    {
        if (statement == null)
            return defaultProcessor;

        return getProcessor(statement.getClass());
    }

    /**
     * Gets the processor.
     *
     * @param clazz the class extends Statement, can be {@code null}
     * @return the processor, never be {@code null}
     */
    @Override
    public ICfgStatementProcessor getProcessor(Class<? extends Statement> clazz)
    {
        if (clazz == null)
            return defaultProcessor;

        ICfgStatementProcessor bestProcessor = defaultProcessor;
        Class<?> bestClass = null;

        for (Map.Entry<Class<? extends Statement>, ICfgStatementProcessor> entry : PROCESSORS.entrySet())
        {
            Class<? extends Statement> registeredClass = entry.getKey();

            if (!registeredClass.isAssignableFrom(clazz))
                continue;

            if (bestClass == null || bestClass.isAssignableFrom(registeredClass))
            {
                bestClass = registeredClass;
                bestProcessor = entry.getValue();
            }
        }

        return bestProcessor;
    }

    private <T extends Statement> void set(Class<T> statementClass, ICfgStatementProcessor processor)
    {
        PROCESSORS.put(statementClass, processor);
    }
}
