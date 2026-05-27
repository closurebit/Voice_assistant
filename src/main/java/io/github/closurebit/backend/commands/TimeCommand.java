package io.github.closurebit.backend.commands;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.github.closurebit.backend.tts.AssistantTtsAdapter;


public class TimeCommand implements Command {
    private static final Logger log = LoggerFactory.getLogger(TimeCommand.class);
    
    private final AssistantTtsAdapter ttsAdapter;
    
    public TimeCommand(AssistantTtsAdapter ttsAdapter) {
        this.ttsAdapter = ttsAdapter;
    }

    public TimeCommand() {
        this.ttsAdapter = null;
    }

    @Override
    public void execute() {
        LocalTime now = LocalTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        String timeString = now.format(formatter);
        
        String message = getTimeMessage(now);
        
        if (ttsAdapter != null && ttsAdapter.isEnabled()) {
            ttsAdapter.speak(message);
            log.info("Time announced with Piper TTS: {}", message);
        } else {
            speakWithSystemFallback(message);
        }
        
        log.info("Current time: {}", timeString);
    }
    
    private String getTimeMessage(LocalTime time) {
        int hour = time.getHour();
        int minute = time.getMinute();
        
        if (minute == 0) {
            return String.format("Сейчас %d часов", hour);
        } else if (minute < 10) {
            return String.format("Сейчас %d часов ноль %d минут", hour, minute);
        } else {
            return String.format("Сейчас %d часов %d минут", hour, minute);
        }
    }
    
    private void speakWithSystemFallback(String message) {
        try {
            String os = System.getProperty("os.name").toLowerCase(java.util.Locale.ROOT);
            
            if (os.contains("win")) {
                ProcessBuilder pb = new ProcessBuilder(
                    "powershell.exe",
                    "-Command",
                    String.format("Add-Type -AssemblyName System.Speech; $speech = New-Object System.Speech.Synthesis.SpeechSynthesizer; $speech.Speak('%s')", message)
                );
                pb.start();
            } else if (os.contains("mac")) {
                ProcessBuilder pb = new ProcessBuilder("say", message);
                pb.start();
            } else if (os.contains("nix") || os.contains("nux")) {
                ProcessBuilder pb = new ProcessBuilder("espeak", message);
                pb.start();
            }
        } catch (Exception e) {
            log.error("Failed to speak time with system fallback", e);
        }
    }
}