package com.arena.ui;

import java.util.List;

import javafx.scene.layout.Pane;

// The fireball that the Dragon shoots in the air while it leaps away:
// a circle follows the hero -> the circle locks -> the fireball flies to the circle -> it explodes.
// Only the explosion in the circle hurts. The fireball flies over walls and other monsters.
public class DragonFireBall {
    // Seconds since the take-off
    private final double LOCK_TIME = 0.15;
    private final double SHOOT_TIME = 0.4; // the top of the jump
    private final double EXPLODE_TIME = 1;

    private final double MIN_SPEED = 200; // pixels per second
    private final double RADIUS = 62; // pixels
    private final int DAMAGE = 20;

    private double time = 0;
    private double shotTime = 0; // when it shot
    private double targetX, targetY; // the middle of the circle
    private boolean isActive = false;
    private FireBall fireBall; // null before the shot

    private CircleWarning warning = new CircleWarning(RADIUS);

    public void start() {
        isActive = true;
        time = 0;
    }

    // Also used when the Dragon or the hero dies
    public void stop(Pane pane) {
        isActive = false;
        warning.hide();
        if (fireBall != null)
            fireBall.removeFromPane(pane);
        fireBall = null;
    }

    // Called every frame, also after the Dragon has landed, because the fireball still flies then
    public void update(long now, double dt, DragonEntity dragon, BattleView battleView) {
        if (!isActive)
            return;
        if (battleView.isDead()) {
            stop(battleView);
            return;
        }

        if (time < LOCK_TIME) {
            targetX = battleView.getHeroEntity().getCenterX();
            targetY = battleView.getHeroEntity().getCenterY();
        }
        time += dt;
        warning.draw(targetX, targetY, time, Math.min(time / EXPLODE_TIME, 1), time >= LOCK_TIME);

        if (fireBall != null) {
            fireBall.update(now, dt, List.of(), List.of(), battleView.getHero()); // no walls, no monsters
            battleView.getFireParticles().addTrail(fireBall, dt);
        } else if (time >= SHOOT_TIME && getSpeed(dragon) >= MIN_SPEED) {
            shoot(dragon, battleView);
        }
        if (time >= EXPLODE_TIME)
            explode(battleView);
    }

    // Just fast enough to arrive in time. When the Dragon flies over the hero, this is very slow at first,
    // so it waits until it is farther away.
    private double getSpeed(DragonEntity dragon) {
        return Math.hypot(targetX - dragon.getMouthX(), targetY - dragon.getMouthY()) / (EXPLODE_TIME - time);
    }

    // From the mouth to the circle
    private void shoot(DragonEntity dragon, BattleView battleView) {
        double angle = Math.atan2(targetY - dragon.getMouthY(), targetX - dragon.getMouthX());
        fireBall = new FireBall(dragon.getMouthX(), dragon.getMouthY(), angle, FireBallType.DRAGON, getSpeed(dragon));
        fireBall.addToPane(battleView);
        shotTime = time;
        battleView.shakeScreen(3, 0.15);
    }

    private void explode(BattleView battleView) {
        battleView.getDragonFire().addFireBlast(targetX, targetY, RADIUS);
        battleView.shakeScreen(7, 0.3);
        double distance = Math.hypot(battleView.getHeroEntity().getCenterX() - targetX,
                battleView.getHeroEntity().getCenterY() - targetY);
        if (distance <= RADIUS)
            battleView.getHero().takeDamage(DAMAGE);
        stop(battleView);
    }

    // True from the circle until the explosion
    public boolean isActive() {
        return isActive;
    }

    public boolean isFlying() {
        return fireBall != null;
    }

    // For a moment after the shot, the mouth is still open
    public boolean isMouthOpen() {
        return isFlying() && time < shotTime + 0.18;
    }

    public CircleWarning getWarning() {
        return warning;
    }
}
