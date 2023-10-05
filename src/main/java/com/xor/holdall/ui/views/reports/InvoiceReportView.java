package com.xor.holdall.ui.views.reports;

import ar.com.fdvs.dj.domain.AutoText;
import ar.com.fdvs.dj.domain.Style;
import ar.com.fdvs.dj.domain.builders.ColumnBuilder;
import ar.com.fdvs.dj.domain.builders.DynamicReportBuilder;
import ar.com.fdvs.dj.domain.builders.StyleBuilder;
import ar.com.fdvs.dj.domain.constants.Font;
import ar.com.fdvs.dj.domain.constants.HorizontalAlign;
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
import com.xor.holdall.data.model.salesinvoice.SalesInvoice;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.salesinvoice.SalesInvoiceFilters;
import com.xor.holdall.data.service.salesinvoice.SalesInvoiceFiltersService;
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
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Tag("invoice-report-view")
@Route(value = "invoice-report", layout = MainLayout.class)
@PageTitle("Invoice report")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class InvoiceReportView extends Div {
    public static Font GENTIUM_BOOK_PLUS_FONT;
    public static Style UNICODE_FONT_STYLE;
    private final SalesInvoiceFiltersService invoiceService;
    private final ComboBox<Warehouse> warehouseComboBox = new ComboBox<>();
    SerializableSupplier<List<? extends SalesInvoice>> itemsSupplier;
    private TextField searchField;
    private DatePicker startDateField;
    private DatePicker endDateField;
    private Div anchors;
    private PrintPreviewReport<SalesInvoice> report;
    private PdfViewer reportPdfViewer;


    @Autowired
    public InvoiceReportView(SalesInvoiceFiltersService invoiceService, WarehouseRepository warehouseRepository) {
        this.invoiceService = invoiceService;
        GENTIUM_BOOK_PLUS_FONT = new Font(14, "Gentium Book Plus", EComAppUtils.UNICODE_FONT_PATH,
                Font.PDF_ENCODING_Identity_H_Unicode_with_horizontal_writing, true);
        UNICODE_FONT_STYLE = new StyleBuilder(false).setFont(GENTIUM_BOOK_PLUS_FONT).build();

        setupLayout(warehouseRepository);
//        search();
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
        searchField.setPlaceholder("Search By Order No");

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
        topBar.add(searchField, warehouseComboBox, startDateField, endDateField, anchors);
        topBar.setFlexGrow(1, searchField);

        content.add(topBar);
        reportPdfViewer = new PdfViewer();
        reportPdfViewer.getStyle().set("height", "calc(100vh - calc(var(--app-bar-height) + 110px))");
        content.add(reportPdfViewer);

        add(content);
        rebuildReport();

        searchField.addValueChangeListener(event -> search());
        startDateField.addValueChangeListener(event -> search());
        endDateField.addValueChangeListener(event -> search());
        warehouseComboBox.addValueChangeListener(evt -> search());
        StreamResource resource = report.getStreamResource("invoices-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(),
                itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);
        EComAppUtils.initJasperExportButtons(anchors, true, report, () -> {
            return invoiceService.findAnyMatchingByFilter(Optional.of(getCurrentFilters()));
        }, "invoices-report");
    }

    private void rebuildReport() {
        boolean noStoreFilterApplied = Objects.isNull(warehouseComboBox.getValue());
        itemsSupplier = () -> invoiceService.findAnyMatchingByFilter(Optional.of(getCurrentFilters()));
        var noOfOrders = invoiceService.countAnyMatchingByFilter(Optional.of(getCurrentFilters()));

        report = new PrintPreviewReport<>();
        DynamicReportBuilder reportBuilder = report.getReportBuilder();
        reportBuilder.setMargins(20, 20, 40, 40)
                .setPageSizeAndOrientation(Page.Page_A4_Landscape())
                .setTitle(EComAppUtils.getTranslatedText("invoiceReport.title"))
                .addAutoText("Store Name: " + (noStoreFilterApplied ? "All Stores" : warehouseComboBox.getValue().getName()),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText("No of invoices: " + noOfOrders,
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE_PT_5_PB_10)
                .addAutoText(FormattingUtils.getFullDate(LocalDateTime.now()), AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText(AutoText.AUTOTEXT_PAGE_X_OF_Y, AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, 10, DynamicJasperUtils.GLOBAL_HEADER_STYLE_PT_5_PB_10)
                .setPrintBackgroundOnOddRows(false)
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("invoiceNo", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("invoiceReport.invoice-no"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("customer.name", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("invoiceReport.customer"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("creationDate", LocalDateTime.class)
                        .setTextFormatter(FormattingUtils.FULL_DATE_FORMATTER.toFormat())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .setTitle(EComAppUtils.getTranslatedText("invoiceReport.date"))
                        .build());

        if (noStoreFilterApplied) {
            reportBuilder.addColumn(ColumnBuilder.getNew()
                    .setColumnProperty("warehouse.name", String.class)
                    .setTitle(EComAppUtils.getTranslatedText("invoiceReport.store"))
                    .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                    .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                    .build());
        }

        reportBuilder.addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("orderSubTotalFormatted", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("invoiceReport.sub-total"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalShippingFormatted", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("invoiceReport.shipping"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalDiscountFormatted", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("invoiceReport.discount"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("loyaltyPointsAppliedFormatted", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("invoiceReport.loyalty"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalAmountFormatted", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("invoiceReport.total"))
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalAmountRefundedFormatted", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("invoiceReport.refunded"))
                        .setStyle(new StyleBuilder(true).setFont(Font.ARIAL_MEDIUM).setTextColor(Color.RED).setHorizontalAlign(HorizontalAlign.RIGHT).setPaddingRight(5).build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("voucherAppliedFormatted", String.class)
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_CENTER_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_CENTER_ALIGNED.build())
                        .setTitle("Voucher")
                        .build());

        report.setItems(itemsSupplier.get());
    }

    private SalesInvoiceFilters getCurrentFilters() {
        SalesInvoiceFilters filter = new SalesInvoiceFilters();
        if (Objects.nonNull(searchField)) {
            filter.setFilter(searchField.getValue());
        }

        if (Objects.nonNull(startDateField)) {
            filter.setStartDateFilter(startDateField.getValue());
        }
        if (Objects.nonNull(endDateField)) {
            filter.setEndDateFilter(endDateField.getValue());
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
        StreamResource resource = report.getStreamResource("invoice-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(),
                itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);

        EComAppUtils.initJasperExportButtons(anchors, true, report, itemsSupplier, "invoices-report");
    }
}
