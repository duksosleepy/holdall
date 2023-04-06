package com.xor.holdall.ui.views.product.productvariation;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.function.SerializableBiConsumer;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.repositories.AppUserDataRepository;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.vaadinstarter.backend.AbstractEntityBackendDataProvider;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

public class ProductVariationsEditor extends CustomField<SortedSet<ProductVariation>> {

    private AppUserDataRepository appUserRepo;
    Div variationsContainer = new Div();
    private Grid<ProductVariation> variationsEditor = new Grid<>();
    private SortedSet<ProductVariation> variations = new TreeSet<>();

    Div noData = new Div();

    public ProductVariationsEditor(AppUserDataRepository appUserRepo) {
        this.appUserRepo = appUserRepo;
        setupLayout();
    }

    private void setupLayout() {
        setSizeFull();
        noData.addClassNames("no-data-notice", "mt-m");
        noData.add(new H4("No variation added"));

        variationsContainer.addClassNames("flex", "flex-col", "w-full", "h-full", "p-l", "box-border");
        add(noData, variationsContainer);

        variationsEditor.addColumn(new ComponentRenderer<>(TextField::new, nameCompomnent)).setHeader("Name")
                .setAutoWidth(true).setFrozen(true).setFlexGrow(1);

        variationsEditor.addColumn(new ComponentRenderer<>(TextField::new, skuColumnCompomnent)).setHeader("SKU")
                .setAutoWidth(true);

        variationsEditor.addColumn(new ComponentRenderer<>(NumberField::new, priceCompomnent))
                .setHeader("Price")
                .setAutoWidth(true);

        variationsEditor.addColumn(new ComponentRenderer<>(NumberField::new, salePriceColumnCompomnent))
                .setHeader("Sale Price")
                .setAutoWidth(true);

        variationsEditor.addColumn(new ComponentRenderer<>(Checkbox::new, activeInactiveCompomnent))
                .setHeader("Active")
                .setAutoWidth(true);

        // variationsEditor.addColumn(new ComponentRenderer<>(NumberField::new,
        // heightCompomnent))
        // .setHeader("height")
        // .setAutoWidth(true);

        // variationsEditor.addColumn(new ComponentRenderer<>(NumberField::new,
        // widthCompomnent))
        // .setHeader("Width")
        // .setAutoWidth(true);

        // variationsEditor.addColumn(new ComponentRenderer<>(NumberField::new,
        // lengthCompomnent))
        // .setHeader("Length")
        // .setAutoWidth(true);

        // variationsEditor.addColumn(new ComponentRenderer<>(NumberField::new,
        // weightCompomnent))
        // .setHeader("Weight")
        // .setAutoWidth(true);

        variationsEditor.addColumn(new ComponentRenderer<>(Div::new, (container, variation) -> {
            Dialog dialog = new Dialog();
            dialog.getElement().setAttribute("aria-label", "Back Order Details");
            container.addClassNames("flex", "flex-col", "pl-m", "pr-m");

            H2 headline = new H2("Back Order Details");
            headline.getStyle().set("margin-top", "0");

            Checkbox allowBackOrders = new Checkbox("Allow backorders?");
            Checkbox allowBackOrdersAllUsers = new Checkbox("Allow backorders for all users?");
            MultiSelectComboBox<AppUser> backOrdersAllowedUsers = new MultiSelectComboBox<>("Back order allowed list");
            backOrdersAllowedUsers.setItemLabelGenerator(user -> {
                return user.getName() + " (" + user.getUsername() + ")";
            });
            backOrdersAllowedUsers
                    .setDataProvider(AbstractEntityBackendDataProvider.createInstanceStringFilter(appUserRepo));

            allowBackOrders.setValue(variation.getBackOrderDetails().getAllowBackOrders());
            allowBackOrders.addValueChangeListener(evt -> {
                allowBackOrdersAllUsers.setVisible(evt.getValue());
                backOrdersAllowedUsers.setVisible(evt.getValue() && !allowBackOrdersAllUsers.getValue());
            });

            allowBackOrdersAllUsers.setValue(variation.getBackOrderDetails().getAllowAllUsers());
            allowBackOrdersAllUsers.addValueChangeListener(evt -> {
                backOrdersAllowedUsers.setVisible(!evt.getValue());
            });

            allowBackOrdersAllUsers.setVisible(false);
            backOrdersAllowedUsers.setVisible(false);

            if (CollectionUtils.isNotEmpty(variation.getBackOrderDetails().getBackOrderAllowedList())) {
                backOrdersAllowedUsers.setValue(variation.getBackOrderDetails().getBackOrderAllowedList());
            } else {
                backOrdersAllowedUsers.setValue(new HashSet<>());
            }

            Button cancelButton = new Button("Cancel", e -> dialog.close());
            Button saveButton = new Button("Add", e -> {
                variation.getBackOrderDetails().setAllowBackOrders(allowBackOrders.getValue());
                variation.getBackOrderDetails().setAllowAllUsers(allowBackOrdersAllUsers.getValue());
                variation.getBackOrderDetails().setBackOrderAllowedList(backOrdersAllowedUsers.getValue());
                variationsEditor.getDataProvider().refreshItem(variation);
            });
            saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            HorizontalLayout buttonLayout = new HorizontalLayout(cancelButton,
                    saveButton);
            buttonLayout
                    .setJustifyContentMode(FlexComponent.JustifyContentMode.END);
            buttonLayout.getStyle().set("margin-top", "var(--lumo-space-m)");

            VerticalLayout dialogLayout = new VerticalLayout(headline, allowBackOrders,
                    allowBackOrdersAllUsers, backOrdersAllowedUsers,
                    buttonLayout);

            dialogLayout.setPadding(false);
            dialogLayout.setSpacing(false);
            dialogLayout.setAlignItems(FlexComponent.Alignment.STRETCH);
            dialogLayout.getStyle().set("width", "18rem").set("max-width", "100%");

            dialog.add(dialogLayout);

            Span backOrderAllowdDetailsSpan = new Span();
            String boDetails = "";

            boDetails += variation.getBackOrderDetails().getAllowBackOrders() ? "Allowed" : "Not Allowed";
            if (variation.getBackOrderDetails().getAllowAllUsers()) {
                boDetails += " : For All Users";
            } else if (CollectionUtils.isNotEmpty(variation.getBackOrderDetails().getBackOrderAllowedList())) {
                String allowedUsers = "";
                Iterator<AppUser> iterator = variation.getBackOrderDetails().getBackOrderAllowedList().iterator();
                while (iterator.hasNext()) {
                    AppUser user = iterator.next();
                    allowedUsers = user.getName() + "-" + user.getMobileNo();
                    if (iterator.hasNext()) {
                        allowedUsers += ", ";
                    }
                }

                boDetails += " :" + allowedUsers;
            }

            backOrderAllowdDetailsSpan.setText(boDetails);
            backOrderAllowdDetailsSpan.addClassNames("text-s", "whitespace-normal");

            Span backOrderAllowdDetailsEditSpan = new Span("Edit");
            backOrderAllowdDetailsEditSpan.addClassNames("text-primary", "text-s", "text-center");
            backOrderAllowdDetailsEditSpan.addClickListener(evt -> {
                dialog.open();
            });

            container.add(dialog, backOrderAllowdDetailsSpan, backOrderAllowdDetailsEditSpan);
        })).setHeader("Back Order Details").setAutoWidth(true);

        variationsEditor.addColumn(
                new ComponentRenderer<>(Button::new, (button, variation) -> {
                    button.addThemeVariants(ButtonVariant.LUMO_ICON,
                            ButtonVariant.LUMO_ERROR,
                            ButtonVariant.LUMO_TERTIARY);
                    button.addClickListener(e -> this.removeVariation(variation));
                    button.setIcon(new Icon(VaadinIcon.TRASH));
                })).setHeader("Manage");

        variationsEditor.setAllRowsVisible(true);

        variationsContainer.add(variationsEditor);
        variationsContainer.setVisible(false);
    }

