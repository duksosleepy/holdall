package com.xor.holdall.utils;

import ar.com.fdvs.dj.domain.Style;
import ar.com.fdvs.dj.domain.builders.StyleBuilder;
import ar.com.fdvs.dj.domain.constants.Font;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.vaadinstarter.utils.StarterConstants;

import java.util.Locale;

public class AppConstants {
    public static final Style GLOBAL_HEADER_STYLE = new StyleBuilder(true).setFont(Font.ARIAL_MEDIUM).build();
    public static final String PAYMENT_METHOD_GATEWAY = "Payment gateway";
    public static final String PAYMENT_METHOD_INSTAMOJO = "Instamojo";
    public static final Locale APP_LOCALE = new Locale("en", "IN");
    public static final String PAGE_APPLICATION_SETTINGS_EDITOR = "application-settings-editor";
    public static final String TITLE_APPLICATION_SETTINGS_EDITOR = "Global Settings Editor";
    // ******************* Homepage ************************** //
    public static final String PAGE_HOME_PAGE_BANNER = "home-page-banner";
    public static final String TITLE_HOME_PAGE_BANNER = "Home Page Banner";
    public static final String PAGE_HOME_PAGE_POP_UP = "home-page-popup";
    public static final String TITLE_HOME_PAGE_POP_UP = "Home Page Popup";
    public static final String PAGE_HOME_PAGE_PRODUCTS_SLIDER = "home-page-products-slider";
    public static final String TITLE_HOME_PAGE_PRODUCTS_SLIDER = "Home Page Products Slider";
    public static final String PAGE_FAQ_CRUD = "faq-crud";
    public static final String TITLE_FAQ_CRUD = "FAQ's";
    public static final String PAGE_PROMOTIONS_CRUD = "promotions-crud";
    public static final String TITLE_PROMOTIONS_CRUD = "Promotions";
    public static final String PAGE_CHECKOUT_PAGE_CONDITIONS = "checkout-page-conditions";
    public static final String TITLE_CHECKOUT_PAGE_CONDITIONS = "Checkout Page Conditions";
    public static final String PAGE_USER_MANAGEMENT = "app-user-management";
    public static final String TITLE_USER_MANAGEMENT = "User Management";
    public static final String PAGE_WAREHOUSE_USER_MANAGEMENT = "warehouse-user-management";
    public static final String TITLE_WAREHOUSE_USER_MANAGEMENT = "Store User Management";
    // ******************* Media And Others ************************** //
    public static final String PAGE_BLOG_DATA_MASTERS = "blog-data-masters";
    public static final String TITLE_BLOG_DATA_MASTERS = "Manage Blogs";
    public static final String PAGE_MEDIA_GALLERY = "media-gallery-management";
    public static final String TITLE_MEDIA_GALLERY = "Media Gallery";
    public static final String PAGE_PRODUCT_EDITOR = "product-editor";
    public static final String TITLE_PRODUCT_EDITOR = "Product Editor";
    public static final String PAGE_NEW_SIMPLE_PRODUCT = "new-simple-product";
    public static final String TITLE_NEW_SIMPLE_PRODUCT = "New Simple Product";
    public static final String PAGE_NEW_VARIABLE_PRODUCT = "new-variable-product";
    public static final String TITLE_NEW_VARIABLE_PRODUCT = "New Variable Product";
    public static final String PAGE_PRODUCT_REVIEWS_MANAGEMENT = "prduct-reviews-management";
    public static final String TITLE_PRODUCT_REVIEWS_MANAGEMENT = "Product Reviews";
    public static final String PAGE_PRODUCT_REQUEST_MANAGEMENT = "prduct-request-management";
    public static final String TITLE_PRODUCT_REQUEST_MANAGEMENT = "Product Requests";
    public static final String PAGE_PRODUCT_MANAGEMENT = "product-management";
    public static final String TITLE_PRODUCT_MANAGEMENT = "Products";
    public static final String PAGE_CUSTOMER_MANAGEMENT = "customer-management";
    public static final String TITLE_CUSTOMER_MANAGEMENT = "Customers";
    public static final String PAGE_CUSTOMER_DETAILS_VIEW = "customer-details-view";
    public static final String TITLE_CUSTOMER_DETAILS_VIEW = "Customers";
    public static final String PAGE_NEW_COMPANY_ACCOUNT = "new-company-account";
    public static final String TITLE_NEW_COMPANY_ACCOUNT = "New Company Account";
    public static final String PAGE_COMPANY_ACCOUNT_VIEW = "company-account-view";
    public static final String TITLE_COMPANY_ACCOUNT_VIEW = "Company Accounts";
    /********* Masters **********/
    public static final String PAGE_PRODUCT_CATEGORY_MASTERS = "product-categories-masters";
    public static final String TITLE_PRODUCT_CATEGORY_MASTERS = "Product Categories";
    public static final String PAGE_BRAND_MASTERS = "brand-master";
    public static final String TITLE_BRAND_MASTERS = "Brand Management";
    public static final String PAGE_TAX_CLASS_MASTERS = "tax-class-masters";
    public static final String TITLE_TAX_CLASS_MASTERS = "Tax Classes";
    public static final String PAGE_UNIT_MASTERS = "units-masters";
    public static final String TITLE_UNIT_MASTERS = "Units";
    public static final String PAGE_ATTRIBUTES_MASTERS = "attributes-masters";
    public static final String TITLE_ATTRIBUTES_MASTERS = "Attributes";
    public static final String PAGE_ATTRIBUTES_ITEM_MASTER = "attribute-items-masters";
    public static final String TITLE_ATTRIBUTES_ITEM_MASTERS = "Attributes Items";
    public static final String PAGE_WAREHOUSE_MASTER = "warehouse-master";
    public static final String TITLE_WAREHOUSE_MASTER = "Store Management";
    public static final String PAGE_VENDOR_MASTER = "vendor-master";
    public static final String TITLE_VENDOR_MASTER = "Vendor Management";
    public static final String PAGE_SALES_RETURN_REASON_MASTER = "sales-return-reason-master";
    public static final String TITLE_SALES_RETURN_REASON_MASTER = "Sales Return Reason Management";
    /********* Masters **********/

