package io.github.closurebit.backend.app;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.github.closurebit.backend.audio.AudioCapture;
import io.github.closurebit.backend.audio.AudioFormatFactory;
import io.github.closurebit.backend.audio.JavaSoundAudioCapture;
import io.github.closurebit.backend.cache.MusicSearchCache;
import io.github.closurebit.backend.commands.CommandRouter;
import io.github.closurebit.backend.config.AppConfig;
import io.github.closurebit.backend.config.ConfigLoader;
import io.github.closurebit.backend.embedding.EmbeddingService;
import io.github.closurebit.backend.embedding.OnnxEmbeddingService;
import io.github.closurebit.backend.intent.Intent;
import io.github.closurebit.backend.intent.IntentMatcher;
import io.github.closurebit.backend.intent.IntentRepository;
import io.github.closurebit.backend.pipeline.RecognitionPipeline;
import io.github.closurebit.backend.stt.VoskSpeechRecognizer;
import io.github.closurebit.backend.stt.WakeWordRecognizer;
import io.github.closurebit.backend.tts.AssistantTtsAdapter;
import io.github.closurebit.backend.tts.PiperJniTtsService;
import io.github.closurebit.backend.tts.TextToSpeech;
import io.github.closurebit.frontend.ConsoleTranscriptPrinter;
import io.github.closurebit.frontend.javafx.ConfigManager;


public class AssistantRun {
    private static final Logger log = LoggerFactory.getLogger(AssistantRun.class);

    private static RecognitionPipeline pipeline;

    public static void main(String[] args) {
        AppConfig baseConfig = ConfigLoader.load();

        ConfigManager cfgManager = ConfigManager.getInstance();

        String wakeWord = cfgManager.getWakeWord();
        String modelPath = cfgManager.getVoskModelPath();
        String ttsModelPath = cfgManager.getTtsModelPath();
        String ttsTokenizerPath = cfgManager.getTtsTokenizerPath();
        String ttsResponsesPath = cfgManager.getTtsResponsesPath();
        String intentsPath = cfgManager.getIntentsPath();

        AppConfig config = new AppConfig(
            modelPath,
            baseConfig.sampleRate(),
            wakeWord,
            Long.parseLong(cfgManager.getCommandTimeoutMs()),
            baseConfig.bufferSize(),
            baseConfig.intentThreshold(),
            baseConfig.intentMargin(),
            baseConfig.embeddingModelPath(),
            baseConfig.embeddingTokenizerPath(),
            intentsPath,
            baseConfig.maxTokens(),
            baseConfig.wakeWordThreshold(),
            cfgManager.getBrowserCommand(),
            baseConfig.musicCacheTtlMinutes(),
            cfgManager.getMusicFolderPath(),
            baseConfig.similarityThreshold(),
            ttsModelPath,
            ttsTokenizerPath,
            cfgManager.isTtsEnabled(),
            cfgManager.isTtsGreetingEnabled(),
            baseConfig.ttsSpeed(),
            ttsResponsesPath
        );

        MusicSearchCache.init(config.musicCacheTtlMinutes());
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
        CommandRouter commandRouter = new CommandRouter(config);
        commandRouter.loadEmbeddingServiceForMusicCommand(embeddingService);

        TextToSpeech tts = new PiperJniTtsService(
            config.ttsModelPath(),
            config.ttsTokenizerPath()
        );

        AssistantTtsAdapter ttsAdapter = new AssistantTtsAdapter(
            tts, 
            config.ttsEnabled(),
            config.ttsGreetingEnabled(), 
            config.ttsResponsesPath()
        );

        if (config.ttsEnabled() && config.ttsGreetingEnabled()) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            ttsAdapter.speakGreeting();
        }

        commandRouter.loadTtsAdapter(ttsAdapter);

        pipeline = new RecognitionPipeline(audioCapture,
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

    public static void stopPipeline() {
        if (pipeline != null) {
            pipeline.stop();
            log.info("Pipeline stopped by external request");
        }
    }
}