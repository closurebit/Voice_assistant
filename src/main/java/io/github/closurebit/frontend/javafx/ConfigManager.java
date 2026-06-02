package io.github.closurebit.frontend.javafx;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;


public class ConfigManager {
    private static final String EXTERNAL_CONFIG_FILE = "user-config.properties";
    private final Properties props = new Properties();
    private final Properties defaultProps = new Properties();

    private static final ConfigManager INSTANCE = new ConfigManager();

    private ConfigManager() {
        ensureConfigDirExists();
        loadDefaultsFromResources();
        loadExternalOverrides();
    }

    @SuppressFBWarnings("MS_EXPOSE_REP")
    public static ConfigManager getInstance() {
        return INSTANCE;
    }

    private String appPath(String relativePath) {
        String jpackageAppPath = System.getProperty("jpackage.app-path");
        if (jpackageAppPath != null && !jpackageAppPath.isBlank()) {
            Path parent = Paths.get(jpackageAppPath).getParent();
            if (parent != null) {
                return parent.resolve("app").resolve(relativePath).toString();
            }
        }
        return Paths.get(System.getProperty("user.dir"), relativePath).toString();
    }

    private static Path getConfigDir() {
        String localAppData = System.getenv("LOCALAPPDATA");
        if (localAppData != null && !localAppData.isBlank()) {
            return Paths.get(localAppData, "VoiceAssistant");
        } else {
            String userHome = System.getProperty("user.home");
            return Paths.get(userHome, ".voiceassistant");
        }
    }

    private static void ensureConfigDirExists() {
        Path configDir = getConfigDir();
        if (!Files.exists(configDir)) {
            try {
                Files.createDirectories(configDir);
                System.out.println("[Config] Created config directory: " + configDir);
            } catch (IOException e) {
                System.err.println("[Config] Cannot create config directory: " + configDir);
                e.printStackTrace();
            }
        }
    }

    private static Path getConfigFilePath() {
        return getConfigDir().resolve(EXTERNAL_CONFIG_FILE);
    }

    private void loadDefaultsFromResources() {
        try (
            InputStream input =
                getClass().getClassLoader().getResourceAsStream("application.properties")
        ) {
            if (input != null) {

                try (Reader reader =
                        new InputStreamReader(input, StandardCharsets.UTF_8)) {

                    defaultProps.load(reader);
                }

                props.putAll(defaultProps);

                System.out.println("[Config] Loaded default properties from application.properties");
                System.out.println(
                    "[Config] Wake word ru = "
                    + defaultProps.getProperty("app.wake-word-ru")
                );

            } else {
                System.err.println(
                    "[Config] application.properties not found in resources, using hardcoded defaults"
                );
                setHardcodedDefaults();
            }
        } catch (IOException e) {
            e.printStackTrace();
            setHardcodedDefaults();
        }
    }

    private void setHardcodedDefaults() {
        defaultProps.setProperty("app.command-timeout-ms", "7000");
        defaultProps.setProperty("app.browser-command", "https://google.com");
        defaultProps.setProperty("app.music-folder-path", "D:/MY_TRACKS");
        defaultProps.setProperty("app.tts-enabled", "true");
        defaultProps.setProperty("app.tts-greeting-enabled", "true");
        defaultProps.setProperty("app.language", "ru");

        defaultProps.setProperty("app.model-path-ru", "models/vosk-model-small-ru-0.22");
        defaultProps.setProperty("app.wake-word-ru", "джаред");
        defaultProps.setProperty("app.tts-model-path-ru", "models/tts-models/ru_RU-ruslan-medium.onnx");
        defaultProps.setProperty("app.tts-tokenizer-path-ru", "models/tts-models/ru_RU-ruslan-medium.onnx.json");
        defaultProps.setProperty("app.tts-responses-path-ru", "config/tts-responses-ru.json");
        defaultProps.setProperty("app.intents-path-ru", "config/intents-ru.json");

        defaultProps.setProperty("app.model-path-en", "models/vosk-model-small-en-us-0.22");
        defaultProps.setProperty("app.wake-word-en", "jarred");
        defaultProps.setProperty("app.tts-model-path-en", "models/tts-models/en_US-lessac-medium.onnx");
        defaultProps.setProperty("app.tts-tokenizer-path-en", "models/tts-models/en_US-lessac-medium.onnx.json");
        defaultProps.setProperty("app.tts-responses-path-en", "config/tts-responses-en.json");
        defaultProps.setProperty("app.intents-path-en", "config/intents-en.json");
        props.putAll(defaultProps);
        System.out.println("[Config] Using hardcoded defaults");
    }

