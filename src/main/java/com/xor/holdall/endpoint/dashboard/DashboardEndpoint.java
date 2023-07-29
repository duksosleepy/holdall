package com.xor.holdall.endpoint.dashboard;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.holdall.data.model.dashboard.TopCustomerData;
import com.xor.holdall.data.model.postal.PostalWard;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionChannel;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionType;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.salesinvoice.SalesInvoiceRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderRepository;
import com.xor.holdall.data.repository.salesorder.TopCustomerOnlineDataProjection;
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
import org.springframework.data.domain.PageRequest;

import javax.annotation.security.RolesAllowed;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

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

    private WarehouseTransactionFilters getDefaultDateFilters(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startLocalDateTime = Objects.nonNull(startDate) ? startDate.atStartOfDay() : null;
        LocalDateTime endLocalDateTime = Objects.nonNull(endDate) ? endDate.atTime(23, 59, 59): null;
        return getDefaultDateFilters(startLocalDateTime, endLocalDateTime);
    }

    private WarehouseTransactionFilters getDefaultDateFilters(LocalDateTime startDate, LocalDateTime endDate) {
        WarehouseTransactionFilters transactionFilters = new WarehouseTransactionFilters();
        transactionFilters.setStartDate(Objects.isNull(startDate) ? CommonUtils.getMonthBegin() : startDate);
        transactionFilters.setEndDate(Objects.isNull(endDate) ? CommonUtils.getMonthEnd() : endDate);
        return transactionFilters;
    }

    @Nonnull
    public double getTotalRevenue(@Nonnull List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate) {
        return getTotalCredits(warehouses, startDate, endDate) - getTotalRefunds(warehouses, startDate, endDate);
    }

    @Nonnull
    public double getTotalCredits(@Nonnull List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate) {
        var defaultFilters = getDefaultDateFilters(startDate, endDate);
        defaultFilters.setWarehouses(warehouses);
        return getTotalCredits(defaultFilters);
    }

    @Nonnull
    public double getTotalRefunds(@Nonnull List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate) {
        var defaultFilters = getDefaultDateFilters(startDate, endDate);
        defaultFilters.setWarehouses(warehouses);
        return getTotalDebits(defaultFilters);
    }

    private List<@Nonnull TopCustomerData> convertProjectionToTopCustomerData(List<TopCustomerOnlineDataProjection> projectionData) {
        List<TopCustomerData> result = new ArrayList<>();
        projectionData.forEach(data -> {
            result.add(new TopCustomerData(data.getCustomer(), data.getTotal()));
        });

        return result;
    }

    @Nonnull
    public List<@Nonnull TopCustomerData> getTopCustomers(@Nonnull List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate) {
        var defaultFilters = getDefaultDateFilters(startDate, endDate);
        defaultFilters.setWarehouses(warehouses);

        var projectionData = customerRepo.getTopCustomers(defaultFilters.getStartDate().toLocalDate(), defaultFilters.getEndDate().toLocalDate(),
                warehouses, Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED, SalesOrderStatus.PROCESSING),
                PageRequest.of(0, 10));

        return convertProjectionToTopCustomerData(projectionData);
    }

    @Nonnull
    public List<@Nonnull TopCustomerData> getTopCustomersOnline(@Nonnull List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate) {
        var defaultFilters = getDefaultDateFilters(startDate, endDate);
        defaultFilters.setWarehouses(warehouses);

        var projectionData = customerRepo.getOnlineTopCustomers(defaultFilters.getStartDate().toLocalDate(), defaultFilters.getEndDate().toLocalDate(),
                warehouses, Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED, SalesOrderStatus.PROCESSING),
                PageRequest.of(0, 10));

        return convertProjectionToTopCustomerData(projectionData);
    }

    @Nonnull
    public List<@Nonnull TopCustomerData> getTopCustomersOffline(@Nonnull List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate) {
        var defaultFilters = getDefaultDateFilters(startDate, endDate);
        defaultFilters.setWarehouses(warehouses);

        var projectionData = customerRepo.getOfflineTopCustomers(defaultFilters.getStartDate().toLocalDate(), defaultFilters.getEndDate().toLocalDate(),
                warehouses, Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED, SalesOrderStatus.PROCESSING),
                PageRequest.of(0, 10));

        List<TopCustomerData> result = new ArrayList<>();
        projectionData.forEach(data -> {
            result.add(new TopCustomerData(data.getCustomer(), data.getTotal()));
        });

        return convertProjectionToTopCustomerData(projectionData);
    }

    @Nonnull
    public List<@Nonnull DayWiseTransactionData> getDayWiseTransactionData(@Nonnull List<Warehouse> warehouses,
                                                                           LocalDateTime startDate, LocalDateTime endDate) {
        var defaultFilters = getDefaultDateFilters(startDate, endDate);
        defaultFilters.setWarehouses(warehouses);

        List<DayWiseTransactionData> result = new ArrayList<>();
        LocalDateTime currentDate = defaultFilters.getStartDate();

        while (!currentDate.isAfter(defaultFilters.getEndDate())) {
            WarehouseTransactionFilters transactionFilters = new WarehouseTransactionFilters();
            transactionFilters.setStartDate(currentDate.toLocalDate().atStartOfDay());
            transactionFilters.setEndDate(currentDate.withHour(23).withMinute(59).withSecond(59));
            transactionFilters.setWarehouses(warehouses);

            var totalCredits = getTotalCredits(transactionFilters);
            var totalDebits = getTotalDebits(transactionFilters);

            var transactionData = new DayWiseTransactionData(currentDate.toLocalDate(), totalCredits, totalDebits);
            result.add(transactionData);
            currentDate = currentDate.plusDays(1);
        }

        return result;
    }

    private double getTotalCredits(WarehouseTransactionFilters filters) {
        List<PaymentMethod> paymentMethods = CommonUtils.iterableToList(paymentMethodRepository.findAll());
        var total = transactionRepository.getTotalAmountForWarehouses(WarehouseTransactionType.CREDIT, paymentMethods, filters.getWarehouses(), List.of(WarehouseTransactionChannel.DAYBOOK_TRANSACTION, WarehouseTransactionChannel.DAYBOOK_OPENING), filters.getStartDate(), filters.getEndDate());
        return Objects.isNull(total) ? 0 : total;
    }

    private double getTotalDebits(WarehouseTransactionFilters filters) {
        List<PaymentMethod> paymentMethods = CommonUtils.iterableToList(paymentMethodRepository.findAll());
        var total = transactionRepository.getTotalAmountForWarehouses(WarehouseTransactionType.DEBIT, paymentMethods, filters.getWarehouses(), List.of(WarehouseTransactionChannel.DAYBOOK_TRANSACTION, WarehouseTransactionChannel.DAYBOOK_OPENING), filters.getStartDate(), filters.getEndDate());
        return Objects.isNull(total) ? 0 : total;
    }

    @Nonnull
    public List<@Nonnull WarehouseRevenueData> getRevenueDataForWarehouses(@Nonnull List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate) {
        List<WarehouseRevenueData> result = new ArrayList<>();
        warehouses.forEach(warehouse -> {
            var defaultFilters = getDefaultDateFilters(startDate, endDate);
            defaultFilters.setWarehouses(List.of(warehouse));
            double offlineRevenue = getTotalCreditsForChannel(defaultFilters, List.of(WarehouseTransactionChannel.OFFLINE_INVOICE)) - getTotalDebitsForChannel(defaultFilters, List.of(WarehouseTransactionChannel.OFFLINE_INVOICE));
            double onlineRevenue = getTotalCreditsForChannel(defaultFilters, List.of(WarehouseTransactionChannel.ONLINE_ORDER)) - getTotalDebitsForChannel(defaultFilters, List.of(WarehouseTransactionChannel.ONLINE_ORDER));

            int totalOrders = soRepo.countOrdersByStatusWarehouseAndDateBetween(SalesOrderStatus.getActiveCompatibleStatus(),
                    defaultFilters.getStartDate().toLocalDate(), defaultFilters.getEndDate().toLocalDate(),
                    defaultFilters.getWarehouses());
            var totalInvoices = soInvoiceRepo.countTotalInvoicesForDate(defaultFilters.getStartDate().toLocalDate(),
                    defaultFilters.getEndDate().toLocalDate(), ApprovalStatus.getActiveCompatibleStatus(), defaultFilters.getWarehouses());

            WarehouseRevenueData revenueData = new WarehouseRevenueData();
            revenueData.setWarehouse(warehouse);
            revenueData.setOfflineRevenue(offlineRevenue);
            revenueData.setOnlineRevenue(onlineRevenue);
            revenueData.setTotalRevenue(offlineRevenue + onlineRevenue);
            revenueData.setTotalInvoicesOffline(totalInvoices);
            revenueData.setTotalOrdersOnline(totalOrders);

            result.add(revenueData);
        });

        return result;
    }

    private double getTotalCreditsForChannel(WarehouseTransactionFilters filters, List<WarehouseTransactionChannel> channels) {
        List<PaymentMethod> paymentMethods = CommonUtils.iterableToList(paymentMethodRepository.findAll());
        var total = transactionRepository.getTotalAmountForWarehousesAndChannel(WarehouseTransactionType.CREDIT, paymentMethods, filters.getWarehouses(), channels, filters.getStartDate(), filters.getEndDate());
        return Objects.isNull(total) ? 0 : total;
    }

    private double getTotalDebitsForChannel(WarehouseTransactionFilters filters, List<WarehouseTransactionChannel> channels) {
        List<PaymentMethod> paymentMethods = CommonUtils.iterableToList(paymentMethodRepository.findAll());
        var total = transactionRepository.getTotalAmountForWarehousesAndChannel(WarehouseTransactionType.DEBIT, paymentMethods, filters.getWarehouses(), channels, filters.getStartDate(), filters.getEndDate());
        return Objects.isNull(total) ? 0 : total;
    }

    @Nonnull
    public int getTotalOrdersAndInvoices(@Nonnull List<Warehouse> warehouses, LocalDate startDate, LocalDate endDate) {
        var defaultFilters = getDefaultDateFilters(startDate, endDate);
        defaultFilters.setWarehouses(warehouses);

        var totalOrders = soRepo.countOrdersByStatusWarehouseAndDateBetween(List.of(SalesOrderStatus.PROCESSING, SalesOrderStatus.SHIPPED, SalesOrderStatus.DELIVERED),
                startDate, endDate, warehouses);
        var totalInvoices = soInvoiceRepo.countTotalInvoicesForDate(startDate, endDate, ApprovalStatus.getActiveCompatibleStatus(), warehouses);


        return totalOrders + totalInvoices;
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
    public List<@Nonnull Product> getTopSellingProducts(List<Warehouse> warehouse, LocalDateTime startDate, LocalDateTime endDate) {
        var defaultFilters = getDefaultDateFilters(startDate, endDate);
        defaultFilters.setWarehouses(warehouse);

        return productService.getTopSellingProducts(5, defaultFilters.getWarehouses(), defaultFilters.getStartDate(), defaultFilters.getEndDate());
    }

    @Nonnull
    public List<@Nonnull Product> getTopSellingProductsWithLimit(@Nonnull int limit, List<Warehouse> warehouse, LocalDateTime startDate, LocalDateTime endDate) {
        var defaultFilters = getDefaultDateFilters(startDate, endDate);
        defaultFilters.setWarehouses(warehouse);

        return productService.getTopSellingProducts(limit, warehouse, defaultFilters.getStartDate(), defaultFilters.getEndDate());
    }

    @Nonnull
    public List<@Nonnull Product> getOnlineTopSellingProductsWithLimit(@Nonnull int limit, List<Warehouse> warehouse, LocalDateTime startDate, LocalDateTime endDate) {
        var defaultFilters = getDefaultDateFilters(startDate, endDate);
        defaultFilters.setWarehouses(warehouse);

        return productService.getOnlineTopSellingProducts(limit, warehouse, defaultFilters.getStartDate(), defaultFilters.getEndDate());
    }

    @Nonnull
    public List<@Nonnull Product> getOfflineTopSellingProductsWithLimit(@Nonnull int limit, List<Warehouse> warehouse, LocalDateTime startDate, LocalDateTime endDate) {
        var defaultFilters = getDefaultDateFilters(startDate, endDate);
        defaultFilters.setWarehouses(warehouse);

        return productService.getOfflineTopSellingProducts(limit, warehouse, defaultFilters.getStartDate(), defaultFilters.getEndDate());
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
}
