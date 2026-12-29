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

import java.util.Set;

import org.eclipse.xtext.RuleCall;
import org.eclipse.xtext.TerminalRule;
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
import com.google.inject.Provider;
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
    private static final Set<String> DELETE_START_RULES = Set.of("BEGIN_DELETE");

    private final BlockCollector blockCollector;
    private final Provider<ICfgBlockProcessor> blockProcessor;

    @Inject
    public RegionPreprocessorProcessor(BlockCollector blockCollector, Provider<ICfgBlockProcessor> blockProcessor)
    {
        this.blockCollector = blockCollector;
        this.blockProcessor = blockProcessor;
    }

    @Override
    public void process(RegionPreprocessor element, CfgBuildContext context)
    {
        if (!(element instanceof RegionPreprocessorStatement || element instanceof RegionPreprocessorDeclareStatement)
            || isDelete(element))
            return;

        blockProcessor.get().process(blockCollector.collectItem(element.getItem()), context);
    }

    private boolean isDelete(RegionPreprocessor element)
    {
        return DELETE_START_RULES.contains(getStartRuleName(element));
    }

    private String getStartRuleName(RegionPreprocessor element)
    {
        INode node = NodeModelUtils.findActualNodeFor(element);
        if (node == null)
            return "";

        for (ILeafNode leaf : node.getLeafNodes())
        {
            if (leaf.isHidden())
                continue;

            if (leaf.getGrammarElement() instanceof RuleCall call && call.getRule() instanceof TerminalRule rule)
                return rule.getName();

            return "";
        }

        return "";
    }
}
