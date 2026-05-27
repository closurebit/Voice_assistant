package io.github.closurebit.backend.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;


public final class ConfigLoader {
    private ConfigLoader() {}

    public static AppConfig load() {
        Properties properties = new Properties();

        try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) 
                throw new IllegalStateException("application.properties not found");
            try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load application.properties", e);
        }

        String modelPath = required(properties, "app.model-path");
        float sampleRate = Float.parseFloat(required(properties, "app.sample-rate"));
        String wakeWord = required(properties, "app.wake-word");
        long commandTimeoutMs = Long.parseLong(required(properties, "app.command-timeout-ms"));
        int bufferSize = Integer.parseInt(required(properties, "app.buffer-size"));
        double intentThreshold = Double.parseDouble(required(properties, "app.intent-threshold"));
        double intentMargin = Double.parseDouble(required(properties, "app.intent-margin"));
        String embeddingModelPath = required(properties, "app.embedding-model-path");
        String embeddingTokenizerPath = required(properties, "app.embedding-tokenizer-path");
        String intentsPath = required(properties, "app.intents-path");
        int maxTokens = Integer.parseInt(required(properties, "app.max-tokens"));
        double wakeWordThreshold = Double.parseDouble(required(properties, "app.wake-word-threshold"));
        String browserCommand = required(properties, "app.browser-command");
        long musicCacheTtlMinutes = Long.parseLong(required(properties, "app.music-cache-ttl-minutes"));
        String musicFolderPath = required(properties, "app.music-folder-path");
        double similarityThreshold = Double.parseDouble(required(properties, "app.similarity-threshold"));
        String ttsModelPath = required(properties, "app.tts-model-path");
        String ttsTokenizerPath = required(properties, "app.tts-tokenizer-path");
        boolean ttsEnabled = Boolean.parseBoolean(properties.getProperty("app.tts-enabled", "true"));
        boolean ttsGreetingEnabled = Boolean.parseBoolean(properties.getProperty("app.tts-greeting-enabled", "true"));
        float ttsSpeed = Float.parseFloat(properties.getProperty("app.tts-speed", "1.0"));
        String ttsResponsesPath = properties.getProperty("app.tts-responses-path");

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

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank())
            throw new IllegalStateException(key + " is missing in application.properties");
        return value.trim();
    }
}