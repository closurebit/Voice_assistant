package io.github.closurebit.backend.commands;

import io.github.closurebit.backend.config.AppConfig;
import io.github.closurebit.backend.intent.Intent;
import io.github.closurebit.backend.intent.IntentMatch;
import io.github.closurebit.backend.tts.AssistantTtsAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.List;


@ExtendWith(MockitoExtension.class)
class CommandRouterTest {

    @Mock
    private AppConfig config;
    @Mock
    private AssistantTtsAdapter ttsAdapter;

    private CommandRouter router;

    @BeforeEach
    void setUp() {
        when(config.browserCommand()).thenReturn("https://google.com");
        router = new CommandRouter(config);
        router.loadTtsAdapter(ttsAdapter);
    }

    @Test
    void shouldExecuteRegisteredCommand() {
        Intent intent = new Intent("1", "lock", List.of(), "lock_screen");
        IntentMatch match = new IntentMatch(intent, 0.95, "заблокируй");

        router.execute(match);

        verify(ttsAdapter).speakCommandSuccess("lock_screen");
    }
}