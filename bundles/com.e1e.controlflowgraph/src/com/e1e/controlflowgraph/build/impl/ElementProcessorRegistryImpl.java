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

import org.eclipse.emf.ecore.EObject;

import com._1c.g5.v8.dt.bsl.model.BreakStatement;
import com._1c.g5.v8.dt.bsl.model.ContinueStatement;
import com._1c.g5.v8.dt.bsl.model.ForEachStatement;
import com._1c.g5.v8.dt.bsl.model.ForStatement;
import com._1c.g5.v8.dt.bsl.model.IfPreprocessor;
import com._1c.g5.v8.dt.bsl.model.IfStatement;
import com._1c.g5.v8.dt.bsl.model.RaiseStatement;
import com._1c.g5.v8.dt.bsl.model.RegionPreprocessor;
import com._1c.g5.v8.dt.bsl.model.ReturnStatement;
import com._1c.g5.v8.dt.bsl.model.TryExceptStatement;
import com._1c.g5.v8.dt.bsl.model.WhileStatement;
import com.e1e.controlflowgraph.build.ICfgElementProcessor;
import com.e1e.controlflowgraph.build.ICfgElementProcessorRegistry;
import com.e1e.controlflowgraph.build.impl.processor.BreakStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.ContinueStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.ElementProcessorImpl;
import com.e1e.controlflowgraph.build.impl.processor.ForEachStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.ForStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.IfPreprocessorProcessor;
import com.e1e.controlflowgraph.build.impl.processor.IfStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.RaiseStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.RegionPreprocessorProcessor;
import com.e1e.controlflowgraph.build.impl.processor.ReturnStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.TryExceptStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.WhileStatementProcessor;
import com.google.inject.Inject;
import com.google.inject.Singleton;

/**
 * Registry of element processors.
 *
 * @author Artem Samohvalov
 */
@Singleton
public class ElementProcessorRegistryImpl
    implements ICfgElementProcessorRegistry
{
    private final Map<Class<? extends EObject>, ICfgElementProcessor<?>> PROCESSORS = new HashMap<>();
    private final ElementProcessorImpl defaultProcessor;

    @Inject
    public ElementProcessorRegistryImpl(IfStatementProcessor ifProcessor,
        IfPreprocessorProcessor ifPreprocessorProcessor, TryExceptStatementProcessor tryExceptProcessor,
        BreakStatementProcessor breakProcessor, ReturnStatementProcessor returnProcessor,
        RaiseStatementProcessor raiseProcessor, ContinueStatementProcessor continueProcessor,
        ForEachStatementProcessor forEachProcessor, ForStatementProcessor forProcessor,
        WhileStatementProcessor whileProcessor, RegionPreprocessorProcessor regionPreprocessor,
        ElementProcessorImpl elementProcessorImpl)
    {
        set(IfStatement.class, ifProcessor);
        set(IfPreprocessor.class, ifPreprocessorProcessor);
        set(TryExceptStatement.class, tryExceptProcessor);
        set(BreakStatement.class, breakProcessor);
        set(ReturnStatement.class, returnProcessor);
        set(RaiseStatement.class, raiseProcessor);
        set(ContinueStatement.class, continueProcessor);
        set(ForEachStatement.class, forEachProcessor);
        set(ForStatement.class, forProcessor);
        set(WhileStatement.class, whileProcessor);
        set(RegionPreprocessor.class, regionPreprocessor);

        defaultProcessor = elementProcessorImpl;
    }

    /**
     * Gets the processor.
     *
     * @param statement the statement, can be {@code null}
     * @return the processor, never be {@code null}
     */
    @SuppressWarnings("unchecked")
    @Override
    public <T extends EObject> ICfgElementProcessor<? super T> getProcessor(EObject element)
    {
        if (element == null)
            return defaultProcessor;

        return getProcessor((Class<T>)element.getClass());
    }

    /**
     * Gets the processor.
     *
     * @param clazz the class extends Statement, can be {@code null}
     * @return the processor, never be {@code null}
     */
    @Override
    public <T extends EObject> ICfgElementProcessor<? super T> getProcessor(Class<T> clazz)
    {
        if (clazz == null)
            return defaultProcessor;

        Class<?> bestClass = null;
        ICfgElementProcessor<?> bestProcessor = defaultProcessor;

        for (Map.Entry<Class<? extends EObject>, ICfgElementProcessor<?>> entry : PROCESSORS.entrySet())
        {
            Class<? extends EObject> registeredClass = entry.getKey();

            if (!registeredClass.isAssignableFrom(clazz))
                continue;

            if (bestClass == null || bestClass.isAssignableFrom(registeredClass))
            {
                bestClass = registeredClass;
                bestProcessor = entry.getValue();
            }
        }

        return cast(bestProcessor);
    }

    private <T extends EObject> void set(Class<T> statementClass, ICfgElementProcessor<? super T> processor)
    {
        PROCESSORS.put(statementClass, processor);
    }

    @SuppressWarnings("unchecked")
    private <T extends EObject> ICfgElementProcessor<? super T> cast(ICfgElementProcessor<?> processor)
    {
        return (ICfgElementProcessor<? super T>)processor;
    }
}
