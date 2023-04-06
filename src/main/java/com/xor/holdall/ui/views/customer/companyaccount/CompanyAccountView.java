package com.xor.holdall.ui.views.customer.companyaccount;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.contextmenu.ContextMenu;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout.FlexDirection;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.customer.company.CompanyAccount;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.service.user.CompanyAccountService;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import com.xor.vaadinstarter.ui.components.FlexBoxLayout;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Bottom;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Left;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Right;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Top;
import com.xor.vaadinstarter.ui.views.HasNotifications;
import com.xor.vaadinstarter.ui.views.user.UserPasswordChangeView;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.RolesAllowed;

@Tag("course-view")
@Route(value = AppConstants.PAGE_COMPANY_ACCOUNT_VIEW, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_COMPANY_ACCOUNT_VIEW)
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN,
        SystemUserDefaultRoles.STR_ROLE_EDITOR, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR })
public class CompanyAccountView extends Div implements HasNotifications {
    private Grid<CompanyAccount> grid;
    private Button newCustomerButton;
    private TextField searchField;
    private AbstractEntityBackendDataProvider<CompanyAccount, String> dataProvider;

    private final CompanyAccountService service;
    private final UserPasswordChangeView passwordChangeView;

    @Autowired
    public CompanyAccountView(CompanyAccountService service, UserPasswordChangeView passwordChangeView) {
        this.service = service;
        this.passwordChangeView = passwordChangeView;
        dataProvider = AbstractEntityBackendDataProvider.createInstanceStringFilter(service);
        setupLayout();
    }

    private void setupLayout() {
        addClassNames("flex", "flex-col", "w-full", "h-full", "p-l", "box-border");

        FlexBoxLayout content = new FlexBoxLayout();
        content.setFlexDirection(FlexDirection.COLUMN);
        content.setHeight("100%");

        FlexBoxLayout topBar = new FlexBoxLayout();
        topBar.setFlexDirection(FlexDirection.ROW);

        searchField = new TextField();
        searchField.addValueChangeListener(event -> search());
        searchField.setValueChangeMode(ValueChangeMode.EAGER);
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setPlaceholder("Search By Name, Email, Mobile No");

        newCustomerButton = UIUtils.createPrimaryButton("Add New Company Account", VaadinIcon.PLUS);
        newCustomerButton.addClickListener(evt -> UI.getCurrent().navigate(NewCompanyAccountView.class));

        topBar.setSpacing(Right.M);
        topBar.setPadding(Top.M, Left.M, Right.M, Bottom.M);
        topBar.add(searchField, newCustomerButton);
        topBar.setFlexGrow(1, searchField);

        content.add(topBar);

        grid = new Grid<>();
        grid.setDataProvider(dataProvider);
        grid.addColumn(CompanyAccount::getName).setHeader("Name");
        grid.addColumn(CompanyAccount::getUsername).setHeader("Email");
        grid.addColumn(CompanyAccount::getMobileNo).setHeader("Mobile No");
        grid.addColumn(CompanyAccount::getDesignation).setHeader("Role");
        grid.addColumn(account -> {
            return account.getParentBusiness().getTradeName();
        }).setHeader("Company");
        grid.addColumn(new ComponentRenderer<>(data -> {
            if (SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                    SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN,
                    SystemUserDefaultRoles.STR_ROLE_EDITOR)) {
                FlexBoxLayout buttonsContainer = new FlexBoxLayout();
                buttonsContainer.setFlexDirection(FlexDirection.ROW);
                Icon menuIcon = VaadinIcon.ELLIPSIS_DOTS_H.create();
                ContextMenu contextMenu = new ContextMenu(menuIcon);
                contextMenu.setOpenOnClick(true);
                contextMenu.addItem("Edit", event -> this.editCustomer(data));
                contextMenu.addItem("Change Password", event -> this.changePassword(data));
                if (data.getAccountNonExpired()) {
                    contextMenu.addItem("Deactivate", e -> this.deactivateAccount(data));
                } else {
                    contextMenu.addItem("Activate", e -> this.activateAccount(data));
                }
                buttonsContainer.add(menuIcon);
                return buttonsContainer;
            }

            return new Div();
        })).setFlexGrow(0).setWidth("120px").setResizable(false);

        content.add(grid);

        add(content);
    }

    private void changePassword(CompanyAccount data) {
        passwordChangeView.openEditor(data);
    }

    private void deactivateAccount(CompanyAccount data) {
        if (service.changeActivationStatus(data, false).getAccountNonExpired() == false) {
            showError("Account deactivated");
            search();
        }
    }

    private void activateAccount(CompanyAccount data) {
        if (service.changeActivationStatus(data, true).getAccountNonExpired() == true) {
            showSuccess("Account activated");
            search();
        }
    }

    private void search() {
        dataProvider.setFilter(searchField.getValue());
        dataProvider.refreshAll();
    }

    private void editCustomer(CompanyAccount data) {
        System.out.println("Edit");
        UI.getCurrent().navigate(NewCompanyAccountView.class, data.getId());
    }

}
