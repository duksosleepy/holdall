package com.xor.holdall.ui.views.product.masters;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.dnd.GridDropLocation;
import com.vaadin.flow.component.grid.dnd.GridDropMode;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.product.attribute.ProductAttributeItemRepository;
import com.xor.holdall.data.repository.product.attribute.ProductAttributeRepository;
import com.xor.holdall.ui.crud.CrudFormBuilder;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.RolesAllowed;
import java.util.Objects;

@Tag("product-attribute-item-crud-view")
@Route(value = AppConstants.PAGE_ATTRIBUTES_ITEM_MASTER, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_ATTRIBUTES_ITEM_MASTERS)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER})
public class ProductAttributeItemCrud extends AbstractEntityCrud<ProductAttributeItem> {

    private final ProductAttributeItemRepository _repo;
    private ProductAttributeItem draggedAttrItem;

    @Autowired
    public ProductAttributeItemCrud(ProductAttributeItemRepository repo, ProductAttributeRepository attrRepo) {
        super(ProductAttributeItem.class, new Grid<>(), CrudFormBuilder.buildProductAttributeItemCrudEditor(attrRepo, true),
                FilterableCrudService.createService(repo));
        _repo = repo;
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_PRODUCT_MASTERS;
    }

    @Override
    protected void setupGrid(Grid<ProductAttributeItem> grid) {
        grid.addColumn(ProductAttributeItem::getName).setHeader("Name");
//        grid.addColumn(ProductAttributeItem::getUiOrder).setHeader("UI order");
        grid.addColumn(attrItem -> Objects.nonNull(attrItem.getAttribute()) ? attrItem.getAttribute().getName() : "NA").setHeader("Attribute");
        grid.addColumn(createFeaturedColumnRenderer()).setHeader("Don't show in menu");

        grid.setDropMode(GridDropMode.BETWEEN);
        grid.setRowsDraggable(true);
        // grid.setDropFilter(category -> isParentItem(category));

        grid.addDragStartListener(evt -> {
            draggedAttrItem = evt.getDraggedItems().get(0);
        });

        grid.addDropListener(evt -> {
            if (draggedAttrItem == null) {
                return;
            }

            ProductAttributeItem dropTarget = evt.getDropTargetItem().orElse(null);
            GridDropLocation dropLocation = evt.getDropLocation();

            boolean updated = false;
            if (dropLocation == GridDropLocation.BELOW) {
                draggedAttrItem.setUiOrder(dropTarget.getUiOrder() + 1);
                updated = true;
            } else {
                draggedAttrItem.setUiOrder(dropTarget.getUiOrder() - 1);
                updated = true;
            }

            if (updated) {
                _repo.save(draggedAttrItem);
                getGrid().getDataProvider().refreshAll();
            }

        });
    }

    private ComponentRenderer<Checkbox, ProductAttributeItem> createFeaturedColumnRenderer() {
        return new ComponentRenderer<>(Checkbox::new, (check,
                                                       productAttributeItem) -> {
            check.setValue(productAttributeItem.getDoNotShowOnUi());
            check.setEnabled(haveEditAccess());
            check.addValueChangeListener(evt -> {
                if (evt.isFromClient()) {
                    Boolean value = evt.getValue();
                    productAttributeItem.setDoNotShowOnUi(value);
                    _repo.save(productAttributeItem);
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

}