// JavaFX Application entry point & scene switching

package com.arena;

import java.io.IOException;

import com.arena.ui.BattleView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    private Scene scene;

    @Override
    public void start(Stage stage) throws IOException {

        BattleView battleView = new BattleView();
        scene = new Scene(battleView, 800, 600);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        battleView.movement(scene);

        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}