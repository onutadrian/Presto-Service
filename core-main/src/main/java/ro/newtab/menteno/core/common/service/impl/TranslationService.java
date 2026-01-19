package ro.newtab.menteno.core.common.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class TranslationService {

    private final MessageSource messageSource;

    public String translate(String key, String[] args, String language) {
        return getMessageForUserLanguage(key, args, language);
    }

    private String getMessageForUserLanguage(String key, String[] args, String language) {
        if (language != null) {
            return messageSource.getMessage(key, args, Locale.of(language));
        } else {
            return messageSource.getMessage(key, args, LocaleContextHolder.getLocale());
        }
    }
}

