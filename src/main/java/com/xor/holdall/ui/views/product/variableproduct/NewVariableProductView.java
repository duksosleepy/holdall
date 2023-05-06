package com.xor.holdall.ui.views.product.variableproduct;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import com.google.common.collect.Lists;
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
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.product.WarehouseOpeningStock;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.holdall.data.model.product.masters.Brand;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.product.masters.ProductUnit;
import com.xor.holdall.data.model.product.masters.TaxClass;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.product.attribute.ProductAttributeRepository;
import com.xor.holdall.data.repository.product.master.BrandRepository;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.data.repository.product.master.ProductUnitRepository;
import com.xor.holdall.data.repository.product.master.TaxClassRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.media.AppMediaService;
import com.xor.holdall.data.service.product.ProductGroupService;
import com.xor.holdall.ui.views.media.AppMediaMultiSelectorField;
import com.xor.holdall.ui.views.media.AppMediaSingleSelectorField;
import com.xor.holdall.ui.views.product.ProductView;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.ui.utils.css.FontSize;
import com.xor.vaadinstarter.ui.utils.css.TextColor;
import com.xor.vaadinstarter.ui.views.HasConfirmation;
import com.xor.vaadinstarter.ui.views.HasNotifications;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.vaadin.tinymce.TinyMce;

import javax.annotation.security.RolesAllowed;
import java.util.*;

@Tag("new-variable-product-view")
@Route(value = AppConstants.PAGE_NEW_VARIABLE_PRODUCT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_NEW_VARIABLE_PRODUCT)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR, SystemUserDefaultRoles.STR_ROLE_VIEWER})
public class NewVariableProductView extends Div implements HasNotifications, HasConfirmation, HasUrlParameter<Long> {

    private final ProductGroupService service;

    private final WarehouseRepository warehouseRepository;
    private TextField name;
    private TextField sku;
    private TinyMce description;
    private ComboBox<Brand> brand;

    private MultiSelectComboBox<ProductGroup> relatedProducts;

    private ComboBox<TaxClass> taxClass;
    private MultiSelectComboBox<ProductCategory> productCategory;
    private ComboBox<ProductUnit> productUnit;

    private ProductGroupSelectedAttributeInformationEditor selectedAttributes;
    private Div variationContainer;
    private ProductVariationsEditor variations;
    private AppMediaSingleSelectorField featuredImage;
    private AppMediaMultiSelectorField imgGallery;
    //    private AppMediaMultiSelectorField sizeGuide;
    private Button saveButton;
    private Button cancelButton;
    private Binder<ProductGroup> binder = new BeanValidationBinder<>(ProductGroup.class);
    private ProductGroup editGroup = new ProductGroup();

    @Autowired
    public NewVariableProductView(ProductGroupService service, AppMediaService mediaService, ProductAttributeRepository attributeRepo,
                                  ProductCategoryRepository categoryRepo, ProductUnitRepository unitRepo, TaxClassRepository taxClassRepo,
                                  BrandRepository brandRepository, WarehouseRepository warehouseRepository) {
        this.service = service;
        this.warehouseRepository = warehouseRepository;
        setupLayout(mediaService, attributeRepo, categoryRepo, unitRepo, taxClassRepo, brandRepository);
        setupBinder();
    }

    private void setupLayout(AppMediaService mediaService, ProductAttributeRepository attributeRepo,
                             ProductCategoryRepository categoryRepo, ProductUnitRepository unitRepo,
                             TaxClassRepository taxClassRepo, BrandRepository brandRepository) {

        name = new TextField("Product Name");
        name.setPlaceholder("Enter product name");

        sku = new TextField("Product SKU");
        sku.setPlaceholder("Enter SKU");

        description = new TinyMce();
        description.configure("menubar", "false");
        description.configure("plugins", "print preview importcss searchreplace autolink autosave save directionality visualblocks visualchars fullscreen image link media template codesample table charmap hr pagebreak nonbreaking anchor insertdatetime advlist lists wordcount textpattern noneditable help charmap quickbars emoticons");
        description.configure("toolbar", "undo redo | bold italic underline strikethrough | fontfamily fontsize blocks | alignleft aligncenter alignright alignjustify | outdent indent |  numlist bullist | forecolor backcolor removeformat | pagebreak | charmap emoticons | fullscreen  preview | quickimage media link table");
        description.setHeight("300px");

        brand = new ComboBox<>("Brand");
        brand.setPlaceholder("Select Brand");
        brand.setItemLabelGenerator(Brand::getBrandName);
        brand.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(brandRepository));

