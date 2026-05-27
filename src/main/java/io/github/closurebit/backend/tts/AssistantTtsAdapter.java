package io.github.closurebit.backend.tts;

import java.util.List;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.github.closurebit.backend.config.TtsResponseConfig;


public final class AssistantTtsAdapter {
    private static final Logger log = LoggerFactory.getLogger(AssistantTtsAdapter.class);

    private final TextToSpeech tts;
    private final boolean enabled;
    private final boolean greetingEnabled;
    private final Random random = new Random();
    private final TtsResponseConfig responseConfig;

    @SuppressFBWarnings(
        value = "EI_EXPOSE_REP2",
        justification = "TextToSpeech is a service (PiperJniTtsService) injected once. " +
                        "It is not a mutable data structure and is fully controlled by the application."
    )
    public AssistantTtsAdapter(TextToSpeech tts, 
                               boolean enabled,
                               boolean greetingEnabled, 
                               String responsesConfigPath) {
        
        this.tts = tts;
        this.enabled = enabled;
        this.greetingEnabled = greetingEnabled;
        this.responseConfig = loadResponseConfig(responsesConfigPath);
    }

    private TtsResponseConfig loadResponseConfig(String responsesConfigPath) {
        try {
            TtsResponseConfig config = TtsResponseConfig.load(responsesConfigPath);
            log.info("TTS responses successfully loaded from: {}", responsesConfigPath);
            return config;
        } catch (Exception e) {
            log.error("Failed to load TTS responses config from: {}. TTS will be disabled.", 
                      responsesConfigPath, e);
            throw new IllegalStateException("TTS responses configuration is required but could not be loaded", e);
        }
    }

    private List<String> getResponses(List<String> configResponses) {
        if (configResponses == null || configResponses.isEmpty()) {
            log.warn("Response list is empty or null in TTS config");
            return List.of();
        }
        return configResponses;
    }

    private String getRandomResponse(List<String> responses, Object... args) {
        List<String> list = getResponses(responses);
        
        if (list.isEmpty()) {
            log.warn("No responses available for this action");
            return "";
        }

        String response = list.get(random.nextInt(list.size()));
        return args.length > 0 ? String.format(response, args) : response;
    }

    public void speak(String text) {
        if (!enabled) {
            log.debug("TTS disabled, skipping: {}", text);
            return;
        }
        if (text == null || text.isBlank()) {
            return;
        }
        tts.speakAsync(text);
    }

    public void speakGreeting() {
        if (enabled && greetingEnabled) {
            String message = getRandomResponse(responseConfig.getGreetingResponses());
            speak(message);
        }
    }

    public void speakWakeWordConfirmed() {
        if (enabled) {
            String message = getRandomResponse(responseConfig.getWakeWordResponses());
            speak(message);
        }
    }

    public void speakCommandSuccess(String commandName) {
        if (!enabled) return;

        String message = switch (commandName) {
            case "lock_screen" -> getRandomResponse(responseConfig.getLockScreenResponses());
            case "shutdown" -> getRandomResponse(responseConfig.getShutdownResponses());
            case "cancel_shutdown" -> getRandomResponse(responseConfig.getCancelShutdownResponses());
            case "empty_trash" -> getRandomResponse(responseConfig.getEmptyTrashResponses());
            case "take_screenshot" -> getRandomResponse(responseConfig.getScreenshotResponses());
            case "stop_music" -> getRandomResponse(responseConfig.getStopMusicResponses());
            default -> getRandomResponse(responseConfig.getDefaultSuccessResponses());
        };

        speak(message);
    }

    public void speakMusicPrompt() {
        if (enabled) {
            String message = getRandomResponse(responseConfig.getTrackPromptResponses());
            speak(message);
        }
    }

    public void speakTrackPlaying(String trackName) {
        if (enabled) {
            String message = getRandomResponse(responseConfig.getTrackPlayingResponses(), trackName);
            speak(message);
        }
    }

    public void speakTrackNotFound(String trackName) {
        if (enabled) {
            String message = getRandomResponse(responseConfig.getTrackNotFoundResponses(), trackName);
            speak(message);
        }
    }

    public void speakTimeout() {
        if (enabled) {
            String message = getRandomResponse(responseConfig.getTimeoutResponses());
            speak(message);
        }
    }

    public void speakError(String errorMessage) {
        if (enabled) {
            String message = getRandomResponse(responseConfig.getErrorResponses(), errorMessage);
            speak(message);
        }
    }

    public void stop() {
        if (tts != null && tts.isSpeaking()) {
            tts.stop();
        }
    }

    public void close() {
        if (tts != null) {
            try {
                tts.close();
            } catch (Exception e) {
                log.error("TTS not closed", e);
            }
        }
    }

    public boolean isEnabled() {
        return enabled;
    }
}