package com.arena.ui;

// The Dragon's tail hit, against a hero who stands behind it:
// wait -> a circle blinks around the Dragon -> it spins around once and pushes the hero away
public class DragonTail {
    private final double WAIT = 3; // seconds
    private final double ANGRY_WAIT = 2;
    private final double WARNING_TIME = 0.5;
    private final double SPIN_TIME = 0.48; // 0.06 for each of the 8 directions
    private final double RADIUS = 110;
    private final int DAMAGE = 10;
    private final double PUSH = 100; // 2 tiles

    private double waitTime = 0;
    private double time = 0; // seconds since the circle appeared
    private boolean isActive = false;
    private boolean isAngry = false;
    private boolean hasHitHero = false;

    private CircleWarning warning = new CircleWarning(RADIUS);

    // From now on, wait less
    public void becomeAngry() {
        isAngry = true;
    }

    public void updateWait(double dt) {
        waitTime -= dt;
    }

    public boolean isReady() {
        return waitTime <= 0;
    }

    public void start() {
        isActive = true;
        time = 0;
        hasHitHero = false;
    }

    public void stop() {
        isActive = false;
        waitTime = isAngry ? ANGRY_WAIT : WAIT;
        warning.hide();
    }

    public void update(double dt, DragonEntity dragon, BattleView battleView) {
        boolean wasSpinning = isSpinning();
        time += dt;
        if (!isSpinning()) {
            boolean isBright = (int) (time / 0.1) % 2 == 1; // blink
            warning.draw(dragon.getCenterX(), dragon.getCenterY(), time, time / WARNING_TIME, isBright);
            return;
        }

        if (!wasSpinning) // the spin starts
            battleView.shakeScreen(6, 0.3);
        warning.hide();
        double dx = battleView.getHeroEntity().getCenterX() - dragon.getCenterX();
        double dy = battleView.getHeroEntity().getCenterY() - dragon.getCenterY();
        if (!hasHitHero && Math.hypot(dx, dy) <= RADIUS) {
            hasHitHero = true;
            battleView.getHero().takeDamage(DAMAGE);
            battleView.getHeroEntity().push(Math.atan2(dy, dx), PUSH);
        }
        if (time >= WARNING_TIME + SPIN_TIME)
            stop();
    }

    // True from the first warning until the spin is over
    public boolean isActive() {
        return isActive;
    }

    public boolean isSpinning() {
        return isActive && time >= WARNING_TIME;
    }

    // How many of the 8 directions it has turned
    public int getSpinSteps() {
        return (int) ((time - WARNING_TIME) / SPIN_TIME * 8);
    }

    public CircleWarning getWarning() {
        return warning;
    }
}
