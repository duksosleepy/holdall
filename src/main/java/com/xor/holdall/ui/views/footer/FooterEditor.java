package com.xor.holdall.ui.views.footer;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;

@Tag("footer-details-editor")
@Route(value = AppConstants.PAGE_FOOTER_DETAILS, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_FOOTER_DETAILS)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
@JsModule("./views/admin/footer/footer-details-editor.ts")
public class FooterEditor extends LitTemplate {
}
