package io.github.closurebit.backend.intent;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


class IntentRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldLoadIntentsFromValidJson() throws Exception {
        String json = """
                [
                  {
                    "id": "1",
                    "name": "lock",
                    "phrases": ["заблокируй экран"],
                    "action": "lock_screen"
                  }
                ]
                """;
        Path file = tempDir.resolve("intents.json");
        Files.writeString(file, json);

        IntentRepository repository = new IntentRepository();
        List<Intent> intents = repository.load(file.toString());

        assertThat(intents).hasSize(1);
        assertThat(intents.get(0).action()).isEqualTo("lock_screen");
    }

    @Test
    void shouldThrowExceptionWhenFileNotFound() {
        IntentRepository repository = new IntentRepository();
        assertThatThrownBy(() -> repository.load("nonexistent.json"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot load intents");
    }
}