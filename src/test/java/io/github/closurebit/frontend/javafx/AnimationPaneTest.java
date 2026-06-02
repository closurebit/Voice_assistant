package io.github.closurebit.frontend.javafx;

import javafx.scene.paint.Color;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.assertj.core.api.Assertions.assertThat;


@ExtendWith(MockitoExtension.class)
class AnimationPaneTest {

    private AnimationPane pane;
    private Field mainRingField;
    private Field audioLevelField;

    @BeforeEach
    void setUp() throws Exception {
        pane = new AnimationPane();
        mainRingField = AnimationPane.class.getDeclaredField("mainRing");
        mainRingField.setAccessible(true);
        audioLevelField = AnimationPane.class.getDeclaredField("audioLevel");
        audioLevelField.setAccessible(true);
    }

    @Test
    void shouldSetStateToThinking() throws Exception {
        pane.setState("thinking");
        javafx.scene.shape.Circle mainRing = (javafx.scene.shape.Circle) mainRingField.get(pane);
        Color stroke = (Color) mainRing.getStroke();
        assertThat(stroke.toString()).contains("ffaa00");
        double audioLevel = (double) audioLevelField.get(pane);
        assertThat(audioLevel).isEqualTo(0.5);
    }

    @Test
    void shouldSetStateToSpeaking() throws Exception {
        pane.setState("speaking");
        javafx.scene.shape.Circle mainRing = (javafx.scene.shape.Circle) mainRingField.get(pane);
        Color stroke = (Color) mainRing.getStroke();
        assertThat(stroke.toString()).contains("00ffaa");
        double audioLevel = (double) audioLevelField.get(pane);
        assertThat(audioLevel).isEqualTo(0.95);
    }

    @Test
    void shouldSetStateToListening() throws Exception {
        pane.setState("listening");
        javafx.scene.shape.Circle mainRing = (javafx.scene.shape.Circle) mainRingField.get(pane);
        Color stroke = (Color) mainRing.getStroke();
        assertThat(stroke.toString()).contains("00eeff");
        double audioLevel = (double) audioLevelField.get(pane);
        assertThat(audioLevel).isEqualTo(0.6);
    }

    @Test
    void shouldUpdateAudioLevel() throws Exception {
        pane.updateAudioLevel(0.8);
        double audioLevel = (double) audioLevelField.get(pane);
        assertThat(audioLevel).isEqualTo(0.8);
    }

    @Test
    void shouldClampAudioLevel() throws Exception {
        pane.updateAudioLevel(2.0);
        double audioLevel = (double) audioLevelField.get(pane);
        assertThat(audioLevel).isEqualTo(1.0);
        pane.updateAudioLevel(-0.5);
        audioLevel = (double) audioLevelField.get(pane);
        assertThat(audioLevel).isEqualTo(0.15);
    }
}