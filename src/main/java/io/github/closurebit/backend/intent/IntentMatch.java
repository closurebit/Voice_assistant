package io.github.closurebit.backend.intent;


public record IntentMatch (
    Intent intent,
    double score,
    String sourcePhrase
) {}