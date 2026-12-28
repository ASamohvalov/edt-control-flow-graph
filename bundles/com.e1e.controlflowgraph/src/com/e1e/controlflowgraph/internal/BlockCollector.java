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
package com.e1e.controlflowgraph.internal;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.ecore.EObject;

import com._1c.g5.v8.dt.bsl.model.Block;
import com._1c.g5.v8.dt.bsl.model.DeclareStatement;
import com._1c.g5.v8.dt.bsl.model.Preprocessor;
import com._1c.g5.v8.dt.bsl.model.PreprocessorItem;
import com._1c.g5.v8.dt.bsl.model.PreprocessorItemDeclareStatement;
import com._1c.g5.v8.dt.bsl.model.PreprocessorItemStatements;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com.google.inject.Singleton;

/**
 * The block collector.
 * 
 * @author Artem Samohvalov
 */
@Singleton
public class BlockCollector
{

    /**
     * Collect the block elements.
     *
     * @param block the block, can be {@code null}
     * @return the list, never be {@code null}
     */
    public List<EObject> collect(Block block)
    {
        if (block == null)
            return List.of();

        List<EObject> result = new ArrayList<>();

        collectElements(block.getDeclareStatements(), result);
        collectElements(block.getStatements(), result);

        return result;
    }

    /**
     * Collect the block elements.
     *
     * @param elements the elements, cannot be {@code null}
     * @return the list, never be {@code null}
     */
    public List<EObject> collect(List<? extends EObject> elements)
    {
        List<EObject> result = new ArrayList<>();
        collectElements(elements, result);
        return result;
    }

    /**
     * Collect the preprocessor item elements.
     *
     * @param item the item, can be {@code null}
     */
    public List<EObject> collectItem(PreprocessorItem item)
    {
        if (item == null)
            return List.of();

        List<EObject> result = new ArrayList<>();

        if (item instanceof PreprocessorItemStatements statements)
        {
            collectElements(statements.getStatements(), result);
        }
        if (item instanceof PreprocessorItemDeclareStatement declarations)
        {
            collectElements(declarations.getDeclareStatements(), result);
        }

        return result;
    }

    private void collectElements(List<? extends EObject> elements, List<EObject> result)
    {
        for (EObject element : elements)
        {
            if (element instanceof Preprocessor preprocessor)
            {
                result.add(preprocessor);
                result.addAll(collectItem(preprocessor.getItemAfter()));
            }
            else if (element instanceof Statement || element instanceof DeclareStatement)
            {
                result.add(element);
            }
        }
    }
}
