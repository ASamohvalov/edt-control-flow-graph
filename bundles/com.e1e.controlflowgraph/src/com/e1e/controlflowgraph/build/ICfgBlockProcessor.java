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

import java.util.Collection;

import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;

/**
 * The Interface ICfgBlockProcessor.
 *
 * @author Artem Samohvalov
 */
public interface ICfgBlockProcessor
{

    /**
     * Process.
     *
     * @param method the method, can be {@code null}
     * @param context the context
     */
    void process(Method method, CfgBuildContext context);

    /**
     * Process.
     *
     * @param statements the statements, cannot be {@code null}
     * @param context the context
     */
    void process(Collection<? extends Statement> statements, CfgBuildContext context);
}