    private SerializableBiConsumer<TextField, ProductVariation> nameCompomnent = (textfield, variation) -> {
        textfield.setValue(StringUtils.isNotEmpty(variation.getName()) ? variation.getName() : "");
        textfield.addValueChangeListener(evt -> variation.setName(evt.getValue()));
    };

    private SerializableBiConsumer<TextField, ProductVariation> skuColumnCompomnent = (textfield, variation) -> {
        textfield.setValue(StringUtils.isNotEmpty(variation.getSku()) ? variation.getSku() : "");
        textfield.addValueChangeListener(evt -> variation.setSku(evt.getValue()));
    };

    private SerializableBiConsumer<NumberField, ProductVariation> salePriceColumnCompomnent = (textfield,
            variation) -> {
        if (Objects.nonNull(variation.getPrice().getSalePrice())) {
            textfield.setValue(variation.getPrice().getSalePrice());
        }
        textfield.addValueChangeListener(evt -> variation.getPrice().setSalePrice(evt.getValue()));
    };

    private SerializableBiConsumer<Checkbox, ProductVariation> activeInactiveCompomnent = (check,
            variation) -> {
        check.setValue(ApprovalStatus.getActiveCompatibleStatus().contains(variation.getApprovalStatus()));
        check.addValueChangeListener(evt -> {
            variation.setApprovalStatus(evt.getValue() ? ApprovalStatus.ACTIVE : ApprovalStatus.INACTIVE);

        });
    };

