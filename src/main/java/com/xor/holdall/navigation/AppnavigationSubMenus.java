package com.xor.holdall.navigation;

import com.vaadin.flow.component.Component;
import com.xor.holdall.ui.carrier.DispatchCarrierCrud;
import com.xor.holdall.ui.crud.HomepageBannerCrud;
import com.xor.holdall.ui.crud.HomepagePopupCrud;
import com.xor.holdall.ui.crud.HomepageProductsSliderCrud;
import com.xor.holdall.ui.crud.QuestionCrud;
import com.xor.holdall.ui.views.customer.CustomerView;
import com.xor.holdall.ui.views.customer.companyaccount.CompanyAccountBusinessView;
import com.xor.holdall.ui.views.customer.companyaccount.CompanyAccountView;
import com.xor.holdall.ui.views.customer.companyaccount.NewCompanyAccountView;
import com.xor.holdall.ui.views.orders.ExchangeApprovalView;
import com.xor.holdall.ui.views.orders.NewSalesOrderView;
import com.xor.holdall.ui.views.orders.SalesOrdersView;
import com.xor.holdall.ui.views.product.NewSimpleProductView;
import com.xor.holdall.ui.views.product.ProductView;
import com.xor.holdall.ui.views.product.masters.*;
import com.xor.holdall.ui.views.product.variableproduct.NewVariableProductView;
import com.xor.holdall.ui.views.productreviews.ProductReviewsView;
import com.xor.holdall.ui.views.purchase.VendorCrud;
import com.xor.holdall.ui.views.reports.CustomerReport;
import com.xor.holdall.ui.views.reports.OrdersReportView;
import com.xor.holdall.ui.views.reports.ProductReportView;
import com.xor.holdall.ui.views.user.AppUserManagementView;
import com.xor.holdall.ui.views.warehouse.WarehouseCrud;
import com.xor.holdall.ui.views.warehouse.WarehouseUserManagementView;
import com.xor.vaadinstarter.ui.components.navigation.menu.NavigationSubMenu;

public enum AppnavigationSubMenus {
    ORDERS(SalesOrdersView.class, "Orders"),
    NEW_ORDER(NewSalesOrderView.class, "New Order"),
    EXCHANGE_APPROVAL(ExchangeApprovalView.class, "Exchange Approval"),
    CUSTOMERS(CustomerView.class, "Customers"),
    ALL_PRODUCTS(ProductView.class, "All Products"),
    USER_MANAGEMENT(AppUserManagementView.class, "User Management"),
    HOME_PAGE_BANNER(HomepageBannerCrud.class, "Banner"),
    HOME_PAGE_POPUP(HomepagePopupCrud.class, "Popup"),
    HOME_PAGE_PRODUCTS_SLIDER(HomepageProductsSliderCrud.class, "Products Slider"),
    FAQ(QuestionCrud.class, "FAQ's"),
    NEW_SIMPLE_PRODUCT(NewSimpleProductView.class, "New Simple Product"),
    NEW_VARIABLE_PRODUCT(NewVariableProductView.class, "New Variable Product"),
    PRODUCT_REVIEWS(ProductReviewsView.class, "Product Reviews"),
    BRAND_MASTERS(BrandCrud.class, "Brand"),
    VENDOR_MASTERS(VendorCrud.class, "Vendors"),
    WAREHOUSE_MASTERS(WarehouseCrud.class, "Stores"),
    WAREHOUSE_USERS(WarehouseUserManagementView.class, "Store Users"),
    PRODUCT_CATEGORY_MASTERS(ProductCategoryCrud.class, "Categories"),
    PRODUCT_ATTRIBUTE_MASTERS(ProductAttributeCrud.class, "Attributes"),
    PRODUCT_ATTRIBUTE_ITEM_MASTERS(ProductAttributeItemCrud.class, "Attribute Items"),
    PRODUCT_UNIT_MASTERS(ProductUnitCrud.class, "Units"),
    TAX_CLASS_MASTERS(TaxClassCrud.class, "Tax Classes"),
    DISPATCH_CARRIERS(DispatchCarrierCrud.class, "Carriers"),
    NEW_COMPANY_ACCOUNT(NewCompanyAccountView.class, "New Company Account"),
    COMPANY_ACCOUNT_VIEW(CompanyAccountView.class, "View Company Accounts"),
    COMPANY_ACCOUNT_BUSINESS_VIEW(CompanyAccountBusinessView.class, "Company"),
    ORDERS_REPORT(OrdersReportView.class, "Order Report"),
    CUSTOMER_REPORT(CustomerReport.class, "Customer Report"),
    PRODUCT_REPORT(ProductReportView.class, "Product Report"),
    STOCK_REPORT(ProductReportView.class, "Stock Report");

    private final String title;
    private final Class<? extends Component> viewClass;

    private AppnavigationSubMenus(Class<? extends Component> viewClass, String title) {
        this.title = title;
        this.viewClass = viewClass;
    }

    public String title() {
        return title;
    }

    public NavigationSubMenu subMenu() {
        return new NavigationSubMenu(title, viewClass);
    }
}