    public static final String PAGE_COMPANY_ACCOUNT_BUSINESS_VIEW = "company-account-business-management";
    public static final String TITLE_COMPANY_ACCOUNT_BUSINESS_VIEW = "Companies";
    public static final String PAGE_PRODUCT_MASTERS = "product-masters";
    public static final String TITLE_PRODUCT_MASTERS = "Product Masters";
    public static final String PAGE_ORDER_MANAGEMENT = "order-management";
    public static final String TITLE_ORDER_MANAGEMENT = "Orders";
    public static final String PAGE_NEW_ORDER = "new-sales-order-view";
    public static final String TITLE_NEW_ORDER = "New Sales Order";
    public static final String PAGE_NEW_INVENTORY_INWARD = "new-inventory-inward-view";
    public static final String TITLE_NEW_INVENTORY_INWARD = "New Inventory Inward";
    public static final String PAGE_EXCHANGE_APPROVAL_VIEW = "exchange-approval-management";
    public static final String TITLE_PAGE_EXCHANGE_APPROVAL_VIEW = "Approve/Reject Exchanges";
    public static final String PAGE_SINGLE_ORDER_VIEW = "single-order-view";
    public static final String TITLE_SINGLE_ORDER_VIEW = "Order View";
    public static final String PAGE_NEW_EXCHANGE_ORDER_VIEW = "new-exchage-order-view";
    public static final String TITLE_NEW_EXCHANGE_ORDER_VIEW = "New Exchange Order";
    public static final String PAGE_REST_API_MASTERS = "rest-api-masters";
    public static final String TITLE_REST_API_MASTERS = "API Connections";
    public static final String PAGE_NEW_API_CONNECTION = "new-rest-connection";
    public static final String TITLE_NEW_API_CONNECTION = "New API Connections";
    public static final String PAGE_API_CONNECTION_PRODUCT_IMPORT = "rest-connection-product-import";
    public static final String TITLE_API_CONNECTION_PRODUCT_IMPORT = "API Connections - Product Import";
    public static final String PAGE_API_CONNECTION_DETAILS = "rest-api-connection-details";
    public static final String TITLE_API_CONNECTION_DETAILS = "API Connection Details";
    public static final String PAGE_ORDER_REPORT = "order-report";
    public static final String TITLE_ORDER_REPORT = "Orders Report";
    public static final String PAGE_PACKAGING_SLIP_VIEW = "packaging-slip";
    public static final String TITLE_PACKAGING_SLIP_VIEW = "Packaging Slip";
    public static final String PAGE_CUSTOMER_REPORT = "customer-report";
    public static final String TITLE_CUSTOMER_REPORT = "Customer Report";
    public static final String PAGE_PRODUCT_REPORT = "product-report";
    public static final String TITLE_PRODUCT_REPORT = "Product Report";
    public static final String PAGE_DASHBOARD = "dashboard";
    public static final String TITLE_DASHBOARD = "Dashboard";
    public static final String PAGE_SALES_REPORT = "sales-report";
    public static final String TITLE_SALES_REPORT = "Sales Report";
    public static final String PAGE_STORE_FRONT = "storefront";
    public static final String TITLE_STORE_FRONT = "Storefront";
    public static final String PAGE_DISPATCH_CARRIER = "dispatch-carrier-management";
    public static final String TITLE_DISPATCH_CARRIER = "Carriers";
    public static final String PAGE_NEWSLETTER_SUBSCRIBER = "newsletter-subscribers";
    public static final String TITLE_NEWSLETTER_SUBSCRIBER = "Newsletter Subscribers";
    public static final String UNCATEGORIZED_CAT_NAME = "Uncategorized";
    public static final Double MIN_EXCHANGE_AMOUNT_PAYMNET_THRESHOLD = 0d;
    public static final Double SHIPPING_TAX = 0D;
    public static String COL_SPAN = "colspan";
    public static String GST_API_ENDPOINT = "https://appyflow.in/api/verifyGST?key_secret=PMmO7qyMKDdgaSQShxXSHJvqwcf2&gstNo=";

    private AppConstants() {
    }
}