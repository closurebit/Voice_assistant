package io.github.closurebit.backend.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class TtsResponseConfig {
    private static final Logger log = LoggerFactory.getLogger(TtsResponseConfig.class);

    private List<String> wakeWordResponses;
    private List<String> greetingResponses;
    private List<String> lockScreenResponses;
    private List<String> shutdownResponses;
    private List<String> cancelShutdownResponses;
    private List<String> emptyTrashResponses;
    private List<String> screenshotResponses;
    private List<String> stopMusicResponses;
    private List<String> defaultSuccessResponses;
    private List<String> trackPromptResponses;
    private List<String> trackPlayingResponses;
    private List<String> trackNotFoundResponses;
    private List<String> timeoutResponses;
    private List<String> errorResponses;

    public List<String> getWakeWordResponses() { return new ArrayList<>(wakeWordResponses); }
    public List<String> getGreetingResponses() { return new ArrayList<>(greetingResponses); }
    public List<String> getLockScreenResponses() { return new ArrayList<>(lockScreenResponses); }
    public List<String> getShutdownResponses() { return new ArrayList<>(shutdownResponses); }
    public List<String> getCancelShutdownResponses() { return new ArrayList<>(cancelShutdownResponses); }
    public List<String> getEmptyTrashResponses() { return new ArrayList<>(emptyTrashResponses); }
    public List<String> getScreenshotResponses() { return new ArrayList<>(screenshotResponses); }
    public List<String> getStopMusicResponses() { return new ArrayList<>(stopMusicResponses); }
    public List<String> getDefaultSuccessResponses() { return new ArrayList<>(defaultSuccessResponses); }
    public List<String> getTrackPromptResponses() { return new ArrayList<>(trackPromptResponses); }
    public List<String> getTrackPlayingResponses() { return new ArrayList<>(trackPlayingResponses); }
    public List<String> getTrackNotFoundResponses() { return new ArrayList<>(trackNotFoundResponses); }
    public List<String> getTimeoutResponses() { return new ArrayList<>(timeoutResponses); }
    public List<String> getErrorResponses() { return new ArrayList<>(errorResponses); }

    @JsonProperty("wake_word_responses")
    public void setWakeWordResponses(List<String> wakeWordResponses) { 
        this.wakeWordResponses = new ArrayList<>(wakeWordResponses);
    }

    @JsonProperty("greeting_responses")
    public void setGreetingResponses(List<String> greetingResponses) { 
        this.greetingResponses = new ArrayList<>(greetingResponses); 
    }

    @JsonProperty("lock_screen_responses")
    public void setLockScreenResponses(List<String> lockScreenResponses) { 
        this.lockScreenResponses = new ArrayList<>(lockScreenResponses); 
    }

    @JsonProperty("shutdown_responses")
    public void setShutdownResponses(List<String> shutdownResponses) { 
        this.shutdownResponses = new ArrayList<>(shutdownResponses); 
    }

    @JsonProperty("cancel_shutdown_responses")
    public void setCancelShutdownResponses(List<String> cancelShutdownResponses) { 
        this.cancelShutdownResponses = new ArrayList<>(cancelShutdownResponses); 
    }

    @JsonProperty("empty_trash_responses")
    public void setEmptyTrashResponses(List<String> emptyTrashResponses) { 
        this.emptyTrashResponses = new ArrayList<>(emptyTrashResponses); 
    }

    @JsonProperty("screenshot_responses")
    public void setScreenshotResponses(List<String> screenshotResponses) { 
        this.screenshotResponses = new ArrayList<>(screenshotResponses); 
    }

    @JsonProperty("stop_music_responses")
    public void setStopMusicResponses(List<String> stopMusicResponses) { 
        this.stopMusicResponses = new ArrayList<>(stopMusicResponses); 
    }

    @JsonProperty("default_success_responses")
    public void setDefaultSuccessResponses(List<String> defaultSuccessResponses) { 
        this.defaultSuccessResponses = new ArrayList<>(defaultSuccessResponses); 
    }

    @JsonProperty("track_prompt_responses")
    public void setTrackPromptResponses(List<String> trackPromptResponses) { 
        this.trackPromptResponses = new ArrayList<>(trackPromptResponses); 
    }

    @JsonProperty("track_playing_responses")
    public void setTrackPlayingResponses(List<String> trackPlayingResponses) { 
        this.trackPlayingResponses = new ArrayList<>(trackPlayingResponses); 
    }

    @JsonProperty("track_not_found_responses")
    public void setTrackNotFoundResponses(List<String> trackNotFoundResponses) { 
        this.trackNotFoundResponses = new ArrayList<>(trackNotFoundResponses); 
    }

    @JsonProperty("timeout_responses")
    public void setTimeoutResponses(List<String> timeoutResponses) { 
        this.timeoutResponses = new ArrayList<>(timeoutResponses); 
    }

    @JsonProperty("error_responses")
    public void setErrorResponses(List<String> errorResponses) { 
        this.errorResponses = new ArrayList<>(errorResponses); 
    }

    public static TtsResponseConfig load(String configPath) {
        if (configPath == null || configPath.isBlank()) {
            throw new IllegalArgumentException("TTS responses config path is empty");
        }

        ObjectMapper mapper = new ObjectMapper();

        try (InputStream input = TtsResponseConfig.class.getClassLoader().getResourceAsStream(configPath)) {
            if (input != null) {
                System.out.println("[TTS Config] Loaded from classpath: " + configPath);
                return mapper.readValue(input, TtsResponseConfig.class);
            }
        } catch (IOException e) {
            log.debug("Classpath load failed, trying file system", e);
        }

        try {
            Path path = Paths.get(configPath);
            if (!Files.exists(path))
                path = Paths.get(System.getProperty("user.dir"), configPath);

            if (Files.exists(path)) {
                System.out.println("[TTS Config] Loaded from file system: " + path);
                return mapper.readValue(path.toFile(), TtsResponseConfig.class);
            } else 
                throw new IllegalStateException("TTS responses config not found: " + configPath);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load TTS responses config from: " + configPath, e);
        }
    }
}