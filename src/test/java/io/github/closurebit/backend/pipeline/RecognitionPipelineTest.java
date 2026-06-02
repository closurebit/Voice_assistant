package io.github.closurebit.backend.pipeline;

import io.github.closurebit.backend.audio.AudioCapture;
import io.github.closurebit.backend.commands.CommandRouter;
import io.github.closurebit.backend.intent.Intent;
import io.github.closurebit.backend.intent.IntentMatch;
import io.github.closurebit.backend.intent.IntentMatcher;
import io.github.closurebit.backend.stt.RecognitionResult;
import io.github.closurebit.backend.stt.SpeechRecognizer;
import io.github.closurebit.backend.stt.WakeWordRecognizer;
import io.github.closurebit.frontend.ConsoleTranscriptPrinter;
import javafx.application.Platform;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.sound.sampled.AudioFormat;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class RecognitionPipelineTest {

    @BeforeAll
    static void initJavaFx() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException ignored) {
            latch.countDown();
        }

        latch.await(5, TimeUnit.SECONDS);
    }

    @Mock private AudioCapture audioCapture;
    @Mock private WakeWordRecognizer wakeWordRecognizer;
    @Mock private SpeechRecognizer commandRecognizer;
    @Mock private ConsoleTranscriptPrinter printer;
    @Mock private IntentMatcher intentMatcher;
    @Mock private CommandRouter commandRouter;

    private RecognitionPipeline pipeline;

    private final byte[] dummyBuffer = new byte[1024];

    private final AudioFormat mockFormat =
            new AudioFormat(16000f, 16, 1, true, false);

    @BeforeEach
    void setUp() {
        lenient().when(audioCapture.getAudioFormat()).thenReturn(mockFormat);

        lenient().when(audioCapture.read(any())).thenAnswer(invocation -> {
            byte[] buf = invocation.getArgument(0);
            System.arraycopy(dummyBuffer, 0, buf, 0, dummyBuffer.length);
            return dummyBuffer.length;
        });

        pipeline = new RecognitionPipeline(
                audioCapture,
                wakeWordRecognizer,
                commandRecognizer,
                printer,
                intentMatcher,
                commandRouter,
                1000,
                1024
        );
    }

    @AfterEach
    void tearDown() {
        pipeline.stop();
    }

    @Test
    void shouldSwitchToListeningAfterWakeWord() throws Exception {

        when(wakeWordRecognizer.accept(any(), anyInt()))
                .thenReturn(true);

        Thread thread = new Thread(pipeline::run);
        thread.start();

        Thread.sleep(300);

        pipeline.stop();
        thread.join(1000);

        verify(wakeWordRecognizer, atLeastOnce())
                .accept(any(), anyInt());

        verify(commandRecognizer, atLeastOnce())
                .reset();
    }

    @Test
    void shouldExecuteCommandOnFinalResult() throws Exception {

        when(wakeWordRecognizer.accept(any(), anyInt()))
                .thenReturn(true);

        RecognitionResult partial =
                RecognitionResult.of(false, "test");

        RecognitionResult finalResult =
                RecognitionResult.of(true, "test command");

        when(commandRecognizer.accept(any(), anyInt()))
                .thenReturn(partial, finalResult);

        IntentMatch match = new IntentMatch(
                new Intent(
                        "1",
                        "test",
                        List.of(),
                        "test_action"
                ),
                0.9,
                "test command"
        );

        when(intentMatcher.match("test command"))
                .thenReturn(match);

        Thread thread = new Thread(pipeline::run);
        thread.start();

        Thread.sleep(500);

        pipeline.stop();
        thread.join(1000);

        verify(commandRouter, atLeastOnce())
                .execute(match);
    }

    @Test
    void shouldSwitchToTrackNameStateOnPlayMusicIntent() throws Exception {

        when(wakeWordRecognizer.accept(any(), anyInt()))
                .thenReturn(true);

        RecognitionResult partial =
                RecognitionResult.of(false, "play");

        RecognitionResult finalResult =
                RecognitionResult.of(true, "включи музыку");

        when(commandRecognizer.accept(any(), anyInt()))
                .thenReturn(partial, finalResult);

        IntentMatch match = new IntentMatch(
                new Intent(
                        "2",
                        "music",
                        List.of("включи музыку"),
                        "play_music"
                ),
                0.95,
                "включи музыку"
        );

        when(intentMatcher.match("включи музыку"))
                .thenReturn(match);

        Thread thread = new Thread(pipeline::run);
        thread.start();

        Thread.sleep(500);

        pipeline.stop();
        thread.join(1000);

        verify(commandRecognizer, atLeastOnce())
                .reset();
    }
}