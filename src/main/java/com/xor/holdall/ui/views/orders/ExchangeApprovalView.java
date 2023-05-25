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

@Tag("exchange-orders-approval-view")
@Route(value = AppConstants.PAGE_EXCHANGE_APPROVAL_VIEW, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_PAGE_EXCHANGE_APPROVAL_VIEW)
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER })
@JsModule("./views/admin/sales/orders/exchange-orders-approval-view.ts")
public class ExchangeApprovalView extends LitTemplate {

}
