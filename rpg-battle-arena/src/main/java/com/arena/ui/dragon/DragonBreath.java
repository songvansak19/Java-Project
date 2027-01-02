package com.arena.ui.dragon;

import com.arena.ui.BattleView;
import com.arena.ui.effect.CircleWarning;

// The Dragon's fire: wait -> a circle follows the hero -> the circle locks -> fire -> close the mouth.
// The burning circle moves after the hero, but slower than the hero walks.
// An angry Dragon reaches farther, and makes two bigger circles in a row.
// Only the circle hurts, not the stream of fire between the mouth and the circle.
public class DragonBreath {
    // How far it can start a fire, in pixels. DragonLeap lands this far from the hero.
    public static final double RANGE = 250;
    public static final double ANGRY_RANGE = 350;

    private final double FIRST_WAIT = 1.5; // seconds
    private final double WAIT = 4;
    private final double ANGRY_WAIT = 2.8;
    private final double CHASE_SPEED = 80; // pixels per second, while it burns. The hero walks 100.
    private final double HEAD_TIME = 0.2; // before the fire, the head comes forward
    private final double FIRE_TIME = 1;
    private final double CLOSE_TIME = 0.4; // no damage anymore
    private final double DAMAGE_DELAY = 0.25; // 4 hits in one second
    private final int DAMAGE = 15;
    private final int ANGRY_DAMAGE = 10; // less, because there are two circles

    // These get bigger when it is angry
    private double warningTime = 1.3; // from the start until the fire
    private double lockTime = 0.8; // the circle stops this long before the fire
    private double range = RANGE;
    private double radius = 74.5;

    private double waitTime = FIRST_WAIT;
    private double time = 0; // seconds since the circle appeared
    private double damageTimer = 0;
    private double targetX, targetY; // the middle of the circle
    private double closeTimeLeft = 0;
    private int circlesLeft = 0; // after the current one
    private boolean isActive = false;
    private boolean isAngry = false;

    private CircleWarning warning = new CircleWarning(radius);

    // From now on: wait less, reach farther, and make two bigger circles
    public void becomeAngry() {
        isAngry = true;
        range = ANGRY_RANGE;
        radius = 99.5;
        warningTime = 1.6; // more time, because the way out is longer
        lockTime = 1.05;
        warning.setRadius(radius);
        waitTime = Math.min(waitTime, ANGRY_WAIT);
    }

    public void updateWait(double dt) {
        waitTime -= dt;
    }

    // Ready when it can reach the hero. Not when the hero is near: then it bites or uses its tail.
    public boolean canStart(DragonEntity dragon, BattleView battleView) {
        return waitTime <= 0 && !dragon.isNear(battleView) && dragon.getHeroDistance(battleView) <= range
                && dragon.canSeeHero(battleView);
    }

    public void start(BattleView battleView) {
        isActive = true;
        circlesLeft = isAngry ? 1 : 0;
        startCircle(battleView);
    }

    private void startCircle(BattleView battleView) {
        time = 0;
        damageTimer = DAMAGE_DELAY;
        targetX = battleView.getHeroEntity().getCenterX();
        targetY = battleView.getHeroEntity().getCenterY();
    }

    public void stop() {
        isActive = false;
        closeTimeLeft = 0;
        waitTime = isAngry ? ANGRY_WAIT : WAIT;
        warning.hide();
    }

    public void update(double dt, DragonEntity dragon, BattleView battleView) {
        if (isClosing()) {
            closeTimeLeft -= dt;
            if (Math.random() < 30 * dt) // about 30 clouds per second
                battleView.getDragonFire().addSmoke(dragon.getMouthX(), dragon.getMouthY());
            if (closeTimeLeft <= 0)
                stop();
            return;
        }

        // A hero behind a wall can't be followed
        if (time < warningTime - lockTime && dragon.canSeeHero(battleView)) {
            targetX = battleView.getHeroEntity().getCenterX();
            targetY = battleView.getHeroEntity().getCenterY();
        } else if (isFiring() && dragon.canSeeHero(battleView)) {
            chaseHero(dt, battleView);
        }
        time += dt;
        if (isFiring())
            warning.hide(); // now the flames show the circle
        else
            warning.draw(targetX, targetY, time, time / warningTime, time >= warningTime - lockTime);

        if (isFiring()) {
            battleView.getDragonFire().addStream(dragon.getMouthX(), dragon.getMouthY(), targetX, targetY, 1, dt);
            battleView.getFloorFire().addFlames(targetX, targetY, radius, dt);
            battleView.shakeScreen(2, 0.1); // again and again, so it shakes as long as the fire
            damageTimer -= dt;
            if (damageTimer <= 0) {
                damageTimer += DAMAGE_DELAY;
                if (isInCircle(battleView))
                    battleView.getHero().takeDamage(isAngry ? ANGRY_DAMAGE : DAMAGE);
            }
        }
        if (time >= warningTime + FIRE_TIME + 0.05) // a bit longer, so the 4th hit always counts
            finishCircle(dragon, battleView);
    }

    // Move the burning circle to the hero
    private void chaseHero(double dt, BattleView battleView) {
        double wayX = battleView.getHeroEntity().getCenterX() - targetX;
        double wayY = battleView.getHeroEntity().getCenterY() - targetY;
        double distance = Math.hypot(wayX, wayY);
        double step = Math.min(CHASE_SPEED * dt, distance);
        if (distance > 0) {
            targetX += wayX / distance * step;
            targetY += wayY / distance * step;
        }
    }

    // Make the second circle, or close the mouth. Running far away doesn't stop the second circle.
    private void finishCircle(DragonEntity dragon, BattleView battleView) {
        if (circlesLeft > 0 && !dragon.isNear(battleView) && dragon.canSeeHero(battleView)) {
            circlesLeft--;
            startCircle(battleView);
        } else {
            warning.hide();
            closeTimeLeft = CLOSE_TIME;
        }
    }

    private boolean isInCircle(BattleView battleView) {
        return Math.hypot(battleView.getHeroEntity().getCenterX() - targetX,
                battleView.getHeroEntity().getCenterY() - targetY) <= radius;
    }

    // True from the first warning until the mouth is closed
    public boolean isActive() {
        return isActive;
    }

    public boolean isFiring() {
        return isActive && !isClosing() && time >= warningTime;
    }

    public boolean isClosing() {
        return closeTimeLeft > 0;
    }

    // Which of the 6 "Aim" pictures to show before the fire
    public int getAimFrame() {
        double backTime = warningTime - HEAD_TIME;
        if (time < backTime)
            return (int) (time / backTime * 4); // 0 to 3: the head goes back
        return time < backTime + HEAD_TIME / 2 ? 4 : 5; // the head comes forward
    }

    public double getTargetX() {
        return targetX;
    }

    public double getTargetY() {
        return targetY;
    }

    public CircleWarning getWarning() {
        return warning;
    }
}
