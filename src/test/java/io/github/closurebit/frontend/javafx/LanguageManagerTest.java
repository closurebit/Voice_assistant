package io.github.closurebit.frontend.javafx;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Locale;
import static org.assertj.core.api.Assertions.assertThat;


class LanguageManagerTest {

    @BeforeEach
    void setUp() {
        try {
            java.lang.reflect.Field instance = LanguageManager.class.getDeclaredField("INSTANCE");
            instance.setAccessible(true);
            java.lang.reflect.Field modifiers = java.lang.reflect.Field.class.getDeclaredField("modifiers");
            modifiers.setAccessible(true);
            modifiers.setInt(instance, instance.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
            instance.set(null, null);
        } catch (Exception ignored) {}
    }

    @Test
    void shouldSetLocaleRu() {
        LanguageManager lm = LanguageManager.getInstance();
        lm.setLocale("ru");
        assertThat(lm.getCurrentLocale().getLanguage()).isEqualTo("ru");
        String str = lm.getString("settings.header");
        assertThat(str).isNotBlank();
        assertThat(str).doesNotStartWith("!");
    }

    @Test
    void shouldSetLocaleEn() {
        LanguageManager lm = LanguageManager.getInstance();
        lm.setLocale("en");
        assertThat(lm.getCurrentLocale().getLanguage()).isEqualTo("en");
        String str = lm.getString("settings.header");
        assertThat(str).isNotBlank();
        assertThat(str).doesNotStartWith("!");
    }

    @Test
    void shouldFallbackToKeyWhenMissing() {
        LanguageManager lm = LanguageManager.getInstance();
        lm.setLocale("ru");
        String missing = lm.getString("missing.key");
        assertThat(missing).isEqualTo("!missing.key!");
    }
}