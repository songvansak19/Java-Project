// JavaFX Application entry point & scene switching

package com.arena;

import com.arena.service.BattleService;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainApp extends Application {
    private Scene scene;
    private final BattleService battleService = new BattleService();

    @Override
    public void start(Stage stage) {
        scene = new Scene(new StackPane(), 900, 600);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}