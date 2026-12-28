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

/**
 * The Interface IStatementProcessorRegistry.
 *
 * @author Artem Samohvalov
 */
public interface ICfgElementProcessorRegistry
{

    /**
     * Gets the processor.
     *
     * @param statement the statement, can be {@code null}
     * @return the processor, never be {@code null}
     */
    <T extends EObject> ICfgElementProcessor<? super T> getProcessor(EObject element);

    /**
     * Gets the processor.
     *
     * @param clazz the class extends Statement, can be {@code null}
     * @return the processor, never be {@code null}
     */
    <T extends EObject> ICfgElementProcessor<? super T> getProcessor(Class<T> element);
}
