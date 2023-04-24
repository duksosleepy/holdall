package com.xor.holdall.ui.views.warehouse;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.contextmenu.ContextMenu;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout.FlexDirection;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.domain.model.user.role.AppUserRole;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.user.warehouse.WarehouseUser;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.user.WarehouseBaseUserService;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import com.xor.vaadinstarter.binder.VSSingleToSetConvertor;
import com.xor.vaadinstarter.ui.components.FlexBoxLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.ui.views.user.UserPasswordChangeView;
import com.xor.vaadinstarter.utils.SecurityUtils;

import javax.annotation.security.RolesAllowed;

@Tag("course-view")
@Route(value = AppConstants.PAGE_WAREHOUSE_USER_MANAGEMENT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_WAREHOUSE_USER_MANAGEMENT)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class WarehouseUserManagementView extends AbstractEntityCrud<WarehouseUser> {
    private static String COL_SPAN = "colspan";
    private final UserPasswordChangeView passwordChangeView;
    private WarehouseBaseUserService _service;

    public WarehouseUserManagementView(WarehouseBaseUserService service, UserPasswordChangeView passwordChangeView, WarehouseRepository warehouseRepository) {
        super(WarehouseUser.class, new Grid<>(), buildWarehouseManagerCrudEditor(warehouseRepository), service);
        this._service = service;
        this.passwordChangeView = passwordChangeView;
    }

    public static CrudEntityEditor<WarehouseUser> buildWarehouseManagerCrudEditor(WarehouseRepository warehouseRepository) {
        TextField firstName = new TextField("First Name");
        firstName.setPlaceholder("Enter First Name");
        firstName.getElement().setAttribute(COL_SPAN, "2");

        TextField lastName = new TextField("Last Name");
        lastName.setPlaceholder("Enter Last Name");
        lastName.getElement().setAttribute(COL_SPAN, "2");

        ComboBox<Warehouse> warehouse = new ComboBox<>("Select store");
        warehouse.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(warehouseRepository));
        warehouse.setItemLabelGenerator(Warehouse::getName);
        warehouse.getElement().setAttribute(COL_SPAN, "2");

        ComboBox<AppUserRole<?>> role = new ComboBox<>("Select Role");
        role.setItemLabelGenerator(AppUserRole::getRole);
        role.setItems(SystemUserDefaultRoles.userWarehouseRoles());
        role.getElement().setAttribute(COL_SPAN, "2");

        PasswordField password = new PasswordField("Password");
        password.getElement().setAttribute(COL_SPAN, "2");

        PasswordField repeatPasswrd = new PasswordField("Repeat Password");
        repeatPasswrd.getElement().setAttribute(COL_SPAN, "2");

        EmailField username = new EmailField("Email ID");
        username.setPlaceholder("Enter Email ID");
        username.getElement().setAttribute(COL_SPAN, "2");

        TextField mobileNo = new TextField("Mobile No");
        mobileNo.setPlaceholder("Enter Mobile No");
        mobileNo.getElement().setAttribute(COL_SPAN, "2");

        FormLayout form = new FormLayout(firstName, lastName, warehouse, role, username, mobileNo, password,
                repeatPasswrd);
        BeanValidationBinder<WarehouseUser> binder = new BeanValidationBinder<>(WarehouseUser.class);

        binder.bind(firstName, "firstName");
        binder.bind(lastName, "lastName");
        binder.bind(warehouse, "warehouse");
        binder.forField(role).withConverter(new VSSingleToSetConvertor<>()).bind("role");
        binder.bind(username, "username");
        binder.bind(mobileNo, "mobileNo");
        binder.bind(password, "password");
        binder.bind(repeatPasswrd, "repeatPassword");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<WarehouseUser>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_PRODUCT_MASTERS;
    }

    @Override
    protected void setupGrid(Grid<WarehouseUser> grid) {
        grid.addColumn(WarehouseUser::getName).setHeader("Name");
        grid.addColumn(WarehouseUser::getUsername).setHeader("Email");
        grid.addColumn(user -> user.getWarehouse().getName()).setHeader("Store");
        grid.addComponentColumn(user -> {
            var rolesContainer = new Div();

            user.getRole().forEach(role -> {
                Span roleBadge = new Span(role.getRole());
                roleBadge.getElement().getThemeList().add("badge");
                rolesContainer.add(roleBadge);
            });

            return rolesContainer;
        }).setHeader("Role");

        grid.addColumn(new ComponentRenderer<>(data -> {
            if (SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                    SystemUserDefaultRoles.STR_ROLE_EDITOR)) {
                FlexBoxLayout buttonsContainer = new FlexBoxLayout();
                buttonsContainer.setFlexDirection(FlexDirection.ROW);
                Icon menuIcon = VaadinIcon.ELLIPSIS_DOTS_H.create();
                ContextMenu contextMenu = new ContextMenu(menuIcon);
                contextMenu.setOpenOnClick(true);
                contextMenu.addItem("Edit", event -> editEvent(event.isFromClient(), data));
                if (data.getId() != SecurityUtils.getCurrentAppUser().getId()) {
                    contextMenu.addItem("Change Password", event -> this.changePassword(data));
                }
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
    }

    private void changePassword(WarehouseUser data) {
        passwordChangeView.openEditor(data);
    }

    private void deactivateAccount(WarehouseUser data) {
        if (_service.changeActivationStatus(data, false).getAccountNonExpired() == false) {
            showError("Account deactivated");
            this.getGrid().getDataProvider().refreshAll();
        }
    }

    private void activateAccount(WarehouseUser data) {
        if (_service.changeActivationStatus(data, true).getAccountNonExpired() == true) {
            showSuccess("Account activated");
            this.getGrid().getDataProvider().refreshAll();
        }
    }

    @Override
    public boolean haveEditAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR);
    }

    @Override
    public boolean haveDeleteAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR);
    }

    @Override
    public boolean createEditColumn() {
        return false;
    }

    @Override
    public String getEntityName() {
        return "Store User";
    }
}