package io.github.closurebit.backend.tts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
class AssistantTtsAdapterTest {

    @Mock
    private TextToSpeech tts;

    @TempDir
    Path tempDir;

    private AssistantTtsAdapter adapter;

    @BeforeEach
    void setUp() throws Exception {

        Path json = tempDir.resolve("tts.json");

        Files.writeString(json, """
        {
            "wake_word_responses": ["Слушаю тебя!", "Да, хозяин"],
            "greeting_responses": ["Привет!"],
            "track_playing_responses": ["Включаю %s"],
            "track_not_found_responses": ["Не нашёл трек %s"],
            "track_prompt_responses": ["Какой трек включить?"],
            "timeout_responses": ["Время ожидания истекло"],
            "error_responses": ["Ошибка: %s"],
            "default_success_responses": ["Готово"],
            "lock_screen_responses": ["Блокирую экран"],
            "shutdown_responses": ["Выключаю компьютер"],
            "cancel_shutdown_responses": ["Отменяю выключение"],
            "empty_trash_responses": ["Очищаю корзину"],
            "screenshot_responses": ["Делаю снимок экрана"],
            "stop_music_responses": ["Останавливаю музыку"]
            }
        """);

        adapter = new AssistantTtsAdapter(
                tts,
                true,
                true,
                json.toString()
        );
    }

    @Test
    void shouldSpeakRandomWakeWordResponse() {
        adapter.speakWakeWordConfirmed();

        verify(tts).speakAsync(anyString());
    }

    @Test
    void shouldSpeakTrackPlaying() {
        adapter.speakTrackPlaying("Awaken");

        verify(tts).speakAsync(contains("Awaken"));
    }
}