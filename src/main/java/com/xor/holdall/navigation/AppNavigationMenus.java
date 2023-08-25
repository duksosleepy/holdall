package com.xor.holdall.navigation;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.xor.holdall.ui.dashboard.Dashboard;
import com.xor.holdall.ui.dashboard.StoreFront;
import com.xor.holdall.ui.master.ProductMasterView;
import com.xor.holdall.ui.media.MediaGalleryView;
import com.xor.holdall.ui.views.daybook.DaybookView;
import com.xor.holdall.ui.views.homepage.HomepageBannerCrud;
import com.xor.holdall.ui.views.inventoryrequest.InventoryRequestView;
import com.xor.holdall.ui.views.invoice.InvoicesView;
import com.xor.holdall.ui.views.orders.SalesOrdersView;
import com.xor.holdall.ui.views.promotions.PromotionsCrudView;
import com.xor.holdall.ui.views.reports.OrdersReportView;
import com.xor.holdall.ui.views.settings.ApplicationSettingsEditor;
import com.xor.holdall.ui.views.warehouse.WarehouseCrud;
import com.xor.vaadinstarter.ui.components.navigation.menu.NavigationMenu;
import com.xor.vaadinstarter.ui.components.navigation.menu.NavigationSubMenu;

import java.util.LinkedList;
import java.util.List;

public enum AppNavigationMenus {
    STORE_FRONT(StoreFront.class, "Store Front", VaadinIcon.STORAGE),
    DASHBOARD(Dashboard.class, "Dashboard", VaadinIcon.DASHBOARD),
    DAYBOOK(DaybookView.class, "Daybook", VaadinIcon.NOTEBOOK),
    //    SHOP(SalesOrdersView.class, "Shop", VaadinIcon.SHOP, AppnavigationSubMenus.ORDERS,
//            AppnavigationSubMenus.EXCHANGE_APPROVAL, AppnavigationSubMenus.CUSTOMERS),
    SALES(InvoicesView.class, "Sales", VaadinIcon.CART_O, AppNavigationSubMenus.SALES_INVOICES,
            AppNavigationSubMenus.DELIVERY_SALES_INVOICE, AppNavigationSubMenus.REFUND_INVOICE, AppNavigationSubMenus.EXCHANGE_INVOICE,
            AppNavigationSubMenus.INVOICE_VOUCHERS),
    SHOP(SalesOrdersView.class, "Shop", VaadinIcon.SHOP, AppNavigationSubMenus.ORDERS,
            AppNavigationSubMenus.CUSTOMERS, AppNavigationSubMenus.TAX_CLASS_MASTERS,
            AppNavigationSubMenus.DISPATCH_CARRIERS, AppNavigationSubMenus.SALES_RETURN_REASON_CRUD, AppNavigationSubMenus.SALES_REFUND_REASON_CRUD),
    PRODUCT(ProductMasterView.class, "Products", VaadinIcon.FOLDER, AppNavigationSubMenus.ALL_PRODUCTS,
            AppNavigationSubMenus.PRODUCT_EDITOR, AppNavigationSubMenus.PRODUCT_CATEGORY_MASTERS, AppNavigationSubMenus.BRAND_MASTERS,
            AppNavigationSubMenus.PRODUCT_REVIEWS, AppNavigationSubMenus.PRODUCT_UNIT_MASTERS, AppNavigationSubMenus.PRODUCT_ATTRIBUTE_MASTERS,
            AppNavigationSubMenus.PRODUCT_ATTRIBUTE_ITEM_MASTERS),
    MEDIA_MANAGEMENT(MediaGalleryView.class, "Media Gallery", VaadinIcon.ARCHIVE),
    PROMOTIONS(PromotionsCrudView.class, "Promotions", VaadinIcon.DOLLAR),
    INVENTORY_REQUEST(InventoryRequestView.class, "Inventory", VaadinIcon.STOCK, AppNavigationSubMenus.INVENTORY_REQUEST,
            AppNavigationSubMenus.INVENTORY_REQUEST_SHIPMENT, AppNavigationSubMenus.INVENTORY_INWARD,
            AppNavigationSubMenus.VENDOR_MASTERS, AppNavigationSubMenus.DAMAGED_TRANSFER_REQUEST),
    STORE_MANAGEMENT(WarehouseCrud.class, "Store Management", VaadinIcon.STORAGE,
            AppNavigationSubMenus.WAREHOUSE_MASTERS, AppNavigationSubMenus.WAREHOUSE_USERS),

