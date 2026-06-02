package io.github.closurebit.frontend.javafx;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class LauncherTest {

    @Test
    void shouldLaunchApp() {
        try (MockedStatic<AssistantFxApp> appMock = mockStatic(AssistantFxApp.class)) {
            Launcher.main(new String[0]);
            appMock.verify(() -> AssistantFxApp.launchApp(any(String[].class)));
        }
    }
}