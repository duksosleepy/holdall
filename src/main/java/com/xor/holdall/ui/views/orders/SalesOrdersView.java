package com.xor.holdall.ui.views.orders;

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

@Tag("sales-orders-view")
@Route(value = AppConstants.PAGE_ORDER_MANAGEMENT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_ORDER_MANAGEMENT)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
        SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
@JsModule("./views/admin/sales/orders/sales-orders-view.ts")
public class SalesOrdersView extends LitTemplate implements BeforeEnterObserver {
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var queryParams = event.getLocation().getQueryParameters().getParameters();
        var selectedTab = queryParams.get("selectedTab");
        if (CollectionUtils.isNotEmpty(selectedTab)) {
            getElement().setAttribute("selectedTab", selectedTab.get(0));
        }
    }
}