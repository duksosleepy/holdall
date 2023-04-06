package com.xor.holdall.ui.views.product.productvariation;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.details.DetailsVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.repositories.AppUserDataRepository;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.product.attribute.ProductAttribute;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import com.xor.vaadinstarter.ui.views.HasNotifications;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class ProductVariationEditor extends CustomField<ProductVariation> implements HasNotifications {

    ProductVariation value = new ProductVariation();

    private TextField sku;
    private NumberField salePrice;
    private NumberField price;
    private NumberField availableStock;
    private Checkbox allowBackOrders;
    private Checkbox allowBackOrdersAllUsers;
    private MultiSelectComboBox<AppUser> backOrdersAllowedUsers;
    private NumberField length;
    private NumberField width;
    private NumberField height;
    private NumberField weight;

    private List<ComboBox<ProductAttributeItem>> attributeItemsFields = new ArrayList<>();
    private Div attributeItemsContainer = new Div();

    public ProductVariationEditor(ProductVariation value, AppUserDataRepository appUserRepo) {
        setupLayout(appUserRepo);
        this.setValue(value);
    }

    private void setupLayout(AppUserDataRepository appUserRepo) {
        salePrice = new NumberField("Sale Price");
        salePrice.addValueChangeListener(evt -> {
            if (evt.isFromClient()) {
                getValue().getPrice().setSalePrice(evt.getValue());
            }
        });

        price = new NumberField("Price");
        price.addValueChangeListener(evt -> {
            if (evt.isFromClient()) {
                getValue().getPrice().setPrice(evt.getValue());
            }
        });

        availableStock = new NumberField("Stock");
        availableStock.addValueChangeListener(evt -> {
            if (evt.isFromClient()) {
                getValue().setAvailableStock(evt.getValue());
            }
        });

        allowBackOrders = new Checkbox("Allow backorders?");
        allowBackOrders.addValueChangeListener(evt -> {
            allowBackOrdersAllUsers.setVisible(evt.getValue());
            backOrdersAllowedUsers.setVisible(evt.getValue() && !allowBackOrdersAllUsers.getValue());
            getValue().getBackOrderDetails().setAllowBackOrders(evt.getValue());
        });

        allowBackOrdersAllUsers = new Checkbox("Allow backorders for all users?");
        allowBackOrdersAllUsers.addValueChangeListener(evt -> {
            backOrdersAllowedUsers.setVisible(!evt.getValue());
            getValue().getBackOrderDetails().setAllowAllUsers(evt.getValue());
        });

        backOrdersAllowedUsers = new MultiSelectComboBox<>("Back order allowed list");
        backOrdersAllowedUsers.setItemLabelGenerator(user -> {
            return user.getName() + " (" + user.getUsername() + ")";
        });
        backOrdersAllowedUsers
                .setDataProvider(AbstractEntityBackendDataProvider.createInstanceStringFilter(appUserRepo));
        backOrdersAllowedUsers.addValueChangeListener(evt -> {
            getValue().getBackOrderDetails().setBackOrderAllowedList(evt.getValue());
        });

        sku = new TextField("Product SKU");
        sku.setPlaceholder("Enter SKU");
        sku.addValueChangeListener(evt -> {
            getValue().setSku(evt.getValue());
        });

        FormLayout salesInfoForm = new FormLayout();
        salesInfoForm.setResponsiveSteps(new ResponsiveStep("0", 1), new ResponsiveStep("500px", 2));
        salesInfoForm.add(sku, 2);
        salesInfoForm.add(price, salePrice, allowBackOrders, allowBackOrdersAllUsers,
                backOrdersAllowedUsers);

        length = new NumberField("Length");
        length.addValueChangeListener(evt -> {
            if (evt.isFromClient()) {
                getValue().getShippingDetails().setLength(evt.getValue());
            }
        });

        width = new NumberField("Width");
        width.addValueChangeListener(evt -> {
            if (evt.isFromClient()) {
                getValue().getShippingDetails().setWidth(evt.getValue());
            }
        });

        height = new NumberField("Height");
        height.addValueChangeListener(evt -> {
            if (evt.isFromClient()) {
                getValue().getShippingDetails().setHeight(evt.getValue());
            }
        });

        weight = new NumberField("Weight");
        weight.addValueChangeListener(evt -> {
            if (evt.isFromClient()) {
                getValue().getShippingDetails().setWeight(evt.getValue());
            }
        });

        FormLayout shippingForm = new FormLayout(length, width, height, weight);
        shippingForm.setResponsiveSteps(new ResponsiveStep("0", 1), new ResponsiveStep("200px", 3));

        Div content = new Div(salesInfoForm, shippingForm);

        Details details = new Details(attributeItemsContainer, content);
        details.setOpened(false);
        details.addThemeVariants(DetailsVariant.FILLED);

        add(details);
    }

    private void updateLayout(ProductVariation value) {
        if (Objects.nonNull(value.getPrice().getSalePrice())) {
            salePrice.setValue(value.getPrice().getSalePrice());
        }

        if (Objects.nonNull(value.getPrice().getPrice())) {
            price.setValue(value.getPrice().getPrice());
        }

        if (Objects.nonNull(value.getAvailableStock())) {
            availableStock.setValue(value.getAvailableStock());
        }

        if (Objects.nonNull(value.getShippingDetails().getHeight())) {
            height.setValue(value.getShippingDetails().getHeight());
        }

        if (Objects.nonNull(value.getShippingDetails().getWidth())) {
            width.setValue(value.getShippingDetails().getWidth());
        }

        if (Objects.nonNull(value.getShippingDetails().getLength())) {
            length.setValue(value.getShippingDetails().getLength());
        }

        if (Objects.nonNull(value.getShippingDetails().getWeight())) {
            weight.setValue(value.getShippingDetails().getWeight());
        }

        if (StringUtils.isEmpty(value.getParentSKU())) {
            value.setParentSKU(Objects.nonNull(value.getParentGroup().getSku()) ? "" : value.getParentGroup().getSku());
        }

        if (Objects.nonNull(value.getSku())) {
            sku.setValue(value.getSku());
        }

        Set<ProductAttribute> attributes = value.getAttributes();
        if (CollectionUtils.isEmpty(attributes)) {
            attributes = value.getParentGroup().getProductAttributes();
            value.setAttributes(value.getParentGroup().getProductAttributes());
        }

        attributes.forEach(attrib -> {
            ComboBox<ProductAttributeItem> itemsBox = new ComboBox<>();
            itemsBox.setPlaceholder("Select " + attrib.getName());
            itemsBox.setItemLabelGenerator(ProductAttributeItem::getName);
            itemsBox.setItems(attrib.getItems());
            attributeItemsFields.add(itemsBox);
            if (CollectionUtils.isNotEmpty(value.getAttributeItems())
                    && CollectionUtils.isNotEmpty(value.getAttributeItems())) {
                List<ProductAttributeItem> attributeItems = value.getAttributeItems();
                for (ProductAttributeItem item : attributeItems) {
                    if (attrib.getItems().contains(item)) {
                        itemsBox.setValue(item);
                    }
                }
            }

            itemsBox.addValueChangeListener(evt -> {
                if (Objects.nonNull(evt.getValue())) {
                    value.getAttributeItems().add(evt.getValue());
                } else if (Objects.nonNull(evt.getOldValue())) {
                    value.getAttributeItems().remove(evt.getOldValue());
                }
                updateSKU();
            });

        });

        attributeItemsContainer.removeAll();
        attributeItemsFields.forEach(field -> attributeItemsContainer.add(field));
    }

    private void updateSKU() {
        StringBuilder updatedSku = new StringBuilder(value.getParentSKU());

        attributeItemsFields.forEach(field -> {
            if (Objects.nonNull(field.getValue())) {
                updatedSku.append("-").append(field.getValue().getName());
            }
        });

        sku.setValue(updatedSku.toString());
    }

    @Override
    protected ProductVariation generateModelValue() {
        return value;
    }

    @Override
    protected void setPresentationValue(ProductVariation newPresentationValue) {
        this.value = newPresentationValue;
        updateLayout(newPresentationValue);
    }

}
