package com.xor.holdall.ui.views.product;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import com.vaadin.flow.component.AbstractField.ComponentValueChangeEvent;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Hr;
import com.vaadin.flow.component.html.Label;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.BinderValidationStatus;
import com.vaadin.flow.router.*;
import com.xor.groundwork.domain.repositories.AppUserDataRepository;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.product.attribute.ProductAttribute;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.product.masters.ProductUnit;
import com.xor.holdall.data.model.product.masters.TaxClass;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.product.attribute.ProductAttributeRepository;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.data.repository.product.master.ProductUnitRepository;
import com.xor.holdall.data.repository.product.master.TaxClassRepository;
import com.xor.holdall.data.service.media.AppMediaService;
import com.xor.holdall.data.service.product.ProductGroupService;
import com.xor.holdall.ui.views.media.AppMediaMultiSelectorField;
import com.xor.holdall.ui.views.media.AppMediaSingleSelectorField;
import com.xor.holdall.ui.views.product.productvariation.ProductVariationsEditor;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.ui.views.HasConfirmation;
import com.xor.vaadinstarter.ui.views.HasNotifications;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.RolesAllowed;
import java.util.*;

@Tag("new-variable-product-view")
@Route(value = AppConstants.PAGE_NEW_VARIABLE_PRODUCT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_NEW_VARIABLE_PRODUCT)
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER })
public class NewVariableProductView extends Div implements HasNotifications, HasConfirmation, HasUrlParameter<Long> {

    private TextField name;
    private TextField sku;
    private TextField hsnCode;
    private TextArea description;
    private MultiSelectComboBox<ProductCategory> productCategory;
    private ComboBox<ProductUnit> productUnit;
    private ComboBox<TaxClass> taxClass;
    private MultiSelectComboBox<ProductAttribute> productAttributes;
    private MultiSelectComboBox<ProductAttributeItem> productAttributesItems;

    private Div variationConrainer;
    private ProductVariationsEditor variations;

    private AppMediaSingleSelectorField featuredImage;
    private AppMediaMultiSelectorField imgGallery;
    private AppMediaMultiSelectorField sizeGuide;

    private Button saveButton;
    private Button cancelButton;

    private Binder<ProductGroup> binder = new BeanValidationBinder<>(ProductGroup.class);

    private final ProductGroupService service;

    private ProductGroup editGroup = new ProductGroup();

    @Autowired
    public NewVariableProductView(ProductGroupService service, AppMediaService mediaService,
            ProductAttributeRepository attributeRepo,
            ProductCategoryRepository categoryRepo,
            ProductUnitRepository unitRepo,
            TaxClassRepository taxClassRepo, AppUserDataRepository appUserRepo) {
        this.service = service;
        setupLayout(mediaService, attributeRepo, categoryRepo, unitRepo, taxClassRepo, appUserRepo);
        setupBinder();
    }

    private void setupLayout(AppMediaService mediaService, ProductAttributeRepository attributeRepo,
            ProductCategoryRepository categoryRepo,
            ProductUnitRepository unitRepo,
            TaxClassRepository taxClassRepo, AppUserDataRepository appUserRepo) {

        name = new TextField("Product Name");
        name.setPlaceholder("Enter product name");

        sku = new TextField("Product SKU");
        sku.setPlaceholder("Enter SKU");

        hsnCode = new TextField("HSN Code");
        hsnCode.setPlaceholder("Enter HSN code");

        description = new TextArea("Description");

        taxClass = new ComboBox<>("Tax Class");
        taxClass.setPlaceholder("Select Tax Class");
        taxClass.setItemLabelGenerator(TaxClass::getName);
        taxClass.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(taxClassRepo));

        featuredImage = new AppMediaSingleSelectorField(mediaService);
        imgGallery = new AppMediaMultiSelectorField(mediaService);
        sizeGuide = new AppMediaMultiSelectorField(mediaService);

