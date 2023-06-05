package com.xor.holdall.ui.views.customer;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.component.template.Id;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.service.user.customer.CustomerService;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.views.HasNotifications;
import com.xor.vaadinstarter.ui.views.user.UserPasswordChangeView;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.RolesAllowed;
import java.util.Objects;

@Tag("admin-customer-details-view")
@Route(value = AppConstants.PAGE_CUSTOMER_DETAILS_VIEW, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_CUSTOMER_DETAILS_VIEW)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
@JsModule("./views/admin/customer/admin-customer-details-view.ts")
public class CustomerDetailsView extends LitTemplate implements HasUrlParameter<Long>, HasNotifications {

    private final UserPasswordChangeView passwordChangeView;
    private final CustomerService service;
    private Customer currentCustomer;

    @Id("change-password-button")
    private Button changePasswButton;

    @Id("change-activation-button")
    private Button changeActivationButton;

    @Autowired
    public CustomerDetailsView(UserPasswordChangeView passwordChangeView, CustomerService service) {
        this.passwordChangeView = passwordChangeView;
        this.service = service;

        changePasswButton.addClickListener(evt -> this.changePassword(this.currentCustomer));
        changeActivationButton.addClickListener(evt -> {
            assert this.currentCustomer.getUserAccount() != null;
            if (this.currentCustomer.getUserAccount().getAccountNonExpired()) {
                this.deactivateAccount(this.currentCustomer);
            } else {
                this.activateAccount(this.currentCustomer);
            }
        });
    }

    @Override
    public void setParameter(BeforeEvent event, Long customerId) {
        this.currentCustomer = service.findById(customerId).orElse(null);
        if (Objects.nonNull(currentCustomer)) {
            getElement().setAttribute("customerId", customerId.toString());
        }
    }

    private void changePassword(Customer data) {
        passwordChangeView.openEditor(data.getUserAccount());
    }

    private void deactivateAccount(Customer data) {
        if (!Objects.requireNonNull(service.changeActivationStatus(data, false).getUserAccount()).getAccountNonExpired()) {
            showError("Account deactivated");
        }
    }

    private void activateAccount(Customer data) {
        if (Objects.requireNonNull(service.changeActivationStatus(data, true).getUserAccount()).getAccountNonExpired()) {
            showSuccess("Account activated");
        }
    }

}
