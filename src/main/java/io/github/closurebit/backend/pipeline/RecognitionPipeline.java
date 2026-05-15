package io.github.closurebit.backend.pipeline;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.github.closurebit.backend.audio.AudioCapture;
import io.github.closurebit.backend.intent.CommandRouter;
import io.github.closurebit.backend.intent.IntentMatch;
import io.github.closurebit.backend.intent.IntentMatcher;
import io.github.closurebit.backend.stt.RecognitionResult;
import io.github.closurebit.backend.stt.SpeechRecognizer;
import io.github.closurebit.backend.stt.WakeWordRecognizer;
import io.github.closurebit.frontend.ConsoleTranscriptPrinter;


public class RecognitionPipeline {
    private static final Logger log = LoggerFactory.getLogger(RecognitionPipeline.class);

    private final AudioCapture audioCapture;
    private final WakeWordRecognizer wakeWordRecognizer;
    private final SpeechRecognizer commandRecognizer;
    private final ConsoleTranscriptPrinter printer;
    private final IntentMatcher intentMatcher;
    private final CommandRouter commandRouter;
    private final long commandModeTimeoutMs;
    private final int bufferSize;

    private volatile boolean running = true;
    private AssistantState state = AssistantState.WAITING_WAKE_WORD;
    private long commandModeStartedAt = 0L;
    

    public RecognitionPipeline(AudioCapture audioCapture,
                               WakeWordRecognizer wakeWordRecognizer,
                               SpeechRecognizer commandRecognizer,
                               ConsoleTranscriptPrinter printer,
                               IntentMatcher intentMatcher,
                               CommandRouter commandRouter,
                               long commandModeTimeoutMs,
                               int bufferSize
    ) {
        this.audioCapture = audioCapture;
        this.wakeWordRecognizer = wakeWordRecognizer;
        this.commandRecognizer = commandRecognizer;
        this.printer = printer;
        this.intentMatcher = intentMatcher;
        this.commandRouter = commandRouter;
        this.commandModeTimeoutMs = commandModeTimeoutMs;
        this.bufferSize = bufferSize;
    }

    public void run() {
        audioCapture.start();
        byte[] buffer = new byte[bufferSize];

        while(running) {
            int len = audioCapture.read(buffer);
            if (len <= 0)
                continue;

            if (state == AssistantState.WAITING_WAKE_WORD) {
                if (wakeWordRecognizer.accept(buffer, len)) {
                    printer.printWakeWordDetected();
                    wakeWordRecognizer.reset();
                    commandRecognizer.reset();
                    state = AssistantState.LISTENING_COMMAND;
                    commandModeStartedAt = System.currentTimeMillis();
                    log.info("Switched state to LISTENING_COMMAND");
                }
                continue;
            }

            if (state == AssistantState.LISTENING_COMMAND) {
                RecognitionResult result = commandRecognizer.accept(buffer, len);

                if (!result.getText().isBlank())
                    printer.printPartial(result.getText());

                if (result.isFinalResult()) {
                    printer.printFinal(result.getText());

                    IntentMatch match = intentMatcher.match(result.getText());
                    commandRouter.execute(match);

                    commandRecognizer.reset();
                    state = AssistantState.WAITING_WAKE_WORD;
                    log.info("Command recognizer, switched back to WAITING_WAKE_WORD");
                    continue;
                }

                if (System.currentTimeMillis() - commandModeStartedAt > commandModeTimeoutMs) {
                    commandRecognizer.reset();
                    state = AssistantState.WAITING_WAKE_WORD;
                    log.info("Command timeout, switched back to WAITING_WAKE_WORD");
                }
            }
        }
    }

    public void stop() {
        try {
            running = false;
            audioCapture.stop();
            audioCapture.close();
            wakeWordRecognizer.close();
            commandRecognizer.close();
            log.info("Recognition pipeline stopped");
        } catch (Exception e) {
            log.error("Recognition pipeline not stopped", e);
        }
    }
}