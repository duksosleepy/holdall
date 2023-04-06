package com.xor.holdall.ui.views.product;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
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
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.repositories.AppUserDataRepository;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.product.masters.ProductUnit;
import com.xor.holdall.data.model.product.masters.TaxClass;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.data.repository.product.master.ProductUnitRepository;
import com.xor.holdall.data.repository.product.master.TaxClassRepository;
import com.xor.holdall.data.service.media.AppMediaService;
import com.xor.holdall.data.service.product.ProductGroupService;
import com.xor.holdall.ui.views.media.AppMediaMultiSelectorField;
import com.xor.holdall.ui.views.media.AppMediaSingleSelectorField;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.ui.utils.css.FontSize;
import com.xor.vaadinstarter.ui.views.HasConfirmation;
import com.xor.vaadinstarter.ui.views.HasNotifications;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.RolesAllowed;

@Tag("new-simple-product-view")
@Route(value = AppConstants.PAGE_NEW_SIMPLE_PRODUCT, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_NEW_SIMPLE_PRODUCT)
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER })
public class NewSimpleProductView extends Div implements HasNotifications, HasConfirmation, HasUrlParameter<Long> {
    private TextField name;
    private TextField sku;
    private NumberField availableStock;
    private Checkbox allowBackOrders;
    private Checkbox allowBackOrdersAllUsers;
    private MultiSelectComboBox<AppUser> backOrdersAllowedUsers;
    private TextField hsnCode;
    private TextArea description;
    private NumberField salePrice;
    private NumberField price;
    private ComboBox<TaxClass> taxClass;

    private AppMediaSingleSelectorField featuredImage;
    private AppMediaMultiSelectorField imgGallery;
    private AppMediaMultiSelectorField sizeGuide;

    private ComboBox<ProductUnit> productUnit;

//    private NumberField length;
//    private NumberField width;
//    private NumberField height;
//    private NumberField weight;

    private MultiSelectComboBox<ProductCategory> productCategory;

    private Button saveButton;
    private Button cancelButton;

    private Binder<ProductGroup> binder = new BeanValidationBinder<>(ProductGroup.class);

    private final ProductGroupService service;
    private String successCaption = "Product Successfully Created";

    private ProductGroup editGroup;

    @Autowired
    public NewSimpleProductView(ProductGroupService service, AppMediaService mediaService,
            ProductCategoryRepository categoryRepo,
            ProductUnitRepository unitRepo,
            TaxClassRepository taxClassRepo, AppUserDataRepository appUserRepo) {
        this.service = service;
        setupLayout(mediaService, categoryRepo, unitRepo, taxClassRepo, appUserRepo);
        setupBinder();
    }

