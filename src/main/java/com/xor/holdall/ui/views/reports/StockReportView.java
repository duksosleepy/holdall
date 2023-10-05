package com.xor.holdall.ui.views.reports;

import ar.com.fdvs.dj.domain.AutoText;
import ar.com.fdvs.dj.domain.builders.ColumnBuilder;
import com.vaadin.componentfactory.pdfviewer.PdfViewer;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.function.SerializableSupplier;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.FormattingUtils;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.product.ProductFilters;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.holdall.data.service.product.report.StockReportLineItem;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.vaadin.reports.PrintPreviewReport;

import javax.annotation.security.RolesAllowed;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Tag("stock-report-view")
@Route(value = "stock-report", layout = MainLayout.class)
@PageTitle("Stock Report")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class StockReportView extends Div {
    private final ProductService service;
    private final ComboBox<Warehouse> warehouseComboBox = new ComboBox<>();
    private final DatePicker startDateField = new DatePicker();
    private final DatePicker endDateField = new DatePicker();
    private TextField searchField = new TextField();
    private Div anchors;
    private PrintPreviewReport<StockReportLineItem> report;
    private PdfViewer reportPdfViewer;
    private SerializableSupplier<List<? extends StockReportLineItem>> itemsSupplier;

    @Autowired
    public StockReportView(ProductService service, WarehouseRepository warehouseRepository) {
        this.service = service;
        setupLayout(warehouseRepository);
    }

    private void setupLayout(WarehouseRepository warehouseRepository) {
        addClassNames("flex", "flex-col", "w-full", "h-full", "p-l", "box-border");
        Div content = new Div();
        content.addClassNames("flex", "flex-col");

        FlexBoxLayout topBar = new FlexBoxLayout();
        topBar.setFlexDirection(FlexLayout.FlexDirection.ROW);

        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setPlaceholder("Search By SKU, Batch Type");
        searchField.setClearButtonVisible(true);

        startDateField.addValueChangeListener(event -> search());
        startDateField.setPlaceholder("Start Date");
        startDateField.setClearButtonVisible(true);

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

        anchors = new Div();
        anchors.addClassNames("flex", "gap-m", "pl-m", "pr-m");

        topBar.setSpacing(Right.M);
        topBar.setPadding(Top.M, Left.M, Right.M, Bottom.M);
        topBar.add(searchField, warehouseComboBox, startDateField, endDateField, anchors);
        topBar.setFlexGrow(1, searchField);

        content.add(topBar);

        reportPdfViewer = new PdfViewer();
//        reportPdfViewer.openThumbnailsView();
        reportPdfViewer.getStyle().set("height", "calc(100vh - calc(var(--app-bar-height) + 110px))");
        content.add(reportPdfViewer);
        add(content);

        rebuildReport();
        warehouseComboBox.addValueChangeListener(evt -> search());
        searchField.addValueChangeListener(event -> search());
        EComAppUtils.initJasperExportButtons(anchors, true, report, itemsSupplier, "stock-report");
        StreamResource resource = report.getStreamResource("current-stock-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(), itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);

    }

    private void search() {
        rebuildReport();
        StreamResource resource = report.getStreamResource("stock-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(), itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);

        EComAppUtils.initJasperExportButtons(anchors, true, report, itemsSupplier, "stock-report");
    }

    private void rebuildReport() {
        report = new PrintPreviewReport<>();
        var reportBuilder  = report.getReportBuilder();
        reportBuilder
                .setMargins(20, 20, 40, 40)
                .setTitle(EComAppUtils.getTranslatedText("stockReport.stockReport"))
                .addAutoText("Store Name: " + (Objects.isNull(warehouseComboBox.getValue()) ? "All Stores" : warehouseComboBox.getValue().getName()),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText("Start Date: " + (Objects.isNull(startDateField.getValue()) ? "From Start" : FormattingUtils.getFullDate(startDateField.getValue())),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText("End Date: " + (Objects.isNull(endDateField.getValue()) ? "Till Date" : FormattingUtils.getFullDate(endDateField.getValue())),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE_PT_5_PB_10)
                .addAutoText(FormattingUtils.getFullDate(LocalDateTime.now()), AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText(AutoText.AUTOTEXT_PAGE_X_OF_Y, AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, 10, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .setPrintBackgroundOnOddRows(false)
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("productName", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("stockReport.product-name"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("productSku", String.class)
                        .setTitle("SKU")
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("opening", Double.class)
                        .setTitle(EComAppUtils.getTranslatedText("stockReport.open"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalSold", Double.class)
                        .setTitle(EComAppUtils.getTranslatedText("stockReport.sold"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalCommitted", Double.class)
                        .setTitle(EComAppUtils.getTranslatedText("stockReport.commit"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalStockDamaged", Double.class)
                        .setTitle(EComAppUtils.getTranslatedText("stockReport.damage"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalStockMissing", Double.class)
                        .setTitle(EComAppUtils.getTranslatedText("stockReport.missing"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalReturned", Double.class)
                        .setTitle(EComAppUtils.getTranslatedText("stockReport.return"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalTransferred", Double.class)
                        .setTitle("Trfd.")
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalStockInHand", Double.class)
                        .setTitle(EComAppUtils.getTranslatedText("stockReport.in-hand"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalAvailableForSale", Double.class)
                        .setTitle(EComAppUtils.getTranslatedText("stockReport.available"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .build());


        itemsSupplier = () -> service.getStockReportItemsByFilter(getCurrentFilters());
        report.setItems(itemsSupplier.get());
    }

    private ProductFilters getCurrentFilters() {
        ProductFilters filters = new ProductFilters();
        LocalDateTime startDate = Objects.isNull(startDateField.getValue()) ? null : startDateField.getValue().atStartOfDay();
        LocalDateTime endDate = Objects.isNull(endDateField.getValue()) ? null : endDateField.getValue().atTime(23, 59, 59);
        filters.setNameOrSKU(searchField.getValue());
        filters.setWarehouse(warehouseComboBox.getValue());
        filters.setStartDateForInventoryReport(startDate);
        filters.setEndDateForInventoryReport(endDate);

        return filters;

    }
}
