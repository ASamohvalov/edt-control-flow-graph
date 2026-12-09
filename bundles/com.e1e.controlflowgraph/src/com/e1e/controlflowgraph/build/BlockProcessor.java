package com.e1e.controlflowgraph.build;

import java.util.Collection;

import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.Statement;

/**
 * The Class BlockProcessor.
 *
 * @author Artem Samohvalov
 */
public class BlockProcessor
{

    /**
     * Process.
     *
     * @param method the method, can be {@code null}
     */
    void process(Method method)
    {
        if (method == null)
            return;

        process(method.allStatements());
    }

    /**
     * Process.
     *
     * @param statements the statements, cannot be {@code null}
     */
    void process(Collection<Statement> statements)
    {

    }
}
