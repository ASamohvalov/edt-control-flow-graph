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
package com.e1e.controlflowgraph.build.impl.processor;

import java.util.List;

import com._1c.g5.v8.dt.bsl.model.LoopStatement;
import com.e1e.controlflowgraph.build.ICfgBlockProcessor;
import com.e1e.controlflowgraph.build.ICfgElementProcessor;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;
import com.e1e.controlflowgraph.build.context.CfgBuildLoopContext;
import com.e1e.controlflowgraph.internal.BlockCollector;
import com.e1e.controlflowgraph.model.CfgEdgeType;
import com.e1e.controlflowgraph.model.CfgVertex;
import com.google.inject.Provider;

/**
 * The abstract processor for LoopStatament
 * 
 * @author Artem Samohvalov
 */
public abstract class AbstractLoopStatementProcessor
    implements ICfgElementProcessor<LoopStatement>
{
    private final Provider<ICfgBlockProcessor> blockProcessor;
    private final BlockCollector blockCollector;

    public AbstractLoopStatementProcessor(Provider<ICfgBlockProcessor> blockProcessor, BlockCollector blockCollector)
    {
        this.blockProcessor = blockProcessor;
        this.blockCollector = blockCollector;
    }

    @Override
    public void process(LoopStatement loopStatement, CfgBuildContext context)
    {
        CfgVertex loopVertex = context.addVertex(loopStatement);
        CfgBuildContext truePath = context.fork();

        CfgBuildLoopContext loops = context.getLoopContext();
        loops.enter(loopVertex);

        truePath.getFrontier().addPendingEdge(loopVertex, CfgEdgeType.TRUE_BRANCH);

        blockProcessor.get().process(blockCollector.collect(loopStatement.getStatements()), truePath);

        truePath.getFrontier().connectTo(loopVertex, CfgEdgeType.JUMP); // connect last vertex with loop start
        List<CfgVertex> breakSources = loops.exit();

        context.getFrontier().clearFlow();
        context.getFrontier().addPendingEdge(loopVertex, CfgEdgeType.FALSE_BRANCH);

        for (CfgVertex breakSource : breakSources)
        {
            context.getFrontier().addPendingEdge(breakSource, CfgEdgeType.JUMP);
        }
    }
}
