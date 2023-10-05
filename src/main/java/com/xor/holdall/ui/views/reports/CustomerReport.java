package com.xor.holdall.ui.views.reports;

import ar.com.fdvs.dj.domain.AutoText;
import ar.com.fdvs.dj.domain.builders.ColumnBuilder;
import com.vaadin.componentfactory.pdfviewer.PdfViewer;
import com.vaadin.flow.component.Tag;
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
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.service.user.customer.CustomerFilters;
import com.xor.holdall.data.service.user.customer.CustomerService;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.DynamicJasperUtils;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.components.FlexBoxLayout;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Bottom;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Left;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Right;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Top;
import org.springframework.beans.factory.annotation.Autowired;
import org.vaadin.reports.PrintPreviewReport;

import javax.annotation.security.RolesAllowed;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Tag("customer-report-view")
@Route(value = AppConstants.PAGE_CUSTOMER_REPORT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_CUSTOMER_REPORT)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class CustomerReport extends Div {

    private final CustomerService customerService;
    private final TextField searchField = new TextField();

    private Div anchors;
    private PrintPreviewReport<Customer> report;
    private PdfViewer reportPdfViewer;
    private SerializableSupplier<List<? extends Customer>> itemsSupplier;

    @Autowired
    public CustomerReport(CustomerService customerService) {
        this.customerService = customerService;
        setupLayout();
    }

    private void setupLayout() {
        addClassNames("flex", "flex-col", "w-full", "h-full", "p-l", "box-border");

        FlexBoxLayout content = new FlexBoxLayout();
        content.setFlexDirection(FlexDirection.COLUMN);
        content.setHeight("100%");

        FlexBoxLayout topBar = new FlexBoxLayout();
        topBar.setFlexDirection(FlexDirection.ROW);

        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setPlaceholder("Search By name, email, mobile Type");

        anchors = new Div();
        anchors.addClassNames("flex", "gap-m", "pl-m", "pr-m");
        topBar.setSpacing(Right.M);
        topBar.setPadding(Top.M, Left.M, Right.M, Bottom.M);
        topBar.add(searchField, anchors);
        topBar.setFlexGrow(1, searchField);

        content.add(topBar);

        reportPdfViewer = new PdfViewer();
//        reportPdfViewer.openThumbnailsView();
        content.add(reportPdfViewer);
        add(content);

        rebuildReport();
        searchField.addValueChangeListener(event -> search());
        EComAppUtils.initJasperExportButtons(anchors, true,
                report, itemsSupplier, "customer-report");
        StreamResource resource = report.getStreamResource("customer-report." +
                PrintPreviewReport.Format.PDF.name().toLowerCase(), itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);
        reportPdfViewer.getStyle().set("height", "calc(100vh - calc(var(--app-bar-height) + 110px))");
    }

    private void rebuildReport() {
        report = new PrintPreviewReport<>();
        var reportBuilder = report.getReportBuilder();
        reportBuilder
                .setMargins(20, 20, 40, 40)
                .setTitle(EComAppUtils.getTranslatedText("customerReport.title"))
                .addAutoText(FormattingUtils.getFullDate(LocalDateTime.now()), AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE_PT_5_PB_10)
                .addAutoText(AutoText.AUTOTEXT_PAGE_X_OF_Y, AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, 10, DynamicJasperUtils.GLOBAL_HEADER_STYLE_PT_5_PB_10)
                .setPrintBackgroundOnOddRows(false)
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("id", Long.class)
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_CENTER_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_CENTER_ALIGNED.build())
                        .setTitle("ID")
                        .setWidth(15)
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("fullName", String.class)
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_CENTER_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_CENTER_ALIGNED.build())
                        .setTitle(EComAppUtils.getTranslatedText("customerReport.name"))
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("mobileNo", String.class)
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_CENTER_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_CENTER_ALIGNED.build())
                        .setTitle(EComAppUtils.getTranslatedText("customerReport.mobile"))
                        .setWidth(30)
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("email", String.class)
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_CENTER_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_CENTER_ALIGNED.build())
                        .setTitle(EComAppUtils.getTranslatedText("customerReport.email"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_CENTER_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("loyaltyPointsRounded", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("customerReport.point"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .build());


        itemsSupplier = () -> customerService.findAnyMatching(Optional.of(getFilters()));
        report.setItems(itemsSupplier.get());
    }

    private void search() {
        rebuildReport();
        StreamResource resource = report.getStreamResource("customer-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(), itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);
        EComAppUtils.initJasperExportButtons(anchors, true, report, itemsSupplier, "customer-report");
    }

    private CustomerFilters getFilters() {
        String filter = searchField.getValue();
        CustomerFilters filters = new CustomerFilters();
        filters.setSearchTerm(filter);

        return filters;
    }
}
