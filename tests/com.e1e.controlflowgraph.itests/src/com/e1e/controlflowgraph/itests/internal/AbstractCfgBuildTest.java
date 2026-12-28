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
package com.e1e.controlflowgraph.itests.internal;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.emf.ecore.EObject;

import com._1c.g5.v8.dt.bsl.model.IfStatement;
import com._1c.g5.v8.dt.bsl.model.LoopStatement;
import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.PreprocessorItem;
import com._1c.g5.v8.dt.bsl.model.PreprocessorItemDeclareStatement;
import com._1c.g5.v8.dt.bsl.model.PreprocessorItemStatements;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com.e1e.controlflowgraph.build.ControlFlowGraphBuilder;
import com.e1e.controlflowgraph.internal.BlockCollector;
import com.e1e.controlflowgraph.internal.CfgModule;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.e1e.controlflowgraph.model.ControlFlowGraph;
import com.google.inject.Guice;
import com.google.inject.Injector;

/**
 * The abstract class for CFG build tests.
 * 
 * @author Artem Samohvalov
 */
public abstract class AbstractCfgBuildTest
    extends AbstractSingleModuleTestBase
{
    protected final ControlFlowGraphBuilder controlFlowGraphBuilder;
    protected final BlockCollector blockCollector;

    public AbstractCfgBuildTest()
    {
        super();

        Injector injector = Guice.createInjector(new CfgModule());

        controlFlowGraphBuilder = injector.getInstance(ControlFlowGraphBuilder.class);
        blockCollector = injector.getInstance(BlockCollector.class);
    }

    protected CfgVertex getVertex(ControlFlowGraph cfg, Method method, int index)
    {
        return getVertex(cfg, method.allStatements(), index);
    }

    protected CfgVertex getVertex(ControlFlowGraph cfg, List<? extends EObject> statements, int index)
    {
        assertTrue("Size smaller than the index, size: " + statements.size() + ", index: " + index,
            statements.size() > index);

        EObject firstInit = statements.get(index);
        if (firstInit instanceof IfStatement ifStatement)
        {
            firstInit = ifStatement.getIfPart();
        }

        Optional<CfgVertex> firstInitVertex = cfg.getVertex(firstInit);
        assertTrue(firstInitVertex.isPresent());
        return firstInitVertex.get();
    }

    protected void assertGraphView(ControlFlowGraph cfg, Method method, GraphMap graphMap)
    {
        CfgVertex first = getVertex(cfg, method, graphMap.firstStatement());
        assertEdge(cfg, cfg.getEntry(), first, CfgEdgeType.DIRECT);

        for (GraphView graphView : graphMap.graphViews())
        {
            CfgVertex from = getVertex(cfg, method, graphView.statementFrom());
            CfgVertex to =
                graphView.statementTo() == -1 ? cfg.getExit() : getVertex(cfg, method, graphView.statementTo());
            assertEdge(cfg, from, to, graphView.type());
        }

        CfgVertex last = getVertex(cfg, method, graphMap.lastStatement());
        assertEdge(cfg, last, cfg.getExit(), CfgEdgeType.DIRECT);
    }

    public record GraphMap(Integer firstStatement, Integer lastStatement, List<GraphView> graphViews)
    {
    }

    public record GraphView(Integer statementFrom, Integer statementTo, CfgEdgeType type)
    {
    }

    protected void assertEdge(ControlFlowGraph cfg, CfgVertex source, CfgVertex target, CfgEdgeType expectedType)
    {
        boolean found = cfg.getAllEdges(source, target).stream().anyMatch(edge -> edge.getType() == expectedType);
        assertTrue("Expected edge " + expectedType.name() + " from " + source.getElement().toString() + " to "
            + target.getElement().toString(), found);
    }

    protected void assertNoEdge(ControlFlowGraph cfg, CfgVertex source, CfgVertex target, CfgEdgeType type)
    {
        boolean found = cfg.getAllEdges(source, target).stream().anyMatch(edge -> edge.getType() == type);
        assertFalse("Expected no edge " + type.name() + " from " + source.getElement().toString() + " to "
            + target.getElement().toString(), found);
    }

    protected <T extends LoopStatement> List<Statement> getLoopStatements(CfgVertex vertex)
    {
        return vertex.getElement(LoopStatement.class).get().getStatements();
    }

    protected Method load(String bsl) throws CoreException, IOException
    {
        loadProcedureCode(bsl);
        return getAndAssertCommonMethod();
    }

    protected List<? extends EObject> getElementsFromItem(PreprocessorItem item)
    {
        if (item instanceof PreprocessorItemDeclareStatement declarations)
        {
            return declarations.getDeclareStatements();
        }

        if (item instanceof PreprocessorItemStatements statements)
        {
            return statements.getStatements();
        }

        return List.of();
    }
}
