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
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.emf.ecore.EObject;
import org.junit.Test;

import com._1c.g5.v8.dt.bsl.model.IfPreprocessor;
import com._1c.g5.v8.dt.bsl.model.IfStatement;
import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.PreprocessorConditional;
import com._1c.g5.v8.dt.bsl.model.PreprocessorIfConditional;
import com.e1e.controlflowgraph.build.impl.processor.IfPreprocessorProcessor;
import com.e1e.controlflowgraph.itests.internal.AbstractCfgBuildTest;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The test for {@link IfPreprocessorProcessor}
 *
 * @author Artem Samohvalov
 */
public class IfPreprocessorProcessorTest
    extends AbstractCfgBuildTest
{
    @Test
    public void testIfPreprocessor() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                A = 1;
            #EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfPreprocessor preprocessor = (IfPreprocessor)blockCollector.collect(method).get(0);
        PreprocessorIfConditional ifPart = preprocessor.getIfPart();
        EObject body = blockCollector.collectItem(ifPart.getItem()).get(0);

        CfgVertex ifVertex = cfg.getVertex(ifPart).get();
        CfgVertex bodyVertex = cfg.getVertex(body).get();

        assertEdge(cfg, cfg.getEntry(), ifVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, ifVertex, bodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, bodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testIfPreprocessorWithElse() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                A = 1;
            #Else
                A = 2;
            #EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfPreprocessor preprocessor = (IfPreprocessor)blockCollector.collect(method).get(0);
        PreprocessorIfConditional ifPart = preprocessor.getIfPart();
        PreprocessorConditional elsePart = preprocessor.getElseElement();

        EObject thenBody = blockCollector.collectItem(ifPart.getItem()).get(0);
        EObject elseBody = blockCollector.collectItem(elsePart.getItem()).get(0);

        CfgVertex ifVertex = cfg.getVertex(ifPart).get();
        CfgVertex thenVertex = cfg.getVertex(thenBody).get();
        CfgVertex elseVertex = cfg.getVertex(elseBody).get();

        assertEdge(cfg, ifVertex, thenVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, elseVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, thenVertex, cfg.getExit(), CfgEdgeType.DIRECT);
        assertEdge(cfg, elseVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testIfPreprocessorWithElsIf() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                A = 1;
            #ElsIf Client Then
                A = 2;
            #EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfPreprocessor preprocessor = (IfPreprocessor)blockCollector.collect(method).get(0);
        PreprocessorIfConditional ifPart = preprocessor.getIfPart();
        PreprocessorIfConditional elsIfPart = preprocessor.getElsIfParts().get(0);

        EObject thenBody = blockCollector.collectItem(ifPart.getItem()).get(0);
        EObject elsIfBody = blockCollector.collectItem(elsIfPart.getItem()).get(0);

        CfgVertex ifVertex = cfg.getVertex(ifPart).get();
        CfgVertex elsIfVertex = cfg.getVertex(elsIfPart).get();
        CfgVertex thenVertex = cfg.getVertex(thenBody).get();
        CfgVertex elsIfBodyVertex = cfg.getVertex(elsIfBody).get();

        assertEdge(cfg, cfg.getEntry(), ifVertex, CfgEdgeType.DIRECT);

        assertEdge(cfg, ifVertex, thenVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, elsIfVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, elsIfVertex, elsIfBodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, elsIfVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, thenVertex, cfg.getExit(), CfgEdgeType.DIRECT);
        assertEdge(cfg, elsIfBodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testIfPreprocessorWithElsIfAndElse() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                A = 1;
            #ElsIf Client Then
                A = 2;
            #Else
                A = 3;
            #EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfPreprocessor preprocessor = (IfPreprocessor)blockCollector.collect(method).get(0);
        PreprocessorIfConditional ifPart = preprocessor.getIfPart();
        PreprocessorIfConditional elsIfPart = preprocessor.getElsIfParts().get(0);

        EObject ifBody = blockCollector.collectItem(ifPart.getItem()).get(0);
        EObject elsIfBody = blockCollector.collectItem(elsIfPart.getItem()).get(0);
        EObject elseBody = blockCollector.collectItem(preprocessor.getElseElement().getItem()).get(0);

        CfgVertex ifVertex = cfg.getVertex(ifPart).get();
        CfgVertex elsIfVertex = cfg.getVertex(elsIfPart).get();
        CfgVertex ifBodyVertex = cfg.getVertex(ifBody).get();
        CfgVertex elsIfBodyVertex = cfg.getVertex(elsIfBody).get();
        CfgVertex elseBodyVertex = cfg.getVertex(elseBody).get();

        assertEdge(cfg, ifVertex, ifBodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, elsIfVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, elsIfVertex, elsIfBodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, elsIfVertex, elseBodyVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, ifBodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
        assertEdge(cfg, elsIfBodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
        assertEdge(cfg, elseBodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testEmptyIfPreprocessorBody() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
            #EndIf
            A = 1;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        List<EObject> elements = blockCollector.collect(method);
        IfPreprocessor preprocessor = (IfPreprocessor)elements.get(0);
        EObject afterPreprocessor = elements.get(1);

        CfgVertex ifVertex = cfg.getVertex(preprocessor.getIfPart()).get();
        CfgVertex afterVertex = cfg.getVertex(afterPreprocessor).get();

        assertEdge(cfg, ifVertex, afterVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, afterVertex, CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, afterVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testEmptyElse() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                A = 1;
            #Else
            #EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfPreprocessor preprocessor = (IfPreprocessor)blockCollector.collect(method).get(0);
        EObject body = blockCollector.collectItem(preprocessor.getIfPart().getItem()).get(0);

        CfgVertex ifVertex = cfg.getVertex(preprocessor.getIfPart()).get();
        CfgVertex bodyVertex = cfg.getVertex(body).get();

        assertEdge(cfg, ifVertex, bodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, bodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testEmptyBothBranches() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
            #Else
            #EndIf
            A = 1;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        List<EObject> elements = blockCollector.collect(method);
        IfPreprocessor preprocessor = (IfPreprocessor)elements.get(0);
        EObject afterPreprocessor = elements.get(1);

        CfgVertex ifVertex = cfg.getVertex(preprocessor.getIfPart()).get();
        CfgVertex afterVertex = cfg.getVertex(afterPreprocessor).get();

        assertEdge(cfg, ifVertex, afterVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, afterVertex, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testMultipleStatementsInBody() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                A = 1;
                A = 2;
                A = 3;
            #EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfPreprocessor preprocessor = (IfPreprocessor)blockCollector.collect(method).get(0);
        List<EObject> body = blockCollector.collectItem(preprocessor.getIfPart().getItem());

        assertEquals("All body statements must be collected", 3, body.size());

        CfgVertex ifVertex = cfg.getVertex(preprocessor.getIfPart()).get();
        CfgVertex firstVertex = cfg.getVertex(body.get(0)).get();
        CfgVertex secondVertex = cfg.getVertex(body.get(1)).get();
        CfgVertex thirdVertex = cfg.getVertex(body.get(2)).get();

        assertEdge(cfg, ifVertex, firstVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, firstVertex, secondVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, secondVertex, thirdVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, thirdVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testStatementAfterPreprocessor() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                A = 1;
            #EndIf
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        List<EObject> elements = blockCollector.collect(method);
        IfPreprocessor preprocessor = (IfPreprocessor)elements.get(0);
        EObject body = blockCollector.collectItem(preprocessor.getIfPart().getItem()).get(0);
        EObject afterPreprocessor = elements.get(1);

        CfgVertex ifVertex = cfg.getVertex(preprocessor.getIfPart()).get();
        CfgVertex bodyVertex = cfg.getVertex(body).get();
        CfgVertex afterVertex = cfg.getVertex(afterPreprocessor).get();

        assertEdge(cfg, ifVertex, bodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, afterVertex, CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, bodyVertex, afterVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, afterVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testIfPreprocessorInMiddleOfBlock() throws CoreException, IOException
    {
        String bsl = """
            A = 1;
            #If Server Then
                A = 2;
            #EndIf
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        List<EObject> elements = blockCollector.collect(method);

        assertEquals("Statement, preprocessor and the statement from itemAfter", 3, elements.size());

        EObject first = elements.get(0);
        IfPreprocessor preprocessor = (IfPreprocessor)elements.get(1);
        EObject last = elements.get(2);
        EObject body = blockCollector.collectItem(preprocessor.getIfPart().getItem()).get(0);

        CfgVertex firstVertex = cfg.getVertex(first).get();
        CfgVertex ifVertex = cfg.getVertex(preprocessor.getIfPart()).get();
        CfgVertex bodyVertex = cfg.getVertex(body).get();
        CfgVertex lastVertex = cfg.getVertex(last).get();

        assertEdge(cfg, firstVertex, ifVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, ifVertex, bodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, lastVertex, CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, bodyVertex, lastVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, lastVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testNestedIfPreprocessor() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                #If Client Then
                    A = 1;
                #EndIf
            #EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfPreprocessor outer = (IfPreprocessor)blockCollector.collect(method).get(0);
        IfPreprocessor inner = (IfPreprocessor)blockCollector.collectItem(outer.getIfPart().getItem()).get(0);

        EObject body = blockCollector.collectItem(inner.getIfPart().getItem()).get(0);

        CfgVertex outerVertex = cfg.getVertex(outer.getIfPart()).get();
        CfgVertex innerVertex = cfg.getVertex(inner.getIfPart()).get();
        CfgVertex bodyVertex = cfg.getVertex(body).get();

        assertEdge(cfg, outerVertex, innerVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, outerVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, innerVertex, bodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, innerVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, bodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testIfStatementInsidePreprocessor() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                If A = 1 Then
                    A = 2;
                EndIf;
            #EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfPreprocessor preprocessor = (IfPreprocessor)blockCollector.collect(method).get(0);
        IfStatement ifStatement = (IfStatement)blockCollector.collectItem(preprocessor.getIfPart().getItem()).get(0);

        EObject body = blockCollector.collect(ifStatement.getIfPart().getStatements()).get(0);

        CfgVertex preprocessorVertex = cfg.getVertex(preprocessor.getIfPart()).get();
        CfgVertex ifVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex bodyVertex = cfg.getVertex(body).get();

        assertEdge(cfg, preprocessorVertex, ifVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, bodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, bodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testMultipleElsIf() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                A = 1;
            #ElsIf Client Then
                A = 2;
            #ElsIf ThinClient Then
                A = 3;
            #EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfPreprocessor preprocessor = (IfPreprocessor)blockCollector.collect(method).get(0);

        List<PreprocessorIfConditional> parts = new ArrayList<>();
        parts.add(preprocessor.getIfPart());
        parts.addAll(preprocessor.getElsIfParts());

        assertEquals("If-part and two els-if parts", 3, parts.size());

        for (int i = 0; i < parts.size(); i++)
        {
            PreprocessorIfConditional part = parts.get(i);
            CfgVertex partVertex = cfg.getVertex(part).get();
            CfgVertex bodyVertex = cfg.getVertex(blockCollector.collectItem(part.getItem()).get(0)).get();

            assertEdge(cfg, partVertex, bodyVertex, CfgEdgeType.TRUE_BRANCH);
            assertEdge(cfg, bodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);

            CfgVertex next = i + 1 < parts.size() ? cfg.getVertex(parts.get(i + 1)).get() : cfg.getExit();
            assertEdge(cfg, partVertex, next, CfgEdgeType.FALSE_BRANCH);
        }
    }

    @Test
    public void testMultipleElsIfWithElse() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                A = 1;
            #ElsIf Client Then
                A = 2;
            #ElsIf ThinClient Then
                A = 3;
            #Else
                A = 4;
            #EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfPreprocessor preprocessor = (IfPreprocessor)blockCollector.collect(method).get(0);

        List<PreprocessorIfConditional> parts = new ArrayList<>();
        parts.add(preprocessor.getIfPart());
        parts.addAll(preprocessor.getElsIfParts());

        CfgVertex elseVertex =
            cfg.getVertex(blockCollector.collectItem(preprocessor.getElseElement().getItem()).get(0)).get();

        for (int i = 0; i < parts.size(); i++)
        {
            PreprocessorIfConditional part = parts.get(i);
            CfgVertex partVertex = cfg.getVertex(part).get();
            CfgVertex bodyVertex = cfg.getVertex(blockCollector.collectItem(part.getItem()).get(0)).get();

            assertEdge(cfg, partVertex, bodyVertex, CfgEdgeType.TRUE_BRANCH);
            assertEdge(cfg, bodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);

            CfgVertex next = i + 1 < parts.size() ? cfg.getVertex(parts.get(i + 1)).get() : elseVertex;
            assertEdge(cfg, partVertex, next, CfgEdgeType.FALSE_BRANCH);
        }

        assertEdge(cfg, elseVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testEmptyElsIfBetweenNonEmptyParts() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                A = 1;
            #ElsIf Client Then
            #ElsIf ThinClient Then
                A = 3;
            #EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfPreprocessor preprocessor = (IfPreprocessor)blockCollector.collect(method).get(0);

        PreprocessorIfConditional ifPart = preprocessor.getIfPart();
        PreprocessorIfConditional emptyElsIf = preprocessor.getElsIfParts().get(0);
        PreprocessorIfConditional lastElsIf = preprocessor.getElsIfParts().get(1);

        assertTrue("The middle els-if must be empty", blockCollector.collectItem(emptyElsIf.getItem()).isEmpty());

        CfgVertex ifVertex = cfg.getVertex(ifPart).get();
        CfgVertex emptyElsIfVertex = cfg.getVertex(emptyElsIf).get();
        CfgVertex lastElsIfVertex = cfg.getVertex(lastElsIf).get();

        CfgVertex ifBodyVertex = cfg.getVertex(blockCollector.collectItem(ifPart.getItem()).get(0)).get();
        CfgVertex lastBodyVertex = cfg.getVertex(blockCollector.collectItem(lastElsIf.getItem()).get(0)).get();

        assertEdge(cfg, ifVertex, ifBodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, emptyElsIfVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, emptyElsIfVertex, cfg.getExit(), CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, emptyElsIfVertex, lastElsIfVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, lastElsIfVertex, lastBodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, lastElsIfVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, ifBodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
        assertEdge(cfg, lastBodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testEmptyElseAfterElsIf() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                A = 1;
            #ElsIf Client Then
                A = 2;
            #Else
            #EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfPreprocessor preprocessor = (IfPreprocessor)blockCollector.collect(method).get(0);

        PreprocessorIfConditional ifPart = preprocessor.getIfPart();
        PreprocessorIfConditional elsIfPart = preprocessor.getElsIfParts().get(0);

        CfgVertex ifVertex = cfg.getVertex(ifPart).get();
        CfgVertex elsIfVertex = cfg.getVertex(elsIfPart).get();
        CfgVertex ifBodyVertex = cfg.getVertex(blockCollector.collectItem(ifPart.getItem()).get(0)).get();
        CfgVertex elsIfBodyVertex = cfg.getVertex(blockCollector.collectItem(elsIfPart.getItem()).get(0)).get();

        assertEdge(cfg, ifVertex, ifBodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, elsIfVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, elsIfVertex, elsIfBodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, elsIfVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, ifBodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
        assertEdge(cfg, elsIfBodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testAllPartsEmptyWithStatementAfter() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
            #ElsIf Client Then
            #Else
            #EndIf
            A = 1;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        List<EObject> elements = blockCollector.collect(method);
        IfPreprocessor preprocessor = (IfPreprocessor)elements.get(0);
        EObject afterPreprocessor = elements.get(1);

        PreprocessorIfConditional ifPart = preprocessor.getIfPart();
        PreprocessorIfConditional elsIfPart = preprocessor.getElsIfParts().get(0);

        CfgVertex ifVertex = cfg.getVertex(ifPart).get();
        CfgVertex elsIfVertex = cfg.getVertex(elsIfPart).get();
        CfgVertex afterVertex = cfg.getVertex(afterPreprocessor).get();

        assertEdge(cfg, ifVertex, afterVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, elsIfVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, elsIfVertex, afterVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, elsIfVertex, afterVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, afterVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testMultipleStatementsInElse() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                A = 1;
            #Else
                A = 2;
                A = 3;
            #EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfPreprocessor preprocessor = (IfPreprocessor)blockCollector.collect(method).get(0);

        CfgVertex ifVertex = cfg.getVertex(preprocessor.getIfPart()).get();
        CfgVertex ifBodyVertex =
            cfg.getVertex(blockCollector.collectItem(preprocessor.getIfPart().getItem()).get(0)).get();

        List<EObject> elseElements = blockCollector.collectItem(preprocessor.getElseElement().getItem());

        assertEquals("Both else statements must be collected", 2, elseElements.size());

        CfgVertex firstElseVertex = cfg.getVertex(elseElements.get(0)).get();
        CfgVertex secondElseVertex = cfg.getVertex(elseElements.get(1)).get();

        assertEdge(cfg, ifVertex, ifBodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, firstElseVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, firstElseVertex, secondElseVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, secondElseVertex, cfg.getExit(), CfgEdgeType.DIRECT);
        assertEdge(cfg, ifBodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testNestedIfPreprocessorInElse() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                A = 1;
            #Else
                #If Client Then
                    A = 2;
                #EndIf
            #EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfPreprocessor outer = (IfPreprocessor)blockCollector.collect(method).get(0);
        IfPreprocessor inner = (IfPreprocessor)blockCollector.collectItem(outer.getElseElement().getItem()).get(0);

        CfgVertex outerVertex = cfg.getVertex(outer.getIfPart()).get();
        CfgVertex outerBodyVertex = cfg.getVertex(blockCollector.collectItem(outer.getIfPart().getItem()).get(0)).get();
        CfgVertex innerVertex = cfg.getVertex(inner.getIfPart()).get();
        CfgVertex innerBodyVertex = cfg.getVertex(blockCollector.collectItem(inner.getIfPart().getItem()).get(0)).get();

        assertEdge(cfg, outerVertex, outerBodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, outerVertex, innerVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, innerVertex, innerBodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, innerVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, outerBodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
        assertEdge(cfg, innerBodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testNestedIfPreprocessorInElsIf() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                A = 1;
            #ElsIf Client Then
                #If ThinClient Then
                    A = 2;
                #EndIf
            #EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfPreprocessor outer = (IfPreprocessor)blockCollector.collect(method).get(0);
        PreprocessorIfConditional elsIfPart = outer.getElsIfParts().get(0);
        IfPreprocessor inner = (IfPreprocessor)blockCollector.collectItem(elsIfPart.getItem()).get(0);

        CfgVertex outerVertex = cfg.getVertex(outer.getIfPart()).get();
        CfgVertex outerBodyVertex = cfg.getVertex(blockCollector.collectItem(outer.getIfPart().getItem()).get(0)).get();
        CfgVertex elsIfVertex = cfg.getVertex(elsIfPart).get();
        CfgVertex innerVertex = cfg.getVertex(inner.getIfPart()).get();
        CfgVertex innerBodyVertex = cfg.getVertex(blockCollector.collectItem(inner.getIfPart().getItem()).get(0)).get();

        assertEdge(cfg, outerVertex, outerBodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, outerVertex, elsIfVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, elsIfVertex, innerVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, innerVertex, innerBodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, innerVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, outerBodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
        assertEdge(cfg, innerBodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testReturnInThen() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                Return;
            #EndIf
            A = 1;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        List<EObject> elements = blockCollector.collect(method);
        IfPreprocessor preprocessor = (IfPreprocessor)elements.get(0);
        EObject returnStatement = blockCollector.collectItem(preprocessor.getIfPart().getItem()).get(0);
        EObject afterPreprocessor = elements.get(1);

        CfgVertex ifVertex = cfg.getVertex(preprocessor.getIfPart()).get();
        CfgVertex returnVertex = cfg.getVertex(returnStatement).get();
        CfgVertex afterVertex = cfg.getVertex(afterPreprocessor).get();

        assertEdge(cfg, ifVertex, returnVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, returnVertex, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnVertex, afterVertex, CfgEdgeType.DIRECT);

        assertEdge(cfg, ifVertex, afterVertex, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testReturnInElse() throws CoreException, IOException
    {
        String bsl = """
            #If Server Then
                A = 1;
            #Else
                Return;
            #EndIf
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        List<EObject> elements = blockCollector.collect(method);
        IfPreprocessor preprocessor = (IfPreprocessor)elements.get(0);
        EObject ifBody = blockCollector.collectItem(preprocessor.getIfPart().getItem()).get(0);
        EObject returnStatement = blockCollector.collectItem(preprocessor.getElseElement().getItem()).get(0);
        EObject afterPreprocessor = elements.get(1);

        CfgVertex ifVertex = cfg.getVertex(preprocessor.getIfPart()).get();
        CfgVertex ifBodyVertex = cfg.getVertex(ifBody).get();
        CfgVertex returnVertex = cfg.getVertex(returnStatement).get();
        CfgVertex afterVertex = cfg.getVertex(afterPreprocessor).get();

        assertEdge(cfg, ifVertex, ifBodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, returnVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, returnVertex, cfg.getExit(), CfgEdgeType.JUMP);
        assertNoEdge(cfg, returnVertex, afterVertex, CfgEdgeType.DIRECT);

        assertEdge(cfg, ifBodyVertex, afterVertex, CfgEdgeType.DIRECT);
    }

}
