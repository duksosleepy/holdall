package com.xor.holdall.ui.views.orders;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;

@Tag("admin-new-exchange-order-view")
@Route(value = AppConstants.PAGE_NEW_EXCHANGE_ORDER_VIEW, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_NEW_EXCHANGE_ORDER_VIEW)
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR })
@JsModule("./views/admin/sales/orders/admin-new-exchange-order-view.ts")
public class AdminNewExchangeOrderView extends LitTemplate implements HasUrlParameter<Long> {

    @Override
    public void setParameter(BeforeEvent event, Long orderId) {
        getElement().setAttribute("orderId", orderId.toString());
    }
}
