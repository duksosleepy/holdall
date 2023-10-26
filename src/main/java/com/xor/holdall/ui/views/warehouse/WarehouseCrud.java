package com.xor.holdall.ui.views.warehouse;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.postal.PostalDistrict;
import com.xor.holdall.data.model.postal.PostalProvince;
import com.xor.holdall.data.model.postal.PostalWard;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.postal.PostalDistrictRepository;
import com.xor.holdall.data.repository.postal.PostalProvinceRepository;
import com.xor.holdall.data.repository.postal.PostalWardRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;

import javax.annotation.security.RolesAllowed;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Tag("warehouse-crud-view")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Route(value = AppConstants.PAGE_WAREHOUSE_MASTER, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_WAREHOUSE_MASTER)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER})


public class WarehouseCrud extends AbstractEntityCrud<Warehouse> {
    private final WarehouseRepository _repo;

    public WarehouseCrud(WarehouseRepository warehouseRepository,
                         PostalProvinceRepository provinceRepository,
                         PostalDistrictRepository districtRepository,
                         PostalWardRepository wardRepository) {
        super(Warehouse.class, new Grid<>(),
                buildWarehouseCrudEditor(provinceRepository, districtRepository, wardRepository),
                FilterableCrudService.createService(warehouseRepository));
        this._repo = warehouseRepository;
    }

    public static CrudEntityEditor<Warehouse> buildWarehouseCrudEditor(PostalProvinceRepository provinceRepository,
                                                                       PostalDistrictRepository districtRepository,
                                                                       PostalWardRepository wardRepository) {
        TextField warehouseName = new TextField(EComAppUtils.getTranslatedText("warehouse.storeName"));
        warehouseName.setPlaceholder("Enter Store Name");
        TextField warehouseCode = new TextField(EComAppUtils.getTranslatedText("warehouse.warehouseCode"));

        TextField phoneNumber = new TextField(EComAppUtils.getTranslatedText("warehouse.contactNo"));
        phoneNumber.setAllowedCharPattern("[0-9()+-]");
        phoneNumber.setPlaceholder("Enter Contact No");

        TextField addressLine1 = new TextField(EComAppUtils.getTranslatedText("warehouse.street"));

        ComboBox<PostalProvince> provinceCombo = new ComboBox<>(EComAppUtils.getTranslatedText("warehouse.province"));
        provinceCombo.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(provinceRepository));

        ComboBox<PostalDistrict> districtComboBox = new ComboBox<>(EComAppUtils.getTranslatedText("warehouse.district"));
        districtComboBox.setEnabled(false);

        ComboBox<PostalWard> ward = new ComboBox<>(EComAppUtils.getTranslatedText("warehouse.selectWard"));
        ward.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(wardRepository));

        provinceCombo.addValueChangeListener(evt -> {
            var selectedProvince = evt.getValue();
            if (Objects.isNull(selectedProvince)) {
                districtComboBox.clear();
                districtComboBox.setItems(Collections.emptyList());
                districtComboBox.setEnabled(false);
                return;
            }

            List<PostalDistrict> districts = districtRepository.findAllByProvinceId(selectedProvince.getId());
            districtComboBox.setItems(districts);
            districtComboBox.setEnabled(true);

        });

        districtComboBox.addValueChangeListener(evt -> {
            var selectedDistrict = evt.getValue();
            if (Objects.isNull(selectedDistrict)) {
                ward.clear();
                ward.setItems(Collections.emptyList());
                ward.setEnabled(false);
                return;
            }

            List<PostalWard> wards = wardRepository.findByDistrictId(selectedDistrict.getId());
            ward.setItems(wards);
            ward.setEnabled(true);
        });

        FormLayout form = new FormLayout(warehouseName, warehouseCode, phoneNumber, addressLine1, provinceCombo, districtComboBox, ward);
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
        grid.addColumn(createForDefaultFrontendRenderer()).setHeader(EComAppUtils.getTranslatedText("warehouse.defaultForFrontend"));
        grid.addColumn(createForShowOnFrontendRenderer()).setHeader(EComAppUtils.getTranslatedText("warehouse.showOnFrontend"));
    }

    private ComponentRenderer<Checkbox, Warehouse> createForDefaultFrontendRenderer() {
        return new ComponentRenderer<>(Checkbox::new, (check,
                                                       warehouse) -> {


            check.setValue(warehouse.isDefaultForFrontend());
            check.setEnabled(haveEditAccess());
            check.addValueChangeListener(evt -> {
                if (ApprovalStatus.DELETED == warehouse.getApprovalStatus() ||
                ApprovalStatus.CANCELLED == warehouse.getApprovalStatus()) {
                    return;
                }

                if (evt.isFromClient()) {
                    Boolean value = evt.getValue();
                    List<Warehouse> allDefault = _repo.findAllByDefaultForFrontendAndApprovalStatusIn(true, ApprovalStatus.getActiveCompatibleStatus());
                    if (CollectionUtils.isNotEmpty(allDefault)) {
                        for (Warehouse defaultWarehouse : allDefault) {
                            defaultWarehouse.setDefaultForFrontend(false);
                        }

                        _repo.saveAll(allDefault);
                    }

                    warehouse.setDefaultForFrontend(value);
                    _repo.save(warehouse);
                    getGrid().getDataProvider().refreshAll();
                }
            });
        });
    }

    private ComponentRenderer<Checkbox, Warehouse> createForShowOnFrontendRenderer() {
        return new ComponentRenderer<>(Checkbox::new, (check,
                                                       warehouse) -> {


            check.setValue(warehouse.isShowOnFrontend());
            check.setEnabled(haveEditAccess());
            check.addValueChangeListener(evt -> {
                if (evt.isFromClient()) {
                    Boolean value = evt.getValue();
                    warehouse.setShowOnFrontend(value);
                    _repo.save(warehouse);
                    getGrid().getDataProvider().refreshAll();
                }
            });
        });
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
        return EComAppUtils.getTranslatedText("warehouse.newStore");
    }

    @Override
    public String getEditEntityName() {
        return EComAppUtils.getTranslatedText("warehouse.editStore");
    }
}