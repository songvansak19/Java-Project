package com.arena.ui;

import java.util.HashSet;
import java.util.Set;

import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;

public class BattleView extends Pane {
    private Set<KeyCode> keys = new HashSet<>(); // Store all the keys pressed with no indexs + no duplicates.
    private final double SPEED = 0.25;
    private Image image;
    private ImageView imageView;

    public BattleView() {
        image = new Image("assets/heroes/Soldier_Idle.png");
        imageView = new ImageView(image);
        imageView.setViewport(new Rectangle2D(0, 0, 100, 100));
        imageView.setScaleX(1.5);
        imageView.setScaleY(1.5);
        imageView.setLayoutX(100);
        imageView.setLayoutY(100);

        getChildren().add(imageView);
    }

    public void movement(Scene scene) {
        scene.setOnKeyPressed(e -> keys.add(e.getCode()));
        scene.setOnKeyReleased(e -> keys.remove(e.getCode()));

        AnimationTimer loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (keys.contains(KeyCode.W))
                    imageView.setLayoutY(imageView.getLayoutY() - SPEED);
                if (keys.contains(KeyCode.S))
                    imageView.setLayoutY(imageView.getLayoutY() + SPEED);
                if (keys.contains(KeyCode.A))
                    imageView.setLayoutX(imageView.getLayoutX() - SPEED);
                if (keys.contains(KeyCode.D))
                    imageView.setLayoutX(imageView.getLayoutX() + SPEED);
            }
        };
        loop.start();
    }
}