package io.github.closurebit.backend.intent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;


public class IntentRepository {
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Intent> load(String path) {
        try {
            return Arrays.asList(objectMapper.readValue(Files.readString(Path.of(path)),
                   Intent[].class));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load intents from " + path, e);
        }
    }
}