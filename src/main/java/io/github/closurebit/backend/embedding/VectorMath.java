package io.github.closurebit.backend.embedding;


public class VectorMath {
    private static final double EPSILON = 1e-12;

    public static double[] normalize(double[] vector) {
        if (vector == null || vector.length == 0)
            return new double[0];

        double norm = 0.0;

        // Считаем длину вектора (Евклидова норма)
        for (double v : vector)
            norm += v * v;

        norm = Math.sqrt(norm);

        if (norm < EPSILON)
            return new double[vector.length];

        double[] normalized = new double[vector.length];
        for (int i = 0; i < vector.length; i++) {
            normalized[i] = vector[i] / norm; 
        } 

        return normalized;
    }

    public static double cosineSimilarity(double[] queryEmbedding, double[] passageEmbedding) {
        if (queryEmbedding.length != passageEmbedding.length)
            throw new IllegalArgumentException("Vector sizes differ");

        double dotResult = 0.0;
        double magnitudeQuery = 0.0;
        double magnitudePassage = 0.0;

        for (int i = 0; i < passageEmbedding.length; i++) {
            dotResult += queryEmbedding[i] * passageEmbedding[i];
            magnitudeQuery += queryEmbedding[i] * queryEmbedding[i];
            magnitudePassage += passageEmbedding[i] * passageEmbedding[i];
        }

        if (magnitudeQuery < EPSILON || magnitudePassage <EPSILON)
            return 0.0;

        return dotResult / (Math.sqrt(magnitudeQuery) * Math.sqrt(magnitudePassage));
    }
}