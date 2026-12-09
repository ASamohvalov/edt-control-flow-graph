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

import java.util.function.Supplier;

import org.jgrapht.graph.DirectedMultigraph;

/**
 * Control flow graph.
 *
 * @author Artem Samohvalov
 */
public class ControlFlowGraph
    extends DirectedMultigraph<CfgVertex, CfgEdge>
{
    private static final long serialVersionUID = -463549544931511305L;

    public ControlFlowGraph(Class<? extends CfgEdge> edgeClass)
    {
        super(edgeClass);
    }

    public ControlFlowGraph(Supplier<CfgVertex> vertexSupplier, Supplier<CfgEdge> edgeSupplier, boolean weighted)
    {
        super(vertexSupplier, edgeSupplier, weighted);
    }
}
