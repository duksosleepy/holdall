package com.xor.holdall.ui.views.product.masters;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.product.masters.Brand;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.product.master.BrandRepository;
import com.xor.holdall.data.service.media.AppMediaService;
import com.xor.holdall.ui.crud.CrudFormBuilder;
import com.xor.holdall.ui.views.media.AppMediaSingleSelectorField;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;

import javax.annotation.security.RolesAllowed;

@Tag("brand-crud-view")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Route(value = AppConstants.PAGE_BRAND_MASTERS, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_BRAND_MASTERS)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER})
public class BrandCrud extends AbstractEntityCrud<Brand> {

    private final BrandRepository _repo;

    public BrandCrud(BrandRepository repo, AppMediaService mediaService) {
        super(Brand.class, new Grid<>(), buildBrandCrudEditor(mediaService),
                FilterableCrudService.createService(repo));
        this._repo = repo;
    }

    public static CrudEntityEditor<Brand> buildBrandCrudEditor(AppMediaService mediaService) {
        TextField brandName = new TextField(EComAppUtils.getTranslatedText("brand.brandName"));
        brandName.setPlaceholder("Enter Brand Name");
        brandName.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        TextField brandNameVN = new TextField(EComAppUtils.getTranslatedText("brand.brandNameVN"));
        brandNameVN.setPlaceholder("Enter Brand Name");
        brandNameVN.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        IntegerField uiOrder = new IntegerField(EComAppUtils.getTranslatedText("brand.uiOrder"));
        uiOrder.setPlaceholder("Enter UI Order");
        uiOrder.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        AppMediaSingleSelectorField brandImage = new AppMediaSingleSelectorField(mediaService);
        var brandImageLabel = new Div(UIUtils.createH3Label(EComAppUtils.getTranslatedText("brand.image")));
        brandImageLabel.addClassNames("mt-l", "mb-m");

        FormLayout form = new FormLayout(brandName, brandNameVN, uiOrder, brandImageLabel, brandImage);
        BeanValidationBinder<Brand> binder = new BeanValidationBinder<>(Brand.class);

        binder.bind(brandName, "brandName");
        binder.bind(brandNameVN, "brandNameVN");
        binder.forField(uiOrder).bind("uiOrder");
        binder.bind(brandImage, "brandImage");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<Brand>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_PRODUCT_MASTERS;
    }

    @Override
    protected void setupGrid(Grid<Brand> grid) {
        grid.addColumn(Brand::getBrandName).setHeader(EComAppUtils.getTranslatedText("brand.brandName"));
        grid.addColumn(Brand::getUiOrder).setHeader(EComAppUtils.getTranslatedText("brand.uiOrder"));
        grid.addColumn(createFeaturedColumnRenderer()).setHeader(EComAppUtils.getTranslatedText("brand.featuredBrand"));
        grid.addColumn(createInShopFiltersColumnRenderer()).setHeader(EComAppUtils.getTranslatedText("brand.shopFilter"));
    }

    private ComponentRenderer<Checkbox, Brand> createFeaturedColumnRenderer() {
        return new ComponentRenderer<>(Checkbox::new, (check,
                                                       brand) -> {
            check.setValue(brand.isFeatured());
            check.setEnabled(haveEditAccess());
            check.addValueChangeListener(evt -> {
                if (evt.isFromClient()) {
                    Boolean value = evt.getValue();
                    brand.setFeatured(value);
                    _repo.save(brand);
                    getGrid().getDataProvider().refreshAll();
                }
            });
        });
    }

    private ComponentRenderer<Checkbox, Brand> createInShopFiltersColumnRenderer() {
        return new ComponentRenderer<>(Checkbox::new, (check,
                                                       brand) -> {

            check.setValue(brand.isShowInFilters());
            check.setEnabled(haveEditAccess());
            check.addValueChangeListener(evt -> {
                if (evt.isFromClient()) {
                    Boolean value = evt.getValue();
                    brand.setShowInFilters(value);
                    _repo.save(brand);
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
        return EComAppUtils.getTranslatedText("brand.brandClassNew");
    }

    @Override
    public String getEditEntityName() {
        return EComAppUtils.getTranslatedText("brand.editBrand");
    }
}