    private SerializableBiConsumer<NumberField, ProductVariation> priceCompomnent = (textfield,
            variation) -> {
        if (Objects.nonNull(variation.getPrice().getPrice())) {
            textfield.setValue(variation.getPrice().getPrice());
        }
        textfield.addValueChangeListener(evt -> variation.getPrice().setPrice(evt.getValue()));
    };

    private SerializableBiConsumer<NumberField, ProductVariation> heightCompomnent = (textfield,
            variation) -> {
        if (Objects.nonNull(variation.getShippingDetails().getHeight())) {
            textfield.setValue(variation.getShippingDetails().getHeight());
        }
        textfield.addValueChangeListener(evt -> variation.getShippingDetails().setHeight(evt.getValue()));
    };

    private SerializableBiConsumer<NumberField, ProductVariation> widthCompomnent = (textfield,
            variation) -> {
        if (Objects.nonNull(variation.getShippingDetails().getWidth())) {
            textfield.setValue(variation.getShippingDetails().getWidth());
        }
        textfield.addValueChangeListener(evt -> variation.getShippingDetails().setWidth(evt.getValue()));
    };

    private SerializableBiConsumer<NumberField, ProductVariation> lengthCompomnent = (textfield,
            variation) -> {
        if (Objects.nonNull(variation.getShippingDetails().getLength())) {
            textfield.setValue(variation.getShippingDetails().getLength());
        }
        textfield.addValueChangeListener(evt -> variation.getShippingDetails().setLength(evt.getValue()));
    };

    private SerializableBiConsumer<NumberField, ProductVariation> weightCompomnent = (textfield,
            variation) -> {
        if (Objects.nonNull(variation.getShippingDetails().getWeight())) {
            textfield.setValue(variation.getShippingDetails().getWeight());
        }
        textfield.addValueChangeListener(evt -> variation.getShippingDetails().setWeight(evt.getValue()));
    };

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
        variationsEditor.setItems(items);
        if (CollectionUtils.isEmpty(items)) {
            noData.setVisible(true);
            variationsContainer.setVisible(false);
            return;
        }

        noData.setVisible(false);
        variationsContainer.setVisible(true);
    }

    private Component createVariationEditor(ProductVariation variation) {
        return new ProductVariationEditor(variation, appUserRepo);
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
}
