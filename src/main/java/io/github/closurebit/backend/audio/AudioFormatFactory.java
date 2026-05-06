package io.github.closurebit.backend.audio;

import javax.sound.sampled.AudioFormat;


public final class AudioFormatFactory {
    private AudioFormatFactory() { }

    public static AudioFormat voskFormat(float sampleRate) {
        return new AudioFormat(
            sampleRate,
            16,
            1,
            true,
            false
        );
    }
}