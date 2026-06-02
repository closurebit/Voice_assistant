package io.github.closurebit.backend.pipeline;

import java.io.ByteArrayInputStream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.github.closurebit.backend.audio.AudioCapture;
import io.github.closurebit.backend.commands.CommandRouter;
import io.github.closurebit.backend.intent.IntentMatch;
import io.github.closurebit.backend.intent.IntentMatcher;
import io.github.closurebit.backend.stt.RecognitionResult;
import io.github.closurebit.backend.stt.SpeechRecognizer;
import io.github.closurebit.backend.stt.WakeWordRecognizer;
import io.github.closurebit.frontend.ConsoleTranscriptPrinter;
import io.github.closurebit.frontend.javafx.AssistantFxApp;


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

    private volatile boolean stopped = false;

    private volatile boolean running = true;
    private AssistantState state = AssistantState.WAITING_WAKE_WORD;
    private long commandModeStartedAt = 0L;

    private static final AudioFormat VOSK_FORMAT = new AudioFormat(
        16000.0f, 16, 1, true, false
    );

    private IntentMatch pendingMusicIntent = null;
    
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

    private byte[] resampleIfNeeded(byte[] input, AudioFormat sourceFormat) {
        if (Math.abs(sourceFormat.getSampleRate() - VOSK_FORMAT.getSampleRate()) < 0.01) {
            return input;
        }

        log.debug("Resampling started {} -> {}", sourceFormat.getSampleRate(),
                  VOSK_FORMAT.getSampleRate());

        try {
            ByteArrayInputStream bais = new ByteArrayInputStream(input);
            AudioInputStream sourceStream = new AudioInputStream(bais, sourceFormat,
                input.length / sourceFormat.getFrameSize()
            );

            AudioInputStream resampledStream = AudioSystem.getAudioInputStream(VOSK_FORMAT, sourceStream);

            byte[] resampledData = resampledStream.readAllBytes();

            log.trace("Resampling is completed. It was {} bytes, it became {} bytes",
                      input.length, resampledData.length
            );
            
            return resampledData;
        } catch (Exception e) {
            log.error("Error when resampling audio: {}", e.getMessage(), e);
            return input;
        }
    }

    public void run() {
        audioCapture.start();
        AudioFormat sourceFormat = audioCapture.getAudioFormat();
        log.info("The actual audio stream format: {}", sourceFormat);
        log.info("Target format for Vosk: {}", VOSK_FORMAT);

        byte[] buffer = new byte[bufferSize];

        while(running) {
            int len = audioCapture.read(buffer);
            if (len <= 0)
                continue;

            // resampling
            byte[] dataToProcess;
            int dataLen;
            if (Math.abs(sourceFormat.getSampleRate() - VOSK_FORMAT.getSampleRate())
                > 0.01)
            {
                byte[] actualData = new byte[len];
                System.arraycopy(buffer, 0, actualData, 0, len);
                dataToProcess = resampleIfNeeded(actualData, sourceFormat);  
                dataLen = dataToProcess.length;  
            } else {
                dataToProcess = buffer;
                dataLen = len;
            }

            if (state == AssistantState.WAITING_WAKE_WORD) {
                if (wakeWordRecognizer.accept(dataToProcess, dataLen)) {
                    AssistantFxApp.notifyWakeWord();

                    printer.printWakeWordDetected();
                    wakeWordRecognizer.reset();
                    commandRecognizer.reset();
                    state = AssistantState.LISTENING_COMMAND;
                    commandModeStartedAt = System.currentTimeMillis();
                    log.info("Switched state to LISTENING_COMMAND");

                    if (commandRouter != null && commandRouter.getTtsAdapter() != null)
                        commandRouter.getTtsAdapter().speakWakeWordConfirmed();
                }
                continue;
            }

            else if (state == AssistantState.LISTENING_COMMAND) {
                RecognitionResult result = commandRecognizer.accept(dataToProcess, dataLen);

                if (!result.getText().isBlank())
                    printer.printPartial(result.getText());

                if (result.isFinalResult()) {
                    printer.printFinal(result.getText());

                    IntentMatch match = intentMatcher.match(result.getText());

                    if (match != null && "play_music".equals(match.intent().action())) {
                        pendingMusicIntent = match;
                        state = AssistantState.WAITING_TRACK_NAME;
                        commandModeStartedAt = System.currentTimeMillis();
                        printer.printMusicPrompt();

                        if (commandRouter.getTtsAdapter() != null) 
                            commandRouter.getTtsAdapter().speakMusicPrompt();

                        log.info("Switched to WAITING_TRACK_NAME state");
                        commandRecognizer.reset();
                        continue;
                    }

                    AssistantFxApp.notifyThinking();

                    commandRouter.execute(match);

                    AssistantFxApp.notifySpeaking();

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

            else if (state == AssistantState.WAITING_TRACK_NAME) {
                RecognitionResult result = commandRecognizer.accept(dataToProcess, dataLen);

                if (!result.getText().isBlank())
                    printer.printPartial("[track] " + result.getText());

                if (result.isFinalResult()) {
                    String trackName = result.getText();
                    printer.printTrackName(trackName);

                    commandRouter.loadTrackNameForPlayMusic(trackName);

                    if (pendingMusicIntent != null) {
                        log.info("Executing play_music command with track: {}", trackName);
                        commandRouter.execute(pendingMusicIntent);
                        pendingMusicIntent = null;
                    } else {
                        log.warn("No pending music intent found, but track name was captured");
                    }

                    commandRecognizer.reset();
                    state = AssistantState.WAITING_WAKE_WORD;
                    log.info("Track played, back to WAITING_WAKE_WORD");
                    continue;
                }
                if (System.currentTimeMillis() - commandModeStartedAt > commandModeTimeoutMs) {
                    commandRecognizer.reset();
                    state = AssistantState.WAITING_WAKE_WORD;
                    log.info("Track name timeout");
                }
            }
        }
    }

    public void stop() {
        try {
            if (stopped) return;
            stopped = true;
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