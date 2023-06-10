package com.xor.holdall.ui.views.reports;

import ar.com.fdvs.dj.domain.AutoText;
import ar.com.fdvs.dj.domain.builders.ColumnBuilder;
import ar.com.fdvs.dj.domain.builders.StyleBuilder;
import ar.com.fdvs.dj.domain.constants.Font;
import ar.com.fdvs.dj.domain.entities.columns.AbstractColumn;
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
import com.xor.holdall.data.model.warehouse.WarehouseTransactionType;
import com.xor.holdall.data.repository.settings.PaymentMethodRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.warehouse.WarehouseTransactionFilters;
import com.xor.holdall.data.service.warehouse.WarehouseTransactionService;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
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
    private final ComboBox<WarehouseTransactionType> transactionTypeComboBox = new ComboBox<>();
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
        rebuildReport();

        FlexBoxLayout content = new FlexBoxLayout();
        content.setFlexDirection(FlexLayout.FlexDirection.COLUMN);
        content.setHeight("100%");

        FlexBoxLayout topBar = new FlexBoxLayout();
        topBar.setFlexDirection(FlexLayout.FlexDirection.ROW);

        transactionTypeComboBox.setItems(WarehouseTransactionType.values());
        transactionTypeComboBox.setPlaceholder("Select transaction type filter");
        transactionTypeComboBox.setItemLabelGenerator(type -> CommonUtils.upperCaseUnderscoreToHumanFriendly(type.name()));
        transactionTypeComboBox.addValueChangeListener(event -> search());
        transactionTypeComboBox.setClearButtonVisible(true);

        transactionModeComboBox.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(paymentMethodRepository));
        transactionModeComboBox.setPlaceholder("Select transaction mode filter");
        transactionModeComboBox.setItemLabelGenerator(PaymentMethod::getPaymentMethod);
        transactionModeComboBox.addValueChangeListener(event -> search());
        transactionModeComboBox.setClearButtonVisible(true);

        startDateField = new DatePicker();
        startDateField.addValueChangeListener(event -> search());
        startDateField.setPlaceholder("Start Date");
        startDateField.setClearButtonVisible(true);

        endDateField = new DatePicker();
        endDateField.addValueChangeListener(event -> search());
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

        warehouseComboBox.addValueChangeListener(evt -> search());

        anchors = new Div();
        anchors.addClassNames("flex", "gap-m", "pl-m", "pr-m", "justify-end");
        EComAppUtils.initJasperExportButtons(anchors, true, report, () -> {
            return warehouseTransactionService.getTransactionsByFilters(getCurrentFilters());
        });

        topBar.setSpacing(Right.M);
        topBar.setPadding(Top.M, Left.M, Right.M, Bottom.M);
        topBar.add(transactionTypeComboBox, transactionModeComboBox, warehouseComboBox, startDateField, endDateField, anchors);
        topBar.setFlexGrow(1, transactionTypeComboBox, transactionModeComboBox, warehouseComboBox, startDateField, endDateField);

        content.add(topBar);
        reportPdfViewer = new PdfViewer();
        reportPdfViewer.openThumbnailsView();
        StreamResource resource = report.getStreamResource("orders-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(),
                itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);
        reportPdfViewer.getStyle().set("height", "calc(100vh - calc(var(--app-bar-height) + 110px))");
        content.add(reportPdfViewer);

        add(content);
    }

    private void rebuildReport() {
        Double totalIncome = warehouseTransactionService.getTotalCreditForFilters(getCurrentFilters());
        Double totalExpense = warehouseTransactionService.getTotalDebitForFilters(getCurrentFilters());

        totalIncome = Objects.isNull(totalIncome) ? 0 : totalIncome;
        totalExpense = Objects.isNull(totalExpense) ? 0 : totalExpense;

        Double balance = totalIncome - totalExpense;

        AbstractColumn transactionModeColumn = ColumnBuilder.getNew()
                .setColumnProperty("transactionMode.paymentMethod", String.class)
                .setTitle("Mode")
                .build();
        AbstractColumn creditColumn;
        AbstractColumn debitColumn;

        report = new PrintPreviewReport<>();
        report.getReportBuilder()
                .setMargins(20, 20, 40, 40)
                .setTitle("Orders Report")
                .addAutoText("Store Name: " + (Objects.isNull(warehouseComboBox.getValue()) ? "All Stores" : warehouseComboBox.getValue().getName()),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, AppConstants.GLOBAL_HEADER_STYLE)
                .addAutoText("Total Income: " + (CommonUtils.formatToCurrency(totalIncome)),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, AppConstants.GLOBAL_HEADER_STYLE)
                .addAutoText("Total Expense: " + (CommonUtils.formatToCurrency(totalExpense)),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, new StyleBuilder(true).setFont(Font.ARIAL_MEDIUM).setTextColor(Color.RED).build())
                .addAutoText("Total Balance: " + (CommonUtils.formatToCurrency(balance)),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, AppConstants.GLOBAL_HEADER_STYLE)
                .addAutoText(FormattingUtils.getFullDate(LocalDateTime.now()), AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, AppConstants.GLOBAL_HEADER_STYLE)
                .addAutoText(AutoText.AUTOTEXT_PAGE_X_OF_Y, AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, 10, AppConstants.GLOBAL_HEADER_STYLE)
                .setPrintBackgroundOnOddRows(true)
                .addColumn(transactionModeColumn)
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("creationDate", LocalDateTime.class)
                        .setTextFormatter(FormattingUtils.FULL_DATE_FORMATTER.toFormat())
                        .setTitle("Date")
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("warehouse.name", String.class)
                        .setTitle("Warehouse")
                        .build())
                .addColumn(creditColumn = ColumnBuilder.getNew()
                        .setColumnProperty("creditFormatted", String.class)
                        .setTitle("Credit")
                        .setStyle(new StyleBuilder(true).setFont(Font.ARIAL_MEDIUM).setTextColor(Color.BLUE).build())
                        .build())
                .addColumn(debitColumn = ColumnBuilder.getNew()
                        .setColumnProperty("debitFormatted", String.class)
                        .setTitle("Debit")
                        .setStyle(new StyleBuilder(true).setFont(Font.ARIAL_MEDIUM).setTextColor(Color.RED).build())
                        .build());

        /*DJChart djChart = new DJPieChartBuilder()
                .setX(20)
                .setY(10)
                .setWidth(500)
                .setHeight(250)
                .setCentered(false)
                .setBackColor(Color.LIGHT_GRAY)
                .setShowLegend(true)
                .setPosition(DJChartOptions.POSITION_FOOTER)
                .setTitle(new StringExpression() {
                    public Object evaluate(Map fields, Map variables, Map parameters) {
                        return variables.get("group_state_name");
                    }
                })
                .setTitleColor(Color.DARK_GRAY)
                .setTitleFont(Font.ARIAL_BIG_BOLD)
                .setSubtitle("subtitle")
                .setSubtitleColor(Color.DARK_GRAY)
                .setSubtitleFont(Font.COURIER_NEW_BIG_BOLD)
                .setLegendColor(Color.DARK_GRAY)
                .setLegendFont(Font.COURIER_NEW_MEDIUM_BOLD)
                .setLegendBackgroundColor(Color.WHITE)
                .setLegendPosition(DJChartOptions.EDGE_BOTTOM)
                .setTitlePosition(DJChartOptions.EDGE_TOP)
                .setLineStyle(DJChartOptions.LINE_STYLE_DOTTED)
                .setLineWidth(1)
                .setLineColor(Color.DARK_GRAY)
                .setPadding(5)
                .setKey((PropertyColumn) transactionModeColumn)
                .addSerie(creditColumn)
                .setCircular(true)
                .build();

        report.getReportBuilder().addChart(djChart);*/

        itemsSupplier = () -> warehouseTransactionService.getTransactionsByFilters(getCurrentFilters());
        report.setItems(itemsSupplier.get());
    }

    private WarehouseTransactionFilters getCurrentFilters() {
        WarehouseTransactionFilters filter = new WarehouseTransactionFilters();
        if (Objects.nonNull(transactionTypeComboBox)) {
            filter.setTransactionType(transactionTypeComboBox.getValue());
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

        EComAppUtils.initJasperExportButtons(anchors, true, report, itemsSupplier);
    }
}
