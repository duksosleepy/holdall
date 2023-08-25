package com.xor.holdall.ui.views.settings;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;

@Tag("dispatch-carrier-api-editor")
@Route(value = "dispatch-carrier-api", layout = MainLayout.class)
@PageTitle("Dispatch Carrier API Settings")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
@JsModule("./views/admin/applicationsettings/dispatch-carrier-api-settings.ts")
public class DispatchCarriersAPIEditor extends LitTemplate {
}
