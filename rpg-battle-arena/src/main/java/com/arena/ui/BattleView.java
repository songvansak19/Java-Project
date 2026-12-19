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
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class BattleView extends Pane {
    private Set<KeyCode> keys = new HashSet<>(); // Store all the keys pressed with no indexs + no duplicates.
    private double SCALEX = 1.5;
    private double SCALEY = 1.5;
    private double SPEED = 0.25;
    private double SPRINT = 1;
    private Image image;
    private ImageView imageView;
    private Rectangle hitbox;
    private Rectangle wall;

    public BattleView() {
        image = new Image("assets/heroes/Soldier_Idle.png");
        imageView = new ImageView(image);
        imageView.setViewport(new Rectangle2D(0, 0, 100, 100));
        imageView.setScaleX(SCALEX);
        imageView.setScaleY(SCALEY);
        imageView.setLayoutX(100);
        imageView.setLayoutY(100);
        imageView.setSmooth(false);

        hitbox = new Rectangle(50.0 - 30 / 2, 50.0 - 35 / 2, 30, 35);
        hitbox.setFill(Color.TRANSPARENT);
        hitbox.setStroke(Color.RED);

        wall = new Rectangle(400, 300, 50, 400);

        getChildren().add(hitbox);
        getChildren().add(wall);
        getChildren().add(imageView);

    }

    public void movement(Scene scene) {
        scene.setOnKeyPressed(e -> keys.add(e.getCode()));
        scene.setOnKeyReleased(e -> {
            keys.remove(e.getCode());
            if (e.getCode() == KeyCode.SHIFT) {
                SPRINT = 1;
                SPEED = 0.25;
            }
        });

        AnimationTimer loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                hitbox.setLayoutY(imageView.getLayoutY());
                hitbox.setLayoutX(imageView.getLayoutX());
                if (keys.contains(KeyCode.W))
                    imageView.setLayoutY(imageView.getLayoutY() - SPEED);
                if (keys.contains(KeyCode.S))
                    imageView.setLayoutY(imageView.getLayoutY() + SPEED);
                if (keys.contains(KeyCode.A)) {
                    imageView.setLayoutX(imageView.getLayoutX() - SPEED);
                    imageView.setScaleX(-SCALEX);
                }
                if (keys.contains(KeyCode.D)) {
                    imageView.setLayoutX(imageView.getLayoutX() + SPEED);
                    imageView.setScaleX(SCALEX);
                }
                if (keys.contains(KeyCode.SHIFT))
                    SPEED = Math.max(SPRINT -= 0.0075, 0.25);
                collision(hitbox, wall);
            }
        };
        loop.start();
    }

    public void collision(Rectangle hitwall, Rectangle wall) {
        if (hitwall.getBoundsInParent().intersects(
                wall.getBoundsInParent()))
            System.out.println("Colliding...");
    }
}