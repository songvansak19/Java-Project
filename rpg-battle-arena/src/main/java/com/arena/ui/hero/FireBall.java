package com.arena.ui.hero;

import java.util.List;

import com.arena.model.Character;
import com.arena.model.Mage;
import com.arena.ui.BattleView;
import com.arena.ui.effect.Animator;
import com.arena.ui.monster.MonsterEntity;

import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class FireBall {
    private static final double SPEED = 350; // pixels per second

    private FireBallType type;
    private ImageView imageView;
    private Animator animator;
    private Rectangle hitbox;

    private double vx, vy;
    private boolean alive = true;

    // x, y is the center of the flame's head, angle is in radians (from Math.atan2)
    public FireBall(double x, double y, double angle, FireBallType type) {
        this.type = type;
        double size = type.getSize();
        double hitboxSize = size / 3;
        double headOffset = size / 4; // distance from sprite center to the flame's head

        vx = Math.cos(angle) * SPEED;
        vy = Math.sin(angle) * SPEED;

        imageView = new ImageView(type.getImage());
        imageView.setSmooth(false);
        imageView.setViewOrder(BattleView.FIREBALLS);
        imageView.setLayoutX(x - Math.cos(angle) * headOffset - size / 2);
        imageView.setLayoutY(y - Math.sin(angle) * headOffset - size / 2);
        // The sprite is drawn facing left, so turn it around
        imageView.setRotate(Math.toDegrees(angle) + 180);

        animator = new Animator(imageView);
        animator.addAnimation("fly", type.getImage());
        animator.switchAnimation("fly", true);

        hitbox = new Rectangle(hitboxSize, hitboxSize);
        hitbox.setFill(Color.TRANSPARENT);
        hitbox.setLayoutX(x - hitboxSize / 2);
        hitbox.setLayoutY(y - hitboxSize / 2);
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
            if (monster.canBeHit() && isTouching(monster.getHitbox())) {
                damage(monster, hero);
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

    private void damage(MonsterEntity monster, Character hero) {
        if (type == FireBallType.BIG) {
            hero.specialAttack(monster.getData());
        } else if (type == FireBallType.BLUE) {
            ((Mage) hero).blueAttack(monster.getData());
        } else {
            hero.attack(monster.getData());
        }
        monster.showHit();
    }

    private boolean isTouching(Rectangle other) {
        return hitbox.getBoundsInParent().intersects(other.getBoundsInParent());
    }

    // True if it touches this body in the next moment (in seconds), when the body doesn't move
    public boolean willHit(Rectangle body, double seconds) {
        final double STEP = 0.02; // seconds
        for (double time = 0; time <= seconds; time += STEP) {
            if (body.getBoundsInParent().intersects(hitbox.getLayoutX() + vx * time, hitbox.getLayoutY() + vy * time,
                    hitbox.getWidth(), hitbox.getHeight()))
                return true;
        }
        return false;
    }

    // It hits something that isn't a monster (see IceCopy)
    public void explode() {
        alive = false;
    }

    // The middle of the flame's head
    public double getX() {
        return hitbox.getLayoutX() + hitbox.getWidth() / 2;
    }

    public double getY() {
        return hitbox.getLayoutY() + hitbox.getHeight() / 2;
    }

    // The end of the flame, behind the head
    public double getTailX() {
        return getX() - vx * 0.08;
    }

    public double getTailY() {
        return getY() - vy * 0.08;
    }

    public FireBallType getType() {
        return type;
    }

    public boolean isAlive() {
        return alive;
    }
}
