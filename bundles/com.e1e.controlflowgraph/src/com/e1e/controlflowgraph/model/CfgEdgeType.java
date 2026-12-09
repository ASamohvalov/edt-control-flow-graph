package com.e1e.controlflowgraph.model;

/**
 * Control flow graph edge type.
 *
 * @author Artem Samohvalov
 */
public enum CfgEdgeType
{
    DIRECT,
    TRUE_BRANCH,
    FALSE_BRANCH,
    JUMP
}
