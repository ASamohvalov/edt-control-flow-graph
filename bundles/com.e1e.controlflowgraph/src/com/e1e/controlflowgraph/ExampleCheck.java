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
package com.e1e.controlflowgraph;

import static com._1c.g5.v8.dt.bsl.model.BslPackage.Literals.METHOD;

import java.text.MessageFormat;
import java.util.List;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.EcoreUtil2;

import com._1c.g5.v8.dt.bsl.model.Method;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com._1c.g5.v8.dt.bsl.model.util.BslUtil;
import com._1c.g5.v8.dt.mcore.McorePackage;
import com.e1c.g5.v8.dt.check.CheckComplexity;
import com.e1c.g5.v8.dt.check.ICheckParameters;
import com.e1c.g5.v8.dt.check.components.BasicCheck;
import com.e1c.g5.v8.dt.check.settings.IssueSeverity;
import com.e1c.g5.v8.dt.check.settings.IssueType;

/**
 * Example of a module check extension.
 * See https://edt.1c.ru/dev/ru/docs/plugins/dev/lang/ for details.
 *
 * @author Artem Samohvalov
 */
public class ExampleCheck
    extends BasicCheck<Void>
{
    /**
     * This check identifier
     */
    public static final String CHECK_ID = "example-method-name-start-with-capital-letter"; //$NON-NLS-1$

    @Override
    public String getCheckId()
    {
        return CHECK_ID;
    }

    @Override
    protected void configureCheck(CheckConfigurer builder)
    {
        builder.title(Messages.ExampleCheck_Title)
            .complexity(CheckComplexity.NORMAL)
            .severity(IssueSeverity.MINOR)
            .issueType(IssueType.CODE_STYLE)
            .module()
            .checkedObjectType(METHOD);
    }

    @Override
    protected void check(Object object, ResultAcceptor resultAcceptor, ICheckParameters parameters,
        IProgressMonitor monitor)
    {
        if (monitor.isCanceled())
        {
            return;
        }

        int a = 1;
        if (a != 1)
        {
            return;
        }

        Method method = (Method)object;
        List<EObject> allContentsOfType = EcoreUtil2.getAllContentsOfType(method.eContainer(), EObject.class);
//        com._1c.g5.v8.dt.bsl.model.Module eContainer = (com._1c.g5.v8.dt.bsl.model.Module)method.eContainer();
//        eContainer.allDeclareStatements();
//        method.getStatements()
        BslUtil.allStatements(method);
        BslUtil.allDeclareStatements(method);

        EcoreUtil2.getAllContents(method, false);
        EcoreUtil2.getAllContentsOfType(method, Statement.class);
//        for (Statement statement : method.getStatements())
//        {
//            printTree(statement, 0);
//        }

        System.out.println("getStatements: " + method.getStatements().size());
        System.out.println("allStatements: " + method.allStatements().size());

        System.out.println("getDeclareStatements: " + method.getDeclareStatements().size());

        System.out.println("allDeclareStatements: " + method.allDeclareStatements().size());

        System.out.println("method eContents: " + method.eContents());
        System.out.println("method eAllContents: " + method.eAllContents());

        method.getDeclareStatements();
        if (!Character.isUpperCase(method.getName().charAt(0)))
        {
            String message = MessageFormat
                .format(Messages.ExampleCheck_Name_of_method__0__should_start_with_capital_letter, method.getName());
            resultAcceptor.addIssue(message, McorePackage.Literals.NAMED_ELEMENT__NAME);
        }
    }

    private void printTree(EObject object, int depth)
    {
        String indent = " ".repeat(depth * 2);

        System.out.println(indent + object.eClass().getName() + " | feature: "
            + (object.eContainingFeature() != null ? object.eContainingFeature().getName() : "root"));

        for (EObject child : object.eContents())
        {
            printTree(child, depth + 1);
        }
    }
}
