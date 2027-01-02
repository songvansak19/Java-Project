package com.arena.ui.knight;

import com.arena.ui.BattleView;

import javafx.scene.image.ImageView;

// One piece of the crystal copy (see IceCopy): it spins away from the hero's attack, falls on the floor and melts
public class IceShard {
    private final double GRAVITY = 1200; // pixels per second, every second
    private final double LIFE_TIME = 0.9; // seconds
    private final double MELT_TIME = 0.3; // at the end

    private final ImageView imageView;
    private final double height;
    private double speedX, speedY; // pixels per second
    private final double turnSpeed; // degrees per second
    private final double floorY;
    private double time = 0;

    // imageView: its picture, where it starts. floorY: the floor under it. angle: where it flies, in radians.
    public IceShard(ImageView imageView, double floorY, double angle, BattleView battleView) {
        this.imageView = imageView;
        height = imageView.getFitHeight();
        battleView.getChildren().add(imageView);

        double direction = angle + random(-1, 1);
        double speed = random(80, 420);
        speedX = Math.cos(direction) * speed;
        speedY = Math.sin(direction) * speed * 0.5 - random(90, 380); // and up
        turnSpeed = random(-540, 540);
        // We look from the side: shards that fly down on the screen also land further down
        this.floorY = floorY + Math.sin(direction) * speed * 0.12 + random(-10, 12);
    }

    public void update(double dt, BattleView battleView) {
        time += dt;
        boolean isFlying = imageView.getLayoutY() + height < floorY || speedY < 0;
        if (isFlying) {
            speedY += GRAVITY * dt;
            imageView.setLayoutX(imageView.getLayoutX() + speedX * dt);
            imageView.setLayoutY(imageView.getLayoutY() + speedY * dt);
            imageView.setRotate(imageView.getRotate() + turnSpeed * dt);
        }
        imageView.setOpacity(Math.max(0, Math.min((LIFE_TIME - time) / MELT_TIME, 1)));
        if (isGone())
            battleView.getChildren().remove(imageView);
    }

    public boolean isGone() {
        return time >= LIFE_TIME;
    }

    private double random(double min, double max) {
        return min + Math.random() * (max - min);
    }
}
