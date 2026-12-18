package com.arena.ui;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class BattleView extends Application {
    @Override
    public void start(Stage stage) {
        Label title = new Label("RPG Battle Arena");
        Button btn = new Button("Click Me");
        btn.setOnAction(e -> title.setText("Ready to fight!"));

        VBox root = new VBox(15, title, btn); // 15px vertical gap
        root.setAlignment(Pos.CENTER);

        Scene scene = new Scene(root, 800, 600);
        stage.setTitle("RPG Battle Arena");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}