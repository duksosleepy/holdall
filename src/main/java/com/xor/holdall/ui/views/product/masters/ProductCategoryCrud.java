package com.xor.holdall.ui.views.product.masters;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.grid.dnd.GridDropLocation;
import com.vaadin.flow.component.grid.dnd.GridDropMode;
import com.vaadin.flow.component.treegrid.TreeGrid;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.data.service.media.AppMediaService;
import com.xor.holdall.ui.crud.CrudFormBuilder;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrudTreeGrid;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;

import javax.annotation.security.RolesAllowed;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;

@Tag("product-category-view")
@SpringComponent
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Route(value = AppConstants.PAGE_PRODUCT_CATEGORY_MASTERS, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_PRODUCT_CATEGORY_MASTERS)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER})
public class ProductCategoryCrud extends AbstractEntityCrudTreeGrid<ProductCategory> {
    private static final long serialVersionUID = 205837012709921869L;
    private final ProductCategoryRepository _repo;
    private ProductCategory draggedCategory = null;

    public ProductCategoryCrud(ProductCategoryRepository repo, AppMediaService mediaService) {
        super(ProductCategory.class, new TreeGrid<>(), CrudFormBuilder.buildProductCategoryCrudEditor(repo, mediaService),
                FilterableCrudService.createService(repo));
        this._repo = repo;
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_PRODUCT_MASTERS;
    }

    @Override
    protected void setupGrid(TreeGrid<ProductCategory> grid) {
        grid.addHierarchyColumn(ProductCategory::getCategory).setHeader(EComAppUtils.getTranslatedText("productCategory.category")).setAutoWidth(true)
                .setResizable(true);
        grid.addColumn(category -> {
            return Objects.isNull(category.getParentCategory()) ? "NA" : category.getParentCategory().getCategory();
        }).setHeader(EComAppUtils.getTranslatedText("productCategory.parent"));
        grid.addColumn(createFeaturedColumnRenderer()).setHeader(EComAppUtils.getTranslatedText("productCategory.featured"));
        grid.addColumn(createInMenuColumnRenderer()).setHeader(EComAppUtils.getTranslatedText("productCategory.inMenu"));
        grid.addColumn(createForMenColumnRenderer()).setHeader(EComAppUtils.getTranslatedText("productCategory.forMen"));
        grid.addColumn(createForWomenColumnRenderer()).setHeader(EComAppUtils.getTranslatedText("productCategory.forWomen"));
        grid.addColumn(createForShowInShopFiltersRenderer()).setHeader(EComAppUtils.getTranslatedText("productCategory.shopFilter"));

        grid.setDropMode(GridDropMode.ON_TOP_OR_BETWEEN);
        grid.setRowsDraggable(true);
        // grid.setDropFilter(category -> isParentItem(category));

        grid.addDragStartListener(evt -> {
            draggedCategory = evt.getDraggedItems().get(0);
        });

        grid.addDropListener(evt -> {
            if (draggedCategory == null) {
                return;
            }

            ProductCategory dropTarget = evt.getDropTargetItem().orElse(null);
            if (dropTarget == null || draggedCategory.getId().equals(dropTarget.getId())) {
                return;
            }

            boolean updated = false;
            GridDropLocation dropLocation = evt.getDropLocation();

            if (dropLocation == GridDropLocation.ON_TOP) {
                if (isParentItem(draggedCategory)) {
                    showError(draggedCategory.getCategory()
                            + " is parent category, it can not be added to another parent category");
                    return;
                }

                draggedCategory
                        .setParentCategory(isParentItem(dropTarget) ? dropTarget : dropTarget.getParentCategory());
                updated = true;
            } else {
                if (isParentItem(draggedCategory) && dropTarget.getParentCategory() != null) {
                    showError(draggedCategory.getCategory()
                            + " is parent category, it can not be added to another parent category");
                    return;
                }

                if (!isParentItem(draggedCategory)) {
                    draggedCategory.setParentCategory(dropTarget.getParentCategory());
                }

                if (dropLocation == GridDropLocation.BELOW) {
                    draggedCategory.setUiOrder(dropTarget.getUiOrder() + 1);
                    updated = true;
                } else {
                    draggedCategory.setUiOrder(dropTarget.getUiOrder() - 1);
                    updated = true;
                }
            }

            if (updated) {
                _repo.save(draggedCategory);
                refreshGrid();
                grid.expand(Arrays.asList(isParentItem(dropTarget) ? dropTarget : dropTarget.getParentCategory()));
            }

            draggedCategory = null;
        });
    }

