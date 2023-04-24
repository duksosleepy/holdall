package com.xor.holdall.ui.views.reports;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout.FlexDirection;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.excel.ReportExcelWriter;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.service.user.customer.CustomerFilters;
import com.xor.holdall.data.service.user.customer.CustomerService;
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

@Tag("course-view")
@Route(value = AppConstants.PAGE_CUSTOMER_REPORT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_CUSTOMER_REPORT)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class CustomerReport extends Div {

    private final transient ReportExcelWriter excelWriter;
    private final CustomerService customerService;
    private Grid<Customer> grid;
    private Button exportButton;
    private TextField searchField;
    private AbstractEntityBackendDataProvider<Customer, CustomerFilters> dataProvider;

    @Autowired
    public CustomerReport(CustomerService customerService, ReportExcelWriter excelWriter) {
        this.customerService = customerService;
        dataProvider = AbstractEntityBackendDataProvider.createInstance(customerService);
        this.excelWriter = excelWriter;
        setupLayout();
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

        exportButton = UIUtils.createPrimaryButton("Export", VaadinIcon.CLOUD_DOWNLOAD_O);
        exportButton.addClickListener(evt -> {
            this.export();
        });

        topBar.setSpacing(Right.M);
        topBar.setPadding(Top.M, Left.M, Right.M, Bottom.M);
        topBar.add(searchField, exportButton);
        topBar.setFlexGrow(1, searchField);

        content.add(topBar);

        grid = new Grid<>();
        grid.setDataProvider(dataProvider);
        grid.addColumn(Customer::getName).setHeader("Name");
        grid.addColumn(Customer::getMobileNo).setHeader("Mobile No");
//        grid.addColumn("CUSTOMER").setHeader("Role");
        grid.addComponentColumn(customer -> {
            if (customer.getParentBusiness() != null) {
                return new Span("Business");
            } else {
                return new Span("Individual");
            }
        }).setHeader("Type");
        content.add(grid);

        add(content);
    }

    private void export() {
        String filter = searchField.getValue();
        CustomerFilters filters = new CustomerFilters();
        filters.setSearchTerm(filter);

        excelWriter.customerReportExcelExport(filters, customerService);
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
        String filter = searchField.getValue();
        CustomerFilters filters = new CustomerFilters();
        filters.setSearchTerm(filter);
        dataProvider.setFilter(filters);
        dataProvider.refreshAll();
    }

    private void editCustomer(Customer data) {
    }
}
