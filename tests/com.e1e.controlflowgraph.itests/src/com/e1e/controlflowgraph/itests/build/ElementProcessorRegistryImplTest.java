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
package com.e1e.controlflowgraph.itests.build;

import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import com._1c.g5.v8.dt.bsl.model.BreakStatement;
import com._1c.g5.v8.dt.bsl.model.ContinueStatement;
import com._1c.g5.v8.dt.bsl.model.ForEachStatement;
import com._1c.g5.v8.dt.bsl.model.ForStatement;
import com._1c.g5.v8.dt.bsl.model.IfPreprocessorStatement;
import com._1c.g5.v8.dt.bsl.model.IfStatement;
import com._1c.g5.v8.dt.bsl.model.RaiseStatement;
import com._1c.g5.v8.dt.bsl.model.RegionPreprocessor;
import com._1c.g5.v8.dt.bsl.model.RegionPreprocessorDeclareStatement;
import com._1c.g5.v8.dt.bsl.model.RegionPreprocessorStatement;
import com._1c.g5.v8.dt.bsl.model.ReturnStatement;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com._1c.g5.v8.dt.bsl.model.TryExceptStatement;
import com._1c.g5.v8.dt.bsl.model.WhileStatement;
import com.e1e.controlflowgraph.build.ICfgElementProcessorRegistry;
import com.e1e.controlflowgraph.build.impl.ElementProcessorRegistryImpl;
import com.e1e.controlflowgraph.build.impl.processor.BreakStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.ContinueStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.ElementProcessorImpl;
import com.e1e.controlflowgraph.build.impl.processor.ForEachStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.ForStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.IfPreprocessorProcessor;
import com.e1e.controlflowgraph.build.impl.processor.IfStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.RaiseStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.RegionPreprocessorProcessor;
import com.e1e.controlflowgraph.build.impl.processor.ReturnStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.TryExceptStatementProcessor;
import com.e1e.controlflowgraph.build.impl.processor.WhileStatementProcessor;
import com.e1e.controlflowgraph.internal.CfgModule;
import com.google.inject.Guice;
import com.google.inject.Injector;

/**
 * The test for {@link ElementProcessorRegistryImpl}
 * 
 * @author Artem Samohvalov
 */
public class ElementProcessorRegistryImplTest
{
    private ICfgElementProcessorRegistry registry;

    @Before
    public void setUp()
    {
        Injector injector = Guice.createInjector(new CfgModule());
        registry = injector.getInstance(ICfgElementProcessorRegistry.class);
    }

    @Test
    public void testReturnsIfStatementProcessor()
    {
        assertTrue(registry.getProcessor(IfStatement.class) instanceof IfStatementProcessor);
    }

    @Test
    public void testReturnsIfPreprocessorStatementProcessor()
    {
        assertTrue(registry.getProcessor(IfPreprocessorStatement.class) instanceof IfPreprocessorProcessor);
    }

    @Test
    public void testReturnsTryExceptStatementProcessor()
    {
        assertTrue(registry.getProcessor(TryExceptStatement.class) instanceof TryExceptStatementProcessor);
    }

    @Test
    public void testReturnsBreakStatementProcessor()
    {
        assertTrue(registry.getProcessor(BreakStatement.class) instanceof BreakStatementProcessor);
    }

    @Test
    public void testReturnsReturnStatementProcessor()
    {
        assertTrue(registry.getProcessor(ReturnStatement.class) instanceof ReturnStatementProcessor);
    }

    @Test
    public void testReturnsRaiseStatementProcessor()
    {
        assertTrue(registry.getProcessor(RaiseStatement.class) instanceof RaiseStatementProcessor);
    }

    @Test
    public void testReturnsContinueStatementProcessor()
    {
        assertTrue(registry.getProcessor(ContinueStatement.class) instanceof ContinueStatementProcessor);
    }

    @Test
    public void testReturnsForEachStatementProcessor()
    {
        assertTrue(registry.getProcessor(ForEachStatement.class) instanceof ForEachStatementProcessor);
    }

    @Test
    public void testReturnsForStatementProcessor()
    {
        assertTrue(registry.getProcessor(ForStatement.class) instanceof ForStatementProcessor);
    }

    @Test
    public void testReturnsWhileStatementProcessor()
    {
        assertTrue(registry.getProcessor(WhileStatement.class) instanceof WhileStatementProcessor);
    }

    @Test
    public void testReturnsRegionPreprocessorProcessor()
    {
        assertTrue(registry.getProcessor(RegionPreprocessor.class) instanceof RegionPreprocessorProcessor);
        assertTrue(registry.getProcessor(RegionPreprocessorStatement.class) instanceof RegionPreprocessorProcessor);
        assertTrue(
            registry.getProcessor(RegionPreprocessorDeclareStatement.class) instanceof RegionPreprocessorProcessor);
    }

    @Test
    public void testReturnsStatementProcessor()
    {
        assertTrue(registry.getProcessor(Statement.class) instanceof ElementProcessorImpl);
    }
}
