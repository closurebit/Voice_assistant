package io.github.closurebit.backend.tts;

import java.util.List;


public interface TextToSpeech extends AutoCloseable {

    void speak(String text);

    void speakAsync(String text);

    boolean isSpeaking();

    void stop();

    void setSpeed(float speed);

    List<VoiceInfo> getAvailableVoices();
}