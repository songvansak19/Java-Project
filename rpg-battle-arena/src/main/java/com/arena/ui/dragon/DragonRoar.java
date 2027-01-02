package com.arena.ui.dragon;

import com.arena.ui.BattleView;

// The Dragon roars after its landing. The angry roar is in DragonRage.
public class DragonRoar {
    private final double ROAR_TIME = 1; // seconds
    private final double LOUD_TIME = 0.2; // before this it only lowers its head
    private final double PICTURE_TIME = 0.08;

    private double time = ROAR_TIME; // seconds since the roar started

    public void start() {
        time = 0;
    }

    public void stop() {
        time = ROAR_TIME;
    }

    public void update(double dt, BattleView battleView) {
        time += dt;
        if (isLoud())
            battleView.shakeScreen(3, 0.1); // again and again, so it shakes as long as the roar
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
