package com.xor.holdall.ui.views.orders;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;

@Tag("admin-new-order-view")
@Route(value = AppConstants.PAGE_NEW_ORDER, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_NEW_ORDER)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN,
        SystemUserDefaultRoles.STR_ROLE_EDITOR, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
@JsModule("./views/admin/orders/new-sales-order-view.ts")
public class NewSalesOrderView extends LitTemplate {

}