package com.xor.holdall.ui.views.settings;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;

@Tag("application-settings-editor")
@Route(value = "edit-profile-backend", layout = MainLayout.class)
@PageTitle("Edit Profile")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
        SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE,
        SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
//@JsModule("./views/admin/applicationsettings/application-settings-editor.ts")
public class UserProfileEditor extends LitTemplate {
}
