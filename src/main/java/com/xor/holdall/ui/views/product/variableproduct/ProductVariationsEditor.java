package com.xor.holdall.ui.views.product.variableproduct;

import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.media.AppMediaService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;
import java.util.SortedSet;
import java.util.TreeSet;

public class ProductVariationsEditor extends CustomField<SortedSet<ProductVariation>> {

    private final Tabs variationsTabs = new Tabs();
    Div variationsContainer = new Div();
    ProductVariationEditor selectedVariationEditor;
    Div selectVariationTabError = new Div();

    Div noData = new Div();

    private SortedSet<ProductVariation> variations = new TreeSet<>();

    public ProductVariationsEditor(AppMediaService mediaService, WarehouseRepository warehouseRepository) {
        setupLayout(mediaService, warehouseRepository);
    }

    private void setupLayout(AppMediaService mediaService, WarehouseRepository warehouseRepository) {
        addClassNames("mt-l", "flex", "border", "border-contrast-20", "bg-base", "rounded-s");
        variationsTabs.setOrientation(Tabs.Orientation.VERTICAL);
        variationsTabs.addSelectedChangeListener(evt -> {
            if (Objects.nonNull(evt.getSelectedTab())) {
                String selectedSKU = evt.getSelectedTab().getLabel();
                for (var variation :
                        variations) {
                    if (StringUtils.equals(variation.getSku(), selectedSKU)) {
                        showVariationEditor(variation);
                        break;
                    }
                }
            }
        });

        selectedVariationEditor = new ProductVariationEditor(mediaService, warehouseRepository);
        selectedVariationEditor.addClassNames("flex-1");
        selectedVariationEditor.setVisible(false);

        noData.addClassNames("no-data-notice", "mt-m");
        noData.add(new H4("No variation added"));

        selectVariationTabError.addClassNames("no-data-notice", "mt-m");
        selectVariationTabError.add(new H4("Please select product variation in tabs on the left!"));
        selectVariationTabError.addClassNames("flex-1");

        variationsContainer.addClassNames("flex", "pr-s");
        add(noData, variationsContainer);

        variationsContainer.add(variationsTabs, selectedVariationEditor, selectVariationTabError);
        variationsContainer.setVisible(false);
    }

    private void removeVariation(ProductVariation variation) {
        SortedSet<ProductVariation> result = new TreeSet<>();
        getValue().forEach(var -> {
            if (!StringUtils.equals(var.getSku(), variation.getSku())) {
                result.add(var);
            }
        });

        setValue(result);
    }

    public void addVariation(ProductVariation variation) {
        if (getValue() == null) {
            setValue(new TreeSet<>());
        }

        getValue().add(variation);
        setValue(getValue());
    }

    private void updateLayout(SortedSet<ProductVariation> items) {
        variationsTabs.removeAll();
        if (CollectionUtils.isEmpty(items)) {
            noData.setVisible(true);
            variationsContainer.setVisible(false);
            return;
        }

        for (ProductVariation variation : items) {
            variationsTabs.add(new Tab(variation.getSku()));
        }

        noData.setVisible(false);
        variationsContainer.setVisible(true);
    }


    private void showVariationEditor(ProductVariation variation) {
        if (Objects.nonNull(variation)) {
            selectedVariationEditor.setValue(variation);
        }
        selectedVariationEditor.setVisible(Objects.nonNull(variation));
        selectVariationTabError.setVisible(Objects.isNull(variation));

    }

    @Override
    protected SortedSet<ProductVariation> generateModelValue() {
        return variations;
    }

    @Override
    protected void setPresentationValue(SortedSet<ProductVariation> newPresentationValue) {
        variations = newPresentationValue != null ? newPresentationValue : new TreeSet<>();
        updateLayout(variations);
    }

    public void setEditMode(boolean b) {
        selectedVariationEditor.setEditMode(b);
    }
}