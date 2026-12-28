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

import com._1c.g5.v8.dt.bsl.model.RaiseStatement;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;
import com.google.inject.Singleton;

/**
 * Processor of the Raise statement.
 *
 * @author Artem Samohvalov
 */
@Singleton
public class RaiseStatementProcessor
    extends AbstractJumpStatementProcessor<RaiseStatement>
{
    @Override
    public void process(RaiseStatement statement, CfgBuildContext context)
    {
        if (!context.getExceptionContext().hasHandler())
        {
            processJumpToExit(statement, context);
            return;
        }

        context.addVertex(statement);
        context.getFrontier().clearFlow();
    }
}
