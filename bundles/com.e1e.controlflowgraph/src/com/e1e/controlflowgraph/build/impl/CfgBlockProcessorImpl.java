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

import org.eclipse.emf.ecore.EObject;

import com._1c.g5.v8.dt.bsl.model.EmptyStatement;
import com._1c.g5.v8.dt.bsl.model.Method;
import com.e1e.controlflowgraph.build.ICfgBlockProcessor;
import com.e1e.controlflowgraph.build.ICfgElementProcessor;
import com.e1e.controlflowgraph.build.ICfgElementProcessorRegistry;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;
import com.e1e.controlflowgraph.internal.BlockCollector;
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
    private final ICfgElementProcessorRegistry registry;
    private final BlockCollector blockCollector;

    @Inject
    public CfgBlockProcessorImpl(ICfgElementProcessorRegistry registry, BlockCollector blockCollector)
    {
        this.registry = registry;
        this.blockCollector = blockCollector;
    }

    @Override
    public void process(Method method, CfgBuildContext context)
    {
        if (method == null)
            return;

        process(blockCollector.collect(method), context);
    }

    @Override
    public void process(Collection<? extends EObject> elements, CfgBuildContext context)
    {
        for (EObject element : elements)
        {
            if (element instanceof EmptyStatement)
                continue;

            ICfgElementProcessor<? super EObject> elementProcessor = registry.getProcessor(element);
            elementProcessor.process(element, context);
        }
    }
}
