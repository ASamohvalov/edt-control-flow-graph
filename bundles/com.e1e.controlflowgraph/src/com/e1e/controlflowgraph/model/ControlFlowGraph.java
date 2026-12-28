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

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import org.eclipse.emf.ecore.EObject;
import org.jgrapht.graph.DirectedPseudograph;

/**
 * Control flow graph.
 *
 * @author Artem Samohvalov
 */
public class ControlFlowGraph
    extends DirectedPseudograph<CfgVertex, CfgEdge>
{
    private static final long serialVersionUID = 1L;

    private final Map<EObject, CfgVertex> verticesByElement = new IdentityHashMap<>();

    private CfgVertex entry;
    private CfgVertex exit;

    /**
     * Instantiates a new control flow graph.
     *
     * @param edgeClass the edge class, cannot be {@code null}
     */
    public ControlFlowGraph()
    {
        super(CfgEdge.class);
    }

    /**
     * Instantiates a new control flow graph.
     *
     * @param vertexSupplier the vertex supplier, can be {@code null}
     * @param edgeSupplier the edge supplier, can be {@code null}
     * @param weighted the weighted, never be {@code null}
     */
    public ControlFlowGraph(Supplier<CfgVertex> vertexSupplier, Supplier<CfgEdge> edgeSupplier, boolean weighted)
    {
        super(vertexSupplier, edgeSupplier, weighted);
    }

    @Override
    public boolean addVertex(CfgVertex vertex)
    {
        Objects.requireNonNull(vertex);

        Optional<EObject> element = vertex.getElement();

        if (element.isPresent() && verticesByElement.containsKey(element.get()))
        {
            throw new IllegalArgumentException("Vertex for this EObject already exists");
        }

        boolean added = super.addVertex(vertex);

        if (added)
        {
            element.ifPresent(e -> verticesByElement.put(e, vertex));
        }

        return added;
    }

    @Override
    public boolean removeVertex(CfgVertex vertex)
    {
        boolean removed = super.removeVertex(vertex);

        if (removed)
        {
            vertex.getElement().ifPresent(element -> {
                if (verticesByElement.get(element) == vertex)
                {
                    verticesByElement.remove(element);
                }
            });
        }

        return removed;
    }

    /**
     * Gets the vertex.
     *
     * @param element the element, can be {@code null}
     * @return the vertex, never be {@code null}
     */
    public Optional<CfgVertex> getVertex(EObject element)
    {
        if (element == null)
            return Optional.empty();

        return Optional.ofNullable(verticesByElement.get(element));
    }

    /**
     * Gets the entry.
     *
     * @return the entry, never be {@code null}
     */
    public CfgVertex getEntry()
    {
        return entry;
    }

    /**
     * Sets the entry.
     *
     * @param entry the new entry, cannot be {@code null}
     */
    public void setEntry(CfgVertex entry)
    {
        this.entry = entry;
    }

    /**
     * Gets the exit.
     *
     * @return the exit, never be {@code null}
     */
    public CfgVertex getExit()
    {
        return exit;
    }

    /**
     * Sets the exit.
     *
     * @param exit the new exit, cannot be {@code null}
     */
    public void setExit(CfgVertex exit)
    {
        this.exit = exit;
    }

    /**
     * Adds the element vertex.
     *
     * @param element the element, cannot be {@code null}
     * @return the cfg vertex, never be {@code null}
     */
    public CfgVertex addElementVertex(EObject element)
    {
        return addElementVertex(element, CfgVertexType.AST_ELEMENT);
    }

    /**
     * Adds the element vertex.
     *
     * @param element the element, cannot be {@code null}
     * @param type the type, cannot be {@code null}
     * @return the cfg vertex, never be {@code null}
     */
    public CfgVertex addElementVertex(EObject element, CfgVertexType type)
    {
        CfgVertex vertex = new CfgVertex(type, element);
        addVertex(vertex);
        return vertex;
    }

    /**
     * Adds the element vertex.
     *
     * @param element the element, cannot be {@code null}
     * @param type the type, cannot be {@code null}
     * @return the cfg vertex, never be {@code null}
     */
    public CfgVertex addEmptyElementVertex(CfgVertexType type)
    {
        CfgVertex vertex = new CfgVertex(type);
        addVertex(vertex);
        return vertex;
    }

    /**
     * Adds the direct edge.
     *
     * @param source the source, cannot be {@code null}
     * @param target the target, cannot be {@code null}
     * @return the cfg edge, never be {@code null}
     */
    public CfgEdge addEdge(CfgVertex source, CfgVertex target)
    {
        return addEdge(source, target, CfgEdgeType.DIRECT);
    }

    /**
     * Adds the direct edge.
     *
     * @param source the source, cannot be {@code null}
     * @param target the target, cannot be {@code null}
     * @return the cfg edge, never be {@code null}
     */
    public CfgEdge addEdge(CfgVertex source, CfgVertex target, CfgEdgeType type)
    {
        CfgEdge edge = new CfgEdge(type);
        addEdge(source, target, edge);
        return edge;
    }
}
