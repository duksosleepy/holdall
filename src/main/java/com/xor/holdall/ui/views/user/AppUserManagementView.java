package com.xor.holdall.ui.views.user;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.contextmenu.ContextMenu;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.FlexLayout.FlexDirection;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.model.user.role.AppUserRole;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.service.user.VMAppUserService;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.components.FlexBoxLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.ui.utils.css.FontSize;
import com.xor.vaadinstarter.ui.utils.css.TextColor;
import com.xor.vaadinstarter.ui.views.user.UserPasswordChangeView;
import com.xor.vaadinstarter.utils.SecurityUtils;

import javax.annotation.security.RolesAllowed;

@Tag("course-view")
@Route(value = AppConstants.PAGE_USER_MANAGEMENT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_USER_MANAGEMENT)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class AppUserManagementView extends AbstractEntityCrud<AppUser> {
    private final UserPasswordChangeView passwordChangeView;
    private VMAppUserService _service;

    public AppUserManagementView(VMAppUserService service, UserPasswordChangeView passwordChangeView) {
        super(AppUser.class, new Grid<>(), buildAppUserCrudEditor(), service);
        this._service = service;
        this.passwordChangeView = passwordChangeView;
    }

    public static CrudEntityEditor<AppUser> buildAppUserCrudEditor() {
        TextField firstName = new TextField(EComAppUtils.getTranslatedText("appUserManagement.firstName"));
        firstName.setPlaceholder("Enter First Name");

        TextField lastName = new TextField(EComAppUtils.getTranslatedText("appUserManagement.lastName"));
        lastName.setPlaceholder("Enter Last Name");

        Dialog dialog = new Dialog();
        VerticalLayout dialogLayout = createRolesDialogLayout(dialog);
        dialog.add(dialogLayout);

        MultiSelectComboBox<AppUserRole<?>> roles = new MultiSelectComboBox<>(EComAppUtils.getTranslatedText("appUserManagement.selectRole"));
        roles.setItemLabelGenerator(AppUserRole::getRole);
        roles.setItems(SystemUserDefaultRoles.userBackendRoles());

        Label createLabel = UIUtils.createLabel(FontSize.S, TextColor.PRIMARY, "more info");
        createLabel.getElement().addEventListener("click", evt -> {
            dialog.open();
        });
        createLabel.getElement().getClassList().add("cursor-pointer");

        PasswordField password = new PasswordField(EComAppUtils.getTranslatedText("appUserManagement.password"));

        PasswordField repeatPasswrd = new PasswordField(EComAppUtils.getTranslatedText("appUserManagement.repeatPassword"));

        EmailField username = new EmailField(EComAppUtils.getTranslatedText("appUserManagement.email"));
        username.setPlaceholder("Enter Email ID");

        TextField mobileNo = new TextField(EComAppUtils.getTranslatedText("appUserManagement.mobile"));
        mobileNo.setPlaceholder("Enter Mobile No");

        FormLayout form = new FormLayout(firstName, lastName, roles, createLabel, username, mobileNo, password,
                repeatPasswrd,
                dialog);
        BeanValidationBinder<AppUser> binder = new BeanValidationBinder<>(AppUser.class);

        binder.bind(firstName, "firstName");
        binder.bind(lastName, "lastName");
        binder.bind(roles, "role");
        binder.bind(username, "username");
        binder.bind(mobileNo, "mobileNo");
        binder.bind(password, "password");
        binder.bind(repeatPasswrd, "repeatPassword");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<AppUser>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    private static VerticalLayout createRolesDialogLayout(Dialog dialog) {
        H2 headline = new H2("Roles and their access");
        headline.getStyle().set("margin", "var(--lumo-space-m) 0")
                .set("font-size", "1.5em").set("font-weight", "bold");

        Div adminInfo = new Div();
        adminInfo.add(UIUtils.createH4Label("Admin Role"));
        adminInfo.add(new UnorderedList(new ListItem("Full API access")));

        Div editorInfo = new Div();
        editorInfo.add(UIUtils.createH4Label("Editor Role"));
        editorInfo.add(new UnorderedList(new ListItem("Everyting in contributer"),
                new ListItem("Create/Update products (including Back Order)"),
                new ListItem("API - Sync all product inventory")));

        Div contributorInfo = new Div();
        contributorInfo.add(UIUtils.createH4Label("Contributor Role"));
        contributorInfo.add(new UnorderedList(new ListItem("View Reviews"),
                new ListItem("View Prouct Reviews"), new ListItem("View Sales Orders"),
                new ListItem("Partial and full refund access"), new ListItem("Sales order status updates"),
                new ListItem("Email invoice"),
                new ListItem("View masters"), new ListItem("View Dashboard"), new ListItem("View reports"),
                new ListItem("View customers"), new ListItem("View company accounts"),
                new ListItem("API - Sync single item inventory")));

        Div viewerInfo = new Div();
        viewerInfo.add(UIUtils.createH4Label("Viewer"));
        viewerInfo.add(
                new UnorderedList(new ListItem("System wide view access"),
                        new ListItem("Print invoice, packeging slip")));

        FlexLayout roleInfo = new FlexLayout();
        roleInfo.setFlexDirection(FlexDirection.COLUMN);

        roleInfo.add(adminInfo, editorInfo, contributorInfo, viewerInfo);

        Button closeButton = new Button("Close");
        closeButton.addClickListener(e -> dialog.close());

        VerticalLayout dialogLayout = new VerticalLayout();
        dialog.add(headline, roleInfo, closeButton);
        dialogLayout.setPadding(false);
        dialogLayout.setAlignItems(FlexComponent.Alignment.STRETCH);
        dialogLayout.getStyle().set("width", "400px").set("max-width", "100%");
        dialogLayout.setAlignSelf(FlexComponent.Alignment.END, closeButton);

        return dialogLayout;
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_USER_MANAGEMENT;
    }

    @Override
    protected void setupGrid(Grid<AppUser> grid) {
        grid.addColumn(AppUser::getName).setHeader(EComAppUtils.getTranslatedText("appUserManagement.name"));
        grid.addColumn(AppUser::getUsername).setHeader(EComAppUtils.getTranslatedText("appUserManagement.email"));
        grid.addColumn(AppUser::getMobileNo).setHeader(EComAppUtils.getTranslatedText("appUserManagement.mobile"));
        grid.addComponentColumn(user -> {
            var rolesContainer = new Div();

            user.getRole().forEach(role -> {
                Span roleBadge = new Span(role.getRole());
                roleBadge.getElement().getThemeList().add("badge");
                rolesContainer.add(roleBadge);
            });

            return rolesContainer;
        }).setHeader(EComAppUtils.getTranslatedText("appUserManagement.role"));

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

    private void changePassword(AppUser data) {
        passwordChangeView.openEditor(data);
    }

    private void deactivateAccount(AppUser data) {
        if (_service.changeActivationStatus(data, false).getAccountNonExpired() == false) {
            showError("Account deactivated");
            this.getGrid().getDataProvider().refreshAll();
        }
    }

    private void activateAccount(AppUser data) {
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
        return EComAppUtils.getTranslatedText("appUserManagement.newAppUser");
    }


}