package com.arena.ui.monster;

import com.arena.ui.BattleView;
import com.arena.ui.effect.DashWarning;

// The Vampire's special skill: wait -> pause and aim -> dash
public class VampireDash {
    private final double FIRST_WAIT = 3; // seconds
    private final double WAIT = 5;
    private final double PAUSE = 1;
    private final double LOCK_TIME = 0.3; // stops aiming this long before the dash
    private final double START_RANGE = 300; // pixels
    private final double MAX_LENGTH = 350;
    private final double SPEED = 600; // pixels per second

    private double waitTime = FIRST_WAIT;
    private double pauseTime = 0;
    private double angle = 0;
    private double distanceLeft = 0; // how far it can still dash
    private boolean isPausing = false;
    private boolean isDashing = false;

    // Red arrow on the floor that shows where the dash will go
    private DashWarning warning = new DashWarning(MAX_LENGTH, 20); // as wide as the Vampire

    public void updateWait(double dt) {
        waitTime -= dt;
    }

    // Ready when the hero is near and no wall is in between
    public boolean canStart(MonsterEntity vampire, BattleView battleView) {
        double distance = getHeroDistance(vampire, battleView);
        if (waitTime > 0 || distance > START_RANGE)
            return false;
        aim(vampire, battleView);
        return distanceLeft >= distance - 20; // close enough to touch a hero who stands at a wall
    }

    public void start() {
        isPausing = true;
        pauseTime = PAUSE;
        warning.show();
    }

    public void stop() {
        isPausing = false;
        isDashing = false;
        waitTime = WAIT;
        warning.hide();
    }

    public void update(double dt, MonsterEntity vampire, BattleView battleView) {
        if (isPausing) {
            if (pauseTime > LOCK_TIME)
                aim(vampire, battleView);
            pauseTime -= dt;
            drawWarning(vampire);
            if (pauseTime <= 0) {
                isPausing = false;
                isDashing = true;
                warning.hide();
            }
        } else if (isDashing) {
            double step = Math.min(SPEED * dt, distanceLeft);
            distanceLeft -= step;
            vampire.moveTo(vampire.getX() + Math.cos(angle) * step, vampire.getY() + Math.sin(angle) * step);

            if (vampire.isTouchingHero(battleView)) {
                vampire.hitHeroWithDash(battleView);
                stop();
            } else if (distanceLeft <= 0) {
                stop();
            }
        }
    }

    // Point at the hero and measure how far the dash can go before a wall
    private void aim(MonsterEntity vampire, BattleView battleView) {
        double x = vampire.getX();
        double y = vampire.getY();
        angle = Math.atan2(battleView.getHeroEntity().getY() - y, battleView.getHeroEntity().getX() - x);

        final double STEP = 5;
        distanceLeft = 0;
        while (distanceLeft < MAX_LENGTH && !vampire.hitsWall(battleView, x + Math.cos(angle) * (distanceLeft + STEP),
                y + Math.sin(angle) * (distanceLeft + STEP))) {
            distanceLeft += STEP;
        }
    }

    private void drawWarning(MonsterEntity vampire) {
        double time = PAUSE - pauseTime;
        // The middle of the Vampire is 100 pixels from its corner
        warning.draw(vampire.getX() + 100, vampire.getY() + 100, angle, distanceLeft, time, time / PAUSE,
                pauseTime <= LOCK_TIME);
    }

    private double getHeroDistance(MonsterEntity vampire, BattleView battleView) {
        return Math.hypot(battleView.getHeroEntity().getX() - vampire.getX(),
                battleView.getHeroEntity().getY() - vampire.getY());
    }

    // True while pausing or dashing
    public boolean isActive() {
        return isPausing || isDashing;
    }

    public boolean isPausing() {
        return isPausing;
    }

    public boolean isFacingLeft() {
        return Math.cos(angle) < 0;
    }

    public DashWarning getWarning() {
        return warning;
    }
}
