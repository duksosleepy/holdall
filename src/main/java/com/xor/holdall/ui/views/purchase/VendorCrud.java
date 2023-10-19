package com.xor.holdall.ui.views.purchase;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.purchase.Vendor;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.purchase.VendorRepository;
import com.xor.holdall.ui.crud.CrudFormBuilder;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;

import javax.annotation.security.RolesAllowed;

@Tag("warehouse-crud-view")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Route(value = AppConstants.PAGE_VENDOR_MASTER, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_VENDOR_MASTER)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class VendorCrud extends AbstractEntityCrud<Vendor> {
    public VendorCrud(VendorRepository vendorRepository) {
        super(Vendor.class, new Grid<>(), buildVendorCrudEditor(), FilterableCrudService.createService(vendorRepository));
    }

    public static CrudEntityEditor<Vendor> buildVendorCrudEditor() {
        TextField companyName = new TextField(EComAppUtils.getTranslatedText("vendor.companyName"));
        companyName.setPlaceholder("Enter Company Name");

        TextField contactPersonName = new TextField(EComAppUtils.getTranslatedText("vendor.contactPerson"));
        contactPersonName.setPlaceholder("Enter Contact Person Name");

        EmailField contactPersonEmail = new EmailField(EComAppUtils.getTranslatedText("vendor.email"));
        contactPersonEmail.setPlaceholder("Enter Contact Person Email");

        TextField phoneNumber = new TextField(EComAppUtils.getTranslatedText("vendor.contactNo"));
        phoneNumber.setAllowedCharPattern("[0-9()+-]");
        phoneNumber.setPlaceholder("Enter Contact No");

        FormLayout form = new FormLayout(companyName, contactPersonName, contactPersonEmail, phoneNumber);
        BeanValidationBinder<Vendor> binder = new BeanValidationBinder<>(Vendor.class);

        binder.bind(companyName, "companyName");
        binder.forField(contactPersonName).bind("contactPersonName");
        binder.forField(contactPersonEmail).bind("contactPersonEmail");
        binder.forField(phoneNumber).bind("contactPersonMobile");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<Vendor>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_VENDOR_MASTER;
    }

    @Override
    protected void setupGrid(Grid<Vendor> grid) {
        grid.addColumn(Vendor::getCompanyName).setHeader(EComAppUtils.getTranslatedText("vendor.companyName"));
        grid.addColumn(Vendor::getContactPersonName).setHeader(EComAppUtils.getTranslatedText("vendor.contactPerson"));
        grid.addColumn((Vendor::getContactPersonMobile)).setHeader(EComAppUtils.getTranslatedText("vendor.phone"));
        grid.addColumn((Vendor::getContactPersonEmail)).setHeader(EComAppUtils.getTranslatedText("vendor.email"));
    }

    @Override
    public boolean haveEditAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER);
    }

    @Override
    public boolean haveDeleteAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER);
    }

    @Override
    public String getEntityName() {
        return EComAppUtils.getTranslatedText("vendor.newVendor");
    }

    @Override
    public String getEditEntityName() {
        return EComAppUtils.getTranslatedText("vendor.editVendor");
    }
}