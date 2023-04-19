package com.xor.holdall.ui.views.product.variableproduct;

import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.html.Div;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.holdall.data.model.product.ProductGroupAttributeInformation;
import com.xor.holdall.data.repository.product.attribute.ProductAttributeRepository;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.ui.utils.css.TextColor;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Objects;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class ProductGroupSelectedAttributeInformationEditor extends CustomField<SortedSet<ProductGroupAttributeInformation>> {
    private final ProductAttributeRepository attributeRepository;
    Div attributeInformationContainer = new Div();

    Div newButtonContainer = new Div();

    private SortedSet<ProductGroupAttributeInformation> value = new TreeSet<>();

    public ProductGroupSelectedAttributeInformationEditor(ProductAttributeRepository attributeRepository) {
        this.attributeRepository = attributeRepository;
        setupLayout();
    }

    private void setupLayout() {
        setSizeFull();
        addClassNames("flex", "flex-col", "p-t-xl");
        add(UIUtils.createLabel(TextColor.BODY, "Attribute Information"));

        attributeInformationContainer.addClassNames("flex", "flex-col", "gap-m");

        var newButton = UIUtils.createPrimaryButton("New Attribute");
        newButton.addClickListener(evt -> addEmptyInfo());
        newButtonContainer.add(newButton);

        add(attributeInformationContainer, newButtonContainer);
    }

    private void addEmptyInfo() {
        if (CollectionUtils.isNotEmpty(this.value)) {
            for (var info :
                    this.value) {
                if (Objects.isNull(info.getAttribute())) {
                    return;
                }
            }
        }

        var attrInfo = new ProductGroupAttributeInformation();
        attrInfo.setTempId(CommonUtils.generateUUID());

        if (Objects.isNull(this.value)) {
            this.value = new TreeSet<>();
        }

        this.value.add(attrInfo);
        this.setPresentationValue(this.value);
    }

    private void removeGroupAttributeInfo(ProductGroupAttributeInformation attrInfo) {
        this.value = this.value.stream().filter(attributeInformation -> {
            if (Objects.nonNull(attributeInformation.getAttribute()) && Objects.nonNull(attrInfo.getAttribute())) {
                return !Objects.equals(attributeInformation.getAttribute().getId(), attrInfo.getAttribute().getId());
            }

            return !((Objects.isNull(attributeInformation.getTempId()) && Objects.isNull(attrInfo.getAttribute())) && Objects.equals(attributeInformation.getTempId(), attrInfo.getTempId()));
        }).collect(Collectors.toCollection(TreeSet::new));

        this.setPresentationValue(this.value);
        fireValueChangedEvent();
    }

    @Override
    protected SortedSet<ProductGroupAttributeInformation> generateModelValue() {
        return value;
    }

    @Override
    protected void setPresentationValue(SortedSet<ProductGroupAttributeInformation> newPresentationValue) {
        value = newPresentationValue != null ? newPresentationValue : new TreeSet<>();
        updateLayout(value);
    }

    private void updateLayout(SortedSet<ProductGroupAttributeInformation> selectedAttributeInformation) {
        attributeInformationContainer.removeAll();
        if (CollectionUtils.isEmpty(selectedAttributeInformation)) {
            return;
        }

        for (ProductGroupAttributeInformation attrInfo :
                selectedAttributeInformation) {
            var editor = new ProductGroupAttributeInformationEditor(attrInfo, attributeRepository);
            editor.getDeleteButton().addClickListener(evt -> {
                removeGroupAttributeInfo(attrInfo);
            });

            editor.addValueChangeListener(evt -> {
                this.fireValueChangedEvent();
            });

            attributeInformationContainer.add(editor);
        }
    }

    private void fireValueChangedEvent() {
        fireEvent(new ComponentValueChangeEvent<>(this, this, getValue(), true));
    }
}