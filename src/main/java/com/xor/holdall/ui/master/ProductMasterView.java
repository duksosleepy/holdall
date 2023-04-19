package com.xor.holdall.ui.master;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.ui.views.product.masters.ProductAttributeCrud;
import com.xor.holdall.ui.views.product.masters.ProductCategoryCrud;
import com.xor.holdall.ui.views.product.masters.ProductUnitCrud;
import com.xor.holdall.ui.views.product.masters.TaxClassCrud;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.components.navigation.bar.AppBar;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.RolesAllowed;

@Tag("product-master-view")
@Route(value = AppConstants.PAGE_PRODUCT_MASTERS, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_PRODUCT_MASTERS)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER})
public class ProductMasterView extends BaseMasterViewClass {

    @Autowired
    private ProductCategoryCrud productCategoryCrud;

    @Autowired
    private TaxClassCrud taxClassCrud;

    @Autowired
    private ProductUnitCrud unitCrud;

    @Autowired
    private ProductAttributeCrud attributeCrud;

    @Override
    protected void addTabs(AppBar appBar) {
        for (ProductDetailsMasterType type : ProductDetailsMasterType.values()) {
            appBar.addTab(type.getDisplayName());
        }
    }

    @Override
    protected void tabChanged(Tab selectedTab) {
        ProductDetailsMasterType masterType = ProductDetailsMasterType.forDisplayName(selectedTab.getLabel());
        if (masterType == null) {
            setViewContent(productCategoryCrud);
            return;
        }

        switch (masterType) {
            case PRODUCT_CATEGORY_MASTER:
                setViewContent(productCategoryCrud);
                break;
            case TAX_CLASS_MASTER:
                setViewContent(taxClassCrud);
                break;
            case PRODUCT_UNIT:
                setViewContent(unitCrud);
                break;
            case ATTRIBUTES:
                setViewContent(attributeCrud);
                break;
            default:
                break;

        }

    }

    public enum ProductDetailsMasterType {
        PRODUCT_CATEGORY_MASTER, TAX_CLASS_MASTER, PRODUCT_UNIT, ATTRIBUTES;

        public static ProductDetailsMasterType forDisplayName(String displayName) {
            for (ProductDetailsMasterType state : values()) {
                if (displayName.equalsIgnoreCase(state.getDisplayName())) {
                    return state;
                }
            }
            return null;
        }

        public String getDisplayName() {
            return CommonUtils.upperCaseUnderscoreToHumanFriendly(name());
        }
    }
}