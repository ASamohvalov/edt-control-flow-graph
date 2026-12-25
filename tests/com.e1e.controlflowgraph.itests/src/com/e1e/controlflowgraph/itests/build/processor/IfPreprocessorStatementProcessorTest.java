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

import java.io.IOException;
import java.util.List;

import org.eclipse.core.runtime.CoreException;
import org.junit.Test;

import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com._1c.g5.v8.dt.bsl.model.util.BslUtil;
import com.e1e.controlflowgraph.itests.internal.AbstractCfgBuildTest;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * 
 * @author Artem Samohvalov
 */
public class IfPreprocessorStatementProcessorTest
    extends AbstractCfgBuildTest
{

    @Test
    public void testIf() throws CoreException, IOException
    {
        String bsl = """
            A = 1;

            #Delete
                A = 1;
            #Insert
                A = 2;
            #EndInsert

            #If Server Then
                A = 1;
            #EndIf
            """;

        loadProcedureCode(bsl);
        ControlFlowGraph cfg = controlFlowGraphBuilder.build(getAndAssertCommonMethod());
        Method method = getAndAssertCommonMethod();

        method.allDeclareStatements();
        method.allStatements();
        List<Statement> allItems = BslUtil.allStatements(method);
        allItems.size();

//        CfgVertex ifPrepocessor = getVertex(cfg, method, 0);
//        CfgVertex assign = getVertex(cfg, null, 0);
    }

}
