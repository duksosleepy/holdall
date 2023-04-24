package com.xor.holdall.endpoint.dashboard;

import com.xor.groundwork.commons.utils.FormattingUtils;
import com.xor.groundwork.springboot.data.repository.GWFilter;
import com.xor.holdall.data.model.dashboard.TopCustomerData;
import com.xor.holdall.data.model.postal.PostalWard;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.utils.EComAppUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.security.RolesAllowed;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SortedSet;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
        SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER,
        SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
public class DashboardEndpoint {
    private final SalesOrderService soService;
    private final ProductService productService;
    private final CustomerRepository customerRepo;

    private final InventoryTransactionRepository inventoryTransactionRepository;

    public DashboardEndpoint(SalesOrderService soService, ProductService productService,
                             CustomerRepository customerRepo, InventoryTransactionRepository inventoryTransactionRepository) {
        this.soService = soService;
        this.productService = productService;
        this.customerRepo = customerRepo;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
    }

    @Nonnull
    public String getTotalCompanySalesCurrentMonth(@Nonnull List<Warehouse> warehouses) {
        return FormattingUtils.formatAsCurrency(soService.getTotalDiscountCurrentMonth(warehouses));
    }

    @Nonnull
    public String getTotalSalesCurrentMonthCustomers(@Nonnull List<Warehouse> warehouses) {
        return FormattingUtils
                .formatAsCurrency(soService.getTotalSalesCurrentMonth(warehouses));
    }

    @Nonnull
    public Double getTotalSalesCurrentMonthD(@Nonnull List<Warehouse> warehouses) {
        return soService.getTotalSalesCurrentMonth(warehouses);
    }

    @Nonnull
    public Double getTotalSalesCurrentMonthCustomersD(@Nonnull List<Warehouse> warehouses) {
        return soService.getTotalSalesCurrentMonth(warehouses);
    }

    @Nonnull
    public Double getCustomersTotalSalesTillDate(@Nonnull List<Warehouse> warehouses) {
        return soService.getTotalSalesTillDate(warehouses);
    }

    @Nonnull
    public Double getMinOrderValue(@Nonnull List<Warehouse> warehouses) {
        return soService.getMinOrderValue(warehouses);
    }

    @Nonnull
    public Double getMaxOrderValue(@Nonnull List<Warehouse> warehouses) {
        return soService.getMaxOrderValue(warehouses);
    }

    @Nonnull
    public String getTotalStockValue(@Nonnull List<Warehouse> warehouses) {
        return FormattingUtils.formatAsCurrency(getTotalStockValueD(warehouses));
    }

    @Nonnull
    public Double getTotalStockValueD(@Nonnull List<Warehouse> warehouses) {
        double totalStockValue = 0d;
        Iterable<Product> findAll = productService.findAll();
        if (findAll != null) {
            for (Product product : findAll) {
                for (Warehouse warehouse : warehouses) {
                    totalStockValue += EComAppUtils.getAvailableForSaleInventoryForProduct(product.getId(), warehouse.getId(), inventoryTransactionRepository) * product.getPrice().getPrice();
                }
            }
        }

        return totalStockValue;
    }

    @Nonnull
    public long getTotalOrders() {
        return soService.countAnyMatching(Arrays.asList(
                GWFilter.in(Arrays.asList(SalesOrderStatus.PROCESSING, SalesOrderStatus.READY_FOR_DISPATCH,
                        SalesOrderStatus.SHIPPED,
                        SalesOrderStatus.DELIVERED), "orderStatus")));
    }

    @Nonnull
    public long getTotalCustomers() {
        return customerRepo.count();
    }

    @Nonnull
    public List<@Nonnull Product> getTopSellingProducts() {
        return productService.getTopSellingProducts(5);
    }

    @Nonnull
    public List<@Nonnull Product> getTopSellingProductsWithLimit(@Nonnull int limit) {
        return productService.getTopSellingProducts(limit);
    }

    @Nonnull
    public SortedSet<@Nonnull StateWiseSalesOrderData> getStateWiseSalesOrders(LocalDate startDate, LocalDate endDate, @Nonnull List<PostalWard> wards, @Nonnull List<Warehouse> warehouses) {
        return soService.getStateWiseSalesOrders(startDate, endDate, wards, warehouses);
    }

    @Nonnull
    public SortedSet<@Nonnull DayWiseSalesOrdersData> getDayWiseSalesOrders(@Nonnull List<Warehouse> warehouses) {
        return soService.getDayWiseSalesOrders(warehouses);
    }

    @Nonnull
    public SortedSet<@Nonnull DayWiseSalesOrdersData> getDayWiseSalesOrdersByDateRange(@Nonnull LocalDate monthBegin,
                                                                                       @Nonnull LocalDate monthEnd, @Nonnull List<Warehouse> warehouses) {
        return soService.getDayWiseSalesOrders(monthBegin, monthEnd, warehouses);
    }

    @Nonnull
    public SortedSet<@Nonnull DayWiseSalesOrdersData> getDayWiseSalesOrdersLastMonth(@Nonnull List<Warehouse> warehouses) {
        return soService.getDayWiseSalesOrdersLastMonth(warehouses);
    }

    @Nonnull
    public Double getTotalSalesCurrentMonthByRole(@Nonnull SystemUserDefaultRoles role, @Nonnull List<Warehouse> warehouses) {
        return soService.getTotalSalesCurrentMonthByRole(role, warehouses);
    }

    @Nonnull
    public Long getTotalNewCustomersCurrentMonthByRole() {
        LocalDateTime monthBegin = LocalDateTime.now().withDayOfMonth(1);
        LocalDateTime monthEnd = LocalDateTime.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        return customerRepo.countDistinctByRegDate(monthBegin, monthEnd);
    }

    @Nonnull
    public List<@Nonnull TopCustomerData> getTopCustomersForCurrentMonth(@Nonnull List<Warehouse> warehouses) {
        var projectionData = soService.getTopCustomersCurrentMonth(warehouses);

        List<TopCustomerData> result = new ArrayList<>();
        projectionData.forEach(data -> {
            result.add(new TopCustomerData(data.getCustomer(), data.getTotal()));
        });

        return result;
    }
}
