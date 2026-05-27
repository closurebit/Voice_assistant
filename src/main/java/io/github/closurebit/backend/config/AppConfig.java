package io.github.closurebit.backend.config;


public record AppConfig (
    String modelPath,
    float sampleRate,
    String wakeWord,
    long commandTimeoutMs,
    int bufferSize,
    double intentThreshold,
    double intentMargin,
    String embeddingModelPath,
    String embeddingTokenizerPath,
    String intentsPath,
    int maxTokens,
    double wakeWordThreshold,
    String browserCommand,
    long musicCacheTtlMinutes,
    String musicFolderPath,
    double similarityThreshold,
    String ttsModelPath,
    String ttsTokenizerPath,
    boolean ttsEnabled,
    boolean ttsGreetingEnabled,
    float ttsSpeed,
    String ttsResponsesPath
) {}