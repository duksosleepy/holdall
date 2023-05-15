package com.xor.holdall.ui.crud;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.ValidationResult;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.holdall.data.model.faq.Question;
import com.xor.holdall.data.model.homepage.CheckoutPageConditions;
import com.xor.holdall.data.model.homepage.HomepageBannerMedia;
import com.xor.holdall.data.model.homepage.HomepagePopup;
import com.xor.holdall.data.model.homepage.HomepageProductsSlider;
import com.xor.holdall.data.model.postal.PostalWard;
import com.xor.holdall.data.model.product.attribute.ProductAttribute;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItemType;
import com.xor.holdall.data.model.product.masters.Brand;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.product.masters.ProductUnit;
import com.xor.holdall.data.model.product.masters.TaxClass;
import com.xor.holdall.data.model.purchase.Vendor;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.postal.PostalWardRepository;
import com.xor.holdall.data.repository.product.attribute.ProductAttributeItemRepository;
import com.xor.holdall.data.repository.product.attribute.ProductAttributeRepository;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.data.service.media.AppMediaService;
import com.xor.holdall.ui.views.media.AppMediaSingleSelectorField;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import com.xor.vaadinstarter.ui.crud.dialogeditor.EntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.ui.utils.css.FontSize;
import org.vaadin.addons.tatu.ColorPicker;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;

public class CrudFormBuilder {
    private static String COL_SPAN = "colspan";

