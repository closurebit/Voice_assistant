package io.github.closurebit.backend.app;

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

        String modelPath = properties.getProperty("app.model-path");
        float sampleRate = Float.parseFloat(properties.getProperty("app.sample-rate", "16_000"));
        String wakeWord = properties.getProperty("app.wake-word");
        long commandTimeoutMs = Long.parseLong(properties.getProperty("app.command-timeout-ms", "6_000"));
        int bufferSize = Integer.parseInt(properties.getProperty("app.buffer-size", "4096"));

        if (modelPath == null || modelPath.isBlank()) {
            throw new IllegalStateException("app.model-path is missing in application.properties");
        }

        return new AppConfig(modelPath, sampleRate, wakeWord, commandTimeoutMs, bufferSize);
    }
}