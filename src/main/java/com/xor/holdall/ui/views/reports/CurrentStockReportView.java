package com.xor.holdall.ui.views.reports;

import ar.com.fdvs.dj.domain.AutoText;
import ar.com.fdvs.dj.domain.Style;
import ar.com.fdvs.dj.domain.builders.ColumnBuilder;
import ar.com.fdvs.dj.domain.builders.StyleBuilder;
import ar.com.fdvs.dj.domain.chart.builder.DJBarChartBuilder;
import ar.com.fdvs.dj.domain.chart.builder.DJPieChartBuilder;
import ar.com.fdvs.dj.domain.constants.Font;
import ar.com.fdvs.dj.domain.entities.columns.AbstractColumn;
import ar.com.fdvs.dj.domain.entities.columns.PropertyColumn;
import com.vaadin.componentfactory.pdfviewer.PdfViewer;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Anchor;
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
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.product.ProductFilters;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.holdall.utils.AppConstants;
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

@Tag("current-stock-view")
@Route(value = "current-stock-report", layout = MainLayout.class)
@PageTitle("Current Stock Report")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class CurrentStockReportView extends Div {

    private final ProductService service;
    private final ProductFilters filters = new ProductFilters();
    private final ComboBox<Warehouse> warehouseComboBox = new ComboBox<>();
    private TextField searchField;
    private Div anchors;
    private PrintPreviewReport<Product> report;
    private PdfViewer reportPdfViewer;
    private SerializableSupplier<List<? extends Product>> itemsSupplier;

    @Autowired
    public CurrentStockReportView(ProductService service, WarehouseRepository warehouseRepository) {
        this.service = service;
        setupLayout(warehouseRepository);
    }

    private void setupLayout(WarehouseRepository warehouseRepository) {
        addClassNames("flex", "flex-col", "w-full", "h-full", "p-l", "box-border");
        rebuildReport();

        Div content = new Div();
        content.addClassNames("flex", "flex-col");

        FlexBoxLayout topBar = new FlexBoxLayout();
        topBar.setFlexDirection(FlexDirection.ROW);

        searchField = new TextField();
        searchField.addValueChangeListener(event -> search());
        searchField.setValueChangeMode(ValueChangeMode.EAGER);
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setPlaceholder("Search By SKU, Batch Type");

//        exportButton = UIUtils.createPrimaryButton("Export", VaadinIcon.CLOUD_DOWNLOAD_O);
//        exportButton.addClickListener(evt -> {
//            this.export();
//        });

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
        anchors.addClassNames("flex", "gap-m", "pl-m", "pr-m");
        initExportButtons();

        topBar.setSpacing(Right.M);
        topBar.setPadding(Top.M, Left.M, Right.M, Bottom.M);
        topBar.add(searchField, warehouseComboBox, anchors);
        topBar.setFlexGrow(1, searchField);

        content.add(topBar);

        reportPdfViewer = new PdfViewer();
        reportPdfViewer.openThumbnailsView();
        StreamResource resource = report.getStreamResource("current-stock-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(), itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);
        reportPdfViewer.getStyle().set("height", "calc(100vh - calc(var(--app-bar-height) + 110px))");
        content.add(reportPdfViewer);
        add(content);
    }

    private void search() {
        filters.setNameOrSKU("HA6679");
        filters.setNameOrSKU(searchField.getValue());
        filters.setWarehouse(warehouseComboBox.getValue());
        rebuildReport();
        StreamResource resource = report.getStreamResource("current-stock-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(), itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);

        initExportButtons();
    }

    private void rebuildReport() {
        report = new PrintPreviewReport<>();
        report.getReportBuilder()
                .setMargins(20, 20, 40, 40)
                .setTitle("Current Stock Report")
                .addAutoText("Store Name: " + (Objects.isNull(warehouseComboBox.getValue()) ? "All Stores" : warehouseComboBox.getValue().getName()),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, AppConstants.GLOBAL_HEADER_STYLE)
                .addAutoText(FormattingUtils.getFullDate(LocalDateTime.now()), AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, AppConstants.GLOBAL_HEADER_STYLE)
                .addAutoText(AutoText.AUTOTEXT_PAGE_X_OF_Y, AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, 10, AppConstants.GLOBAL_HEADER_STYLE)
                .setPrintBackgroundOnOddRows(true)
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("name", String.class)
                        .setTitle("Product Name")
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("sku", String.class)
                        .setTitle("SKU")
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("availableStock", Double.class)
                        .setTitle("Available")
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("committedStock", Double.class)
                        .setTitle("Committed")
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("stockDamaged", Double.class)
                        .setTitle("Damaged")
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("stockMissing", Double.class)
                        .setTitle("Missing")
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("stockInHand", Double.class)
                        .setTitle("In Hand")
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalSold", Double.class)
                        .setTitle("Sold")
                        .build());


        itemsSupplier = () -> service.getProductsByFilterList(filters);
        report.setItems(itemsSupplier.get());
    }

    private void initExportButtons() {
        anchors.removeAll();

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
            anchors.add(anchor);
        }
    }

    public void setOpened(boolean opened) {

    }
}
