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

import org.eclipse.emf.ecore.EObject;

import com.e1e.controlflowgraph.build.ICfgBlockProcessor;
import com.e1e.controlflowgraph.build.ICfgElementProcessor;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.google.inject.Provider;

/**
 * The abstract processor for conditional.
 * 
 * @author Artem Samohvalov
 */
public abstract class AbstractConditionalProcessor<T extends EObject, P extends EObject>
    implements ICfgElementProcessor<T>
{
    private final Provider<ICfgBlockProcessor> blockProcessor;

    protected AbstractConditionalProcessor(Provider<ICfgBlockProcessor> blockProcessor)
    {
        this.blockProcessor = blockProcessor;
    }

    @Override
    public final void process(T conditionalStatement, CfgBuildContext context)
    {
        if (skipElement(conditionalStatement))
            return;

        CfgBuildContext exitContext = context.fork();

        CfgBuildContext falsePath = context;
        for (P part : getParts(conditionalStatement))
        {
            falsePath = processPart(part, falsePath, exitContext);
        }

        List<? extends EObject> elseElements = getElseElements(conditionalStatement);
        if (!elseElements.isEmpty())
        {
            blockProcessor.get().process(elseElements, falsePath);
        }

        exitContext.getFrontier().mergeFrom(falsePath.getFrontier());
        context.getFrontier().clearFlow();
        context.getFrontier().mergeFrom(exitContext.getFrontier());
    }

    /**
     * Skip element.
     *
     * @param element the element, cannot be @{code null}
     * @return true, if successful
     */
    protected abstract boolean skipElement(T element);

    /**
     * Returns the if-part followed by the els-if parts in the source order.
     *
     * @param conditionalStatement the conditional statement, cannot be {@code null}
     * @return the parts, never be {@code null}
     */
    protected abstract List<? extends P> getParts(T conditionalStatement);

    /**
     * Returns the elements executed when the part predicate is true.
     *
     * @param part the conditional part, cannot be {@code null}
     * @return the elements, never be {@code null}
     */
    protected abstract List<? extends EObject> getPartElements(P part);

    /**
     * Returns the elements of the else part.
     *
     * @param conditionalStatement the conditional statement, cannot be {@code null}
     * @return the elements, empty when there is no else part
     */
    protected abstract List<? extends EObject> getElseElements(T conditionalStatement);

    private CfgBuildContext processPart(P part, CfgBuildContext conditionalPath, CfgBuildContext exitPath)
    {
        CfgVertex conditionalVertex = conditionalPath.addVertex(part);

        CfgBuildContext truePath = conditionalPath.fork();
        truePath.getFrontier().addPendingEdge(conditionalVertex, CfgEdgeType.TRUE_BRANCH);
        blockProcessor.get().process(getPartElements(part), truePath);
        exitPath.getFrontier().mergeFrom(truePath.getFrontier());

        CfgBuildContext falsePath = conditionalPath.fork();
        falsePath.getFrontier().addPendingEdge(conditionalVertex, CfgEdgeType.FALSE_BRANCH);
        return falsePath;
    }
}
