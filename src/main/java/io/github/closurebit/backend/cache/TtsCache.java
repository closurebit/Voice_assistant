package io.github.closurebit.backend.cache;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class TtsCache {
    private static final Logger log = LoggerFactory.getLogger(TtsCache.class);

    private final Map<String, byte[]> cache;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public TtsCache(int maxSize) {
        this.cache = new TtsCacheMap(maxSize);
    }

    public byte[] get(String text) {
        if (text == null || text.isBlank())
            return new byte[0];

        lock.readLock().lock();
        try {
            String key = normalizeKey(text);
            byte[] audio = cache.get(key);
            if (audio != null)
                log.debug("TTS cache HIT: {}", key);
            return audio != null ? audio : new byte[0];
        } finally {
            lock.readLock().unlock();
        }
    }

    public void put(String text, byte[] audioData) {
        if (text == null || text.isBlank() || audioData == null)
            return;

        lock.writeLock().lock();
        try {
            String key = normalizeKey(text);
            cache.put(key, audioData);
            log.debug("TTS cache PUT: {}, size={}", key, cache.size());
        } finally {
            lock.writeLock().unlock();
        }
    }

    public boolean contains(String text) {
        if (text == null || text.isBlank())
            return false;

        lock.readLock().lock();
        try {
            return cache.containsKey(normalizeKey(text));
        } finally {
            lock.readLock().unlock();
        }
    }

    public void clear() {
        lock.writeLock().lock();
        try {
            cache.clear();
            log.info("TTS cache cleared");
        } finally {
            lock.writeLock().unlock();
        }
    }

    public int size() {
        lock.readLock().lock();
        try {
            return cache.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    private String normalizeKey(String text) {
        return text.trim()
                   .toLowerCase(Locale.ROOT)
                   .replaceAll("\\s+", " ")
                   .replaceAll("[^а-яa-z0-9\\s]", "");
    }

    private static class TtsCacheMap extends LinkedHashMap<String, byte[]> {
        private static final long serialVersionUID = 1L;
        
        private final int maxSize;
        
        TtsCacheMap(int maxSize) {
            super(maxSize, 0.75f, true);
            this.maxSize = maxSize;
        }
        
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, byte[]> eldest) {
            boolean shouldRemove = this.size() > maxSize;  // явный this
            if (shouldRemove)
                log.debug("Cache evicted: {}", eldest.getKey());
            return shouldRemove;
        }
    }
}