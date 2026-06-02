package io.github.closurebit.frontend.javafx;

import javafx.animation.AnimationTimer;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;


public final class AnimationPane extends Pane {
    private final Circle mainRing;
    private final Circle innerGlow;
    private final Circle core;

    private double pulse = 0;
    private double audioLevel = 0.4;
    private double dashOffset = 0;

    public AnimationPane() {
        setPrefSize(280, 280);

        innerGlow = new Circle(92);
        innerGlow.setFill(Color.TRANSPARENT);
        innerGlow.setStroke(Color.web("#00ffff"));
        innerGlow.setStrokeWidth(18);
        innerGlow.setEffect(new GaussianBlur(35));

        mainRing = new Circle(92);
        mainRing.setFill(Color.TRANSPARENT);
        mainRing.setStroke(Color.web("#00eeff"));
        mainRing.setStrokeWidth(9);
        mainRing.setStrokeLineCap(StrokeLineCap.ROUND);

        mainRing.getStrokeDashArray().addAll(8.0, 12.0);

        mainRing.setEffect(new DropShadow(45, Color.web("#00ddff")));

        core = new Circle(48);
        core.setFill(Color.web("#001122"));
        core.setStroke(Color.web("#00ccff"));
        core.setStrokeWidth(3);
        core.setEffect(new DropShadow(25, Color.web("#00ffff")));

        getChildren().addAll(innerGlow, mainRing, core);

        setMouseTransparent(true);
        innerGlow.setMouseTransparent(true);
        mainRing.setMouseTransparent(true);
        core.setMouseTransparent(true);

        new AnimationTimer() {
            long lastUpdate = 0;

            @Override
            public void handle(long now) {
                if (lastUpdate == 0) {
                    lastUpdate = now;
                    return;
                }

                double delta = (now - lastUpdate) / 1_000_000_000.0;
                lastUpdate = now;

                pulse += delta * 2.8;

                double scale = 92 + Math.sin(pulse) * 3;
                mainRing.setRadius(scale);
                innerGlow.setRadius(scale + 8);

                dashOffset -= delta * (45 + audioLevel * 80);
                mainRing.setStrokeDashOffset(dashOffset);

                core.setOpacity(0.85 + Math.sin(pulse * 1.5) * 0.15);
            }
        }.start();

        widthProperty().addListener((o) -> center());
        heightProperty().addListener((o) -> center());
        center();
    }

    private void center() {
        double cx = getWidth() / 2;
        double cy = getHeight() / 2;

        innerGlow.setCenterX(cx);
        innerGlow.setCenterY(cy);
        mainRing.setCenterX(cx);
        mainRing.setCenterY(cy);
        core.setCenterX(cx);
        core.setCenterY(cy);
    }

    public void setState(String state) {
        String colorHex = switch (state) {
            case "thinking" -> "#ffaa00";
            case "speaking" -> "#00ffaa";
            default -> "#00eeff";
        };

        Color accent = Color.web(colorHex);

        mainRing.setStroke(accent);
        innerGlow.setStroke(accent);
        core.setStroke(accent);

        audioLevel = "speaking".equals(state) ? 0.95 : "thinking".equals(state) ? 0.5 : 0.6;
    }

    public void updateAudioLevel(double level) {
        this.audioLevel = Math.clamp(level, 0.15, 1.0);
    }
}