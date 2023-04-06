package com.xor.holdall.ui.views.customer.companyaccount;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;

@Tag("company-business-account-registration-view")
@Route(value = AppConstants.PAGE_COMPANY_ACCOUNT_BUSINESS_VIEW, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_COMPANY_ACCOUNT_BUSINESS_VIEW)
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR })
@JsModule("./views/customer/companyaccount/company-account-business-registration.ts")
public class CompanyAccountBusinessView extends LitTemplate {

}
