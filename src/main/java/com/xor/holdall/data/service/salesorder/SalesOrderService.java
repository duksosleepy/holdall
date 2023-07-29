package com.xor.holdall.data.service.salesorder;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.FormattingUtils;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.repositories.AppUserDataRepository;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.config.AppMailSenderHelper;
import com.xor.holdall.config.AppSMSSenderHelper;
import com.xor.holdall.data.model.LogEntry;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.postal.PostalWard;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderBackorderStatus;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderRepository;
import com.xor.holdall.data.repository.salesorder.TopCustomerOnlineDataProjection;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.holdall.data.service.user.customer.loyaltypoints.LoyaltyPointsTransactionService;
import com.xor.holdall.endpoint.dashboard.DayWiseSalesOrdersData;
import com.xor.holdall.endpoint.dashboard.StateWiseSalesOrderData;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.holdall.utils.UIInfoMessages;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.YearMonth;
import java.time.temporal.ChronoField;
import java.util.*;

@Service
public class SalesOrderService extends AbstractEntityFilterableCrudService<SalesOrder, SalesOrderFilters> {

    private final SalesOrderRepository _repo;
    private final CustomerRepository customerRepo;
    private final AppUserDataRepository appUserDataRepository;
    private final AppMailSenderHelper mailSenderHelper;
    private final AppSMSSenderHelper smsSender;
    private final WarehouseRepository warehouseRepository;
    private final InventoryTransactionRepository inventoryTransactionRepository;
    private final LoyaltyPointsTransactionService loyaltyPointsTransactionService;

    @Autowired
    public SalesOrderService(SalesOrderRepository repo, ProductService productService,
                             CustomerRepository customerRepo, AppUserDataRepository appUserDataRepository,
                             AppMailSenderHelper mailSenderHelper, AppSMSSenderHelper smsSender,
                             WarehouseRepository warehouseRepository,
                             InventoryTransactionRepository inventoryTransactionRepository,
                             LoyaltyPointsTransactionService loyaltyPointsTransactionService) {
        super(repo);
        this._repo = repo;
        this.customerRepo = customerRepo;
        this.appUserDataRepository = appUserDataRepository;
        this.mailSenderHelper = mailSenderHelper;
        this.warehouseRepository = warehouseRepository;
        this.smsSender = smsSender;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.loyaltyPointsTransactionService = loyaltyPointsTransactionService;
        addBeforeSaveNewCallback(this::beforeSaveNew);
        addBeforeSaveCallback(this::beforeSave);
        addAfterSaveNewCallback(this::afterSaveNew);
    }

