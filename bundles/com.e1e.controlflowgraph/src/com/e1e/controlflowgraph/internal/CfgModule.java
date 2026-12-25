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
package com.e1e.controlflowgraph.internal;

import com.e1e.controlflowgraph.build.ICfgBlockProcessor;
import com.e1e.controlflowgraph.build.IStatementProcessorRegistry;
import com.e1e.controlflowgraph.build.impl.CfgBlockProcessorImpl;
import com.e1e.controlflowgraph.build.impl.StatementProcessorRegistryImpl;
import com.google.inject.AbstractModule;

/**
 * Guice bindings of the control flow graph bundle.
 *
 * @author Artem Samohvalov
 */
public class CfgModule
    extends AbstractModule
{
    @Override
    protected void configure()
    {
        bind(IStatementProcessorRegistry.class).to(StatementProcessorRegistryImpl.class);
        bind(ICfgBlockProcessor.class).to(CfgBlockProcessorImpl.class);
    }
}
