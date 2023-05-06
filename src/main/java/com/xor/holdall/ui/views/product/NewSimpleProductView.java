package com.xor.holdall.ui.views.product;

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
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.BinderValidationStatus;
import com.vaadin.flow.router.*;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.WarehouseOpeningStock;
import com.xor.holdall.data.model.product.masters.Brand;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.product.masters.ProductUnit;
import com.xor.holdall.data.model.product.masters.TaxClass;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.product.master.BrandRepository;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.data.repository.product.master.ProductUnitRepository;
import com.xor.holdall.data.repository.product.master.TaxClassRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.media.AppMediaService;
import com.xor.holdall.data.service.product.ProductGroupService;
import com.xor.holdall.ui.views.media.AppMediaMultiSelectorField;
import com.xor.holdall.ui.views.media.AppMediaSingleSelectorField;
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
import java.util.HashSet;
import java.util.Set;

@Tag("new-simple-product-view")
@Route(value = AppConstants.PAGE_NEW_SIMPLE_PRODUCT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_NEW_SIMPLE_PRODUCT)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER})
public class NewSimpleProductView extends Div implements HasNotifications, HasConfirmation, HasUrlParameter<Long> {
    private final ProductGroupService service;
    private final WarehouseRepository warehouseRepository;
    private TextField name;
    private TextField sku;
    private MultiSelectComboBox<ProductCategory> productCategory;
    private TextField barCode;
    private ComboBox<Brand> brand;

    private MultiSelectComboBox<ProductGroup> relatedProducts;

    //    private Checkbox allowBackOrders;
//    private Checkbox allowBackOrdersAllUsers;
//    private MultiSelectComboBox<AppUser> backOrdersAllowedUsers;
    //    private TextField hsnCode;

    private TinyMce description;
    private NumberField price;

    private NumberField oldPrice;
    private NumberField maxQuantitySingleOrder;
    private ComboBox<TaxClass> taxClass;
    private AppMediaSingleSelectorField featuredImage;
    private AppMediaMultiSelectorField imgGallery;
    //    private AppMediaMultiSelectorField sizeGuide;
    private ComboBox<ProductUnit> productUnit;

    private OpeningStockField openingStock;
    private Button saveButton;
    private Button cancelButton;
    private Binder<ProductGroup> binder = new BeanValidationBinder<>(ProductGroup.class);
    private String successCaption = "Product Successfully Created";

    private ProductGroup editGroup;

    @Autowired
    public NewSimpleProductView(ProductGroupService service, AppMediaService mediaService,
                                ProductCategoryRepository categoryRepo,
                                ProductUnitRepository unitRepo,
                                TaxClassRepository taxClassRepo, BrandRepository brandRepository, WarehouseRepository warehouseRepository) {
        this.service = service;
        this.warehouseRepository = warehouseRepository;
        setupLayout(mediaService, categoryRepo, unitRepo, taxClassRepo, brandRepository, warehouseRepository);
        setupBinder();
    }

    private void setupLayout(AppMediaService mediaService, ProductCategoryRepository categoryRepo,
                             ProductUnitRepository unitRepo, TaxClassRepository taxClassRepo,
                             BrandRepository brandRepository, WarehouseRepository warehouseRepository) {
        name = new TextField("Product Name");
        name.setPlaceholder("Enter product name");

        sku = new TextField("Product SKU");
        sku.setPlaceholder("Enter SKU");

//        allowBackOrders = new Checkbox("Allow backorders?");
//        allowBackOrders.addValueChangeListener(evt -> {
//            allowBackOrdersAllUsers.setVisible(evt.getValue());
//            backOrdersAllowedUsers.setVisible(evt.getValue() && !allowBackOrdersAllUsers.getValue());
//        });
//
//        allowBackOrdersAllUsers = new Checkbox("Allow backorders for all users?");
//        allowBackOrdersAllUsers.addValueChangeListener(evt -> {
//            backOrdersAllowedUsers.setVisible(!evt.getValue());
//        });
//
//        backOrdersAllowedUsers = new MultiSelectComboBox<>("Back order allowed list");
//        backOrdersAllowedUsers.setItemLabelGenerator(user -> {
//            return user.getName() + " (" + user.getUsername() + ")";
//        });
//        backOrdersAllowedUsers
//                .setDataProvider(AbstractEntityBackendDataProvider.createInstanceStringFilter(appUserRepo));

        barCode = new TextField("Barcode");
        barCode.setPlaceholder("Enter Barcode");

        brand = new ComboBox<>("Brand");
        brand.setPlaceholder("Please select brand");
        brand.setItemLabelGenerator(Brand::getBrandName);
        brand.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(brandRepository));

        relatedProducts = new MultiSelectComboBox<>("Related Products");
        relatedProducts.setPlaceholder("Please select related Products");
        relatedProducts.setItemLabelGenerator(group -> {
            return group.getName() + " (" + group.getSku() + ")";
        });
        relatedProducts.setItems(AbstractEntityBackendDataProvider.createInstance(service));

        description = new TinyMce();
        description.configure("menubar", "false");
        description.configure("plugins", "print preview importcss searchreplace autolink autosave save directionality visualblocks visualchars fullscreen image link media template codesample table charmap hr pagebreak nonbreaking anchor insertdatetime advlist lists wordcount textpattern noneditable help charmap quickbars emoticons");
        description.configure("toolbar", "undo redo | bold italic underline strikethrough | fontfamily fontsize blocks | alignleft aligncenter alignright alignjustify | outdent indent |  numlist bullist | forecolor backcolor removeformat | pagebreak | charmap emoticons | fullscreen  preview | quickimage media link table");


