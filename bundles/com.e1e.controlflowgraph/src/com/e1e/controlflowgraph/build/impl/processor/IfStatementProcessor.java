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

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.ecore.EObject;

import com._1c.g5.v8.dt.bsl.model.Conditional;
import com._1c.g5.v8.dt.bsl.model.IfStatement;
import com.e1e.controlflowgraph.build.ICfgBlockProcessor;
import com.e1e.controlflowgraph.internal.BlockCollector;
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
    extends AbstractConditionalProcessor<IfStatement, Conditional>
{
    private final BlockCollector blockCollector;

    @Inject
    public IfStatementProcessor(Provider<ICfgBlockProcessor> blockProcessor, BlockCollector blockCollector)
    {
        super(blockProcessor);
        this.blockCollector = blockCollector;
    }

    @Override
    protected List<? extends Conditional> getParts(IfStatement ifStatement)
    {
        List<Conditional> parts = new ArrayList<>();
        parts.add(ifStatement.getIfPart());
        parts.addAll(ifStatement.getElsIfParts());
        return parts;
    }

    @Override
    protected List<? extends EObject> getPartElements(Conditional conditional)
    {
        return blockCollector.collect(conditional.getStatements());
    }

    @Override
    protected List<? extends EObject> getElseElements(IfStatement ifStatement)
    {
        return blockCollector.collect(ifStatement.getElseStatements());
    }

    @Override
    protected boolean skipElement(IfStatement element)
    {
        return false;
    }
}