    private void beforeSaveNew(SalesOrder order) {
        order.setCreationDate(LocalDateTime.now());
        order.setLastModifiedDate(LocalDateTime.now());

        AppUser currentAppUser = null;
        if (SecurityUtils.isUserLoggedIn()) {
            currentAppUser = GWSecurityUtils.getCurrentAppUser();
        } else {
            currentAppUser = GWSecurityUtils.getSystemDaemon();
        }

        order.setCreatedBy(currentAppUser);
        order.setLastModifiedBy(currentAppUser);

        if (Objects.isNull(order.getCustomer())) {
            Customer currentUser = EComAppUtils.getCurrentCustomer(customerRepo);
            if (currentUser != null) {
                order.setCustomer(currentUser);
            } else {
                throw new IllegalArgumentException("Current user not logged in as customer");
            }
        }

        if (StringUtils.isEmpty(order.getOrderNo())) {
            var month = LocalDate.now().get(ChronoField.MONTH_OF_YEAR);
            var year = LocalDate.now().getYear();
            var yearPrefix = LocalDate.now().getYear() % 100;

            LocalDate startDate;
            LocalDate endDate;
            String soPrefix = "HDA-" + order.getWarehouse().getCode() + "-";
            if (month > 3) {
                soPrefix += yearPrefix + "" + (yearPrefix + 1);
                startDate = LocalDate.of(year, Month.APRIL, 1);
                endDate = LocalDate.of(year + 1, Month.MARCH, 31);
            } else {
                soPrefix += (yearPrefix - 1) + "" + yearPrefix;
                startDate = LocalDate.of((year - 1), Month.APRIL, 1);
                endDate = LocalDate.of(year, Month.MARCH, 31);
            }

            var ordersCount = (_repo.countOrdersByDateAndStatusAndWarehouseIn(startDate, endDate,
                    Arrays.asList(SalesOrderStatus.values()), Collections.singletonList(order.getWarehouse())));
            order.setOrderNo(soPrefix + "-" + (ordersCount + 1));
        }

        Double subTotal = Math.round(calculateSubTotal(order) * 100) / 100d;
        Double shipping = Math.round(calculateShipping(order) * 100) / 100d;
        Double tax = Math.round(calculateTax(order) * 100) / 100d;
        Double discount = Math.round(calculateDiscount(order) * 100) / 100d;
        Double loyaltyDiscount = Math.round(calculateLoyaltyDiscount(order) * 100) / 100d;

        PostalAddress billingAddress = new PostalAddress(order.getCustomer().getParentBusiness() != null
                ? order.getCustomer().getParentBusiness().getBillingAddress()
                : order.getCustomer().getBillingAddress());

        if (order.getCustomer().getParentBusiness() != null) {
            order.setGstNo(order.getCustomer().getParentBusiness().getGstNo());
        }

        order.setBillingAddress(billingAddress);
        order.setOrderSubTotal(subTotal);
        order.setTotalShipping(shipping);
        order.setTotalTax(tax);
        order.setTotalDiscount(discount);
        order.setLoyaltyPointsApplied(loyaltyDiscount);
        Double totalAmt = (subTotal - discount - loyaltyDiscount) + shipping + tax;
        order.setTotalAmount(totalAmt);

        order.getLogEntries().add(new LogEntry("Order Placed", currentAppUser.getId(), currentAppUser.getUsername(),
                currentAppUser.getName()));

        if (isBackOrder(order)) {
            order.setBackorderStatus(SalesOrderBackorderStatus.BACK_ORDER);
            order.getLogEntries()
                    .add(new LogEntry("Status Changed to BACK_ORDER", -1l, UIInfoMessages.ORDER_LOG_AUTO_USER_NAME,
                            UIInfoMessages.ORDER_LOG_AUTO_NAME));
        }

        order.setOrderStatus(SalesOrderStatus.PAYMENT_CANCELLED);
    }

    public boolean isBackOrder(SalesOrder order) {
        boolean status = false;
        Set<SalesOrderItem> items = order.getItems();
        for (SalesOrderItem salesOrderItem : items) {
            Product product = salesOrderItem.getVariation() != null ? salesOrderItem.getVariation()
                    : salesOrderItem.getProduct();
            product = Objects.isNull(product) ? salesOrderItem.getPurchasedProduct() : product;
            double availableInventoryForProduct = EComAppUtils.getAvailableForSaleInventoryForProduct(product.getId(), order.getWarehouse().getId(), inventoryTransactionRepository);
            if (salesOrderItem.getQuantity() > availableInventoryForProduct) {
                status = true;
                break;
            }
        }

        return status;
    }

    public List<SalesOrder> findByOrderStatus(SalesOrderStatus status, List<Warehouse> warehouses) {
        return _repo.findByOrderStatusAndWarehouseIn(status, warehouses);
    }