        relatedProducts = new MultiSelectComboBox<>("Related Products");
        relatedProducts.setPlaceholder("Please select related Products");
        relatedProducts.setItemLabelGenerator(group -> {
            return group.getName() + " (" + group.getSku() + ")";
        });
        relatedProducts.setItems(AbstractEntityBackendDataProvider.createInstance(service));

        taxClass = new ComboBox<>("Tax Class");
        taxClass.setPlaceholder("Select Tax Class");
        taxClass.setItemLabelGenerator(TaxClass::getName);
        taxClass.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(taxClassRepo));

        featuredImage = new AppMediaSingleSelectorField(mediaService);
        imgGallery = new AppMediaMultiSelectorField(mediaService);
//        sizeGuide = new AppMediaMultiSelectorField(mediaService);

        productUnit = new ComboBox<>("Product Unit");
        productUnit.setPlaceholder("Select Unit");
        productUnit.setItemLabelGenerator(ProductUnit::getUnit);
        productUnit.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(unitRepo));

        productCategory = new MultiSelectComboBox<>("Product Category");
        productCategory.setPlaceholder("Select Product Category");
        productCategory.setDataProvider(AbstractEntityBackendDataProvider.createInstanceStringFilter(categoryRepo));

        selectedAttributes = new ProductGroupSelectedAttributeInformationEditor(attributeRepo);
        selectedAttributes.addValueChangeListener(evt -> {
            if (evt.isFromClient()) {
                updateVariations();
            }
            variationContainer.setVisible(CollectionUtils.isNotEmpty(evt.getValue()));
        });

        Div page = new Div();
        page.addClassName("backend-page");

        Div pageBody = new Div();
        pageBody.addClassName("page-body");

        pageBody.add(UIUtils.createH3Label("Product Information"));

        FormLayout productInfoForm = new FormLayout();
        productInfoForm.setResponsiveSteps(new ResponsiveStep("0", 1), new ResponsiveStep("500px", 2));

        var descriptionLabel = UIUtils.createLabel(FontSize.S, TextColor.SECONDARY,"Description");
        descriptionLabel.addClassNames("mt-s");

        productInfoForm.add(name, 2);
        productInfoForm.add(descriptionLabel, 2);
        productInfoForm.add(description, 2);
        productInfoForm.add(sku, 2);
        productInfoForm.add(brand, taxClass);
        productInfoForm.add(relatedProducts, 2);
        productInfoForm.add(productCategory, productUnit);
        productInfoForm.add(selectedAttributes, 2);


        pageBody.add(productInfoForm);

        variations = new ProductVariationsEditor(mediaService, warehouseRepository);

        variationContainer = new Div();
        variationContainer.add(variations);
        variationContainer.setVisible(false);

        pageBody.add(variationContainer);

        Div buttonContainer = new Div();
        buttonContainer.addClassNames("flex", "justify-end", "items-end", "gap-m", "w-full", "mt-xl");

        saveButton = UIUtils.createPrimaryButton("Save", VaadinIcon.CHECK_CIRCLE);
        cancelButton = UIUtils.createErrorButton("Cancel", VaadinIcon.CLOSE_CIRCLE);

        saveButton.addClickListener(evt -> {
            this.saveProduct();
        });

        cancelButton.addClickListener(evt -> {
            this.cancelOperation();
        });

        if (SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR)) {
            buttonContainer.add(saveButton, cancelButton);
        } else {
            buttonContainer.add(cancelButton);
        }

        pageBody.add(buttonContainer);

        Div sidebar = new Div();
        sidebar.addClassNames("page-sidebar", "flex", "flex-col");

        Label featuredImageLabel = UIUtils.createH3Label("Featured Image");
        featuredImageLabel.addClassNames("mb-l", "mt-m");

        Label imgGalleryLabel = UIUtils.createH3Label("Image Gallary");
        imgGalleryLabel.addClassNames("mb-l", "mt-m");

