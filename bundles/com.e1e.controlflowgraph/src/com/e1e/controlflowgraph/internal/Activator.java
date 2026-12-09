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

import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;

import com.google.inject.Guice;
import com.google.inject.Injector;

/**
 * Plug-in activator. Owns the single injector of the bundle.
 *
 * @author Artem Samohvalov
 */
public class Activator
    implements BundleActivator
{
    private static Injector injector;

    @Override
    public void start(BundleContext context) throws Exception
    {
        injector = Guice.createInjector(new CfgModule());
    }

    @Override
    public void stop(BundleContext context) throws Exception
    {
        injector = null;
    }

    /**
     * Returns the injector of the plug-in.
     *
     * @return the injector, cannot be {@code null} while the bundle is started
     */
    public static Injector getInjector()
    {
        return injector;
    }
}
