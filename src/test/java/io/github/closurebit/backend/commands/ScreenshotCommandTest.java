package io.github.closurebit.backend.commands;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThatCode;


class ScreenshotCommandTest {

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
    void shouldNotThrowOnWindows() {
        System.setProperty("os.name", "Windows 10");
        ScreenshotCommand command = new ScreenshotCommand();
        assertThatCode(command::execute).doesNotThrowAnyException();
    }

    @Test
    void shouldNotThrowOnMac() {
        System.setProperty("os.name", "Mac OS X");
        ScreenshotCommand command = new ScreenshotCommand();
        assertThatCode(command::execute).doesNotThrowAnyException();
    }

    @Test
    void shouldNotThrowOnLinux() {
        System.setProperty("os.name", "Linux");
        ScreenshotCommand command = new ScreenshotCommand();
        assertThatCode(command::execute).doesNotThrowAnyException();
    }

    @Test
    void shouldNotThrowOnUnknownOs() {
        System.setProperty("os.name", "Solaris");
        ScreenshotCommand command = new ScreenshotCommand();
        assertThatCode(command::execute).doesNotThrowAnyException();
    }
}