        productUnit = new ComboBox<>("Product Unit");
        productUnit.setPlaceholder("Select Unit");
        productUnit.setItemLabelGenerator(ProductUnit::getUnit);
        productUnit.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(unitRepo));

        productCategory = new MultiSelectComboBox<>("Product Category");
        productCategory.setPlaceholder("Select Product Category");
        productCategory.setDataProvider(AbstractEntityBackendDataProvider.createInstanceStringFilter(categoryRepo));

        productAttributes = new MultiSelectComboBox<>("Product Attributes");
        productAttributes.setPlaceholder("Select Product Attributes");
        productAttributes.setItemLabelGenerator(ProductAttribute::getName);
        productAttributes.setDataProvider(AbstractEntityBackendDataProvider.createInstanceStringFilter(attributeRepo));
        productAttributes.addValueChangeListener(evt -> {
            this.attributesChanged(evt);
        });

        productAttributesItems = new MultiSelectComboBox<>("Product Attribute Items");
        productAttributesItems.setPlaceholder("Select Product Attribute Items");
        productAttributesItems.setItemLabelGenerator(ProductAttributeItem::getName);
        productAttributesItems.addValueChangeListener(evt -> {
            if (evt.isFromClient()) {
                this.updateVariations();
            }
        });

        Div page = new Div();
        page.addClassName("backend-page");

        Div pageBody = new Div();
        pageBody.addClassName("page-body");

        pageBody.add(UIUtils.createH3Label("Product Information"));

        FormLayout productInfoForm = new FormLayout();
        productInfoForm.setResponsiveSteps(new ResponsiveStep("0", 1), new ResponsiveStep("500px", 2));

        productInfoForm.add(name, 2);
        productInfoForm.add(description, 2);
        productInfoForm.add(sku, 2);
        productInfoForm.add(hsnCode);
        productInfoForm.add(productCategory);
        productInfoForm.add(productUnit);
        productInfoForm.add(taxClass);
        productInfoForm.add(productAttributes, productAttributesItems);

        pageBody.add(productInfoForm, createHr());

        variations = new ProductVariationsEditor(appUserRepo);

        variationConrainer = new Div();
        variationConrainer.add(variations);
        variationConrainer.setVisible(false);

        pageBody.add(variationConrainer);

        Div buttonContainer = new Div();
        buttonContainer.addClassNames("flex", "justify-end", "items-end", "gap-m", "w-full", "mt-xl");

        saveButton = UIUtils.createPrimaryButton("Save", VaadinIcon.CHECK_CIRCLE);
        cancelButton = UIUtils.createErrorButton("Cancel", VaadinIcon.CLOSE_CIRCLE);

        saveButton.setDisableOnClick(true);
        saveButton.addClickListener(evt -> {
            this.saveProduct();
        });

        cancelButton.addClickListener(evt -> {
            this.cancelOperation();
        });

        if (SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR)) {
            buttonContainer.add(saveButton, cancelButton);
        } else {
            buttonContainer.add(cancelButton);
        }

        pageBody.add(buttonContainer);

        Div sidebar = new Div();
        sidebar.addClassNames("page-sidebar", "flex", "flex-col");

        Label imgGalleryLabel = UIUtils.createH3Label("Image Gallary");
        imgGalleryLabel.addClassNames("mb-l", "mt-m");

        sidebar.add(new Div(UIUtils.createH3Label("Featured Image"), featuredImage), createHr(),
                new Div(imgGalleryLabel,
                        imgGallery),
                createHr(), new Div(UIUtils.createH3Label("Size Guide"), sizeGuide), createHr());

        page.add(pageBody, sidebar);
        add(page);
    }

    private void updateVariations() {
        binder.writeBeanIfValid(editGroup);

        if (Objects.isNull(variations.getValue())) {
            variations.setValue(new TreeSet<>());
        }

        // variations.getValue().clear();

        SortedSet<ProductVariation> result = new TreeSet<>();
        if (StringUtils.isNotBlank(editGroup.getName())
                && CollectionUtils.isNotEmpty(productAttributesItems.getValue())) {
            productAttributesItems.getValue().forEach(item -> {
                result.add(new ProductVariation(editGroup, productAttributes.getValue(), Arrays.asList(item)));
            });

        }
        variations.setValue(result);
    }

    private void attributesChanged(
            ComponentValueChangeEvent<MultiSelectComboBox<ProductAttribute>, Set<ProductAttribute>> evt) {
        variationConrainer.setVisible(!productAttributes.getValue().isEmpty());
        Set<ProductAttribute> value = productAttributes.getValue();
        Set<ProductAttributeItem> items = new HashSet<>();
        for (ProductAttribute productAttribute : value) {
            items.addAll(productAttribute.getItems());
        }
        productAttributesItems.setItems(items);

        if (evt.isFromClient()) {
            updateVariations();
        }
    }

    private Hr createHr() {
        Hr hr = new Hr();
        hr.addClassName("mt-l");
        return hr;
    }

    private void cancelOperation() {
        reset();
        UI.getCurrent().navigate(ProductView.class);
    }

    private void reset() {
        binder.readBean(null);
    }

    private void saveProduct() {
        if (!SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR)) {
            showError("You are not authorized to perform this action");
            return;
        }

        BinderValidationStatus<ProductGroup> validate = binder.validate();
        if (validate.isOk()) {
            Map<Long, Boolean> backOrderAllowdOld = new HashMap<>();
            Long backorderUpdatedBy = SecurityUtils.getCurrentAppUser().getId();

            if (editGroup == null) {
                editGroup = new ProductGroup();
            } else {
                editGroup.getVariations().forEach(variation -> {
                    backOrderAllowdOld.put(variation.getId(), variation.getBackOrderDetails().getAllowBackOrders());
                });
            }

            binder.writeBeanIfValid(editGroup);

            editGroup.getVariations().forEach(variation -> {
                if (backOrderAllowdOld != null && backOrderAllowdOld.size() > 0) {
                    if (backOrderAllowdOld.get(variation.getId()) != editGroup.getBackOrderDetails()
                            .getAllowBackOrders()) {
                        variation.getBackOrderDetails().setUpdatedBy(backorderUpdatedBy);
                    }
                } else {
                    if (variation.getBackOrderDetails().getAllowBackOrders()) {
                        variation.getBackOrderDetails().setUpdatedBy(backorderUpdatedBy);
                    }
                }
            });

            service.save(editGroup);
            UI.getCurrent().navigate(ProductView.class);
        } else {
            showError("Please correct errors");
        }
    }

    private void setupBinder() {
        binder.forMemberField(taxClass).bind("price.taxClass");
        binder.bindInstanceFields(this);

        binder.addValueChangeListener(evt -> {
            saveButton.setEnabled(true);
        });
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Long parameter) {
        if (parameter != null) {
            editGroup = service.findById(parameter).orElse(null);

            if (editGroup != null) {
                binder.readBean(editGroup);
            }
        }
    }
}
