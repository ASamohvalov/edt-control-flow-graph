/**
 * Copyright (C) 2026, 1C-Soft LLC
 */
package com.e1e.controlflowgraph.build.processor;

import com._1c.g5.v8.dt.bsl.model.Statement;

/**
 * Base statement processor used when building a control flow graph.
 *
 * @author Artem Samohvalov
 */
public abstract class StatementProcessor
{
    /**
     * Processes the statement.
     *
     * @param statement the statement to process, cannot be {@code null}
     */
    public abstract void processStatement(Statement statement);
}
