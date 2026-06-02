package io.github.closurebit.backend.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;
import java.io.InputStreamReader;


public final class ConfigLoader {

    private ConfigLoader() {}

    public static AppConfig load() {
        Properties properties = new Properties();

        Path appDir = getAppDir();
        Path propertiesPath = appDir.resolve("application.properties");

        try {
            if (Files.exists(propertiesPath)) {
                try (Reader reader =
                            Files.newBufferedReader(
                                    propertiesPath,
                                    StandardCharsets.UTF_8
                            )) {

                    properties.load(reader);

                    System.out.println(
                            "[ConfigLoader] Loaded from file: "
                                    + propertiesPath
                    );
                }
            } else {
                try (var input =
                            ConfigLoader.class.getClassLoader()
                                    .getResourceAsStream(
                                            "application.properties"
                                    )) {

                    if (input == null) {
                        throw new IllegalStateException(
                                "application.properties not found"
                        );
                    }

                    try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                        properties.load(reader);
                    }

                    System.out.println(
                            "[ConfigLoader] Loaded from classpath"
                    );
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Cannot load application.properties",
                    e
            );
        }

        float sampleRate =
                Float.parseFloat(required(properties, "app.sample-rate"));

        long commandTimeoutMs =
                Long.parseLong(required(properties, "app.command-timeout-ms"));

        int bufferSize =
                Integer.parseInt(required(properties, "app.buffer-size"));

        double intentThreshold =
                Double.parseDouble(required(properties, "app.intent-threshold"));

        double intentMargin =
                Double.parseDouble(required(properties, "app.intent-margin"));

        String embeddingModelPath =
                appDir.resolve(required(properties, "app.embedding-model-path"))
                        .toString();

        String embeddingTokenizerPath =
                appDir.resolve(required(properties, "app.embedding-tokenizer-path"))
                        .toString();

        int maxTokens =
                Integer.parseInt(required(properties, "app.max-tokens"));

        double wakeWordThreshold =
                Double.parseDouble(required(properties, "app.wake-word-threshold"));

        String browserCommand =
                required(properties, "app.browser-command");

        long musicCacheTtlMinutes =
                Long.parseLong(required(properties, "app.music-cache-ttl-minutes"));

        String musicFolderPath =
                required(properties, "app.music-folder-path");

        double similarityThreshold =
                Double.parseDouble(required(properties, "app.similarity-threshold"));

        boolean ttsEnabled =
                Boolean.parseBoolean(
                        properties.getProperty("app.tts-enabled", "true")
                );

        boolean ttsGreetingEnabled =
                Boolean.parseBoolean(
                        properties.getProperty("app.tts-greeting-enabled", "true")
                );

        float ttsSpeed =
                Float.parseFloat(
                        properties.getProperty("app.tts-speed", "1.0")
                );

        String modelPath = "";
        String wakeWord = "";
        String intentsPath = "";
        String ttsModelPath = "";
        String ttsTokenizerPath = "";
        String ttsResponsesPath = "";

        return new AppConfig(
                modelPath,
                sampleRate,
                wakeWord,
                commandTimeoutMs,
                bufferSize,
                intentThreshold,
                intentMargin,
                embeddingModelPath,
                embeddingTokenizerPath,
                intentsPath,
                maxTokens,
                wakeWordThreshold,
                browserCommand,
                musicCacheTtlMinutes,
                musicFolderPath,
                similarityThreshold,
                ttsModelPath,
                ttsTokenizerPath,
                ttsEnabled,
                ttsGreetingEnabled,
                ttsSpeed,
                ttsResponsesPath
        );
    }

    private static Path getAppDir() {
        String appPath = System.getProperty("jpackage.app-path");
        if (appPath != null && !appPath.isBlank()) {
            Path appDir = Paths.get(appPath);
            Path parent = appDir.getParent();
            if (parent != null) {
                return parent.resolve("app");
            }
        }
        String userDir = System.getProperty("user.dir");
        return userDir != null ? Paths.get(userDir) : Paths.get(".");
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    key + " is missing in application.properties"
            );
        }

        return value.trim();
    }
}