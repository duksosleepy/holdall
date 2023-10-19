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
import com.xor.holdall.utils.EComAppUtils;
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
    private final UserPasswordChangeView passwordChangeView;
    private WarehouseBaseUserService _service;

    public WarehouseUserManagementView(WarehouseBaseUserService service, UserPasswordChangeView passwordChangeView, WarehouseRepository warehouseRepository) {
        super(WarehouseUser.class, new Grid<>(), buildWarehouseManagerCrudEditor(warehouseRepository), service);
        this._service = service;
        this.passwordChangeView = passwordChangeView;
    }

    public static CrudEntityEditor<WarehouseUser> buildWarehouseManagerCrudEditor(WarehouseRepository warehouseRepository) {
        TextField firstName = new TextField(EComAppUtils.getTranslatedText("warehouseUserManagement.firstName"));
        firstName.setPlaceholder("Enter First Name");

        TextField lastName = new TextField(EComAppUtils.getTranslatedText("warehouseUserManagement.lastName"));
        lastName.setPlaceholder("Enter Last Name");

        ComboBox<Warehouse> warehouse = new ComboBox<>(EComAppUtils.getTranslatedText("warehouseUserManagement.selectStore"));
        warehouse.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(warehouseRepository));
        warehouse.setItemLabelGenerator(Warehouse::getName);

        ComboBox<AppUserRole<?>> role = new ComboBox<>(EComAppUtils.getTranslatedText("warehouseUserManagement.selectRole"));
        role.setItemLabelGenerator(AppUserRole::getRole);
        role.setItems(SystemUserDefaultRoles.userWarehouseRoles());

        PasswordField password = new PasswordField(EComAppUtils.getTranslatedText("warehouseUserManagement.password"));

        PasswordField repeatPasswrd = new PasswordField(EComAppUtils.getTranslatedText("warehouseUserManagement.repeatPassword"));

        EmailField username = new EmailField(EComAppUtils.getTranslatedText("warehouseUserManagement.email"));
        username.setPlaceholder("Enter Email ID");

        TextField mobileNo = new TextField(EComAppUtils.getTranslatedText("warehouseUserManagement.mobileNo"));
        mobileNo.setPlaceholder("Enter Mobile No");

        FormLayout form = new FormLayout(firstName, lastName, warehouse, role, mobileNo, username, password,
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
        grid.addColumn(WarehouseUser::getName).setHeader(EComAppUtils.getTranslatedText("warehouseUserManagement.name"));
        grid.addColumn(WarehouseUser::getUsername).setHeader("Email");
        grid.addColumn(user -> user.getWarehouse().getName()).setHeader(EComAppUtils.getTranslatedText("warehouseUserManagement.store"));
        grid.addComponentColumn(user -> {
            var rolesContainer = new Div();

            user.getRole().forEach(role -> {
                Span roleBadge = new Span(role.getRole());
                roleBadge.getElement().getThemeList().add("badge");
                rolesContainer.add(roleBadge);
            });

            return rolesContainer;
        }).setHeader(EComAppUtils.getTranslatedText("warehouseUserManagement.role"));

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
    public boolean createDeleteColumn() {
        return false;
    }

    @Override
    public boolean createStatusColumn() {
        return false;
    }

    @Override
    public String getEntityName() {
        return EComAppUtils.getTranslatedText("warehouseUserManagement.newStoreUser");
    }

    @Override
    public String getEditEntityName() {
        return EComAppUtils.getTranslatedText("warehouseUserManagement.editStoreUser");
    }
}