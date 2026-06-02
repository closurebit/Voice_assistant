package io.github.closurebit.frontend.javafx;

import javafx.application.Platform;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class AssistantFxAppTest {

    @Test
    void shouldNotifyWakeWord() {
        try (MockedStatic<Platform> platform = mockStatic(Platform.class);
             MockedStatic<MainAssistantStage> stageMock = mockStatic(MainAssistantStage.class)) {
            MainAssistantStage mockStage = mock(MainAssistantStage.class);
            stageMock.when(MainAssistantStage::getInstance).thenReturn(mockStage);

            AssistantFxApp.notifyWakeWord();

            platform.verify(() -> Platform.runLater(any(Runnable.class)));
        }
    }

    @Test
    void shouldNotifyThinking() {
        try (MockedStatic<Platform> platform = mockStatic(Platform.class);
             MockedStatic<MainAssistantStage> stageMock = mockStatic(MainAssistantStage.class)) {
            MainAssistantStage mockStage = mock(MainAssistantStage.class);
            stageMock.when(MainAssistantStage::getInstance).thenReturn(mockStage);

            AssistantFxApp.notifyThinking();

            platform.verify(() -> Platform.runLater(any(Runnable.class)));
        }
    }

    @Test
    void shouldNotifySpeaking() {
        try (MockedStatic<Platform> platform = mockStatic(Platform.class);
             MockedStatic<MainAssistantStage> stageMock = mockStatic(MainAssistantStage.class)) {
            MainAssistantStage mockStage = mock(MainAssistantStage.class);
            stageMock.when(MainAssistantStage::getInstance).thenReturn(mockStage);

            AssistantFxApp.notifySpeaking();

            platform.verify(() -> Platform.runLater(any(Runnable.class)));
        }
    }
}