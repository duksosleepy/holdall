package com.xor.holdall.ui.views.inventoryrequest;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;

@Tag("inventory-requests-view")
@Route(value = "inventory-requests-view", layout = MainLayout.class)
@PageTitle("Inventory Requests")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
@JsModule("./views/admin/purchase/inventoryrequest/inventory-requests-view.ts")
public class InventoryRequestView extends Div {
}
