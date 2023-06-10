package com.xor.holdall.utils;

import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.function.SerializableSupplier;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.inventory.inventoryrequest.InventoryRequest;
import com.xor.holdall.data.model.inventory.inventoryrequest.InventoryRequestFulfillmentStatus;
import com.xor.holdall.data.model.inventory.inventoryrequest.InventoryRequestItem;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.product.minimaldata.ProductGroupMinimalData;
import com.xor.holdall.data.model.product.minimaldata.ProductMinimalData;
import com.xor.holdall.data.model.promotions.PromotionalCoupon;
import com.xor.holdall.data.model.salesinvoice.SalesInvoice;
import com.xor.holdall.data.model.salesinvoice.SalesInvoiceMinimalData;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import com.xor.holdall.data.model.salesorder.SalesOrderRefundStatus;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteRefund;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderMinimalData;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderPackagingStatus;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderShippingStatus;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.salespackage.SalesOrderPackage;
import com.xor.holdall.data.model.salespackage.SalesOrderPackageItem;
import com.xor.holdall.data.model.salespackage.SalesOrderPackageStatus;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.roles.customer.CustomerRole;
import com.xor.holdall.data.model.user.warehouse.WarehouseUser;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.product.report.StockReportLineItem;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.vaadin.reports.PrintPreviewReport;

