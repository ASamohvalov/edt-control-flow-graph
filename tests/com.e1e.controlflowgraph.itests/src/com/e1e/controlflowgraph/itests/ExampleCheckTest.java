/**
 * Copyright (C) 2020, 1C-Soft LLC
 */
package com.e1e.controlflowgraph.itests;

import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.e1c.g5.v8.dt.testing.check.SingleProjectReadOnlyCheckTestBase;

/**
 * Example of a check test.
 *
 * See https://edt.1c.ru/dev/ru/docs/plugins/dev/testing/ for more information on writing tests.
 *
 * @author Artem Samohvalov
 */
public class ExampleCheckTest
    extends SingleProjectReadOnlyCheckTestBase
{
    private static final String PROJECT_NAME = "test"; //$NON-NLS-1$

    @Test
    public void testMethodStartsWithCapitalLetterWarning() throws Exception
    {
        assertTrue(true);
    }

    @Override
    protected String getTestConfigurationName()
    {
        return PROJECT_NAME;
    }
}
