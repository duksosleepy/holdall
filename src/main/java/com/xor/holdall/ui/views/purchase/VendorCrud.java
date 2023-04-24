package com.xor.holdall.ui.views.purchase;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.purchase.Vendor;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.purchase.VendorRepository;
import com.xor.holdall.ui.crud.CrudFormBuilder;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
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
        super(Vendor.class, new Grid<>(), CrudFormBuilder.buildVendorCrudEditor(), FilterableCrudService.createService(vendorRepository));
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_VENDOR_MASTER;
    }

    @Override
    protected void setupGrid(Grid<Vendor> grid) {
        grid.addColumn(Vendor::getCompanyName).setHeader("Company Name");
        grid.addColumn(Vendor::getContactPersonName).setHeader("Contact person");
        grid.addColumn((Vendor::getContactPersonMobile)).setHeader("Phone");
        grid.addColumn((Vendor::getContactPersonEmail)).setHeader("Email");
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
}