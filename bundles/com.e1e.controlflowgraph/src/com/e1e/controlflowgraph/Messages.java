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
package com.e1e.controlflowgraph;

import org.eclipse.osgi.util.NLS;

/**
 * Localization.
 *
 * @author Artem Samohvalov
 */
final class Messages
{
    private static final String BUNDLE_NAME = "com.e1e.controlflowgraph.messages"; //$NON-NLS-1$

    public static String ExampleCheck_Title;
    public static String ExampleCheck_Name_of_method__0__should_start_with_capital_letter;

    static
    {
        // initialize resource bundle
        NLS.initializeMessages(BUNDLE_NAME, Messages.class);
    }

    private Messages()
    {
    }
}
