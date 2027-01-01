package com.arena.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

// Dark screen shown on top of the battle after the hero dies
public class GameOverView extends VBox {

    public GameOverView(Runnable onRestart, Runnable onChangeHero, Runnable onQuit) {
        super(20);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.7);");

        Label title = new Label("GAME OVER");
        title.setStyle("-fx-text-fill: #e04040; -fx-font-size: 56px; -fx-font-weight: bold;");

        getChildren().addAll(title, createButton("Restart", onRestart),
                createButton("Change hero", onChangeHero), createButton("Quit", onQuit));
    }

    private Button createButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setPrefSize(180, 45);
        button.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        button.setOnAction(e -> action.run());
        return button;
    }
}
