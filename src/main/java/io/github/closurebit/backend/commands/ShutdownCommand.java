package io.github.closurebit.backend.commands;

import java.io.IOException;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class ShutdownCommand implements Command {
    private static final Logger log = LoggerFactory.getLogger(ShutdownCommand.class);

    @Override
    public void execute() {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        
        try {
            if (os.contains("win")) {
                shutdownWindows();
            } else if (os.contains("mac")) {
                shutdownMac();
            } else if (os.contains("nix") || os.contains("nux")) {
                shutdownLinux();
            } else {
                log.warn("Shutdown not supported on this OS: {}", os);
            }
        } catch (Exception e) {
            log.error("Failed to shutdown computer", e);
        }
    }

    private void shutdownWindows() {
        try {
            ProcessBuilder pb = new ProcessBuilder("shutdown", "/s", "/t", "30", "/c", "Computer will shutdown in 30 seconds. Say 'cancel shutdown' to abort.");
            pb.start();
            log.info("Windows shutdown initiated with 30 second delay");
        } catch (IOException e) {
            log.error("Failed to shutdown Windows", e);
        }
    }

    private void shutdownMac() {
        try {
            ProcessBuilder pb = new ProcessBuilder("sudo", "shutdown", "-h", "+0.5");
            pb.start();
            log.info("macOS shutdown initiated");
        } catch (IOException e) {
            log.error("Failed to shutdown macOS", e);
        }
    }

    private void shutdownLinux() {
        try {
            ProcessBuilder pb = new ProcessBuilder("shutdown", "-h", "+0.5");
            pb.start();
            log.info("Linux shutdown initiated");
        } catch (IOException e) {
            log.error("Failed to shutdown Linux", e);
        }
    }
}