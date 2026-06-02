package io.github.closurebit.backend.config;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;


class ConfigLoaderTest {

    @Test
    void shouldLoadDefaultConfig() {
        AppConfig config = ConfigLoader.load();

        assertThat(config.sampleRate()).isEqualTo(16000.0f);
        assertThat(config.commandTimeoutMs()).isEqualTo(7000L);
        assertThat(config.intentThreshold()).isGreaterThan(0.8);
    }
}