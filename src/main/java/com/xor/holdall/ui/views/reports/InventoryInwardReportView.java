package com.xor.holdall.ui.views.reports;

import ar.com.fdvs.dj.domain.AutoText;
import ar.com.fdvs.dj.domain.Style;
import ar.com.fdvs.dj.domain.builders.ColumnBuilder;
import ar.com.fdvs.dj.domain.builders.DynamicReportBuilder;
import ar.com.fdvs.dj.domain.builders.StyleBuilder;
import ar.com.fdvs.dj.domain.constants.Font;
import ar.com.fdvs.dj.domain.constants.Page;
import com.vaadin.componentfactory.pdfviewer.PdfViewer;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout.FlexDirection;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.function.SerializableSupplier;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.FormattingUtils;
import com.xor.groundwork.springboot.data.repository.GWFilter;
import com.xor.groundwork.springboot.data.repository.UnsupportedFilterTypeException;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.purchase.InventoryInwardItem;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.product.ProductRepository;
import com.xor.holdall.data.repository.purchase.InventoryInwardItemRepository;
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
import com.xor.vaadinstarter.utils.StarterConstants;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.vaadin.reports.PrintPreviewReport;

import javax.annotation.security.RolesAllowed;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Tag("inventory-inward-report-view")
@Route(value = "inventory-inward-report", layout = MainLayout.class)
@PageTitle("Inventory Inward Report")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class InventoryInwardReportView extends Div {
    public static Font GENTIUM_BOOK_PLUS_FONT;
    public static Style UNICODE_FONT_STYLE;
    private final InventoryInwardItemRepository inwardItemRepository;
    private final ProductRepository productRepository;
    private final ComboBox<Warehouse> warehouseComboBox = new ComboBox<>();
    private final ComboBox<Product> productComboBox = new ComboBox<>();
    SerializableSupplier<List<? extends InventoryInwardItem>> itemsSupplier;
    private TextField searchField;
    private DatePicker startDateField;
    private DatePicker endDateField;
    private Div anchors;
    private PrintPreviewReport<InventoryInwardItem> report;
    private PdfViewer reportPdfViewer;


    @Autowired
    public InventoryInwardReportView(InventoryInwardItemRepository inwardItemRepository,
                                     WarehouseRepository warehouseRepository,
                                     ProductRepository productRepository) {
        this.inwardItemRepository = inwardItemRepository;
        this.productRepository = productRepository;
        GENTIUM_BOOK_PLUS_FONT = new Font(14, "Gentium Book Plus", EComAppUtils.UNICODE_FONT_PATH,
                Font.PDF_ENCODING_Identity_H_Unicode_with_horizontal_writing, true);
        UNICODE_FONT_STYLE = new StyleBuilder(false).setFont(GENTIUM_BOOK_PLUS_FONT).build();
        setupLayout(warehouseRepository);
    }

    private void setupLayout(WarehouseRepository warehouseRepository) {
        addClassNames("flex", "flex-col", "w-full", "h-full", "p-l", "box-border");

        FlexBoxLayout content = new FlexBoxLayout();
        content.setFlexDirection(FlexDirection.COLUMN);
        content.setHeight("100%");

        FlexBoxLayout topBar = new FlexBoxLayout();
        topBar.setFlexDirection(FlexDirection.ROW);

        searchField = new TextField();
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setPlaceholder("Search By Inward No, Company Name");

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

        productComboBox.setClearButtonVisible(true);
        productComboBox.setPlaceholder("Select product filter");
        productComboBox.setRenderer(EComAppUtils.createProductRenderer());
        productComboBox.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(productRepository));


        anchors = new Div();
        anchors.addClassNames("flex", "gap-m", "pl-m", "pr-m", "justify-end");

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
        searchField.addValueChangeListener(event -> search());
        startDateField.addValueChangeListener(event -> search());
        endDateField.addValueChangeListener(event -> search());
        warehouseComboBox.addValueChangeListener(evt -> search());
        productComboBox.addValueChangeListener(event -> search());
        StreamResource resource = report.getStreamResource("inward-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(),
                itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);
        EComAppUtils.initJasperExportButtons(anchors, true, report, () -> {
            try {
                return inwardItemRepository.gwFindByFilter(getGWFilters().toArray(GWFilter[]::new));
            } catch (UnsupportedFilterTypeException e) {
                throw new RuntimeException(e);
            }
        }, "inward-report");

    }

    private void rebuildReport() {
        boolean noStoreFilterApplied = Objects.isNull(warehouseComboBox.getValue());
        itemsSupplier = () -> {
            try {
                return inwardItemRepository.gwFindByFilter(getGWFilters().toArray(GWFilter[]::new));
            } catch (UnsupportedFilterTypeException e) {
                throw new RuntimeException(e);
            }
        };

        double total = 0d;
        List<InventoryInwardItem> inwardsItems = new ArrayList<>();
        try {
            inwardsItems = inwardItemRepository.gwFindByFilter(getGWFilters().toArray(GWFilter[]::new));
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
        }

        for (InventoryInwardItem inwardItem : inwardsItems) {
            total += inwardItem.getTotal();
        }

        report = new PrintPreviewReport<>();
        DynamicReportBuilder reportBuilder = report.getReportBuilder();
        reportBuilder.setMargins(20, 20, 40, 40)
                .setPageSizeAndOrientation(Page.Page_A4_Landscape())
                .setTitle(EComAppUtils.getTranslatedText("inwardReport.title"))
                .addAutoText(EComAppUtils.getTranslatedText("damagedStock.storeName") + (noStoreFilterApplied ? EComAppUtils.getTranslatedText("damagedStock.allStore") : warehouseComboBox.getValue().getName()),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText(EComAppUtils.getTranslatedText("inwardReport.totalAmount") + CommonUtils.formatToCurrency(total),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, new StyleBuilder(true).setFont(Font.ARIAL_MEDIUM).setTextColor(Color.RED).setPaddingBottom(10).build())
                .addAutoText(FormattingUtils.getFullDate(LocalDateTime.now()), AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText(AutoText.AUTOTEXT_PAGE_X_OF_Y, AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, 10, DynamicJasperUtils.GLOBAL_HEADER_STYLE_PT_5_PB_10)
                .setPrintBackgroundOnOddRows(false)
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("order.inwardNo", String.class)
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .setWidth(42)
                        .setTitle(EComAppUtils.getTranslatedText("inwardReport.inward-no"))
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("product.sku", String.class)
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .setWidth(70)
                        .setTitle("SKU")
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("quantity", Double.class)
                        .setTitle(EComAppUtils.getTranslatedText("inwardReport.quantity"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setWidth(30)
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("price", Double.class)
                        .setTitle(EComAppUtils.getTranslatedText("inwardReport.price"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setWidth(30)
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalFormatted", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("inwardReport.total"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setWidth(30)
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("order.vendor.companyName", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("inwardReport.vendor"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_CENTER_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_CENTER_ALIGNED.build())
                        .setWidth(50)
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("order.vendor.contactDetails", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("inwardReport.contact"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_CENTER_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_CENTER_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("order.inwardDate", LocalDate.class)
                        .setTextFormatter(FormattingUtils.FULL_DATE_FORMATTER.toFormat())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_CENTER_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_CENTER_ALIGNED.build())
                        .setTitle(EComAppUtils.getTranslatedText("inwardReport.inward-date"))
                        .setWidth(30)
                        .build());

        if (SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR)) {
            reportBuilder.addColumn(ColumnBuilder.getNew()
                    .setColumnProperty("order.warehouse.name", String.class)
                    .setStyle(DynamicJasperUtils.COLUMN_STYLE_CENTER_ALIGNED.build())
                    .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_CENTER_ALIGNED.build())
                    .setTitle(EComAppUtils.getTranslatedText("inwardReport.warehouse"))
                    .setWidth(30)
                    .build());
        }

        report.setItems(itemsSupplier.get());
    }

    private List<GWFilter> getGWFilters() {
        List<GWFilter> filters = new ArrayList<>();

        if (Objects.nonNull(searchField)) {
            filters.add(GWFilter.likeAnd(searchField.getValue(), "order.inwardNo", "order.vendor.companyName"));
        }

        LocalDate startDate = CommonUtils.getStartDateTimeFilter().toLocalDate();
        if (Objects.nonNull(startDateField) && Objects.nonNull(startDateField.getValue())) {
            startDate = startDateField.getValue();
        }
        LocalDate endDate = CommonUtils.getEndOfTheDay().toLocalDate();
        if (Objects.nonNull(endDateField) && Objects.nonNull(endDateField.getValue())) {
            endDate = endDateField.getValue();
        }

        filters.add(GWFilter.betweenLocalDate(startDate, endDate, "order.inwardDate"));

        List<Warehouse> warehouses = new ArrayList<>();
        if (Objects.nonNull(warehouseComboBox) && Objects.nonNull(warehouseComboBox.getValue())) {
            filters.add(GWFilter.equalsAnd(warehouseComboBox.getValue(), "order.warehouse"));
        }

        return filters;
    }

    private void search() {
        rebuildReport();
        StreamResource resource = report.getStreamResource("inward-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(),
                itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);

        EComAppUtils.initJasperExportButtons(anchors, true, report, itemsSupplier, "inward-report");
    }
}
