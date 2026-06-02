package io.github.closurebit.backend.commands;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class StopMusicCommandTest {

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
    void shouldKillProcessesOnWindows() throws Exception {
        System.setProperty("os.name", "Windows 10");
        try (MockedConstruction<ProcessBuilder> mockBuilder = mockConstruction(ProcessBuilder.class,
                (pb, context) -> {
                    Process p = mock(Process.class);
                    when(p.waitFor()).thenReturn(0);
                    when(pb.start()).thenReturn(p);
                })) {
            StopMusicCommand command = new StopMusicCommand();
            command.execute();
            verify(mockBuilder.constructed().get(0)).start();
        }
    }

    @Test
    void shouldStopMusicOnMac() throws Exception {
        System.setProperty("os.name", "Mac OS X");
        try (MockedConstruction<ProcessBuilder> mockBuilder = mockConstruction(ProcessBuilder.class,
                (pb, context) -> {
                    Process p = mock(Process.class);
                    when(p.waitFor()).thenReturn(0);
                    when(pb.start()).thenReturn(p);
                })) {
            StopMusicCommand command = new StopMusicCommand();
            command.execute();
            verify(mockBuilder.constructed().get(0)).start();
        }
    }

    @Test
    void shouldStopMusicOnLinux() throws Exception {
        System.setProperty("os.name", "Linux");
        try (MockedConstruction<ProcessBuilder> mockBuilder = mockConstruction(ProcessBuilder.class,
                (pb, context) -> {
                    Process p = mock(Process.class);
                    when(p.waitFor()).thenReturn(0);
                    when(pb.start()).thenReturn(p);
                })) {
            StopMusicCommand command = new StopMusicCommand();
            command.execute();
            verify(mockBuilder.constructed().get(0)).start();
        }
    }
}