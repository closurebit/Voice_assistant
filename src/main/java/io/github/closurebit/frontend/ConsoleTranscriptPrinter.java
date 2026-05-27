package io.github.closurebit.frontend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class ConsoleTranscriptPrinter {
    private static final Logger log = LoggerFactory.getLogger(ConsoleTranscriptPrinter.class);
    
    public void printWakeWordDetected() {
        log.info("🎤 Wake word detected. Listening for command...");
        System.out.println("\n🎤 [WAKE WORD] Слушаю команду...");
    }
    
    public void printPartial(String text) {
        if (!text.isEmpty()) {
            System.out.print("\r📝 " + text);
        }
    }
    
    public void printFinal(String text) {
        System.out.println("\n✅ [COMMAND] " + text);
    }
    
    public void printMusicPrompt() {
        log.info("🎵 Asking for track name...");
        System.out.println("\n🎵 Какую песню хотите включить?");
        System.out.print("🎤 Слушаю: ");
    }
    
    public void printTrackName(String trackName) {
        System.out.println("\n🎵 [TRACK] Ищу: " + trackName);
        log.info("Track name recognized: {}", trackName);
    }
}