import javax.annotation.Nonnull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class EComAppUtils {
    public static String generateOTP(int len) {
        // Using numeric values
        String numbers = "0123456789";

        // Using random method
        Random rndm_method = new Random();

        char[] otp = new char[len];

        for (int i = 0; i < len; i++) {
            // Use of charAt() method : to get character value
            // Use of nextInt() as it is scanning the value as int
            otp[i] = numbers.charAt(rndm_method.nextInt(numbers.length()));
        }

        System.out.print("You OTP is : " + new String(otp));
        return new String(otp);
    }

    public static String getThemeByStatus(String prependTheme, SalesOrderRefundStatus status) {
        String result = prependTheme + " ";
        switch (status) {
            case COMPLETE_REFUND:
                result += "primary error";
                break;
            case PARTIAL_REFUND:
                result += "error";
                break;
            case NO_REFUND:
            default:
                break;
        }

        return result;
    }

    public static String getThemeByStatus(String prependTheme, SalesOrderStatus status) {
        String result = prependTheme + " ";
        switch (status) {
            case CANCELLED:
            case DELETED:
            case PAYMENT_FAILED:
            case PAYMENT_CANCELLED:
            case REJECTED:
                result += "primary error";
                break;
            case SHIPPED:
                result += "success";
                break;
            case DELIVERED:
            case PAYMENT_SUCCESS:
                result += "primary success";
                break;
            case APPROVED:
            case PROCESSING:
            case REQUEST_FOR_AMENDMENT:
            case DRAFT:
                result += "";
                break;
            case READY_FOR_DISPATCH:
                result += "primary";
                break;
            case ON_HOLD:
                result += "contrast";
                break;
            case PENDING_FOR_APPROVAL:
            case PENDING_PAYMENT:
                result += "contrast";
                break;
            default:
                break;

        }

        return result;
    }

    public static Double createTrimedDisplayAmount(Double amount) {
        if (amount.toString().indexOf('.') > 0) {
            var endIndex = amount.toString().indexOf('.') + 3;

            return Double.parseDouble(amount.toString().substring(0,
                    amount.toString().length() >= endIndex ? endIndex : amount.toString().length()));
        }

        return amount;
    }

    public static String convertUserRoleToHumanFriendly(String role) {
        switch (role) {
            case "ROLE_OTHER":
                return "Other";
            case "ROLE_ADMIN":
                return "Admin";
            case "ROLE_THIRD_PARTY_COMPANY_ADMIN":
                return "Company Admin";
            case "ROLE_CONTRIBUTOR":
                return "Contributor";
            case "ROLE_VIEWER":
                return "Viewer";
            case "ROLE_RM":
                return "Company User";
            case "ROLE_DEALER":
                return "Dealer";
            case "ROLE_RETAILER":
                return "Retailer";
            case "ROLE_EMPLOYEE":
                return "Employee";
        }

        return "NA";
    }

    public static String calculatePriceRange(ProductGroup product) {
        if (CollectionUtils.isEmpty(product.getVariations())) {
            return CommonUtils.formatToCurrency(product.getPrice().getPrice());
        }

        var minPrice = 0d;
        var maxPrice = 0d;

        Set<ProductVariation> variations = product.getVariations();
        for (ProductVariation productVariation : variations) {
            if (minPrice == 0 || minPrice > productVariation.getPrice().getPrice()) {
                minPrice = productVariation.getPrice().getPrice();
            }
        }

        for (ProductVariation productVariation : variations) {
            if (maxPrice == 0 || maxPrice < productVariation.getPrice().getPrice()) {
                maxPrice = productVariation.getPrice().getPrice();
            }
        }

        if (minPrice == maxPrice) {
            return CommonUtils.formatToCurrency(maxPrice);
        }

        return CommonUtils.formatToCurrency(minPrice) + " - " + CommonUtils.formatToCurrency(maxPrice);
    }

    public static String calculateSalePriceRange(ProductGroup product) {
        if (CollectionUtils.isEmpty(product.getVariations())) {
            return CommonUtils.formatToCurrency(product.getPrice().getPrice());
        }

        var minPrice = 0d;
        var maxPrice = 0d;

        Set<ProductVariation> variations = product.getVariations();
        for (ProductVariation productVariation : variations) {
            if (minPrice == 0 || minPrice > productVariation.getPrice().getPrice()) {
                minPrice = productVariation.getPrice().getPrice();
            }
        }

        for (ProductVariation productVariation : variations) {
            if (maxPrice == 0 || maxPrice < productVariation.getPrice().getPrice()) {
                maxPrice = productVariation.getPrice().getPrice();
            }
        }

        if (minPrice == maxPrice) {
            return CommonUtils.formatToCurrency(maxPrice);
        }

        return CommonUtils.formatToCurrency(minPrice) + " - " + CommonUtils.formatToCurrency(maxPrice);
    }

    public static LocalDateTime parseDTDCDatetoLocalDateTime(String date, String time) {
        if (StringUtils.isBlank(date)) {
            return null;
        }

        char[] dateArray = date.toCharArray();
        String day = "";
        String month = "";
        String year = "";

        for (int i = 0; i < dateArray.length; i++) {
            if (i < 2) {
                day += dateArray[i];
            } else if (i < 4) {
                month += dateArray[i];
            } else {
                year += dateArray[i];
            }
        }

        String finalDate = "";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if (time.contains(":")) {
            finalDate = year + "-" + month + "-" + day + " " + time;
        } else {
            char[] timeArray = time.toCharArray();

            String hh = "";
            String mm = "";

            for (int i = 0; i < timeArray.length; i++) {
                if (i < 2) {
                    hh += timeArray[i];
                } else {
                    mm += timeArray[i];
                }
            }

            finalDate = year + "-" + month + "-" + day + " " + hh + ":" + mm;
            formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        }

        return LocalDateTime.parse(finalDate, formatter);
    }

    public static LocalDate parseDTDCDatetoLocalDate(String date) {
        if (StringUtils.isBlank(date)) {
            return null;
        }

        char[] dateArray = date.toCharArray();
        String day = "";
        String month = "";
        String year = "";

        for (int i = 0; i < dateArray.length; i++) {
            if (i < 2) {
                day += dateArray[i];
            } else if (i < 4) {
                month += dateArray[i];
            } else {
                year += dateArray[i];
            }
        }

        String finalDate = year + "-" + month + "-" + day;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return LocalDate.parse(finalDate, formatter);
    }

    public static Page<ProductGroupMinimalData> convertGroupToMinDataPaged(Page<ProductGroup> page) {
        List<ProductGroupMinimalData> result = new ArrayList<>();

        for (ProductGroup productGroup : page) {
            result.add(new ProductGroupMinimalData(productGroup));
        }

        return new PageImpl<>(result, PageRequest.of(page.getNumber(), page.getSize()), result.size());
    }

    public static List<ProductGroupMinimalData> convertGroupToMinData(Collection<ProductGroup> toConvert, InventoryTransactionRepository transactionRepository, long warehouseId) {
        List<ProductGroupMinimalData> result = new ArrayList<>();

        for (ProductGroup productGroup : toConvert) {
            result.add(new ProductGroupMinimalData(productGroup, warehouseId, transactionRepository));
        }

        return result;
    }

    public static Page<ProductMinimalData> convertProductToMinData(Page<Product> page, InventoryTransactionRepository transactionRepository, long warehouseId) {
        var result = convertProductToMinData(page.getContent(), transactionRepository, warehouseId);
        return new PageImpl<>(result, PageRequest.of(page.getNumber(), page.getSize()), result.size());
    }

    public static List<ProductMinimalData> convertProductToMinData(List<Product> products, InventoryTransactionRepository transactionRepository, long warehouseId) {
        List<ProductMinimalData> result = new ArrayList<>();
        for (Product product : products) {
            result.add(new ProductMinimalData(product, warehouseId, transactionRepository));
        }

        return result;
    }


    public static List<SalesOrderMinimalData> convertSalesOrderToMinData(Collection<SalesOrder> toConvert) {
        List<SalesOrderMinimalData> result = new ArrayList<>();

        toConvert.forEach(so -> {
            result.add(new SalesOrderMinimalData(so));
        });

        return result;
    }

    public static SalesOrderMinimalData convertSalesOrderToMinData(SalesOrder toConvert) {
        return new SalesOrderMinimalData(toConvert);
    }

    public static List<SalesInvoiceMinimalData> convertSalesInvoiceToMinData(Collection<SalesInvoice> toConvert) {
        List<SalesInvoiceMinimalData> result = new ArrayList<>();

        toConvert.forEach(invoice -> {
            result.add(new SalesInvoiceMinimalData(invoice));
        });

        return result;
    }


    public static AppUser setupAppUserFromCustomer(Customer customer) {
        AppUser appUser = customer.getUserAccount();
        Objects.requireNonNull(appUser);

        appUser.setUsername(customer.getEmail());
        appUser.setFirstName(customer.getFirstName());
        appUser.setLastName(customer.getLastName());
        appUser.setRole(new HashSet<>(List.of(new CustomerRole())));
        appUser.setMobileNo(customer.getMobileNo());

        return appUser;
    }

    public static List<Warehouse> getCurrentUserWarehouses(WarehouseRepository warehouseRepository) {
        var currentUser = SecurityUtils.getCurrentAppUser();

        if (Objects.isNull(currentUser) || !(currentUser instanceof WarehouseUser)) {
            return CommonUtils.iterableToList(warehouseRepository.findAll());
        }

        return Collections.singletonList(((WarehouseUser) currentUser).getWarehouse());
    }

    public static Warehouse getCurrentWarehouseUserWarehouse(WarehouseRepository warehouseRepository) {
        var currentUser = SecurityUtils.getCurrentAppUser();

        if ((currentUser instanceof WarehouseUser)) {
            return ((WarehouseUser) currentUser).getWarehouse();
        }

        return null;
    }


    public static Customer getCurrentCustomer(CustomerRepository customerRepository) {
        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
        if (Objects.isNull(currentAppUser)) {
            return null;
        }

        return customerRepository.findByUserAccountId(currentAppUser.getId());
    }

    public static Product setAvailableInventoryToProduct(Product product, long warehouseId, InventoryTransactionRepository inventoryTransactionRepository) {
        if (Objects.isNull(product)) {
            return null;
        }
        product.setAvailableStock(EComAppUtils.getAvailableForSaleInventoryForProduct(product.getId(), warehouseId, inventoryTransactionRepository));
        return product;
    }

    public static List<ProductGroup> addInventoryToProductGroupPage(List<ProductGroup> data, WarehouseRepository warehouseRepository, InventoryTransactionRepository transactionRepository) {
        for (ProductGroup product : data) {
            var warehouseId = getWarehouseIdByIdSafe(warehouseRepository, -1);
            setAvailableInventoryToProductGroup(product, warehouseId, transactionRepository);
        }
        return data;
    }

    public static ProductGroup setAvailableInventoryToProductGroup(ProductGroup group, long warehouseId, InventoryTransactionRepository inventoryTransactionRepository) {
        if (Objects.isNull(group)) {
            return null;
        }

        if (CollectionUtils.isEmpty(group.getVariations())) {
            group.setAvailableStock(EComAppUtils.getAvailableForSaleInventoryForProduct(group.getId(), warehouseId, inventoryTransactionRepository));
        } else {

            for (ProductVariation variation : group.getVariations()) {
                variation.setAvailableStock(EComAppUtils.getAvailableForSaleInventoryForProduct(variation.getId(), warehouseId, inventoryTransactionRepository));
            }
        }

        return group;
    }

    public static List<Product> addInventoryToPage(List<Product> data, WarehouseRepository warehouseRepository, InventoryTransactionRepository transactionRepository) {
        return addInventoryToPage(data, warehouseRepository, transactionRepository, null);
    }

    public static List<Product> addInventoryToPage(List<Product> data, WarehouseRepository warehouseRepository, InventoryTransactionRepository transactionRepository, Warehouse warehouseFilter) {
        for (Product product : data) {
            double totalAvailableForSale = 0d;
            double totalCommitted = 0d;
            double totalSold = 0d;
            double totalStockInHand = 0d;
            double totalStockDamaged = 0d;
            double totalStockMissing = 0d;

            List<Warehouse> warehouses = new ArrayList<>();

            if (Objects.isNull(warehouseFilter)) {
                warehouses = getCurrentUserWarehouses(warehouseRepository);
            } else {
                warehouses.add(warehouseFilter);
            }

            for (Warehouse warehouse : warehouses) {
                if (Objects.isNull(warehouse)) {
                    continue;
                }

                var availableForSale = getAvailableForSaleInventoryForProduct(product.getId(), warehouse.getId(), transactionRepository);
                var damaged = getTotalDamagedInventoryForProduct(product.getId(), warehouse.getId(), transactionRepository, null, null);
                var missing = getTotalMissingInventoryForProduct(product.getId(), warehouse.getId(), transactionRepository, null, null);
                var committed = getTotalCommittedInventoryForProduct(product.getId(), warehouse.getId(), transactionRepository, null, null);
                var sold = getTotalOutwardInventoryForProduct(product.getId(), warehouse.getId(), transactionRepository, null, null);
                totalAvailableForSale += availableForSale;
                totalStockDamaged += damaged;
                totalStockMissing += missing;
                totalCommitted += committed;
                totalSold += sold;
                totalStockInHand += availableForSale + committed;
            }

            product.setAvailableStock(totalAvailableForSale);
            product.setCommittedStock(totalCommitted);
            product.setTotalSold(totalSold);
            product.setStockInHand(totalStockInHand);
            product.setStockDamaged(totalStockDamaged);
            product.setStockMissing(totalStockMissing);
        }

        return data;
    }

    public static double getStockOnHandInventoryForProduct(long productId, long warehouseId,
                                                           InventoryTransactionRepository inventoryTransactionRepository) {
        return getStockOnHandInventoryForProduct(productId, warehouseId, inventoryTransactionRepository, null, null);
    }

    public static double getStockOnHandInventoryForProduct(long productId, long warehouseId,
                                                           InventoryTransactionRepository inventoryTransactionRepository,
                                                           LocalDateTime startDate, LocalDateTime endDate) {
        double totalInward = getTotalInwardInventoryForProduct(productId, warehouseId, inventoryTransactionRepository, startDate, endDate);
        double totalOutward = getTotalOutwardInventoryForProduct(productId, warehouseId, inventoryTransactionRepository, startDate, endDate);
        double totalCommitted = getTotalCommittedInventoryForProduct(productId, warehouseId, inventoryTransactionRepository, startDate, endDate);

        return totalInward - totalOutward + totalCommitted;
    }

    public static double getAvailableForSaleInventoryForProduct(long productId, long warehouseId, InventoryTransactionRepository inventoryTransactionRepository) {
        return getAvailableForSaleInventoryForProduct(productId, warehouseId, inventoryTransactionRepository, null, null);
    }

    public static double getAvailableForSaleInventoryForProduct(long productId, long warehouseId, InventoryTransactionRepository inventoryTransactionRepository,
                                                                LocalDateTime startDate, LocalDateTime endDate) {
        double totalInward = getTotalInwardInventoryForProduct(productId, warehouseId, inventoryTransactionRepository, startDate, endDate);
        double totalOutward = getTotalOutwardInventoryForProduct(productId, warehouseId, inventoryTransactionRepository, startDate, endDate);
        double totalCommitted = getTotalCommittedInventoryForProduct(productId, warehouseId, inventoryTransactionRepository, startDate, endDate);

        return totalInward - totalOutward - totalCommitted;
    }

    public static double getTotalInwardInventoryForProduct(long productId, long warehouseId,
                                                           InventoryTransactionRepository inventoryTransactionRepository,
                                                           LocalDateTime startDate, LocalDateTime endDate) {
        if (Objects.isNull(startDate)) {
            startDate = CommonUtils.getStartDateFilter();
        }

        if (Objects.isNull(endDate)) {
            endDate = CommonUtils.getEndOfTheDay();
        }
        Double totalInward = inventoryTransactionRepository.getTotalQuantityForProductByWarehouseAndTransactionTypeInAndDate(productId, warehouseId,
                InventoryTransactionType.getAllInwardTypes(), startDate, endDate, ApprovalStatus.getActiveCompatibleStatus());
        totalInward = Objects.isNull(totalInward) ? 0 : totalInward;
        return totalInward;
    }

    public static double getTotalOutwardInventoryForProduct(long productId, long warehouseId, InventoryTransactionRepository inventoryTransactionRepository,
                                                            LocalDateTime startDate, LocalDateTime endDate) {
        if (Objects.isNull(startDate)) {
            startDate = CommonUtils.getStartDateFilter();
        }

        if (Objects.isNull(endDate)) {
            endDate = CommonUtils.getEndOfTheDay();
        }

        Double totalOutward = inventoryTransactionRepository.getTotalQuantityForProductByWarehouseAndTransactionTypeInAndDate(productId, warehouseId,
                InventoryTransactionType.getAllOutwardTypes(), startDate, endDate, ApprovalStatus.getActiveCompatibleStatus());
        totalOutward = Objects.isNull(totalOutward) ? 0 : totalOutward;
        return totalOutward;
    }

    public static double getTotalSoldInventoryForProduct(long productId, long warehouseId, InventoryTransactionRepository inventoryTransactionRepository,
                                                            LocalDateTime startDate, LocalDateTime endDate) {
        if (Objects.isNull(startDate)) {
            startDate = CommonUtils.getStartDateFilter();
        }

        if (Objects.isNull(endDate)) {
            endDate = CommonUtils.getEndOfTheDay();
        }

        Double totalOutward = inventoryTransactionRepository.getTotalQuantityForProductByWarehouseAndTransactionTypeInAndDate(productId, warehouseId,
                InventoryTransactionType.getAllOutwardTypes(), startDate, endDate, ApprovalStatus.getActiveCompatibleStatus());
        totalOutward = Objects.isNull(totalOutward) ? 0 : totalOutward;
        return totalOutward;
    }


    public static double getTotalCommittedInventoryForProduct(long productId, long warehouseId, InventoryTransactionRepository inventoryTransactionRepository,
                                                              LocalDateTime startDate, LocalDateTime endDate) {
        if (Objects.isNull(startDate)) {
            startDate = CommonUtils.getStartDateFilter();
        }

        if (Objects.isNull(endDate)) {
            endDate = CommonUtils.getEndOfTheDay();
        }

        Double totalCommitted = inventoryTransactionRepository.getTotalQuantityForProductByWarehouseAndTransactionTypeInAndDate(productId, warehouseId,
                InventoryTransactionType.getAllCommittedTypes(), startDate, endDate, ApprovalStatus.getActiveCompatibleStatus());
        Double totalCommittedReturned = inventoryTransactionRepository.getTotalQuantityForProductByWarehouseAndTransactionTypeInAndDate(productId, warehouseId,
                InventoryTransactionType.getAllCommittedReturnTypes(), startDate, endDate, ApprovalStatus.getActiveCompatibleStatus());
        totalCommitted = Objects.isNull(totalCommitted) ? 0 : totalCommitted;
        totalCommittedReturned = Objects.isNull(totalCommittedReturned) ? 0 : totalCommittedReturned;
        return totalCommitted - totalCommittedReturned;
    }

    public static double getTotalDamagedInventoryForProduct(long productId, long warehouseId,
                                                            InventoryTransactionRepository inventoryTransactionRepository,
                                                            LocalDateTime startDate, LocalDateTime endDate) {
        Double totalInward = inventoryTransactionRepository.getTotalQuantityForProductByWarehouseAndTransactionTypeInAndDate(productId, warehouseId,
                InventoryTransactionType.getAllDamagedTypes(), startDate, endDate, ApprovalStatus.getActiveCompatibleStatus());
        totalInward = Objects.isNull(totalInward) ? 0 : totalInward;
        return totalInward;
    }

    public static double getTotalReturnedInventoryForProduct(long productId, long warehouseId,
                                                            InventoryTransactionRepository inventoryTransactionRepository,
                                                            LocalDateTime startDate, LocalDateTime endDate) {
        Double totalInward = inventoryTransactionRepository.getTotalQuantityForProductByWarehouseAndTransactionTypeInAndDate(productId, warehouseId,
                InventoryTransactionType.getAllReturnTypes(), startDate, endDate, ApprovalStatus.getActiveCompatibleStatus());
        totalInward = Objects.isNull(totalInward) ? 0 : totalInward;
        return totalInward;
    }

    public static double getTotalMissingInventoryForProduct(long productId, long warehouseId,
                                                            InventoryTransactionRepository inventoryTransactionRepository,
                                                            LocalDateTime startDate, LocalDateTime endDate) {
        Double totalInward = inventoryTransactionRepository.getTotalQuantityForProductByWarehouseAndTransactionTypeInAndDate(productId, warehouseId,
                InventoryTransactionType.getAllMissingTypes(), startDate, endDate, ApprovalStatus.getActiveCompatibleStatus());
        totalInward = Objects.isNull(totalInward) ? 0 : totalInward;
        return totalInward;
    }

    public static long getWarehouseIdByIdSafe(WarehouseRepository warehouseRepository, long warehouseId) {
        Warehouse warehouse = null;
        if (warehouseRepository.count() <= 0) {
            return -1;
        } else if (warehouseRepository.count() == 1) {
            warehouse = CommonUtils.iterableToList(warehouseRepository.findAll()).get(0);
        } else {
            warehouse = warehouseRepository.findById(warehouseId).orElse(null);
        }

        return Objects.isNull(warehouse) ? -1 : warehouse.getId();
    }

    public static Warehouse getWarehouseByIdSafe(WarehouseRepository warehouseRepository, long warehouseId) {
        Warehouse warehouse = null;

        if (warehouseRepository.count() == 1) {
            warehouse = CommonUtils.iterableToList(warehouseRepository.findAll()).get(0);
        } else {
            warehouse = warehouseRepository.findById(warehouseId).orElse(null);
        }

        return warehouse;
    }

    public static OperationResult<PromotionalCoupon> isCouponValidForCurrentUser(PromotionalCoupon coupon,
                                                                                 SalesOrderRepository salesOrderRepository,
                                                                                 CustomerRepository customerRepository) {
        if (Objects.isNull(coupon)) {
            return OperationResult.error("Sorry coupon code is not valid!");
        }

        boolean startDateValid = true;
        boolean endDateValid = true;
        var nowDate = LocalDate.now();
        if (Objects.nonNull(coupon.getStartDate())) {
            startDateValid = nowDate.isAfter(coupon.getStartDate()) || nowDate.isEqual(coupon.getStartDate());
        }

        if (Objects.nonNull(coupon.getEndDate())) {
            endDateValid = nowDate.isBefore(coupon.getEndDate()) || nowDate.isEqual(coupon.getEndDate());
        }

        if (!startDateValid) {
            return OperationResult.error("Sorry this offer is not applicable yet!");
        }

        if (!endDateValid) {
            return OperationResult.error("Sorry this coupon is already expired!");
        }

        if (coupon.getMaxUsage() > 0) {
            Long totalApplied = salesOrderRepository.countAllByCouponAppliedAndOrderStatusIn(coupon.getCouponCode(), SalesOrderStatus.getActiveCompatibleStatus());
            totalApplied = Objects.isNull(totalApplied) ? 0 : totalApplied;

            if (totalApplied >= coupon.getMaxUsage()) {
                return OperationResult.error("Sorry this coupon was available for first " + coupon.getMaxUsage() + " customers only");
            }
        }


        if (!SecurityUtils.isUserLoggedIn()) {
            if (coupon.isAllCustomers()) {
                return OperationResult.ok(coupon);
            } else {
                return OperationResult.error("You are not logged in, Please login to use coupon");
            }
        }

        var customer = EComAppUtils.getCurrentCustomer(customerRepository);
        if (Objects.isNull(customer)) {
            return OperationResult.error("Invalid customer!");
        }

        if (coupon.isNewCustomerOnly()) {
            var orders = salesOrderRepository.findAllByCustomerIdAndOrderStatusInOrderByCreationDateDesc(customer.getId(), SalesOrderStatus.getActiveCompatibleStatus());
            if (CollectionUtils.isEmpty(orders)) {
                return OperationResult.ok(coupon);
            } else {
                return OperationResult.error("Sorry offer is applicable to new customers only!");
            }
        }

        Long ordersForCouponByCurrentUser = salesOrderRepository.countAllByCouponAppliedAndCustomerIdAndOrderStatusIn(coupon.getCouponCode(), customer.getId(), SalesOrderStatus.getActiveCompatibleStatus());
        ordersForCouponByCurrentUser = Objects.isNull(ordersForCouponByCurrentUser) ? 0 : ordersForCouponByCurrentUser;

        if (ordersForCouponByCurrentUser > 0) {
            return OperationResult.error("Sorry you have already used this coupon!");
        }

        if (coupon.isAllCustomers()) {
            return OperationResult.ok(coupon);
        }

        if (CollectionUtils.isNotEmpty(coupon.getCustomers())) {
            if (coupon.getCustomers().contains(customer)) {
                return OperationResult.ok(coupon);
            }
        }

        return OperationResult.error("Sorry coupon is not applicable to your account!");
    }

    public static double calculateSalesOrderPaymentTotalRefundedAmount(SalesOrder order) {
        double totalRefundAmount = 0d;
        var refunds = order.getOrderPaymentRefunds();
        for (CustomerPaymentRefund refund : refunds) {
            totalRefundAmount += refund.getRefundAmount();
        }

        return totalRefundAmount;
    }

    public static double calculateSalesOrderCreditTotalRefundedAmount(SalesOrder order) {
        double totalRefundAmount = 0d;
        var refunds = order.getOrderCreditNotesRefunds();
        for (CreditNoteRefund refund : refunds) {
            totalRefundAmount += refund.getRefundAmount();
        }

        return totalRefundAmount;
    }

    public static double calculateTotalRefundAmount(SalesOrder order) {
        return EComAppUtils.calculateSalesOrderPaymentTotalRefundedAmount(order) + EComAppUtils.calculateSalesOrderCreditTotalRefundedAmount(order);
    }

    public static double calculateSalesInvoicePaymentTotalRefundedAmount(SalesInvoice invoice) {
        double totalRefundAmount = 0d;
        var refunds = invoice.getOrderPaymentRefunds();
        for (CustomerPaymentRefund refund : refunds) {
            totalRefundAmount += refund.getRefundAmount();
        }

        return totalRefundAmount;
    }

    public static double calculateSalesInvoiceCreditTotalRefundedAmount(SalesInvoice invoice) {
        double totalRefundAmount = 0d;
        var refunds = invoice.getOrderCreditNotesRefunds();
        for (CreditNoteRefund refund : refunds) {
            totalRefundAmount += refund.getRefundAmount();
        }

        return totalRefundAmount;
    }

    public static double calculateSalesInvoiceTotalRefundAmount(SalesInvoice invoice) {
        return EComAppUtils.calculateSalesInvoicePaymentTotalRefundedAmount(invoice) + EComAppUtils.calculateSalesInvoiceCreditTotalRefundedAmount(invoice);
    }

    public static SalesOrderPackagingStatus getPackagingStatusFromOrder(SalesOrder order) {
        boolean allItemsPackaged = true;

        if (CollectionUtils.isEmpty(order.getPackages())) {
            return SalesOrderPackagingStatus.NOT_PACKAGED;
        }

        for (SalesOrderItem salesOrderItem : order.getItems()) {
            double quantityPackaged = 0d;
            for (SalesOrderPackage salesOrderPackage : order.getPackages()) {
                for (SalesOrderPackageItem salesOrderPackageItem : salesOrderPackage.getItems()) {
                    if (Objects.equals(salesOrderPackageItem.getSoItem().getId(), salesOrderItem.getId())) {
                        quantityPackaged += salesOrderPackageItem.getQuantity();
                    }
                }
            }

            if (quantityPackaged < (salesOrderItem.getQuantity() - salesOrderItem.getQuantityRefunded())) {
                allItemsPackaged = false;
                break;
            }
        }

        return allItemsPackaged ? SalesOrderPackagingStatus.PACKAGED : SalesOrderPackagingStatus.PARTIALLY_PACKAGED;
    }

    public static SalesOrderShippingStatus getShippingStatusFromOrder(SalesOrder order) {
        boolean allPackagesShipped = true;
        boolean partiallyShipped = false;

        if (CollectionUtils.isEmpty(order.getPackages())) {
            return SalesOrderShippingStatus.NOT_SHIPPED;
        }

        for (SalesOrderPackage salesOrderPackage : order.getPackages()) {
            if (Objects.equals(salesOrderPackage.getStatus(), SalesOrderPackageStatus.PACKAGED)) {
                allPackagesShipped = false;
            } else {
                partiallyShipped = true;
            }
        }

        return allPackagesShipped ? SalesOrderShippingStatus.SHIPPED : partiallyShipped ? SalesOrderShippingStatus.PARTIALLY_SHIPPED : SalesOrderShippingStatus.NOT_SHIPPED;
    }

    public static InventoryRequestFulfillmentStatus getFulfillmentStatusForInventoryRequest(@Nonnull InventoryRequest request, long warehouseId, InventoryTransactionRepository transactionRepository) {
        boolean allAvailable = true;
        boolean allNotAvailable = true;
        for (InventoryRequestItem inventoryRequestItem : request.getInventoryRequestItems()) {
            double availableForSaleInventory = EComAppUtils.getAvailableForSaleInventoryForProduct(inventoryRequestItem.getProduct().getId(), warehouseId, transactionRepository);
            inventoryRequestItem.setCurrentAvailableStock(availableForSaleInventory);
            if (availableForSaleInventory < inventoryRequestItem.getQuantity()) {
                allAvailable = false;
            } else {
                allNotAvailable = false;
            }
        }

        return allAvailable ? InventoryRequestFulfillmentStatus.CAN_BE_FULFILLED : allNotAvailable ? InventoryRequestFulfillmentStatus.CAN_NOT_BE_FULFILLED : InventoryRequestFulfillmentStatus.CAN_BE_PARTIALLY_FULFILLED;
    }

    public static <T extends AbstractEntity> void initJasperExportButtons(Div container,
                                                                          boolean removeAllBeforeAdding,
                                                                          PrintPreviewReport<T> report,
                                                                          SerializableSupplier<List<? extends T>> itemsSupplier) {
        if (removeAllBeforeAdding) {
            container.removeAll();
        }

        for (PrintPreviewReport.Format format : PrintPreviewReport.Format.values()) {
            if (format.equals(PrintPreviewReport.Format.ODT) ||
                    format.equals(PrintPreviewReport.Format.RTF) ||
                    format.equals(PrintPreviewReport.Format.DOCX) ||
                    format.equals(PrintPreviewReport.Format.PPTX)) {
                continue;
            }
            Anchor anchor = new Anchor(report.getStreamResource("current-stock-report." + format.name().toLowerCase(), itemsSupplier, format), format.name());
            anchor.getElement().setAttribute("download", true);
            anchor.addClassNames("bg-primary", "font-m", "px-l", "py-s", "text-primary-contrast", "rounded-s");
            container.add(anchor);
        }
    }


    public static List<StockReportLineItem> convertToStockReportItem(List<Product> data,
                                                                     WarehouseRepository warehouseRepository,
                                                                     InventoryTransactionRepository transactionRepository,
                                                                     Warehouse warehouseFilter, LocalDateTime startDate, LocalDateTime endDate) {
        boolean nullStartDate = false;
        if (Objects.isNull(startDate)) {
            startDate = CommonUtils.getStartDateFilter();
            nullStartDate = true;
        }

        if (Objects.isNull(endDate)) {
            endDate = CommonUtils.getEndOfTheDay();
        }

        List<StockReportLineItem> stockReportData = new ArrayList<>();
        for (Product product : data) {
            double totalOpening = 0d;
            double totalAvailableForSale = 0d;
            double totalCommitted = 0d;
            double totalSold = 0d;
            double totalStockInHand = 0d;
            double totalStockDamaged = 0d;
            double totalStockMissing = 0d;
            double totalReturned = 0d;

            List<Warehouse> warehouses = new ArrayList<>();

            if (Objects.isNull(warehouseFilter)) {
                warehouses = getCurrentUserWarehouses(warehouseRepository);
            } else {
                warehouses.add(warehouseFilter);
            }

            for (Warehouse warehouse : warehouses) {
                if (Objects.isNull(warehouse)) {
                    continue;
                }


                var openingStock = 0d;
                if (nullStartDate) {
                    openingStock = transactionRepository.getTotalQuantityForProductByWarehouseAndTransactionTypeInAndDate(product.getId(), warehouse.getId(),
                            List.of(InventoryTransactionType.INVENTORY_INWARD_OPENING), startDate, endDate, ApprovalStatus.getActiveCompatibleStatus());
                } else {
                    openingStock = getStockOnHandInventoryForProduct(product.getId(), warehouse.getId(),
                            transactionRepository, CommonUtils.getStartDateFilter(),
                            startDate.minusDays(1L).withHour(23).withMinute(59).withSecond(59));
                }

                var returned = getTotalReturnedInventoryForProduct(product.getId(), warehouse.getId(), transactionRepository, startDate, endDate);
                var damaged = getTotalDamagedInventoryForProduct(product.getId(), warehouse.getId(), transactionRepository, startDate, endDate);
                var missing = getTotalMissingInventoryForProduct(product.getId(), warehouse.getId(), transactionRepository, startDate, endDate);
                var committed = getTotalCommittedInventoryForProduct(product.getId(), warehouse.getId(), transactionRepository, startDate, endDate);
                var sold = getTotalSoldInventoryForProduct(product.getId(), warehouse.getId(), transactionRepository, startDate, endDate);
                var outward = getTotalOutwardInventoryForProduct(product.getId(), warehouse.getId(), transactionRepository, startDate, endDate);

                var availableForSale = openingStock - damaged - missing - totalCommitted - outward + returned;
                totalOpening += openingStock;
                totalAvailableForSale += availableForSale;
                totalStockDamaged += damaged;
                totalStockMissing += missing;
                totalCommitted += committed;
                totalSold += sold;
                totalReturned += returned;
                totalStockInHand += availableForSale + committed;
            }

            var reportData = new StockReportLineItem();
            reportData.setProductName(product.getName());
            reportData.setProductSku(product.getSku());
            reportData.setOpening(totalOpening);
            reportData.setTotalAvailableForSale(totalAvailableForSale);
            reportData.setTotalReturned(totalReturned);
            reportData.setTotalSold(totalSold);
            reportData.setTotalStockInHand(totalStockInHand);
            reportData.setTotalStockDamaged(totalStockDamaged);
            reportData.setTotalStockMissing(totalStockMissing);

            stockReportData.add(reportData);
        }

        return stockReportData;
    }
}