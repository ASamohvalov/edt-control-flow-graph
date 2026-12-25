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

import org.eclipse.emf.common.util.EList;

import com._1c.g5.v8.dt.bsl.model.IfPreprocessorStatement;
import com._1c.g5.v8.dt.bsl.model.PreprocessorConditional;
import com._1c.g5.v8.dt.bsl.model.PreprocessorIfConditional;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com.e1e.controlflowgraph.build.ICfgStatementProcessor;
import com.e1e.controlflowgraph.build.context.CfgBuildContext;
import com.google.inject.Singleton;

/**
 * Preprocessor of condition statements.
 *
 * @author Artem Samohvalov
 */
@Singleton
public class IfPreprocessorStatementProcessor
    implements ICfgStatementProcessor
{
    @Override
    public void process(Statement statement, CfgBuildContext context)
    {
        IfPreprocessorStatement ifPreprocessorStatement = (IfPreprocessorStatement)statement;

        PreprocessorIfConditional ifPart = ifPreprocessorStatement.getIfPart();
        EList<PreprocessorIfConditional> elsIfParts = ifPreprocessorStatement.getElsIfParts();
        PreprocessorConditional elseElement = ifPreprocessorStatement.getElseElement();

        elseElement.getItem();
    }
}
