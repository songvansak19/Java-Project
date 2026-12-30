package com.arena.ui;

import com.arena.model.Monster;

import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;

public class MonsterEntity {
    private Monster data;
    private ImageView imageView;
    private Animator animator;
    private Rectangle hitbox, attackHitbox;
    private ProgressBar hpBar;
    private boolean isAttack, isMonsSpecAttack, isDeath, takeDamge;

    private static final Image IDLE_IMG = new Image("assets/monsters/Orc_Idle.png", 0, 200, true, false);
    private static final Image WALK_IMG = new Image("assets/monsters/Orc_Walk.png", 0, 200, true, false);
    private static final Image ATTACK_IMG = new Image("assets/monsters/Orc_Attack01.png", 0, 200, true, false);
    private static final Image SPEC_ATTACK_IMG = new Image("assets/monsters/Orc_Attack02.png", 0, 200, true, false);
    private static final Image HURT_IMG = new Image("assets/monsters/Orc_Hurt.png", 0, 200, true, false);
    private static final Image DEATH_IMG = new Image("assets/monsters/Orc_Death.png", 0, 200, true, false);

    public MonsterEntity(Monster data) {
        this.data = data;

        imageView = new ImageView(IDLE_IMG);
        animator = new Animator(imageView);

        animator.addAnimation("idle", IDLE_IMG);
        animator.addAnimation("walk", WALK_IMG);
        animator.addAnimation("attack", ATTACK_IMG);
        animator.addAnimation("spec_attack", SPEC_ATTACK_IMG);
        animator.addAnimation("hurt", HURT_IMG);
        animator.addAnimation("death", DEATH_IMG);

    }

    MonsterEntity(Monster data, double spawnX, double spawnY) {
        this.data = data;
    }

    public void addToPane(Pane pane) {

    }

    public void removeFromePane() {

    }

    public void update(long now, double dt) {

    }

    public boolean isDead() {
        return isDeath && animator.isFinished();
    }
}
