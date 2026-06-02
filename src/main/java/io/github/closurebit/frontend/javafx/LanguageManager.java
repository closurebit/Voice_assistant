package io.github.closurebit.frontend.javafx;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;


public class LanguageManager {
    private static final LanguageManager INSTANCE = new LanguageManager();
    private final ReadOnlyObjectWrapper<Locale> currentLocale = new ReadOnlyObjectWrapper<>();
    private ResourceBundle bundle;

    private LanguageManager() {
        setLocale("ru");
    }

    @SuppressFBWarnings("MS_EXPOSE_REP")
    public static LanguageManager getInstance() {
        return INSTANCE;
    }

    public void setLocale(String localeCode) {
        Locale locale = Locale.forLanguageTag(localeCode);

        ResourceBundle newBundle = createBundle(locale);

        this.bundle = newBundle;

        currentLocale.set(locale);
        
        System.out.println("Language set to: " + localeCode);
    }

    private ResourceBundle createBundle(Locale locale) {
        String baseName = "io.github.closurebit.frontend.javafx.strings";
        Charset charset = StandardCharsets.UTF_8;

        try {
            ResourceBundle.Control utf8Control = new ResourceBundle.Control() {
                @Override
                public ResourceBundle newBundle(String baseName, Locale locale, String format,
                                                ClassLoader loader, boolean reload)
                        throws IllegalAccessException, InstantiationException, java.io.IOException {
                    String bundleName = toBundleName(baseName, locale);
                    String resourceName = toResourceName(bundleName, "properties");
                    try (InputStream is = loader.getResourceAsStream(resourceName)) {
                        if (is != null) {
                            return new PropertyResourceBundle(new InputStreamReader(is, charset));
                        }
                        return null;
                    }
                }
            };
            return ResourceBundle.getBundle(baseName, locale, utf8Control);
        } catch (Exception e) {
            e.printStackTrace();
            return ResourceBundle.getBundle(baseName, locale);
        }
    }

    public String getString(String key) {
        try {
            return bundle.getString(key);
        } catch (Exception e) {
            return "!" + key + "!";
        }
    }

    public ReadOnlyObjectProperty<Locale> currentLocaleProperty() {
        return currentLocale.getReadOnlyProperty();
    }

    public Locale getCurrentLocale() {
        return currentLocale.get();
    }
}