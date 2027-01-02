package com.arena.ui.dragon;

import com.arena.ui.BattleView;

// The Dragon's bite: it opens its mouth and bites a hero who is close and in front of it
public class DragonBite {
    private final double WAIT = 0.8; // seconds between two bites
    private final double ANGRY_WAIT = 0.5;
    private final double PICTURE_TIME = 0.1; // seconds
    private final int PICTURES = 6;
    private final int BITE_PICTURE = 3; // here the mouth closes

    private double waitTime = 0;
    private double time = 0; // seconds since the bite started
    private int count = 0; // bites in a row, also the ones that miss
    private boolean isActive = false;
    private boolean isAngry = false;
    private boolean hasBitten = false;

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
        hasBitten = false;
        count++;
    }

    public void stop() {
        isActive = false;
        waitTime = isAngry ? ANGRY_WAIT : WAIT;
    }

    public void update(double dt, DragonEntity dragon, BattleView battleView) {
        time += dt;
        if (getPicture() >= BITE_PICTURE && !hasBitten) {
            hasBitten = true;
            if (dragon.canBite(battleView)) {
                dragon.getData().attack(battleView.getHero());
                battleView.shakeScreen(2, 0.12);
            }
        }
        if (time >= PICTURES * PICTURE_TIME)
            stop();
    }

    public int getPicture() {
        return Math.min((int) (time / PICTURE_TIME), PICTURES - 1);
    }

    public boolean isActive() {
        return isActive;
    }

    public int getCount() {
        return count;
    }

    public void resetCount() {
        count = 0;
    }
}
