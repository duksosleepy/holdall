package com.xor.holdall.endpoint.salesinvoice;

import com.xor.holdall.data.model.salesinvoice.SalesInvoiceVoucher;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.salesinvoice.SalesInvoiceVoucherRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.EComAppUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.security.RolesAllowed;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
public class AdminSalesInvoiceVoucherEndpoint {

    private final SalesInvoiceVoucherRepository voucherRepository;
    private final WarehouseRepository warehouseRepository;

    public AdminSalesInvoiceVoucherEndpoint(SalesInvoiceVoucherRepository voucherRepository, WarehouseRepository warehouseRepository) {
        this.voucherRepository = voucherRepository;
        this.warehouseRepository = warehouseRepository;
    }

    @Nonnull
    public List<@Nonnull SalesInvoiceVoucher> getAvailableVouchers() {
        Warehouse currentWarehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.isNull(currentWarehouse)) {
            return Collections.emptyList();
        }

        return voucherRepository.findAllByForWarehouses_id(currentWarehouse.getId());
    }
}
