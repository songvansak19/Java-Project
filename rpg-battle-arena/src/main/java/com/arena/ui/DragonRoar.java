package com.arena.ui;

// The Dragon roars after its landing and when it gets angry.
// The angry roar also pushes a close hero away, without damage.
public class DragonRoar {
    private final double ROAR_TIME = 1; // seconds
    private final double LOUD_TIME = 0.2; // before this it only lowers its head
    private final double PICTURE_TIME = 0.08;
    private final double REACH = 110; // pixels
    private final double PUSH = 100;

    private double time = ROAR_TIME; // seconds since the roar started

    public void start() {
        time = 0;
    }

    public void stop() {
        time = ROAR_TIME;
    }

    public void update(double dt, DragonEntity dragon, BattleView battleView) {
        boolean wasLoud = isLoud();
        time += dt;
        if (!isLoud())
            return;

        battleView.shakeScreen(3, 0.1); // again and again, so it shakes as long as the roar
        if (dragon.isAngry() && !wasLoud) {
            battleView.getDragonFire().addEmbers(dragon.getCenterX(), dragon.getCenterY() - 10, 130, 70, 50);
            dragon.pushCloseHero(battleView, REACH, PUSH);
        }
    }

    private boolean isLoud() {
        return time >= LOUD_TIME;
    }

    public boolean isActive() {
        return time < ROAR_TIME;
    }

    // Which of the 4 "Roar" pictures to show
    public int getPicture() {
        return isLoud() ? 1 + (int) (time / PICTURE_TIME) % 3 : 0;
    }
}
