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
package com.e1e.controlflowgraph.itests.build.processor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.List;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.emf.ecore.EObject;
import org.junit.Test;

import com._1c.g5.v8.dt.bsl.model.IfStatement;
import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.RegionPreprocessor;
import com.e1e.controlflowgraph.build.impl.processor.RegionPreprocessorProcessor;
import com.e1e.controlflowgraph.itests.internal.AbstractCfgBuildTest;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The test for {@link RegionPreprocessorProcessor}
 *
 * @author Artem Samohvalov
 */
public class RegionPreprocessorProcessorTest
    extends AbstractCfgBuildTest
{
    @Test
    public void testRegionWithSingleStatement() throws CoreException, IOException
    {
        String bsl = """
            #Region Test
                A = 1;
            #EndRegion
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        RegionPreprocessor region = region(method);
        EObject body = blockCollector.collectItem(region.getItem()).get(0);

        assertFalse("The region must not be a vertex", cfg.getVertex(region).isPresent());

        CfgVertex bodyVertex = cfg.getVertex(body).get();

        assertEdge(cfg, cfg.getEntry(), bodyVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, bodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testRegionWithMultipleStatements() throws CoreException, IOException
    {
        String bsl = """
            #Region Test
                A = 1;
                A = 2;
                A = 3;
            #EndRegion
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        RegionPreprocessor region = region(method);
        List<EObject> body = blockCollector.collectItem(region.getItem());

        assertEquals("All region statements must be collected", 3, body.size());

        CfgVertex firstVertex = cfg.getVertex(body.get(0)).get();
        CfgVertex secondVertex = cfg.getVertex(body.get(1)).get();
        CfgVertex thirdVertex = cfg.getVertex(body.get(2)).get();

        assertEdge(cfg, cfg.getEntry(), firstVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, firstVertex, secondVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, secondVertex, thirdVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, thirdVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testEmptyRegion() throws CoreException, IOException
    {
        String bsl = """
            #Region Test
            #EndRegion
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        RegionPreprocessor region = region(method);

        assertTrue("Empty region must have no content", blockCollector.collectItem(region.getItem()).isEmpty());
        assertFalse(cfg.getVertex(region).isPresent());

        assertEdge(cfg, cfg.getEntry(), cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testRegionWithIfStatement() throws CoreException, IOException
    {
        String bsl = """
            #Region Test
                If A = 1 Then
                    A = 2;
                EndIf;
            #EndRegion
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        RegionPreprocessor region = region(method);
        IfStatement ifStatement = (IfStatement)blockCollector.collectItem(region.getItem()).get(0);

        EObject body = ifStatement.getIfPart().getStatements().get(0);

        CfgVertex conditionVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex bodyVertex = cfg.getVertex(body).get();

        assertEdge(cfg, cfg.getEntry(), conditionVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, conditionVertex, bodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditionVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, bodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testRegionInMiddleOfBlock() throws CoreException, IOException
    {
        String bsl = """
            A = 1;
            #Region Test
                A = 2;
            #EndRegion
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        List<EObject> elements = blockCollector.collect(method);

        assertEquals("Statement, region and the statement after it", 3, elements.size());

        EObject before = elements.get(0);
        RegionPreprocessor region = (RegionPreprocessor)elements.get(1);
        EObject after = elements.get(2);
        EObject body = blockCollector.collectItem(region.getItem()).get(0);

        CfgVertex beforeVertex = cfg.getVertex(before).get();
        CfgVertex bodyVertex = cfg.getVertex(body).get();
        CfgVertex afterVertex = cfg.getVertex(after).get();

        assertEdge(cfg, beforeVertex, bodyVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, bodyVertex, afterVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, afterVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testNestedRegions() throws CoreException, IOException
    {
        String bsl = """
            #Region Outer
                A = 1;
                #Region Inner
                    A = 2;
                #EndRegion
                A = 3;
            #EndRegion
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        RegionPreprocessor outer = region(method);
        List<EObject> outerContent = blockCollector.collectItem(outer.getItem());

        assertEquals("Two statements and the nested region", 3, outerContent.size());

        EObject first = outerContent.get(0);
        RegionPreprocessor inner = (RegionPreprocessor)outerContent.get(1);
        EObject last = outerContent.get(2);
        EObject innerBody = blockCollector.collectItem(inner.getItem()).get(0);

        CfgVertex firstVertex = cfg.getVertex(first).get();
        CfgVertex innerBodyVertex = cfg.getVertex(innerBody).get();
        CfgVertex lastVertex = cfg.getVertex(last).get();

        assertEdge(cfg, firstVertex, innerBodyVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, innerBodyVertex, lastVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, lastVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testRegionWithReturn() throws CoreException, IOException
    {
        String bsl = """
            #Region Test
                Return;
            #EndRegion
            A = 1;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        RegionPreprocessor region = region(method);
        EObject returnStatement = blockCollector.collectItem(region.getItem()).get(0);

        List<EObject> elements = blockCollector.collect(method);
        EObject afterRegion = elements.get(elements.size() - 1);

        CfgVertex returnVertex = cfg.getVertex(returnStatement).get();
        CfgVertex afterVertex = cfg.getVertex(afterRegion).get();

        assertEdge(cfg, cfg.getEntry(), returnVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, returnVertex, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnVertex, afterVertex, CfgEdgeType.DIRECT);
    }

    @Test
    public void testInsertedRegionContentIsProcessed() throws CoreException, IOException
    {
        String bsl = """
            A = 1;
            #Insert
                A = 2;
            #EndInsert
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        List<EObject> elements = blockCollector.collect(method);

        assertEquals("Statement, insert region and the statement after it", 3, elements.size());

        EObject before = elements.get(0);
        RegionPreprocessor inserted = (RegionPreprocessor)elements.get(1);
        EObject after = elements.get(2);
        EObject insertedBody = blockCollector.collectItem(inserted.getItem()).get(0);

        assertFalse("Insert region must not be a vertex", cfg.getVertex(inserted).isPresent());

        CfgVertex beforeVertex = cfg.getVertex(before).get();
        CfgVertex bodyVertex = cfg.getVertex(insertedBody).get();
        CfgVertex afterVertex = cfg.getVertex(after).get();

        assertEdge(cfg, beforeVertex, bodyVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, bodyVertex, afterVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, afterVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testInsertedRegionAtBlockStart() throws CoreException, IOException
    {
        String bsl = """
            #Insert
                A = 1;
                A = 2;
            #EndInsert
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        RegionPreprocessor inserted = region(method);
        List<EObject> insertedBody = blockCollector.collectItem(inserted.getItem());

        assertEquals("Both inserted statements must be collected", 2, insertedBody.size());

        EObject after = blockCollector.collect(method).get(1);

        CfgVertex firstVertex = cfg.getVertex(insertedBody.get(0)).get();
        CfgVertex secondVertex = cfg.getVertex(insertedBody.get(1)).get();
        CfgVertex afterVertex = cfg.getVertex(after).get();

        assertEdge(cfg, cfg.getEntry(), firstVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, firstVertex, secondVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, secondVertex, afterVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, afterVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testDeletedRegionContentIsSkipped() throws CoreException, IOException
    {
        String bsl = """
            A = 1;
            #Delete
                A = 2;
            #EndDelete
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        List<EObject> elements = blockCollector.collect(method);

        assertEquals("Statement, delete region and the statement after it", 3, elements.size());

        EObject before = elements.get(0);
        RegionPreprocessor deleted = (RegionPreprocessor)elements.get(1);
        EObject after = elements.get(2);
        EObject deletedBody = blockCollector.collectItem(deleted.getItem()).get(0);

        assertFalse("Deleted content must not be a vertex", cfg.getVertex(deletedBody).isPresent());
        assertFalse("Delete region must not be a vertex", cfg.getVertex(deleted).isPresent());

        CfgVertex beforeVertex = cfg.getVertex(before).get();
        CfgVertex afterVertex = cfg.getVertex(after).get();

        assertEdge(cfg, beforeVertex, afterVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, afterVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testDeletedRegionWithSingleContent() throws CoreException, IOException
    {
        String bsl = """
            #Delete
                A = 1;
            #EndDelete
            A = 2;
            """;
        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        RegionPreprocessor deleted = region(method);
        EObject deletedBody = blockCollector.collectItem(deleted.getItem()).get(0);

        List<EObject> elements = blockCollector.collect(method);
        EObject after = elements.get(elements.size() - 1);

        assertFalse("Deleted content must not be a vertex", cfg.getVertex(deletedBody).isPresent());

        CfgVertex afterVertex = cfg.getVertex(after).get();

        assertEdge(cfg, cfg.getEntry(), afterVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, afterVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testRegionContainingDeleteIsNotSkipped() throws CoreException, IOException
    {
        String bsl = """
            #Region Outer
                A = 1;
                #Delete
                    A = 2;
                #EndDelete
                A = 3;
            #EndRegion
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        RegionPreprocessor outer = region(method);
        List<EObject> outerContent = blockCollector.collectItem(outer.getItem());

        EObject first = outerContent.get(0);
        RegionPreprocessor deleted = (RegionPreprocessor)outerContent.get(1);
        EObject last = outerContent.get(2);
        EObject deletedBody = blockCollector.collectItem(deleted.getItem()).get(0);

        CfgVertex firstVertex = cfg.getVertex(first).get();
        CfgVertex lastVertex = cfg.getVertex(last).get();

        assertTrue("The outer region must stay in the graph", cfg.getVertex(first).isPresent());
        assertFalse("Nested delete content must be skipped", cfg.getVertex(deletedBody).isPresent());

        assertEdge(cfg, firstVertex, lastVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, lastVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    private RegionPreprocessor region(Method method)
    {
        List<EObject> elements = blockCollector.collect(method);

        return (RegionPreprocessor)elements.stream()
            .filter(element -> element instanceof RegionPreprocessor)
            .findFirst()
            .orElseThrow(() -> new AssertionError("Region is not collected: " + elements.size() + " elements"));
    }
}
