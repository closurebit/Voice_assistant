package io.github.closurebit.backend.commands;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class BrowserCommandTest {

    @Test
    void shouldStartBrowserProcess() throws IOException {
        String browserCommand = "https://google.com";
        try (MockedConstruction<ProcessBuilder> mockBuilder = mockConstruction(ProcessBuilder.class)) {
            BrowserCommand command = new BrowserCommand(browserCommand);
            command.execute();
            ProcessBuilder captured = mockBuilder.constructed().get(0);
            verify(captured).start();
        }
    }

    @Test
    void shouldNotThrowExceptionOnFailure() throws IOException {
        BrowserCommand command = new BrowserCommand("invalid");
        try (MockedConstruction<ProcessBuilder> mockBuilder = mockConstruction(ProcessBuilder.class,
                (pb, context) -> when(pb.start()).thenThrow(new IOException("failed")))) {
            command.execute();
        }
    }
}