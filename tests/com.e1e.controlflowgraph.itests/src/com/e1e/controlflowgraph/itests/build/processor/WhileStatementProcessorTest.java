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

import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.emf.ecore.EObject;
import org.junit.Test;

import com._1c.g5.v8.dt.bsl.model.IfPreprocessorStatement;
import com._1c.g5.v8.dt.bsl.model.IfStatement;
import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com._1c.g5.v8.dt.bsl.model.WhileStatement;
import com.e1e.controlflowgraph.build.impl.processor.WhileStatementProcessor;
import com.e1e.controlflowgraph.itests.internal.AbstractCfgBuildTest;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * The test for {@link WhileStatementProcessor}
 * 
 * @author Artem Samohvalov
 */
public class WhileStatementProcessorTest
    extends AbstractCfgBuildTest
{

    @Test
    public void testWhile() throws CoreException, IOException
    {
        String bsl = """
            While True Do
                A = 1;
            EndDo;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex whileVertex = getVertex(cfg, method, 0);
        CfgVertex assignment = getVertex(cfg, getStatements(whileVertex), 0);

        assertEdge(cfg, cfg.getEntry(), whileVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, whileVertex, assignment, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, whileVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, assignment, whileVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, assignment, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testWhileEmpty() throws CoreException, IOException
    {
        String bsl = """
            While True Do
            EndDo;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex whileVertex = getVertex(cfg, method, 0);

        assertEdge(cfg, cfg.getEntry(), whileVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, whileVertex, whileVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, whileVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testWhileWithIf() throws CoreException, IOException
    {
        String bsl = """
            While True Do
                If True Then
                Endif;
            EndDo;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex whileVertex = getVertex(cfg, method, 0);
        CfgVertex conditionalVertex = getVertex(cfg, getStatements(whileVertex), 0);

        assertEdge(cfg, cfg.getEntry(), whileVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, whileVertex, conditionalVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, whileVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, conditionalVertex, whileVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditionalVertex, whileVertex, CfgEdgeType.FALSE_BRANCH);
        assertNoEdge(cfg, conditionalVertex, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testNestedWhile() throws CoreException, IOException
    {
        String bsl = """
            While True Do
                While True Do
                    A = 1;
                    While True Do
                        A = 2;
                    EndDo;
                EndDo;
            EndDo;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex whileVertex = getVertex(cfg, method, 0);

        CfgVertex subWhileVertex = getVertex(cfg, getStatements(whileVertex), 0);
        CfgVertex subSubWhileVertex = getVertex(cfg, getStatements(subWhileVertex), 1);

        CfgVertex statementfirst = getVertex(cfg, getStatements(subWhileVertex), 0);
        CfgVertex statementSecond = getVertex(cfg, getStatements(subSubWhileVertex), 0);

        assertEdge(cfg, cfg.getEntry(), whileVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, whileVertex, subWhileVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, whileVertex, cfg.getExit(), CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, subWhileVertex, statementfirst, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, subWhileVertex, whileVertex, CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, statementfirst, subSubWhileVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, subSubWhileVertex, statementSecond, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, subSubWhileVertex, subWhileVertex, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testWhileMultipleStatementsInBody() throws CoreException, IOException
    {
        String bsl = """
            While True Do
                A = 1;
                A = 2;
                A = 3;
            EndDo;
            A = 4;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex whileVertex = getVertex(cfg, method, 0);
        CfgVertex first = getVertex(cfg, getStatements(whileVertex), 0);
        CfgVertex second = getVertex(cfg, getStatements(whileVertex), 1);
        CfgVertex third = getVertex(cfg, getStatements(whileVertex), 2);
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, whileVertex, first, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, first, second, CfgEdgeType.DIRECT);
        assertEdge(cfg, second, third, CfgEdgeType.DIRECT);

        assertEdge(cfg, third, whileVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, first, whileVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, second, whileVertex, CfgEdgeType.JUMP);

        assertNoEdge(cfg, third, after, CfgEdgeType.DIRECT);
        assertEdge(cfg, whileVertex, after, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testWhileWithIfBranches() throws CoreException, IOException
    {
        String bsl = """
            While True Do
                If True Then
                    A = 1;
                Else
                    A = 2;
                EndIf;
            EndDo;
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        CfgVertex whileVertex = getVertex(cfg, method, 0);
        CfgVertex conditional = getVertex(cfg, getStatements(whileVertex), 0);
        IfStatement ifStatement = (IfStatement)getStatements(whileVertex).get(0);
        CfgVertex thenVertex = cfg.getVertex(ifStatement.getIfPart().getStatements().get(0)).get();
        CfgVertex elseVertex = cfg.getVertex(ifStatement.getElseStatements().get(0)).get();
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, whileVertex, conditional, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, thenVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, conditional, elseVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, thenVertex, whileVertex, CfgEdgeType.JUMP);
        assertEdge(cfg, elseVertex, whileVertex, CfgEdgeType.JUMP);
        assertNoEdge(cfg, thenVertex, after, CfgEdgeType.DIRECT);
        assertNoEdge(cfg, elseVertex, after, CfgEdgeType.DIRECT);

        assertEdge(cfg, whileVertex, after, CfgEdgeType.FALSE_BRANCH);
    }

    @Test
    public void testWhileInIf() throws CoreException, IOException
    {
        String bsl = """
            If True Then
                While True Do
                    A = 1;
                EndDo;
            Else
                A = 2;
            EndIf;
            A = 3;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        IfStatement ifStatement = (IfStatement)method.allStatements().get(0);
        WhileStatement whileStatement = (WhileStatement)ifStatement.getIfPart().getStatements().get(0);
        Statement elseBody = ifStatement.getElseStatements().get(0);

        CfgVertex ifVertex = cfg.getVertex(ifStatement.getIfPart()).get();
        CfgVertex whileVertex = cfg.getVertex(whileStatement).get();
        CfgVertex bodyVertex = cfg.getVertex(whileStatement.getStatements().get(0)).get();
        CfgVertex elseVertex = cfg.getVertex(elseBody).get();
        CfgVertex after = getVertex(cfg, method, 1);

        assertEdge(cfg, cfg.getEntry(), ifVertex, CfgEdgeType.DIRECT);
        assertEdge(cfg, ifVertex, whileVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, ifVertex, elseVertex, CfgEdgeType.FALSE_BRANCH);

        assertEdge(cfg, whileVertex, bodyVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, bodyVertex, whileVertex, CfgEdgeType.JUMP);

        assertEdge(cfg, whileVertex, after, CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, elseVertex, after, CfgEdgeType.DIRECT);
        assertEdge(cfg, after, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    @Test
    public void testPreprocessorInLoopBody() throws CoreException, IOException
    {
        String bsl = """
            While A = 1 Do
                #If Server Then
                #EndIf
                A = 2;
            EndDo;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        WhileStatement loop = (WhileStatement)method.allStatements().get(0);
        IfPreprocessorStatement preprocessor = (IfPreprocessorStatement)loop.getStatements().get(0);
        EObject trailing = getElementsFromItem(preprocessor.getItemAfter()).get(0);

        CfgVertex loopVertex = cfg.getVertex(loop).get();
        CfgVertex preprocessorVertex = cfg.getVertex(preprocessor.getIfPart()).get();

        Optional<CfgVertex> trailingVertex = cfg.getVertex(trailing);
        assertTrue("Statement after #EndIf must be a vertex", trailingVertex.isPresent());

        assertEdge(cfg, loopVertex, preprocessorVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, preprocessorVertex, trailingVertex.get(), CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, preprocessorVertex, trailingVertex.get(), CfgEdgeType.FALSE_BRANCH);
        assertEdge(cfg, trailingVertex.get(), loopVertex, CfgEdgeType.JUMP);
    }

    @Test
    public void testBreakInsidePreprocessorInLoopBody() throws CoreException, IOException
    {
        String bsl = """
            While A = 1 Do
                #If Server Then
                    Break;
                #EndIf
            EndDo;
            A = 2;
            """;

        loadProcedureCode(bsl);

        Method method = getCommonMethod().get();
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(method);

        WhileStatement loop = (WhileStatement)method.allStatements().get(0);
        IfPreprocessorStatement preprocessor = (IfPreprocessorStatement)loop.getStatements().get(0);
        Statement breakStatement = (Statement)getElementsFromItem(preprocessor.getIfPart().getItem()).get(0);
        Statement afterLoop = method.allStatements().get(1);

        CfgVertex preprocessorVertex = cfg.getVertex(preprocessor.getIfPart()).get();
        CfgVertex breakVertex = cfg.getVertex(breakStatement).get();
        CfgVertex afterLoopVertex = cfg.getVertex(afterLoop).get();

        assertEdge(cfg, preprocessorVertex, breakVertex, CfgEdgeType.TRUE_BRANCH);
        assertEdge(cfg, breakVertex, afterLoopVertex, CfgEdgeType.JUMP);
    }

    private List<Statement> getStatements(CfgVertex whileVertex)
    {
        return whileVertex.getElement(WhileStatement.class).get().getStatements();
    }
}
