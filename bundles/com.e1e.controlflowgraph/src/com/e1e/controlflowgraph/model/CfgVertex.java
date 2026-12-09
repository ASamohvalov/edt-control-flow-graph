package com.e1e.controlflowgraph.model;

import java.util.Optional;

import org.eclipse.emf.ecore.EObject;

/**
 * Control flow graph vertex.
 *
 * @author Artem Samohvalov
 */
public class CfgVertex
{
    private Optional<EObject> element;
    private CfgVertexType type;

    public <T extends EObject> Optional<EObject> getElement(Class<T> clazz)
    {
        if (element.isPresent() && clazz.isInstance(element.get()))
        {
            return Optional.of(element.get());
        }
        return Optional.empty();
    }

    public Optional<EObject> getElement()
    {
        return element;
    }

    public void setElement(EObject element)
    {
        this.element = Optional.of(element);
    }

    public CfgVertexType getType()
    {
        return type;
    }

    public void setType(CfgVertexType type)
    {
        this.type = type;
    }
}
