package com.arena.ui;

// The Dragon's fire: wait -> a circle follows the hero -> the circle locks -> fire.
// Only the circle hurts, not the stream of fire between the mouth and the circle.
public class DragonBreath {
    private final double FIRST_WAIT = 1.5; // seconds
    private final double WAIT = 4;
    private final double FOLLOW_TIME = 0.4; // the circle follows the hero
    private final double WARNING_TIME = 1.3; // from the start until the fire
    private final double FIRE_TIME = 1;
    private final double DAMAGE_DELAY = 0.25; // 4 hits in one second
    private final double START_RANGE = 250; // pixels
    private final double RADIUS = 74.5;

    private double waitTime = FIRST_WAIT;
    private double time = 0; // seconds since the circle appeared
    private double damageTimer = 0;
    private double targetX, targetY; // the middle of the circle
    private boolean isActive = false;

    private CircleWarning warning = new CircleWarning(RADIUS);

    public void updateWait(double dt) {
        waitTime -= dt;
    }

    // Ready when the hero is near and no wall is in between
    public boolean canStart(DragonEntity dragon, BattleView battleView) {
        double distance = Math.hypot(battleView.getHeroX() - dragon.getCenterX(),
                battleView.getHeroY() - dragon.getCenterY());
        return waitTime <= 0 && distance <= START_RANGE && canSeeHero(dragon, battleView);
    }

    public void start() {
        isActive = true;
        time = 0;
        damageTimer = DAMAGE_DELAY;
    }

    public void stop() {
        isActive = false;
        waitTime = WAIT;
        warning.hide();
    }

    public void update(double dt, DragonEntity dragon, BattleView battleView) {
        // A hero behind a wall can't be followed
        if (time < FOLLOW_TIME && canSeeHero(dragon, battleView)) {
            targetX = battleView.getHeroX();
            targetY = battleView.getHeroY();
        }
        time += dt;
        warning.draw(targetX, targetY, time, Math.min(time / WARNING_TIME, 1), time >= FOLLOW_TIME);

        if (isFiring()) {
            battleView.getDragonFire().addBreath(dragon.getMouthX(), dragon.getMouthY(), targetX, targetY,
                    RADIUS, dt);
            damageTimer -= dt;
            if (damageTimer <= 0) {
                damageTimer += DAMAGE_DELAY;
                if (isInCircle(battleView))
                    dragon.getData().attack(battleView.getHero());
            }
        }
        if (time >= WARNING_TIME + FIRE_TIME + 0.05) // a bit longer, so the 4th hit always counts
            stop();
    }

    private boolean isInCircle(BattleView battleView) {
        return Math.hypot(battleView.getHeroX() - targetX, battleView.getHeroY() - targetY) <= RADIUS;
    }

    // Walk along the line to the hero and look for walls
    private boolean canSeeHero(DragonEntity dragon, BattleView battleView) {
        final int STEPS = 30;
        final double SIZE = 10;
        for (int i = 0; i <= STEPS; i++) {
            double x = dragon.getX() + (battleView.getImageView().getLayoutX() - dragon.getX()) * i / STEPS;
            double y = dragon.getY() + (battleView.getImageView().getLayoutY() - dragon.getY()) * i / STEPS;
            if (battleView.hitsWall(x, y, SIZE, SIZE))
                return false;
        }
        return true;
    }

    // True from the first warning until the fire is over
    public boolean isActive() {
        return isActive;
    }

    public boolean isFiring() {
        return isActive && time >= WARNING_TIME;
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
