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

import org.eclipse.xtext.nodemodel.ILeafNode;
import org.eclipse.xtext.nodemodel.INode;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;

import com._1c.g5.v8.dt.bsl.model.RegionPreprocessor;
import com._1c.g5.v8.dt.bsl.model.RegionPreprocessorDeclareStatement;
import com._1c.g5.v8.dt.bsl.model.RegionPreprocessorStatement;
import com.e1e.controlflowgraph.build.ICfgBlockProcessor;
import com.e1e.controlflowgraph.build.ICfgElementProcessor;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;
import com.e1e.controlflowgraph.internal.BlockCollector;
import com.google.inject.Inject;
import com.google.inject.Singleton;

/**
 * The processor for region preprocessors.
 * 
 * @author Artem Samohvalov
 */
@Singleton
public class RegionPreprocessorProcessor
    implements ICfgElementProcessor<RegionPreprocessor>
{
    private final BlockCollector blockCollector;
    private final ICfgBlockProcessor blockProcessor;

    @Inject
    public RegionPreprocessorProcessor(BlockCollector blockCollector, ICfgBlockProcessor blockProcessor)
    {
        this.blockCollector = blockCollector;
        this.blockProcessor = blockProcessor;
    }

    @Override
    public void process(RegionPreprocessor element, CfgBuildContext context)
    {
        if (!(element instanceof RegionPreprocessorStatement || element instanceof RegionPreprocessorDeclareStatement))
            return;

        INode node = NodeModelUtils.findActualNodeFor(element);
        for (ILeafNode leafNode : node.getLeafNodes())
        {
            if (isPreprocessorDeleteStart(leafNode))
                return;
        }

        blockProcessor.process(blockCollector.collectItem(element.getItem()), context);
    }

    private boolean isPreprocessorDeleteStart(ILeafNode leafNode)
    {
        // TODO
//    return leafNode.getGrammarElement() instanceof RuleCall
//    && ((RuleCall)leafNode.getGrammarElement()).getRule() instanceof TerminalRule
//    && preprocessorDeleteStartRuleNames
//    .contains(((RuleCall)leafNode.getGrammarElement()).getRule().getName());
        return false;
    }
}
