package io.github.closurebit.backend.tts;


public record VoiceInfo (
    String name,
    String language,
    String gender,
    float sampleRate,
    float quality
) {}