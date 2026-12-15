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
package com.e1e.controlflowgraph.model;

/**
 * Control flow graph edge type.
 *
 * @author Artem Samohvalov
 */
public enum CfgEdgeType
{
    DIRECT,
    TRUE_BRANCH,
    FALSE_BRANCH,
    JUMP,
    EXCEPTION
}
