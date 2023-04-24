package com.xor.holdall.ui.views.media;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.FlexLayout.FlexDirection;
import com.vaadin.flow.server.StreamResource;
import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.holdall.data.model.media.AppMedia;
import com.xor.holdall.data.service.media.AppMediaService;
import com.xor.vaadinstarter.ui.components.FlexBoxLayout;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.Objects;

public class AppMediaSingleSelectorField extends CustomField<AppMedia> implements HasLogger {

    private AppMediaSelectorSingle mediaSelectorSingle;
    private Image preview = new Image();
    private Div noData = new Div();
    private Button selectImage = new Button("Select Image");
    private Button removeImage = new Button("Remove Image");

    private AppMedia value;

    public AppMediaSingleSelectorField(AppMediaService mediaService) {
        setupLayout(mediaService);
    }

    private void setupLayout(AppMediaService mediaService) {
        mediaSelectorSingle = new AppMediaSelectorSingle(mediaService);
        Div layout = new Div();
        layout.addClassNames("flex","flex-col", "gap-m", "p-m", "bg-base", "shadow-s", "border", "border-contrast-20", "rounded-s","items-center", "justify-center");
        noData.addClassNames("no-data-notice", "mt-m");
        noData.add(new H4("Select Image"));
        preview.getStyle().set("max-width", "160px");
        preview.setSrc("/images/no-image.png");
        layout.add(preview);

        FlexBoxLayout buttonsLayout = new FlexBoxLayout();
        buttonsLayout.addClassName("gap-m");
        buttonsLayout.add(selectImage, removeImage);
        layout.add(buttonsLayout);

        // selectImage.addThemeName("primary");
        selectImage.addClickListener(evt -> {
            mediaSelectorSingle.openSelector();
        });

        // removeImage.addThemeName("error");
        removeImage.addClickListener(evt -> {
            this.setValue(null);
        });

        mediaSelectorSingle.addValueChangeListener(evt -> {
            this.setValue(evt.getValue());
        });

        this.add(layout);
    }

    private void updateLayout() {
        if (Objects.nonNull(value)) {
            var file = new File(value.getMediaPath());
            if (file.exists()) {
                StreamResource resource = null;
                resource = new StreamResource(file.getName().toString(), () -> {
                    try {
                        return new FileInputStream(file);
                    } catch (FileNotFoundException fnfex) {
                        logError("Saved file not found");
                    }

                    return null;
                });
                preview.setSrc(resource);
            } else {
                preview.setSrc("/images/no-image.png");
            }
        } else {
            preview.setSrc("/images/no-image.png");
            mediaSelectorSingle.clear();
        }

        removeImage.setVisible(Objects.nonNull(value));
    }

    @Override
    protected AppMedia generateModelValue() {
        return value;
    }

    @Override
    protected void setPresentationValue(AppMedia newPresentationValue) {
        this.value = newPresentationValue;
        if (Objects.nonNull(newPresentationValue)) {
            this.mediaSelectorSingle.setValue(newPresentationValue);
        }
        updateLayout();
    }

}
