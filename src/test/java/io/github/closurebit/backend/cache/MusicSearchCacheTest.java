package io.github.closurebit.backend.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;


class MusicSearchCacheTest {

    @BeforeEach
    void setUp() {
        MusicSearchCache.clear();
    }

    @Test
    void shouldReturnNullForNonExistentKey() {
        assertThat(MusicSearchCache.get("nonexistent")).isNull();
    }

    @Test
    void shouldCacheAndRetrieveValue() {
        MusicSearchCache.init(10);
        MusicSearchCache.put("Билли Айлиш", "/music/bad guy.mp3");

        assertThat(MusicSearchCache.get("Билли Айлиш")).isEqualTo("/music/bad guy.mp3");
        assertThat(MusicSearchCache.get("билли айлиш")).isEqualTo("/music/bad guy.mp3");
    }

    @Test
    void shouldRespectTTL() throws InterruptedException {
        MusicSearchCache.init(1);

        MusicSearchCache.put("test", "/music/test.mp3");
        assertThat(MusicSearchCache.get("test")).isNotNull();

        Thread.sleep(70_000);
        assertThat(MusicSearchCache.get("test")).isNull();
    }

    @Test
    void shouldClearCache() {
        MusicSearchCache.init(10);
        MusicSearchCache.put("song1", "path1");
        MusicSearchCache.put("song2", "path2");

        assertThat(MusicSearchCache.size()).isEqualTo(2);

        MusicSearchCache.clear();
        assertThat(MusicSearchCache.size()).isZero();
    }
}