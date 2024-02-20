package com.xor.holdall.navigation;

import com.vaadin.flow.component.Component;
import com.xor.holdall.ui.views.blog.BlogDataCrud;
import com.xor.holdall.ui.views.carrier.DispatchCarrierCrud;
import com.xor.holdall.ui.views.contact.NewsletterSubscriberCrud;
import com.xor.holdall.ui.views.customer.CustomerView;
import com.xor.holdall.ui.views.footer.FooterEditor;
import com.xor.holdall.ui.views.homepage.*;
import com.xor.holdall.ui.views.inventoryrequest.InventoryRequestShipmentView;
import com.xor.holdall.ui.views.inventoryrequest.InventoryRequestView;
import com.xor.holdall.ui.views.inventoryrequest.damagedtransferrequest.DamagedRequestsView;
import com.xor.holdall.ui.views.invoice.*;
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
import com.xor.holdall.ui.views.settings.DispatchCarriersAPIEditor;
import com.xor.holdall.ui.views.settings.PaymentGatewaysEditor;
import com.xor.holdall.ui.views.settings.PaymentMethodCrudView;
import com.xor.holdall.ui.views.testimonial.ClientTestimonialCrud;
import com.xor.holdall.ui.views.user.AppUserManagementView;
import com.xor.holdall.ui.views.warehouse.WarehouseCrud;
import com.xor.holdall.ui.views.warehouse.WarehouseUserManagementView;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.ui.components.navigation.menu.NavigationSubMenu;

public enum AppNavigationSubMenus {
    ORDERS(SalesOrdersView.class, "subMenu.online-orders"),
    NEW_ORDER(NewSalesOrderView.class, "New Order"),
    EXCHANGE_APPROVAL(ExchangeApprovalView.class, "Exchange Approval"),
    CUSTOMERS(CustomerView.class, "subMenu.customers"),
    ALL_PRODUCTS(ProductView.class, "subMenu.all-products"),
    APPLICATION_SETTINGS(ApplicationSettingsEditor.class, "subMenu.global-settings"),
    PAYMENT_METHODS(PaymentMethodCrudView.class, "subMenu.payment-methods"),
    PAYMENT_GATEWAYS(PaymentGatewaysEditor.class, "subMenu.payment-gateways"),
    DISPATCH_CARRIER_API(DispatchCarriersAPIEditor.class, "subMenu.dispatch-carrier-api"),
    USER_MANAGEMENT(AppUserManagementView.class, "subMenu.user-management"),
    HOME_PAGE_BANNER(HomepageBannerCrud.class, "subMenu.banner"),
    HOME_PAGE_POPUP(HomepagePopupCrud.class, "subMenu.popup"),
    HOME_PAGE_PRODUCTS_SLIDER(HomepageProductsSliderCrud.class, "subMenu.products-slider"),
    FAQ(QuestionCrud.class, "subMenu.faqs"),
    CLIENT_TESTIMONIALS(ClientTestimonialCrud.class, "subMenu.testimonials"),
    NEWSLETTER_SUBSCRIBERS(NewsletterSubscriberCrud.class, "subMenu.newsletter-subscriber"),
    BLOG_MANAGEMENT(BlogDataCrud.class, "subMenu.blogs"),
    FOOTER_MANAGEMENT(FooterEditor.class, "subMenu.footerdetails"),
    CHECKOUT_CONDITIONS(CheckoutPageConditionsCrud.class, "subMenu.checkout-conditions"),
    PRODUCT_EDITOR(ProductEditor.class, "subMenu.new-products"),
    NEW_SIMPLE_PRODUCT(NewSimpleProductView.class, "New Simple Product"),
    NEW_VARIABLE_PRODUCT(NewVariableProductView.class, "New Variable Product"),
    PRODUCT_REVIEWS(ProductReviewsView.class, "subMenu.product-reviews"),
    BRAND_MASTERS(BrandCrud.class, "subMenu.brand"),
    INVENTORY_INWARD(NewInventoryInwardView.class, "Inventory Inward"),
    INVENTORY_REQUEST(InventoryRequestView.class, "Requests"),
    INVENTORY_REQUEST_SHIPMENT(InventoryRequestShipmentView.class, "subMenu.shipment"),
    VENDOR_MASTERS(VendorCrud.class, "subMenu.vendors"),
    DAMAGED_TRANSFER_REQUEST(DamagedRequestsView.class, "Transfer Damaged"),
    WAREHOUSE_MASTERS(WarehouseCrud.class, "subMenu.stores"),
    WAREHOUSE_USERS(WarehouseUserManagementView.class, "subMenu.store-users"),
    PRODUCT_CATEGORY_MASTERS(ProductCategoryCrud.class, "subMenu.categories"),
    PRODUCT_ATTRIBUTE_MASTERS(ProductAttributeCrud.class, "subMenu.attributes"),
    PRODUCT_ATTRIBUTE_ITEM_MASTERS(ProductAttributeItemCrud.class, "subMenu.attribute-values"),
    PRODUCT_UNIT_MASTERS(ProductUnitCrud.class, "subMenu.units"),
    TAX_CLASS_MASTERS(TaxClassCrud.class, "subMenu.tax-classes"),
    DISPATCH_CARRIERS(DispatchCarrierCrud.class, "subMenu.carriers"),
    SALES_REFUND_REASON_CRUD(SalesRefundReasonCrud.class, "subMenu.refund-reasons"),
    SALES_RETURN_REASON_CRUD(SalesReturnReasonCrud.class, "subMenu.return-reasons"),
    SALES_INVOICES(InvoicesView.class, "Invoices"),
    DELIVERY_SALES_INVOICE(DeliverySalesInvoiceEditor.class, "subMenu.newInvoice"),
    REFUND_INVOICE(SalesInvoiceRefundView.class, "subMenu.refund"),
    EXCHANGE_INVOICE(ExchangeInvoiceEditor.class, "subMenu.exchange"),
    INVOICE_VOUCHERS(SalesInvoiceVoucherCrud.class, "Vouchers"),
    SALES_REPORT(WarehouseTransactionsReport.class, "subMenu.transactions"),
    ORDERS_REPORT(OrdersReportView.class, "subMenu.order-report"),
    INVOICE_REPORT(InvoiceReportView.class, "subMenu.invoice-report"),
    CUSTOMER_REPORT(CustomerReport.class, "subMenu.customer-report"),
    VENDOR_REPORT(VendorReport.class, "subMenu.vendor-report"),
    INWARD_REPORT(InventoryInwardReportView.class, "subMenu.inward-report"),
    DAMAGED_STOCK_REPORT(DamagedStockTransactionsReportView.class, "subMenu.damaged-stock-report"),
    MISSING_STOCK_REPORT(MissingStockTransactionsReportView.class, "subMenu.missing-stock-report"),
    CURRENT_STOCK_REPORT(CurrentStockReportView.class, "subMenu.current-stock-report"),
    LOGIN_LOGOUT_REPORT(UserLoginLogoutReportView.class, "subMenu.login-logout-report"),
    STOCK_REPORT(StockReportView.class, "subMenu.stock-report");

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
        return new NavigationSubMenu(EComAppUtils.getTranslatedText(title), viewClass);
    }
}