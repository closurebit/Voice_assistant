package io.github.closurebit.frontend.javafx;

import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import java.util.Optional;


public class SettingsStage {
    private static final SettingsStage INSTANCE = new SettingsStage();

    private final Stage stage;
    private final FadeTransition fadeOut;
    private final FadeTransition fadeIn;

    private Label header;
    private ComboBox<String> langCombo;
    private Label langTitle;

    private TextField timeoutField;
    private TextField browserUrlField;
    private TextField musicFolderField;
    private CheckBox ttsEnabledCheck;
    private CheckBox ttsGreetingCheck;
    private Button saveButton;
    private Label saveFeedback;

    private double dragX, dragY;

    private SettingsStage() {
        stage = new Stage();
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setAlwaysOnTop(true);
        stage.setWidth(940);
        stage.setHeight(680);
        stage.setResizable(false);

        BorderPane root = new BorderPane();
        root.setStyle(
                "-fx-background-color: rgba(12,12,20,0.97);" +
                        "-fx-background-radius: 30;" +
                        "-fx-border-radius: 30;" +
                        "-fx-border-color: #00ccff;" +
                        "-fx-border-width: 3;"
        );
        root.setPadding(new Insets(25));

        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setPadding(new Insets(5, 18, 0, 0));

        Region dragArea = new Region();
        HBox.setHgrow(dragArea, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFocusTraversable(false);
        closeBtn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #ff5555;" +
                        "-fx-font-size: 32px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        );
        closeBtn.setOnAction(e -> stage.close());

        topBar.getChildren().addAll(dragArea, closeBtn);

        dragArea.setOnMousePressed(e -> {
            dragX = e.getSceneX();
            dragY = e.getSceneY();
        });
        dragArea.setOnMouseDragged(e -> {
            stage.setX(e.getScreenX() - dragX);
            stage.setY(e.getScreenY() - dragY);
        });

        root.setTop(topBar);

        header = new Label();
        header.setStyle("-fx-font-size: 70px; -fx-font-weight: bold; -fx-text-fill: #00eeff;");

        VBox settingsBox = new VBox(24);
        settingsBox.setAlignment(Pos.TOP_LEFT);
        settingsBox.setPadding(new Insets(20, 35, 20, 45));

        langTitle = new Label();
        langTitle.setStyle("-fx-font-size: 16px; -fx-text-fill: #eeeeee; -fx-font-weight: bold;");
        langTitle.setMinWidth(160);
        langTitle.setAlignment(Pos.CENTER_LEFT);

        langCombo = new ComboBox<>();
        langCombo.getItems().addAll("Русский", "English");
        langCombo.setPrefWidth(250);
        langCombo.setStyle(
                "-fx-background-color: #1e2533;" +
                        "-fx-text-fill: #ffffff;" +
                        "-fx-font-size: 15px;" +
                        "-fx-padding: 6px 20px;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #00bbff;" +
                        "-fx-border-width: 2;" +
                        "-fx-pref-height: 38px;" +
                        "-fx-min-height: 50px;"
        );

        langCombo.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setText("Русский");
                } else {
                    setText(item);
                    setStyle("-fx-background-color: #1e2533; -fx-text-fill: #ffffff; -fx-font-size: 15px; -fx-padding: 6px 20px;");
                }
            }
        });

        langCombo.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-background-color: #1e2533; -fx-text-fill: #ffffff; -fx-font-size: 15px; -fx-padding: 8px 15px;");
                }
            }
        });

        langCombo.setOnAction(e -> {
            String code = langCombo.getValue().equals("Русский") ? "ru" : "en";
            LanguageManager.getInstance().setLocale(code);
        });

        HBox langRow = new HBox(18, langTitle, langCombo);
        langRow.setAlignment(Pos.CENTER_LEFT);

        HBox timeoutRow = createConfigRow("timeout.label", timeoutField = new TextField());
        HBox browserRow = createConfigRow("browser.label", browserUrlField = new TextField());
        HBox musicRow = createConfigRow("musicfolder.label", musicFolderField = new TextField());

        ttsEnabledCheck = new CheckBox();
        HBox ttsRow = createConfigRow("tts.enabled.label", ttsEnabledCheck);

        ttsGreetingCheck = new CheckBox();
        HBox greetingRow = createConfigRow("tts.greeting.label", ttsGreetingCheck);

        saveButton = new Button();
        saveButton.setStyle("-fx-background-color: #2a6f8f; -fx-text-fill: white; -fx-font-size: 15px; -fx-padding: 12px 40px; -fx-background-radius: 25; -fx-cursor: hand;");
        saveButton.setOnAction(e -> saveConfiguration());

        saveFeedback = new Label();
        saveFeedback.setStyle("-fx-text-fill: #aaffaa; -fx-font-size: 13px;");

        settingsBox.getChildren().addAll(
                langRow,
                timeoutRow,
                browserRow,
                musicRow,
                ttsRow,
                greetingRow,
                new HBox(15, saveButton, saveFeedback)
        );

        AnimationPane animation = new AnimationPane();
        animation.setPrefSize(270, 270);
        animation.setMinSize(270, 270);
        animation.setMaxSize(270, 270);

        VBox animationBox = new VBox(animation);
        animationBox.setAlignment(Pos.CENTER);
        animationBox.setPadding(new Insets(30, 20, 30, 20));

        HBox mainHBox = new HBox(40);
        mainHBox.setAlignment(Pos.CENTER);
        mainHBox.getChildren().addAll(settingsBox, animationBox);

        VBox centerContainer = new VBox(25, header, mainHBox);
        centerContainer.setAlignment(Pos.CENTER);
        root.setCenter(centerContainer);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        stage.setScene(scene);

        fadeIn = new FadeTransition(Duration.millis(280), root);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        fadeOut = new FadeTransition(Duration.millis(220), root);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> stage.hide());

        loadConfigurationIntoUI();
        LanguageManager.getInstance().currentLocaleProperty().addListener((obs, old, newLang) -> updateTexts());
        updateTexts();
    }

    private HBox createConfigRow(String labelKey, Control control) {
        Label label = new Label();
        label.setStyle("-fx-text-fill: #eeeeee; -fx-font-size: 15px; -fx-min-width: 160px;");
        label.textProperty().bind(LanguageManager.getInstance().currentLocaleProperty().map(loc ->
                LanguageManager.getInstance().getString(labelKey) + ":"
        ));

        if (control instanceof TextField tf) {
            tf.setStyle("-fx-background-color: #1e2533; -fx-text-fill: #ffffff; -fx-font-size: 15px; " +
                    "-fx-padding: 8px 12px; -fx-background-radius: 12; -fx-border-color: #00bbff; -fx-border-width: 2;");
            tf.setPrefHeight(38);
            tf.setPrefWidth(250);
        } else if (control instanceof CheckBox cb) {
            cb.setStyle("-fx-text-fill: #eeeeee; -fx-font-size: 15px;");
            cb.setPrefHeight(38);
            cb.setPrefWidth(250);
        }

        HBox box = new HBox(18, label, control);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void loadConfigurationIntoUI() {
        ConfigManager cfg = ConfigManager.getInstance();
        timeoutField.setText(cfg.getCommandTimeoutMs());
        browserUrlField.setText(cfg.getBrowserCommand());
        musicFolderField.setText(cfg.getMusicFolderPath());
        ttsEnabledCheck.setSelected(cfg.isTtsEnabled());
        ttsGreetingCheck.setSelected(cfg.isTtsGreetingEnabled());

        String currentLang = LanguageManager.getInstance().getCurrentLocale().getLanguage();
        langCombo.setValue(currentLang.equals("ru") ? "Русский" : "English");
    }

    private void saveConfiguration() {
        ConfigManager cfg = ConfigManager.getInstance();
        cfg.setCommandTimeoutMs(timeoutField.getText().trim());
        cfg.setBrowserCommand(browserUrlField.getText().trim());
        cfg.setMusicFolderPath(musicFolderField.getText().trim());
        cfg.setTtsEnabled(ttsEnabledCheck.isSelected());
        cfg.setTtsGreetingEnabled(ttsGreetingCheck.isSelected());

        String selectedLang = langCombo.getValue().equals("Русский") ? "ru" : "en";
        cfg.setLanguage(selectedLang);

        cfg.save();

        saveFeedback.setText(LanguageManager.getInstance().getString("settings.saved"));

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(LanguageManager.getInstance().getString("settings.restart.title"));
        alert.setHeaderText(LanguageManager.getInstance().getString("settings.restart.header"));
        alert.setContentText(LanguageManager.getInstance().getString("settings.restart.content"));
        alert.initOwner(stage);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            AssistantFxApp.restart();
        } else {
            new Thread(() -> {
                try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
                javafx.application.Platform.runLater(() -> saveFeedback.setText(""));
            }).start();
        }
    }

    private void updateTexts() {
        LanguageManager lm = LanguageManager.getInstance();
        header.setText(lm.getString("settings.header"));
        stage.setTitle(lm.getString("settings.title"));
        saveButton.setText(lm.getString("settings.save"));

        boolean isRussian = lm.getCurrentLocale().getLanguage().equals("ru");
        langTitle.setText(isRussian ? "Выбор языка:" : "Language:");
    }

    public static SettingsStage getInstance() {
        return INSTANCE;
    }

    public void show() {
        ConfigManager.getInstance().load();
        loadConfigurationIntoUI();
        updateTexts();

        if (stage.isShowing()) {
            stage.toFront();
            stage.requestFocus();
            return;
        }

        stage.show();
        stage.toFront();
        stage.requestFocus();
        fadeIn.play();
    }
}