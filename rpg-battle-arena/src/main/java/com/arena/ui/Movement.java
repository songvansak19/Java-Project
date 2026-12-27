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
    private Rectangle attackHitbox;
    private ArrayList<Rectangle> walls;

    private final double BASE_SPEED = 200;
    private double speed = BASE_SPEED;

    private final double BASE_SPRINT = 1500;
    private double sprint = BASE_SPRINT;

    private final double SCALEX;

    private boolean isShift = false;
    private double attackAngle = 0;
    private final double ATTACK_RADIUS = 35;

    public Movement(ImageView imageView, double SCALEX, Rectangle hitbox, Rectangle attackHitbox,
            ArrayList<Rectangle> walls) {
        this.imageView = imageView;
        this.SCALEX = SCALEX;
        this.hitbox = hitbox;
        this.attackHitbox = attackHitbox;
        this.walls = walls;
    }

    public boolean isCollision(Rectangle hitbox) {
        for (Rectangle w : walls) {
            if (w.getBoundsInParent().intersects(hitbox.getBoundsInParent()))
                return true;
        }
        return false;
    }

    public void setMousePos(double X, double Y) {
        double px = imageView.getLayoutX() + 100;
        imageView.setScaleX(X < px ? -SCALEX : SCALEX);
        double py = imageView.getLayoutY() + 100;
        attackAngle = Math.atan2(Y - py, X - px);
        updateAttackHitboxPosition();
    }
    
    private void updateAttackHitboxPosition() {
        double px = imageView.getLayoutX() + 100;
        double py = imageView.getLayoutY() + 100;
        double hitX = px + Math.cos(attackAngle) * ATTACK_RADIUS - (attackHitbox.getWidth() / 2.0);
        double hitY = py + Math.sin(attackAngle) * ATTACK_RADIUS - (attackHitbox.getHeight() / 2.0);
        attackHitbox.setLayoutX(hitX);
        attackHitbox.setLayoutY(hitY);
        attackHitbox.setRotate(Math.toDegrees(attackAngle));
    }

    public void update(double dt, boolean isAttack) {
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
            if (!isAttack) imageView.setScaleX(-SCALEX);
        }
        if (keys.contains(KeyCode.D)) {
            imageView.setLayoutX(imageView.getLayoutX() + speed * dt);
            if (!isAttack) imageView.setScaleX(SCALEX);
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

        updateAttackHitboxPosition();
    }

    public Set<KeyCode> getKeys() {
        return keys;
    }

    public void isShift() {
        isShift = true;
    }

    public boolean getShift() {
        return isShift;
    }
}
