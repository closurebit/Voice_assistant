package io.github.closurebit.backend.intent;

import io.github.closurebit.backend.embedding.EmbeddingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class IntentMatcherTest {

    @Mock
    private EmbeddingService embeddingService;

    private IntentMatcher matcher;

    @BeforeEach
    void setUp() {

        List<Intent> intents = List.of(
                new Intent(
                        "1",
                        "lock",
                        List.of("заблокируй экран"),
                        "lock_screen"
                ),
                new Intent(
                        "2",
                        "music",
                        List.of("включи музыку"),
                        "play_music"
                )
        );

        when(embeddingService.embedPassage("заблокируй экран"))
                .thenReturn(new double[]{1.0, 0.0, 0.0});

        when(embeddingService.embedPassage("включи музыку"))
                .thenReturn(new double[]{0.0, 1.0, 0.0});

        matcher = new IntentMatcher(
                embeddingService,
                intents,
                0.75,
                0.15
        );
    }

    @Test
    void shouldMatchIntent() {

        when(embeddingService.embedQuery("заблокируй экран сейчас же"))
                .thenReturn(new double[]{1.0, 0.0, 0.0});

        IntentMatch match =
                matcher.match("заблокируй экран сейчас же");

        assertThat(match).isNotNull();
        assertThat(match.intent().action())
                .isEqualTo("lock_screen");
        assertThat(match.score())
                .isGreaterThan(0.9);
    }

    @Test
    void shouldReturnNullIfScoreTooLow() {

        when(embeddingService.embedQuery("какая сейчас погода"))
                .thenReturn(new double[]{0.0, 0.0, 1.0});

        IntentMatch match =
                matcher.match("какая сейчас погода");

        assertThat(match).isNull();
    }
}