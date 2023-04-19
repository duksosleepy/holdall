package com.xor.holdall.ui.views.product.variableproduct;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.html.Div;
import com.xor.holdall.data.model.product.ProductGroupAttributeInformation;
import com.xor.holdall.data.model.product.attribute.ProductAttribute;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.holdall.data.repository.product.attribute.ProductAttributeRepository;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.ui.views.HasNotifications;
import org.apache.commons.collections4.CollectionUtils;

import java.util.HashSet;
import java.util.Objects;

public class ProductGroupAttributeInformationEditor extends CustomField<ProductGroupAttributeInformation> implements HasNotifications {

    ProductGroupAttributeInformation value;
    Button deleteButton = UIUtils.createErrorButton("Delete");
    private ComboBox<ProductAttribute> attribute;
    private MultiSelectComboBox<ProductAttributeItem> attributeItems;

    public ProductGroupAttributeInformationEditor(ProductGroupAttributeInformation value, ProductAttributeRepository attributeRepository) {
        this.value = value;
        setupLayout(attributeRepository);
        setValue(value);
    }

    private void setupLayout(ProductAttributeRepository attributeRepository) {
        var container = new Div();
        container.addClassNames("flex", "gap-m", "w-full");
        this.add(container);

        attribute = new ComboBox<>();
        attribute.addClassName("flex-1");
        attribute.setPlaceholder("Select Product Attributes");
        attribute.setItemLabelGenerator(ProductAttribute::getName);
        attribute.setItems(AbstractEntityBackendDataProvider.createInstanceStringFilter(attributeRepository));
        attribute.addValueChangeListener(evt -> {
            value.setAttribute(evt.getValue());
            this.fireValueChangedEvent();
            if (Objects.isNull(evt.getValue())) {
                attributeItems.clear();
                attributeItems.setItems(new HashSet<>());
                return;
            }

            attributeItems.setItems(evt.getValue().getItems());
        });

        attributeItems = new MultiSelectComboBox<>();
        attributeItems.addClassName("flex-1");
        attributeItems.setPlaceholder("Select Product Attribute Items");
        attributeItems.setItemLabelGenerator(ProductAttributeItem::getName);
        attributeItems.addValueChangeListener(evt -> {
            if (CollectionUtils.isEmpty(evt.getValue())) {
                value.setSelectedAttributeItems(new HashSet<>());
                this.fireValueChangedEvent();
                return;
            }

            value.setSelectedAttributeItems(evt.getValue());
            this.fireValueChangedEvent();
        });
        container.add(attribute, attributeItems, deleteButton);
    }

    private void fireValueChangedEvent() {
        fireEvent(new ComponentValueChangeEvent<>(this, this, getValue(), true));
    }

    public Button getDeleteButton() {
        return deleteButton;
    }

    @Override
    protected ProductGroupAttributeInformation generateModelValue() {
        return value;
    }

    @Override
    protected void setPresentationValue(ProductGroupAttributeInformation newPresentationValue) {
        this.value = newPresentationValue;
        updateLayout(newPresentationValue);
    }

    private void updateLayout(ProductGroupAttributeInformation newPresentationValue) {
        this.attribute.setValue(newPresentationValue.getAttribute());
        this.attributeItems.setValue(newPresentationValue.getSelectedAttributeItems());
    }

    public boolean isEmpty() {
        return Objects.isNull(this.attribute.getValue());
    }
}