package com.e1e.controlflowgraph.model;

import org.jgrapht.graph.DefaultEdge;

/**
 * Control flow graph edge.
 *
 * @author Artem Samohvalov
 */
public class CfgEdge
    extends DefaultEdge
{
    private static final long serialVersionUID = 8713237292281848374L;

    private CfgEdgeType type;

    public CfgEdgeType getType()
    {
        return type;
    }

    public void setType(CfgEdgeType type)
    {
        this.type = type;
    }
}