    REPORTS(OrdersReportView.class, "Reports", VaadinIcon.BOOKMARK, AppNavigationSubMenus.SALES_REPORT,
            AppNavigationSubMenus.ORDERS_REPORT, AppNavigationSubMenus.INVOICE_REPORT,
            AppNavigationSubMenus.CURRENT_STOCK_REPORT,
            AppNavigationSubMenus.STOCK_REPORT,
            AppNavigationSubMenus.DAMAGED_STOCK_REPORT,
            AppNavigationSubMenus.MISSING_STOCK_REPORT,
            AppNavigationSubMenus.CUSTOMER_REPORT,
            AppNavigationSubMenus.VENDOR_REPORT,
            AppNavigationSubMenus.INWARD_REPORT),
    SETTINGS(ApplicationSettingsEditor.class, "Settings", VaadinIcon.COGS,
            AppNavigationSubMenus.APPLICATION_SETTINGS,
            AppNavigationSubMenus.USER_MANAGEMENT,
            AppNavigationSubMenus.DISPATCH_CARRIER_API,
            AppNavigationSubMenus.PAYMENT_METHODS,
            AppNavigationSubMenus.PAYMENT_GATEWAYS),
    CONTENT_MANAGEMENT(HomepageBannerCrud.class, "Content Management", VaadinIcon.PACKAGE,
            AppNavigationSubMenus.CLIENT_TESTIMONIALS,
            AppNavigationSubMenus.NEWSLETTER_SUBSCRIBERS,
            AppNavigationSubMenus.HOME_PAGE_BANNER,
            AppNavigationSubMenus.HOME_PAGE_POPUP, AppNavigationSubMenus.FAQ,
            AppNavigationSubMenus.HOME_PAGE_PRODUCTS_SLIDER, AppNavigationSubMenus.CHECKOUT_CONDITIONS, AppNavigationSubMenus.BLOG_MANAGEMENT);

    private final Class<? extends Component> viewClass;
    private final String title;
    private final VaadinIcon icon;
    private final AppNavigationSubMenus[] subMenus;
    private NavigationMenu menu;

    private AppNavigationMenus(Class<? extends Component> viewClass, String title, VaadinIcon icon,
                               AppNavigationSubMenus... subMenus) {
        this.viewClass = viewClass;
        this.title = title;
        this.icon = icon;
        this.subMenus = subMenus;
    }

    public String title() {
        return title;
    }

    public VaadinIcon icon() {
        return icon;
    }

    public boolean hasSubMenus() {
        return subMenus != null && (subMenus.length > 0);
    }

    public AppNavigationSubMenus[] subMenus() {
        return subMenus;
    }

    public NavigationSubMenu[] getSubMenus() {
        List<NavigationSubMenu> subMenus = new LinkedList<>();
        for (AppNavigationSubMenus navigationSubMenu : this.subMenus) {
            subMenus.add(navigationSubMenu.subMenu());
        }

        if (subMenus.isEmpty()) {
            return new NavigationSubMenu[]{};
        }

        return subMenus.toArray(new NavigationSubMenu[subMenus.size()]);
    }

    public NavigationMenu getMenu() {
        if (menu == null) {
            this.menu = new NavigationMenu(viewClass, title, icon, hasSubMenus(), getSubMenus());
        }

        return menu;
    }
}