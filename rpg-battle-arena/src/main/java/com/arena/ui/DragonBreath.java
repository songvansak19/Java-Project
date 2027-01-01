package com.arena.ui;

// The Dragon's fire: wait -> a circle follows the hero -> the circle locks -> fire -> close the mouth.
// An angry Dragon makes two circles in a row.
// Only the circle hurts, not the stream of fire between the mouth and the circle.
public class DragonBreath {
    private final double FIRST_WAIT = 1.5; // seconds
    private final double WAIT = 4;
    private final double ANGRY_WAIT = 2.8;
    private final double FOLLOW_TIME = 0.4; // the circle follows the hero
    private final double WARNING_TIME = 1.3; // from the start until the fire
    private final double HEAD_TIME = 1.1; // until now it pulls its head back, then the head comes forward
    private final double FIRE_TIME = 1;
    private final double CLOSE_TIME = 0.4; // no damage anymore
    private final double DAMAGE_DELAY = 0.25; // 4 hits in one second
    private final int DAMAGE = 15;
    private final int ANGRY_DAMAGE = 10; // less, because there are two circles
    private final double START_RANGE = 250; // pixels
    private final double RADIUS = 74.5;

    private double waitTime = FIRST_WAIT;
    private double time = 0; // seconds since the circle appeared
    private double damageTimer = 0;
    private double targetX, targetY; // the middle of the circle
    private double closeTimeLeft = 0;
    private int circlesLeft = 0; // after the current one
    private boolean isActive = false;
    private boolean isAngry = false;

    private CircleWarning warning = new CircleWarning(RADIUS);

    // From now on: wait less, and make two circles
    public void becomeAngry() {
        isAngry = true;
        waitTime = Math.min(waitTime, ANGRY_WAIT);
    }

    public void updateWait(double dt) {
        waitTime -= dt;
    }

    // Ready when the hero is near and no wall is in between
    public boolean canStart(DragonEntity dragon, BattleView battleView) {
        return waitTime <= 0 && canReachHero(dragon, battleView);
    }

    private boolean canReachHero(DragonEntity dragon, BattleView battleView) {
        double distance = Math.hypot(battleView.getHeroEntity().getCenterX() - dragon.getCenterX(),
                battleView.getHeroEntity().getCenterY() - dragon.getCenterY());
        return distance <= START_RANGE && canSeeHero(dragon, battleView);
    }

    public void start() {
        isActive = true;
        circlesLeft = isAngry ? 1 : 0;
        startCircle();
    }

    private void startCircle() {
        time = 0;
        damageTimer = DAMAGE_DELAY;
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
        if (time < FOLLOW_TIME && canSeeHero(dragon, battleView)) {
            targetX = battleView.getHeroEntity().getCenterX();
            targetY = battleView.getHeroEntity().getCenterY();
        }
        time += dt;
        warning.draw(targetX, targetY, time, Math.min(time / WARNING_TIME, 1), time >= FOLLOW_TIME);

        if (isFiring()) {
            battleView.getDragonFire().addBreath(dragon.getMouthX(), dragon.getMouthY(), targetX, targetY,
                    RADIUS, dt);
            battleView.shakeScreen(2, 0.1); // again and again, so it shakes as long as the fire
            damageTimer -= dt;
            if (damageTimer <= 0) {
                damageTimer += DAMAGE_DELAY;
                if (isInCircle(battleView))
                    battleView.getHero().takeDamage(isAngry ? ANGRY_DAMAGE : DAMAGE);
            }
        }
        if (time >= WARNING_TIME + FIRE_TIME + 0.05) // a bit longer, so the 4th hit always counts
            finishCircle(dragon, battleView);
    }

    // Make the second circle, or close the mouth
    private void finishCircle(DragonEntity dragon, BattleView battleView) {
        if (circlesLeft > 0 && canReachHero(dragon, battleView)) {
            circlesLeft--;
            startCircle();
        } else {
            warning.hide();
            closeTimeLeft = CLOSE_TIME;
        }
    }

    private boolean isInCircle(BattleView battleView) {
        return Math.hypot(battleView.getHeroEntity().getCenterX() - targetX,
                battleView.getHeroEntity().getCenterY() - targetY) <= RADIUS;
    }

    // Walk along the line to the hero and look for walls
    private boolean canSeeHero(DragonEntity dragon, BattleView battleView) {
        final int STEPS = 30;
        final double SIZE = 10;
        for (int i = 0; i <= STEPS; i++) {
            double x = dragon.getX() + (battleView.getHeroEntity().getX() - dragon.getX()) * i / STEPS;
            double y = dragon.getY() + (battleView.getHeroEntity().getY() - dragon.getY()) * i / STEPS;
            if (battleView.hitsWall(x, y, SIZE, SIZE))
                return false;
        }
        return true;
    }

    // True from the first warning until the mouth is closed
    public boolean isActive() {
        return isActive;
    }

    public boolean isFiring() {
        return isActive && !isClosing() && time >= WARNING_TIME;
    }

    public boolean isClosing() {
        return closeTimeLeft > 0;
    }

    // Which of the 6 "Aim" pictures to show before the fire
    public int getAimFrame() {
        if (time < HEAD_TIME)
            return (int) (time / HEAD_TIME * 4); // 0 to 3: the head goes back
        return time < (HEAD_TIME + WARNING_TIME) / 2 ? 4 : 5; // the head comes forward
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
