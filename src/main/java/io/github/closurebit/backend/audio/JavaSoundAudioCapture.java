package io.github.closurebit.backend.audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.TargetDataLine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class JavaSoundAudioCapture implements AudioCapture {
    private static final Logger log = LoggerFactory.getLogger(JavaSoundAudioCapture.class);

    private final AudioFormat format;
    private TargetDataLine line;

    public JavaSoundAudioCapture(AudioFormat format) {
        this.format = format;
    }

    @Override
    public void start() {
        try {
            DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
            line = (TargetDataLine)AudioSystem.getLine(info);
            line.open(format);
            line.start();
            log.info("Microphone started with format: {}", format);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot start microphone capture", e);
        }
    }

    @Override
    public int read(byte[] buffer) {
        if (line == null)
            throw new IllegalStateException("Audio capture not started");
        return line.read(buffer, 0, buffer.length);
    }

    @Override
    public void stop() {
        if (line != null) {
            line.stop();
            line.flush();
            log.info("Microphone stopped");
        }
    }

    @Override
    public void close() {
        if (line != null) {
            line.close();
            log.info("Microphone closed");
        }
    }
}