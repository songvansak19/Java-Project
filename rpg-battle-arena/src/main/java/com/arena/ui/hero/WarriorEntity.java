package com.arena.ui.hero;

import com.arena.model.Character;
import com.arena.ui.BattleView;
import com.arena.ui.effect.SlamEffect;
import com.arena.ui.monster.MonsterEntity;

import javafx.geometry.Bounds;

// The Warrior in the arena: swings a sword, and slams the ground with Q (Power Strike)
public class WarriorEntity extends HeroEntity {
    private final double POWER_STRIKE_COST = 60;
    private final double SLAM_RADIUS = 125; // 2.5 tiles in every direction
    private final int SLAM_FRAME = 5; // the picture where the Warrior hits the ground
    private SlamEffect slamEffect = new SlamEffect(SLAM_RADIUS);

    public WarriorEntity(Character data, BattleView battleView) {
        super(data, battleView, 1);
        final double SIZE = 200;
        addAnimation("idle", "Soldier_Idle.png", SIZE);
        addAnimation("walk", "Soldier_Walk.png", SIZE);
        addAnimation("attack", "Soldier_Attack01.png", SIZE);
        addAnimation("special", "Soldier_Slam.png", SIZE);
        addAnimation("death", "Soldier_Death.png", SIZE);
        animator.switchAnimation("idle", true);
    }

    @Override
    public void addToPane() {
        super.addToPane();
        battleView.getChildren().add(1, slamEffect.getGroup()); // on the floor, under everyone
    }

    @Override
    protected void tryAttack() {
        if (canAttack()) // the sword is free
            startAttack("attack", false);
    }

    @Override
    protected void trySpecialAttack() {
        if (!canAttack() || !attackStamina.use(POWER_STRIKE_COST))
            return;
        startAttack("special", true);
        movement.stopDash();
        slamEffect.showReach(getCenterX(), getCenterY());
    }

    // True during the whole Power Strike: the Warrior can't walk or dash
    private boolean isSlamming() {
        return isAttack && isSpecial;
    }

    @Override
    protected boolean canMove() {
        return !isSlamming();
    }

    // The monsters check this, and take the sword damage themselves
    @Override
    public boolean isSwinging() {
        int frame = animator.getFrameIndex();
        return isAttack && !isSpecial && (frame == 3 || frame == 4);
    }

    // The Warrior lands and hits every monster in the circle
    @Override
    protected void updateAttack() {
        if (!isSlamming() || hasShot || animator.getFrameIndex() != SLAM_FRAME)
            return;

        hasShot = true;
        slamEffect.start();
        battleView.shakeScreen(7, 0.3);
        for (MonsterEntity monster : battleView.getMonsters()) {
            if (monster.canBeHit() && isInSlam(monster, SLAM_RADIUS)) {
                data.specialAttack(monster.getData());
                monster.showHit();
                data.heal(); // 10 HP for each monster, up to full health
            }
        }
    }

    // From two pictures before the hit on
    @Override
    public boolean isAboutToHit(MonsterEntity monster) {
        int frame = animator.getFrameIndex();
        if (isSlamming())
            return frame >= SLAM_FRAME - 2 && frame < SLAM_FRAME
                    && isInSlam(monster, SLAM_RADIUS + 20); // he may still walk closer
        return isAttack && frame >= 1 && frame <= 4
                && getAttackHitbox().getBoundsInParent().intersects(monster.getHitbox().getBoundsInParent());
    }

    // True if the closest point of the monster is inside the circle
    private boolean isInSlam(MonsterEntity monster, double radius) {
        Bounds body = monster.getHitbox().getBoundsInParent();
        double closestX = Math.max(body.getMinX(), Math.min(getCenterX(), body.getMaxX()));
        double closestY = Math.max(body.getMinY(), Math.min(getCenterY(), body.getMaxY()));
        return Math.hypot(closestX - getCenterX(), closestY - getCenterY()) <= radius;
    }

    @Override
    protected void updateEffects(double dt) {
        if (!isSlamming())
            slamEffect.cancel();
        slamEffect.update(dt);
    }

    @Override
    protected String getAttackName() {
        return "Power Strike (Q)";
    }

    @Override
    protected long getFrameTime() {
        return isSlamming() ? 95 : 100; // the 10 pictures of the slam take about 1 second
    }
}
