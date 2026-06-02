package io.github.closurebit.frontend.javafx;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;


class ConfigManagerTest {

    @Test
    void shouldReturnSingletonInstance() {
        ConfigManager config = ConfigManager.getInstance();

        assertThat(config).isNotNull();
    }

    @Test
    void shouldGetCorrectPathsForLanguage() {
        ConfigManager config = ConfigManager.getInstance();

        config.setLanguage("ru");
        assertThat(config.getVoskModelPath())
                .contains("ru");

        config.setLanguage("en");
        assertThat(config.getVoskModelPath())
                .contains("en");
    }
}