    public static CrudEntityEditor<HomepageBannerMedia> buildHomepageBannerCrudEditor(AppMediaService mediaService) {
        AppMediaSingleSelectorField bannerImage = new AppMediaSingleSelectorField(mediaService);

        TextField alternateText = new TextField("Alternate Text");
        alternateText.setPlaceholder("Alternate Text");
        alternateText.getElement().setAttribute(COL_SPAN, "2");

        FormLayout form = new FormLayout(bannerImage, alternateText);
        BeanValidationBinder<HomepageBannerMedia> binder = new BeanValidationBinder<>(HomepageBannerMedia.class);

        binder.bind(bannerImage, "bannerImage");
        binder.bind(alternateText, "alternateText");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<HomepageBannerMedia>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    public static CrudEntityEditor<HomepagePopup> buildHomepagePopupCrudEditor(AppMediaService mediaService) {
        TextField popupName = new TextField("Popup Name");
        popupName.setPlaceholder("e.g Mansoon popup");
        popupName.getElement().setAttribute(COL_SPAN, "2");

        AppMediaSingleSelectorField popUMedia = new AppMediaSingleSelectorField(mediaService);
        Checkbox isActive = new Checkbox("Is Active");

        FormLayout form = new FormLayout(popupName, popUMedia, isActive);
        BeanValidationBinder<HomepagePopup> binder = new BeanValidationBinder<>(HomepagePopup.class);

        binder.bind(popupName, "popupName");
        binder.bind(popUMedia, "popUMedia");
        binder.bind(isActive, "active");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<HomepagePopup>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    public static CrudEntityEditor<CheckoutPageConditions> buildCheckoutPageConditionsCrudEditor() {
        TextField conditions = new TextField("Enter Condition");
        conditions.setPlaceholder("e.g No returns in case of COD");
        conditions.getElement().setAttribute(COL_SPAN, "2");

        FormLayout form = new FormLayout(conditions);
        BeanValidationBinder<CheckoutPageConditions> binder = new BeanValidationBinder<>(CheckoutPageConditions.class);

        binder.bind(conditions, "checkoutCondition");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<CheckoutPageConditions>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    public static CrudEntityEditor<ProductCategory> buildProductCategoryCrudEditor(ProductCategoryRepository repo, AppMediaService mediaService) {
        TextField category = new TextField("Category");
        category.setPlaceholder("Enter Category");
        category.getElement().setAttribute(COL_SPAN, "2");

        ComboBox<ProductCategory> parentCategory = new ComboBox<>();
        parentCategory.setLabel("Select Parent Category");
        parentCategory.getElement().setAttribute(COL_SPAN, "2");
        parentCategory.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(repo));
        parentCategory.setItemLabelGenerator(ProductCategory::getCategory);

        IntegerField uiOrder = new IntegerField("UI Order");
        uiOrder.setPlaceholder("Enter UI Order");
        uiOrder.getElement().setAttribute(COL_SPAN, "2");

        AppMediaSingleSelectorField catImage = new AppMediaSingleSelectorField(mediaService);

        var categoryImageLabel = UIUtils.createH3Label("Category Image");
        categoryImageLabel.addClassNames("mt-m", "mb-m");
        FormLayout form = new FormLayout(category, uiOrder, parentCategory, new Div(categoryImageLabel, catImage));
        BeanValidationBinder<ProductCategory> binder = new BeanValidationBinder<>(ProductCategory.class);

        binder.bind(category, "category");
        binder.bind(uiOrder, "uiOrder");
        binder.bind(parentCategory, "parentCategory");
        binder.forMemberField(parentCategory).withValidator((productCategory, context) -> {
            var parentCat = parentCategory.getValue();
            if (Objects.nonNull(parentCat) && Objects.nonNull(productCategory) && Objects.equals(parentCat.getId(), productCategory.getId())) {
                return ValidationResult.error("Please select valid parent category");
            }
            return ValidationResult.ok();
        }).bind("parentCategory");
        binder.bind(catImage, "catImage");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<ProductCategory>(binder, form) {
            @Override
            public boolean isValid() {
                var valid = binder.validate().isOk();
                var bean = binder.getBean();

                if (Objects.nonNull(bean) && Objects.nonNull(bean.getParentCategory())) {
                    if (Objects.equals(bean.getParentCategory().getId(), bean.getId())) {
                        return false;
                    }
                }

                return valid;
            }
        };
    }

    public static CrudEntityEditor<Brand> buildBrandCrudEditor(AppMediaService mediaService) {
        TextField category = new TextField("Brand Name");
        category.setPlaceholder("Enter Brand Name");
        category.getElement().setAttribute(COL_SPAN, "2");

        IntegerField uiOrder = new IntegerField("UI Order");
        uiOrder.setPlaceholder("Enter UI Order");
        uiOrder.getElement().setAttribute(COL_SPAN, "2");

        AppMediaSingleSelectorField brandImage = new AppMediaSingleSelectorField(mediaService);

        FormLayout form = new FormLayout(category, uiOrder, new Div(UIUtils.createH3Label("Brand Image"), brandImage));
        BeanValidationBinder<Brand> binder = new BeanValidationBinder<>(Brand.class);

        binder.bind(category, "brandName");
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

    public static CrudEntityEditor<Warehouse> buildWarehouseCrudEditor(PostalWardRepository wardRepository) {
        TextField warehouseName = new TextField("Store Name");
        warehouseName.setPlaceholder("Enter Store Name");
        warehouseName.getElement().setAttribute(COL_SPAN, "2");

        TextField warehouseCode = new TextField("Warehouse Code");

        TextField phoneNumber = new TextField("Contact no");
        phoneNumber.setAllowedCharPattern("[0-9()+-]");
        phoneNumber.setPlaceholder("Enter Contact No");
        phoneNumber.getElement().setAttribute(COL_SPAN, "2");

        TextField addressLine1 = new TextField("Address Line 1");
        TextField addressLine2 = new TextField("Address Line 2");
        TextField landMark = new TextField("City");

        ComboBox<PostalWard> ward = new ComboBox<>("Select Ward");
        ward.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(wardRepository));

        FormLayout form = new FormLayout(warehouseName, warehouseCode, phoneNumber, addressLine1, addressLine2, landMark, ward);
        BeanValidationBinder<Warehouse> binder = new BeanValidationBinder<>(Warehouse.class);

        binder.bind(warehouseName, "name");
        binder.bind(warehouseCode, "code");
        binder.bind(phoneNumber, "address.addressPhoneNo");
        binder.bind(addressLine1, "address.addressLine1");
        binder.bind(addressLine2, "address.addressLine2");
        binder.bind(landMark, "address.landmark");
        binder.bind(ward, "address.ward");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<Warehouse>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    public static CrudEntityEditor<Vendor> buildVendorCrudEditor() {
        TextField companyName = new TextField("Company Name");
        companyName.setPlaceholder("Enter Company Name");

        TextField contactPersonName = new TextField("Contact Person Name");
        contactPersonName.setPlaceholder("Enter Contact Person Name");

        EmailField contactPersonEmail = new EmailField("Email");
        contactPersonEmail.setPlaceholder("Enter Contact Person Email");

        TextField phoneNumber = new TextField("Contact no");
        phoneNumber.setAllowedCharPattern("[0-9()+-]");
        phoneNumber.setPlaceholder("Enter Contact No");
        phoneNumber.getElement().setAttribute(COL_SPAN, "2");

        FormLayout form = new FormLayout(companyName, contactPersonName, contactPersonEmail, phoneNumber);
        BeanValidationBinder<Vendor> binder = new BeanValidationBinder<>(Vendor.class);

        binder.bind(companyName, "companyName");
        binder.forField(contactPersonName).bind("contactPersonName");
        binder.forField(contactPersonEmail).bind("contactPersonEmail");
        binder.forField(phoneNumber).bind("contactPersonMobile");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<Vendor>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    public static CrudEntityEditor<TaxClass> buildTaxClassCrudEditor() {
        TextField name = new TextField("Tax Class");
        name.setPlaceholder("Enter Tax Class");
        name.getElement().setAttribute(COL_SPAN, "2");

        NumberField tax = new NumberField("Tax");
        tax.setPlaceholder("Enter Tax in %");
        tax.getElement().setAttribute(COL_SPAN, "2");
        tax.setSuffixComponent(UIUtils.createLabel(FontSize.M, "%"));

        IntegerField uiOrder = new IntegerField("UI Order");
        uiOrder.setPlaceholder("Enter UI Order");
        uiOrder.getElement().setAttribute(COL_SPAN, "2");

        FormLayout form = new FormLayout(name, tax, uiOrder);
        BeanValidationBinder<TaxClass> binder = new BeanValidationBinder<>(TaxClass.class);

        binder.bind(name, "name");
        binder.bind(tax, "tax");
        binder.bind(uiOrder, "uiOrder");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<TaxClass>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    public static CrudEntityEditor<ProductUnit> buildProductUnitCrudEditor() {
        TextField name = new TextField("Unit Name");
        name.setPlaceholder("Enter Unit Name");
        name.getElement().setAttribute(COL_SPAN, "2");

        IntegerField uiOrder = new IntegerField("UI Order");
        uiOrder.setPlaceholder("Enter UI Order");
        uiOrder.getElement().setAttribute(COL_SPAN, "2");

        FormLayout form = new FormLayout(name, uiOrder);
        BeanValidationBinder<ProductUnit> binder = new BeanValidationBinder<>(ProductUnit.class);

        binder.bind(name, "unit");
        binder.bind(uiOrder, "uiOrder");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<ProductUnit>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    public static CrudEntityEditor<ProductAttribute> buildProductAttributeCrudEditor(
            ProductAttributeItemRepository itemRepo) {
        TextField name = new TextField("Attribute Name");
        name.setPlaceholder("Enter Attribute Name");
        name.getElement().setAttribute(COL_SPAN, "2");

        MultiSelectComboBox<ProductAttributeItem> items = new MultiSelectComboBox<>();
        items.setLabel("Select Attribute Item");
        items.getElement().setAttribute(COL_SPAN, "2");
        items.setItems(CommonUtils.iterableToList(itemRepo.findAll()));
        items.setItemLabelGenerator(ProductAttributeItem::getName);

        Button newItemButton = UIUtils.createPrimaryButton("Create New Item");
        newItemButton.addClickListener(evt -> {
            EntityEditor<ProductAttributeItem> productItemEditor = EntityEditor.createEntityEditor(
                    buildProductAttributeItemCrudEditor(null, false), itemRepo,
                    "Attribute Item", ProductAttributeItem.class);
            productItemEditor.createNewInDialog();
            productItemEditor.addSaveSuccessCallback(newValue -> {
                Set<ProductAttributeItem> newSelected = new HashSet<>(items.getSelectedItems());
                newSelected.add(newValue);
                items.setItems(CommonUtils.iterableToList(itemRepo.findAll()));
                items.setValue(newSelected);
            });
        });

        FormLayout form = new FormLayout(name, items, newItemButton);
        BeanValidationBinder<ProductAttribute> binder = new BeanValidationBinder<>(ProductAttribute.class);

        binder.bind(name, "name");
        binder.bind(items, "items");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<ProductAttribute>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    public static CrudEntityEditor<ProductAttributeItem> buildProductAttributeItemCrudEditor(
            ProductAttributeRepository attrRepo, boolean addAttributeField) {
        TextField name = new TextField("Attribute Item Name");
        name.setPlaceholder("Enter Attribute Item Name");
        name.getElement().setAttribute(COL_SPAN, "2");

        ComboBox<ProductAttributeItemType> attributeItemType = new ComboBox<>("Select Type");
        attributeItemType.setItems(ProductAttributeItemType.values());

        ColorPicker typeValue = new ColorPicker();
        typeValue.setLabel("Pick Color");

        attributeItemType.addValueChangeListener(evt -> {
            typeValue.setVisible(Objects.equals(evt.getValue(), ProductAttributeItemType.COLOR));
        });

        BeanValidationBinder<ProductAttributeItem> binder = new BeanValidationBinder<>(ProductAttributeItem.class);
        FormLayout form = null;
        if (addAttributeField) {
            ComboBox<ProductAttribute> attribute = new ComboBox<>();
            attribute.setLabel("Select Attribute");
            attribute.getElement().setAttribute(COL_SPAN, "2");
            attribute.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(attrRepo));
            attribute.setItemLabelGenerator(ProductAttribute::getName);
            form = new FormLayout(name, attribute, attributeItemType, typeValue);
            binder.bind(attribute, "attribute");
        } else {
            form = new FormLayout(name, attributeItemType, typeValue);
        }


        binder.bind(name, "name");
        binder.bind(attributeItemType, "attributeItemType");
        binder.bind(typeValue, "typeValue");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<ProductAttributeItem>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    private static int getMaxUIOrder(ProductAttributeItemRepository itemRepo) {
        int max = 0;
        Iterator<ProductAttributeItem> iterator = itemRepo.findAll().iterator();

        while (iterator.hasNext()) {
            ProductAttributeItem next = iterator.next();
            if (next.getUiOrder() > max) {
                max = next.getUiOrder();
            }
        }

        return max;
    }

    public static CrudEntityEditor<Question> buildQuestionCrudEditor() {
        TextField question = new TextField("Question");
        question.setPlaceholder("Enter Question");
        question.getElement().setAttribute(COL_SPAN, "2");

        TextArea answer = new TextArea("Answer");
        answer.setPlaceholder("Enter Answer");
        answer.getElement().setAttribute(COL_SPAN, "2");

        FormLayout form = new FormLayout(question, answer);
        BeanValidationBinder<Question> binder = new BeanValidationBinder<>(Question.class);

        binder.bind(question, "question");
        binder.bind(answer, "answer");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<Question>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    public static CrudEntityEditor<HomepageProductsSlider> buildHomepageProductSliderCrudEditor(
            ProductCategoryRepository categoryRepository) {
        TextField sliderName = new TextField("Name");
        sliderName.setPlaceholder("e.g Featured");
        sliderName.getElement().setAttribute(COL_SPAN, "2");

        MultiSelectComboBox<ProductCategory> categoriesToShow = new MultiSelectComboBox<>("Select Product Categories");
        categoriesToShow.setPlaceholder("Select Categories to add products from");
        categoriesToShow
                .setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(categoryRepository));
        // categoriesToShow.setItemLabelGenerator(ProductCategory::getCategory);

        FormLayout form = new FormLayout(sliderName, categoriesToShow);
        BeanValidationBinder<HomepageProductsSlider> binder = new BeanValidationBinder<>(HomepageProductsSlider.class);

        binder.bind(sliderName, "sliderName");
        binder.bind(categoriesToShow, "categoriesToShow");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<HomepageProductsSlider>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }
}