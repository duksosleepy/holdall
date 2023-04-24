package com.xor.holdall.ui.views.purchase;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;

@Tag("admin-new-inventory-inward-view")
@Route(value = AppConstants.PAGE_NEW_INVENTORY_INWARD, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_NEW_INVENTORY_INWARD)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
@JsModule("./views/admin/purchase/new-inventory-inward-view.ts")
public class NewInventoryInwardView extends LitTemplate {

}