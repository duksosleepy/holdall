package com.xor.holdall.ui.views.reports;

import ar.com.fdvs.dj.domain.AutoText;
import ar.com.fdvs.dj.domain.builders.ColumnBuilder;
import ar.com.fdvs.dj.domain.constants.Page;
import com.vaadin.componentfactory.pdfviewer.PdfViewer;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.function.SerializableSupplier;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.FormattingUtils;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.product.ProductRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.DynamicJasperUtils;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.vaadin.reports.PrintPreviewReport;

import javax.annotation.security.RolesAllowed;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Tag("damaged-stock-transactions-report-view")
@Route(value = "damaged-stock-transactions-report", layout = MainLayout.class)
@PageTitle("Damaged Stock Report")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
        SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class DamagedStockTransactionsReportView extends Div {
    private final InventoryTransactionRepository transactionRepository;
    private final WarehouseRepository warehouseRepository;
    private final MultiSelectComboBox<Product> productComboBox = new MultiSelectComboBox<>();
    private final ComboBox<Warehouse> warehouseComboBox = new ComboBox<>();
    private final DatePicker startDateField = new DatePicker();
    private final DatePicker endDateField = new DatePicker();
    private Div anchors;
    private PrintPreviewReport<InventoryTransaction> report;
    private PdfViewer reportPdfViewer;
    private SerializableSupplier<List<? extends InventoryTransaction>> itemsSupplier;

    @Autowired
    public DamagedStockTransactionsReportView(InventoryTransactionRepository transactionRepository,
                                              WarehouseRepository warehouseRepository,
                                              ProductRepository productRepository) {
        this.transactionRepository = transactionRepository;
        this.warehouseRepository = warehouseRepository;
        setupLayout(productRepository);
    }

    private void setupLayout(ProductRepository productRepository) {
        addClassNames("flex", "flex-col", "w-full", "h-full", "p-l", "box-border");

        Div content = new Div();
        content.addClassNames("flex", "flex-col");

        FlexBoxLayout topBar = new FlexBoxLayout();
        topBar.setFlexDirection(FlexLayout.FlexDirection.ROW);

        productComboBox.setClearButtonVisible(true);
        productComboBox.setPlaceholder("Select product filter");
        productComboBox.setRenderer(EComAppUtils.createProductRenderer());
        productComboBox.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(productRepository));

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

        startDateField.setPlaceholder("Start Date");
        startDateField.setClearButtonVisible(true);
        endDateField.setPlaceholder("End Date");
        endDateField.setClearButtonVisible(true);

        anchors = new Div();
        anchors.addClassNames("flex", "gap-m", "pl-m", "pr-m");

        topBar.setSpacing(Right.M);
        topBar.setPadding(Top.M, Left.M, Right.M, Bottom.M);
        topBar.add(productComboBox, warehouseComboBox, startDateField, endDateField, anchors);
        topBar.setFlexGrow(1, productComboBox, warehouseComboBox, startDateField, endDateField, anchors);

        reportPdfViewer = new PdfViewer();

        content.add(topBar);
        content.add(reportPdfViewer);
        add(content);

        rebuildReport();

        StreamResource resource = report.getStreamResource("damaged-missing-stock-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(), itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);
        reportPdfViewer.getStyle().set("height", "calc(100vh - calc(var(--app-bar-height) + 110px))");

        productComboBox.addValueChangeListener(event -> search());
        startDateField.addValueChangeListener(event -> search());
        endDateField.addValueChangeListener(event -> search());
        warehouseComboBox.addValueChangeListener(evt -> search());
        EComAppUtils.initJasperExportButtons(anchors, true, report, itemsSupplier, "damaged-missing-stock-report");
    }

    private void search() {
        rebuildReport();
        StreamResource resource = report.getStreamResource("damaged-items-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(), itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);
        EComAppUtils.initJasperExportButtons(anchors, true, report, itemsSupplier, "damaged-items-report");
    }

    private void rebuildReport() {
        report = new PrintPreviewReport<>();
        var reportBuilder = report.getReportBuilder();
        double totalDamaged = getTotalItemsForCurrentFilters();

        reportBuilder
                .setMargins(20, 20, 40, 40)
                .setTitle(EComAppUtils.getTranslatedText("damagedStock.title"))
                .setPageSizeAndOrientation(Page.Page_A4_Landscape())
                .addAutoText(EComAppUtils.getTranslatedText("damagedStock.storeName") + (Objects.isNull(warehouseComboBox.getValue()) ? EComAppUtils.getTranslatedText("damagedStock.allStore") : warehouseComboBox.getValue().getName()),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText(EComAppUtils.getTranslatedText("damagedStock.startDate") + (Objects.isNull(startDateField.getValue()) ? "From Start" : FormattingUtils.getFullDate(startDateField.getValue())),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText(EComAppUtils.getTranslatedText("damagedStock.endDate") + (Objects.isNull(endDateField.getValue()) ? "Till Date" : FormattingUtils.getFullDate(endDateField.getValue())),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE_PT_5_PB_10)
                .addAutoText(EComAppUtils.getTranslatedText("damagedStock.dmgQnty") + totalDamaged,
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE_PT_5_PB_10)
                .addAutoText(FormattingUtils.getFullDate(LocalDateTime.now()), AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText(AutoText.AUTOTEXT_PAGE_X_OF_Y, AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, 10, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .setPrintBackgroundOnOddRows(false)
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("product.name", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("damagedStock.product-name"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("product.sku", String.class)
                        .setTitle("SKU")
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("creationDate", LocalDateTime.class)
                        .setTextFormatter(FormattingUtils.FULL_DATE_TIME_FORMATTER.toFormat())
                        .setTitle(EComAppUtils.getTranslatedText("damagedStock.date"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("createdBy.name", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("damagedStock.created-by"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("transactionTypeFormatted", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("damagedStock.type"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("quantity", Double.class)
                        .setTitle(EComAppUtils.getTranslatedText("damagedStock.dmgQnty"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.setPaddingRight(10).build())
                        .build());

        itemsSupplier = this::getDataForCurrentFilters;
        report.setItems(itemsSupplier.get());
    }

    private List<InventoryTransaction> getDataForCurrentFilters() {
        Set<Product> products = productComboBox.getValue();
        LocalDateTime startDate = Objects.isNull(startDateField.getValue()) ? CommonUtils.getStartDateFilter().atStartOfDay() : startDateField.getValue().atStartOfDay();
        LocalDateTime endDate = Objects.isNull(endDateField.getValue()) ? CommonUtils.getEndOfTheDay() : endDateField.getValue().atTime(23, 59, 59);

        List<Warehouse> warehouses = new ArrayList<>();
        if (Objects.isNull(warehouseComboBox.getValue())) {
            warehouses.addAll(EComAppUtils.getCurrentUserWarehouses(warehouseRepository));
        } else {
            warehouses.add(warehouseComboBox.getValue());
        }

        ArrayList<InventoryTransactionType> transactionsTypeFilters = new ArrayList<>(InventoryTransactionType.getAllDamagedTypes());
        transactionsTypeFilters.addAll(InventoryTransactionType.getAllDamagedOutwardDirect());

        if (CollectionUtils.isEmpty(products)) {
            return transactionRepository.findByTransactionTypeInAndWarehouseInAndCreationDateBetween(transactionsTypeFilters, warehouses, startDate, endDate);
        } else {
            return transactionRepository.findByProductInAndTransactionTypeInAndWarehouseInAndCreationDateBetween(products, transactionsTypeFilters, warehouses, startDate, endDate);
        }
    }

    private double getTotalItemsForCurrentFilters() {
        Set<Product> products = productComboBox.getValue();
        LocalDateTime startDate = Objects.isNull(startDateField.getValue()) ? CommonUtils.getStartDateFilter().atStartOfDay() : startDateField.getValue().atStartOfDay();
        LocalDateTime endDate = Objects.isNull(endDateField.getValue()) ? CommonUtils.getEndOfTheDay() : endDateField.getValue().atTime(23, 59, 59);

        List<Warehouse> warehouses = new ArrayList<>();
        if (Objects.isNull(warehouseComboBox.getValue())) {
            warehouses.addAll(EComAppUtils.getCurrentUserWarehouses(warehouseRepository));
        } else {
            warehouses.add(warehouseComboBox.getValue());
        }

        List<InventoryTransactionType> transactionsInwardTypeFilters = InventoryTransactionType.getAllDamagedTypes();
        List<InventoryTransactionType> transactionsOutwardTypeFilters = InventoryTransactionType.getAllDamagedOutwardDirect();

        double inward = 0;
        double outward = 0;
        if (CollectionUtils.isEmpty(products)) {
            inward = transactionRepository.getTotalQuantityByWarehouseInAndTransactionTypeInAndDate(warehouses, transactionsInwardTypeFilters, startDate, endDate);
            outward = transactionRepository.getTotalQuantityByWarehouseInAndTransactionTypeInAndDate(warehouses, transactionsOutwardTypeFilters, startDate, endDate);
        } else {
            inward = transactionRepository.getTotalQuantityByProductInWarehouseInAndTransactionTypeInAndDate(products, warehouses,
                    transactionsInwardTypeFilters, startDate, endDate);
            outward = transactionRepository.getTotalQuantityByProductInWarehouseInAndTransactionTypeInAndDate(products, warehouses,
                    transactionsOutwardTypeFilters, startDate, endDate);
        }

        return inward - outward;
    }

}
