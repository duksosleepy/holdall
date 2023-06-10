package com.xor.holdall.ui.views.invoice;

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

@Tag("invoice-editor")
@Route(value = "edit-invoice", layout = MainLayout.class)
@PageTitle("Edit Sales Invoice")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
@JsModule("./views/admin/invoice/invoice-editor.ts")
public class InvoiceEditor extends LitTemplate implements HasUrlParameter<Long> {
    @Override
    public void setParameter(BeforeEvent event, Long invoiceId) {
        getElement().setAttribute("invoiceId", invoiceId.toString());
    }
}
