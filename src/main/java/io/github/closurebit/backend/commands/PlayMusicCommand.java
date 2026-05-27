package io.github.closurebit.backend.commands;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.github.closurebit.backend.cache.MusicSearchCache;
import io.github.closurebit.backend.embedding.EmbeddingService;
import io.github.closurebit.backend.embedding.VectorMath;
import io.github.closurebit.backend.tts.AssistantTtsAdapter;


public class PlayMusicCommand implements Command {
    private static final Logger log = LoggerFactory.getLogger(PlayMusicCommand.class);

    private final double SIMILARITY_THRESHOLD;

    private final String trackName;
    private final String musicFolderPath;
    private final EmbeddingService embeddingService;
    private final AssistantTtsAdapter ttsAdapter;

    public PlayMusicCommand(String trackName,
                            String musicFolderPath, 
                            EmbeddingService embeddingService,
                            double similarityThreshold,
                            AssistantTtsAdapter ttsAdapter) {
        this.trackName = trackName != null ? trackName.trim() : "";
        this.musicFolderPath = musicFolderPath;
        this.embeddingService = embeddingService;
        this.SIMILARITY_THRESHOLD = similarityThreshold;
        this.ttsAdapter = ttsAdapter;
    }

    @Override
    public void execute() {
        if (trackName.isEmpty()) {
            log.warn("Empty track name");
            return;
        }

        try {
            String searchQuery = trackName;

            String cachedPath = MusicSearchCache.get(searchQuery);
            if (cachedPath != null) {
                File cachedFile = new File(cachedPath);
                if (cachedFile.exists()) {
                    log.info("Cache hit for: '{}'", searchQuery);
                    playTrack(cachedPath);
                    return;
                }
            }

            log.info("Searching for: '{}' in music library", searchQuery);

            List<MusicFile> musicLibrary = loadMusicLibrary();

            if (musicLibrary.isEmpty()) {
                log.warn("No music files found in: {}", musicFolderPath);
                return;
            }

            MusicFile bestMatch = findBestMatchByEmbedding(searchQuery, musicLibrary);

            if (bestMatch != null) {
                log.info("Best match found: '{}' (similarity: {})",
                         bestMatch.file.getName(),
                         String.format("%.3f", bestMatch.similarity)
                );

                MusicSearchCache.put(trackName, bestMatch.file.getAbsolutePath());
                playTrack(bestMatch.file.getAbsolutePath());
                if (ttsAdapter != null) 
                    ttsAdapter.speakTrackPlaying(bestMatch.file.getName());

                return;
            }

            if (ttsAdapter != null)
                ttsAdapter.speakTrackNotFound(trackName);
            
            log.warn("No suitable track found for: {}", trackName);
        } catch (Exception e) {
            log.error("Critical error in PlayMusicCommand", e);
        }
    }

    private List<MusicFile> loadMusicLibrary() {
        List<MusicFile> library = new ArrayList<>();
        File musicFolder = new File(musicFolderPath);

        if (!musicFolder.exists() || !musicFolder.isDirectory()) {
            log.error("Music folder not found: {}", musicFolderPath);
            return library;
        }

        String[] extensions = {".mp3", ".wav", ".flac", ".m4a", ".ogg", ".wma"};

        File[] files = musicFolder.listFiles();
        if (files == null) return library;

        for (File file : files) {
            if (file.isFile()) {
                String name = file.getName().toLowerCase(Locale.ROOT);
                for (String ext : extensions) {
                    if (name.endsWith(ext)) {
                        String trackTitle = file.getName().replaceFirst("[.][^.]+$", "");
                        library.add(new MusicFile(file, trackTitle));
                        log.debug("Found music: {}", trackTitle);
                        break;
                    }
                }
            }
        }

        log.info("Loaded {} music files from: {}", library.size(), musicFolderPath);
        return library;
    }

    private MusicFile findBestMatchByEmbedding(String query, List<MusicFile> library) {
        if (embeddingService == null || library.isEmpty()) return null;

        try {
            double[] queryEmbedding = embeddingService.embedQuery(query);

            MusicFile bestMatch = null;
            double bestSimilarity = 0.0;

            for (MusicFile music : library) {
                double[] trackEmbedding = embeddingService.embedPassage(music.title);

                double similarity = VectorMath.cosineSimilarity(queryEmbedding, trackEmbedding);
                music.similarity = similarity;

                log.debug("'{}' vs '{}' -> similarity: {}", query, music.title, 
                          String.format("%.3f", similarity));

                if (similarity > bestSimilarity) {
                    bestSimilarity = similarity;
                    bestMatch = music;
                }
            }

            if (bestMatch != null && bestSimilarity >= SIMILARITY_THRESHOLD) {
                log.info("Found match with similarity {} >= threshold {}", 
                         String.format("%.3f", bestSimilarity), SIMILARITY_THRESHOLD);   
                return bestMatch;
            } else if (bestMatch != null) {
                log.info("Best similarity {} is below threshold {}", 
                         String.format("%.3f", bestSimilarity), SIMILARITY_THRESHOLD);
            }
            return null;
        } catch (Exception e) {
            log.error("Embedding search failed", e);
            return null;
        }
    }

    private void playTrack(String filePath) {
        File track = new File(filePath);

        if (!track.exists()) {
            log.error("Track file not found: {}", filePath);
            return;
        }

        log.info("Playing: {}", track.getName());

        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);

        try {
            ProcessBuilder pb;

            if (os.contains("win"))
                pb = new ProcessBuilder("cmd", "/c", "start", "\"\"", filePath);
            else if (os.contains("mac"))
                pb = new ProcessBuilder("open", filePath);
            else
                pb = new ProcessBuilder("xdg-open", filePath);

            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode == 0)
                log.info("Track started successfully: {}", track.getName());
            else
                log.warn("Failed to start track, exit code: {}", exitCode);

        } catch (IOException | InterruptedException e) {
            log.error("Failed to play track: {}", filePath, e);
        }
    }

    private static class MusicFile {
        final File file;
        final String title;
        double similarity;

        MusicFile(File file, String title) {
            this.file = file;
            this.title = title;
            this.similarity = 0.0;
        }
    }
}