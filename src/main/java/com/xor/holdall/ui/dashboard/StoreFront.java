package com.xor.holdall.ui.dashboard;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.*;
import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;

@Tag("dashboard-view")
@Route(value = AppConstants.PAGE_STORE_FRONT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_STORE_FRONT)
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER })
public class StoreFront extends Div implements HasUrlParameter<String>, HasLogger {

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter String parameter) {
        event.forwardTo("/");
    }

}
