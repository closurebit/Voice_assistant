package io.github.closurebit.backend.tts;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.github.closurebit.backend.cache.TtsCache;
import io.github.givimad.piperjni.PiperJNI;
import io.github.givimad.piperjni.PiperVoice;
import io.github.givimad.piperjni.PiperJNI.NotInitialized;


public final class PiperJniTtsService implements TextToSpeech {
    private static final Logger log = LoggerFactory.getLogger(PiperJniTtsService.class);

    private final TtsCache cache;
    private final PiperJNI piper;
    private PiperVoice voice;
    private final Path modelPath;
    private final Path configPath;  
    private SourceDataLine audioLine;
    private final AtomicBoolean speaking = new AtomicBoolean(false);
    private CompletableFuture<Void> currentSpeech;

    private static final AudioFormat PIPER_FORMAT = new AudioFormat(
            22050.0f, 16, 1, true, false
    );

    private static final int CACHE_MAX_SIZE = 100;

    public PiperJniTtsService(String modelOnnxPath, String modelConfigPath) {
        try {
            this.modelPath = modelOnnxPath != null ? Paths.get(modelOnnxPath) : null;
            this.configPath = modelConfigPath != null ? Paths.get(modelConfigPath) : null;
            this.cache = new TtsCache(CACHE_MAX_SIZE);
            this.piper = new PiperJNI();

            piper.initialize(true, true);

            initAudioLine();
            loadVoice();

            log.info("Piper TTS service initialized with model: {}", 
                     modelPath != null ? modelPath.getFileName() : "unknown");
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize Piper TTS service", e);
        }
    }

    private void initAudioLine() {
        try {
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, PIPER_FORMAT);

            if (!AudioSystem.isLineSupported(info))
                throw new IllegalStateException("Audio format not supported: " + PIPER_FORMAT);

            audioLine = (SourceDataLine) AudioSystem.getLine(info);
            audioLine.open(PIPER_FORMAT);
            audioLine.start();
            log.debug("Audio line initialized for Piper");
        } catch (LineUnavailableException e) {
            throw new IllegalStateException("Cannot open audio line", e);
        }
    }

    private void loadVoice() {
        try {
            if (modelPath == null || !Files.exists(modelPath))
                throw new IllegalArgumentException("Model file not found: " + modelPath);

            Path configFilePath = configPath;
            if (configFilePath == null) {
                String onnxPath = modelPath.toString();
                configFilePath = Paths.get(onnxPath.replace(".onnx", ".onnx.json"));
            }

            if (!Files.exists(configFilePath))
                throw new IllegalArgumentException("Config file not found: " + configFilePath);

            log.info("Loading voice model: {}", modelPath);
            log.info("Using config: {}", configFilePath);

            // Загружаем голос (без PiperConfig)
            voice = piper.loadVoice(modelPath, configFilePath, 0, false);

            int sampleRate = voice.getSampleRate();
            log.info("Voice loaded successfully. Sample rate: {} Hz", sampleRate);
        } catch (NotInitialized | IOException  e) {
            throw new IllegalStateException("Failed to load Piper voice model", e);
        }
    }

    @Override
    public void speak(String text) {
        if (text == null || text.isBlank()) return;

        if (currentSpeech != null && !currentSpeech.isDone())
            currentSpeech.join();

        speaking.set(true);
        currentSpeech = CompletableFuture.runAsync(() -> {
            try {
                doSpeak(text);
            } catch (Exception e) {
                log.error("TTS failed", e);
            } finally {
                speaking.set(false);
            }
        });

        currentSpeech.join();
    }

    @Override
    public void speakAsync(String text) {
        if (text == null || text.isBlank()) return;

        if (speaking.get()) stop();

        speaking.set(true);
        currentSpeech = CompletableFuture.runAsync(() -> {
            try {
                doSpeak(text);
            } catch (Exception e) {
                log.error("Async TTS failed", e);
            } finally {
                speaking.set(false);
            }
        });
    }

    private void doSpeak(String text) throws IOException, NotInitialized {
        String cleanText = cleanText(text);
        log.info("🔊 TTS: {}", cleanText);

        byte[] cachedAudio = cache.get(cleanText);
        if (cachedAudio.length > 0) {
            playAudio(cachedAudio);
            return;
        }

        long start = System.currentTimeMillis();
        
        List<Short> allSamples = new ArrayList<>();

        PiperJNI.AudioCallback callback = new PiperJNI.AudioCallback() {
            @Override
            public void onAudio(short[] samples) {
                if (samples != null) {
                    for (short s : samples) {
                        allSamples.add(s);
                    }
                }
            }
        };

        piper.textToAudio(voice, cleanText, callback);

        if (allSamples.isEmpty()) {
            log.warn("Piper returned no audio samples");
            return;
        }

        byte[] audioBytes = shortsToBytes(allSamples);
        cache.put(cleanText, audioBytes);
        playAudio(audioBytes);

        log.debug("Synthesis completed in {} ms", System.currentTimeMillis() - start);
    }

    private void playAudio(byte[] audioData) {
        if (audioData == null || audioData.length == 0) {
            log.warn("No audio data to play");
            return;
        }

        try {
            if (audioLine == null || !audioLine.isOpen()) {
                initAudioLine();
            }

            audioLine.drain();
            audioLine.start();

            int written = audioLine.write(audioData, 0, audioData.length);
            audioLine.drain();

            log.debug("Played {} bytes of audio", written);
        } catch (Exception e) {
            log.error("Failed to play audio", e);
        }
    }

    private byte[] shortsToBytes(List<Short> shorts) {
        byte[] bytes = new byte[shorts.size() * 2];
        for (int i = 0; i < shorts.size(); i++) {
            short s = shorts.get(i);
            bytes[i * 2]     = (byte) (s & 0xFF);
            bytes[i * 2 + 1] = (byte) ((s >> 8) & 0xFF);
        }
        return bytes;
    }

    private String cleanText(String text) {
        return text
                .replaceAll("\\*\\*|\\*|__|_", "")
                .replaceAll("[\\p{So}]", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    @Override
    public boolean isSpeaking() {
        return speaking.get() && audioLine != null && audioLine.isActive();
    }

    @Override
    public void stop() {
        if (audioLine != null && audioLine.isOpen()) {
            audioLine.stop();
            audioLine.flush();
            audioLine.start();
        }
        speaking.set(false);
    }

    @Override
    public void setSpeed(float speed) {
        log.warn("Speed adjustment is not supported in this piper-jni version");
    }

    @Override
    public List<VoiceInfo> getAvailableVoices() {
        return List.of(new VoiceInfo("default", "ru", "female", 22050, 0.9f));
    }

    public void clearCache() {
        cache.clear();
    }

    public int cacheSize() {
        return cache.size();
    }

    @Override
    public void close() {
        try {
            stop();

            if (voice != null) {
                voice.close();
                voice = null;
            }

            if (audioLine != null && audioLine.isOpen()) {
                audioLine.close();
            }

            piper.terminate();

            log.info("Piper TTS service closed");
        } catch (Exception e) {
            log.error("Error while closing Piper TTS service", e);
        }
    }
}