package io.github.closurebit.backend.commands;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.Locale;


public class ScreenshotCommand implements Command {
    private static final Logger log = LoggerFactory.getLogger(ScreenshotCommand.class);

    @Override
    public void execute() {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);

        try {
            if (os.contains("win")) {
                triggerWindowsSnippingTool();
                log.info("Windows Snipping Tool activated (Win + Shift + S)");
            } 
            else if (os.contains("mac")) {
                triggerMacScreenshot();
                log.info("macOS screenshot tool activated (Cmd + Shift + 5)");
            } 
            else if (os.contains("nix") || os.contains("nux")) {
                triggerLinuxScreenshot();
                log.info("Linux screenshot tool activated");
            } 
            else {
                log.warn("Screenshot tool not supported on this OS: {}", os);
            }
        } catch (Exception e) {
            log.error("Failed to trigger screenshot", e);
        }
    }

    private void triggerWindowsSnippingTool() {
        simulateKeyPress(KeyEvent.VK_WINDOWS, KeyEvent.VK_SHIFT, KeyEvent.VK_S);
    }

    private void triggerMacScreenshot() {
        simulateKeyPress(KeyEvent.VK_META, KeyEvent.VK_SHIFT, KeyEvent.VK_5);
    }

    private void triggerLinuxScreenshot() {
        if (runCommand("flameshot", "gui")) return;
        if (runCommand("spectacle", "-r")) return;
        
        simulateKeyPress(KeyEvent.VK_PRINTSCREEN);
    }

    private void simulateKeyPress(int... keys) {
        try {
            Robot robot = new Robot();
            robot.setAutoDelay(30);

            for (int key : keys) {
                robot.keyPress(key);
            }

            for (int i = keys.length - 1; i >= 0; i--) {
                robot.keyRelease(keys[i]);
            }
        } catch (AWTException e) {
            log.error("Failed to simulate key press", e);
        }
    }

    private boolean runCommand(String... command) {
        try {
            new ProcessBuilder(command).start();
            return true;
        } catch (IOException e) {
            log.debug("Command '{}' not available", String.join(" ", command));
            return false;
        }
    }
}