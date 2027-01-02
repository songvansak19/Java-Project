package com.arena.ui.effect;

import com.arena.ui.BattleView;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

// The black bars of a movie scene at the top and the bottom of the screen, and the white flash
public class MovieBars extends StackPane {
    private final double HEIGHT = 75; // pixels

    private Region topBar = new Region();
    private Region bottomBar = new Region();
    private Region flash = new Region(); // covers the whole screen
    private Label skipLabel = BattleView.whiteLabel("Space: skip");

    public MovieBars() {
        topBar.setStyle("-fx-background-color: black;");
        bottomBar.setStyle("-fx-background-color: black;");
        StackPane.setAlignment(topBar, Pos.TOP_CENTER);
        StackPane.setAlignment(bottomBar, Pos.BOTTOM_CENTER);
        StackPane.setAlignment(skipLabel, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(skipLabel, new Insets(25));

        getChildren().addAll(flash, topBar, bottomBar, skipLabel);
        setMouseTransparent(true); // clicks go through to the game
        show(0, 0);
    }

    public void setFlashColor(String color) {
        flash.setStyle("-fx-background-color: " + color + ";");
    }

    // Both from 0 to 1. amount: how far the bars are on the screen. light: how bright the flash is.
    public void show(double amount, double light) {
        setVisible(amount > 0 || light > 0);
        topBar.setMaxHeight(HEIGHT * amount);
        bottomBar.setMaxHeight(HEIGHT * amount);
        skipLabel.setOpacity(amount * 0.7);
        flash.setOpacity(light);
    }
}
