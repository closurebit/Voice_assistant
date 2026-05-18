package io.github.closurebit.backend.audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.Line;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.TargetDataLine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class JavaSoundAudioCapture implements AudioCapture {
    private static final Logger log = LoggerFactory.getLogger(JavaSoundAudioCapture.class);

    private final AudioFormat targetFormat;
    private AudioFormat deviceFormat;
    private TargetDataLine line;

    public JavaSoundAudioCapture(AudioFormat targetFormat) {
        this.targetFormat = targetFormat;
    }

    @Override
    public void start() {
        try {
            DataLine.Info info = new DataLine.Info(TargetDataLine.class,
                                                   targetFormat
            );
            line = (TargetDataLine)AudioSystem.getLine(info);
            line.open(targetFormat);
            line.start();
            this.deviceFormat = targetFormat;
            log.info("Microphone has been successfully opened in the target format: {}",
                     targetFormat
            );
        } catch (LineUnavailableException e) {
            log.warn("The target format {} is not supported by the device. We are looking for any compatible...",
                     targetFormat
            );

            try {
                Mixer.Info[] mixers = AudioSystem.getMixerInfo();
                for (Mixer.Info mixerInfo : mixers) {
                    Mixer mixer = AudioSystem.getMixer(mixerInfo);
                    Line.Info[] targetLineInfos = mixer.getTargetLineInfo();
                    for (Line.Info lineInfo : targetLineInfos) {
                        if (lineInfo.getLineClass() == TargetDataLine.class) {
                            DataLine.Info dataLineInfo = (DataLine.Info) lineInfo;
                            for (AudioFormat format : dataLineInfo.getFormats()) {
                                if (format.getChannels() == 1 &&
                                    format.getSampleSizeInBits() == 16 &&
                                    format.getEncoding().equals(AudioFormat.Encoding.PCM_SIGNED)) {
                                        line = (TargetDataLine) mixer.getLine(dataLineInfo);
                                        line.open(format);
                                        line.start();
                                        this.deviceFormat = format;
                                        log.info("The microphone is launched with a dynamically selected format: {}",
                                                 deviceFormat
                                        );
                                        return;
                                }
                            }
                        }
                    }
                }
                throw new IllegalStateException("No suitable audio devices were found.");
            } catch (Exception ex) {
                throw new IllegalStateException("Audio capture could not be started in any of the formats", ex);
            }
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

    @Override
    public AudioFormat getAudioFormat() {
        if (deviceFormat == null)
            throw new IllegalStateException("Audio capture was not started, the format is unknown");
        return deviceFormat;
    }
}