package com.xor.holdall.navigation;

import com.vaadin.flow.component.Component;
import com.xor.holdall.ui.views.blog.BlogDataCrud;
import com.xor.holdall.ui.views.carrier.DispatchCarrierCrud;
import com.xor.holdall.ui.views.contact.NewsletterSubscriberCrud;
import com.xor.holdall.ui.views.customer.CustomerView;
import com.xor.holdall.ui.views.homepage.*;
import com.xor.holdall.ui.views.inventoryrequest.InventoryRequestShipmentView;
import com.xor.holdall.ui.views.inventoryrequest.InventoryRequestView;
import com.xor.holdall.ui.views.invoice.DeliverySalesInvoiceEditor;
import com.xor.holdall.ui.views.invoice.ExchangeInvoiceEditor;
import com.xor.holdall.ui.views.invoice.InvoicesView;
import com.xor.holdall.ui.views.invoice.SalesInvoiceRefundView;
import com.xor.holdall.ui.views.orders.ExchangeApprovalView;
import com.xor.holdall.ui.views.orders.NewSalesOrderView;
import com.xor.holdall.ui.views.orders.SalesOrdersView;
import com.xor.holdall.ui.views.product.NewSimpleProductView;
import com.xor.holdall.ui.views.product.ProductEditor;
import com.xor.holdall.ui.views.product.ProductView;
import com.xor.holdall.ui.views.product.masters.*;
import com.xor.holdall.ui.views.product.variableproduct.NewVariableProductView;
import com.xor.holdall.ui.views.productreviews.ProductReviewsView;
import com.xor.holdall.ui.views.purchase.NewInventoryInwardView;
import com.xor.holdall.ui.views.purchase.VendorCrud;
import com.xor.holdall.ui.views.reports.*;
import com.xor.holdall.ui.views.salesrefund.SalesRefundReasonCrud;
import com.xor.holdall.ui.views.salesreturn.SalesReturnReasonCrud;
import com.xor.holdall.ui.views.settings.ApplicationSettingsEditor;
import com.xor.holdall.ui.views.settings.PaymentMethodCrudView;
import com.xor.holdall.ui.views.user.AppUserManagementView;
import com.xor.holdall.ui.views.warehouse.WarehouseCrud;
import com.xor.holdall.ui.views.warehouse.WarehouseUserManagementView;
import com.xor.vaadinstarter.ui.components.navigation.menu.NavigationSubMenu;

public enum AppNavigationSubMenus {
    ORDERS(SalesOrdersView.class, "Online Orders"),
    NEW_ORDER(NewSalesOrderView.class, "New Order"),
    EXCHANGE_APPROVAL(ExchangeApprovalView.class, "Exchange Approval"),
    CUSTOMERS(CustomerView.class, "Customers"),
    ALL_PRODUCTS(ProductView.class, "All Products"),
    APPLICATION_SETTINGS(ApplicationSettingsEditor.class, "Global Settings"),
    PAYMENT_METHODS(PaymentMethodCrudView.class, "Payment Methods"),
    USER_MANAGEMENT(AppUserManagementView.class, "User Management"),
    HOME_PAGE_BANNER(HomepageBannerCrud.class, "Banner"),
    HOME_PAGE_POPUP(HomepagePopupCrud.class, "Popup"),
    HOME_PAGE_PRODUCTS_SLIDER(HomepageProductsSliderCrud.class, "Products Slider"),
    FAQ(QuestionCrud.class, "FAQ's"),
    NEWSLETTER_SUBSCRIBERS(NewsletterSubscriberCrud.class, "Newsletter Subscribers"),
    BLOG_MANAGEMENT(BlogDataCrud.class, "Blogs"),
    CHECKOUT_CONDITIONS(CheckoutPageConditionsCrud.class, "Checkout Conditions"),
    PRODUCT_EDITOR(ProductEditor.class, "New Product"),
    NEW_SIMPLE_PRODUCT(NewSimpleProductView.class, "New Simple Product"),
    NEW_VARIABLE_PRODUCT(NewVariableProductView.class, "New Variable Product"),
    PRODUCT_REVIEWS(ProductReviewsView.class, "Product Reviews"),
    BRAND_MASTERS(BrandCrud.class, "Brand"),
    INVENTORY_INWARD(NewInventoryInwardView.class, "Inventory Inward"),
    INVENTORY_REQUEST(InventoryRequestView.class, "Requests"),
    INVENTORY_REQUEST_SHIPMENT(InventoryRequestShipmentView.class, "Shipments"),
    VENDOR_MASTERS(VendorCrud.class, "Vendors"),
    WAREHOUSE_MASTERS(WarehouseCrud.class, "Stores"),
    WAREHOUSE_USERS(WarehouseUserManagementView.class, "Store Users"),
    PRODUCT_CATEGORY_MASTERS(ProductCategoryCrud.class, "Categories"),
    PRODUCT_ATTRIBUTE_MASTERS(ProductAttributeCrud.class, "Attributes"),
    PRODUCT_ATTRIBUTE_ITEM_MASTERS(ProductAttributeItemCrud.class, "Attribute Values"),
    PRODUCT_UNIT_MASTERS(ProductUnitCrud.class, "Units"),
    TAX_CLASS_MASTERS(TaxClassCrud.class, "Tax Classes"),
    DISPATCH_CARRIERS(DispatchCarrierCrud.class, "Carriers"),
    SALES_REFUND_REASON_CRUD(SalesRefundReasonCrud.class, "Refund Reasons"),
    SALES_RETURN_REASON_CRUD(SalesReturnReasonCrud.class, "Return Reasons"),
    SALES_INVOICES(InvoicesView.class, "Invoices"),
    DELIVERY_SALES_INVOICE(DeliverySalesInvoiceEditor.class, "New Invoice"),
    REFUND_INVOICE(SalesInvoiceRefundView.class, "Refund"),
    EXCHANGE_INVOICE(ExchangeInvoiceEditor.class, "Exchange"),
    SALES_REPORT(WarehouseTransactionsReport.class, "Transactions"),
    ORDERS_REPORT(OrdersReportView.class, "Order Report"),
    CUSTOMER_REPORT(CustomerReport.class, "Customer Report"),
    CURRENT_STOCK_REPORT(CurrentStockReportView.class, "Current Stock Report"),
    STOCK_REPORT(StockReportView.class, "Stock Report");

    private final String title;
    private final Class<? extends Component> viewClass;

    private AppNavigationSubMenus(Class<? extends Component> viewClass, String title) {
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