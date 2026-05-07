package io.github.closurebit.backend.app;


public record AppConfig (
    String modelPath,
    float sampleRate,
    String wakeWord,
    long commandTimeoutMs,
    int bufferSize
) {}