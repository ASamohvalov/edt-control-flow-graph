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

import com._1c.g5.v8.dt.bsl.model.Statement;
import com.e1e.controlflowgraph.build.processor.StatementProcessor;

/**
 * The Interface IStatementProcessorRegistry.
 *
 * @author Artem Samohvalov
 */
public interface IStatementProcessorRegistry
{

    /**
     * Gets the processor.
     *
     * @param statement the statement, can be {@code null}
     * @return the processor, never be {@code null}
     */
    StatementProcessor getProcessor(Statement statement);

    /**
     * Gets the processor.
     *
     * @param clazz the class extends Statement, can be {@code null}
     * @return the processor, never be {@code null}
     */
    StatementProcessor getProcessor(Class<? extends Statement> statement);
}
