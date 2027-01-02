package com.arena.ui.monster;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

// The name and the wide health bar of the boss at the top of the screen
public class BossBar extends VBox {
    private Label nameLabel = new Label();
    private ProgressBar hpBar = new ProgressBar(1);

    public BossBar() {
        Font.loadFont(getClass().getResourceAsStream("/assets/fonts/PixelifySans.ttf"), 16);
        nameLabel.setStyle("-fx-font-family: 'Pixelify Sans'; -fx-font-size: 22px; -fx-text-fill: #f7ead7;");
        hpBar.setPrefSize(360, 16);

        setAlignment(Pos.CENTER);
        setSpacing(2);
        getChildren().addAll(nameLabel, hpBar);
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        setMouseTransparent(true); // clicks go through to the game
        setVisible(false);
    }

    // boss is null when there is no boss
    public void update(MonsterEntity boss) {
        setVisible(boss != null);
        if (boss != null) {
            hpBar.setStyle(boss.isAngry() ? "-fx-accent: #e8502a;" : "-fx-accent: #a05ae0;");
            nameLabel.setText(boss.getData().getName());
            hpBar.setProgress((double) boss.getData().getHp() / boss.getData().getMaxHp());
        }
    }
}
