package io.github.closurebit.backend.app;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.github.closurebit.backend.audio.AudioCapture;
import io.github.closurebit.backend.audio.AudioFormatFactory;
import io.github.closurebit.backend.audio.JavaSoundAudioCapture;
import io.github.closurebit.backend.pipeline.RecognitionPipeline;
import io.github.closurebit.backend.stt.VoskSpeechRecognizer;
import io.github.closurebit.backend.stt.WakeWordRecognizer;
import io.github.closurebit.frontend.ConsoleTranscriptPrinter;


public class AssistantRun {
    private static final Logger log = LoggerFactory.getLogger(AssistantRun.class);
    public static void main(String[] args) {
        AppConfig config = ConfigLoader.load();
        AudioCapture AudioCapture = new JavaSoundAudioCapture(AudioFormatFactory.voskFormat(config.getSampleRate()));
        WakeWordRecognizer wakeWordRecognizer = WakeWordRecognizer.create(config.getModelPath(), config.getSampleRate(), config.getWakeWord());
        VoskSpeechRecognizer commandRecognizer = VoskSpeechRecognizer.create(config.getModelPath(), config.getSampleRate());

        RecognitionPipeline pipeline = new RecognitionPipeline(AudioCapture,
                                                               wakeWordRecognizer,
                                                               commandRecognizer,
                                                               new ConsoleTranscriptPrinter(),
                                                               config.getCommandTimeoutMs(),
                                                               config.getBufferSize()
        );

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Shutdown hook triggered");
            pipeline.stop();
        }));

        try {
            pipeline.run();
        } catch (Exception e) {
            log.info("Application error", e);
            pipeline.stop();
        }       
    }
}