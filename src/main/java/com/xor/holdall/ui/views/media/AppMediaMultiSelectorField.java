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
import org.apache.commons.collections4.CollectionUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AppMediaMultiSelectorField extends CustomField<List<AppMedia>> implements HasLogger {

    private AppMediaSelectorMulti mediaSelector;
    private Div preview = new Div();
    private Div noData = new Div();
    private Button selectImage = new Button("Select Image");
    private Button removeImages = new Button("Remove All");

    private List<AppMedia> value;

    public AppMediaMultiSelectorField(AppMediaService mediaService) {
        setupLayout(mediaService);
    }

    private void setupLayout(AppMediaService mediaService) {
        mediaSelector = new AppMediaSelectorMulti(mediaService);
        mediaSelector.addValueChangeListener(evt -> {
            this.setValue(evt.getValue());
            fireComponentValueChangedEvent();
        });
        Div layout = new Div();
        layout.addClassNames("flex","flex-col", "gap-m", "p-m", "bg-base", "shadow-s", "border", "border-contrast-40", "rounded-s", "items-center", "justify-center");
        noData.addClassNames("no-data-notice", "mt-m");
        noData.add(new H4("Select Image"));

        preview.addClassNames("flex", "flex-wrap", "gap-m");
        Image previewImg = new Image();
        previewImg.addClassNames("shadow-xs");
        previewImg.getStyle().set("max-width", "160px");
        previewImg.setSrc("/images/no-image.png");
        preview.add(previewImg);

        layout.add(preview);

        FlexBoxLayout buttonsLayout = new FlexBoxLayout();
        buttonsLayout.addClassName("gap-m");
        buttonsLayout.add(selectImage, removeImages);
        layout.add(buttonsLayout);

        // selectImage.addThemeName("primary");
        selectImage.addClickListener(evt -> {
            mediaSelector.openSelector();
        });

        // removeImage.addThemeName("error");
        removeImages.addClickListener(evt -> {
            this.setValue(new ArrayList<>());
        });

        mediaSelector.addValueChangeListener(evt -> {
            this.setValue(evt.getValue());
        });

        this.add(layout);
    }

    private void fireComponentValueChangedEvent() {
        fireEvent(new ComponentValueChangeEvent<>(this, this, getValue(), true));
    }

    private void updateLayout() {
        preview.removeAll();
        if (CollectionUtils.isNotEmpty(value)) {
            for (AppMedia appMedia : value) {
                Image previewImg = new Image();
                previewImg.getStyle().set("max-width", "160px");
                previewImg.setSrc("/images/no-image.png");
                var file = new File(appMedia.getMediaPath());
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
                    previewImg.setSrc(resource);
                } else {
                    previewImg.setSrc("/images/no-image.png");
                }

                preview.add(previewImg);
            }

        } else {
            Image previewImg = new Image();
            previewImg.getStyle().set("max-width", "160px");
            previewImg.setSrc("/images/no-image.png");
            preview.add(previewImg);
            mediaSelector.clear();
        }

        removeImages.setVisible(CollectionUtils.isNotEmpty(value));
    }

    @Override
    protected List<AppMedia> generateModelValue() {
        return value;
    }

    @Override
    protected void setPresentationValue(List<AppMedia> newPresentationValue) {
        this.value = newPresentationValue;
        if (Objects.nonNull(newPresentationValue)) {
            this.mediaSelector.setValue(newPresentationValue);
        }
        updateLayout();
    }
}