//        sidebar.add(new Div(UIUtils.createH3Label("Featured Image"), featuredImage), createHr(), new Div(imgGalleryLabel, imgGallery), createHr(), new Div(UIUtils.createH3Label("Size Guide"), sizeGuide), createHr());
        sidebar.add(new Div(featuredImageLabel, featuredImage),
                createHr(), new Div(imgGalleryLabel, imgGallery), createHr());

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

        List<List<ProductAttributeItem>> allSelectedAttrItemsList = new ArrayList<>();
        if (StringUtils.isNotBlank(editGroup.getName()) && CollectionUtils.isNotEmpty(selectedAttributes.getValue())) {

            var selectedGroupInformation = selectedAttributes.getValue();
            for (var selectedGI : selectedGroupInformation) {
                if (CollectionUtils.isNotEmpty(selectedGI.getSelectedAttributeItems())) {
                    allSelectedAttrItemsList.add(new ArrayList<>(selectedGI.getSelectedAttributeItems()));
                }
            }
        }

        if (CollectionUtils.isNotEmpty(allSelectedAttrItemsList)) {
            List<List<ProductAttributeItem>> cartesianProduct = Lists.cartesianProduct(allSelectedAttrItemsList);
            for (var productVariationAttrItems : cartesianProduct) {
                var warehouses = CommonUtils.iterableToList(warehouseRepository.findAll());
                Set<WarehouseOpeningStock> openingStocks = new HashSet<>();
                if (CollectionUtils.isNotEmpty(warehouses)) {
                    for (var warehouse :
                            warehouses) {
                        var warehouseOp = new WarehouseOpeningStock();
                        warehouseOp.setWarehouse(warehouse);
                        warehouseOp.setStock(0D);
                        openingStocks.add(warehouseOp);
                    }

                }

                result.add(new ProductVariation(editGroup, productVariationAttrItems, openingStocks));
            }
        }

        variations.setValue(result);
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
        if (!SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR)) {
            showError("You are not authorized to perform this action");
            return;
        }

        BinderValidationStatus<ProductGroup> validate = binder.validate();
        if (validate.isOk()) {
//            Map<Long, Boolean> backOrderAllowdOld = new HashMap<>();
//            Long backorderUpdatedBy = SecurityUtils.getCurrentAppUser().getId();


//            else {
//                editGroup.getVariations().forEach(variation -> {
//                    backOrderAllowdOld.put(variation.getId(), variation.getBackOrderDetails().getAllowBackOrders());
//                });
//            }


//            editGroup.getVariations().forEach(variation -> {
//                if (backOrderAllowdOld != null && backOrderAllowdOld.size() > 0) {
//                    if (backOrderAllowdOld.get(variation.getId()) != editGroup.getBackOrderDetails()
//                            .getAllowBackOrders()) {
//                        variation.getBackOrderDetails().setUpdatedBy(backorderUpdatedBy);
//                    }
//                } else {
//                    if (variation.getBackOrderDetails().getAllowBackOrders()) {
//                        variation.getBackOrderDetails().setUpdatedBy(backorderUpdatedBy);
//                    }
//                }
//            });


            var selectedGroupInformation = selectedAttributes.getValue();
            if (CollectionUtils.isEmpty(selectedGroupInformation)) {
                showError("Please select attributes");
                return;
            }

            if (editGroup == null) {
                editGroup = new ProductGroup();
            }
            binder.writeBeanIfValid(editGroup);
            editGroup.setHasVariations(true);

//            for (ProductAttributeItem attrItem : attrItems) {
//                var attribute = attrItem.getAttribute();
//
//                if (CollectionUtils.isEmpty(editGroup.getSelectedAttributes())) {
//                    editGroup.setSelectedAttributes(new HashSet<>());
//
//                    ProductGroupAttributeInformation groupAttributeInformation = new ProductGroupAttributeInformation();
//                    groupAttributeInformation.setAttribute(attribute);
//                    groupAttributeInformation.getSelectedAttributeItems().add(attrItem);
//
//                    editGroup.getSelectedAttributes().add(groupAttributeInformation);
//                } else {
//                    var selectedAttrInfoGroups = editGroup.getSelectedAttributes();
//                    for (var selectedInfo : selectedAttrInfoGroups) {
//                        if (Objects.equals(attribute.getId(), selectedInfo.getAttribute().getId())) {
//                            selectedInfo.getSelectedAttributeItems().add(attrItem);
//                        }
//                    }
//
//                }
//            }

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
            selectedAttributes.setVisible(false);
            variations.setEditMode(true);
        } else {
            selectedAttributes.setVisible(true);
            variations.setEditMode(false);
        }
    }
}