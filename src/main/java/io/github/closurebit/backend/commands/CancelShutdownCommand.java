package io.github.closurebit.backend.commands;

import java.io.IOException;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class CancelShutdownCommand implements Command {
    private static final Logger log = LoggerFactory.getLogger(CancelShutdownCommand.class);

    @Override
    public void execute() {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        
        try {
            if (os.contains("win")) {
                cancelWindows();
            } else if (os.contains("mac")) {
                cancelMac();
            } else if (os.contains("nix") || os.contains("nux")) {
                cancelLinux();
            } else {
                log.warn("Cancel shutdown not supported on this OS: {}", os);
            }
        } catch (Exception e) {
            log.error("Failed to cancel shutdown", e);
        }
    }

    private void cancelWindows() {
        try {
            ProcessBuilder pb = new ProcessBuilder("shutdown", "/a");
            pb.start();
            log.info("Windows shutdown cancelled");
        } catch (IOException e) {
            log.error("Failed to cancel Windows shutdown", e);
        }
    }

    private void cancelMac() {
        try {
            ProcessBuilder pb = new ProcessBuilder("sudo", "shutdown", "-c");
            pb.start();
            log.info("macOS shutdown cancelled");
        } catch (IOException e) {
            log.error("Failed to cancel macOS shutdown", e);
        }
    }

    private void cancelLinux() {
        try {
            ProcessBuilder pb = new ProcessBuilder("shutdown", "-c");
            pb.start();
            log.info("Linux shutdown cancelled");
        } catch (IOException e) {
            log.error("Failed to cancel Linux shutdown", e);
        }
    }
}