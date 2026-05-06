package io.github.closurebit.backend.stt;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.vosk.Model;
import org.vosk.Recognizer;


public class VoskSpeechRecognizer implements SpeechRecognizer {
    private static final Logger log = LoggerFactory.getLogger(VoskSpeechRecognizer.class);

    private Model model;
    private Recognizer recognizer;

    public static VoskSpeechRecognizer create(String modelPath, float sampleRate) {
        try {
            Model model = new Model(modelPath);
            Recognizer recognizer = new Recognizer(model, sampleRate);
            log.info("Vosk recognizer initialized: modelPath={}, sampleRate={}", modelPath, sampleRate);
            return new VoskSpeechRecognizer(model, recognizer);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot create Vosk", e);
        }
    }

    private VoskSpeechRecognizer(Model model, Recognizer recognizer) {
        this.model = model;
        this.recognizer = recognizer;
    }

    @Override
    public RecognitionResult accept(byte[] data, int len) {
        try {
            boolean isFinal = recognizer.acceptWaveForm(data, len);
            if (isFinal)
                return RecognitionResult.of(isFinal, extractText(recognizer.getResult()));
            return RecognitionResult.of(isFinal, extractText(recognizer.getPartialResult()));
        } catch (Exception e) {
            throw new IllegalStateException("Vosk recognition failed", e);
        }
    }

    @Override
    public RecognitionResult finish() {
        return RecognitionResult.of(true, extractText(recognizer.getFinalResult()));
    }

    @Override
    public void reset() {
        recognizer.reset();
    }

    @Override
    public void close() {
        recognizer.close();
        model.close();
        log.info("Vosk recognizer closed");
    }

    public String extractText(String json) {
        JSONObject object = new JSONObject(json);
        return object.optString("text", "");
    }
}