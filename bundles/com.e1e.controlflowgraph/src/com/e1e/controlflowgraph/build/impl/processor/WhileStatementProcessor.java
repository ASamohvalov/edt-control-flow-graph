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

import com.e1e.controlflowgraph.build.ICfgBlockProcessor;
import com.e1e.controlflowgraph.internal.BlockCollector;
import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;

/**
 * Processor of the While loop statement.
 *
 * @author Artem Samohvalov
 */
@Singleton
public class WhileStatementProcessor
    extends AbstractLoopStatementProcessor
{
    @Inject
    public WhileStatementProcessor(Provider<ICfgBlockProcessor> blockProcessor, BlockCollector blockCollector)
    {
        super(blockProcessor, blockCollector);
    }
}