    private void beforeSave(SalesOrder order) {
        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();

        if (currentAppUser != null) {
            order.setLastModifiedBy(currentAppUser);
        }

        order.setLastModifiedDate(LocalDateTime.now());

        // if ((order.getCustomer() instanceof CompanyAccount)) {
        // if (order.getOrderStatus().equals(SalesOrderStatus.PROCESSING)
        // && Objects.nonNull(order.getShippingDetails().getCarrier())) {
        // order.setOrderStatus(SalesOrderStatus.SHIPPED);
        // remoteOperationsManager.markSalesOrderAsFulfilled(order);

        // new Thread(() -> {
        // sendOrderDispatchMail(order);
        // }).start();

        // order.getLogEntries()
        // .add(new LogEntry("Order Shipped", currentAppUser.getId(),
        // currentAppUser.getUsername(),
        // currentAppUser.getName()));
        // }

        // return;
        // }

        if (order.isNew()) {
            return;
        }

        if (order.getOrderStatus().equals(SalesOrderStatus.PAYMENT_SUCCESS)) {
            order.getLogEntries()
                    .add(new LogEntry("Order status updated to PROCESSING", -1l,
                            UIInfoMessages.ORDER_LOG_AUTO_USER_NAME,
                            UIInfoMessages.ORDER_LOG_AUTO_NAME));
            order.setOrderStatus(SalesOrderStatus.PROCESSING);
            try {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        mailSenderHelper.sendOrderConfirmationEmail(order);
                        // smsSender.sendOrderConfirmationSMS(order);
                    }
                }).start();
            } catch (Exception e) {
            }
        }
    }

    public void sendInvoiceMail(SalesOrder order) {
        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    mailSenderHelper.sendInvoiceEmail(order);
                }
            }).start();
        } catch (Exception e) {
        }
    }

    synchronized private void afterSaveNew(SalesOrder order) {
        var loadedOrder = this.getRepository().findById(order.getId()).orElse(null);
        if (Objects.nonNull(loadedOrder)) {
            loadedOrder.getItems().forEach(item -> {
                InventoryTransaction transaction = new InventoryTransaction();
                transaction.setProduct(item.getPurchasedProduct());
                transaction.setQuantity(item.getQuantity());
                transaction.setWarehouse(loadedOrder.getWarehouse());
                transaction.setTransactionType(InventoryTransactionType.INVENTORY_COMMITTED);
                transaction.setReferenceId(item.getId());
                transaction.setCreationDate(LocalDateTime.now());
                transaction.setCreatedBy(Objects.nonNull(GWSecurityUtils.getCurrentAppUser()) ?
                        GWSecurityUtils.getCurrentAppUser() : order.getCustomer().getUserAccount());

                inventoryTransactionRepository.save(transaction);
                loyaltyPointsTransactionService.saveTransactionForInvoiceRedemption(order);
            });
        }
    }


    public List<SalesOrder> getOrdersByCustomer(Long customerId, List<SalesOrderStatus> status) {
        var orders = _repo.findAllByCustomerIdAndOrderStatusInOrderByCreationDateDesc(customerId, status,
                PageRequest.of(0, 10));
        if (orders != null) {
            return orders.getContent();
        }
        return Collections.emptyList();
    }

    public void performHardDelete(SalesOrder order) {
        GWPagingAndSortingRepoSettings operationSettings = this._repo.getOperationSettings();
        this._repo.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
        this._repo.delete(order);
        this._repo.setOperationSettings(operationSettings);
    }

    public SalesOrder findByPaymentOrderId(String orderId) {
        return this._repo.findByPaymentInfoOrderId(orderId);
    }

    @Override
    public List<SalesOrder> findAnyMatching(Optional<SalesOrderFilters> filter) {
        if (filter.isEmpty()) {
            return CommonUtils.iterableToList(getRepository().findAll());
        }

        SalesOrderFilters soFilters = filter.get();
        if (CollectionUtils.isEmpty(soFilters.getOrderStatus())) {
            soFilters.setOrderStatus(SalesOrderStatus.asList());
        }

        if (CollectionUtils.isEmpty(soFilters.getWarehouses())) {
            soFilters.setWarehouses(EComAppUtils.getCurrentUserWarehouses(warehouseRepository));
        }


        if (!soFilters.isEmptyFilter()) {
            return _repo.getOrdersByFilter(soFilters.getFilter(),
                    soFilters.getStartDateFilterSafe(),
                    soFilters.getEndDateFilterSafe(), soFilters.getOrderStatus(), soFilters.getWarehouses());
        }

        return _repo.getOrdersByDateListAndStatusAndWarehouseIn(soFilters.getStartDateFilterSafe(),
                soFilters.getEndDateFilterSafe(), soFilters.getOrderStatus(), soFilters.getWarehouses());
    }

    @Override
    public Page<SalesOrder> findAnyMatchingByFilter(Optional<SalesOrderFilters> filter, Pageable pageable) {
        if (filter == null || !filter.isPresent()) {
            return getRepository().findAll(pageable);
        }

        SalesOrderFilters soFilters = filter.get();
        if (CollectionUtils.isEmpty(soFilters.getOrderStatus())) {
            soFilters.setOrderStatus(SalesOrderStatus.asList());
        }

        if (CollectionUtils.isEmpty(soFilters.getWarehouses())) {
            soFilters.setWarehouses(EComAppUtils.getCurrentUserWarehouses(warehouseRepository));
        }

        if (!soFilters.isEmptyFilter()) {
            if (Objects.nonNull(filter.get().getShowExchangeOrders())) {
                return _repo.getOrdersByFilter(soFilters.getFilter(),
                        soFilters.getStartDateFilterSafe(),
                        soFilters.getEndDateFilterSafe(), soFilters.getOrderStatus(), soFilters.getWarehouses(), soFilters.getShowExchangeOrders(),
                        pageable);
            }

            return _repo.getOrdersByFilter(soFilters.getFilter(),
                    soFilters.getStartDateFilterSafe(),
                    soFilters.getEndDateFilterSafe(), soFilters.getOrderStatus(), soFilters.getWarehouses(), pageable);
        }

        if (Objects.nonNull(filter.get().getShowExchangeOrders())) {
            return _repo.getOrdersByDateAndStatusAndWarehouseIn(soFilters.getStartDateFilterSafe(),
                    soFilters.getEndDateFilterSafe(), soFilters.getOrderStatus(), soFilters.getWarehouses(), soFilters.getShowExchangeOrders(),
                    pageable);
        }

        return _repo.getOrdersByDateAndStatusAndWarehouseIn(soFilters.getStartDateFilterSafe(),
                soFilters.getEndDateFilterSafe(), soFilters.getOrderStatus(), soFilters.getWarehouses(), pageable);
    }

    @Override
    public long countAnyMatchingByFilter(Optional<SalesOrderFilters> filter) {
        if (filter == null || !filter.isPresent()) {
            return getRepository().count();
        }

        SalesOrderFilters soFilters = filter.get();
        if (CollectionUtils.isEmpty(soFilters.getOrderStatus())) {
            soFilters.setOrderStatus(SalesOrderStatus.asList());
        }

        if (CollectionUtils.isEmpty(soFilters.getWarehouses())) {
            soFilters.setWarehouses(EComAppUtils.getCurrentUserWarehouses(warehouseRepository));
        }


        if (!soFilters.isEmptyFilter()) {

            if (Objects.nonNull(filter.get().getShowExchangeOrders())) {
                return _repo.countOrdersByFilter(soFilters.getFilter(),
                        soFilters.getStartDateFilterSafe(),
                        soFilters.getEndDateFilterSafe(), soFilters.getOrderStatus(), soFilters.getWarehouses(),
                        soFilters.getShowExchangeOrders());
            }

            return _repo.countOrdersByFilter(soFilters.getFilter(),
                    soFilters.getStartDateFilterSafe(),
                    soFilters.getEndDateFilterSafe(), soFilters.getOrderStatus(), soFilters.getWarehouses());
        }

        if (Objects.nonNull(filter.get().getShowExchangeOrders())) {
            return _repo.countOrdersByDateAndStatusAndWarehouseIn(soFilters.getStartDateFilterSafe(),
                    soFilters.getEndDateFilterSafe(), soFilters.getOrderStatus(), soFilters.getWarehouses(), soFilters.getShowExchangeOrders());
        }

        return _repo.countOrdersByDateAndStatusAndWarehouseIn(soFilters.getStartDateFilterSafe(),
                soFilters.getEndDateFilterSafe(), soFilters.getOrderStatus(), soFilters.getWarehouses());
    }

    @Override
    public List<SalesOrder> findAnyMatchingByFilter(Optional<SalesOrderFilters> filter) {
        if (filter.isEmpty()) {
            return CommonUtils.iterableToList(getRepository().findAll());
        }

        SalesOrderFilters soFilters = filter.get();
        if (CollectionUtils.isEmpty(soFilters.getOrderStatus())) {
            soFilters.setOrderStatus(SalesOrderStatus.asList());
        }

        if (CollectionUtils.isEmpty(soFilters.getWarehouses())) {
            soFilters.setWarehouses(EComAppUtils.getCurrentUserWarehouses(warehouseRepository));
        }


        if (!soFilters.isEmptyFilter()) {
            return _repo.getOrdersByFilter(soFilters.getFilter(),
                    soFilters.getStartDateFilterSafe(),
                    soFilters.getEndDateFilterSafe(), soFilters.getOrderStatus(), soFilters.getWarehouses());
        }

        return _repo.getOrdersByDateListAndStatusAndWarehouseIn(soFilters.getStartDateFilterSafe(),
                soFilters.getEndDateFilterSafe(), soFilters.getOrderStatus(), soFilters.getWarehouses());

    }

    private Double calculateShipping(SalesOrder order) {
        if (Objects.nonNull(order.getTotalShipping()) && order.getTotalShipping() > 0) {
            return order.getTotalShipping();
        }

        if (order.isExchangeOrder() && order.isIncludeShipping()) {
            return 76.27d;
        }

        return 0d;
    }

    private Double calculateTax(SalesOrder order) {
        return calculateIGST(order);
//        } else {
//            Map<Double, Double> totalsMap = getTotals(order);
//            Double finalTax = 0d;
//
//            Iterator<Entry<Double, Double>> iterator = totalsMap.entrySet().iterator();
//            while (iterator.hasNext()) {
//                Entry<Double, Double> entry = iterator.next();
//                Double taxPercent = entry.getKey() / 2;
//                Double halfTax = (entry.getValue() * (taxPercent / 100));
//                Double taxAmount = Math.round(halfTax * 100) / 100d;
//                finalTax += (taxAmount * 2);
//            }
//
//            return finalTax;
//        }
    }

    private Map<Double, Double> getTotals(SalesOrder order) {
        Map<Double, Double> totalsMap = new HashMap<>();
        Iterator<SalesOrderItem> iterator = order.getItems().iterator();

        while (iterator.hasNext()) {
            SalesOrderItem item = iterator.next();
            Double itemTotal = totalsMap.get(item.getTax());
            Double price = item.getPrice() - (item.getPrice() * (item.getDiscount() / 100));
            if (Objects.nonNull(itemTotal)) {
                itemTotal += price * item.getQuantity();
            } else {
                itemTotal = price * item.getQuantity();
            }

            totalsMap.put(item.getTax(), itemTotal);
        }

        Double total18 = totalsMap.get(18d);
        if (Objects.nonNull(total18)) {
            total18 += calculateShipping(order);
        } else {
            total18 = calculateShipping(order);
        }

        totalsMap.put(18d, total18);

        return totalsMap;
    }

    private Double calculateIGST(SalesOrder order) {
        double totalTax = 0d;
        for (SalesOrderItem item : order.getItems()) {
            totalTax += this.calculateTax(item);
        }

        totalTax += Math.round((calculateShipping(order) * AppConstants.SHIPPING_TAX) * 100) / 100d;

        return totalTax;
    }

    private Double calculateSubTotal(SalesOrder order) {
        double subTotal = 0d;
        for (SalesOrderItem item : order.getItems()) {
            subTotal += this.calculateSubTotal(item);
        }

        return subTotal;
    }

    private Double calculateDiscount(SalesOrder order) {
        double subTotal = 0d;
        for (SalesOrderItem item : order.getItems()) {
            subTotal += this.calculateDiscount(item);
        }

        return subTotal;
    }

    private Double calculateLoyaltyDiscount(SalesOrder order) {
        double subTotal = 0d;
        for (SalesOrderItem item : order.getItems()) {
            subTotal += this.calculateLoyaltyDiscount(item);
        }

        return subTotal;
    }

    private Double calculateLoyaltyDiscount(SalesOrderItem orderItem) {
        var quantityFinal = orderItem.getQuantity();
        return (quantityFinal > 0) ? orderItem.getLoyaltyPointsDiscount() : 0;
    }


    private Double calculateSubTotal(SalesOrderItem orderItem) {
        return orderItem.getPrice() * orderItem.getQuantity();
    }

    private Double calculateDiscount(SalesOrderItem orderItem) {
        return (orderItem.getPrice() * (orderItem.getDiscount() / 100)) * orderItem.getQuantity();
    }

    private Double calculateDiscountSingle(SalesOrderItem orderItem) {
        return (orderItem.getPrice() * (orderItem.getDiscount() / 100));
    }

    private Double calculateTax(SalesOrderItem orderItem) {
        return ((orderItem.getPrice() - calculateDiscountSingle(orderItem)) * (orderItem.getTax() / 100))
                * orderItem.getQuantity();
    }

    public Double getTotalSalesCurrentMonth(List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        Double totalSalesByDate = _repo.getTotalSalesByDate(monthBegin, monthEnd,
                Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED, SalesOrderStatus.PROCESSING,
                        SalesOrderStatus.READY_FOR_DISPATCH,
                        SalesOrderStatus.PAYMENT_SUCCESS), warehouses);
        return totalSalesByDate != null ? totalSalesByDate : 0;
    }

    public Double getTotalSalesTillDate(List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.of(2021, 1, 1);
        LocalDate monthEnd = LocalDate.now();
        Double totalSalesByDate = _repo.getTotalSalesByDate(monthBegin, monthEnd,
                Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED, SalesOrderStatus.PROCESSING,
                        SalesOrderStatus.READY_FOR_DISPATCH,
                        SalesOrderStatus.PAYMENT_SUCCESS), warehouses);
        return totalSalesByDate != null ? totalSalesByDate : 0;
    }

    public Double getMinOrderValue(List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        Double totalSalesByDate = _repo.getMinOrderValueByDate(monthBegin, monthEnd,
                Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED,
                        SalesOrderStatus.PROCESSING,
                        SalesOrderStatus.READY_FOR_DISPATCH,
                        SalesOrderStatus.PAYMENT_SUCCESS), warehouses);
        return totalSalesByDate != null ? totalSalesByDate : 0;
    }

    public Double getMaxOrderValue(List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        Double totalSalesByDate = _repo.getMaxOrderValueByDate(monthBegin, monthEnd,
                Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED,
                        SalesOrderStatus.PROCESSING,
                        SalesOrderStatus.READY_FOR_DISPATCH,
                        SalesOrderStatus.PAYMENT_SUCCESS), warehouses);
        return totalSalesByDate != null ? totalSalesByDate : 0;
    }

    public Double getTotalDiscountCurrentMonth(List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        Double totalSalesByDate = _repo.getTotalDiscountByDate(monthBegin, monthEnd,
                Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED,
                        SalesOrderStatus.PROCESSING,
                        SalesOrderStatus.READY_FOR_DISPATCH,
                        SalesOrderStatus.PAYMENT_SUCCESS), warehouses);
        return totalSalesByDate != null ? totalSalesByDate : 0;
    }

    public Double getTotalDiscountTillDate(List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1).minusYears(10);
        LocalDate monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        Double totalSalesByDate = _repo.getTotalDiscountByDate(monthBegin, monthEnd,
                Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED, SalesOrderStatus.PROCESSING,
                        SalesOrderStatus.READY_FOR_DISPATCH,
                        SalesOrderStatus.PAYMENT_SUCCESS), warehouses);
        return totalSalesByDate != null ? totalSalesByDate : 0;
    }

    public Double getTotalSalesCurrentMonthCustomers(List<Warehouse> warehouses) {
        List<Customer> filter = new LinkedList<>();

        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        Double totalSalesByCustomers = _repo.getTotalSalesByCustomersNotIn(filter, monthBegin, monthEnd,
                Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED, SalesOrderStatus.PROCESSING,
                        SalesOrderStatus.READY_FOR_DISPATCH,
                        SalesOrderStatus.PAYMENT_SUCCESS), warehouses);
        return totalSalesByCustomers != null ? totalSalesByCustomers : 0;
    }

    public Double getTotalDiscountCurrentMonthCustomers(List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        Double totalSalesByCustomers = _repo.getTotalDiscountByDate(monthBegin, monthEnd,
                Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED, SalesOrderStatus.PROCESSING,
                        SalesOrderStatus.READY_FOR_DISPATCH,
                        SalesOrderStatus.PAYMENT_SUCCESS), warehouses);
        return totalSalesByCustomers != null ? totalSalesByCustomers : 0;
    }

    public Double getTotalSalesCustomerNotIn(List<Customer> customer, List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        List<Customer> customers = new ArrayList<>();
        Double totalSalesByRM = _repo.getTotalSalesByCustomersNotIn(customers, monthBegin,
                monthEnd,
                Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED, SalesOrderStatus.PROCESSING,
                        SalesOrderStatus.READY_FOR_DISPATCH,
                        SalesOrderStatus.PAYMENT_SUCCESS), warehouses);
        return totalSalesByRM != null ? totalSalesByRM : 0;
    }

    public Double getTotalSalesCurrentMonthCompanyAccount(List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        List<Long> customers = new ArrayList<>();
        Double totalSalesByRM = _repo.getTotalSalesByCustomers(customers, monthBegin,
                monthEnd,
                Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED, SalesOrderStatus.PROCESSING,
                        SalesOrderStatus.READY_FOR_DISPATCH,
                        SalesOrderStatus.PAYMENT_SUCCESS), warehouses);
        return totalSalesByRM != null ? totalSalesByRM : 0;
    }

    public Double getTotalSalesTillDateCompanyAccount(List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        List<Long> customers = new ArrayList<>();
        Double totalSalesByRM = _repo.getTotalSalesByCustomers(customers, monthBegin,
                monthEnd,
                Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED, SalesOrderStatus.PROCESSING,
                        SalesOrderStatus.READY_FOR_DISPATCH,
                        SalesOrderStatus.PAYMENT_SUCCESS), warehouses);
        return totalSalesByRM != null ? totalSalesByRM : 0;
    }

    public Double getTotalSalesCurrentMonthByRole(SystemUserDefaultRoles role, List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        List<AppUser> users = appUserDataRepository.findByRoleRoleIn(Arrays.asList(role.name()),
                GWSecurityUtils.getCurrentSelectedOrganization());
        List<Long> customers = new ArrayList<>();
        users.forEach(user -> {
            customers.add(user.getId());
        });
        Double totalSalesByRM = _repo.getTotalSalesByCustomers(customers, monthBegin,
                monthEnd,
                Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED, SalesOrderStatus.PROCESSING,
                        SalesOrderStatus.READY_FOR_DISPATCH,
                        SalesOrderStatus.PAYMENT_SUCCESS), warehouses);
        return totalSalesByRM != null ? totalSalesByRM : 0;
    }

    public List<TopCustomerOnlineDataProjection> getTopCustomersCurrentMonth(List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        var data = customerRepo.getTopCustomers(monthBegin, monthEnd,
                warehouses, Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED, SalesOrderStatus.PROCESSING,
                        SalesOrderStatus.READY_FOR_DISPATCH,
                        SalesOrderStatus.PAYMENT_SUCCESS),
                PageRequest.of(0, 10));
        return data;
    }

    public SortedSet<StateWiseSalesOrderData> getWardWiseSalesOrders(List<PostalWard> wards, List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        TreeSet<StateWiseSalesOrderData> result = new TreeSet<>();
        wards.forEach(ward -> {
            Double total = _repo.getTotalSubTotalByState(Collections.singletonList(ward), monthBegin, monthEnd,
                    SalesOrderStatus.getActiveCompatibleStatus(), warehouses);
            if (Objects.nonNull(total) && total > 0) {
                result.add(
                        new StateWiseSalesOrderData(ward, total, FormattingUtils.formatAsCurrency(total)));
            }
        });

        return result.descendingSet();
    }

    public SortedSet<StateWiseSalesOrderData> getStateWiseSalesOrders(LocalDate startDate, LocalDate endDate, List<PostalWard> wards, List<Warehouse> warehouses) {
        LocalDate monthBegin = Objects.isNull(startDate) ? LocalDate.now().withDayOfMonth(1) : startDate;
        LocalDate monthEnd = Objects.isNull(endDate) ? LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1)
                : endDate;
        TreeSet<StateWiseSalesOrderData> result = new TreeSet<>();
        wards.forEach(ward -> {
            Double total = _repo.getTotalSubTotalByState(Collections.singletonList(ward), monthBegin, monthEnd,
                    SalesOrderStatus.getActiveCompatibleStatus(), warehouses);
            if (Objects.nonNull(total) && total > 0) {
                result.add(
                        new StateWiseSalesOrderData(ward, total, FormattingUtils.formatAsCurrency(total)));
            }
        });

        return result.descendingSet();
    }

    public SortedSet<DayWiseSalesOrdersData> getDayWiseSalesOrders(LocalDate monthBegin, LocalDate monthEnd, List<Warehouse> warehouses) {
        SortedSet<DayWiseSalesOrdersData> result = new TreeSet<>();
        List<Long> companyAccounts = new ArrayList<>();

        if (CollectionUtils.isEmpty(warehouses)) {
            warehouses = EComAppUtils.getCurrentUserWarehouses(warehouseRepository);
        }

        for (LocalDate date = monthBegin; date.isBefore(monthEnd); date = date
                .plusDays(1)) {
            Double total = _repo.getOrdersTotalByDateAndStatusAndWarehouseIn(date, date,
                    SalesOrderStatus.getActiveCompatibleStatus(), warehouses);

            Double totalDiscount = _repo.getOrdersTotalDiscountByDateAndStatusAndWarehouseIn(date, date,
                    SalesOrderStatus.getActiveCompatibleStatus(), warehouses);

            Double customerSale = _repo.getOrdersTotalCustomerSaleByDateAndStatusAndWarehouseIn(date, date,
                    SalesOrderStatus.getActiveCompatibleStatus(), warehouses);

            Double companyAccountSale = _repo.getTotalSalesByCustomers(companyAccounts, date,
                    date, SalesOrderStatus.getActiveCompatibleStatus(), warehouses);

            int noOfOrders = _repo.countOrdersByDateListAndStatusAndWarehouseIn(date, date,
                    SalesOrderStatus.getActiveCompatibleStatus(), warehouses);

            total = total != null ? total : 0;
            totalDiscount = totalDiscount != null ? totalDiscount : 0;
            customerSale = customerSale != null ? customerSale : 0;
            companyAccountSale = companyAccountSale != null ? companyAccountSale : 0;
            result.add(
                    new DayWiseSalesOrdersData(date, customerSale, companyAccountSale, totalDiscount, noOfOrders));
        }

        return result;
    }

    public SortedSet<DayWiseSalesOrdersData> getDayWiseSalesOrders(List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1);
        monthEnd = monthEnd.isAfter(LocalDate.now()) ? LocalDate.now().plusDays(1) : monthEnd;
        return this.getDayWiseSalesOrders(monthBegin, monthEnd, warehouses);
    }

    public SortedSet<DayWiseSalesOrdersData> getDayWiseSalesOrdersLastMonth(List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1).minusMonths(1);
        YearMonth thisYearMonth = YearMonth.of(monthBegin.getYear(), monthBegin.getMonthValue());
        LocalDate monthEnd = thisYearMonth.atDay(LocalDate.now().getDayOfMonth()).plusDays(1);
        return this.getDayWiseSalesOrders(monthBegin, monthEnd, warehouses);
    }

    public int countOrdersByDateList(LocalDate startDate, LocalDate endDate, List<Warehouse> warehouses) {
        return _repo.countOrdersByDateListAndStatusAndWarehouseIn(startDate, endDate, SalesOrderStatus.getActiveCompatibleStatus(), warehouses);
    }

    public int countOrdersByDateListCurrentMonth(List<Warehouse> warehouses) {
        LocalDate monthBegin = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1);
        return _repo.countOrdersByDateListAndStatusAndWarehouseIn(monthBegin, monthEnd, SalesOrderStatus.getActiveCompatibleStatus(), warehouses);
    }

    public SalesOrder findByOrderNo(String orderNo) {
        return _repo.findByOrderNo(orderNo);
    }
}