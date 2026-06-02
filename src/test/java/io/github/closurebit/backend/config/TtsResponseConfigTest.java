package io.github.closurebit.backend.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


class TtsResponseConfigTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldLoadFromFileSystem() throws Exception {
        String json = """
                {
                  "wake_word_responses": ["Слушаю"],
                  "greeting_responses": ["Привет"],
                  "track_playing_responses": ["Включаю %s"]
                }
                """;
        Path file = tempDir.resolve("tts.json");
        Files.writeString(file, json);

        TtsResponseConfig config = TtsResponseConfig.load(file.toString());

        assertThat(config.getWakeWordResponses()).containsExactly("Слушаю");
        assertThat(config.getGreetingResponses()).containsExactly("Привет");
        assertThat(config.getTrackPlayingResponses()).containsExactly("Включаю %s");
    }

    @Test
    void shouldThrowWhenConfigNotFound() {
        assertThatThrownBy(() -> TtsResponseConfig.load("missing.json"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not found");
    }
}