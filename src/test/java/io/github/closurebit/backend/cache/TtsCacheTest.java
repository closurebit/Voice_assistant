package io.github.closurebit.backend.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;


class TtsCacheTest {

    private TtsCache cache;

    @BeforeEach
    void setUp() {
        cache = new TtsCache(10);
    }

    @Test
    void shouldStoreAndRetrieveAudio() {
        byte[] audio = {1, 2, 3, 4, 5, 6};
        cache.put("Привет мир", audio);

        assertThat(cache.get("Привет мир")).isEqualTo(audio);
        assertThat(cache.contains("Привет мир")).isTrue();
    }

    @Test
    void shouldNormalizeTextKey() {
        cache.put("  Привет,   как   дела?!  ", new byte[]{10, 20, 30});

        assertThat(cache.contains("привет как дела")).isTrue();
    }

    @Test
    void shouldRespectMaxSizeAndEvict() {
        cache = new TtsCache(3);

        for (int i = 0; i < 5; i++) {
            cache.put("text" + i, new byte[]{(byte) i});
        }

        assertThat(cache.size()).isEqualTo(3);
    }
}