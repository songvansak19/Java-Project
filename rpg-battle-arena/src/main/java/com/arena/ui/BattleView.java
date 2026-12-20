package com.arena.ui;

import java.util.ArrayList;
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
    private final double SCALEX = 1.5;
    private final double SCALEY = 1.5;
    private double SPEED = 0.25;
    private double SPRINT = 1;
    private ImageView imageView;
    private Rectangle hitbox;
    private Rectangle wall;

    private ArrayList<Rectangle2D> idleFrames;
    private int frameIndex = 0;
    private long lastTimer = 0;

    public BattleView() {
        Image idleImage = new Image("assets/heroes/Soldier_Idle.png");
        imageView = new ImageView(idleImage);

        idleFrames = getAnimationFrames("assets/heroes/Soldier_Idle.png");
        imageView.setViewport(idleFrames.get(frameIndex));

        imageView.setScaleX(SCALEX);
        imageView.setScaleY(SCALEY);
        imageView.setLayoutX(100);
        imageView.setLayoutY(100);
        imageView.setSmooth(false);
        

        hitbox = new Rectangle(35, 32.5, 30, 35);
        hitbox.setFill(Color.TRANSPARENT);
        hitbox.setStroke(Color.RED);

        wall = new Rectangle(400, 300, 50, 400);

        getChildren().add(hitbox);
        getChildren().add(wall);
        getChildren().add(imageView);
    }

    public ArrayList<Rectangle2D> getAnimationFrames(String path) {
        int x = 100;
        Image image = new Image(path);
        
        ArrayList<Rectangle2D> frames = new ArrayList<>();
        for (int i = 0; i < (int) image.getWidth() / 100; i ++) {
            Rectangle2D frame = new Rectangle2D(x * i, 0, 100, 100);
            frames.add(frame);
        }
        return frames;
    }

    public void update(Scene scene) {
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
                if (now - lastTimer >= 100_000_000L) {
                    frameIndex ++;
                    if (frameIndex >= idleFrames.size())
                        frameIndex = 0;
                    imageView.setViewport(idleFrames.get(frameIndex));
                    lastTimer = now;
                }

                double oldX = imageView.getLayoutX();
                double oldY = imageView.getLayoutY();

                if (keys.contains(KeyCode.W))
                    imageView.setLayoutY(imageView.getLayoutY() - SPEED);
                if (keys.contains(KeyCode.S))
                    imageView.setLayoutY(imageView.getLayoutY() + SPEED);
                hitbox.setLayoutY(imageView.getLayoutY());
                if (isCollision(hitbox, wall)) {
                    imageView.setLayoutY(oldY);
                    hitbox.setLayoutY(oldY);
                }

                if (keys.contains(KeyCode.A)) {
                    imageView.setLayoutX(imageView.getLayoutX() - SPEED);
                    imageView.setScaleX(-SCALEX);
                }
                if (keys.contains(KeyCode.D)) {
                    imageView.setLayoutX(imageView.getLayoutX() + SPEED);
                    imageView.setScaleX(SCALEX);
                }
                hitbox.setLayoutX(imageView.getLayoutX());
                if (isCollision(hitbox, wall)) {
                    imageView.setLayoutX(oldX);
                    hitbox.setLayoutX(oldX);
                }

                if (keys.contains(KeyCode.SHIFT))
                    SPEED = Math.max(SPRINT -= 0.0075, 0.25);
            }
        };
        loop.start();
    }

    public boolean isCollision(Rectangle hitwall, Rectangle wall) {
        if (hitwall.getBoundsInParent().intersects(wall.getBoundsInParent()))
            return true;
        return false;
    }
}