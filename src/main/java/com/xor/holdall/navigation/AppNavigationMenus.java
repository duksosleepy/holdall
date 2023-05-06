package com.xor.holdall.navigation;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.xor.holdall.ui.dashboard.Dashboard;
import com.xor.holdall.ui.dashboard.StoreFront;
import com.xor.holdall.ui.master.ProductMasterView;
import com.xor.holdall.ui.media.MediaGalleryView;
import com.xor.holdall.ui.views.ApplicationSettingsEditor;
import com.xor.holdall.ui.views.homepage.HomepageBannerCrud;
import com.xor.holdall.ui.views.orders.SalesOrdersView;
import com.xor.holdall.ui.views.promotions.PromotionsCrudView;
import com.xor.holdall.ui.views.reports.OrdersReportView;
import com.xor.holdall.ui.views.warehouse.WarehouseCrud;
import com.xor.vaadinstarter.ui.components.navigation.menu.NavigationMenu;
import com.xor.vaadinstarter.ui.components.navigation.menu.NavigationSubMenu;

import java.util.LinkedList;
import java.util.List;

public enum AppNavigationMenus {
    STORE_FRONT(StoreFront.class, "Store Front", VaadinIcon.STORAGE),
    DASHBOARD(Dashboard.class, "Dashboard", VaadinIcon.DASHBOARD),
    //    SHOP(SalesOrdersView.class, "Shop", VaadinIcon.SHOP, AppnavigationSubMenus.ORDERS,
//            AppnavigationSubMenus.EXCHANGE_APPROVAL, AppnavigationSubMenus.CUSTOMERS),
    SHOP(SalesOrdersView.class, "Shop", VaadinIcon.SHOP, AppnavigationSubMenus.ORDERS, AppnavigationSubMenus.NEW_ORDER,
            AppnavigationSubMenus.CUSTOMERS, AppnavigationSubMenus.TAX_CLASS_MASTERS, AppnavigationSubMenus.DISPATCH_CARRIERS),
    PRODUCT(ProductMasterView.class, "Products", VaadinIcon.FOLDER, AppnavigationSubMenus.ALL_PRODUCTS,
            AppnavigationSubMenus.PRODUCT_EDITOR, AppnavigationSubMenus.NEW_SIMPLE_PRODUCT, AppnavigationSubMenus.NEW_VARIABLE_PRODUCT,
            AppnavigationSubMenus.PRODUCT_CATEGORY_MASTERS, AppnavigationSubMenus.BRAND_MASTERS,
            AppnavigationSubMenus.PRODUCT_REVIEWS, AppnavigationSubMenus.PRODUCT_UNIT_MASTERS, AppnavigationSubMenus.PRODUCT_ATTRIBUTE_MASTERS,
            AppnavigationSubMenus.PRODUCT_ATTRIBUTE_ITEM_MASTERS),
    MEDIA_MANAGEMENT(MediaGalleryView.class, "Media Gallery", VaadinIcon.ARCHIVE),
    PROMOTIONS(PromotionsCrudView.class, "Promotions", VaadinIcon.DOLLAR),
    STORE_MANAGEMENT(WarehouseCrud.class, "Store Management", VaadinIcon.STORAGE, AppnavigationSubMenus.INVENTORY_INWARD,
            AppnavigationSubMenus.WAREHOUSE_MASTERS, AppnavigationSubMenus.VENDOR_MASTERS, AppnavigationSubMenus.WAREHOUSE_USERS),

    REPORTS(OrdersReportView.class, "Reports", VaadinIcon.BOOKMARK, AppnavigationSubMenus.SALES_REPORT,
            AppnavigationSubMenus.ORDERS_REPORT,
            AppnavigationSubMenus.PRODUCT_REPORT,
            AppnavigationSubMenus.STOCK_REPORT),
    SETTINGS(ApplicationSettingsEditor.class, "Settings", VaadinIcon.COGS, AppnavigationSubMenus.APPLICATION_SETTINGS, AppnavigationSubMenus.USER_MANAGEMENT),
    CONTENT_MANAGEMENT(HomepageBannerCrud.class, "Content Management", VaadinIcon.PACKAGE,
            AppnavigationSubMenus.NEWSLETTER_SUBSCRIBERS,
            AppnavigationSubMenus.HOME_PAGE_BANNER,
            AppnavigationSubMenus.HOME_PAGE_POPUP, AppnavigationSubMenus.FAQ,
            AppnavigationSubMenus.HOME_PAGE_PRODUCTS_SLIDER, AppnavigationSubMenus.CHECKOUT_CONDITIONS, AppnavigationSubMenus.BLOG_MANAGEMENT);

    private final Class<? extends Component> viewClass;
    private final String title;
    private final VaadinIcon icon;
    private final AppnavigationSubMenus[] subMenus;
    private NavigationMenu menu;

    private AppNavigationMenus(Class<? extends Component> viewClass, String title, VaadinIcon icon,
                               AppnavigationSubMenus... subMenus) {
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

    public AppnavigationSubMenus[] subMenus() {
        return subMenus;
    }

    public NavigationSubMenu[] getSubMenus() {
        List<NavigationSubMenu> subMenus = new LinkedList<>();
        for (AppnavigationSubMenus navigationSubMenu : this.subMenus) {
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