package com.xor.holdall.ui.views.homepage;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.homepage.HomepageProductsSlider;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.homepage.HomepageProductsSliderRepository;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.ui.crud.CrudFormBuilder;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.utils.SecurityUtils;

import javax.annotation.security.RolesAllowed;
import java.util.Iterator;

@Tag("homepage-products-slider-crud")
@Route(value = AppConstants.PAGE_HOME_PAGE_PRODUCTS_SLIDER, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_HOME_PAGE_PRODUCTS_SLIDER)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class HomepageProductsSliderCrud extends AbstractEntityCrud<HomepageProductsSlider> {

    public HomepageProductsSliderCrud(HomepageProductsSliderRepository repo,
                                      ProductCategoryRepository productCategoryRepo) {
        super(HomepageProductsSlider.class, new Grid<>(),
                CrudFormBuilder.buildHomepageProductSliderCrudEditor(productCategoryRepo),
                FilterableCrudService.createService(repo));
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_HOME_PAGE_PRODUCTS_SLIDER;
    }

    @Override
    protected void setupGrid(Grid<HomepageProductsSlider> grid) {
        grid.addColumn(HomepageProductsSlider::getSliderName).setHeader("Name").setFlexGrow(1).setAutoWidth(true);
        grid.addColumn(slider -> {
            StringBuilder result = new StringBuilder();
            Iterator<ProductCategory> iterator = slider.getCategoriesToShow().iterator();
            while (iterator.hasNext()) {
                var cat = iterator.next();
                result.append(cat.toString());
                if (iterator.hasNext()) {
                    result.append(", ");
                }
            }

            return result.toString();

        }).setHeader("Categories").setFlexGrow(1).setAutoWidth(true);
    }

    @Override
    public boolean haveEditAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR);
    }

    @Override
    public boolean haveDeleteAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR);
    }

}
