package io.github.closurebit.frontend.javafx;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;


class MainAssistantStageTest {

    @Test
    void shouldGetInstance() {
        MainAssistantStage stage = MainAssistantStage.getInstance();

        assertThat(stage).isNotNull();
    }

    @Test
    void shouldReturnSameInstance() {
        MainAssistantStage first = MainAssistantStage.getInstance();
        MainAssistantStage second = MainAssistantStage.getInstance();

        assertThat(first).isSameAs(second);
    }
}