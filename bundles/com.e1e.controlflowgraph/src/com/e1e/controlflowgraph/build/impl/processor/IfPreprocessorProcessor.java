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

import com._1c.g5.v8.dt.bsl.model.IfPreprocessor;
import com._1c.g5.v8.dt.bsl.model.IfPreprocessorDeclareStatement;
import com._1c.g5.v8.dt.bsl.model.IfPreprocessorStatement;
import com._1c.g5.v8.dt.bsl.model.PreprocessorConditional;
import com._1c.g5.v8.dt.bsl.model.PreprocessorIfConditional;
import com.e1e.controlflowgraph.build.ICfgBlockProcessor;
import com.e1e.controlflowgraph.internal.BlockCollector;
import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;

/**
 * Preprocessor of condition statements.
 *
 * @author Artem Samohvalov
 */
@Singleton
public class IfPreprocessorProcessor
    extends AbstractConditionalProcessor<IfPreprocessor, PreprocessorIfConditional>
{
    private final BlockCollector blockCollector;

    @Inject
    public IfPreprocessorProcessor(Provider<ICfgBlockProcessor> blockProcessor, BlockCollector blockCollector)
    {
        super(blockProcessor);
        this.blockCollector = blockCollector;
    }

    @Override
    protected List<? extends PreprocessorIfConditional> getParts(IfPreprocessor ifPreprocessor)
    {
        List<PreprocessorIfConditional> parts = new ArrayList<>();
        parts.add(ifPreprocessor.getIfPart());
        parts.addAll(ifPreprocessor.getElsIfParts());
        return parts;
    }

    @Override
    protected List<? extends EObject> getPartElements(PreprocessorIfConditional part)
    {
        return blockCollector.collectItem(part.getItem());
    }

    @Override
    protected List<? extends EObject> getElseElements(IfPreprocessor ifPreprocessor)
    {
        PreprocessorConditional elseElement = ifPreprocessor.getElseElement();
        if (elseElement == null)
            return List.of();

        return blockCollector.collectItem(elseElement.getItem());
    }

    @Override
    protected boolean skipElement(IfPreprocessor element)
    {
        return !(element instanceof IfPreprocessorStatement || element instanceof IfPreprocessorDeclareStatement);
    }
}
