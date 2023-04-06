package com.xor.holdall.endpoint.dashboard;

import com.xor.groundwork.commons.utils.FormattingUtils;
import com.xor.groundwork.springboot.data.repository.GWFilter;
import com.xor.holdall.data.model.dashboard.TopCustomerData;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.security.RolesAllowed;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Endpoint
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
        SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN })
public class DashboardEndpoint {
    private final SalesOrderService soService;
    private final ProductService productService;
    private final CustomerRepository customerRepo;

    public DashboardEndpoint(SalesOrderService soService, ProductService productService,
            CustomerRepository customerRepo) {
        this.soService = soService;
        this.productService = productService;
        this.customerRepo = customerRepo;
    }

    @Nonnull
    public String getTotalCompanySalesCurrentMonth() {
        return FormattingUtils.formatAsCurrency(soService.getTotalDiscountCurrentMonth());
    }

    @Nonnull
    public String getTotalSalesCurrentMonthCustomers() {
        return FormattingUtils
                .formatAsCurrency(soService.getTotalSalesCurrentMonth());
    }

    @Nonnull
    public String getTotalSalesCurrentMonthRM() {
        return FormattingUtils.formatAsCurrency(soService.getTotalSalesCurrentMonthCompanyAccount());
    }

    @Nonnull
    public Double getTotalSalesCurrentMonthD() {
        return soService.getTotalSalesCurrentMonth();
    }

    @Nonnull
    public Double getTotalSalesCurrentMonthCustomersD() {
        return soService.getTotalSalesCurrentMonth();
    }

    @Nonnull
    public Double getCustomersTotalSalesTillDate() {
        return soService.getTotalSalesTillDate();
    }

    @Nonnull
    public Double getMinOrderValue() {
        return soService.getMinOrderValue();
    }

    @Nonnull
    public Double getMaxOrderValue() {
        return soService.getMaxOrderValue();
    }

    @Nonnull
    public Double getTotalSalesCurrentMonthRMD() {
        return soService.getTotalSalesCurrentMonthCompanyAccount();
    }

    @Nonnull
    public String getTotalStockValue() {
        return FormattingUtils.formatAsCurrency(getTotalStockValueD());
    }

    @Nonnull
    public Double getTotalStockValueD() {
        Double totalStockValue = 0d;
        Iterable<Product> findAll = productService.findAll();
        if (findAll != null) {
            Iterator<Product> iterator = findAll.iterator();
            while (iterator.hasNext()) {
                Product product = iterator.next();
                if (Objects.nonNull(product.getAvailableStock())) {
                    totalStockValue += product.getAvailableStock() * product.getPrice().getPrice();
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
    public SortedSet<@Nonnull StateWiseSalesOrderData> getStateWiseSalesOrders(LocalDate startDate, LocalDate endDate) {
        return soService.getStateWiseSalesOrders(startDate, endDate);
    }

    @Nonnull
    public SortedSet<@Nonnull DayWiseSalesOrdersData> getDayWiseSalesOrders() {
        return soService.getDayWiseSalesOrders();
    }

    @Nonnull
    public SortedSet<@Nonnull DayWiseSalesOrdersData> getDayWiseSalesOrdersByDateRange(@Nonnull LocalDate monthBegin,
            @Nonnull LocalDate monthEnd) {
        return soService.getDayWiseSalesOrders(monthBegin, monthEnd);
    }

    @Nonnull
    public SortedSet<@Nonnull DayWiseSalesOrdersData> getDayWiseSalesOrdersLastMonth() {
        return soService.getDayWiseSalesOrdersLastMonth();
    }

    @Nonnull
    public Double getTotalSalesCurrentMonthByRole(SystemUserDefaultRoles role) {
        return soService.getTotalSalesCurrentMonthByRole(role);
    }

    @Nonnull
    public Long getTotalNewCustomersCurrentMonthByRole(SystemUserDefaultRoles role) {
        LocalDateTime monthBegin = LocalDateTime.now().withDayOfMonth(1);
        LocalDateTime monthEnd = LocalDateTime.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        return customerRepo.countDistinctByRoleRoleInAndRegDate(Arrays.asList(role.name()), monthBegin, monthEnd);
    }

    @Nonnull
    public List<@Nonnull TopCustomerData> getTopCustomersForCurrentmonth() {
        var projectionData = soService.getTopCustomersCurrentMonth();

        List<TopCustomerData> result = new ArrayList<>();
        projectionData.forEach(data -> {
            result.add(new TopCustomerData(data.getCustomer(), data.getTotal()));
        });

        return result;
    }
}
