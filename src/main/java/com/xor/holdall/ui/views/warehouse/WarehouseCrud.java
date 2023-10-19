package com.xor.holdall.ui.views.warehouse;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.i18n.I18NProvider;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.springboot.ApplicationContextProvider;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.postal.PostalWard;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.postal.PostalWardRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.ui.crud.CrudFormBuilder;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.hibernate.resource.beans.container.internal.NoSuchBeanException;
import org.springframework.beans.factory.NoUniqueBeanDefinitionException;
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
        super(Warehouse.class, new Grid<>(), buildWarehouseCrudEditor(wardRepository), FilterableCrudService.createService(warehouseRepository));

    }

    public static CrudEntityEditor<Warehouse> buildWarehouseCrudEditor(PostalWardRepository wardRepository) {
        TextField warehouseName = new TextField(EComAppUtils.getTranslatedText("warehouse.storeName"));
        warehouseName.setPlaceholder("Enter Store Name");
        TextField warehouseCode = new TextField(EComAppUtils.getTranslatedText("warehouse.warehouseCode"));

        TextField phoneNumber = new TextField(EComAppUtils.getTranslatedText("warehouse.contactNo"));
        phoneNumber.setAllowedCharPattern("[0-9()+-]");
        phoneNumber.setPlaceholder("Enter Contact No");

        TextField addressLine1 = new TextField(EComAppUtils.getTranslatedText("warehouse.street"));

        ComboBox<PostalWard> ward = new ComboBox<>(EComAppUtils.getTranslatedText("warehouse.selectWard"));
        ward.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(wardRepository));

        FormLayout form = new FormLayout(warehouseName, warehouseCode, phoneNumber, addressLine1, ward);
        BeanValidationBinder<Warehouse> binder = new BeanValidationBinder<>(Warehouse.class);

        binder.bind(warehouseName, "name");
        binder.bind(warehouseCode, "code");
        binder.bind(phoneNumber, "address.addressPhoneNo");
        binder.bind(ward, "address.ward");
        binder.bind(addressLine1, "address.street");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<Warehouse>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_WAREHOUSE_MASTER;
    }

    @Override
    protected void setupGrid(Grid<Warehouse> grid) {
        grid.addColumn(Warehouse::getName).setHeader(EComAppUtils.getTranslatedText("warehouse.storeName"));
        grid.addColumn(warehouse -> CommonUtils.getStringSafeNA(warehouse.getAddress().getAddressPhoneNo())).setHeader(EComAppUtils.getTranslatedText("warehouse.phone"));
        grid.addColumn((Warehouse::getFullAddress)).setHeader(EComAppUtils.getTranslatedText("warehouse.address"));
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