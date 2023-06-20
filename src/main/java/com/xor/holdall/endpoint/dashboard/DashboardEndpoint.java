package com.xor.holdall.endpoint.dashboard;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.FormattingUtils;
import com.xor.holdall.data.model.dashboard.TopCustomerData;
import com.xor.holdall.data.model.postal.PostalWard;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionType;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.salesinvoice.SalesInvoiceRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderRepository;
import com.xor.holdall.data.repository.settings.PaymentMethodRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseTransactionRepository;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.data.service.warehouse.WarehouseTransactionFilters;
import com.xor.holdall.data.service.warehouse.WarehouseTransactionService;
import com.xor.holdall.utils.EComAppUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.security.RolesAllowed;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.SortedSet;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
        SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER,
        SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
public class DashboardEndpoint {
    private final SalesOrderService soService;

    private final SalesOrderRepository soRepo;

    private final SalesInvoiceRepository soInvoiceRepo;

    private final ProductService productService;
    private final CustomerRepository customerRepo;
    private final InventoryTransactionRepository inventoryTransactionRepository;

    private final WarehouseTransactionRepository transactionRepository;

    private final WarehouseTransactionService transactionService;

    private final WarehouseRepository warehouseRepository;

    private final PaymentMethodRepository paymentMethodRepository;


    public DashboardEndpoint(SalesOrderService soService, SalesOrderRepository soRepo,
                             SalesInvoiceRepository soInvoiceRepo, ProductService productService,
                             CustomerRepository customerRepo, InventoryTransactionRepository inventoryTransactionRepository,
                             WarehouseTransactionRepository transactionRepository, WarehouseTransactionService transactionService,
                             WarehouseRepository warehouseRepository, PaymentMethodRepository paymentMethodRepository) {
        this.soService = soService;
        this.soRepo = soRepo;
        this.soInvoiceRepo = soInvoiceRepo;
        this.productService = productService;
        this.customerRepo = customerRepo;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.transactionRepository = transactionRepository;
        this.transactionService = transactionService;
        this.warehouseRepository = warehouseRepository;
        this.paymentMethodRepository = paymentMethodRepository;
    }

    private static LocalDateTime getMonthBegin() {
        return LocalDate.now().withDayOfMonth(1).atStartOfDay();
    }

    private static LocalDateTime getMonthEnd() {
        var mothEnd = LocalDateTime.now().plusMonths(1).withDayOfMonth(1).minusDays(1).withHour(23).withMinute(59).withSecond(59);
        if (mothEnd.isAfter(LocalDateTime.now())) {
            mothEnd = LocalDateTime.now();
        }

        return mothEnd;
    }

    private WarehouseTransactionFilters getDefaultDateFilters() {
        WarehouseTransactionFilters transactionFilters = new WarehouseTransactionFilters();
        transactionFilters.setStartDate(getMonthBegin());
        transactionFilters.setEndDate(getMonthEnd());

        return transactionFilters;
    }

    @Nonnull
    public double getTotalRevenue(@Nonnull List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate) {
        return getTotalCredits(warehouses, startDate, endDate) - getTotalRefunds(warehouses, startDate, endDate);
    }

    @Nonnull
    public double getTotalCredits(@Nonnull List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate) {
        var defaultFilters = getDefaultDateFilters();
        defaultFilters.setWarehouses(warehouses);

        return getTotalCredits(defaultFilters);
    }

    @Nonnull
    public double getTotalRefunds(@Nonnull List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate) {
        var defaultFilters = getDefaultDateFilters();
        defaultFilters.setWarehouses(warehouses);

        return getTotalDebits(defaultFilters);
    }

    @Nonnull
    public List<@Nonnull DayWiseTransactionData> getDayWiseTransactionData(@Nonnull List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate) {
        if (CollectionUtils.isEmpty(warehouses)) {
            warehouses = EComAppUtils.getCurrentUserWarehouses(warehouseRepository);
        }

        startDate = getMonthBegin();
        endDate = getMonthEnd();

        List<DayWiseTransactionData> result = new ArrayList<>();
        LocalDateTime currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            currentDate = currentDate.plusDays(1);
            WarehouseTransactionFilters transactionFilters = new WarehouseTransactionFilters();
            transactionFilters.setStartDate(currentDate.toLocalDate().atStartOfDay());
            transactionFilters.setEndDate(currentDate.withHour(23).withMinute(59).withSecond(59));
            transactionFilters.setWarehouses(warehouses);

            var totalCredits = getTotalCredits(transactionFilters);
            var totalDebits = getTotalDebits(transactionFilters);

            var transactionData = new DayWiseTransactionData(currentDate.toLocalDate(), totalCredits, totalDebits);
            result.add(transactionData);
        }

        return result;
    }

    private double getTotalCredits(WarehouseTransactionFilters filters) {
        List<PaymentMethod> paymentMethods = CommonUtils.iterableToList(paymentMethodRepository.findAll());
        var total = transactionRepository.getTotalAmountWithRefID(WarehouseTransactionType.CREDIT, paymentMethods, filters.getWarehouses(), filters.getStartDate(), filters.getEndDate());
        return Objects.isNull(total) ? 0 : total;
    }

    private double getTotalDebits(WarehouseTransactionFilters filters) {
        List<PaymentMethod> paymentMethods = CommonUtils.iterableToList(paymentMethodRepository.findAll());
        var total = transactionRepository.getTotalAmountWithRefID(WarehouseTransactionType.DEBIT, paymentMethods, filters.getWarehouses(), filters.getStartDate(), filters.getEndDate());
        return Objects.isNull(total) ? 0 : total;
    }



    @Nonnull
    public int getTotalOrdersAndInvoices(@Nonnull List<Warehouse> warehouses, LocalDate startDate, LocalDate endDate) {
        if (CollectionUtils.isEmpty(warehouses)) {
            warehouses = EComAppUtils.getCurrentUserWarehouses(warehouseRepository);
        }

        startDate = getMonthBegin().toLocalDate();
        endDate = getMonthEnd().toLocalDate();

        var totalOrders = soRepo.getTotalOrdersForDate(List.of(SalesOrderStatus.PROCESSING, SalesOrderStatus.SHIPPED, SalesOrderStatus.DELIVERED),
                startDate, endDate, warehouses);
        var totalInvoices = soInvoiceRepo.getTotalInvoicesForDate(startDate, endDate, warehouses);


        return totalOrders + totalInvoices;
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