    private void setupLayout(AppMediaService mediaService, ProductCategoryRepository categoryRepo,
            ProductUnitRepository unitRepo,
            TaxClassRepository taxClassRepo, AppUserDataRepository appUserRepo) {
        name = new TextField("Product Name");
        name.setPlaceholder("Enter product name");

        sku = new TextField("Product SKU");
        sku.setPlaceholder("Enter SKU");

        availableStock = new NumberField("Available Stock");
        availableStock.setPlaceholder("Enter Stock");

        allowBackOrders = new Checkbox("Allow backorders?");
        allowBackOrders.addValueChangeListener(evt -> {
            allowBackOrdersAllUsers.setVisible(evt.getValue());
            backOrdersAllowedUsers.setVisible(evt.getValue() && !allowBackOrdersAllUsers.getValue());
        });

        allowBackOrdersAllUsers = new Checkbox("Allow backorders for all users?");
        allowBackOrdersAllUsers.addValueChangeListener(evt -> {
            backOrdersAllowedUsers.setVisible(!evt.getValue());
        });

        backOrdersAllowedUsers = new MultiSelectComboBox<>("Back order allowed list");
        backOrdersAllowedUsers.setItemLabelGenerator(user -> {
            return user.getName() + " (" + user.getUsername() + ")";
        });
        backOrdersAllowedUsers
                .setDataProvider(AbstractEntityBackendDataProvider.createInstanceStringFilter(appUserRepo));

        hsnCode = new TextField("HSN Code");
        hsnCode.setPlaceholder("Enter HSN code");

        description = new TextArea("Description");

        salePrice = new NumberField("Sale Price");
        price = new NumberField("Price");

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

//        length = new NumberField("Length");
//        width = new NumberField("Width");
//        height = new NumberField("Height");
//        weight = new NumberField("Weight");

        productCategory = new MultiSelectComboBox<>("Product Category");
        productCategory.setPlaceholder("Select Product Category");
        productCategory.setDataProvider(AbstractEntityBackendDataProvider.createInstanceStringFilter(categoryRepo));

        Div page = new Div();
        page.addClassName("backend-page");

        Div pageBody = new Div();
        pageBody.addClassName("page-body");

        pageBody.add(UIUtils.createH3Label("Product Information"));

        FormLayout productInfoForm = new FormLayout();
        productInfoForm.setResponsiveSteps(new ResponsiveStep("0", 1), new ResponsiveStep("500px", 2));

        productInfoForm.add(name, 2);
        productInfoForm.add(description, 2);
        productInfoForm.add(productCategory);
        productInfoForm.add(productUnit);

        pageBody.add(productInfoForm, createHr());

        Div inner1 = new Div();
        inner1.addClassNames("flex-1", "mr-l");

        Div inner2 = new Div();
        inner2.addClassName("flex-1");

        Div container = new Div(inner1, inner2);
        container.addClassNames("flex", "mt-l");

        FormLayout salesInfoForm = new FormLayout(price, salePrice, hsnCode, taxClass);
        inner1.add(UIUtils.createH3Label("Sales Information"));
        inner1.add(salesInfoForm);

        Label backOrderLabel = UIUtils.createLabel(FontSize.M, "Back Order Details");
        // FormLayout stockInfoForm = new FormLayout(sku, availableStock,
        // backOrderLabel, allowBackOrders,
        // allowBackOrdersAllUsers,
        // backOrdersAllowedUsers);
        FormLayout stockInfoForm = new FormLayout(sku, backOrderLabel, allowBackOrders,
                allowBackOrdersAllUsers,
                backOrdersAllowedUsers);

        stockInfoForm.setColspan(sku, 2);
        stockInfoForm.setColspan(backOrderLabel, 2);

        allowBackOrdersAllUsers.setVisible(false);
        // backOrdersAllowedUsers.setVisible(false);

        inner2.add(UIUtils.createH3Label("Stock Information"));
        inner2.add(stockInfoForm);

//        FormLayout shippingForm = new FormLayout(length, width, height, weight);
//        shippingForm.setResponsiveSteps(new ResponsiveStep("0", 1), new ResponsiveStep("200px", 3));
//        Label shippingLabel = UIUtils.createH3Label("Shipping");
//        shippingLabel.addClassNames("mt-l");
//        inner2.add(shippingLabel);
//        inner2.add(shippingForm);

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

        Label imgGalleryLabel = UIUtils.createH3Label("Image Gallary");
        imgGalleryLabel.addClassNames("mb-l", "mt-m");

        sidebar.add(new Div(UIUtils.createH3Label("Featured Image"), featuredImage), createHr(),
                new Div(imgGalleryLabel,
                        imgGallery),
                createHr(), new Div(UIUtils.createH3Label("Size Guide"), sizeGuide), createHr());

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
                editGroup.getBackOrderDetails().getBackOrderAllowedList().clear();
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
        binder.forMemberField(salePrice).bind("price.salePrice");
        binder.forMemberField(taxClass).bind("price.taxClass");
//        binder.forMemberField(length).bind("shippingDetails.length");
//        binder.forMemberField(height).bind("shippingDetails.height");
//        binder.forMemberField(weight).bind("shippingDetails.weight");
        binder.forMemberField(allowBackOrders).bind("backOrderDetails.allowBackOrders");
        binder.forMemberField(allowBackOrdersAllUsers).bind("backOrderDetails.allowAllUsers");
        binder.forMemberField(backOrdersAllowedUsers).bind("backOrderDetails.backOrderAllowedList");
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
        }
    }
}
