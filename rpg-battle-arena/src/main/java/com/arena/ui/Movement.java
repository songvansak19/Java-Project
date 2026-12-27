package com.arena.ui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.shape.Rectangle;

public class Movement {
    private Set<KeyCode> keys = new HashSet<>();
    private ImageView imageView;
    private Rectangle hitbox;
    private ArrayList<Rectangle> walls;

    private final double BASE_SPEED = 200;
    private double speed = BASE_SPEED;

    private final double BASE_SPRINT = 1200;
    private double sprint = BASE_SPRINT;

    private final double SCALEX;

    private boolean isShift = false;

    public Movement(ImageView imageView, double SCALEX, Rectangle hitbox, ArrayList<Rectangle> walls) {
        this.imageView = imageView;
        this.SCALEX = SCALEX;
        this.hitbox = hitbox;
        this.walls = walls;
    }

    public boolean isCollision(Rectangle hitbox) {
        for (Rectangle w : walls) {
            if (w.getBoundsInParent().intersects(hitbox.getBoundsInParent()))
                return true;
        }
        return false;
    }

    public void update(double dt) {
        double oldX = imageView.getLayoutX();
        double oldY = imageView.getLayoutY();

        // Y direction
        if (keys.contains(KeyCode.W))
            imageView.setLayoutY(imageView.getLayoutY() - speed * dt);
        if (keys.contains(KeyCode.S))
            imageView.setLayoutY(imageView.getLayoutY() + speed * dt);
        hitbox.setLayoutY(imageView.getLayoutY());
        if (isCollision(hitbox)) {
            imageView.setLayoutY(oldY);
            hitbox.setLayoutY(oldY);
        }

        // X direction
        if (keys.contains(KeyCode.A)) {
            imageView.setLayoutX(imageView.getLayoutX() - speed * dt);
            imageView.setScaleX(-SCALEX);
        }
        if (keys.contains(KeyCode.D)) {
            imageView.setLayoutX(imageView.getLayoutX() + speed * dt);
            imageView.setScaleX(SCALEX);
        }
        hitbox.setLayoutX(imageView.getLayoutX());
        if (isCollision(hitbox)) {
            imageView.setLayoutX(oldX);
            hitbox.setLayoutX(oldX);
        }

        if (isShift) {
            speed = Math.max(sprint -= 10000 * dt, BASE_SPEED);
            if (sprint <= 0) {
                sprint = BASE_SPRINT;
                speed = BASE_SPEED;
                isShift = false;
            }
        }
    }

    public Set<KeyCode> getKeys() {
        return keys;
    }

    public void setShift() {
        isShift = true;
    }

    public boolean getShift() {
        return isShift;
    }
}
