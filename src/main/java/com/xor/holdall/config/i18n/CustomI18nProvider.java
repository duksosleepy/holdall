package com.xor.holdall.config.i18n;

import com.vaadin.flow.i18n.I18NProvider;
import com.xor.groundwork.commons.utils.HasLogger;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class CustomI18nProvider implements I18NProvider, HasLogger {
    private final MessageSource messageSource;

    @Autowired
    public CustomI18nProvider(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @Override
    public List<Locale> getProvidedLocales() {
        return List.of(Locale.ENGLISH,
                new Locale.Builder().setLanguage("vn").setRegion("vi").build());
    }

    @Override
    public String getTranslation(String key, Locale locale, Object... params) {
        try {
            String translation = messageSource.getMessage(key, params, locale);
            if (StringUtils.isNotBlank(translation)) {
                return translation;
            }
        } catch (Exception ex) {
//            logInfo("Translation not available cause " + ex.getMessage());
        }
        return key;
    }
}
