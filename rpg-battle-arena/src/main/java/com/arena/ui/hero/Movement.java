package com.arena.ui.hero;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.shape.Rectangle;

public class Movement {
    private Set<KeyCode> keys = new HashSet<>();
    private ImageView imageView;
    private Rectangle hitbox;
    private Rectangle attackHitbox;
    private ArrayList<Rectangle> walls;

    private final double BASE_SPEED = 100;
    private final double SLOW_SPEED = 40; // in the flames of the Frostfire Knight
    private double walkSpeed = BASE_SPEED;
    private double speed = BASE_SPEED;

    private final double BASE_SPRINT = 1500;
    private double sprint = BASE_SPRINT;

    private final double SCALEX;

    private boolean isDashing = false;
    private double attackAngle = 0;
    private final double ATTACK_RADIUS = 35;

    private ProgressBar heroHpBar;

    public Movement(ImageView imageView, double SCALEX, Rectangle hitbox, Rectangle attackHitbox,
            ArrayList<Rectangle> walls, ProgressBar heroHpBar) {
        this.imageView = imageView;
        this.SCALEX = SCALEX;
        this.hitbox = hitbox;
        this.attackHitbox = attackHitbox;
        this.walls = walls;
        this.heroHpBar = heroHpBar;
    }

    public boolean isCollision(Rectangle hitbox) {
        for (Rectangle w : walls) {
            if (w.getBoundsInParent().intersects(hitbox.getBoundsInParent()))
                return true;
        }
        return false;
    }

    public void setMousePos(double X, double Y) {
        double centerX = imageView.getLayoutX() + 100;
        imageView.setScaleX(X < centerX ? -SCALEX : SCALEX);
        double centerY = imageView.getLayoutY() + 100;
        attackAngle = Math.atan2(Y - centerY, X - centerX);
        updateAttackHitboxPosition();
    }

    private void updateAttackHitboxPosition() {
        double centerX = imageView.getLayoutX() + 100;
        double centerY = imageView.getLayoutY() + 100;
        double hitX = centerX + Math.cos(attackAngle) * ATTACK_RADIUS - (attackHitbox.getWidth() / 2.0);
        double hitY = centerY + Math.sin(attackAngle) * ATTACK_RADIUS - (attackHitbox.getHeight() / 2.0);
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
        heroHpBar.setLayoutY(imageView.getLayoutY() + 50);
        if (isCollision(hitbox)) {
            imageView.setLayoutY(oldY);
            hitbox.setLayoutY(oldY);
            heroHpBar.setLayoutY(oldY + 50);
        }

        // X direction
        if (keys.contains(KeyCode.A)) {
            imageView.setLayoutX(imageView.getLayoutX() - speed * dt);
            if (!isAttack)
                imageView.setScaleX(-SCALEX);
        }
        if (keys.contains(KeyCode.D)) {
            imageView.setLayoutX(imageView.getLayoutX() + speed * dt);
            if (!isAttack)
                imageView.setScaleX(SCALEX);
        }
        hitbox.setLayoutX(imageView.getLayoutX());
        heroHpBar.setLayoutX(imageView.getLayoutX() + 60);
        if (isCollision(hitbox)) {
            imageView.setLayoutX(oldX);
            hitbox.setLayoutX(oldX);
            heroHpBar.setLayoutX(oldX + 60);
        }

        if (isDashing) {
            speed = Math.max(sprint -= 10000 * dt, walkSpeed);
            if (sprint <= 0) {
                sprint = BASE_SPRINT;
                speed = walkSpeed;
                isDashing = false;
            }
        }

        updateAttackHitboxPosition();
    }

    public double getAttackAngle() {
        return attackAngle;
    }

    public Set<KeyCode> getKeys() {
        return keys;
    }

    public void startDash() {
        isDashing = true;
    }

    // End the dash early (used when the hero is stunned)
    public void stopDash() {
        isDashing = false;
        sprint = BASE_SPRINT;
        speed = walkSpeed;
    }

    // Only walking gets slow, a dash is as fast as always
    public void setSlow(boolean isSlow) {
        walkSpeed = isSlow ? SLOW_SPEED : BASE_SPEED;
        if (!isDashing)
            speed = walkSpeed;
    }

    public boolean isDashing() {
        return isDashing;
    }
}
