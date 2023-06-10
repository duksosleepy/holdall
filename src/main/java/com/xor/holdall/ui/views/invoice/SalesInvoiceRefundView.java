package com.xor.holdall.ui.views.invoice;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;

@Tag("sales-invoice-refund-editor")
@Route(value = "sales-invoice-refund", layout = MainLayout.class)
@PageTitle("Refund Invoice")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER,
        SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
@JsModule("./views/admin/invoice/refund/sales-invoice-refund-editor.ts")
public class SalesInvoiceRefundView extends Div implements HasUrlParameter<Long> {
    @Override
    public void setParameter(BeforeEvent event, Long orderId) {
        getElement().setAttribute("invoiceId", orderId.toString());
    }
}