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
package com.e1e.controlflowgraph.itests.build.context;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.eclipse.emf.ecore.EcoreFactory;
import org.junit.Before;
import org.junit.Test;

import com.e1e.controlflowgraph.build.context.CfgBuildFlowFrontier;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The test for {@link CfgBuildFlowFrontier}
 *
 * @author Artem Samohvalov
 */
public class CfgBuildFlowFrontierTest
{
    private ControlFlowGraph graph;
    private CfgBuildFlowFrontier frontier;

    @Before
    public void setUp()
    {
        graph = new ControlFlowGraph();
        frontier = new CfgBuildFlowFrontier(graph);
    }

    @Test
    public void testLinkToCurrentWithoutPreviousVertexAddsNoEdges()
    {
        CfgVertex first = vertex();

        frontier.linkToCurrent(first);

        assertTrue("The first vertex must not create edges", graph.edgeSet().isEmpty());
    }

    @Test
    public void testLinkToCurrentConnectsPreviousVertex()
    {
        CfgVertex first = vertex();
        CfgVertex second = vertex();

        frontier.linkToCurrent(first);
        frontier.linkToCurrent(second);

        assertEquals(1, countEdges(first, second, CfgEdgeType.DIRECT));
    }

    @Test
    public void testLinkToCurrentResolvesPendingEdges()
    {
        CfgVertex condition = vertex();
        CfgVertex body = vertex();

        frontier.addPendingEdge(condition, CfgEdgeType.TRUE_BRANCH);
        frontier.linkToCurrent(body);

        assertEquals(1, countEdges(condition, body, CfgEdgeType.TRUE_BRANCH));
    }

    @Test
    public void testLinkToCurrentResolvesPendingAndCurrentVertices()
    {
        CfgVertex previous = vertex();
        CfgVertex condition = vertex();
        CfgVertex body = vertex();

        frontier.linkToCurrent(previous);
        frontier.addPendingEdge(condition, CfgEdgeType.TRUE_BRANCH);
        frontier.linkToCurrent(body);

        assertEquals(1, countEdges(previous, body, CfgEdgeType.DIRECT));
        assertEquals(1, countEdges(condition, body, CfgEdgeType.TRUE_BRANCH));
    }

    @Test
    public void testPendingEdgeResolvedOnlyOnce()
    {
        CfgVertex condition = vertex();
        CfgVertex first = vertex();
        CfgVertex second = vertex();

        frontier.addPendingEdge(condition, CfgEdgeType.TRUE_BRANCH);
        frontier.linkToCurrent(first);
        frontier.linkToCurrent(second);

        assertEquals(1, countEdges(condition, first, CfgEdgeType.TRUE_BRANCH));
        assertEquals(0, countEdges(condition, second, CfgEdgeType.TRUE_BRANCH));
    }

    @Test
    public void testClearFlowDropsCurrentAndPendingEdges()
    {
        CfgVertex previous = vertex();
        CfgVertex condition = vertex();
        CfgVertex next = vertex();

        frontier.linkToCurrent(previous);
        frontier.addPendingEdge(condition, CfgEdgeType.FALSE_BRANCH);
        frontier.clearFlow();
        frontier.linkToCurrent(next);

        assertTrue("Flow must be cleared, but edges were added", graph.edgeSet().isEmpty());
    }

    @Test
    public void testConnectToLinksCurrentVertices()
    {
        CfgVertex first = vertex();
        CfgVertex last = vertex();
        CfgVertex target = vertex();
        CfgVertex next = vertex();

        frontier.linkToCurrent(first);
        frontier.linkToCurrent(last);

        frontier.connectTo(target, CfgEdgeType.JUMP);

        assertEquals(1, countEdges(last, target, CfgEdgeType.JUMP));
        assertEquals(0, countEdges(first, target, CfgEdgeType.JUMP));

        frontier.linkToCurrent(next);

        assertEquals("Connect to must clear the flow", 0, countEdges(last, next, CfgEdgeType.DIRECT));
    }

    @Test
    public void testConnectToResolvesPendingEdges()
    {
        CfgVertex previous = vertex();
        CfgVertex condition = vertex();
        CfgVertex target = vertex();

        frontier.linkToCurrent(previous);
        frontier.addPendingEdge(condition, CfgEdgeType.FALSE_BRANCH);

        frontier.connectTo(target, CfgEdgeType.DIRECT);

        assertEquals(1, countEdges(previous, target, CfgEdgeType.DIRECT));
        assertEquals(1, countEdges(condition, target, CfgEdgeType.FALSE_BRANCH));
    }

    @Test
    public void testMergeFromCopiesCurrentAndPendingEdges()
    {
        CfgBuildFlowFrontier other = new CfgBuildFlowFrontier(graph);

        CfgVertex fromCurrent = vertex();
        CfgVertex fromPending = vertex();
        CfgVertex target = vertex();

        other.linkToCurrent(fromCurrent);
        other.addPendingEdge(fromPending, CfgEdgeType.TRUE_BRANCH);

        frontier.mergeFrom(other);
        frontier.linkToCurrent(target);

        assertEquals(1, countEdges(fromCurrent, target, CfgEdgeType.DIRECT));
        assertEquals(1, countEdges(fromPending, target, CfgEdgeType.TRUE_BRANCH));
    }

    @Test
    public void testMergeFromKeepsSourceFrontierUsable()
    {
        CfgBuildFlowFrontier other = new CfgBuildFlowFrontier(graph);

        CfgVertex fromCurrent = vertex();
        CfgVertex otherTarget = vertex();
        CfgVertex target = vertex();

        other.linkToCurrent(fromCurrent);

        frontier.mergeFrom(other);

        other.linkToCurrent(otherTarget);

        assertEquals("Merged frontier must stay usable", 1, countEdges(fromCurrent, otherTarget, CfgEdgeType.DIRECT));

        frontier.linkToCurrent(target);

        assertEquals(1, countEdges(fromCurrent, target, CfgEdgeType.DIRECT));
    }

    @Test
    public void testDuplicateCurrentVertexCollapsesToOneEdge()
    {
        CfgVertex first = vertex();
        CfgVertex second = vertex();

        frontier.linkToCurrent(first);
        frontier.linkToCurrent(first);
        frontier.linkToCurrent(second);

        assertEquals(1, countEdges(first, first, CfgEdgeType.DIRECT));
        assertEquals(1, countEdges(first, second, CfgEdgeType.DIRECT));
    }

    @Test
    public void testMergedDuplicateCurrentVertexCollapsesToOneEdge()
    {
        CfgVertex shared = vertex();
        CfgVertex target = vertex();

        CfgBuildFlowFrontier first = new CfgBuildFlowFrontier(graph);
        CfgBuildFlowFrontier second = new CfgBuildFlowFrontier(graph);

        first.linkToCurrent(shared);
        second.linkToCurrent(shared);

        frontier.mergeFrom(first);
        frontier.mergeFrom(second);
        frontier.linkToCurrent(target);

        assertEquals(1, countEdges(shared, target, CfgEdgeType.DIRECT));
    }

    private CfgVertex vertex()
    {
        return graph.addElementVertex(EcoreFactory.eINSTANCE.createEObject());
    }

    private long countEdges(CfgVertex source, CfgVertex target, CfgEdgeType type)
    {
        return graph.getAllEdges(source, target).stream().filter(edge -> edge.getType() == type).count();
    }
}
