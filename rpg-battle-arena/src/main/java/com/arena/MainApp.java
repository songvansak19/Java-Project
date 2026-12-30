// JavaFX Application entry point & scene switching

package com.arena;

import java.io.IOException;

import com.arena.ui.BattleView;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import com.arena.model.Item;
import com.arena.service.ItemService;
// import com.arena.ui.MenuView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class MainApp extends Application {
    private Scene scene;
    private final double SCALEX = 2;
    private final double SCALEY = 2;

    @Override
    public void start(Stage stage) throws IOException {
        BattleView battleView = new BattleView();
        battleView.setScaleX(SCALEX);
        battleView.setScaleY(SCALEY);
        double mapWidth = battleView.getMapWidth();
        double mapHeight = battleView.getMapHeight();

        battleView.setMinSize(mapWidth, mapHeight);
        battleView.setPrefSize(mapWidth, mapHeight);
        battleView.setMaxSize(mapWidth, mapHeight);

        StackPane root = new StackPane(battleView);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #111116;");

        scene = new Scene(root, 1920, 1280, Color.web("#111116"));
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        battleView.update(scene);

        stage.setTitle("RPG Battle Arena");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
