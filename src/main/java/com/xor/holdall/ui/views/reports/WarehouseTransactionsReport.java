package com.xor.holdall.ui.views.reports;

import ar.com.fdvs.dj.domain.AutoText;
import ar.com.fdvs.dj.domain.builders.ColumnBuilder;
import ar.com.fdvs.dj.domain.builders.StyleBuilder;
import ar.com.fdvs.dj.domain.constants.Font;
import ar.com.fdvs.dj.domain.constants.HorizontalAlign;
import com.vaadin.componentfactory.pdfviewer.PdfViewer;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.function.SerializableSupplier;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.FormattingUtils;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.model.warehouse.WarehouseTransaction;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionChannel;
import com.xor.holdall.data.repository.settings.PaymentMethodRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.warehouse.WarehouseTransactionFilters;
import com.xor.holdall.data.service.warehouse.WarehouseTransactionService;
import com.xor.holdall.utils.DynamicJasperUtils;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.components.FlexBoxLayout;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Bottom;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Left;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Right;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Top;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.vaadin.reports.PrintPreviewReport;

import javax.annotation.security.RolesAllowed;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

@Tag("transactions-report")
@Route(value = "transactions-report", layout = MainLayout.class)
@PageTitle("Transactions Report")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class WarehouseTransactionsReport extends Div {

    private final WarehouseTransactionService warehouseTransactionService;

    private final PaymentMethodRepository paymentMethodRepository;
    private final ComboBox<Warehouse> warehouseComboBox = new ComboBox<>();
    //    private final ComboBox<WarehouseTransactionType> transactionTypeComboBox = new ComboBox<>();
    private final ComboBox<WarehouseTransactionChannel> transactionChannelComboBox = new ComboBox<>();
    private final ComboBox<PaymentMethod> transactionModeComboBox = new ComboBox<>();
    SerializableSupplier<List<? extends WarehouseTransaction>> itemsSupplier;
    private DatePicker startDateField;
    private DatePicker endDateField;
    private Div anchors;
    private PrintPreviewReport<WarehouseTransaction> report;
    private PdfViewer reportPdfViewer;

    public WarehouseTransactionsReport(WarehouseTransactionService warehouseTransactionService, PaymentMethodRepository paymentMethodRepository, WarehouseRepository warehouseRepository) {
        this.warehouseTransactionService = warehouseTransactionService;
        this.paymentMethodRepository = paymentMethodRepository;
        setupLayout(warehouseRepository);
    }

    private void setupLayout(WarehouseRepository warehouseRepository) {
        addClassNames("flex", "flex-col", "w-full", "h-full", "p-l", "box-border");

        FlexBoxLayout content = new FlexBoxLayout();
        content.setFlexDirection(FlexLayout.FlexDirection.COLUMN);
        content.setHeight("100%");

        FlexBoxLayout topBar = new FlexBoxLayout();
        topBar.setFlexDirection(FlexLayout.FlexDirection.ROW);

        transactionChannelComboBox.setItems(WarehouseTransactionChannel.values());
        transactionChannelComboBox.setPlaceholder("Select transaction channel filter");
        transactionChannelComboBox.setItemLabelGenerator(type -> CommonUtils.upperCaseUnderscoreToHumanFriendly(type.name()));
        transactionChannelComboBox.setClearButtonVisible(true);

        List<PaymentMethod> dataProvider = new ArrayList<>();
        List<PaymentMethod> paymentMethods = CommonUtils.iterableToList(paymentMethodRepository.findAll());
        for (PaymentMethod paymentMethod : paymentMethods) {
            if (!paymentMethod.isCashOnDelivery()) {
                dataProvider.add(paymentMethod);
            }
        }

        transactionModeComboBox.setItems(dataProvider);
        transactionModeComboBox.setPlaceholder("Select transaction mode filter");
        transactionModeComboBox.setItemLabelGenerator(PaymentMethod::getPaymentMethod);
        transactionModeComboBox.setClearButtonVisible(true);

        startDateField = new DatePicker();
        startDateField.setPlaceholder("Start Date");
        startDateField.setClearButtonVisible(true);

        endDateField = new DatePicker();
        endDateField.setPlaceholder("End Date");
        endDateField.setClearButtonVisible(true);

        warehouseComboBox.setClearButtonVisible(true);
        warehouseComboBox.setPlaceholder("Select warehouse filter");
        warehouseComboBox.setItemLabelGenerator(Warehouse::getName);
        var currentUserWarehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.nonNull(currentUserWarehouse)) {
            warehouseComboBox.setItems(currentUserWarehouse);
            warehouseComboBox.setValue(currentUserWarehouse);
        } else if (SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR)) {
            var warehouses = CommonUtils.iterableToList(warehouseRepository.findAll());
            if (CollectionUtils.isNotEmpty(warehouses)) {
                warehouseComboBox.setItems(warehouses);
            }
        }

        anchors = new Div();
        anchors.addClassNames("flex", "gap-m", "pl-m", "pr-m", "justify-end");

        topBar.setSpacing(Right.M);
        topBar.setPadding(Top.M, Left.M, Right.M, Bottom.M);
        topBar.add(transactionChannelComboBox, transactionModeComboBox, warehouseComboBox, startDateField, endDateField, anchors);
        topBar.setFlexGrow(1, transactionChannelComboBox, transactionModeComboBox, warehouseComboBox, startDateField, endDateField);


        reportPdfViewer = new PdfViewer();
