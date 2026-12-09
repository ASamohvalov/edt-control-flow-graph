/**
 * Copyright (C) 2020, 1C-Soft LLC
 */
package com.e1e.controlflowgraph.ui;

import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Plugin;
import org.eclipse.core.runtime.Status;
import org.osgi.framework.BundleContext;

/**
 * This class is the entry point of the plug-in.
 * It should contain the plug-in initialization logic
 * as well as the actions required on plug-in shutdown. <br>
 *
 * The class also provides a number of methods for convenient error logging.
 *
 * @author Artem Samohvalov
 */
public class Activator
    extends Plugin
{
    public static final String PLUGIN_ID = "com.example.dt.plugin.ui"; //$NON-NLS-1$
    private static Activator plugin;

    private BundleContext bundleContext;

    /**
     * Returns the plug-in instance. The plug-in instance provides access to various Eclipse mechanisms,
     * such as:
     * <ul>
     * <li>plug-in error logging journal</li>
     * <li>plug-in preferences mechanism</li>
     * <li>descriptors mechanism</li>
     * </ul>
     *
     * @return the plug-in instance, must never return {@code null}
     */
    public static Activator getDefault()
    {
        return plugin;
    }

    /**
     * Writes an event status to the plug-in log.
     *
     * @param status the event status to log, cannot be {@code null}.
     * The status contains information about the event that occurred (execution error,
     * various warnings) recorded by the plug-in logic.
     */
    public static void log(IStatus status)
    {
        plugin.getLog().log(status);
    }

    /**
     * Writes an exception to the plug-in log.
     *
     * @param throwable the thrown exception, cannot be {@code null}
     */
    public static void logError(Throwable throwable)
    {
        log(createErrorStatus(throwable.getMessage(), throwable));
    }

    /**
     * Creates an error status for the plug-in log from the thrown exception and its description.
     *
     * @param message description of the thrown exception, cannot be {@code null}
     * @param throwable the thrown exception, can be {@code null}
     * @return the created status, cannot be {@code null}
     */
    public static IStatus createErrorStatus(String message, Throwable throwable)
    {
        return new Status(IStatus.ERROR, PLUGIN_ID, 0, message, throwable);
    }

    /**
     * Creates a warning status for the plug-in log.
     *
     * @param message description of the warning, cannot be {@code null}
     * @return the created status, cannot be {@code null}
     */
    public static IStatus createWarningStatus(String message)
    {
        return new Status(IStatus.WARNING, PLUGIN_ID, 0, message, null);
    }

    /**
     * Creates a warning status for the plug-in log from the thrown exception and its description.
     *
     * @param message description of the thrown exception, cannot be {@code null}
     * @param throwable the thrown exception, can be {@code null}
     * @return the created status, cannot be {@code null}
     */
    public static IStatus createWarningStatus(final String message,
        Exception throwable)
    {
        return new Status(IStatus.WARNING, PLUGIN_ID, 0, message, throwable);
    }

    /**
     * This method is the entry point of the plug-in.
     *
     * @param bundleContext the object created by the OSGi Framework to access various services, for example,
     * for working with file resources inside the project
     */
    @Override
    public void start(BundleContext bundleContext) throws Exception
    {
        super.start(bundleContext);

        this.bundleContext = bundleContext;
        plugin = this;
    }

    /**
     * This method is called on plug-in shutdown.
     *
     * @param bundleContext the object created by the OSGi Framework to access various services, for example,
     * for working with file resources inside the project
     */
    @Override
    public void stop(BundleContext bundleContext) throws Exception
    {
        plugin = null;
        super.stop(bundleContext);
    }

    /**
     * Returns the object created by the OSGi Framework to access various services, for example, for working with
     * file resources inside the project.
     *
     * @return the object created by the OSGi Framework to access various services, for example, for working with
     * file resources inside the project
     */
    protected BundleContext getContext()
    {
        return bundleContext;
    }
}
