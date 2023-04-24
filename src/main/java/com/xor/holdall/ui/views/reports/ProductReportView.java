package com.xor.holdall.ui.views.reports;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout.FlexDirection;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ConfigurableFilterDataProvider;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.excel.ReportExcelWriter;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.service.product.ProductFilters;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.holdall.data.service.product.dataprovider.ProductFilterBasedDataProvider;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.components.FlexBoxLayout;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Bottom;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Left;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Right;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Top;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.RolesAllowed;
import java.util.Objects;

@Tag("course-view")
@Route(value = AppConstants.PAGE_PRODUCT_REPORT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_PRODUCT_REPORT)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class ProductReportView extends Div {

    private final ProductService service;
    private final transient ReportExcelWriter excelWriter;
    private final ProductFilterBasedDataProvider dataProvider;
    private final ProductFilters filters = new ProductFilters();
    private Grid<Product> grid;
    private Button exportButton;
    private TextField searchField;
    private ConfigurableFilterDataProvider<Product, Void, ProductFilters> filterDataProvider;

    @Autowired
    public ProductReportView(ProductService service, ReportExcelWriter excelWriter, ProductFilterBasedDataProvider dataProvider) {
        this.service = service;
        this.excelWriter = excelWriter;
        this.dataProvider = dataProvider;
        this.filterDataProvider = dataProvider.withConfigurableFilter();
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
        grid.setItems(filterDataProvider);
        grid.addColumn(Product::getName).setHeader("Name");
        grid.addColumn(Product::getSku).setHeader("SKU");
        grid.addColumn(product -> product.getPrice().getPrice()).setHeader("Price");
        grid.addColumn(Product::getProductCategoriesStr).setHeader("Category");
        grid.addColumn(product -> {
            return Objects.nonNull(product.getBrand()) ? product.getBrand().getBrandName() : "-";
        }).setHeader("Brand");
        grid.addColumn(Product::getAvailableStock).setHeader("Stock available for sale");
        grid.addColumn(Product::getCommittedStock).setHeader("Committed Stock");
        grid.addColumn(Product::getStockInHand).setHeader("Stock in hand");
        grid.addColumn(Product::getTotalSold).setHeader("Total Sold");

        content.add(grid);

        add(content);
    }

    private void search() {
        filters.setNameOrSKU(searchField.getValue());
        filterDataProvider.setFilter(filters);
        dataProvider.refreshAll();
    }

    private void export() {
        /*String filter = searchField.getValue();
        excelWriter.productReportExcelExport(filter, service, groupRepo);
        excelWriter.setOnTaskCompleted((filePath, notification) -> {
            if (filePath == null) {
                return null;
            }
            Component downloadButton = UIUtils.createFileDownloadComponent(filePath.toString());
            FlexBoxLayout downloadComponent = new FlexBoxLayout(
                    UIUtils.createLabel(TextColor.SUCCESS, "Your download is ready!"), downloadButton);
            downloadComponent.setFlexDirection(FlexDirection.COLUMN);
            return OperationResult.ok(downloadComponent);
        });*/
    }

    public void setOpened(boolean opened) {

    }
}
