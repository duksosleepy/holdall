package com.xor.holdall.ui.views.productreviews;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;

@Tag("product-reviews-view")
@Route(value = AppConstants.PAGE_PRODUCT_REVIEWS_MANAGEMENT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_PRODUCT_REVIEWS_MANAGEMENT)
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER })
@JsModule("./views/admin/productreviews/product-reviews-view.ts")
public class ProductReviewsView extends LitTemplate {

}
