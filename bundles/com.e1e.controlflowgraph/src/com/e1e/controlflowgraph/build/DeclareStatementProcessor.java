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

import com._1c.g5.v8.dt.bsl.model.DeclareStatement;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;

/**
 * The Class DeclareStatementProcessor.
 *
 * @author Artem Samohvalov
 */
public class DeclareStatementProcessor
{

    /**
     * Process.
     *
     * @param declareStatement the declare statement, cannot be {@code null}
     * @param context the context, cannot be {@code null}
     */
    public void process(DeclareStatement declareStatement, CfgBuildContext context)
    {
        context.addVertex(declareStatement);
    }

}
