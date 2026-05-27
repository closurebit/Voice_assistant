package io.github.closurebit.backend.commands;

import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class LockScreenCommand implements Command{
    private static final Logger log = LoggerFactory.getLogger(LockScreenCommand.class);
    
    @Override
    public void execute() {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        try {
            if (os.contains("win"))
                lockWindows();
            else if (os.contains("mac"))
                lockMac();
            else if (os.contains("nix") || os.contains("nux"))
                lockLinux();
            else
                log.warn("Screen lock is not supported on this OS: {}", os);
        } catch (Exception e) {
            log.error("Failed to lock screen", e);
        }
    }

    private void lockWindows() {
        try{
            ProcessBuilder pb = new ProcessBuilder("rundll32.exe", "user32.dll,LockWorkStation");
            pb.start();
            log.info("Screen locked (Windows)");
        } catch (Exception e) {
            log.error("Failed to lock screen on Windows", e);
        }
    }

    private void lockMac() {
        try {
            ProcessBuilder pb = new ProcessBuilder("pmset", "displaysleepnow");
            pb.start();
            log.info("Screen locked (macOS)");
        } catch (Exception e) {
            log.error("Failed to lock screen on macOS", e);
        }
    }

    private void lockLinux() {
        String[] lockCommands = {
            "gnome-screensaver-command -l",
            "xdg-screensaver lock",
            "dm-tool lock",
            "loginctl lock-session"
        };

        for (String cmd : lockCommands) {
            try {
                ProcessBuilder pb = new ProcessBuilder(cmd.split(" "));
                pb.start();
                log.info("Screen locked (Linux) using: {}", cmd);
                return;
            } catch (Exception e) {
                log.debug("Failed to execute '{}': {}", cmd, e.getMessage());
            }
        }
        
        log.error("Failed to lock screen on Linux. No supported lock command found.");
    }
}