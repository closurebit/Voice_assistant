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
        AudioCapture audioCapture = new JavaSoundAudioCapture(AudioFormatFactory.voskFormat(config.sampleRate()));
        WakeWordRecognizer wakeWordRecognizer = WakeWordRecognizer.create(config.modelPath(), config.sampleRate(), config.wakeWord());
        VoskSpeechRecognizer commandRecognizer = VoskSpeechRecognizer.create(config.modelPath(), config.sampleRate());

        RecognitionPipeline pipeline = new RecognitionPipeline(audioCapture,
                                                               wakeWordRecognizer,
                                                               commandRecognizer,
                                                               new ConsoleTranscriptPrinter(),
                                                               config.commandTimeoutMs(),
                                                               config.bufferSize()
        );

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Shutdown hook triggered");
            pipeline.stop();
        }));

        try {
            pipeline.run();
        } catch (Exception e) {
            log.error("Application error", e);
            pipeline.stop();
        }       
    }
}