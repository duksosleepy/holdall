package com.xor.holdall.ui.views.product.variableproduct;

import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.function.SerializableBiConsumer;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.product.WarehouseOpeningStock;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.media.AppMediaService;
import com.xor.holdall.ui.views.media.AppMediaMultiSelectorField;
import com.xor.holdall.ui.views.media.AppMediaSingleSelectorField;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import com.xor.vaadinstarter.ui.views.HasNotifications;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class ProductVariationEditor extends CustomField<ProductVariation> implements HasNotifications {
    //    private Checkbox allowBackOrders;
//    private Checkbox allowBackOrdersAllUsers;
//    private MultiSelectComboBox<AppUser> backOrdersAllowedUsers;

    private final WarehouseRepository warehouseRepository;
    private final SerializableBiConsumer<NumberField, WarehouseOpeningStock> stockComponent = (numberField,
                                                                                               openingStock) -> {
        if (Objects.nonNull(openingStock) && Objects.nonNull(openingStock.getWarehouse()) && Objects.nonNull(openingStock.getStock())) {
            numberField.setValue(openingStock.getStock());
        }

        numberField.addValueChangeListener(evt -> {
            var openingStocks = getValue().getOpeningStock();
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
    private final Grid<WarehouseOpeningStock> warehouseOpeningStockGrid = new Grid<>();
    ProductVariation value = new ProductVariation();
    private TextField sku;
    private TextField barcode;
    private NumberField price;
    private NumberField oldPrice;
    private NumberField maxQuantitySingleOrder;
    private AppMediaMultiSelectorField imgGallery;

    private AppMediaSingleSelectorField featuredImage;

    public ProductVariationEditor(AppMediaService mediaService, WarehouseRepository warehouseRepository) {
        setupLayout(mediaService);
        this.warehouseRepository = warehouseRepository;
    }

    private void setupLayout(AppMediaService mediaService) {
        price = new NumberField("Price");
        price.addValueChangeListener(evt -> {
            if (evt.isFromClient()) {
                getValue().getPrice().setPrice(evt.getValue());
            }
        });

        oldPrice = new NumberField("Old Price");
        oldPrice.addValueChangeListener(evt -> {
            if (evt.isFromClient()) {
                getValue().getPrice().setOldPrice(evt.getValue());
            }
        });

        maxQuantitySingleOrder = new NumberField("Maximum quantity can be purchased in single order");
        maxQuantitySingleOrder.addValueChangeListener(evt -> {
            if (evt.isFromClient()) {
                getValue().setMaxQuantitySingleOrder(evt.getValue());
            }
        });
        maxQuantitySingleOrder.setHelperText("Leave blank or enter 0 or less amount to remove this limit");


        sku = new TextField("Product SKU");
        sku.setPlaceholder("Enter SKU");
        sku.addValueChangeListener(evt -> {
            getValue().setSku(evt.getValue());
        });

        barcode = new TextField("Product Barcode");
        barcode.setPlaceholder("Enter/Scan Barcode");
        barcode.addValueChangeListener(evt -> {
            getValue().setBarcode(evt.getValue());
        });

        featuredImage = new AppMediaSingleSelectorField(mediaService);
        featuredImage.addValueChangeListener(evt -> {
            getValue().setFeaturedImage(evt.getValue());
        });

        imgGallery = new AppMediaMultiSelectorField(mediaService);
        imgGallery.addValueChangeListener(evt -> {
            getValue().setImgGallery(evt.getValue());
        });


        warehouseOpeningStockGrid.addColumn(wos -> {
                    return Objects.nonNull(wos.getWarehouse()) ? wos.getWarehouse().getName() : "";
                }).setHeader("Warehouse")
                .setAutoWidth(true).setFrozen(true).setFlexGrow(1);
        warehouseOpeningStockGrid.addColumn(new ComponentRenderer<>(NumberField::new, stockComponent)).setHeader("Stock")
                .setAutoWidth(true).setFrozen(true).setFlexGrow(1);
        warehouseOpeningStockGrid.setAllRowsVisible(true);
        warehouseOpeningStockGrid.addClassNames("mt-m");


        FormLayout salesInfoForm = new FormLayout();
        salesInfoForm.setResponsiveSteps(new ResponsiveStep("0", 1), new ResponsiveStep("500px", 2));
        salesInfoForm.add(sku, barcode, price, oldPrice, maxQuantitySingleOrder);

        var imageGalleryLabel = UIUtils.createH3Label("Image Gallery");
        imageGalleryLabel.addClassNames("mt-m", "mb-m");

        var featuredImageLabel = UIUtils.createH3Label("Featured Image");
        featuredImageLabel.addClassNames("mt-m", "mb-m");

        var featuredImageContainer = new Div(featuredImageLabel, featuredImage);

        var imgGalleryContainer = new Div(imageGalleryLabel, imgGallery);
        imgGalleryContainer.addClassNames("flex-1");

        Div imageComponentsContainer = new Div(featuredImageContainer, imgGalleryContainer);
        imageComponentsContainer.addClassNames("flex", "gap-m");

        salesInfoForm.add(imageComponentsContainer, 2);
        salesInfoForm.add(warehouseOpeningStockGrid, 2);

        Div content = new Div(salesInfoForm);
        content.addClassNames("p-l", "border-l", "border-contrast-20", "bg-base");

        add(content);

        //        allowBackOrders = new Checkbox("Allow backorders?");
//        allowBackOrders.addValueChangeListener(evt -> {
//            allowBackOrdersAllUsers.setVisible(evt.getValue());
//            backOrdersAllowedUsers.setVisible(evt.getValue() && !allowBackOrdersAllUsers.getValue());
//            getValue().getBackOrderDetails().setAllowBackOrders(evt.getValue());
//        });
//
//        allowBackOrdersAllUsers = new Checkbox("Allow backorders for all users?");
//        allowBackOrdersAllUsers.addValueChangeListener(evt -> {
//            backOrdersAllowedUsers.setVisible(!evt.getValue());
//            getValue().getBackOrderDetails().setAllowAllUsers(evt.getValue());
//        });
//
//        backOrdersAllowedUsers = new MultiSelectComboBox<>("Back order allowed list");
//        backOrdersAllowedUsers.setItemLabelGenerator(user -> {
//            return user.getName() + " (" + user.getUsername() + ")";
//        });
//        backOrdersAllowedUsers
//                .setDataProvider(AbstractEntityBackendDataProvider.createInstanceStringFilter(appUserRepo));
//        backOrdersAllowedUsers.addValueChangeListener(evt -> {
//            getValue().getBackOrderDetails().setBackOrderAllowedList(evt.getValue());
//        });
    }

    private void updateLayout(ProductVariation value) {
        if (Objects.nonNull(value.getPrice().getPrice())) {
            price.setValue(value.getPrice().getPrice());
        }

        if (Objects.nonNull(value.getPrice().getOldPrice())) {
            oldPrice.setValue(value.getPrice().getOldPrice());
        }

        maxQuantitySingleOrder.setValue(Objects.nonNull(value.getMaxQuantitySingleOrder()) ? value.getMaxQuantitySingleOrder() : 0);

        if (StringUtils.isEmpty(value.getParentSKU())) {
            value.setParentSKU(Objects.nonNull(value.getParentGroup().getSku()) ? "" : value.getParentGroup().getSku());
        }

        if (Objects.nonNull(value.getSku())) {
            sku.setValue(value.getSku());
        }

        if (Objects.nonNull(value.getFeaturedImage())) {
            featuredImage.setValue(value.getFeaturedImage());
        } else {
            featuredImage.clear();
        }


        if (Objects.nonNull(value.getImgGallery())) {
            imgGallery.setValue(value.getImgGallery());
        } else {
            imgGallery.clear();
        }

        if (CollectionUtils.isNotEmpty(value.getOpeningStock())) {
            warehouseOpeningStockGrid.setItems(value.getOpeningStock());
        } else {
            var warehouses = CommonUtils.iterableToList(warehouseRepository.findAll());
            if (CollectionUtils.isNotEmpty(warehouses)) {
                Set<WarehouseOpeningStock> openingStocks = new HashSet<>();
                for (var warehouse :
                        warehouses) {
                    var warehouseOp = new WarehouseOpeningStock();
                    warehouseOp.setWarehouse(warehouse);
                    warehouseOp.setStock(0D);
                    openingStocks.add(warehouseOp);
                }

                warehouseOpeningStockGrid.setItems(openingStocks);
            }
        }

    }

    private void updateSKU() {
        StringBuilder updatedSku = new StringBuilder(value.getParentSKU());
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

    public void setEditMode(boolean b) {
//        warehouseOpeningStockGrid.setVisible(!b);
    }
}