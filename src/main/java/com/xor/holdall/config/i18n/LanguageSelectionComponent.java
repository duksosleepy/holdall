package com.xor.holdall.config.i18n;

import com.vaadin.flow.component.AbstractField;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.component.template.Id;
import com.vaadin.flow.i18n.I18NProvider;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.repositories.AppUserDataRepository;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.utils.Message;
import org.apache.commons.lang3.StringUtils;

import java.util.Locale;
import java.util.Objects;


@Tag("language-selection")
@JsModule("./views/admin/language-selection.ts")
public class LanguageSelectionComponent extends LitTemplate {
    @Id("language-combo")
    ComboBox<Locale> languageComboBox;

    AppUserDataRepository userDataRepository;

    public void setupComponent(I18NProvider i18NProvider, AppUserDataRepository userDataRepository) {
        this.userDataRepository = userDataRepository;
        languageComboBox.setItemLabelGenerator(locale -> {
            if (StringUtils.equals(locale.getLanguage(), "en")) {
                return "English";
            } else if (StringUtils.equals(locale.getLanguage(), "vn")) {
                return "Vietnamese";
            } else {
                return "English";
            }
        });

        languageComboBox.setItems(i18NProvider.getProvidedLocales());
        languageComboBox.setValue(CommonUtils.getCurrentUserDefaultLocale());
        Message.localChanged(CommonUtils.getCurrentUserDefaultLocale().getLanguage());
        languageComboBox.addValueChangeListener(this::languageChanged);
    }

    private void languageChanged(AbstractField.ComponentValueChangeEvent<ComboBox<Locale>, Locale> event) {
        Locale selectedLocale = event.getValue();
        if (Objects.isNull(selectedLocale)) {
            return;
        }

        AppUser currentAppUser = GWSecurityUtils.getCurrentAppUser();
        if (Objects.nonNull(currentAppUser)) {
            currentAppUser.setDefaultLanguage(selectedLocale.getLanguage());
            userDataRepository.save(currentAppUser);
        }

        Message.localChanged(CommonUtils.getCurrentUserDefaultLocale().getLanguage());
        this.getElement().callJsFunction("changeLanguage", selectedLocale.getLanguage());

        MainLayout.get().reloadNaviItems();
        UI.getCurrent().getPage().reload();
    }
}
