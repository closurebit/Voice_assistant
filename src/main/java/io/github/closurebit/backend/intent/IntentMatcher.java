package io.github.closurebit.backend.intent;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.github.closurebit.backend.embedding.EmbeddingService;
import io.github.closurebit.backend.embedding.VectorMath;


public class IntentMatcher {
    private static final Logger log = LoggerFactory.getLogger(IntentMatcher.class);

    private static final double ROUND_FACTOR = 1000.0;
    private final EmbeddingService embeddingService;
    private final List<Entry> entries = new ArrayList<>();
    private final double threshold;
    private final double margin;

    public IntentMatcher(EmbeddingService embeddingService,
                         List<Intent> intents,
                         double threshold,
                         double margin 
    ) 
    {
        this.embeddingService = embeddingService;
        this.threshold = threshold;
        this.margin = margin;

        for (Intent intent : intents) {
            for (String phrase : intent.phrases()) {
                entries.add(new Entry(intent, phrase, embeddingService.embedPassage(phrase)));
            }
        }
    }

    public IntentMatch match(String text) {
        double[] query = embeddingService.embedQuery(text);

        Intent bestIntent = null;
        Intent secondIntent = null;
        String bestPhrase = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        double secondScore = Double.NEGATIVE_INFINITY;

        for (Entry entry : entries) {
            double score = VectorMath.cosineSimilarity(query, entry.embedding());
            if (score > bestScore) {
                secondScore = bestScore;
                bestScore = score;
                secondIntent = bestIntent;
                bestIntent = entry.intent();
                bestPhrase = entry.phrase();
            } else if (score > secondScore) {
                secondScore = score;
                secondIntent = entry.intent();
            }
        }

        double gap = bestScore - secondScore;

        log.info("Intent scores: best={} second={} gap={} threshold={} margin={}",
                round(bestScore), round(secondScore), round(gap), threshold, margin);


        if (bestIntent == null || bestScore < threshold) return null;
        if (secondIntent != null && gap < margin) return null;

        return new IntentMatch(bestIntent, bestScore, bestPhrase);
    }

    private double round(double value) {
        return Math.round(value * ROUND_FACTOR) / ROUND_FACTOR;
    }

    private record Entry (Intent intent, String phrase, double[] embedding) {}
}