package io.github.closurebit.backend.app;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.github.closurebit.backend.audio.AudioCapture;
import io.github.closurebit.backend.audio.AudioFormatFactory;
import io.github.closurebit.backend.audio.JavaSoundAudioCapture;
import io.github.closurebit.backend.config.AppConfig;
import io.github.closurebit.backend.config.ConfigLoader;
import io.github.closurebit.backend.embedding.EmbeddingService;
import io.github.closurebit.backend.embedding.OnnxEmbeddingService;
import io.github.closurebit.backend.intent.CommandRouter;
import io.github.closurebit.backend.intent.Intent;
import io.github.closurebit.backend.intent.IntentMatcher;
import io.github.closurebit.backend.intent.IntentRepository;
import io.github.closurebit.backend.pipeline.RecognitionPipeline;
import io.github.closurebit.backend.stt.VoskSpeechRecognizer;
import io.github.closurebit.backend.stt.WakeWordRecognizer;
import io.github.closurebit.frontend.ConsoleTranscriptPrinter;


public class AssistantRun {
    private static final Logger log = LoggerFactory.getLogger(AssistantRun.class);
    public static void main(String[] args) {
        AppConfig config = ConfigLoader.load();
        AudioCapture audioCapture = new JavaSoundAudioCapture(AudioFormatFactory.voskFormat(config.sampleRate()));

        EmbeddingService embeddingService = OnnxEmbeddingService.create(config.embeddingModelPath(),
                                                                        config.embeddingTokenizerPath(),
                                                                        config.maxTokens()
        );
        WakeWordRecognizer wakeWordRecognizer = WakeWordRecognizer.create(config.modelPath(),
                                                                          config.sampleRate(),
                                                                          config.wakeWord(),
                                                                          embeddingService,
                                                                          config.wakeWordThreshold()
        );
        VoskSpeechRecognizer commandRecognizer = VoskSpeechRecognizer.create(config.modelPath(), config.sampleRate());
        
        IntentRepository intentRepository = new IntentRepository();
        List<Intent> intents = intentRepository.load(config.intentsPath());
        IntentMatcher intentMatcher = new IntentMatcher(embeddingService, intents, config.intentThreshold(), config.intentMargin());
        CommandRouter commandRouter = new CommandRouter();

        RecognitionPipeline pipeline = new RecognitionPipeline(audioCapture,
                                                               wakeWordRecognizer,
                                                               commandRecognizer,
                                                               new ConsoleTranscriptPrinter(),
                                                               intentMatcher,
                                                               commandRouter,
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