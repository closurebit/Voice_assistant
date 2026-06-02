package io.github.closurebit.backend.commands;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CancelShutdownCommandTest {

    private String originalOs;

    @BeforeEach
    void setUp() {
        originalOs = System.getProperty("os.name");
    }

    @AfterEach
    void tearDown() {
        System.setProperty("os.name", originalOs);
    }

    @Test
    void shouldCancelWindowsShutdown() throws IOException {
        System.setProperty("os.name", "Windows 10");
        try (MockedConstruction<ProcessBuilder> mockBuilder = mockConstruction(ProcessBuilder.class,
                (pb, context) -> {})) {
            CancelShutdownCommand command = new CancelShutdownCommand();
            command.execute();
            ProcessBuilder captured = mockBuilder.constructed().get(0);
            verify(captured).start();
        }
    }

    @Test
    void shouldCancelMacShutdown() throws IOException {
        System.setProperty("os.name", "Mac OS X");
        try (MockedConstruction<ProcessBuilder> mockBuilder = mockConstruction(ProcessBuilder.class,
                (pb, context) -> {})) {
            CancelShutdownCommand command = new CancelShutdownCommand();
            command.execute();
            ProcessBuilder captured = mockBuilder.constructed().get(0);
            verify(captured).start();
        }
    }

    @Test
    void shouldCancelLinuxShutdown() throws IOException {
        System.setProperty("os.name", "Linux");
        try (MockedConstruction<ProcessBuilder> mockBuilder = mockConstruction(ProcessBuilder.class,
                (pb, context) -> {})) {
            CancelShutdownCommand command = new CancelShutdownCommand();
            command.execute();
            ProcessBuilder captured = mockBuilder.constructed().get(0);
            verify(captured).start();
        }
    }
}