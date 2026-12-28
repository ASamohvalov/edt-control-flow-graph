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

    /**
     * Instantiates a new cfg vertex.
     *
     * @param type the type, cannot be {@code null}
     * @param element the element, cannot be {@code null}
     */
    public CfgVertex(CfgVertexType type, EObject element)
    {
        this.type = type;
        this.element = Optional.of(element);
    }

    /**
     * Instantiates a new cfg vertex.
     *
     * @param type the type, cannot be {@code null}
     */
    public CfgVertex(CfgVertexType type)
    {
        this.type = type;
        element = Optional.empty();
    }

    /**
     * Gets the element.
     *
     * @param <T> the generic type extends EObject
     * @param clazz the clazz, cannot be {@code null}
     * @return the element, never be {@code null}
     */
    public <T extends EObject> Optional<T> getElement(Class<T> clazz)
    {
        return element.filter(clazz::isInstance).map(clazz::cast);
    }

    /**
     * Gets the element.
     * the element can be: Statement, DeclareStatement, Conditional, PreprocessorIfConditional
     *
     * @return the element, cannot be {@code null}
     */
    public Optional<EObject> getElement()
    {
        return element;
    }

    /**
     * Sets the element.
     *
     * @param element the new element, cannot be {@code null}
     */
    public void setElement(EObject element)
    {
        this.element = Optional.of(element);
    }

    /**
     * Gets the type.
     *
     * @return the type, cannot be {@code null}
     */
    public CfgVertexType getType()
    {
        return type;
    }

    /**
     * Sets the type.
     *
     * @param type the new type, cannot be {@code null}
     */
    public void setType(CfgVertexType type)
    {
        this.type = type;
    }
}