        price = new NumberField("Price");
        oldPrice = new NumberField("Old Price");

        maxQuantitySingleOrder = new NumberField("Maximum quantity can be purchased in single order");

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

        openingStock = new OpeningStockField(warehouseRepository);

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
        productInfoForm.add(productCategory, productUnit, brand, relatedProducts);

        pageBody.add(productInfoForm, createHr());

        Div inner1 = new Div();
        inner1.addClassNames("flex-1", "mr-l");

        Div inner2 = new Div();
        inner2.addClassNames("flex-1", "mt-l");

        Div container = new Div(inner1, inner2);
        container.addClassNames("flex", "flex-col", "mt-l");

        FormLayout salesInfoForm = new FormLayout(price, oldPrice, maxQuantitySingleOrder, taxClass);
        inner1.add(UIUtils.createH3Label("Sales Information"));
        inner1.add(salesInfoForm);

//        Label backOrderLabel = UIUtils.createLabel(FontSize.M, "Back Order Details");
//        FormLayout stockInfoForm = new FormLayout(sku, backOrderLabel, allowBackOrders,
//                allowBackOrdersAllUsers,
//                backOrdersAllowedUsers);
//        stockInfoForm.setColspan(backOrderLabel, 2);

//        allowBackOrdersAllUsers.setVisible(false);


        Label openingStockLabel = UIUtils.createLabel(FontSize.M, "Opening Stock");
        openingStockLabel.addClassNames("mt-m");
        FormLayout stockInfoForm = new FormLayout();
        stockInfoForm.add(sku, 2);
        stockInfoForm.add(barCode, 2);
        stockInfoForm.add(openingStockLabel, 2);
        stockInfoForm.add(openingStock, 2);


        inner2.add(UIUtils.createH3Label("Stock Information"));
        inner2.add(stockInfoForm);

        pageBody.add(container);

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
        sidebar.addClassNames("page-sidebar", "flex", "flex-col", "overflow-auto");

        Label featuredImageLabel = UIUtils.createH3Label("Featured Image");
        featuredImageLabel.addClassNames("mb-l", "mt-m");

        Label imgGalleryLabel = UIUtils.createH3Label("Image Gallary");
        imgGalleryLabel.addClassNames("mb-l", "mt-m");

//        sidebar.add(new Div(UIUtils.createH3Label("Featured Image"), featuredImage), createHr(),
//                new Div(imgGalleryLabel,
//                        imgGallery),
//                createHr(), new Div(UIUtils.createH3Label("Size Guide"), sizeGuide), createHr());
        sidebar.add(new Div(featuredImageLabel, featuredImage), createHr(),
                new Div(imgGalleryLabel,
                        imgGallery), createHr());

        page.add(pageBody, sidebar);
        add(page);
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
            boolean backOrderAllowdOld = false;
            boolean isNew = false;
            Long backorderUpdatedBy = SecurityUtils.getCurrentAppUser().getId();

            if (editGroup == null) {
                editGroup = new ProductGroup();
                isNew = true;
            } else {
                backOrderAllowdOld = editGroup.getBackOrderDetails().getAllowBackOrders();
            }

            binder.writeBeanIfValid(editGroup);

            if (isNew) {
                editGroup.getBackOrderDetails().setUpdatedBy(backorderUpdatedBy);
            } else if (backOrderAllowdOld != editGroup.getBackOrderDetails().getAllowBackOrders()) {
                editGroup.getBackOrderDetails().setUpdatedBy(backorderUpdatedBy);
            }

            if (!editGroup.getBackOrderDetails().getAllowBackOrders()) {
                if (CollectionUtils.isNotEmpty(editGroup.getBackOrderDetails().getBackOrderAllowedList())) {
                    editGroup.getBackOrderDetails().getBackOrderAllowedList().clear();
                }
                editGroup.getBackOrderDetails().setAllowAllUsers(false);
            }

            ProductGroup save = service.save(editGroup);
            if (save != null) {
                UI.getCurrent().navigate(ProductView.class);
            }
        } else {
            showError("Please correct errors");
        }
    }

    private Hr createHr() {
        Hr hr = new Hr();
        hr.addClassName("mt-xl");
        return hr;
    }

    private void setupBinder() {
        binder.forMemberField(price).bind("price.price");
        binder.forMemberField(oldPrice).bind("price.oldPrice");
        binder.forMemberField(taxClass).bind("price.taxClass");
        binder.forMemberField(openingStock).bind("openingStock");
//        binder.forMemberField(length).bind("shippingDetails.length");
//        binder.forMemberField(height).bind("shippingDetails.height");
//        binder.forMemberField(weight).bind("shippingDetails.weight");
//        binder.forMemberField(allowBackOrders).bind("backOrderDetails.allowBackOrders");
//        binder.forMemberField(allowBackOrdersAllUsers).bind("backOrderDetails.allowAllUsers");
//        binder.forMemberField(backOrdersAllowedUsers).bind("backOrderDetails.backOrderAllowedList");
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
                successCaption = "Product successfully updated";
            }
        } else {
            editGroup = new ProductGroup();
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
            editGroup.setOpeningStock(openingStocks);
            binder.readBean(editGroup);
        }
    }
}