//        reportPdfViewer.openThumbnailsView();
        reportPdfViewer.getStyle().set("height", "calc(100vh - calc(var(--app-bar-height) + 110px))");

        content.add(topBar);
        content.add(reportPdfViewer);
        add(content);

        rebuildReport();

        startDateField.addValueChangeListener(event -> search());
        transactionChannelComboBox.addValueChangeListener(event -> search());
        transactionModeComboBox.addValueChangeListener(event -> search());
        endDateField.addValueChangeListener(event -> search());
        warehouseComboBox.addValueChangeListener(evt -> search());

        EComAppUtils.initJasperExportButtons(anchors, true, report, () -> warehouseTransactionService.getTransactionsByFilters(getCurrentFilters()), "transactions-report");

        StreamResource resource = report.getStreamResource("transactions-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(),
                itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);

    }

    private void rebuildReport() {
        double totalIncome = warehouseTransactionService.getTotalCreditForFilters(getCurrentFilters());
        double totalExpense = warehouseTransactionService.getTotalDebitForFilters(getCurrentFilters());

        StringBuilder totalsIncomeDetails = new StringBuilder("(");
        StringBuilder totalsExpenseDetails = new StringBuilder("(");
        WarehouseTransactionFilters filtersForTotals = getCurrentFilters();
        if (Objects.nonNull(filtersForTotals.getTransactionMode())) {
            totalsIncomeDetails.append(filtersForTotals.getTransactionMode().getPaymentMethod()).append(": ")
                    .append(CommonUtils.formatToCurrency(totalIncome));
            totalsExpenseDetails.append(filtersForTotals.getTransactionMode().getPaymentMethod()).append(": ")
                    .append(CommonUtils.formatToCurrency(totalExpense));
        } else {
            List<PaymentMethod> paymentMethods = CommonUtils.iterableToList(paymentMethodRepository.findAll());
            Iterator<PaymentMethod> iterator = paymentMethods.iterator();
            while (iterator.hasNext()) {
                var paymentMethod = iterator.next();
                if (paymentMethod.isCashOnDelivery()) {
                    continue;
                }

                filtersForTotals.setTransactionMode(paymentMethod);
                double totalPaymentIncome = warehouseTransactionService.getTotalCreditForFilters(filtersForTotals);
                double totalPaymentExpense = warehouseTransactionService.getTotalDebitForFilters(filtersForTotals);

                totalsIncomeDetails.append(paymentMethod.getPaymentMethod()).append(": ")
                        .append(CommonUtils.removeLastTwoChar(CommonUtils.formatToCurrency(totalPaymentIncome)));
                totalsExpenseDetails.append(paymentMethod.getPaymentMethod()).append(": ")
                        .append(CommonUtils.removeLastTwoChar(CommonUtils.formatToCurrency(totalPaymentExpense)));

                if (iterator.hasNext()) {
                    totalsIncomeDetails.append(", ");
                    totalsExpenseDetails.append(", ");
                }
            }
        }

        totalsIncomeDetails.append(")");
        totalsExpenseDetails.append(")");
        Double balance = totalIncome - totalExpense;

        report = new PrintPreviewReport<>();
        var reportBuilder = report.getReportBuilder();

        reportBuilder.setMargins(20, 20, 40, 40)
        .setTitle(EComAppUtils.getTranslatedText("transactionReport.title"))
                .addAutoText(FormattingUtils.getFullDate(LocalDateTime.now()), AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText(AutoText.AUTOTEXT_PAGE_X_OF_Y, AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, 10, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText(EComAppUtils.getTranslatedText("damagedStock.storeName") + (Objects.isNull(warehouseComboBox.getValue()) ? EComAppUtils.getTranslatedText("damagedStock.allStore") : warehouseComboBox.getValue().getName()),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText(EComAppUtils.getTranslatedText("transactionReport.totalIncome") + (CommonUtils.formatToCurrency(totalIncome)) + totalsIncomeDetails,
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 550, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText(EComAppUtils.getTranslatedText("transactionReport.totalExpense") + (CommonUtils.formatToCurrency(totalExpense)) + totalsExpenseDetails,
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 550, new StyleBuilder(true).setFont(Font.ARIAL_MEDIUM).setTextColor(Color.RED).build())
                .addAutoText(EComAppUtils.getTranslatedText("transactionReport.totalBalance") + (CommonUtils.formatToCurrency(balance)),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE_PT_5_PB_10)
                .setPrintBackgroundOnOddRows(false)
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("transactionMode.paymentMethod", String.class)
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .setTitle(EComAppUtils.getTranslatedText("transactionReport.method"))
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("creationDate", LocalDateTime.class)
                        .setTextFormatter(FormattingUtils.FULL_DATE_TIME_FORMATTER.toFormat())
                        .setWidth(80)
                        .setTitle(EComAppUtils.getTranslatedText("transactionReport.date"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("createdBy.name", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("transactionReport.created-by"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .build()).
                addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("billNo", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("transactionReport.ref-no"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .build());

        if (!SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE)) {
            reportBuilder.addColumn(ColumnBuilder.getNew()
                    .setColumnProperty("warehouse.name", String.class)
                    .setTitle(EComAppUtils.getTranslatedText("transactionReport.warehouse"))
                    .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                    .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                    .build());
        }

        reportBuilder.addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("creditFormatted", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("transactionReport.credit"))
                        .setStyle(new StyleBuilder(true).setFont(Font.ARIAL_MEDIUM).setTextColor(Color.BLUE).setHorizontalAlign(HorizontalAlign.RIGHT).setPaddingRight(5).build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("debitFormatted", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("transactionReport.debit"))
                        .setStyle(new StyleBuilder(true).setFont(Font.ARIAL_MEDIUM).setTextColor(Color.RED).setHorizontalAlign(HorizontalAlign.RIGHT).setPaddingRight(5).build())                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .build());

        itemsSupplier = () -> warehouseTransactionService.getTransactionsByFilters(getCurrentFilters());
        report.setItems(itemsSupplier.get());
    }

    private WarehouseTransactionFilters getCurrentFilters() {
        WarehouseTransactionFilters filter = new WarehouseTransactionFilters();

        if (Objects.nonNull(transactionChannelComboBox)) {
            filter.setTransactionChannel(transactionChannelComboBox.getValue());
        }

        if (Objects.nonNull(transactionModeComboBox)) {
            filter.setTransactionMode(transactionModeComboBox.getValue());
        }

        if (Objects.nonNull(startDateField)) {
            if (Objects.nonNull(startDateField.getValue())) {
                filter.setStartDate(startDateField.getValue().atStartOfDay());
            } else {
                filter.setStartDate(null);
            }
        }
        if (Objects.nonNull(endDateField)) {
            if (Objects.nonNull(endDateField.getValue())) {
                filter.setEndDate(endDateField.getValue().atTime(23, 59, 59));
            } else {
                filter.setEndDate(null);
            }
        }

        List<Warehouse> warehouses = new ArrayList<>();
        if (Objects.nonNull(warehouseComboBox) && Objects.nonNull(warehouseComboBox.getValue())) {
            warehouses.add(warehouseComboBox.getValue());
        }
        filter.setWarehouses(warehouses);

        return filter;
    }

    private void search() {
        rebuildReport();
        StreamResource resource = report.getStreamResource("transactions-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(),
                itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);

        EComAppUtils.initJasperExportButtons(anchors, true, report, itemsSupplier, "transactions-report");
    }
}
