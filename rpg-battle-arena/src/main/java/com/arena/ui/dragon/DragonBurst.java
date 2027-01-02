package com.arena.ui.dragon;

import com.arena.ui.BattleView;
import com.arena.ui.effect.CircleWarning;

// The short breath of the Dragon while it hovers in the air (see DragonLeap):
// a circle follows the hero -> the circle locks -> a strong stream of fire -> it hits the circle once.
// It comes from above, so it goes over walls.
// A hero who was near is stunned until the fire starts. Then the circle turns white, and only a quick dash helps.
public class DragonBurst {
    // Seconds since the take-off
    private final double LOCK_TIME = 0.15;
    private final double FIRE_TIME = 0.75;
    private final double ARRIVE_TIME = 1; // the fire needs 0.25 seconds from the mouth to the circle
    private final double HIT_TIME = 1.05;
    private final double END_TIME = 1.1;

    private final double RADIUS = 62; // pixels
    private final int DAMAGE = 20;

    private double time = 0;
    private double targetX, targetY; // the middle of the circle
    private boolean isActive = false;
    private boolean hasHit = false;
    private boolean stunsHero = false;

    private CircleWarning warning = new CircleWarning(RADIUS);

    public void start(boolean stunsHero, BattleView battleView) {
        this.stunsHero = stunsHero;
        if (stunsHero)
            battleView.getHeroEntity().stun(FIRE_TIME);
        warning.setWhite(false);
        isActive = true;
        hasHit = false;
        time = 0;
    }

    public void stop() {
        isActive = false;
        warning.hide();
    }

    public void update(double dt, DragonEntity dragon, BattleView battleView) {
        if (time < LOCK_TIME) {
            targetX = battleView.getHeroEntity().getCenterX();
            targetY = battleView.getHeroEntity().getCenterY();
        }
        time += dt;
        warning.setWhite(stunsHero && isFiring());
        if (hasHit)
            warning.hide();
        else
            warning.draw(targetX, targetY, time, Math.min(time / HIT_TIME, 1), time >= LOCK_TIME);

        if (isFiring()) {
            battleView.getDragonFire().addStream(dragon.getMouthX(), dragon.getMouthY(), targetX, targetY, 1.5, dt);
            if (time >= ARRIVE_TIME)
                battleView.getFloorFire().addFlames(targetX, targetY, RADIUS, dt);
            battleView.shakeScreen(3, 0.1); // again and again, so it shakes as long as the fire
        }
        if (time >= HIT_TIME && !hasHit)
            hit(battleView);
        if (time >= END_TIME)
            stop();
    }

    private void hit(BattleView battleView) {
        hasHit = true;
        warning.hide();
        battleView.getFloorFire().addFireBlast(targetX, targetY, RADIUS);
        battleView.shakeScreen(7, 0.3);
        double distance = Math.hypot(battleView.getHeroEntity().getCenterX() - targetX,
                battleView.getHeroEntity().getCenterY() - targetY);
        if (distance <= RADIUS)
            battleView.getHero().takeDamage(DAMAGE);
    }

    // True from the circle until the end of the fire
    public boolean isActive() {
        return isActive;
    }

    public boolean isFiring() {
        return isActive && time >= FIRE_TIME;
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
