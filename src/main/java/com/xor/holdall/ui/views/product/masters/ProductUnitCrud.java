package com.xor.holdall.ui.views.product.masters;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.product.masters.ProductUnit;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.product.master.ProductUnitRepository;
import com.xor.holdall.ui.crud.CrudFormBuilder;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;

import javax.annotation.security.RolesAllowed;

@Tag("product-unit-crud-view")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Route(value = AppConstants.PAGE_UNIT_MASTERS, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_UNIT_MASTERS)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER})
public class ProductUnitCrud extends AbstractEntityCrud<ProductUnit> {

    public ProductUnitCrud(ProductUnitRepository repo) {
        super(ProductUnit.class, new Grid<>(), CrudFormBuilder.buildProductUnitCrudEditor(),
                FilterableCrudService.createService(repo));
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_PRODUCT_MASTERS;
    }

    @Override
    protected void setupGrid(Grid<ProductUnit> grid) {
        grid.addColumn(ProductUnit::getUnit).setHeader(EComAppUtils.getTranslatedText("unit.unit"));
        grid.addColumn(ProductUnit::getUiOrder).setHeader(EComAppUtils.getTranslatedText("unit.uiOrder"));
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
        return EComAppUtils.getTranslatedText("unit.newUnit");
    }

    @Override
    public String getEditEntityName() {
        return EComAppUtils.getTranslatedText("unit.editUnit");
    }
}