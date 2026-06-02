package io.github.closurebit.frontend.javafx;

import io.github.closurebit.backend.app.AssistantRun;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import java.io.File;
import java.io.IOException;
import java.util.Locale;


public class AssistantFxApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        LanguageManager.getInstance().setLocale("ru");

        ConfigManager.getInstance();

        String savedLang = ConfigManager.getInstance().getLanguage();
        LanguageManager.getInstance().setLocale(savedLang);

        MainAssistantStage.getInstance();
        SettingsStage.getInstance();

        try {
            Image appIcon = new Image(AssistantFxApp.class.getResourceAsStream("/images/bot.png"));
            primaryStage.getIcons().add(appIcon);
        } catch (Exception e) {
            System.err.println("Не удалось загрузить иконку окна: " + e.getMessage());
        }

        primaryStage.hide();

        new Thread(() -> {
            try {
                AssistantRun.main(new String[0]);
            } catch (Exception e) {
                e.printStackTrace();
                Platform.exit();
            }
        }).start();
    }

    public static void restart() {
        Platform.runLater(() -> {
            try {
                String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
                String appPath = getAppExecutablePath(os);

                if (appPath == null || !new File(appPath).exists()) {
                    showManualRestartDialog();
                    return;
                }

                new ProcessBuilder(appPath).start();
                AssistantRun.stopPipeline();
                Platform.exit();
            } catch (IOException e) {
                e.printStackTrace();
                showManualRestartDialog();
            }
        });
    }

    private static String getAppExecutablePath(String os) {
        String basePath = System.getProperty("app.path");
        if (basePath == null) {
            basePath = System.getProperty("user.dir");
        }

        if (os.contains("win")) {
            return basePath + File.separator + "Jared.exe";
        } else if (os.contains("mac")) {
            return "open " + basePath + File.separator + "Jared.app";
        } else if (os.contains("nix") || os.contains("nux")) {
            return basePath + File.separator + "bin" + File.separator + "Jared";
        } else {
            return null;
        }
    }

    private static void showManualRestartDialog() {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Restart Required");
            alert.setHeaderText("Settings saved");
            alert.setContentText("Please restart the application manually to apply changes.");
            alert.showAndWait();
        });
    }

    public static void launchApp(String[] args) {
        launch(args);
    }

    public static void notifyWakeWord() {
        Platform.runLater(() -> {
            MainAssistantStage.getInstance().showAssistantWindow("listening");
        });
    }

    public static void notifyThinking() {
        Platform.runLater(() ->
                MainAssistantStage.getInstance().setState("thinking"));
    }

    public static void notifySpeaking() {
        Platform.runLater(() ->
                MainAssistantStage.getInstance().setState("speaking"));
    }
}