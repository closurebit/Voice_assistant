package io.github.closurebit.backend.commands;

import java.io.IOException;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class StopMusicCommand implements Command {
    private static final Logger log = LoggerFactory.getLogger(StopMusicCommand.class);

    @Override
    public void execute() {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        
        try {
            if (os.contains("win")) {
                stopMusicWindows();
            } else if (os.contains("mac")) {
                stopMusicMac();
            } else if (os.contains("nix") || os.contains("nux")) {
                stopMusicLinux();
            } else {
                log.warn("Stop music not supported on this OS: {}", os);
            }
        } catch (Exception e) {
            log.error("Failed to stop music", e);
        }
    }

    private void stopMusicWindows() {
        String[] playersToKill = {
            "YandexMusic.exe",
            "Spotify.exe",
            "AppleMusic.exe",
            "deezer.exe",
            "Tidal.exe",
            "wmplayer.exe",
            "Music.UI.exe",
            "vlc.exe",
            "foobar2000.exe",
            "AIMP.exe",
            "winamp.exe",
            "Quintessential.exe",
            "MediaMonkey.exe",
            "MusicBee.exe",
            "Clementine.exe",
            "Strawberry.exe",
            "chrome.exe",
            "firefox.exe",
            "msedge.exe",
            "opera.exe",
            "brave.exe",
            "QQMusic.exe",
            "Kugou.exe",
            "NetEaseMusic.exe"
        };
        
        int killedCount = 0;
        
        for (String player : playersToKill) {
            try {
                ProcessBuilder pb = new ProcessBuilder("taskkill", "/f", "/im", player);
                pb.redirectErrorStream(true);
                Process process = pb.start();
                int exitCode = process.waitFor();
                if (exitCode == 0) {
                    log.info("Stopped music player: {}", player);
                    killedCount++;
                }
            } catch (IOException | InterruptedException e) {
                log.debug("Could not kill {}: {}", player, e.getMessage());
            }
        }
        
        if (killedCount > 0) {
            log.info("Stopped {} music player(s)", killedCount);
            return;
        }
        
        try {
            ProcessBuilder pb = new ProcessBuilder(
                "cmd.exe", "/c",
                "powershell -Command \"(New-Object -ComObject WMPlayer.OCX).controls.stop()\" 2>$null"
            );
            pb.start();
            log.info("Sent system stop music command");
        } catch (IOException e) {
            log.error("Failed to stop system audio", e);
        }
    }

    private void stopMusicMac() {
        String[] commands = {
            "osascript -e 'tell application \"Music\" to stop'",
            "osascript -e 'tell application \"Spotify\" to pause'",
            "pkill -i \"Music\"",
            "pkill -i \"Spotify\""
        };
        
        for (String cmd : commands) {
            try {
                ProcessBuilder pb = new ProcessBuilder(cmd.split("\\s+", 2));
                Process process = pb.start();
                int exitCode = process.waitFor();
                if (exitCode == 0) {
                    log.info("Stopped music on macOS using: {}", cmd);
                    return;
                }
            } catch (IOException | InterruptedException e) {
                log.debug("Command failed: {}", cmd);
            }
        }
    }

    private void stopMusicLinux() {
        String[] commands = {
            "pkill vlc",
            "pkill spotify",
            "pkill rhythmbox",
            "pkill audacious",
            "playerctl stop"
        };
        
        for (String cmd : commands) {
            try {
                ProcessBuilder pb = new ProcessBuilder(cmd.split("\\s+"));
                Process process = pb.start();
                int exitCode = process.waitFor();
                if (exitCode == 0) {
                    log.info("Stopped music on Linux using: {}", cmd);
                    return;
                }
            } catch (IOException | InterruptedException e) {
                log.debug("Command failed: {}", cmd);
            }
        }
    }
}