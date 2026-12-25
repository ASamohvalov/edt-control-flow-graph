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

import org.jgrapht.graph.DefaultEdge;

/**
 * Control flow graph edge.
 *
 * @author Artem Samohvalov
 */
public class CfgEdge
    extends DefaultEdge
{
    private static final long serialVersionUID = 1L;

    private CfgEdgeType type;

    /**
     * Instantiates a new cfg edge.
     *
     * @param type the type, cannot be {@code null}
     */
    public CfgEdge(CfgEdgeType type)
    {
        this.type = type;
    }

    /**
     * Gets the type.
     *
     * @return the type, never be {@code null}
     */
    public CfgEdgeType getType()
    {
        return type;
    }

    /**
     * Sets the type.
     *
     * @param type the new type, cannot be {@code null}
     */
    public void setType(CfgEdgeType type)
    {
        this.type = type;
    }
}
