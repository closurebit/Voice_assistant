package io.github.closurebit.frontend.javafx;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import java.util.Locale;
import java.util.prefs.Preferences;
import javafx.scene.image.ImageView;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.github.closurebit.backend.app.AssistantRun;


public class MainAssistantStage {
    private static final MainAssistantStage INSTANCE = new MainAssistantStage();

    private final Stage stage;
    private final PauseTransition hideTimer;
    private final FadeTransition fadeIn;
    private final AnimationPane animationPane;

    private double dragX, dragY;

    private MainAssistantStage() {
        stage = new Stage();
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setAlwaysOnTop(true);
        stage.setWidth(520);
        stage.setHeight(72);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: rgba(18,18,24,0.94); " +
                      "-fx-background-radius: 18; " +
                      "-fx-border-radius: 18; " +
                      "-fx-border-color: #00bbff; " +
                      "-fx-border-width: 1.5;");

        HBox left = new HBox(12);
        left.setAlignment(Pos.CENTER_LEFT);
        left.setPadding(new Insets(0, 0, 0, 22));

        ImageView logo = new ImageView(
            MainAssistantStage.class.getResource("images/bot.png").toExternalForm()
        );
        logo.setFitWidth(45);
        logo.setFitHeight(45);
        logo.setPreserveRatio(true);
        left.getChildren().add(logo);

        animationPane = new AnimationPane();
        animationPane.setPrefSize(68, 68);

        HBox right = new HBox(20);
        right.setAlignment(Pos.CENTER_RIGHT);
        right.setPadding(new Insets(0, 26, 0, 0));

        Button settingsBtn = new Button("⌬");
        styleSettingsButton(settingsBtn);
        settingsBtn.setOnAction(e -> SettingsStage.getInstance().show());

        Label langLabel = new Label(LanguageManager.getInstance().getCurrentLocale().getLanguage().toUpperCase(Locale.ROOT));
        langLabel.setStyle(
            "-fx-font-size: 15px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: #00ff88;" +
            "-fx-padding: 4px 12px;"
        );

        Button powerBtn = new Button("⏻");
        stylePowerButton(powerBtn);
        powerBtn.setOnAction(e -> {
            AssistantRun.stopPipeline();
            Platform.exit();
        });

        right.getChildren().addAll(settingsBtn, langLabel, powerBtn);

        root.setLeft(left);
        root.setCenter(animationPane);
        root.setRight(right);

        root.setOnMousePressed(e -> {
            dragX = e.getSceneX();
            dragY = e.getSceneY();
        });
        root.setOnMouseDragged(e -> {
            stage.setX(e.getScreenX() - dragX);
            stage.setY(e.getScreenY() - dragY);
        });

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        stage.setScene(scene);

        hideTimer = new PauseTransition(Duration.seconds(6));
        fadeIn = new FadeTransition(Duration.millis(280), root);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        loadWindowPosition();

        LanguageManager.getInstance().currentLocaleProperty().addListener((obs, old, newLocale) -> {
            langLabel.setText(newLocale.getLanguage().toUpperCase(Locale.ROOT));
        });
    }

    private void styleSettingsButton(Button btn) {
        btn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #00ccff;" +
            "-fx-font-size: 24px;" +
            "-fx-cursor: hand;"
        );
        btn.setOnMouseEntered(e -> 
            btn.setStyle(
                "-fx-background-color: rgba(0, 204, 255, 0.16);" +
                "-fx-text-fill: #00eeff;" +
                "-fx-font-size: 24px;" +
                "-fx-cursor: hand;"
            )
        );
        btn.setOnMouseExited(e -> 
            btn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #00ccff;" +
                "-fx-font-size: 24px;" +
                "-fx-cursor: hand;"
            )
        );
    }

    private void stylePowerButton(Button btn) {
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #ff4444; -fx-font-size: 23px;");
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: rgba(255,60,60,0.2); -fx-text-fill: #ff6666; -fx-font-size: 23px;"));
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #ff4444; -fx-font-size: 23px;"));
    }

    public void showAssistantWindow(String state) {
        var bounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        stage.setX(bounds.getMaxX() - stage.getWidth() - 25);
        stage.setY(bounds.getMaxY() - stage.getHeight() - 25);

        stage.show();
        fadeIn.play();
        animationPane.setState(state);
        hideTimer.playFromStart();
    }

    public void setState(String state) {
        animationPane.setState(state);
    }

    private void loadWindowPosition() {
        Preferences prefs = Preferences.userNodeForPackage(MainAssistantStage.class);
        stage.setX(prefs.getDouble("window.x", 800));
        stage.setY(prefs.getDouble("window.y", 600));
    }

    @SuppressFBWarnings("MS_EXPOSE_REP")
    public static MainAssistantStage getInstance() {
        return INSTANCE;
    }
}