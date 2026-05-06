package io.github.closurebit.backend.stt;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.vosk.Model;
import org.vosk.Recognizer;


public class WakeWordRecognizer implements AutoCloseable {
	private static final Logger log = LoggerFactory.getLogger(WakeWordRecognizer.class);

	private final Model model;
	private final Recognizer recognizer;
	private final String wakeWord;

	private WakeWordRecognizer(Model model, Recognizer recognizer, String wakeWord) {
		this.model = model;
		this.recognizer = recognizer;
		this.wakeWord = wakeWord;
	}

	public static WakeWordRecognizer create(String modelPath, float sampleRate, String wakeWord) {
		try {
            Model model = new Model(modelPath);
            String grammar = "[\"" + wakeWord + "\", \"[unk]\"]";
            Recognizer recognizer = new Recognizer(model, sampleRate, grammar);
			log.info("Wake word recognizer initialized for word: {}", wakeWord);
			return new WakeWordRecognizer(model, recognizer, wakeWord);
		} catch (Exception e) {
			throw new IllegalStateException("Cannot initialize wake word recognizer", e);
		}
	}

	public boolean accept(byte[] data, int len) {
		try {
            boolean accepted = recognizer.acceptWaveForm(data, len);
			String text = accepted ? extractText(recognizer.getResult()) : extractText(recognizer.getPartialResult());
			return wakeWord.equals(text.trim());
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