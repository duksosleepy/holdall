package com.xor.holdall.ui.views.settings;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.security.RolesAllowed;

@Tag("application-settings-editor")
@Route(value = AppConstants.PAGE_APPLICATION_SETTINGS_EDITOR, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_APPLICATION_SETTINGS_EDITOR)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
@JsModule("./views/admin/applicationsettings/application-settings-editor.ts")
public class ApplicationSettingsEditor extends LitTemplate {
}
