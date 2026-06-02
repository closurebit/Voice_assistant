package io.github.closurebit.backend.pipeline;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;


class AssistantStateTest {

    @Test
    void shouldHaveThreeStates() {
        assertThat(AssistantState.values()).containsExactly(
                AssistantState.WAITING_WAKE_WORD,
                AssistantState.LISTENING_COMMAND,
                AssistantState.WAITING_TRACK_NAME
        );
    }
}