    private ComponentRenderer<Checkbox, ProductCategory> createFeaturedColumnRenderer() {
        return new ComponentRenderer<>(Checkbox::new, (check,
                                                       category) -> {
            check.setValue(category.getFeatured());
            check.setEnabled(haveEditAccess());
            check.addValueChangeListener(evt -> {
                if (evt.isFromClient()) {
                    Boolean value = evt.getValue();
                    category.setFeatured(value);
                    _repo.save(category);
                    getGrid().getDataProvider().refreshAll();
                }
            });
        });
    }

    private ComponentRenderer<Checkbox, ProductCategory> createInMenuColumnRenderer() {
        return new ComponentRenderer<>(Checkbox::new, (check,
                                                       category) -> {
            check.setValue(category.getShowInMenu());
            check.setEnabled(haveEditAccess());
            check.addValueChangeListener(evt -> {
                if (evt.isFromClient()) {
                    Boolean value = evt.getValue();
                    category.setShowInMenu(value);
                    _repo.save(category);
                    getGrid().getDataProvider().refreshAll();
                }
            });
        });
    }

    private ComponentRenderer<Checkbox, ProductCategory> createForMenColumnRenderer() {
        return new ComponentRenderer<>(Checkbox::new, (check,
                                                       category) -> {

            check.setValue(category.isForMen());
            check.setEnabled(haveEditAccess());
            check.addValueChangeListener(evt -> {
                if (evt.isFromClient()) {
                    Boolean value = evt.getValue();
                    category.setForMen(value);
                    _repo.save(category);
                    getGrid().getDataProvider().refreshAll();
                }
            });
        });
    }


    private ComponentRenderer<Checkbox, ProductCategory> createForWomenColumnRenderer() {
        return new ComponentRenderer<>(Checkbox::new, (check,
                                                       category) -> {
            check.setValue(category.isForWomen());
            check.setEnabled(haveEditAccess());
            check.addValueChangeListener(evt -> {
                if (evt.isFromClient()) {
                    Boolean value = evt.getValue();
                    category.setForWomen(value);
                    _repo.save(category);
                    getGrid().getDataProvider().refreshAll();
                }
            });
        });
    }

    private ComponentRenderer<Checkbox, ProductCategory> createForShowInShopFiltersRenderer() {
        return new ComponentRenderer<>(Checkbox::new, (check,
                                                       category) -> {

            check.setValue(category.isShowInFilters());
            check.setEnabled(haveEditAccess());
            check.addValueChangeListener(evt -> {
                if (evt.isFromClient()) {
                    Boolean value = evt.getValue();
                    category.setShowInFilters(value);
                    _repo.save(category);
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
    public Stream<ProductCategory> getChildItems(ProductCategory item) {
        if (getService().getRepository() instanceof ProductCategoryRepository) {
            return ((ProductCategoryRepository) getService().getRepository())
                    .findAllByParentCategoryAndApprovalStatusIn(item, ApprovalStatus.getActiveCompatibleStatus())
                    .stream();
        }

        return new ArrayList<ProductCategory>().stream();
    }

    @Override
    public boolean isParentItem(ProductCategory item) {
        return item.getParentCategory() == null;
    }

    @Override
    public String getEntityName() {
        return EComAppUtils.getTranslatedText("productCategory.categoryNew");
    }

    @Override
    public String getEditEntityName() {
        return EComAppUtils.getTranslatedText("productCategory.categoryEdit");
    }
}