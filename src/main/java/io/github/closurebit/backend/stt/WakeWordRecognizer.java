package io.github.closurebit.backend.stt;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.vosk.Model;
import org.vosk.Recognizer;
import io.github.closurebit.backend.embedding.EmbeddingService;
import io.github.closurebit.backend.embedding.VectorMath;
import java.util.Locale;


public class WakeWordRecognizer implements AutoCloseable {
	private static final Logger log = LoggerFactory.getLogger(WakeWordRecognizer.class);

	private final Model model;
	private final Recognizer recognizer;
	private final String wakeWord;
	private final EmbeddingService embeddingService;
	private final double wakeWordThreshold;
	private final double[] wakeWordEmbedding;

	private WakeWordRecognizer(Model model,
							   Recognizer recognizer, 
							   String wakeWord,
							   EmbeddingService embeddingService,
							   double wakeWordThreshold
	) {
		this.model = model;
		this.recognizer = recognizer;
		this.wakeWord = wakeWord;
		this.embeddingService = embeddingService;
		this.wakeWordEmbedding = embeddingService.embedPassage(wakeWord);
		this.wakeWordThreshold = wakeWordThreshold;
	}

	public static WakeWordRecognizer create(String modelPath,
										    float sampleRate, 
											String wakeWord,
											EmbeddingService embeddingService,
											double wakeWordThreshold
	) {
		try {
            Model model = new Model(modelPath);
            String grammar = "[\"" + wakeWord + "\"]";
            Recognizer recognizer = new Recognizer(model, sampleRate, grammar);
			log.info("Wake word recognizer initialized for word: {}", wakeWord);
			return new WakeWordRecognizer(model, recognizer, wakeWord, embeddingService, wakeWordThreshold);
		} catch (Exception e) {
			throw new IllegalStateException("Cannot initialize wake word recognizer", e);
		}
	}

	public boolean accept(byte[] data, int len) {
		try {
            boolean accepted = recognizer.acceptWaveForm(data, len);
			String text = accepted ? extractText(recognizer.getResult()) : extractText(recognizer.getPartialResult());
			String detected = text.trim().toLowerCase(Locale.ROOT);

			if (!detected.equals(wakeWord)) return false;

			double[] detectedEmbedding = embeddingService.embedPassage(detected);
			double similarity = VectorMath.cosineSimilarity(wakeWordEmbedding, detectedEmbedding);
			log.debug("Wake word check: '{}' | similarity = {}", detected, similarity);
			
			if (similarity >= wakeWordThreshold) {
				log.info("✅ Wake word ACTIVATED: '{}' (similarity={})", detected, similarity);
                return true;
			} else {
				log.info("❌ Rejected false wake word: '{}' (similarity={})", detected, similarity);
                return false;
			}
		} catch (Exception e) {
			throw new IllegalStateException("Wake word recognition failed", e);
		}
	}

	public void reset() {
		recognizer.reset();
	}

	@Override
	public void close() {
		recognizer.close();
		model.close();
		log.info("Wake word recognizer closed");
	}

    private String extractText(String json) {
        JSONObject object = new JSONObject(json);
		return object.optString("text", "");
    }
}