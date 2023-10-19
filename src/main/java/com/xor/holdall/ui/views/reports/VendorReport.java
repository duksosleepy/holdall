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
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout.FlexDirection;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.function.SerializableSupplier;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import com.xor.groundwork.commons.utils.FormattingUtils;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.purchase.Vendor;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.product.ProductRepository;
import com.xor.holdall.data.service.vendor.VendorFilters;
import com.xor.holdall.data.service.vendor.VendorService;
import com.xor.holdall.utils.DynamicJasperUtils;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import com.xor.vaadinstarter.ui.components.FlexBoxLayout;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Bottom;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Left;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Right;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Top;
import org.springframework.beans.factory.annotation.Autowired;
import org.vaadin.reports.PrintPreviewReport;

import javax.annotation.security.RolesAllowed;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Tag("vendor-report")
@Route(value = "vendor-report", layout = MainLayout.class)
@PageTitle("Vendor Report")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class VendorReport extends Div {
    public static Font GENTIUM_BOOK_PLUS_FONT;
    public static Style UNICODE_FONT_STYLE;
    private final VendorService vendorService;
    private final ComboBox<Product> productComboBox = new ComboBox<>();
    SerializableSupplier<List<? extends Vendor>> itemsSupplier;
    private TextField searchField = new TextField();
    private Div anchors;
    private PrintPreviewReport<Vendor> report;
    private PdfViewer reportPdfViewer;

    @Autowired
    public VendorReport(VendorService vendorService, ProductRepository productRepository) {
        this.vendorService = vendorService;
        GENTIUM_BOOK_PLUS_FONT = new Font(14, "Gentium Book Plus", EComAppUtils.UNICODE_FONT_PATH,
                Font.PDF_ENCODING_Identity_H_Unicode_with_horizontal_writing, true);
        UNICODE_FONT_STYLE = new StyleBuilder(false).setFont(GENTIUM_BOOK_PLUS_FONT).build();

        setupLayout(productRepository);
//        search();
    }

    private void setupLayout(ProductRepository productRepository) {
        addClassNames("flex", "flex-col", "w-full", "h-full", "p-l", "box-border");

        FlexBoxLayout content = new FlexBoxLayout();
        content.setFlexDirection(FlexDirection.COLUMN);
        content.setHeight("100%");

        FlexBoxLayout topBar = new FlexBoxLayout();
        topBar.setFlexDirection(FlexDirection.ROW);

        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setPlaceholder("Search company name, contact name, mobile");
        searchField.setClearButtonVisible(true);

        productComboBox.setClearButtonVisible(true);
        productComboBox.setPlaceholder("Select product filter");
        productComboBox.setRenderer(EComAppUtils.createProductRenderer());
        productComboBox.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(productRepository));

        anchors = new Div();
        anchors.addClassNames("flex", "gap-m", "pl-m", "pr-m", "justify-end");

        topBar.setSpacing(Right.M);
        topBar.setPadding(Top.M, Left.M, Right.M, Bottom.M);
        topBar.add(searchField, productComboBox);
        topBar.setFlexGrow(1, searchField, productComboBox);

        content.add(topBar);
        reportPdfViewer = new PdfViewer();
        reportPdfViewer.getStyle().set("height", "calc(100vh - calc(var(--app-bar-height) + 110px))");
        content.add(reportPdfViewer);

        add(content);

        rebuildReport();

        searchField.addValueChangeListener(event -> search());
        productComboBox.addValueChangeListener(event -> search());
        EComAppUtils.initJasperExportButtons(anchors, true, report, () -> {
            return vendorService.findAnyMatchingByFilter(Optional.of(getCurrentFilters()));
        }, "orders-report");
        StreamResource resource = report.getStreamResource("vendor-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(),
                itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);
    }

    private void rebuildReport() {
        itemsSupplier = () -> vendorService.findAnyMatchingByFilter(Optional.of(getCurrentFilters()));
        var noOfOrders = vendorService.countAnyMatchingByFilter(Optional.of(getCurrentFilters()));

        report = new PrintPreviewReport<>();
        DynamicReportBuilder reportBuilder = report.getReportBuilder();
        reportBuilder.setMargins(20, 20, 40, 40)
                .setPageSizeAndOrientation(Page.Page_A4_Landscape())
                .setTitle(EComAppUtils.getTranslatedText("vendorReport.title"))
                .addAutoText(EComAppUtils.getTranslatedText("vendorReport.noOfInvoice") + noOfOrders,
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText(FormattingUtils.getFullDate(LocalDateTime.now()), AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE)
                .addAutoText(AutoText.AUTOTEXT_PAGE_X_OF_Y, AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, 10, DynamicJasperUtils.GLOBAL_HEADER_STYLE_PT_5_PB_10)
                .setPrintBackgroundOnOddRows(false)
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("companyName", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("vendorReport.company-no"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("contactPersonName", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("vendorReport.contact-name"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("contactPersonEmail", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("vendorReport.email"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("contactPersonMobile", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("vendorReport.mobile"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalPurchaseAmountFormatted", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("vendorReport.total-purchase"))
                        .setStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .setStyle(new StyleBuilder(true).setFont(Font.ARIAL_MEDIUM).setTextColor(Color.RED).setHorizontalAlign(HorizontalAlign.RIGHT).setPaddingRight(10).build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("noOfInwards", Long.class)
                        .setTitle("No Of Inwards")
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .build());

        report.setItems(itemsSupplier.get());
    }

    private VendorFilters getCurrentFilters() {
        VendorFilters filter = new VendorFilters();
        if (Objects.nonNull(productComboBox)) {
            filter.setProduct(productComboBox.getValue());
        }

        return filter;
    }

    private void search() {
        rebuildReport();
        StreamResource resource = report.getStreamResource("vendor-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(),
                itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);

        EComAppUtils.initJasperExportButtons(anchors, true, report, itemsSupplier, "vendor-report");
    }
}
