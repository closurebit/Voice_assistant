package io.github.closurebit.backend.commands;

import io.github.closurebit.backend.cache.MusicSearchCache;
import io.github.closurebit.backend.embedding.EmbeddingService;
import io.github.closurebit.backend.tts.AssistantTtsAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class PlayMusicCommandTest {

    @Mock
    private EmbeddingService embeddingService;
    @Mock
    private AssistantTtsAdapter ttsAdapter;

    @BeforeEach
    void setUp() {
        MusicSearchCache.clear();
        MusicSearchCache.init(30);
    }

    @Test
    void shouldUseCacheIfAvailable() {
        String trackName = "Mayday";
        String cachedPath = "D:/MY_TRACKS/Mayday.mp3";

        new File(cachedPath).getParentFile().mkdirs();

        MusicSearchCache.put(trackName, cachedPath);

        PlayMusicCommand command = new PlayMusicCommand(
            trackName, "D:/MY_TRACKS", embeddingService, 0.75, ttsAdapter
        );

        command.execute();

        verify(ttsAdapter, never()).speakTrackPlaying(anyString());
        verify(ttsAdapter, never()).speakTrackNotFound(anyString());
    }

    @Test
    void shouldSearchWithEmbeddingIfNoCache() {
        String trackName = "Together";

        when(embeddingService.embedQuery(anyString())).thenReturn(new double[]{0.9, 0.8, 0.7});
        when(embeddingService.embedPassage(anyString())).thenReturn(new double[]{0.91, 0.81, 0.71});

        PlayMusicCommand command = new PlayMusicCommand(
            trackName, "D:/MY_TRACKS", embeddingService, 0.6, ttsAdapter
        );

        command.execute();

        verify(ttsAdapter, atLeastOnce()).speakTrackPlaying(anyString());
    }
}