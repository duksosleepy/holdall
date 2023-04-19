package com.xor.holdall.data.excel;

import com.ibm.icu.math.BigDecimal;
import com.vaadin.flow.component.UI;
import com.xor.groundwork.commons.utils.CalendarConverter;
import com.xor.groundwork.commons.utils.FormattingUtils;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.postal.PostalState;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import com.xor.holdall.data.model.salesorder.SalesOrderRefundStatus;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.repository.product.ProductGroupRepository;
import com.xor.holdall.data.service.salesorder.SalesOrderFilters;
import com.xor.holdall.data.service.user.customer.CustomerFilters;
import com.xor.holdall.data.service.user.customer.CustomerService;
import com.xor.vaadinstarter.utils.StarterConstants;
import com.xor.vaadinstarter.vsworker.VSWorker;
import com.xor.vaadinstarter.vsworker.VSWorkerTask;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

@Service
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class ReportExcelWriter extends VSWorker {
    private static final long serialVersionUID = -425886398936711103L;

    private static final String headerOrderDate = "Order Date";
    private static final String headerCustomerType = "Role";
    private static final String headerOrderId = "Order ID";
    private static final String headerName = "Customer Name";
    private static final String headerProductCategory = "Product Category";
    private static final String headerSKU = "SKU";
    private static final String headerProductName = "Product Name";
    private static final String headerQuantity = "Quantity";
    private static final String headerProductRate = "Total Rate";
    private static final String headerTotalOrderAmount = "Total Amount";
    private static final String headerSellingRate = "Selling Rate";
    private static final String headerSellingAmount = "Selling Amount";
    private static final String headerFinolexRate = "Finolex Rate";
    private static final String headerFinolexAmount = "Finolex Amount";
    private static final String headerTaxPercent = "Tax Percent";
    private static final String headerTotalCGST = "Total CGST";
    private static final String headerTotalSGST = "Total SGST";
    private static final String headerTotalIGST = "Total IGST";
    private static final String headerShippingTax = "Shipping Tax";
    private static final String headerTotalTax = "Total Tax";
    private static final String headerShipping = "Total Shipping";
    private static final String headerOrderTotal = "Order Total";
    private static final String headerCustomerMobile = "Mobile No";
    private static final String headerEmail = "Email";
    private static final String headerBillingAddress = "Billing Address";
    private static final String headerBillingCity = "Billing City";
    private static final String headerBillingState = "Billing State";
    private static final String headerBillingPincode = "Billing Pincode";
    private static final String headerBillingCountry = "Billing Country";
    private static final String headerBillingPhone = "Billing Phone";
    private static final String headerShippingAddress = "Shipping Address";
    private static final String headerShippingCity = "Shipping City";
    private static final String headerShippingState = "Shipping State";
    private static final String headerShippingPincode = "Shipping Pincode";
    private static final String headerShippingCountry = "Shipping Country";
    private static final String headerShippingPhone = "Shipping Phone";
    private static final String headerGSTNo = "GST Number";
    private static final String headerCompanyName = "Company Name";
    private static final String headerTransactionId = "Online Payment Reference";
    private static final String headerSalesOrderNo = "Sales Order No";
    private static final String headerInvoiceNo = "Invoice No";
    private static final String headerInvoiceDate = "Invoice Date";

    private String defaultPath = StarterConstants.UPLOAD_FILES_DIRECTORY;
    // private String defaultPath = "/Users/shantanubhosale/Downloads/";

    public ReportExcelWriter() {
        super(UI.getCurrent());
    }

    @Override
    public boolean isIndeterminate() {
        return false;
    }

    @Override
    public String getTaskTitle() {
        return "Generating report and exporting data, Please wait...";
    }

    @Override
    public String getErrorTitle() {
        return "Some unexpected error occurred while exporting data, please contact software adminstrator for further assistance";
    }

    @VSWorkerTask
    public String salesOrderReportExcelExport(SalesOrderFilters filters,
                                              AbstractEntityFilterableCrudService<? extends SalesOrder, SalesOrderFilters> service) {
        updateProgress(0d, "Starting Export...");
        String fileName = "report_output"
                + (Calendar.getInstance().getTimeInMillis() + "." + XSSFWorkbookType.XLSX.getExtension());
        String finalPath = (defaultPath != null) ? (defaultPath + fileName)
                : ("/app_uploads/" + fileName);

        System.out.println("Final Path from report writer >>> " + finalPath);

        updateProgress(2d, "Creating workbook..");
        XSSFWorkbook wb = null;
        try {
            File file = new File(finalPath);
            if (!file.exists()) {
                file.createNewFile();
            }

            wb = new XSSFWorkbook(XSSFWorkbookType.XLSX);
            XSSFSheet newSheet = wb.createSheet("REPORT_DATA");
            XSSFCellStyle cellStyle = wb.createCellStyle();

            var filterEndDate = filters.getEndDateFilter();
            filterEndDate = Objects.isNull(filterEndDate) ? LocalDate.now() : filterEndDate;

            updateProgress(10d, "Fetching report data..");
            List<? extends SalesOrder> result = service.findAnyMatchingByFilter(Optional.of(filters));
            updateProgress(20d, "Done fetching report data found " + result.size() + " records.");
            int rownum = 5;

            Double progress = 20d;
            int totalRecords = result.size();
            Double oneItemValue = 80d / result.size();
            int recordCount = 1;
            for (SalesOrder salesOrder : result) {
                Set<SalesOrderItem> soItems = salesOrder.getItems();
                var refundTax = salesOrder.calculateTotalRefundTax();
                var orderTotal = salesOrder.getTotalAmount() - salesOrder.getRefundedAmount();
                var totalTax = (salesOrder.getTotalTax() - refundTax);

                boolean addedOrderTotal = false;
                for (SalesOrderItem item : soItems) {
                    Product product = item.getVariation() == null ? item.getProduct() : item.getVariation();
                    progress += oneItemValue;
                    updateProgress(progress, "exported " + (recordCount++) + " of " + totalRecords);
                    Row currentRow = newSheet.createRow(rownum++);
                    int cellIndex = 1;
                    Double finalQuantity = item.getQuantity() - item.getRefundedQuantity();

                    Double discountAmount = item.getPrice() * (item.getDiscount() / 100);
                    Double sellingRate = (item.getPrice() - discountAmount);
                    Double totalSellingAmount = sellingRate * finalQuantity;
                    Double totalFinolexAmount = discountAmount * finalQuantity;

                    Double tax = (item.getTax());

                    Double cGST = (item.getTax()) / 2;
                    Double sGST = (item.getTax()) / 2;
                    Double iGST = item.getTax();

                    if (salesOrder.getBillingAddress() != null
                            && !Objects.equals(PostalState.MAHARASHTRA, salesOrder.getBillingAddress().getState())) {
                        cGST = 0d;
                        sGST = 0d;
                    } else {
                        iGST = 0d;
                    }

                    String paymentInfo = "NA";
                    if (salesOrder.getOrderStatus() == SalesOrderStatus.PROCESSING ||
                            salesOrder.getOrderStatus() == SalesOrderStatus.READY_FOR_DISPATCH
                            || salesOrder.getOrderStatus() == SalesOrderStatus.SHIPPED
                            || salesOrder.getOrderStatus() == SalesOrderStatus.DELIVERED) {
                        paymentInfo = salesOrder.getPaymentInfo().getRazorPayPaymentId();
                    }

                    String shipmentCarrier = "NA";
                    String shipmentDate = "NA";
                    String shipmentTrackingNo = "NA";
                    if (salesOrder.getOrderStatus() == SalesOrderStatus.SHIPPED
                            || salesOrder.getOrderStatus() == SalesOrderStatus.DELIVERED) {
                        shipmentCarrier = salesOrder.getShippingDetails().getCarrier().getName();
                        shipmentDate = FormattingUtils.getFullDate(salesOrder.getShippingDetails().getShipmentDate());
                        shipmentTrackingNo = salesOrder.getShippingDetails().getTrackingNo();
                    }

                    Double totalCGST = totalSellingAmount * (cGST / 100);
                    Double totalSGST = totalSellingAmount * (sGST / 100);
                    Double totalIGST = totalSellingAmount * (iGST / 100);

                    Double totalShipping = (Objects.equals(salesOrder.getRefundStatus(),
                            SalesOrderRefundStatus.COMPLETE_REFUND) ? 0
                            : salesOrder.getTotalShpping());

                    Double shippingTax = 0d;
                    if (salesOrder.getBillingAddress() != null
                            && Objects.equals(PostalState.MAHARASHTRA, salesOrder.getBillingAddress().getState())) {
                        var shippingCGST = Math.round((totalShipping * (0.09)) * 100) / 100d;
                        var shippingSGST = Math.round((totalShipping * (0.09)) * 100) / 100d;

                        shippingTax = shippingCGST + shippingSGST;
                    } else {
                        shippingTax += totalShipping * (0.18);
                    }

                    String gstNo = (salesOrder.getCustomer().getParentBusiness() != null)
                            ? (salesOrder.getCustomer()).getParentBusiness().getGstNo()
                            : "NA";

                    String companyName = (salesOrder.getCustomer().getParentBusiness() != null)
                            ? (salesOrder.getCustomer()).getParentBusiness().getTradeName()
                            : "NA";

                    String status = (salesOrder.isCompleted()
                            && CalendarConverter.localDateToLocalDateTime(filterEndDate.plusDays(1))
                            .isBefore(salesOrder.getShippingDetails().getShipmentDate()))
                            ? (Objects.nonNull(salesOrder.getInvoiceDate())
                            && filterEndDate.plusDays(1).isBefore(salesOrder.getInvoiceDate()))
                            ? SalesOrderStatus.READY_FOR_DISPATCH.getDisplayName()
                            : SalesOrderStatus.PROCESSING.getDisplayName()
                            : salesOrder.getOrderStatus().getDisplayName();

                    String salesOrderNo = StringUtils.isNotBlank(salesOrder.getExternalSalesOrderNumber())
                            ? salesOrder.getExternalSalesOrderNumber()
                            : "NA";

                    String invoiceNo = StringUtils.isNotBlank(salesOrder.getInvoiceNumber())
                            ? salesOrder.getInvoiceNumber()
                            : "NA";

                    String invoiceDate = Objects.nonNull(salesOrder.getInvoiceDate())
                            ? CalendarConverter.localDateInString(salesOrder.getInvoiceDate())
                            : "NA";

                    writeValue(wb, FormattingUtils.getFullDate(salesOrder.getOrderDate()), currentRow,
                            cellIndex++, cellStyle);
                    writeValue(wb, status, currentRow,
                            cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getCustomer().getRoles(), currentRow, cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getOrderNo(), currentRow,
                            cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getCustomer().getName(), currentRow, cellIndex++, cellStyle);
                    writeValue(wb, product.getCategoryStr(), currentRow, cellIndex++, cellStyle);
                    writeValue(wb, product.getSku(), currentRow, cellIndex++, cellStyle);
                    writeValue(wb, product.getName(), currentRow, cellIndex++, cellStyle);
                    writeValueDouble(wb, finalQuantity, currentRow, cellIndex++, cellStyle);
                    writeValueDouble(wb, item.getPrice(), currentRow, cellIndex++, cellStyle);
                    writeValueDouble(wb, (finalQuantity * item.getPrice()), currentRow, cellIndex++, cellStyle);
                    writeValueDouble(wb, sellingRate, currentRow, cellIndex++, cellStyle);
                    writeValueDouble(wb, totalSellingAmount, currentRow,
                            cellIndex++, cellStyle);
                    writeValueDouble(wb, discountAmount, currentRow, cellIndex++, cellStyle);
                    writeValueDouble(wb, totalFinolexAmount, currentRow, cellIndex++, cellStyle);
                    writeValueDouble(wb, tax, currentRow, cellIndex++, cellStyle);
                    writeValueDouble(wb, totalCGST, currentRow, cellIndex++, cellStyle);
                    writeValueDouble(wb, totalSGST, currentRow, cellIndex++, cellStyle);
                    writeValueDouble(wb, totalIGST, currentRow, cellIndex++, cellStyle);

                    if (!addedOrderTotal) {
                        writeValueDouble(wb, shippingTax, currentRow, cellIndex++, cellStyle);
                        writeValueDouble(wb, totalTax, currentRow, cellIndex++, cellStyle);
                        writeValueDouble(wb, totalShipping, currentRow, cellIndex++, cellStyle);
                        writeValueDouble(wb, orderTotal, currentRow, cellIndex++, cellStyle);

                    } else {
                        writeValue(wb, "-", currentRow, cellIndex++, cellStyle);
                        writeValue(wb, "-", currentRow, cellIndex++, cellStyle);
                        writeValue(wb, "-", currentRow, cellIndex++, cellStyle);
                        writeValue(wb, "-", currentRow, cellIndex++, cellStyle);
                    }

                    writeValue(wb, salesOrder.getCustomer().getMobileNo(), currentRow, cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getCustomer().getUsername(), currentRow, cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getBillingAddressLines(), currentRow, cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getBillingAddress().getCity(), currentRow, cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getBillingAddress().getState().getDisplayName(), currentRow,
                            cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getBillingAddress().getPin(), currentRow, cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getBillingAddress().getState().getCountry().getDisplayName(),
                            currentRow,
                            cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getBillingAddress().getAddressPhoneNoSafe(), currentRow,
                            cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getShippingAddressLines(), currentRow, cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getShippingAddress().getCity(), currentRow, cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getShippingAddress().getState().getDisplayName(), currentRow,
                            cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getShippingAddress().getPin(), currentRow, cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getShippingAddress().getState().getCountry().getDisplayName(),
                            currentRow,
                            cellIndex++, cellStyle);
                    writeValue(wb, salesOrder.getShippingAddress().getAddressPhoneNoSafe(), currentRow,
                            cellIndex++, cellStyle);
                    writeValue(wb, gstNo, currentRow, cellIndex++, cellStyle);
                    writeValue(wb, companyName, currentRow, cellIndex++, cellStyle);
                    writeValue(wb, paymentInfo, currentRow, cellIndex++, cellStyle);
                    writeValue(wb, shipmentDate, currentRow, cellIndex++, cellStyle);
                    writeValue(wb, shipmentCarrier, currentRow, cellIndex++, cellStyle);
                    writeValue(wb, shipmentTrackingNo, currentRow, cellIndex++, cellStyle);
                    writeValue(wb, salesOrderNo, currentRow, cellIndex++, cellStyle);
                    writeValue(wb, invoiceNo, currentRow, cellIndex++, cellStyle);
                    writeValue(wb, invoiceDate, currentRow, cellIndex++, cellStyle);

                    addedOrderTotal = true;
                }
            }

            int cellIndex = 1;

            XSSFRow headerRow1 = newSheet.createRow(2);
            XSSFRow headerRow3 = newSheet.createRow(4);

            writeValue(wb, getHeaderFont(wb), filters.gerFilterDescription(), headerRow1, 4, cellStyle);

            writeValue(wb, getHeaderFont(wb, 16), headerOrderDate, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Order Status", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerCustomerType, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerOrderId, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerName, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerProductCategory, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerSKU, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerProductName, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerQuantity, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerProductRate, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerTotalOrderAmount, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerSellingRate, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerSellingAmount, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerFinolexRate, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerFinolexAmount, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerTaxPercent, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerTotalCGST, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerTotalSGST, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerTotalIGST, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerShippingTax, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerTotalTax, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerShipping, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerOrderTotal, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerCustomerMobile, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerEmail, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerBillingAddress, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerBillingCity, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerBillingState, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerBillingPincode, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerBillingCountry, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerBillingPhone, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerShippingAddress, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerShippingCity, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerShippingState, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerShippingPincode, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerShippingCountry, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerShippingPhone, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerGSTNo, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerCompanyName, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerTransactionId, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Dispatch Date", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Carrier", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Tracking No", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerSalesOrderNo, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerInvoiceNo, headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), headerInvoiceDate, headerRow3, cellIndex++, cellStyle);

            for (int i = 1; i <= 46; i++) {
                newSheet.autoSizeColumn(i);
            }

            updateProgress(90d, "Done exporting data, preparing download...");
            System.out.println("Done exporting data, writing file");
            wb.write(new FileOutputStream(file));
            updateProgress(100d, "Data Exported!!");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return finalPath;
    }

    @VSWorkerTask
    public String customerReportExcelExport(CustomerFilters filter,
                                            CustomerService service) {
        updateProgress(0d, "Starting Export...");
        String fileName = "report_output"
                + (Calendar.getInstance().getTimeInMillis() + "." + XSSFWorkbookType.XLSX.getExtension());
        String finalPath = (defaultPath != null) ? (defaultPath + fileName)
                : ("/app_uploads/" + fileName);

        System.out.println("Final Path from report writer >>> " + finalPath);

        updateProgress(2d, "Creating workbook..");
        XSSFWorkbook wb = null;
        try {
            File file = new File(finalPath);
            if (!file.exists()) {
                file.createNewFile();
            }

            wb = new XSSFWorkbook(XSSFWorkbookType.XLSX);
            XSSFSheet newSheet = wb.createSheet("REPORT_DATA");
            XSSFCellStyle cellStyle = wb.createCellStyle();

            updateProgress(10d, "Fetching report data..");
            List<? extends Customer> result = service.findAnyMatching(Optional.of(filter));
            updateProgress(20d, "Done fetching report data found " + result.size() + " records.");
            int rownum = 5;

            Double progress = 20d;
            int totalRecords = result.size();
            Double oneItemValue = 80d / result.size();
            int recordCount = 1;
            for (Customer customer : result) {
                progress += oneItemValue;
                updateProgress(progress, "exported " + (recordCount++) + " of " + totalRecords);
                Row currentRow = newSheet.createRow(rownum++);
                int cellIndex = 1;

                String gstNo = customer.getParentBusiness() != null
                        ? customer.getParentBusiness().getGstNo()
                        : "NA";

                String businessName = customer.getParentBusiness() != null
                        ? customer.getParentBusiness().getTradeName()
                        : "NA";

                var billingAddress = customer.getParentBusiness() != null
                        ? customer.getParentBusiness().getBillingAddress()
                        : customer.getBillingAddress();

                writeValue(wb, FormattingUtils.getFullDate(customer.getCreationDate()), currentRow,
                        cellIndex++, cellStyle);
                writeValue(wb, customer.getRoles(), currentRow, cellIndex++, cellStyle);
                writeValue(wb, customer.getFirstName(), currentRow, cellIndex++, cellStyle);
                writeValue(wb, customer.getLastName(), currentRow, cellIndex++, cellStyle);
                writeValue(wb, customer.getUsername(), currentRow, cellIndex++, cellStyle);
                writeValue(wb, customer.getMobileNo(), currentRow, cellIndex++, cellStyle);
                writeValue(wb, getSafeString(billingAddress.getAddressAttention(), "-"), currentRow, cellIndex++,
                        cellStyle);
                writeValue(wb, getSafeString(billingAddress.getAddressPhoneNo(), "-"), currentRow, cellIndex++,
                        cellStyle);
                writeValue(wb, getSafeString(billingAddress.getAddressLine1(), "-"), currentRow, cellIndex++,
                        cellStyle);
                writeValue(wb, getSafeString(billingAddress.getAddressLine2(), "-"), currentRow, cellIndex++,
                        cellStyle);
                writeValue(wb, getSafeString(billingAddress.getLandmark(), "-"), currentRow, cellIndex++,
                        cellStyle);
                writeValue(wb, getSafeString(billingAddress.getCity(), "-"), currentRow, cellIndex++,
                        cellStyle);
                writeValue(wb, getSafeString(billingAddress.getState().getDisplayName(), "-"), currentRow, cellIndex++,
                        cellStyle);
                writeValue(wb, getSafeString(billingAddress.getPin(), "-"), currentRow, cellIndex++,
                        cellStyle);
                writeValue(wb, businessName, currentRow, cellIndex++, cellStyle);
                writeValue(wb, gstNo, currentRow, cellIndex++, cellStyle);
            }

            int cellIndex = 1;

            XSSFRow headerRow1 = newSheet.createRow(2);
            XSSFRow headerRow3 = newSheet.createRow(4);

            writeValue(wb, getHeaderFont(wb), filter.toString(), headerRow1, 4, cellStyle);

            writeValue(wb, getHeaderFont(wb, 16), "Registration Date", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Role", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "First Name", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Last Name", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Email", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Mobile No", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Address Attention", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Address Phone No", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Address Line 1", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Address Line 2", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Landmark", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "City", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "State", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Pin Code", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Billing Name", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "GST No", headerRow3, cellIndex++, cellStyle);

            for (int i = 1; i <= 17; i++) {
                newSheet.autoSizeColumn(i);
            }

            updateProgress(90d, "Done exporting data, preparing download...");
            System.out.println("Done exporting data, writing file");
            wb.write(new FileOutputStream(file));
            updateProgress(100d, "Data Exported!!");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return finalPath;

    }

    @VSWorkerTask
    public String productReportExcelExport(String filter,
                                           AbstractEntityFilterableCrudService<? extends Product, String> service, ProductGroupRepository groupRepo) {
        updateProgress(0d, "Starting Export...");
        String fileName = "report_output"
                + (Calendar.getInstance().getTimeInMillis() + "." + XSSFWorkbookType.XLSX.getExtension());
        String finalPath = (defaultPath != null) ? (defaultPath + fileName)
                : ("/app_uploads/" + fileName);

        System.out.println("Final Path from report writer >>> " + finalPath);

        updateProgress(2d, "Creating workbook..");
        XSSFWorkbook wb = null;
        try {
            File file = new File(finalPath);
            if (!file.exists()) {
                file.createNewFile();
            }

            wb = new XSSFWorkbook(XSSFWorkbookType.XLSX);
            XSSFSheet newSheet = wb.createSheet("REPORT_DATA");
            XSSFCellStyle cellStyle = wb.createCellStyle();

            updateProgress(10d, "Fetching report data..");
            List<? extends Product> result = service.findAnyMatching(Optional.of(filter));
            updateProgress(20d, "Done fetching report data found " + result.size() + " records.");
            int rownum = 5;

            Double progress = 20d;
            int totalRecords = result.size();
            Double oneItemValue = 80d / result.size();
            int recordCount = 1;
            for (Product product : result) {
                ProductGroup group = groupRepo.findById(product.getId()).orElse(null);
                if (Objects.nonNull(group) && CollectionUtils.isNotEmpty(group.getVariations())) {
                    continue;
                }

                progress += oneItemValue;
                updateProgress(progress, "exported " + (recordCount++) + " of " + totalRecords);
                Row currentRow = newSheet.createRow(rownum++);
                int cellIndex = 1;

                writeValue(wb, FormattingUtils.getFullDate(product.getCreationDate()), currentRow,
                        cellIndex++, cellStyle);
                writeValue(wb, product.getHsnCode(), currentRow, cellIndex++, cellStyle);
                writeValue(wb, product.getSku(), currentRow, cellIndex++, cellStyle);
                writeValue(wb, product.getName(), currentRow, cellIndex++, cellStyle);
                writeValue(wb, product.getProductCategoriesStr(), currentRow, cellIndex++, cellStyle);
                if (product.getAvailableStock() != null) {
                    writeValueDouble(wb, product.getAvailableStock(), currentRow, cellIndex++, cellStyle);
                } else {
                    writeValue(wb, "-", currentRow, cellIndex++, cellStyle);
                }
                writeValueDouble(wb, product.getPrice().getPrice(), currentRow, cellIndex++, cellStyle);
                writeValueDouble(wb, (product.getAvailableStock() * product.getPrice().getPrice()), currentRow,
                        cellIndex++, cellStyle);
            }

            int cellIndex = 1;

            XSSFRow headerRow1 = newSheet.createRow(2);
            XSSFRow headerRow3 = newSheet.createRow(4);

            writeValue(wb, getHeaderFont(wb), filter, headerRow1, 4, cellStyle);

            writeValue(wb, getHeaderFont(wb, 16), "Creation Date", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "HSN", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "SKU", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Name", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Category", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Available Stock", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Total Rate", headerRow3, cellIndex++, cellStyle);
            writeValue(wb, getHeaderFont(wb, 16), "Total Stock Value", headerRow3, cellIndex++, cellStyle);

            for (int i = 1; i <= 10; i++) {
                newSheet.autoSizeColumn(i);
            }

            updateProgress(90d, "Done exporting data, preparing download...");
            System.out.println("Done exporting data, writing file");
            wb.write(new FileOutputStream(file));
            updateProgress(100d, "Data Exported!!");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return finalPath;

    }

    private String getSafeString(String toCheck, String alternate) {
        return StringUtils.isBlank(toCheck) ? alternate : toCheck;
    }

    private void writeValue(XSSFWorkbook wb, String value, Row row, int index, XSSFCellStyle cellStyle) {
        writeValue(wb, getDefaultFont(wb), value, row, index, cellStyle);
    }

    private void writeValue(XSSFWorkbook wb, XSSFFont font, String value, Row row, int index, XSSFCellStyle cellStyle) {
        writeValue(wb, font, value, row, index, true, cellStyle);
    }

    private void writeValueDouble(XSSFWorkbook wb, Double value, Row row, int index, XSSFCellStyle cellStyle) {
        writeValueDouble(wb, getDefaultFont(wb), value, row, index, cellStyle);
    }

    public void writeValueLong(XSSFWorkbook wb, Long value, Row row, int index) {
        writeValueLong(wb, getDefaultFont(wb), value, row, index);
    }

    private void writeValueLong(XSSFWorkbook wb, XSSFFont font, Long value, Row row, int index) {
        Cell cell = row.createCell(index);
        XSSFCellStyle cellStyle = wb.createCellStyle();

        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);

        value = Long.valueOf(value).longValue();

        cellStyle.setFont(font);
        cell.setCellValue(value);
        cell.setCellStyle(cellStyle);

    }

    private void writeValueDouble(XSSFWorkbook wb, XSSFFont font, Double value, Row row, int index,
                                  XSSFCellStyle cellStyle) {
        Cell cell = row.createCell(index);
        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);

        value = Math.round(BigDecimal.valueOf(value).doubleValue() * 100.0) / 100.0;
        cellStyle.setFont(font);
        cell.setCellValue(value);
        cell.setCellStyle(cellStyle);

    }

    public void writeValueCalendar(XSSFWorkbook wb, Calendar value, Row row, int index, XSSFCellStyle cellStyle) {
        writeValueCalendar(wb, getDefaultFont(wb), value, row, index, cellStyle);
    }

    private void writeValueCalendar(XSSFWorkbook wb, XSSFFont font, Calendar value, Row row, int index,
                                    XSSFCellStyle cellStyle) {
        Cell cell = row.createCell(index);

        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setDataFormat(wb.getCreationHelper().createDataFormat().getFormat(CalendarConverter.dateFormatS));

        cellStyle.setFont(font);
        cell.setCellValue(value);
        cell.setCellStyle(cellStyle);

    }

    private void writeValue(XSSFWorkbook wb, XSSFFont font, String value, Row row, int index, boolean border,
                            XSSFCellStyle cellStyle) {
        Cell cell = row.createCell(index);
        if (border) {
            cellStyle.setBorderTop(BorderStyle.THIN);
            cellStyle.setBorderRight(BorderStyle.THIN);
            cellStyle.setBorderBottom(BorderStyle.THIN);
            cellStyle.setBorderLeft(BorderStyle.THIN);
        }
        cellStyle.setFont(font);
        cell.setCellValue(value);
        cell.setCellStyle(cellStyle);
    }

    public XSSFFont getDefaultFont(XSSFWorkbook wb) {
        XSSFFont font = wb.createFont();
        font.setFontHeightInPoints((short) 14);
        // font.setFontName("Arial");
        font.setColor(IndexedColors.BLACK.getIndex());
        font.setBold(false);
        font.setItalic(false);

        return font;
    }

    public XSSFFont getHeaderFont(XSSFWorkbook wb) {
        XSSFFont font = wb.createFont();
        font.setFontHeightInPoints((short) 21);
        // font.setFontName("Arial");
        font.setColor(IndexedColors.BLACK.getIndex());
        font.setBold(true);
        font.setItalic(false);

        return font;
    }

    public XSSFFont getHeaderFont(XSSFWorkbook wb, int fontSize) {
        XSSFFont font = wb.createFont();
        font.setFontHeightInPoints((short) fontSize);
        // font.setFontName("Arial");
        font.setColor(IndexedColors.BLACK.getIndex());
        font.setBold(true);
        font.setItalic(false);

        return font;
    }

}