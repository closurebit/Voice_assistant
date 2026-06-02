package io.github.closurebit.backend.commands;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class LockScreenCommandTest {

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
    void shouldLockWindows() throws Exception {
        System.setProperty("os.name", "Windows 10");
        try (MockedConstruction<ProcessBuilder> mockBuilder = mockConstruction(ProcessBuilder.class,
                (pb, context) -> when(pb.start()).thenReturn(mock(Process.class)))) {
            LockScreenCommand command = new LockScreenCommand();
            command.execute();
            verify(mockBuilder.constructed().get(0)).start();
        }
    }

    @Test
    void shouldLockMac() throws Exception {
        System.setProperty("os.name", "Mac OS X");
        try (MockedConstruction<ProcessBuilder> mockBuilder = mockConstruction(ProcessBuilder.class,
                (pb, context) -> when(pb.start()).thenReturn(mock(Process.class)))) {
            LockScreenCommand command = new LockScreenCommand();
            command.execute();
            verify(mockBuilder.constructed().get(0)).start();
        }
    }

    @Test
    void shouldLockLinux() throws Exception {
        System.setProperty("os.name", "Linux");
        try (MockedConstruction<ProcessBuilder> mockBuilder = mockConstruction(ProcessBuilder.class,
                (pb, context) -> when(pb.start()).thenReturn(mock(Process.class)))) {
            LockScreenCommand command = new LockScreenCommand();
            command.execute();
            verify(mockBuilder.constructed().get(0)).start();
        }
    }
}