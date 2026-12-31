package com.arena.ui;

import java.util.List;

import com.arena.model.Character;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class FireBall {
    private static final double SIZE = 48;
    private static final double HITBOX_SIZE = 16;
    private static final double HEAD_OFFSET = 12; // distance from sprite center to the flame's head
    private static final double SPEED = 350; // pixels per second

    // Shared by every fireball so the file is only loaded once
    private static final Image FIRE_IMG = new Image("assets/heroes/Fire_Spell.png", 0, SIZE, true, false);

    private ImageView imageView;
    private Animator animator;
    private Rectangle hitbox;

    private double vx, vy;
    private boolean alive = true;

    // x, y is the center of the flame's head, angle is in radians (from Math.atan2)
    public FireBall(double x, double y, double angle) {
        vx = Math.cos(angle) * SPEED;
        vy = Math.sin(angle) * SPEED;

        imageView = new ImageView(FIRE_IMG);
        imageView.setSmooth(false);
        imageView.setLayoutX(x - Math.cos(angle) * HEAD_OFFSET - SIZE / 2.0);
        imageView.setLayoutY(y - Math.sin(angle) * HEAD_OFFSET - SIZE / 2.0);
        // The sprite is drawn facing left, so turn it around
        imageView.setRotate(Math.toDegrees(angle) + 180);

        animator = new Animator(imageView);
        animator.addAnimation("fly", FIRE_IMG);
        animator.switchAnimation("fly", true);

        hitbox = new Rectangle(HITBOX_SIZE, HITBOX_SIZE);
        hitbox.setFill(Color.TRANSPARENT);
        hitbox.setLayoutX(x - HITBOX_SIZE / 2.0);
        hitbox.setLayoutY(y - HITBOX_SIZE / 2.0);
    }

    public void addToPane(Pane pane) {
        pane.getChildren().addAll(imageView, hitbox);
    }

    public void removeFromPane(Pane pane) {
        pane.getChildren().removeAll(imageView, hitbox);
    }

    public void update(long now, double dt, List<Rectangle> walls, List<MonsterEntity> monsters, Character hero) {
        if (!alive)
            return;

        animator.update(now);

        imageView.setLayoutX(imageView.getLayoutX() + vx * dt);
        imageView.setLayoutY(imageView.getLayoutY() + vy * dt);
        hitbox.setLayoutX(hitbox.getLayoutX() + vx * dt);
        hitbox.setLayoutY(hitbox.getLayoutY() + vy * dt);

        // Damage only the first living monster it touches
        for (MonsterEntity monster : monsters) {
            if (monster.isAlive() && isTouching(monster.getHitbox())) {
                monster.hitBySpecial(hero);
                alive = false;
                return;
            }
        }

        for (Rectangle wall : walls) {
            if (isTouching(wall)) {
                alive = false;
                return;
            }
        }
    }

    private boolean isTouching(Rectangle other) {
        return hitbox.getBoundsInParent().intersects(other.getBoundsInParent());
    }

    public boolean isAlive() {
        return alive;
    }
}
