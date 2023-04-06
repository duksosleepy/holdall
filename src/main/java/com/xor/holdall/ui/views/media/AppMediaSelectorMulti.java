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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.StringTokenizer;

@Tag("gallery-multiple-selection")
@JsModule("./views/admin/mediagallery/media-gallery-selector-multi-server-side.ts")
public class AppMediaSelectorMulti extends LitTemplate implements HasLogger,
        HasValueAndElement<ComponentValueChangeEvent<AppMediaSelectorMulti, List<AppMedia>>, List<AppMedia>> {

    private final AbstractFieldSupport<AppMediaSelectorMulti, List<AppMedia>> fieldSupport;

    private AppMediaService mediaService;

    Dialog dialog = new Dialog();

    public AppMediaSelectorMulti(AppMediaService mediaService) {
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
    private void imagesSelected(String selection) {
        if (StringUtils.isNotBlank(selection)) {
            StringTokenizer tokenizer = new StringTokenizer(selection, ",");
            List<AppMedia> data = new ArrayList<>();
            while (tokenizer.hasMoreTokens()) {
                var id = tokenizer.nextToken();
                var selectedMedia = mediaService.findById(Long.parseLong(id)).orElse(null);
                if (selectedMedia != null) {
                    data.add(selectedMedia);
                }
            }
            setValue(data);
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
    public void setValue(List<AppMedia> value) {
        fieldSupport.setValue(value);
        if (Objects.nonNull(getValue())) {
            List<String> ids = new ArrayList<>();
            value.forEach(media -> {
                ids.add(media.getId().toString());
            });

            this.getElement().setAttribute("selectedIds", String.join(",", ids));
        }
    }

    @Override
    public List<AppMedia> getValue() {
        return fieldSupport.getValue();
    }

    @Override
    public Registration addValueChangeListener(
            ValueChangeListener<? super ComponentValueChangeEvent<AppMediaSelectorMulti, List<AppMedia>>> listener) {
        return fieldSupport.addValueChangeListener(listener);
    }
}
