package com.xor.holdall.ui.crud;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.xor.holdall.data.model.faq.Question;
import com.xor.holdall.data.model.homepage.HomepageBannerMedia;
import com.xor.holdall.data.model.homepage.HomepagePopup;
import com.xor.holdall.data.model.homepage.HomepageProductsSlider;
import com.xor.holdall.data.model.product.attribute.ProductAttribute;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.holdall.data.model.product.masters.Brand;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.product.masters.ProductUnit;
import com.xor.holdall.data.model.product.masters.TaxClass;
import com.xor.holdall.data.model.purchase.Vendor;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.product.attribute.ProductAttributeItemRepository;
import com.xor.holdall.data.repository.product.attribute.ProductAttributeRepository;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.data.service.media.AppMediaService;
import com.xor.holdall.ui.views.media.AppMediaSingleSelectorField;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import com.xor.vaadinstarter.binder.VSIntegerToStringConverter;
import com.xor.vaadinstarter.binder.VSStringToIntegerConverter;
import com.xor.vaadinstarter.ui.crud.dialogeditor.EntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.ui.utils.css.FontSize;

import java.util.Iterator;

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

    public static CrudEntityEditor<ProductCategory> buildProductCategoryCrudEditor(ProductCategoryRepository repo, AppMediaService mediaService) {
        TextField category = new TextField("Category");
        category.setPlaceholder("Enter Category");
        category.getElement().setAttribute(COL_SPAN, "2");

        ComboBox<ProductCategory> parentCategory = new ComboBox<>();
        parentCategory.setLabel("Select Parent Category");
        parentCategory.getElement().setAttribute(COL_SPAN, "2");
        parentCategory.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(repo));
        parentCategory.setItemLabelGenerator(ProductCategory::getCategory);

        TextField uiOrder = new TextField("UI Order");
        uiOrder.setPlaceholder("Enter UI Order");
        uiOrder.getElement().setAttribute(COL_SPAN, "2");
        uiOrder.setAllowedCharPattern("^[0-9]*$");

        AppMediaSingleSelectorField catImage = new AppMediaSingleSelectorField(mediaService);

        FormLayout form = new FormLayout(category, uiOrder, parentCategory, new Div(UIUtils.createH3Label("Category Image"), catImage));
        BeanValidationBinder<ProductCategory> binder = new BeanValidationBinder<>(ProductCategory.class);

        binder.bind(category, "category");
        binder.forField(uiOrder).withConverter(new VSStringToIntegerConverter("Please enter UI order")).bind("uiOrder");
        binder.bind(parentCategory, "parentCategory");
        binder.bind(catImage, "catImage");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<ProductCategory>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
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

        AppMediaSingleSelectorField catImage = new AppMediaSingleSelectorField(mediaService);

        FormLayout form = new FormLayout(category, uiOrder, new Div(UIUtils.createH3Label("Brand Image"), catImage));
        BeanValidationBinder<Brand> binder = new BeanValidationBinder<>(Brand.class);

        binder.bind(category, "brandName");
        binder.forField(uiOrder).bind("uiOrder");
        binder.bind(catImage, "brandImage");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<Brand>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    public static CrudEntityEditor<Warehouse> buildWarehouseCrudEditor() {
        TextField warehouseName = new TextField("Store Name");
        warehouseName.setPlaceholder("Enter Store Name");
        warehouseName.getElement().setAttribute(COL_SPAN, "2");

        TextField phoneNumber = new TextField("Contact no");
        phoneNumber.setAllowedCharPattern("^[0-9]*$");
        phoneNumber.setPlaceholder("Enter Contact No");
        phoneNumber.getElement().setAttribute(COL_SPAN, "2");

        TextField addressLine1 = new TextField("Address Line 1");
        TextField addressLine2 = new TextField("Address Line 2");

        FormLayout form = new FormLayout(warehouseName, phoneNumber, addressLine1, addressLine2);
        BeanValidationBinder<Warehouse> binder = new BeanValidationBinder<>(Warehouse.class);

        binder.bind(warehouseName, "name");
        binder.forField(phoneNumber).bind("addressPhoneNo");
        binder.forField(addressLine1).bind("addressLine1");
        binder.forField(addressLine2).bind("addressLine2");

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

        IntegerField contactPersonMobile = new IntegerField("Contact no");
        contactPersonMobile.setPlaceholder("Enter Contact No");
        contactPersonMobile.getElement().setAttribute(COL_SPAN, "2");

        FormLayout form = new FormLayout(companyName, contactPersonName, contactPersonEmail, contactPersonMobile);
        BeanValidationBinder<Vendor> binder = new BeanValidationBinder<>(Vendor.class);

        binder.bind(companyName, "companyName");
        binder.forField(contactPersonName).bind("contactPersonName");
        binder.forField(contactPersonEmail).bind("contactPersonEmail");
        binder.forField(contactPersonMobile).withConverter(new VSIntegerToStringConverter()).bind("contactPersonMobile");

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

        TextField uiOrder = new TextField("UI Order");
        uiOrder.setPlaceholder("Enter UI Order");
        uiOrder.getElement().setAttribute(COL_SPAN, "2");
        uiOrder.setPattern("^[0-9]*$");
        uiOrder.setPreventInvalidInput(true);

        FormLayout form = new FormLayout(name, tax, uiOrder);
        BeanValidationBinder<TaxClass> binder = new BeanValidationBinder<>(TaxClass.class);

        binder.bind(name, "name");
        binder.bind(tax, "tax");
        binder.forField(uiOrder).withConverter(new VSStringToIntegerConverter("Please enter UI order")).bind("uiOrder");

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

        TextField uiOrder = new TextField("UI Order");
        uiOrder.setPlaceholder("Enter UI Order");
        uiOrder.getElement().setAttribute(COL_SPAN, "2");
        uiOrder.setPattern("^[0-9]*$");
        uiOrder.setPreventInvalidInput(true);

        FormLayout form = new FormLayout(name, uiOrder);
        BeanValidationBinder<ProductUnit> binder = new BeanValidationBinder<>(ProductUnit.class);

        binder.bind(name, "unit");
        binder.forField(uiOrder).withConverter(new VSStringToIntegerConverter("Please enter UI order")).bind("uiOrder");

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
        items.setDataProvider(AbstractEntityBackendDataProvider.createInstanceStringFilter(itemRepo));
        items.setItemLabelGenerator(ProductAttributeItem::getName);

        Button newItemButton = UIUtils.createPrimaryButton("Create New Item");
        newItemButton.addClickListener(evt -> {
            EntityEditor<ProductAttributeItem> productItemEditor = EntityEditor.createEntityEditor(
                    buildProductAttributeItemCrudEditor(itemRepo), itemRepo,
                    "Attribute Item", ProductAttributeItem.class);
            productItemEditor.createNew();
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
            ProductAttributeRepository attrRepo) {
        TextField name = new TextField("Attribute Item Name");
        name.setPlaceholder("Enter Attribute Item Name");
        name.getElement().setAttribute(COL_SPAN, "2");

        ComboBox<ProductAttribute> attribute = new ComboBox<>();
        attribute.setLabel("Select Attribute");
        attribute.getElement().setAttribute(COL_SPAN, "2");
        attribute.setDataProvider(AbstractEntityBackendDataProvider.createInstanceStringFilter(attrRepo));
        attribute.setItemLabelGenerator(ProductAttribute::getName);

        FormLayout form = new FormLayout(name, attribute);
        BeanValidationBinder<ProductAttributeItem> binder = new BeanValidationBinder<>(ProductAttributeItem.class);

        binder.bind(name, "name");
        binder.bind(attribute, "attribute");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<ProductAttributeItem>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    public static CrudEntityEditor<ProductAttributeItem> buildProductAttributeItemCrudEditor(
            ProductAttributeItemRepository itemRepo) {
        TextField name = new TextField("Item Name");
        name.setPlaceholder("Enter Attribute Item Name");
        name.getElement().setAttribute(COL_SPAN, "2");

        TextField uiOrder = new TextField("UI Order");
        uiOrder.setPlaceholder("Enter UI Order");
        uiOrder.getElement().setAttribute(COL_SPAN, "2");
        uiOrder.setPattern("^[0-9]*$");
        uiOrder.setPreventInvalidInput(true);
        uiOrder.setValue((getMaxUIOrder(itemRepo) + 1) + "");

        FormLayout form = new FormLayout(name, uiOrder);
        BeanValidationBinder<ProductAttributeItem> binder = new BeanValidationBinder<>(ProductAttributeItem.class);

        binder.bind(name, "name");
        binder.forField(uiOrder).withConverter(new VSStringToIntegerConverter("Please enter UI order")).bind("uiOrder");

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
                .setDataProvider(AbstractEntityBackendDataProvider.createInstanceStringFilter(categoryRepository));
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