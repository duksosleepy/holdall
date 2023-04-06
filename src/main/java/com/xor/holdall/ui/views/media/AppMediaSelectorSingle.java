package com.xor.holdall.ui.views.media;

import com.vaadin.flow.component.AbstractField.ComponentValueChangeEvent;
import com.vaadin.flow.component.ClientCallable;
import com.vaadin.flow.component.HasValueAndElement;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.internal.AbstractFieldSupport;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.shared.Registration;
import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.holdall.data.model.media.AppMedia;
import com.xor.holdall.data.service.media.AppMediaService;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

@Tag("gallery-single-selection")
@JsModule("./views/admin/mediagallery/media-gallery-selector-single-server-side.ts")
public class AppMediaSelectorSingle extends LitTemplate implements HasLogger,
        HasValueAndElement<ComponentValueChangeEvent<AppMediaSelectorSingle, AppMedia>, AppMedia> {

    private final AbstractFieldSupport<AppMediaSelectorSingle, AppMedia> fieldSupport;

    private AppMediaService mediaService;

    Dialog dialog = new Dialog();

    public AppMediaSelectorSingle(AppMediaService mediaService) {
        this.mediaService = mediaService;
        this.fieldSupport = new AbstractFieldSupport<>(this, null, Objects::equals, c -> {
        });

        dialog.add(this);
        dialog.setWidth("800px");
        dialog.setCloseOnEsc(false);
        dialog.setCloseOnOutsideClick(false);

        getElement().addEventListener("on-cancel", evt -> {
            closeSelector();
        });
    }

    @ClientCallable
    private void imageSelected(String selection) {
        if (StringUtils.isNotBlank(selection)) {
            var selectedMedia = mediaService.findById(Long.parseLong(selection)).orElse(null);
            // this.fireEvent(new ComponentValueChangeEvent<AppMediaSelectorSingle,
            // AppMedia>);
            setValue(selectedMedia);
            closeSelector();
        } else {
            setValue(null);
        }
    }

    public void openSelector() {
        if (this.isReadOnly()) {
            return;
        }

        dialog.setOpened(true);
    }

    public void closeSelector() {
        dialog.setOpened(false);
    }

    @Override
    public void setValue(AppMedia value) {
        fieldSupport.setValue(value);
        if (Objects.nonNull(getValue())) {
            this.getElement().setAttribute("selectedId", value.getId() + "");
        }
    }

    @Override
    public AppMedia getValue() {
        return fieldSupport.getValue();
    }

    @Override
    public Registration addValueChangeListener(
            ValueChangeListener<? super ComponentValueChangeEvent<AppMediaSelectorSingle, AppMedia>> listener) {
        return fieldSupport.addValueChangeListener(listener);
    }
}
