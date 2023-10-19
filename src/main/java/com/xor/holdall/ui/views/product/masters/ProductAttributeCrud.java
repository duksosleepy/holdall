package com.xor.holdall.ui.views.product.masters;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.product.attribute.ProductAttribute;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.product.attribute.ProductAttributeItemRepository;
import com.xor.holdall.data.repository.product.attribute.ProductAttributeRepository;
import com.xor.holdall.ui.crud.CrudFormBuilder;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.RolesAllowed;
import java.util.Iterator;

@Tag("product-attribute-crud-view")
@Route(value = AppConstants.PAGE_ATTRIBUTES_MASTERS, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_ATTRIBUTES_MASTERS)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER})
public class ProductAttributeCrud extends AbstractEntityCrud<ProductAttribute> {

    private final ProductAttributeRepository _repo;

    @Autowired
    public ProductAttributeCrud(ProductAttributeRepository repo, ProductAttributeItemRepository itemReo) {
        super(ProductAttribute.class, new Grid<>(), CrudFormBuilder.buildProductAttributeCrudEditor(itemReo),
                FilterableCrudService.createService(repo));
        this._repo = repo;
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_PRODUCT_MASTERS;
    }

    @Override
    protected void setupGrid(Grid<ProductAttribute> grid) {
        grid.addColumn(ProductAttribute::getName).setHeader(EComAppUtils.getTranslatedText("attributes.name"));
        grid.addColumn(attr -> {
            StringBuilder result = new StringBuilder();
            Iterator<ProductAttributeItem> iterator = attr.getItems().iterator();
            while (iterator.hasNext()) {
                result.append(iterator.next().getName());
                if (iterator.hasNext()) {
                    result.append(", ");
                }
            }
            return result.toString();
        }).setHeader(EComAppUtils.getTranslatedText("attributes.item"));
        grid.addColumn(createFeaturedColumnRenderer()).setHeader(EComAppUtils.getTranslatedText("attributes.showInFilter"));
    }

    private ComponentRenderer<Checkbox, ProductAttribute> createFeaturedColumnRenderer() {
        return new ComponentRenderer<>(Checkbox::new, (check,
                                                       productAttribute) -> {
            check.setValue(productAttribute.isShowOnUI());
            check.setEnabled(haveEditAccess());
            check.addValueChangeListener(evt -> {
                if (evt.isFromClient()) {
                    Boolean value = evt.getValue();
                    productAttribute.setShowOnUI(value);
                    _repo.save(productAttribute);
                    getGrid().getDataProvider().refreshAll();
                }
            });
        });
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

    @Override
    public String getEntityName() {
        return EComAppUtils.getTranslatedText("attribute.newProductAttribute");
    }

    @Override
    public String getEditEntityName() {
        return EComAppUtils.getTranslatedText("attribute.editProductAttribute");
    }
}