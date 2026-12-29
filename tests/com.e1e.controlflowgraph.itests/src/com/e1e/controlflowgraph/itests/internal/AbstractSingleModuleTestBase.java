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

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.IncrementalProjectBuilder;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.core.runtime.OperationCanceledException;
import org.eclipse.core.runtime.jobs.Job;
import org.junit.Before;

import com._1c.g5.v8.bm.core.IBmObject;
import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.Module;
import com._1c.g5.v8.dt.core.platform.IDtProject;
import com._1c.g5.v8.dt.metadata.mdclass.CommonModule;
import com.e1c.g5.v8.dt.testing.check.CheckTestBase;

/**
 * The abstract single module test base
 * 
 * @author Artem Samohvalov
 */
public abstract class AbstractSingleModuleTestBase
    extends CheckTestBase
{
    private static final String PROJECT_NAME = "CommonModule";
    private static final String COMMON_MODULE_FILE_NAME = "/src/CommonModules/CommonModule/Module.bsl";
    private static final String FQN = "CommonModule.CommonModule";
    private static final String COMMON_PROCEDURE_NAME = "A";

    private IDtProject dtProject;

    @Before
    public void setUp() throws CoreException
    {
        IProject project = testingWorkspace.getProject(getTestConfigurationName());

        if (!project.exists() || !project.isAccessible())
        {
            testingWorkspace.cleanUpWorkspace();
            dtProject = openProjectAndWaitForValidationFinish(getTestConfigurationName());
        }
        dtProject = dtProjectManager.getDtProject(project);
    }

    /**
     * Loads the module code and waits until validation finished.
     *
     * @param bsl the code of the module, cannot be {@code null}
     * @throws CoreException the core exception
     * @throws IOException Signals that an I/O exception has occurred.
     */
    protected void loadModuleCode(String bsl) throws CoreException, IOException
    {
        writeModuleContent(bsl.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Loads the procedure code and waits until validation finished.
     *
     * @param bsl the code of the module, cannot be {@code null}
     * @throws CoreException the core exception
     * @throws IOException Signals that an I/O exception has occurred.
     */
    protected void loadProcedureCode(String bsl) throws CoreException, IOException
    {
        StringBuilder builder = new StringBuilder();
        builder.append("Procedure ");
        builder.append(COMMON_PROCEDURE_NAME);
        builder.append("()\n");
        builder.append(bsl);
        if (!bsl.endsWith("\n"))
            builder.append('\n');
        builder.append("EndProcedure\n");

        writeModuleContent(builder.toString().getBytes(StandardCharsets.UTF_8));
    }

    protected void writeModuleContent(byte[] content) throws CoreException, IOException
    {
        IProject project = getProject().getWorkspaceProject();
        IFile file = project.getFile(getModuleFileName());

        try (InputStream inputStream = new ByteArrayInputStream(content))
        {
            if (file.exists())
            {
                file.setContents(inputStream, true, true, new NullProgressMonitor());
            }
            else
            {
                file.create(inputStream, true, new NullProgressMonitor());
            }
        }

        ResourcesPlugin.getWorkspace().build(IncrementalProjectBuilder.INCREMENTAL_BUILD, null);

        // As well as AUTO_BUILD-family job is being scheduled synchronously
        // So all we need is to wait for auto-build job is being finished
        // And also a little protection from direct file changes (without Eclipse
        // resource subsystem)
        project.refreshLocal(IResource.DEPTH_INFINITE, new NullProgressMonitor());
        try
        {
            Job.getJobManager().join(ResourcesPlugin.FAMILY_AUTO_BUILD, null);
            Job.getJobManager().join(ResourcesPlugin.FAMILY_MANUAL_BUILD, null);
        }
        catch (OperationCanceledException | InterruptedException e)
        {
            throw new IllegalStateException("Cannot update file:" + file.toString(), e); //$NON-NLS-1$
        }
        waitForDD(getProject());
    }

    protected IDtProject getProject()
    {
        return dtProject;
    }

    protected String getModuleFileName()
    {
        return COMMON_MODULE_FILE_NAME;
    }

    protected String getTestConfigurationName()
    {
        return PROJECT_NAME;
    }

    protected Module getModule()
    {
        IBmObject mdObject = getTopObjectByFqn(FQN, getProject());
        assertTrue(mdObject instanceof CommonModule);
        Module module = ((CommonModule)mdObject).getModule();
        assertNotNull(module);

        return module;
    }

    protected Method getAndAssertCommonMethod()
    {
        Optional<Method> method = getCommonMethod();
        assertTrue(method.isPresent());
        return method.get();
    }

    protected Optional<Method> getCommonMethod()
    {
        return getModule().allMethods()
            .stream()
            .filter(m -> COMMON_PROCEDURE_NAME.equalsIgnoreCase(m.getName()))
            .findFirst();
    }

    protected Method load(String bsl) throws CoreException, IOException
    {
        loadProcedureCode(bsl);
        return getAndAssertCommonMethod();
    }

    @Override
    protected boolean enableCleanUp()
    {
        return false;
    }
}
