package io.github.closurebit.backend.app;


public class AppConfig {
    private final String modelPath;
    private final float sampleRate;
    private final String wakeWord;
    private final long commandTimeoutMs;
    private final int bufferSize;

    public AppConfig(String modelPath, float sampleRate, String wakeWord, long commandTimeoutMs, int bufferSize) {
        this.modelPath = modelPath;
        this.sampleRate = sampleRate;
        this.wakeWord = wakeWord;
        this.commandTimeoutMs = commandTimeoutMs;
        this.bufferSize = bufferSize;
    }

    public String getModelPath() {
        return modelPath;
    }

    public float getSampleRate() {
        return sampleRate;
    }

    public String getWakeWord() {
        return wakeWord;
    }

    public long getCommandTimeoutMs() {
        return commandTimeoutMs;
    }

    public int getBufferSize() {
        return bufferSize;
    }
}