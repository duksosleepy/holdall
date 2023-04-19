package com.xor.holdall.ui.views.product;

import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.function.SerializableBiConsumer;
import com.xor.holdall.data.model.product.WarehouseOpeningStock;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import org.apache.commons.collections4.CollectionUtils;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class OpeningStockField extends CustomField<Set<WarehouseOpeningStock>> {

    private final WarehouseRepository warehouseRepository;
    private final Grid<WarehouseOpeningStock> warehouseOpeningStockGrid = new Grid<>();
    private final SerializableBiConsumer<NumberField, WarehouseOpeningStock> stockComponent = (numberField,
                                                                                               openingStock) -> {
        if (Objects.nonNull(openingStock) && Objects.nonNull(openingStock.getWarehouse()) && Objects.nonNull(openingStock.getStock())) {
            numberField.setValue(openingStock.getStock());
        }

        numberField.addValueChangeListener(evt -> {
            var openingStocks = getValue();
            if (CollectionUtils.isNotEmpty(openingStocks)) {
                for (var opening :
                        openingStocks) {
                    if (Objects.nonNull(opening.getWarehouse()) && Objects.equals(opening.getWarehouse().getId(), openingStock.getWarehouse().getId())) {
                        opening.setStock(evt.getValue());
                    }
                }
            }
        });
    };
    Set<WarehouseOpeningStock> value = new HashSet<>();

    public OpeningStockField(WarehouseRepository warehouseRepository) {
        super(new HashSet<>());
        this.warehouseRepository = warehouseRepository;
        setupLayout();
    }

    private void setupLayout() {
        warehouseOpeningStockGrid.addColumn(wos -> {
                    return Objects.nonNull(wos.getWarehouse()) ? wos.getWarehouse().getName() : "";
                }).setHeader("Warehouse")
                .setAutoWidth(true).setFrozen(true).setFlexGrow(1);
        warehouseOpeningStockGrid.addColumn(new ComponentRenderer<>(NumberField::new, stockComponent)).setHeader("Stock")
                .setAutoWidth(true).setFrozen(true).setFlexGrow(1);
        warehouseOpeningStockGrid.setAllRowsVisible(true);

        FormLayout form = new FormLayout();
        form.add(warehouseOpeningStockGrid, 2);

        Div content = new Div(form);
        add(content);
    }

    @Override
    protected Set<WarehouseOpeningStock> generateModelValue() {
        return value;
    }

    @Override
    protected void setPresentationValue(Set<WarehouseOpeningStock> newPresentationValue) {
        this.value = newPresentationValue;
        updateLayout(newPresentationValue);
    }

    private void updateLayout(Set<WarehouseOpeningStock> value) {
        if (CollectionUtils.isNotEmpty(value)) {
            warehouseOpeningStockGrid.setItems(value);
        }
    }
}