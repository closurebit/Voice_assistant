package io.github.closurebit.backend.commands;

import java.io.IOException;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class EmptyTrashCommand implements Command {
    private static final Logger log = LoggerFactory.getLogger(EmptyTrashCommand.class);

    @Override
    public void execute() {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);

        try {
            if (os.contains("win"))
                emptyWindowsTrash();
            else if (os.contains("mac"))
                emptyMacTrash();
            else if (os.contains("nix") || os.contains("nux"))
                emptyLinuxTrash();
            else
                log.warn("Empty trash is not supported on this OS: {}", os);
        } catch (Exception e) {
            log.error("Failed to empty trash", e);
        }
    }

    private void emptyWindowsTrash() {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                "powershell.exe",
                "-Command",
                "Clear-RecycleBin -Force -Confirm:$false"
            );

            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode == 0 || exitCode == 1)
                log.info("Trash emptied successfully (Windwows)");
        } catch (IOException | InterruptedException e) {
            log.error("Error emptying trash on Windows", e);
        }
    }

    private void emptyMacTrash() {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                "osascript",
                "-e",
                "tell application \"Finder\" to empty trash"
            );

            int exitCode = pb.start().waitFor();

            if (exitCode == 0)
                log.info("Trash emptied successfully (macOS)");
            else
                log.warn("Failed to empty trash (macOS)");
        } catch (IOException | InterruptedException e) {
            log.error("Error emptying trash on macOS", e);
        }
    }

    private void emptyLinuxTrash() {
        String[] commands = {
                "trash-empty",
                "gio trash --empty",
                "rm -rf ~/.local/share/Trash/files/* ~/.local/share/Trash/info/*"
        };

        for (String cmd : commands) {
            try {
                ProcessBuilder pb = new ProcessBuilder(cmd.split("\\s+"));
                int exitCode = pb.start().waitFor();

                if (exitCode == 0) {
                    log.info("Trash emptied successfully (Linux) using: {}", cmd);
                    return;
                }
            } catch (IOException | InterruptedException e) {
                log.debug("Failed to execute '{}': {}", cmd, e.getMessage());
            }
        }

        log.error("Failed to empty trash on Linux. No supported empty trash command found.");
    }
}