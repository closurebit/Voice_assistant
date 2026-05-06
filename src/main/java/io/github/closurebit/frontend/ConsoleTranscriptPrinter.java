package io.github.closurebit.frontend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConsoleTranscriptPrinter {
    private static final Logger log = LoggerFactory.getLogger(ConsoleTranscriptPrinter.class);

    public void printPartial(String text) {
        if (text != null && !text.isBlank())
            log.info("partial: {}", text);
    }

    public void printFinal(String text) {
        if (text != null && !text.isBlank())
            log.info("final: {}", text);
    }

    public void printWakeWordDetected() {
        log.info("WAKE WORD DETECTED");
    }
}