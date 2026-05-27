package io.github.closurebit.backend.commands;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.github.closurebit.backend.config.AppConfig;
import io.github.closurebit.backend.embedding.EmbeddingService;
import io.github.closurebit.backend.intent.IntentMatch;
import io.github.closurebit.backend.tts.AssistantTtsAdapter;


public class CommandRouter {
    private static final Logger log = LoggerFactory.getLogger(CommandRouter.class);

    private final Map<String, Command> commandMap = new ConcurrentHashMap<>();    
    private String currentTrackName;
    private EmbeddingService embeddingService;
    private final AppConfig config;
    private AssistantTtsAdapter ttsAdapter;

    public CommandRouter(AppConfig config) {
        this.config = config;
        register("open_browser", new BrowserCommand(config.browserCommand()));
        register("lock_screen", new LockScreenCommand());
        register("empty_trash", new EmptyTrashCommand());
        register("take_screenshot", new ScreenshotCommand());
        register("stop_music", new StopMusicCommand());
        register("shutdown", new ShutdownCommand());
        register("cancel_shutdown", new CancelShutdownCommand());
        register("time_now", new TimeCommand());
    }

    public void register(String action, Command command) {
        commandMap.put(action, command);
        log.debug("The following action command has been registered: {}", action);
    }

    public void execute(IntentMatch match) {
        if (match == null) {
            log.info("There is no suitable intent");
            return;
        }

        String action = match.intent().action();
        
        if ("play_music".equals(action)) {
            if (currentTrackName == null || currentTrackName.isEmpty()) {
                log.warn("No track name set for play_music command");
                return;
            }
            Command playMusicCommand = new PlayMusicCommand(
                currentTrackName,
                config.musicFolderPath(),
                embeddingService,
                config.similarityThreshold(),
                ttsAdapter
            );
            log.info("Executing play_music command for track: {}", currentTrackName);
            playMusicCommand.execute();
            currentTrackName = null;
            return;
        }
        
        Command command = commandMap.get(action);
        if (command == null) {
            log.warn("Unknown action: {}, the command is not registered", action);
            return;
        }

        log.info("Executing a command for an action: {}", action);
        command.execute();

        if (ttsAdapter != null && !"time_now".equals(action)) {
            ttsAdapter.speakCommandSuccess(action);
        }
    }

    public void loadTrackNameForPlayMusic(String trackName) {
        this.currentTrackName = trackName;
        log.debug("Track name loaded for music command: {}", trackName);
    }

    public void loadEmbeddingServiceForMusicCommand(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    public void loadTtsAdapter(AssistantTtsAdapter ttsAdapter) {
        this.ttsAdapter = ttsAdapter;
        commandMap.put("time_now", new TimeCommand(ttsAdapter));
        log.info("TTS adapter loaded and TimeCommand updated");
    }

    public AssistantTtsAdapter getTtsAdapter() {
        return ttsAdapter;
    }   
}