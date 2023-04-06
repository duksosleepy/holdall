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
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR })
public class AppUserManagementView extends AbstractEntityCrud<AppUser> {
    private static String COL_SPAN = "colspan";
    private VMAppUserService _service;
    private final UserPasswordChangeView passwordChangeView;

    public AppUserManagementView(VMAppUserService service, UserPasswordChangeView passwordChangeView) {
        super(AppUser.class, new Grid<>(), buildAppUserCrudEditor(), service);
        this._service = service;
        this.passwordChangeView = passwordChangeView;
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_PRODUCT_MASTERS;
    }

    @Override
    protected void setupGrid(Grid<AppUser> grid) {
        grid.addColumn(AppUser::getName).setHeader("Name");
        grid.addColumn(AppUser::getUsername).setHeader("Email");
        grid.addColumn(AppUser::getMobileNo).setHeader("Mobile No");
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

    public static CrudEntityEditor<AppUser> buildAppUserCrudEditor() {
        TextField firstName = new TextField("First Name");
        firstName.setPlaceholder("Enter First Name");
        firstName.getElement().setAttribute(COL_SPAN, "2");

        TextField lastName = new TextField("Last Name");
        lastName.setPlaceholder("Enter Last Name");
        lastName.getElement().setAttribute(COL_SPAN, "2");

        Dialog dialog = new Dialog();
        VerticalLayout dialogLayout = createRolesDialogLayout(dialog);
        dialog.add(dialogLayout);

        MultiSelectComboBox<AppUserRole<?>> roles = new MultiSelectComboBox<>("Select Role");
        roles.setItemLabelGenerator(AppUserRole::getRole);
        roles.setItems(SystemUserDefaultRoles.userBackendRoles());
        roles.getElement().setAttribute(COL_SPAN, "2");

        Label createLabel = UIUtils.createLabel(FontSize.S, TextColor.PRIMARY, "more info");
        createLabel.getElement().addEventListener("click", evt -> {
            dialog.open();
        });
        createLabel.getElement().getClassList().add("cursor-pointer");
        createLabel.getElement().setAttribute(COL_SPAN, "2");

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
}
