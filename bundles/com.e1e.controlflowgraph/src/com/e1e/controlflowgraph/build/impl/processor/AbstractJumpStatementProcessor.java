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

import com._1c.g5.v8.dt.bsl.model.Statement;
import com.e1e.controlflowgraph.build.ICfgElementProcessor;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;
import com.e1e.controlflowgraph.model.CfgVertex;

/**
 * The abstract processor for jump logic.
 * 
 * @author Artem Samohvalov
 */
public abstract class AbstractJumpStatementProcessor<T extends Statement>
    implements ICfgElementProcessor<T>
{
    protected void processJumpToExit(Statement statement, CfgBuildContext context)
    {
        CfgVertex vertex = context.addVertex(statement);
        context.getExitJumps().addPendingEdge(vertex);
        context.getFrontier().clearFlow();
    }
}
