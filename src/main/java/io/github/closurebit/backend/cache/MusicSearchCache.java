package io.github.closurebit.backend.cache;

import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class MusicSearchCache {
    private static final Logger log = LoggerFactory.getLogger(MusicSearchCache.class);

    private static final ConcurrentHashMap<String, CacheEntry> CACHE = new ConcurrentHashMap<>();
    private static long CACHE_TTL_MINUTES;

    public static void init(long ttlMinutes) {
        CACHE_TTL_MINUTES = ttlMinutes;
        log.info("Music cache TTL initialized to {} minutes", ttlMinutes);
    }

    public static String get(String query) {
        if (query == null || query.trim().isEmpty()) return null;

        String key = normalizeKey(query);
        CacheEntry entry = CACHE.get(key);

        if (entry == null) return null;

        if (System.currentTimeMillis() - entry.timestamp > TimeUnit.MINUTES.toMillis(CACHE_TTL_MINUTES)) {
            CACHE.remove(key);
            log.debug("Cache entry expired for: {}", query);
            return null;
        }

        log.debug("Cache hit for query: '{}'", query);
        return entry.musicFolderPath;
    }

    public static void put(String query, String musicFolderPath) {
        if (query == null || musicFolderPath == null) return;

        String key = normalizeKey(query);
        CACHE.put(key, new CacheEntry(musicFolderPath, System.currentTimeMillis()));
        log.debug("Cached result for: '{}'", query);
    }

    public static void clear() {
        CACHE.clear();
        log.info("Music search cache cleared");
    }

    public static int size() {
        return CACHE.size();
    }

    private static String normalizeKey(String query) {
        return query.trim().toLowerCase(Locale.ROOT);
    }

    private static class CacheEntry {
        final String musicFolderPath;
        final long timestamp;

        CacheEntry(String musicFolderPath, long timestamp) {
            this.musicFolderPath = musicFolderPath;
            this.timestamp = timestamp;
        }
    }
}