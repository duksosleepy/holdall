package com.xor.holdall.ui.views.reports;

import ar.com.fdvs.dj.domain.AutoText;
import ar.com.fdvs.dj.domain.Style;
import ar.com.fdvs.dj.domain.builders.ColumnBuilder;
import ar.com.fdvs.dj.domain.builders.StyleBuilder;
import ar.com.fdvs.dj.domain.constants.Font;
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
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.salesorder.SalesOrderFilters;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Tag("course-view")
@Route(value = AppConstants.PAGE_ORDER_REPORT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_ORDER_REPORT)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class OrdersReportView extends Div {
    private final SalesOrderService soService;
    private final ComboBox<Warehouse> warehouseComboBox = new ComboBox<>();
    SerializableSupplier<List<? extends SalesOrder>> itemsSupplier;
    private TextField searchField;
    private DatePicker startDateField;
    private DatePicker endDateField;
    private Div anchors;
    private PrintPreviewReport<SalesOrder> report;
    private PdfViewer reportPdfViewer;

    public static Font GENTIUM_BOOK_PLUS_FONT;
    public static Style UNICODE_FONT_STYLE;



    @Autowired
    public OrdersReportView(SalesOrderService soService, WarehouseRepository warehouseRepository) {
        this.soService = soService;
        GENTIUM_BOOK_PLUS_FONT = new Font(14, "Gentium Book Plus", StarterConstants.UNICODE_FONT_PATH,
                Font.PDF_ENCODING_Identity_H_Unicode_with_horizontal_writing, true);
        UNICODE_FONT_STYLE =  new StyleBuilder(false).setFont(GENTIUM_BOOK_PLUS_FONT).build();

        setupLayout(warehouseRepository);
//        search();
    }

    private void setupLayout(WarehouseRepository warehouseRepository) {
        addClassNames("flex", "flex-col", "w-full", "h-full", "p-l", "box-border");
        rebuildReport();

        FlexBoxLayout content = new FlexBoxLayout();
        content.setFlexDirection(FlexDirection.COLUMN);
        content.setHeight("100%");

        FlexBoxLayout topBar = new FlexBoxLayout();
        topBar.setFlexDirection(FlexDirection.ROW);

        searchField = new TextField();
        searchField.addValueChangeListener(event -> search());
        searchField.setValueChangeMode(ValueChangeMode.EAGER);
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setPlaceholder("Search By Order No");

        startDateField = new DatePicker();
        startDateField.addValueChangeListener(event -> search());
        startDateField.setPlaceholder("Start Date");

        endDateField = new DatePicker();
        endDateField.addValueChangeListener(event -> search());
        endDateField.setPlaceholder("End Date");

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
            return soService.findAnyMatchingByFilter(Optional.of(getCurrentFilters()));
        });

        topBar.setSpacing(Right.M);
        topBar.setPadding(Top.M, Left.M, Right.M, Bottom.M);
        topBar.add(searchField, warehouseComboBox, startDateField, endDateField, anchors);
        topBar.setFlexGrow(1, searchField);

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
        report = new PrintPreviewReport<>();
        report.getReportBuilder()
                .setMargins(20, 20, 40, 40)
                .setTitle("Orders Report")
                .addAutoText("Store Name: " + (Objects.isNull(warehouseComboBox.getValue()) ? "All Stores" : warehouseComboBox.getValue().getName()),
                        AutoText.POSITION_HEADER, AutoText.ALIGMENT_LEFT, 200, AppConstants.GLOBAL_HEADER_STYLE)
                .addAutoText(FormattingUtils.getFullDate(LocalDateTime.now()), AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, AppConstants.GLOBAL_HEADER_STYLE)
                .addAutoText(AutoText.AUTOTEXT_PAGE_X_OF_Y, AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, 10, AppConstants.GLOBAL_HEADER_STYLE)
                .setPrintBackgroundOnOddRows(true)
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("orderStatus", SalesOrderStatus.class)
                        .setTitle("Order Status")
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("orderDate", LocalDate.class)
                        .setTextFormatter(FormattingUtils.FULL_DATE_FORMATTER.toFormat())
                        .setTitle("Order Date")
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("customer.name", String.class)
                        .setTitle("Customer")
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("subTotalFormatted", String.class)
                        .setTitle("Sub Total")
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalDiscountFormatted", String.class)
                        .setTitle("Total Discount")
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalTaxFormatted", String.class)
                        .setTitle("TotalTax")
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("totalAmountFormatted", String.class)
                        .setTitle("Order Total")
                        .build());

        itemsSupplier = () -> soService.findAnyMatchingByFilter(Optional.of(getCurrentFilters()));
        report.setItems(itemsSupplier.get());
    }

    private SalesOrderFilters getCurrentFilters() {
        SalesOrderFilters filter = new SalesOrderFilters();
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

        filter.setOrderStatus(Arrays.asList(SalesOrderStatus.PROCESSING, SalesOrderStatus.READY_FOR_DISPATCH,
                SalesOrderStatus.SHIPPED, SalesOrderStatus.DELIVERED));

        return filter;
    }

    private void search() {
        System.out.println(getCurrentFilters().getDateFilterDescription());
        rebuildReport();
        StreamResource resource = report.getStreamResource("orders-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(),
                itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);

        EComAppUtils.initJasperExportButtons(anchors, true, report, itemsSupplier);
    }
}
