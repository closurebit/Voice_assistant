package io.github.closurebit.backend.stt;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;


class RecognitionResultTest {

    @Test
    void shouldCreateFinalResult() {
        RecognitionResult result = RecognitionResult.of(true, "hello world");
        assertThat(result.isFinalResult()).isTrue();
        assertThat(result.getText()).isEqualTo("hello world");
    }

    @Test
    void shouldCreatePartialResult() {
        RecognitionResult result = RecognitionResult.of(false, "hello");
        assertThat(result.isFinalResult()).isFalse();
        assertThat(result.getText()).isEqualTo("hello");
    }
}