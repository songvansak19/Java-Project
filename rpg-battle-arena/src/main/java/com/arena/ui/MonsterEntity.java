package com.arena.ui;

import com.arena.model.Character;
import com.arena.model.Monster;
import com.arena.model.Warrior;

import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class MonsterEntity {
    private Pane pane;

    private Monster data;
    private ImageView imageView;
    private Animator animator;
    private Rectangle hitbox, attackHitbox;
    private ProgressBar hpBar = new ProgressBar(1.0);
    private boolean isAttack, isSpecAttack, isDeath, takeDamge, isHeroTakeDamage;

    private final Image IDLE_IMG = new Image("assets/monsters/Orc_Idle.png", 0, 200, true, false);
    private final Image WALK_IMG = new Image("assets/monsters/Orc_Walk.png", 0, 200, true, false);
    private final Image ATTACK_IMG = new Image("assets/monsters/Orc_Attack01.png", 0, 200, true, false);
    private final Image SPEC_ATTACK_IMG = new Image("assets/monsters/Orc_Attack02.png", 0, 200, true, false);
    private final Image HURT_IMG = new Image("assets/monsters/Orc_Hurt.png", 0, 200, true, false);
    private final Image DEATH_IMG = new Image("assets/monsters/Orc_Death.png", 0, 200, true, false);

    private final double HITBOX_W = 30;
    private final double HITBOX_H = 40;

    private double SCALEX;

    private long lastTime = 0;
    private boolean isRemoved = false; // true after the body is gone from the map

    // Direction used to walk around a wall: -1, 1, or 0 when no wall is in the way
    private int sideX = 0;
    private int sideY = 0;

    public MonsterEntity(Monster data, double spawnX, double spawnY, double SCALEX, double SCALEY) {
        this.data = data;
        this.SCALEX = SCALEX;

        imageView = new ImageView(IDLE_IMG);
        animator = new Animator(imageView);

        imageView.setScaleX(SCALEX);
        imageView.setScaleY(SCALEY);
        imageView.setLayoutX(spawnX);
        imageView.setLayoutY(spawnY);
        imageView.setSmooth(false);

        hitbox = new Rectangle((200 - HITBOX_W) / 2.0, (200 - HITBOX_H) / 2.0, HITBOX_W, HITBOX_H);
        hitbox.setFill(Color.TRANSPARENT);

        attackHitbox = new Rectangle(HITBOX_W, HITBOX_H);
        attackHitbox.setFill(Color.TRANSPARENT);
        attackHitbox.setVisible(isAttack);

        hitbox.setLayoutX(imageView.getLayoutX());
        hitbox.setLayoutY(imageView.getLayoutY());

        hpBar.setLayoutX(imageView.getLayoutX() + 60);
        hpBar.setLayoutY(imageView.getLayoutY() + 50);
        hpBar.setPrefWidth(70);
        hpBar.setPrefSize(70, 10);
        hpBar.setStyle("-fx-border-width: 1px; -fx-accent: #c42e2e;");

        hpBar.setProgress((double) data.getHp() / data.getMaxHp());

        animator.addAnimation("idle", IDLE_IMG);
        animator.addAnimation("walk", WALK_IMG);
        animator.addAnimation("attack", ATTACK_IMG);
        animator.addAnimation("spec_attack", SPEC_ATTACK_IMG);
        animator.addAnimation("hurt", HURT_IMG);
        animator.addAnimation("death", DEATH_IMG);
        animator.switchAnimation("idle", false);
    }

    public void addToPane(Pane pane) {
        this.pane = pane;
        pane.getChildren().addAll(imageView, hitbox, attackHitbox, hpBar);
    }

    public void removeFromePane(long now) {
        // Keep the body on the floor for 3 seconds, then remove it
        if (isDeath && animator.isFinished() && now - lastTime >= 3_000_000_000L) {
            pane.getChildren().removeAll(imageView, hitbox, attackHitbox, hpBar);
            isRemoved = true;
        }
    }

    public void update(long now, double dt, Character hero, BattleView battleView) {
        animator.update(now);

        double dx = battleView.getImageView().getLayoutX() - imageView.getLayoutX();
        double dy = battleView.getImageView().getLayoutY() - imageView.getLayoutY();
        double dist = Math.hypot(dx, dy);

        final double ATTACK_RADIUS = 30;
        double px = imageView.getLayoutX() + 100;
        double py = imageView.getLayoutY() + 100;
        double attackAngle = Math.atan2(dy, dx);
        double hitX = px + Math.cos(attackAngle) * ATTACK_RADIUS - (attackHitbox.getWidth() / 2.0);
        double hitY = py + Math.sin(attackAngle) * ATTACK_RADIUS - (attackHitbox.getHeight() / 2.0);

        attackHitbox.setRotate(Math.toDegrees(attackAngle));

        // Monster attacking hero
        boolean activeHitFrame = (animator.getFrameIndex() == 3 || animator.getFrameIndex() == 4) && isAttack ? true
                : false;
        if (activeHitFrame && isAttack && !isHeroTakeDamage
                && attackHitbox.getBoundsInParent().intersects(battleView.getHitbox().getBoundsInParent())) {
            isSpecAttack = Math.random() < 0.3;
            if (isSpecAttack) {
                data.specialAttack(hero);
            } else data.attack(hero);
            isHeroTakeDamage = true;
        }
        if (!activeHitFrame)
            isHeroTakeDamage = false;

        // Mosnter taking damage & other states 
        boolean activeHeroHitFrame = (battleView.getHeroAnim().getFrameIndex() == 3 || battleView.getHeroAnim().getFrameIndex() == 4) && battleView.isAttack() ? true
                : false;
        if (data.getHp() <= 0) {
            removeFromePane(now);
            if (!isDeath) {
                lastTime = now;
                isDeath = true;
                isAttack = false;
                animator.switchAnimation("death", false);
            }
        } else if (battleView.isDeath()) {
            isAttack = false;
            // Walk loops forever, so stop it now. Other animations finish first.
            if ("walk".equals(animator.getCurrentName()) || animator.isFinished())
                animator.switchAnimation("idle", true);
        } else if (hero instanceof Warrior && activeHeroHitFrame // only the Warrior has a sword
                && battleView.getAttackHitbox().getBoundsInParent().intersects(hitbox.getBoundsInParent())) {
            animator.switchAnimation("hurt", false);
            isAttack = false;
            if (!takeDamge) {
                takeDamge = true;
                hero.attack(data);
                hpBar.setProgress((double) data.getHp() / data.getMaxHp());
            }
        } else if ("idle".equals(animator.getCurrentName()) && !animator.isFinished()) {
            // Just spawned: wait for the idle animation to finish
        } else if (isAttack) {
            if (animator.isFinished()) {
                isAttack = false;
            }
        } else if (dist <= 50) {
            isAttack = true;
            imageView.setScaleX(dx < 0 ? -SCALEX : SCALEX);
            attackHitbox.setLayoutX(hitX);
            attackHitbox.setLayoutY(hitY);
            attackHitbox.setRotate(Math.toDegrees(attackAngle));
            if (isSpecAttack) {
                animator.switchAnimation("spec_attack", false);
            } else {
                animator.switchAnimation("attack", false);
            }
        } else {
            if (animator.isFinished()) {
                animator.switchAnimation("walk", true);
            }
            if ("walk".equals(animator.getCurrentName()) || !isDeath) {
                walkToHero(dx, dy, dist, 75 * dt, battleView);
                hitbox.setLayoutX(imageView.getLayoutX());
                hitbox.setLayoutY(imageView.getLayoutY());
                hpBar.setLayoutX(imageView.getLayoutX() + 60);
                hpBar.setLayoutY(imageView.getLayoutY() + 50);
                imageView.setScaleX(dx < 0 ? -SCALEX : SCALEX);

                attackHitbox.setLayoutX(hitX);
                attackHitbox.setLayoutY(hitY);
                attackHitbox.setRotate(Math.toDegrees(attackAngle));
            } else animator.switchAnimation("idle", true);
        }
        if (!activeHeroHitFrame)
            takeDamge = false;
    }

    // Walk straight to the hero. If a wall is in the way, walk along it and around its end.
    private void walkToHero(double dx, double dy, double dist, double step, BattleView battleView) {
        double x = imageView.getLayoutX();
        double y = imageView.getLayoutY();
        int dirX = dx < 0 ? -1 : 1;
        int dirY = dy < 0 ? -1 : 1;

        // Look a few pixels ahead (always more than one step)
        final double LOOK_AHEAD = 4;
        double aheadX = x + dirX * LOOK_AHEAD;
        double aheadY = y + dirY * LOOK_AHEAD;

        double moveX = 0;
        double moveY = 0;
        if (battleView.hitsWall(x, aheadY)) { // wall above or below: walk left or right
            if (sideX == 0)
                sideX = dirX; // keep this side until the end of the wall
            sideY = 0;
            moveX = sideX * step;
        } else if (battleView.hitsWall(aheadX, y)) { // wall on the left or right: walk up or down
            if (sideY == 0)
                sideY = dirY;
            sideX = 0;
            moveY = sideY * step;
        } else if (battleView.hitsWall(aheadX, aheadY)) { // at a corner: turn around it
            if (sideY != 0)
                moveX = dirX * step;
            else
                moveY = dirY * step;
        } else { // the way is free
            sideX = 0;
            sideY = 0;
            moveX = (dx / dist) * step;
            moveY = (dy / dist) * step;
        }

        if (!battleView.hitsWall(x + moveX, y + moveY)) {
            imageView.setLayoutX(x + moveX);
            imageView.setLayoutY(y + moveY);
        }
    }

    // Called when the hero's special attack (e.g. fireball) hits this monster
    public void hitBySpecial(Character hero) {
        hero.specialAttack(data);
        hpBar.setProgress((double) data.getHp() / data.getMaxHp());
        isAttack = false;
        animator.switchAnimation("hurt", false);
    }

    // Getter methods
    public Rectangle getHitbox() {
        return hitbox;
    }

    public boolean isAlive() {
        return data.isAlive();
    }

    public boolean isDead() {
        return isRemoved;
    }

    public boolean getHeroTakeDamage() {
        return isHeroTakeDamage;
    }
}
