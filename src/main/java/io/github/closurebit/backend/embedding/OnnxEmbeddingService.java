package io.github.closurebit.backend.embedding;

import java.io.IOException;
import java.nio.LongBuffer;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ai.djl.huggingface.tokenizers.Encoding;
import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
import ai.onnxruntime.*;


public final class OnnxEmbeddingService implements EmbeddingService, AutoCloseable {
    private static final Logger log = LoggerFactory.getLogger(OnnxEmbeddingService.class);

    private final OrtEnvironment env;
    private final OrtSession session;
    private final HuggingFaceTokenizer tokenizer;
    private final String inputIdsName;
    private final String attentionMaskName;
    private final String tokenTypeIdsName;
    private final String outputName;

    private OnnxEmbeddingService(String modelPath, String tokenizerPath, int maxTokens)
        throws OrtException, IOException {
            this.env = OrtEnvironment.getEnvironment();
            this.session = env.createSession(modelPath, new OrtSession.SessionOptions());

            Map<String, String> options = new HashMap<>();
            options.put("maxLength", String.valueOf(maxTokens));
            options.put("padding", "true");
            options.put("truncation", "true");
            Path token_path = Paths.get(tokenizerPath);

            this.tokenizer = HuggingFaceTokenizer.newInstance(token_path, options);

            List<String> inputs = session.getInputNames().stream().toList();
            this.inputIdsName = requiredInput(inputs, "input_ids");
            this.attentionMaskName = requiredInput(inputs, "attention_mask");
            this.tokenTypeIdsName = inputs.contains("token_type_ids") ? "token_type_ids" : null;
            this.outputName = session.getOutputNames().stream().findFirst()
                              .orElseThrow(() -> new IllegalStateException("ONNX model has no outputs"));
            log.info("ONNX embedding model loaded: {}", modelPath);
    }

    public static OnnxEmbeddingService create(String modelPath, String tokenizerPath, int maxTokens) {
        try {
            return new OnnxEmbeddingService(modelPath, tokenizerPath, maxTokens);
        } catch (OrtException | IOException e) {
            throw new IllegalStateException("Failed to initialize OnnxEmbeddingService", e);
        }
    }

    @Override
    public double[] embedQuery(String text) {
        return embed("query: " + safe(text));
    }

    @Override
    public double[] embedPassage(String text) {
        return embed("passage: " + safe(text));
    }

    public double[] embed(String text) {
        try {
            Encoding encoded = tokenizer.encode(text);
            
            try(OnnxTensor inputIdsTensor = OnnxTensor.createTensor(env, LongBuffer.wrap(encoded.getIds()),
                                                              new long[] {1, encoded.getIds().length});
                OnnxTensor attentionMaskTensor = OnnxTensor.createTensor(env, LongBuffer.wrap(encoded.getAttentionMask()),
                                                                   new long[] {1, encoded.getAttentionMask().length});
                OrtSession.Result result = session.run(buildInputs(inputIdsTensor, attentionMaskTensor, encoded.getTypeIds()))) {

                    OnnxValue onnxValue = result.get(outputName)
                           .orElseThrow(() -> new IllegalStateException("Output not found: " + outputName));

                    Object output = onnxValue.getValue();
                    float[][][] lastHiddenState = (float[][][]) output;
                    double[] embedding = meanPool(lastHiddenState[0], encoded.getAttentionMask());
                    return VectorMath.normalize(embedding);
                }
        } catch (OrtException e) {
            throw new IllegalStateException("Embedding inference failed", e);
        }
    }

    private Map<String, OnnxTensor> buildInputs(OnnxTensor inputIdsTensor,
                                                OnnxTensor attentionMaskTensor,
                                                long[] tokenTypeIds
    ) throws OrtException {
    
        Map<String, OnnxTensor> inputs = new HashMap<>();
        inputs.put(inputIdsName, inputIdsTensor);
        inputs.put(attentionMaskName, attentionMaskTensor);
        
        if (tokenTypeIdsName != null && tokenTypeIds != null) {
            inputs.put(tokenTypeIdsName, OnnxTensor.createTensor(env, LongBuffer.wrap(tokenTypeIds),
                                                                new long[] {1, tokenTypeIds.length}));
        }
        return inputs;
    }

    private static double[] meanPool(float[][] tokenVectors, long[] attentionMask) {
        int len = tokenVectors[0].length;
        double[] sum = new double[len];
        long count = 0;

        for (int i = 0; i < tokenVectors.length; i++) {
            if (attentionMask[i] == 0) continue;
            count++;
            for (int j = 0; j < len; j++) {
                sum[j] += tokenVectors[i][j];
            }
        }

        if (count == 0) return sum;

        for (int j = 0; j < len; j++) {
            sum[j] /= count;
        }

        return sum;
    }

    private static String safe(String text) {
        return text == null ? "" : text.trim();
    }

    private static String requiredInput(List<String> names, String expected) {
        if (!names.contains(expected)) 
            throw new IllegalStateException("Model input not found: " + expected + ", actual=" + names);
        return expected;
    }

    @Override
    public void close() {
        if (session != null) {
            try {
                session.close();
            } catch (Exception e) {
                log.warn("Error closing ONNX session", e);
            }
        }

        if (tokenizer != null) {
            try {
                tokenizer.close();
            } catch (Exception e) {
                log.warn("Error closing HuggingFace tokenizer", e);
            }
        }

        if (env != null) {
            try {
                env.close();
            } catch (Exception e) {
                log.warn("Error closing ONNX environment", e);
            }
        }
    }
}