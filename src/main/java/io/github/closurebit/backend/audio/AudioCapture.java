package io.github.closurebit.backend.audio;

import javax.sound.sampled.AudioFormat;


public interface AudioCapture extends AutoCloseable {
    void start();

    int read(byte[] buffer);

    void stop();

    AudioFormat getAudioFormat();
}