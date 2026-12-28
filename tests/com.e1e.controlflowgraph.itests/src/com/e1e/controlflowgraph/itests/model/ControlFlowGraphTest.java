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
package com.e1e.controlflowgraph.itests.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EcoreFactory;
import org.junit.Before;
import org.junit.Test;

import com.e1e.controlflowgraph.model.CfgEdge;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.CfgVertexType;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The test for {@link ControlFlowGraph}
 *
 * @author Artem Samohvalov
 */
public class ControlFlowGraphTest
{
    private ControlFlowGraph graph;

    @Before
    public void setUp()
    {
        graph = new ControlFlowGraph();
    }

    @Test
    public void testAddElementVertex()
    {
        EObject element = element();

        CfgVertex vertex = graph.addElementVertex(element);

        assertEquals(CfgVertexType.AST_ELEMENT, vertex.getType());
        assertSame(element, vertex.getElement().orElse(null));
        assertTrue(graph.containsVertex(vertex));
    }

    @Test
    public void testAddEmptyElementVertex()
    {
        CfgVertex vertex = graph.addEmptyElementVertex(CfgVertexType.ENTRY);

        assertEquals(CfgVertexType.ENTRY, vertex.getType());
        assertFalse(vertex.getElement().isPresent());
        assertTrue(graph.containsVertex(vertex));
    }

    @Test
    public void testGetVertex()
    {
        EObject element = element();
        CfgVertex vertex = graph.addElementVertex(element);

        assertSame(vertex, graph.getVertex(element).orElse(null));
    }

    @Test
    public void testGetVertexForUnknownElement()
    {
        graph.addElementVertex(element());

        assertFalse("Unknown element must not produce a vertex", graph.getVertex(element()).isPresent());
    }

    @Test
    public void testGetVertexForNull()
    {
        graph.addEmptyElementVertex(CfgVertexType.ENTRY);

        assertFalse(graph.getVertex(null).isPresent());
    }

    @Test
    public void testAddElementVertexRejectsDuplicatedElement()
    {
        EObject element = element();
        CfgVertex vertex = graph.addElementVertex(element);

        try
        {
            graph.addElementVertex(element);
            fail("Duplicated element vertex must be rejected");
        }
        catch (IllegalArgumentException e)
        {
            // expected
        }

        assertEquals("The graph must stay unchanged", 1, graph.vertexSet().size());
        assertSame("The original vertex must stay resolvable", vertex, graph.getVertex(element).orElse(null));
    }

    @Test
    public void testRemoveVertexUnregistersElement()
    {
        EObject element = element();
        CfgVertex vertex = graph.addElementVertex(element);

        graph.removeVertex(vertex);

        assertTrue(graph.vertexSet().isEmpty());
        assertFalse("Removed vertex must not be resolvable by element", graph.getVertex(element).isPresent());
    }

    @Test
    public void testElementCanBeAddedAgainAfterRemoval()
    {
        EObject element = element();
        graph.removeVertex(graph.addElementVertex(element));

        CfgVertex newVertex = graph.addElementVertex(element);

        assertSame("The index must be restored after removal", newVertex, graph.getVertex(element).orElse(null));
    }

    @Test
    public void testEmptyVerticesAreNotIndexed()
    {
        CfgVertex first = graph.addEmptyElementVertex(CfgVertexType.ENTRY);
        CfgVertex second = graph.addEmptyElementVertex(CfgVertexType.ENTRY);

        assertNotSame(first, second);
        assertEquals("Vertices without an element must not conflict", 2, graph.vertexSet().size());
    }

    @Test
    public void testGetVertexDoesNotCreateVertices()
    {
        graph.getVertex(element());

        assertTrue(graph.vertexSet().isEmpty());
    }

    @Test
    public void testAddEdgeDefaultsToDirect()
    {
        CfgVertex source = graph.addElementVertex(element());
        CfgVertex target = graph.addElementVertex(element());

        CfgEdge edge = graph.addEdge(source, target);

        assertEquals(CfgEdgeType.DIRECT, edge.getType());
        assertSame(edge, graph.getEdge(source, target));
    }

    @Test
    public void testAddEdgeWithExplicitType()
    {
        CfgVertex source = graph.addElementVertex(element());
        CfgVertex target = graph.addElementVertex(element());

        CfgEdge edge = graph.addEdge(source, target, CfgEdgeType.TRUE_BRANCH);

        assertEquals(CfgEdgeType.TRUE_BRANCH, edge.getType());
        assertEquals(1, graph.getAllEdges(source, target).size());
    }

    @Test
    public void testParallelEdgesAreAllowed()
    {
        CfgVertex source = graph.addElementVertex(element());
        CfgVertex target = graph.addElementVertex(element());

        graph.addEdge(source, target, CfgEdgeType.TRUE_BRANCH);
        graph.addEdge(source, target, CfgEdgeType.FALSE_BRANCH);

        assertEquals("Pseudograph must keep both branch edges", 2, graph.getAllEdges(source, target).size());
    }

    @Test
    public void testSelfLoopIsAllowed()
    {
        CfgVertex vertex = graph.addElementVertex(element());

        graph.addEdge(vertex, vertex, CfgEdgeType.TRUE_BRANCH);

        assertEquals("Empty loop body needs a self loop", 1, graph.getAllEdges(vertex, vertex).size());
    }

    @Test
    public void testEntryAndExit()
    {
        CfgVertex entry = graph.addEmptyElementVertex(CfgVertexType.ENTRY);
        CfgVertex exit = graph.addEmptyElementVertex(CfgVertexType.EXIT);

        graph.setEntry(entry);
        graph.setExit(exit);

        assertSame(entry, graph.getEntry());
        assertSame(exit, graph.getExit());
    }

    private static EObject element()
    {
        return EcoreFactory.eINSTANCE.createEObject();
    }

}
