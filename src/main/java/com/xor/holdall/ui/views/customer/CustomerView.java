package com.xor.holdall.ui.views.customer;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.contextmenu.ContextMenu;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout.FlexDirection;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.i18n.I18NProvider;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.groundwork.config.AppTimeZoneConfig;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.loyaltypoint.LoyaltyPointTransactionType;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.customer.loyaltypoints.LoyaltyPointsTransactionRepository;
import com.xor.holdall.data.service.user.customer.CustomerFilters;
import com.xor.holdall.data.service.user.customer.CustomerService;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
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
import org.springframework.data.domain.PageRequest;

import javax.annotation.security.RolesAllowed;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

@Tag("customer-view")
@Route(value = AppConstants.PAGE_CUSTOMER_MANAGEMENT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_CUSTOMER_MANAGEMENT)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class CustomerView extends Div implements HasLogger, HasNotifications {
    private static String TAB_LABEL_ALL = "All";
    // private final ExcelDataImporter excelImporter;
    private final UserPasswordChangeView passwordChangeView;
    private final CustomerService service;
    private Tabs filterTabs;
    private Grid<Customer> grid;
    private Button newCustomerButton;
    private TextField searchField;
    private CustomerFilters filters = new CustomerFilters();

    private final I18NProvider i18NProvider;

    @Autowired
    public CustomerView(CustomerService service,
                        UserPasswordChangeView passwordChangeView,
                        I18NProvider i18NProvider) {
        this.passwordChangeView = passwordChangeView;
        this.service = service;
        this.i18NProvider = i18NProvider;
        setupLayout(i18NProvider);
    }

    private String getTranslatedText(String key) {
        return i18NProvider.getTranslation(key, UI.getCurrent().getLocale());
    }

    private void setupLayout(I18NProvider i18NProvider) {
        addClassNames("flex", "flex-col", "w-full", "h-full", "box-border");

        FlexBoxLayout content = new FlexBoxLayout();
        content.setFlexDirection(FlexDirection.COLUMN);
        content.setHeight("100%");

        FlexBoxLayout topBar = new FlexBoxLayout();
        topBar.setFlexDirection(FlexDirection.ROW);

        long allCount = service.countAnyMatchingByFilter(
                Optional.of(new CustomerFilters()));

        filterTabs = new Tabs(new Tab(TAB_LABEL_ALL + " (" + allCount + ")"));

        filterTabs.addSelectedChangeListener(evt -> {
            this.tabFilterChanged(evt.getSelectedTab());
        });

        add(filterTabs);

        searchField = new TextField();
        searchField.addValueChangeListener(event -> search());
        searchField.setValueChangeMode(ValueChangeMode.EAGER);
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setPlaceholder("Search By Name, Email, Mobile No.");

        ComboBox<Locale> languageComboBox = new ComboBox<>();
        languageComboBox.setItems(i18NProvider.getProvidedLocales());
        languageComboBox.setValue(Locale.getDefault());

        languageComboBox.addValueChangeListener(event -> {
            Locale selectedLocale = event.getValue();
            UI.getCurrent().setLocale(selectedLocale);
        });

        UI.getCurrent().setLocale(AppTimeZoneConfig.DEFAULT_LOCALE);

        var i18nButton = UIUtils.createPrimaryButton(getTranslatedText("customerview.title"), VaadinIcon.PLUS);

        newCustomerButton = UIUtils.createPrimaryButton("Add New Customer", VaadinIcon.PLUS);
        newCustomerButton.addClickListener(evt -> {
            getUI().get().getPage().open("/account-registration", "_blank");
        });

        topBar.setSpacing(Right.M);
        topBar.setPadding(Top.M, Left.M, Right.M, Bottom.M);
        if (SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR)) {
            topBar.add(searchField, newCustomerButton, i18nButton, languageComboBox);
        } else {
            topBar.add(searchField);
        }
        topBar.setFlexGrow(1, searchField);

        content.add(topBar);

        grid = new Grid<>();
        grid.setItems(query -> {
            return service.findAnyMatching(getCurrentFilters(), PageRequest.of(query.getPage(),
                    query.getPageSize())).stream();
        });
        grid.addColumn(Customer::getId).setHeader("ID");
        grid.addColumn(Customer::getName).setHeader("Name");
        grid.addColumn(Customer::getMobileNo).setHeader("Mobile No");
        grid.addColumn(Customer::getEmail).setHeader("Email Id");
        grid.addColumn(EComAppUtils::getRoundedLoyaltyPointsForCustomer).setHeader("Loyalty Points");

        grid.addColumn(new ComponentRenderer<>(data -> {
            if (SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                    SystemUserDefaultRoles.STR_ROLE_EDITOR)) {
                FlexBoxLayout buttonsContainer = new FlexBoxLayout();
                buttonsContainer.setFlexDirection(FlexDirection.ROW);
                Icon menuIcon = VaadinIcon.ELLIPSIS_DOTS_H.create();
                ContextMenu contextMenu = new ContextMenu(menuIcon);
                contextMenu.setOpenOnClick(true);
                contextMenu.addItem("View Details", event -> this.editCustomer(data));
                contextMenu.addItem("Change Password", event -> this.changePassword(data));
                if (ApprovalStatus.getActiveCompatibleStatus().contains(data.getApprovalStatus())) {
                    contextMenu.addItem("Deactivate", e -> this.deactivateAccount(data));
                } else {
                    contextMenu.addItem("Activate", e -> this.activateAccount(data));
                }
                buttonsContainer.add(menuIcon);
                return buttonsContainer;
            }

            return new Div();
        })).setFlexGrow(0).setWidth("120px").setResizable(false);

        grid.addItemClickListener(evt -> this.editCustomer(evt.getItem()));

        content.add(grid);

        add(content);
    }

    private Optional<CustomerFilters> getCurrentFilters() {
        return Optional.of(filters);
    }

    private void tabFilterChanged(Tab selectedTab) {
        search();
    }

    private void changePassword(Customer data) {
        if (Objects.nonNull(data.getUserAccount())) {
            passwordChangeView.openEditor(data.getUserAccount());
        }
    }

    private void deactivateAccount(Customer data) {
        if (Objects.nonNull(data.getUserAccount())) {
            if (!Objects.requireNonNull(service.changeActivationStatus(data, false).getUserAccount()).getAccountNonExpired()) {
                showError("Account deactivated");
                search();
            }
        }
    }

    private void activateAccount(Customer data) {
        if (Objects.nonNull(data.getUserAccount())) {
            if (Objects.requireNonNull(service.changeActivationStatus(data, true).getUserAccount()).getAccountNonExpired()) {
                showSuccess("Account activated");
                search();
            }
        }
    }

    private void search() {
        int selectedIndex = filterTabs.getSelectedIndex();
        this.filters = new CustomerFilters();
        filters.setSearchTerm(searchField.getValue());
        grid.setItems(query -> {
            return service.findAnyMatching(getCurrentFilters(), PageRequest.of(query.getPage(),
                    query.getPageSize())).stream();
        });
    }

    private void editCustomer(Customer data) {
        UI.getCurrent().navigate(CustomerDetailsView.class, data.getId());
    }

}
