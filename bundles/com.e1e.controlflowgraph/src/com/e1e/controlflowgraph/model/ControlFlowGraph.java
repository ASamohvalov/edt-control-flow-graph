package com.e1e.controlflowgraph.model;

import java.util.function.Supplier;

import org.jgrapht.graph.DirectedMultigraph;

/**
 * Control flow graph.
 *
 * @author Artem Samohvalov
 */
public class ControlFlowGraph
    extends DirectedMultigraph<CfgVertex, CfgEdge>
{
    private static final long serialVersionUID = -463549544931511305L;

    public ControlFlowGraph(Class<? extends CfgEdge> edgeClass)
    {
        super(edgeClass);
    }

    public ControlFlowGraph(Supplier<CfgVertex> vertexSupplier, Supplier<CfgEdge> edgeSupplier, boolean weighted)
    {
        super(vertexSupplier, edgeSupplier, weighted);
    }
}