    private void loadExternalOverrides() {
        Path configPath = getConfigFilePath();
        if (Files.exists(configPath)) {
            try (InputStream input = new FileInputStream(configPath.toFile())) {
                Properties userProps = new Properties();
                userProps.load(input);
                props.putAll(userProps);
                System.out.println("[Config] Loaded user overrides from: " + configPath);
            } catch (IOException e) {
                System.err.println("[Config] Failed to load user config from: " + configPath);
                e.printStackTrace();
            }
        } else {
            String systemLang = java.util.Locale.getDefault().getLanguage();

            if (!systemLang.equals("ru")) {
                systemLang = "en";
            }

            props.setProperty("app.language", systemLang);

            System.out.println(
                "[Config] No user config found. Using system language: "
                + systemLang
            );
        }
    }

    public void load() {
        props.clear();
        props.putAll(defaultProps);
        loadExternalOverrides();
        System.out.println("[Config] Reloaded configuration");
    }

    public void save() {
        Properties toSave = new Properties();
        toSave.setProperty("app.command-timeout-ms", props.getProperty("app.command-timeout-ms"));
        toSave.setProperty("app.browser-command", props.getProperty("app.browser-command"));
        toSave.setProperty("app.music-folder-path", props.getProperty("app.music-folder-path"));
        toSave.setProperty("app.tts-enabled", props.getProperty("app.tts-enabled"));
        toSave.setProperty("app.tts-greeting-enabled", props.getProperty("app.tts-greeting-enabled"));
        toSave.setProperty("app.language", getLanguage());

        Path configPath = getConfigFilePath();
        try (OutputStream output = new FileOutputStream(configPath.toFile())) {
            toSave.store(output, "User overrides for application configuration");
            System.out.println("[Config] Saved user config to: " + configPath);
        } catch (IOException e) {
            System.err.println("[Config] Failed to save config to: " + configPath);
            e.printStackTrace();
        }
    }

    public String getCommandTimeoutMs() {
        return props.getProperty("app.command-timeout-ms", "7000");
    }

    public void setCommandTimeoutMs(String value) {
        props.setProperty("app.command-timeout-ms", value);
    }

    public String getBrowserCommand() {
        return props.getProperty("app.browser-command", "https://google.com");
    }

    public void setBrowserCommand(String value) {
        props.setProperty("app.browser-command", value);
    }

    public String getMusicFolderPath() {
        return props.getProperty("app.music-folder-path", "D:/MY_TRACKS");
    }

    public void setMusicFolderPath(String value) {
        props.setProperty("app.music-folder-path", value);
    }

    public boolean isTtsEnabled() {
        return Boolean.parseBoolean(props.getProperty("app.tts-enabled", "true"));
    }

    public void setTtsEnabled(boolean value) {
        props.setProperty("app.tts-enabled", Boolean.toString(value));
    }

    public boolean isTtsGreetingEnabled() {
        return Boolean.parseBoolean(props.getProperty("app.tts-greeting-enabled", "true"));
    }

    public void setTtsGreetingEnabled(boolean value) {
        props.setProperty("app.tts-greeting-enabled", Boolean.toString(value));
    }

    public String getLanguage() {
        return props.getProperty("app.language", "ru");
    }

    public void setLanguage(String value) {
        props.setProperty("app.language", value);
    }

    public String getVoskModelPath() {
        String lang = getLanguage();
        String key = "app.model-path-" + lang;
        String defaultValue = lang.equals("en")
                ? "models/vosk-model-small-en-us-0.22"
                : "models/vosk-model-small-ru-0.22";

        return appPath(props.getProperty(key, defaultValue));
    }

    public String getWakeWord() {
        String lang = getLanguage();
        String key = "app.wake-word-" + lang;
        String defaultValue = lang.equals("en") ? "jarred" : "джаред";
        return props.getProperty(key, defaultValue);
    }

    public String getTtsModelPath() {
        String lang = getLanguage();
        String key = "app.tts-model-path-" + lang;
        String defaultValue = lang.equals("en") ? "models/tts-models/en_US-lessac-medium.onnx" : "models/tts-models/ru_RU-ruslan-medium.onnx";
        return appPath(props.getProperty(key, defaultValue));
    }

    public String getTtsTokenizerPath() {
        String lang = getLanguage();
        String key = "app.tts-tokenizer-path-" + lang;
        String defaultValue = lang.equals("en") ? "models/tts-models/en_US-lessac-medium.onnx.json" : "models/tts-models/ru_RU-ruslan-medium.onnx.json";
        return appPath(props.getProperty(key, defaultValue));
    }

    public String getTtsResponsesPath() {
        String lang = getLanguage();
        String key = "app.tts-responses-path-" + lang;
        String defaultValue = lang.equals("en") ? "config/tts-responses-en.json" : "config/tts-responses-ru.json";
        return appPath(props.getProperty(key, defaultValue));
    }

    public String getIntentsPath() {
        String lang = getLanguage();
        String key = "app.intents-path-" + lang;
        String defaultValue = lang.equals("en") ? "config/intents-en.json" : "config/intents-ru.json";
        return appPath(props.getProperty(key, defaultValue));
    }
}