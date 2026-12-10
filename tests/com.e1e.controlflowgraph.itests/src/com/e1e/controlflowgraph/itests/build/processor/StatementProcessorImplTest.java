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

import org.eclipse.core.runtime.CoreException;
import org.junit.Ignore;
import org.junit.Test;

import com._1c.g5.v8.dt.bsl.model.Module;
import com.e1e.controlflowgraph.itests.internal.AbstractSingleModuleTestBase;
import com.e1e.controlflowgraph.model.ControlFlowGraph;

/**
 * 
 * @author Artem Samohvalov
 */
public class StatementProcessorImplTest
    extends AbstractSingleModuleTestBase
{

    @Ignore
    @Test
    public void testProcess() throws CoreException, IOException
    {
        String bsl = """
            Variable = 1;

            If Variable > 0 Then
            Variable = 2;
            ElsIf Variable < 0 Then
                Variable = 3;
            Else
                Variable = 4;
            EndIf;

            While Variable > 0 Do
                Variable = Variable - 1;
                If Variable = 2 Then
                    Continue;
                EndIf;
                If Variable = 1 Then
                    Break;
                EndIf;
            EndDo;

            For Counter = 1 To 10 Do
                Variable = Variable + Counter;
            EndDo;

            For Each Item In Array Do
                Variable = Variable + 1;
            EndDo;

            Try
                Variable = 1 / 0;
            Except
                Raise;
            EndTry;

            Return;
            """;

        loadProcedureCode(bsl);

        Module module = getModule();
        ControlFlowGraph graph = new ControlFlowGraph();
    }
}
