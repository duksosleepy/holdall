package com.xor.holdall.ui.views.product;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.*;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.security.RolesAllowed;
import java.util.Objects;

@Tag("product-editor")
@Route(value = AppConstants.PAGE_PRODUCT_EDITOR, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_PRODUCT_EDITOR)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR})
@JsModule("./views/admin/product/product-editor.ts")
public class ProductEditor extends LitTemplate implements HasUrlParameter<Long> {

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Long parameter) {
        System.out.println("Edit Id >> " + parameter);
        if (Objects.nonNull(parameter)) {
            getElement().setAttribute("editProductId", parameter.toString());
        }
    }
}
