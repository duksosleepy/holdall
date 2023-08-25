package com.xor.holdall.ui.views.settings;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;

@Tag("payment-gateways-editor")
@Route(value = "payment-gateway-settings", layout = MainLayout.class)
@PageTitle("Payment Gateways")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
@JsModule("./views/admin/applicationsettings/payment-gateway-settings.ts")
public class PaymentGatewaysEditor extends LitTemplate {
}
