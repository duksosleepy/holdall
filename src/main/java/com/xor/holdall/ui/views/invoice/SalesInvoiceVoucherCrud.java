package com.xor.holdall.ui.views.invoice;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.salesinvoice.SalesInvoiceVoucher;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.salesinvoice.SalesInvoiceVoucherRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.utils.SecurityUtils;

import javax.annotation.security.RolesAllowed;

@Tag("sales-invoice-voucher-view")
@Route(value = "invoice-voucher-management", layout = MainLayout.class)
@PageTitle("Invoice Vouchers")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR})
public class SalesInvoiceVoucherCrud extends AbstractEntityCrud<SalesInvoiceVoucher> {

    public SalesInvoiceVoucherCrud(SalesInvoiceVoucherRepository voucherRepository, WarehouseRepository warehouseRepository) {
        super(SalesInvoiceVoucher.class, new Grid<>(), SalesInvoiceVoucherCrud.buildCrudEditor(warehouseRepository),
                FilterableCrudService.createService(voucherRepository));
    }

    public static CrudEntityEditor<SalesInvoiceVoucher> buildCrudEditor(WarehouseRepository warehouseRepository) {
        TextField voucherCode = new TextField(EComAppUtils.getTranslatedText("voucher.vouchersCode"));
        voucherCode.setPlaceholder("Enter voucher code");

        NumberField discountInPercent = new NumberField(EComAppUtils.getTranslatedText("voucher.discount"));
        discountInPercent.setPlaceholder("e.g 5, 10, 20");

        MultiSelectComboBox<Warehouse> forWarehouses = new MultiSelectComboBox<>(EComAppUtils.getTranslatedText("voucher.applicableAtWare"));
        forWarehouses.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(warehouseRepository));
        forWarehouses.setItemLabelGenerator(Warehouse::getName);

        FormLayout form = new FormLayout(voucherCode, discountInPercent, forWarehouses);
        BeanValidationBinder<SalesInvoiceVoucher> binder = new BeanValidationBinder<>(SalesInvoiceVoucher.class);

        binder.bind(voucherCode, "voucherCode");
        binder.bind(discountInPercent, "discountInPercent");
        binder.bind(forWarehouses, "forWarehouses");
        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    @Override
    protected void setupGrid(Grid<SalesInvoiceVoucher> grid) {
        grid.addColumn(SalesInvoiceVoucher::getVoucherCode).setHeader(EComAppUtils.getTranslatedText("voucher.vouchersCode"));
        grid.addColumn(SalesInvoiceVoucher::getDiscountInPercent).setHeader(EComAppUtils.getTranslatedText("voucher.discount"));
        grid.addColumn((voucher) -> {
            StringBuilder result = new StringBuilder();
            voucher.getForWarehouses().forEach(warehouse -> {
                result.append(warehouse.getName());
            });
            return result.toString();
        }).setHeader(EComAppUtils.getTranslatedText("voucher.applicableAt"));
    }

    @Override
    public boolean haveEditAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR);
    }

    @Override
    public boolean haveDeleteAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR);
    }

    @Override
    public String getEntityName() {
        return EComAppUtils.getTranslatedText("voucher.newVoucher");
    }

    @Override
    public String getEditEntityName() {
        return EComAppUtils.getTranslatedText("voucher.editVoucher");
    }
}
