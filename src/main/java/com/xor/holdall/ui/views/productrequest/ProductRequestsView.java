package com.xor.holdall.ui.views.productrequest;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;

@Tag("product-requests-view")
@Route(value = AppConstants.PAGE_PRODUCT_REQUEST_MANAGEMENT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_PRODUCT_REQUEST_MANAGEMENT)
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
                SystemUserDefaultRoles.STR_ROLE_EDITOR,
                SystemUserDefaultRoles.STR_ROLE_VIEWER })
@JsModule("./views/admin/productrequest/product-requests-view.ts")
public class ProductRequestsView extends LitTemplate {

}
