package com.xor.holdall.ui.views.customer.companyaccount;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.*;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;
import java.util.Objects;

@Tag("company-account-registration")
@Route(value = AppConstants.PAGE_NEW_COMPANY_ACCOUNT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_NEW_COMPANY_ACCOUNT)
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN,
        SystemUserDefaultRoles.STR_ROLE_EDITOR, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR })
@JsModule("./views/customer/companyaccount/company-account-registration.ts")
public class NewCompanyAccountView extends LitTemplate implements HasUrlParameter<Long> {

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Long toEditId) {
        if (Objects.nonNull(toEditId)) {
            getElement().setAttribute("toEditId", toEditId.toString());
        }
    }
}
