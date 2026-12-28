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
import java.util.Optional;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.emf.ecore.EObject;
import org.junit.Test;

import com._1c.g5.v8.dt.bsl.model.Conditional;
import com._1c.g5.v8.dt.bsl.model.IfPreprocessorStatement;
import com._1c.g5.v8.dt.bsl.model.IfStatement;
import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.Preprocessor;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com.e1e.controlflowgraph.build.impl.processor.IfStatementProcessor;
import com.e1e.controlflowgraph.itests.internal.AbstractCfgBuildTest;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The test for {@link IfStatementProcessor}
 * 
 * @author Artem Samohvalov
 */

public class IfStatementProcessorTest
    extends AbstractCfgBuildTest
{
    @Test
    public void testIf() throws CoreException, IOException
    {
        String bsl = """
            A = 1;
            If A = 2 Then
                A = 2;
            EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        Statement first = method.allStatements().get(0);
        IfStatement ifStatement = (IfStatement)method.allStatements().get(1);
        Statement body = ifStatement.getIfPart().getStatements().get(0);

        CfgVertex firstVertex = cfg.getVertex(first).get();
        CfgVertex conditionVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex bodyVertex = cfg.getVertex(body).get();

        assertEdge(cfg, firstVertex, conditionVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, conditionVertex, bodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditionVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, bodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testIfElse() throws CoreException, IOException
    {
        String bsl = """
            If A = 2 Then
                A = 2;
            Else
                A = 3;
            EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);

        Statement thenBody = ifStatement.getIfPart().getStatements().get(0);
        Statement elseBody = ifStatement.getElseStatements().get(0);

        CfgVertex conditionVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex thenVertex = cfg.getVertex(thenBody).get();
        CfgVertex elseVertex = cfg.getVertex(elseBody).get();

        assertEdge(cfg, cfg.getEntry(), conditionVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, conditionVertex, thenVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditionVertex, elseVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, thenVertex, cfg.getExit(), CfgEdgeType.DIRECT);
        assertEdge(cfg, elseVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testIfElseIf() throws CoreException, IOException
    {
        String bsl = """
            If A = 2 Then
                A = 2;
            ElsIf A = 3 Then
                A = 3;
            EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);

        var ifPart = ifStatement.getIfPart();
        var elsIfPart = ifStatement.getElsIfParts().get(0);

        Statement thenBody = ifPart.getStatements().get(0);
        Statement elsIfBody = elsIfPart.getStatements().get(0);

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
    public void testIfElseIfElse() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                A = 1;
            ElsIf A = 2 Then
                A = 2;
            Else
                A = 3;
            EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);

        var ifPart = ifStatement.getIfPart();
        var elsIfPart = ifStatement.getElsIfParts().get(0);

        Statement ifBody = ifPart.getStatements().get(0);
        Statement elsIfBody = elsIfPart.getStatements().get(0);
        Statement elseBody = ifStatement.getElseStatements().get(0);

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
    public void testIfMultipleElseIf() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                A = 1;
            ElsIf A = 2 Then
                A = 2;
            ElsIf A = 3 Then
                A = 3;
            ElsIf A = 4 Then
                A = 4;
            EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);

        var parts = new ArrayList<Conditional>();
        parts.add(ifStatement.getIfPart());
        parts.addAll(ifStatement.getElsIfParts());

        for (int i = 0; i < parts.size(); i++)
        {
            Conditional current = parts.get(i);
            CfgVertex currentVertex = cfg.getVertex(current).get();

            Statement body = current.getStatements().get(0);
            CfgVertex bodyVertex = cfg.getVertex(body).get();

            assertEdge(cfg, currentVertex, bodyVertex, CfgEdgeType.TRUE_BRANCH);
            assertEdge(cfg, bodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);

            if (i + 1 < parts.size())
            {
                CfgVertex nextVertex = cfg.getVertex(parts.get(i + 1)).get();
                assertEdge(cfg, currentVertex, nextVertex, CfgEdgeType.FALSE_BRANCH);
            }
            else
            {
                assertEdge(cfg, currentVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
            }
        }
    }

    @Test
    public void testIfEmptyThen() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
            EndIf
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        Statement afterIf = method.allStatements().get(1);

        CfgVertex conditionVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex afterIfVertex = cfg.getVertex(afterIf).get();

        assertEdge(cfg, conditionVertex, afterIfVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditionVertex, afterIfVertex, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testIfEmptyElse() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                A = 2;
            Else
            EndIf
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        Statement thenBody = ifStatement.getIfPart().getStatements().get(0);
        Statement afterIf = method.allStatements().get(1);

        CfgVertex conditionVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex thenVertex = cfg.getVertex(thenBody).get();
        CfgVertex afterIfVertex = cfg.getVertex(afterIf).get();

        assertEdge(cfg, conditionVertex, thenVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditionVertex, afterIfVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, thenVertex, afterIfVertex, CfgEdgeType.DIRECT);
    }

    @Test
    public void testNestedIf() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                If B = 2 Then
                    A = 3;
                EndIf
            EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement outerIf = (IfStatement)method.allStatements().get(0);
        IfStatement innerIf = (IfStatement)outerIf.getIfPart().getStatements().get(0);

        Statement innerBody = innerIf.getIfPart().getStatements().get(0);

        CfgVertex outerCondition = cfg.getVertex(outerIf.getIfPart()).get();
        CfgVertex innerCondition = cfg.getVertex(innerIf.getIfPart()).get();
        CfgVertex bodyVertex = cfg.getVertex(innerBody).get();

        assertEdge(cfg, outerCondition, innerCondition, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, outerCondition, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, innerCondition, bodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, innerCondition, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, bodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testIfBranchesConverge() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                A = 2;
            Else
                A = 3;
            EndIf
            A = 4;
            """;

        loadProcedureCode(bsl);

        Optional<Method> method = getCommonMethod();
        assertTrue(method.isPresent());
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method.get());

        IfStatement ifStatement = (IfStatement)method.get().allStatements().get(0);

        Statement thenBody = ifStatement.getIfPart().getStatements().get(0);
        Statement elseBody = ifStatement.getElseStatements().get(0);
        Statement afterIf = method.get().allStatements().get(1);

        CfgVertex conditionVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex thenVertex = cfg.getVertex(thenBody).get();
        CfgVertex elseVertex = cfg.getVertex(elseBody).get();
        CfgVertex afterIfVertex = cfg.getVertex(afterIf).get();

        assertEdge(cfg, conditionVertex, thenVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditionVertex, elseVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, thenVertex, afterIfVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, elseVertex, afterIfVertex, CfgEdgeType.DIRECT);
    }

    @Test
    public void testIfWithMultipleStatementsAfter() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                A = 2;
            EndIf
            A = 3;
            A = 4;
            """;

        loadProcedureCode(bsl);

        Optional<Method> method = getCommonMethod();
        assertTrue(method.isPresent());
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method.get());

        IfStatement ifStatement = (IfStatement)method.get().allStatements().get(0);

        Statement body = ifStatement.getIfPart().getStatements().get(0);
        Statement afterIf = method.get().allStatements().get(1);
        Statement last = method.get().allStatements().get(2);

        CfgVertex conditionVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex bodyVertex = cfg.getVertex(body).get();
        CfgVertex afterIfVertex = cfg.getVertex(afterIf).get();
        CfgVertex lastVertex = cfg.getVertex(last).get();

        assertEdge(cfg, conditionVertex, bodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditionVertex, afterIfVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, bodyVertex, afterIfVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, afterIfVertex, lastVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, lastVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testIfEmptyThenWithNonEmptyElse() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
            Else
                A = 2;
            EndIf
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        Statement elseBody = ifStatement.getElseStatements().get(0);
        Statement afterIf = method.allStatements().get(1);

        CfgVertex conditionVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex elseVertex = cfg.getVertex(elseBody).get();
        CfgVertex afterIfVertex = cfg.getVertex(afterIf).get();

        assertEdge(cfg, conditionVertex, afterIfVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditionVertex, elseVertex, CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, elseVertex, afterIfVertex, CfgEdgeType.DIRECT);
    }

    @Test
    public void testIfBothBranchesEmpty() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
            Else
            EndIf
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        Statement afterIf = method.allStatements().get(1);

        CfgVertex conditionVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex afterIfVertex = cfg.getVertex(afterIf).get();

        assertEdge(cfg, conditionVertex, afterIfVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditionVertex, afterIfVertex, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testIfMultipleStatementsInThen() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                A = 1;
                A = 2;
                A = 3;
            EndIf
            A = 4;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        Statement first = ifStatement.getIfPart().getStatements().get(0);
        Statement second = ifStatement.getIfPart().getStatements().get(1);
        Statement third = ifStatement.getIfPart().getStatements().get(2);
        Statement afterIf = method.allStatements().get(1);

        CfgVertex conditionVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex firstVertex = cfg.getVertex(first).get();
        CfgVertex secondVertex = cfg.getVertex(second).get();
        CfgVertex thirdVertex = cfg.getVertex(third).get();
        CfgVertex afterIfVertex = cfg.getVertex(afterIf).get();

        assertEdge(cfg, conditionVertex, firstVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, firstVertex, secondVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, secondVertex, thirdVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, thirdVertex, afterIfVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, conditionVertex, afterIfVertex, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testNestedIfInElse() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                A = 1;
            Else
                If B = 2 Then
                    A = 2;
                EndIf
            EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement outerIf = (IfStatement)method.allStatements().get(0);
        IfStatement innerIf = (IfStatement)outerIf.getElseStatements().get(0);

        Statement thenBody = outerIf.getIfPart().getStatements().get(0);
        Statement innerBody = innerIf.getIfPart().getStatements().get(0);

        CfgVertex outerCondition = cfg.getVertex(outerIf.getIfPart()).get();
        CfgVertex innerCondition = cfg.getVertex(innerIf.getIfPart()).get();
        CfgVertex thenVertex = cfg.getVertex(thenBody).get();
        CfgVertex innerBodyVertex = cfg.getVertex(innerBody).get();

        assertEdge(cfg, outerCondition, thenVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, outerCondition, innerCondition, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, innerCondition, innerBodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, innerCondition, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, thenVertex, cfg.getExit(), CfgEdgeType.DIRECT);
        assertEdge(cfg, innerBodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testElsIfEmptyBodyWithElse() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                A = 1;
            ElsIf A = 2 Then
            Else
                A = 3;
            EndIf
            A = 4;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);

        Statement thenBody = ifStatement.getIfPart().getStatements().get(0);
        Statement elseBody = ifStatement.getElseStatements().get(0);
        Statement afterIf = method.allStatements().get(1);

        CfgVertex ifVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex elsIfVertex = cfg.getVertex(ifStatement.getElsIfParts().get(0)).get();
        CfgVertex thenVertex = cfg.getVertex(thenBody).get();
        CfgVertex elseVertex = cfg.getVertex(elseBody).get();
        CfgVertex afterIfVertex = cfg.getVertex(afterIf).get();

        assertEdge(cfg, ifVertex, thenVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, elsIfVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, elsIfVertex, afterIfVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, elsIfVertex, elseVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, thenVertex, afterIfVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, elseVertex, afterIfVertex, CfgEdgeType.DIRECT);
    }

    @Test
    public void testPreprocessorInThenBranch() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                #If Server Then
                #EndIf
                A = 2;
            EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        EObject preprocessor = ifStatement.getIfPart().getStatements().get(0);
        EObject trailing = getElementsFromItem(((Preprocessor)preprocessor).getItemAfter()).get(0);

        CfgVertex conditionVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex preprocessorVertex = cfg.getVertex(((IfPreprocessorStatement)preprocessor).getIfPart()).get();

        Optional<CfgVertex> trailingVertex = cfg.getVertex(trailing);
        assertTrue("Statement after #EndIf must be a vertex", trailingVertex.isPresent());

        assertEdge(cfg, conditionVertex, preprocessorVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, trailingVertex.get(), cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testPreprocessorInElseBranch() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                A = 2;
            Else
                #If Server Then
                #EndIf
                A = 3;
            EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        EObject preprocessor = ifStatement.getElseStatements().get(0);
        EObject trailing = getElementsFromItem(((Preprocessor)preprocessor).getItemAfter()).get(0);

        CfgVertex conditionVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex preprocessorVertex = cfg.getVertex(((IfPreprocessorStatement)preprocessor).getIfPart()).get();

        Optional<CfgVertex> trailingVertex = cfg.getVertex(trailing);
        assertTrue("Statement after #EndIf must be a vertex", trailingVertex.isPresent());

        assertEdge(cfg, conditionVertex, preprocessorVertex, CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, trailingVertex.get(), cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testTwoStatementsAfterPreprocessorInThenBranch() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                #If Server Then
                #EndIf
                A = 2;
                A = 3;
            EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        EObject preprocessor = ifStatement.getIfPart().getStatements().get(0);
        List<? extends EObject> trailing = getElementsFromItem(((Preprocessor)preprocessor).getItemAfter());

        assertEquals("Both statements after #EndIf must be collected", 2, trailing.size());

        CfgVertex firstVertex = cfg.getVertex(trailing.get(0)).get();
        CfgVertex secondVertex = cfg.getVertex(trailing.get(1)).get();

        assertEdge(cfg, firstVertex, secondVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, secondVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testPreprocessorBodyInThenBranch() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                #If Server Then
                    A = 2;
                #EndIf
            EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        IfPreprocessorStatement preprocessor = (IfPreprocessorStatement)ifStatement.getIfPart().getStatements().get(0);

        Statement body = (Statement)blockCollector.collectItem(preprocessor.getIfPart().getItem()).get(0);

        CfgVertex conditionVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex preprocessorVertex = cfg.getVertex(preprocessor.getIfPart()).get();
        CfgVertex bodyVertex = cfg.getVertex(body).get();

        assertEdge(cfg, conditionVertex, preprocessorVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, preprocessorVertex, bodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, bodyVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testIfInsidePreprocessorInThenBranch() throws CoreException, IOException
    {
        String bsl = """
            If A = 1 Then
                #If Server Then
                    If A = 2 Then
                        A = 3;
                    EndIf;
                #EndIf
            EndIf
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement outerIf = (IfStatement)method.allStatements().get(0);
        IfPreprocessorStatement preprocessor = (IfPreprocessorStatement)outerIf.getIfPart().getStatements().get(0);
        IfStatement innerIf = (IfStatement)blockCollector.collectItem(preprocessor.getIfPart().getItem()).get(0);

        CfgVertex preprocessorVertex = cfg.getVertex(preprocessor.getIfPart()).get();
        CfgVertex innerConditionVertex = cfg.getVertex(innerIf.getIfPart()).get();
        CfgVertex innerBodyVertex = cfg.getVertex(innerIf.getIfPart().getStatements().get(0)).get();

        assertEdge(cfg, preprocessorVertex, innerConditionVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, innerConditionVertex, innerBodyVertex, CfgEdgeType.TRUE_BRANCH);
    }

}
