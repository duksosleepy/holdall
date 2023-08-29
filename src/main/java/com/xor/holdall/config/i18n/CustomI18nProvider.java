package com.xor.holdall.config.i18n;

import com.vaadin.flow.i18n.I18NProvider;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class CustomI18nProvider implements I18NProvider {
    private final MessageSource messageSource;

    @Autowired
    public CustomI18nProvider(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @Override
    public List<Locale> getProvidedLocales() {
        return List.of(Locale.ENGLISH,
                new Locale.Builder().setLanguage("vi").setRegion("VN").build());
    }

    @Override
    public String getTranslation(String key, Locale locale, Object... params) {
        String translation = messageSource.getMessage(key, params, locale);
        if (StringUtils.isNotBlank(translation)) {
            return translation;
        }
        return key;
    }
}
