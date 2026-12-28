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

import org.eclipse.emf.ecore.EObject;

import com.e1e.controlflowgraph.build.context.CfgBuildContext;

/**
 * Base statement processor used when building a control flow graph.
 *
 * @author Artem Samohvalov
 */
public interface ICfgElementProcessor<T extends EObject>
{
    /**
     * Processes the statement.
     *
     * @param statement the statement to process, cannot be {@code null}
     * @param context the build context, cannot be {@code null}
     */
    void process(T element, CfgBuildContext context);
}
