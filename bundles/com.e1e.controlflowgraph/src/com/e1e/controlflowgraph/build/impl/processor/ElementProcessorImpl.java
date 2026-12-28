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

import org.eclipse.emf.ecore.EObject;

import com.e1e.controlflowgraph.build.ICfgElementProcessor;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;

/**
 * The processor for statement.
 * 
 * @author Artem Samohvalov
 */
public class ElementProcessorImpl
    implements ICfgElementProcessor<EObject>
{

    @Override
    public void process(EObject element, CfgBuildContext context)
    {
        context.addVertex(element);
    }
}
