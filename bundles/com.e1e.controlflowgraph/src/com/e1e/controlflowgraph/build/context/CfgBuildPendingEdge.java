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
package com.e1e.controlflowgraph.build.context;

import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;

/**
 * The Record for the pending edges.
 * 
 * @param source the source, cannot be {@code null}
 * @param type the type, cannot be {@code null}
 * 
 * @author Artem Samohvalov
 */
public record CfgBuildPendingEdge(CfgVertex source, CfgEdgeType type)
{
}
