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

    public CfgVertex(CfgVertexType type, EObject element)
    {
        this.type = type;
        this.element = Optional.of(element);
    }

    public CfgVertex(CfgVertexType type)
    {
        this.type = type;
        element = Optional.empty();
    }

    public <T extends EObject> Optional<T> getElement(Class<T> clazz)
    {
        return element.filter(clazz::isInstance).map(clazz::cast);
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
