package com.xor.holdall.ui.views.reports;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout.FlexDirection;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.commons.utils.FormattingUtils;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.excel.ReportExcelWriter;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.service.salesorder.SalesOrderFilters;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import com.xor.vaadinstarter.ui.components.FlexBoxLayout;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.ui.utils.css.TextColor;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Bottom;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Left;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Right;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Top;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.RolesAllowed;
import java.util.Arrays;

@Tag("course-view")
@Route(value = AppConstants.PAGE_ORDER_REPORT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_ORDER_REPORT)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class OrdersReportView extends Div {
    private final SalesOrderService soService;
    private final transient ReportExcelWriter excelWriter;
    private Grid<SalesOrder> grid;
    private Button exportButton;
    private TextField searchField;
    private DatePicker startDateField;
    private DatePicker endDateField;
    private AbstractEntityBackendDataProvider<SalesOrder, SalesOrderFilters> dataProvider;

    @Autowired
    public OrdersReportView(SalesOrderService soService, ReportExcelWriter excelWriter) {
        this.excelWriter = excelWriter;
        this.soService = soService;
        dataProvider = AbstractEntityBackendDataProvider.createInstance(soService);
        setupLayout();
        search();
    }

    private void setupLayout() {
        addClassNames("flex", "flex-col", "w-full", "h-full", "p-l", "box-border");

        FlexBoxLayout content = new FlexBoxLayout();
        content.setFlexDirection(FlexDirection.COLUMN);
        content.setHeight("100%");

        FlexBoxLayout topBar = new FlexBoxLayout();
        topBar.setFlexDirection(FlexDirection.ROW);

        searchField = new TextField();
        searchField.addValueChangeListener(event -> search());
        searchField.setValueChangeMode(ValueChangeMode.EAGER);
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setPlaceholder("Search By SKU, Batch Type");

        startDateField = new DatePicker();
        startDateField.addValueChangeListener(event -> search());
        startDateField.setPlaceholder("Start Date");

        endDateField = new DatePicker();
        endDateField.addValueChangeListener(event -> search());
        endDateField.setPlaceholder("End Date");

        exportButton = UIUtils.createPrimaryButton("Export", VaadinIcon.CLOUD_DOWNLOAD_O);
        exportButton.addClickListener(evt -> export());

        topBar.setSpacing(Right.M);
        topBar.setPadding(Top.M, Left.M, Right.M, Bottom.M);
        topBar.add(searchField, startDateField, endDateField, exportButton);
        topBar.setFlexGrow(1, searchField);

        content.add(topBar);

        grid = new Grid<>();
        grid.setDataProvider(dataProvider);
        grid.addColumn(SalesOrder::getOrderNo).setHeader("Order No").setWidth("90px").setAutoWidth(false)
                .setFlexGrow(0);
        grid.addColumn(so -> {
            return so.getOrderStatus().getDisplayName();
        }).setHeader("order Date");
        grid.addColumn(so -> FormattingUtils.getFullDate(so.getOrderDate())).setHeader("order Date");
        grid.addColumn(so -> so.getCustomer().getName()).setHeader("Customer Name");
        grid.addColumn(SalesOrder::getShippingAddress).setHeader("Shipping Address");
        grid.addColumn(SalesOrder::getOrderSubTotal).setHeader("Sub Total");
        grid.addColumn(SalesOrder::getTotalDiscount).setHeader("Discount");
        grid.addColumn(SalesOrder::getTotalTax).setHeader("Total Tax");
        grid.addColumn(SalesOrder::getTotalAmount).setHeader("Total Amount");

        content.add(grid);

        add(content);
    }

    private SalesOrderFilters getCurrentFilters() {
        SalesOrderFilters filter = new SalesOrderFilters();
        filter.setFilter(searchField.getValue());
        filter.setStartDateFilter(startDateField.getValue());
        filter.setEndDateFilter(endDateField.getValue());
        filter.setOrderStatus(Arrays.asList(SalesOrderStatus.PROCESSING, SalesOrderStatus.READY_FOR_DISPATCH,
                SalesOrderStatus.SHIPPED, SalesOrderStatus.DELIVERED));

        return filter;
    }

    private void export() {
        SalesOrderFilters filters = getCurrentFilters();
        excelWriter.salesOrderReportExcelExport(filters, soService);
        excelWriter.setOnTaskCompleted((filePath, notification) -> {
            if (filePath == null) {
                return null;
            }
            Component downloadButton = UIUtils.createFileDownloadComponent(filePath.toString());
            FlexBoxLayout downloadComponent = new FlexBoxLayout(
                    UIUtils.createLabel(TextColor.SUCCESS, "Your download is ready!"), downloadButton);
            downloadComponent.setFlexDirection(FlexDirection.COLUMN);
            return OperationResult.ok(downloadComponent);
        });
    }

    private void search() {
        System.out.println(getCurrentFilters().getDateFilterDescription());
        dataProvider.setFilter(getCurrentFilters());
        dataProvider.refreshAll();
    }
}
