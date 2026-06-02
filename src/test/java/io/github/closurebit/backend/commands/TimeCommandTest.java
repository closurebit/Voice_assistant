package io.github.closurebit.backend.commands;

import io.github.closurebit.backend.tts.AssistantTtsAdapter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class TimeCommandTest {

    @Mock
    private AssistantTtsAdapter ttsAdapter;

    @Test
    void shouldSpeakCurrentTimeWithTts() {
        when(ttsAdapter.isEnabled()).thenReturn(true);
        TimeCommand command = new TimeCommand(ttsAdapter);
        command.execute();
        verify(ttsAdapter).speak(anyString());
    }

    @Test
    void shouldNotSpeakWhenTtsDisabled() {
        when(ttsAdapter.isEnabled()).thenReturn(false);
        TimeCommand command = new TimeCommand(ttsAdapter);
        command.execute();
        verify(ttsAdapter, never()).speak(anyString());
    }

    @Test
    void shouldUseFallbackWhenTtsNull() {
        TimeCommand command = new TimeCommand(null);
        command.execute();
    }
}