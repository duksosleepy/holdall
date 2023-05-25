package com.xor.holdall.ui.views.salespackage;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;

@Tag("sales-order-package-editor")
@Route(value = "sales-package-editor", layout = MainLayout.class)
@PageTitle("Package Editor")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
@JsModule("./views/admin/sales/salesorderpackage/sales-order-package-editor.ts")
public class SalesPackageEditor extends LitTemplate implements HasUrlParameter<Long> {

    @Override
    public void setParameter(BeforeEvent event, Long orderId) {
        getElement().setAttribute("orderId", orderId.toString());
    }
}