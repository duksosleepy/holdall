package com.xor.holdall.ui.views.warehouse;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.postal.PostalWardRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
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
@Route(value = AppConstants.PAGE_WAREHOUSE_MASTER, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_WAREHOUSE_MASTER)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER})
public class WarehouseCrud extends AbstractEntityCrud<Warehouse> {
    public WarehouseCrud(WarehouseRepository warehouseRepository, PostalWardRepository wardRepository) {
        super(Warehouse.class, new Grid<>(), CrudFormBuilder.buildWarehouseCrudEditor(wardRepository), FilterableCrudService.createService(warehouseRepository));
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_WAREHOUSE_MASTER;
    }

    @Override
    protected void setupGrid(Grid<Warehouse> grid) {
        grid.addColumn(Warehouse::getName).setHeader("Store Name");
        grid.addColumn(warehouse -> CommonUtils.getStringSafeNA(warehouse.getAddress().getAddressPhoneNo())).setHeader("Phone");
        grid.addColumn((Warehouse::getFullAddress)).setHeader("Address");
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
    public String getEntityName() {
        return "Store";
    }
}