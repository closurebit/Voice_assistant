package io.github.closurebit.backend.embedding;


public interface EmbeddingService {
    double[] embedQuery(String text);
    
    double[] embedPassage(String text);
}