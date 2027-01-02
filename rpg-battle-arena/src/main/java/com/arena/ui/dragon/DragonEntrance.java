package com.arena.ui.dragon;

import com.arena.ui.BattleView;
import com.arena.ui.effect.SlamEffect;

// The Dragon flies in from above, and lands with a shockwave that pushes a close hero away.
// It does no damage, and nothing can hit the Dragon until it lands.
public class DragonEntrance {
    private final double FLY_TIME = 2; // seconds
    private final double HEIGHT = 420; // pixels
    private final double REACH = 110;
    private final double PUSH = 100;

    private double timeLeft = FLY_TIME;
    private SlamEffect landingEffect = new SlamEffect(REACH); // cracks, dust and rocks

    public void update(double dt, DragonEntity dragon, BattleView battleView) {
        timeLeft = Math.max(timeLeft - dt, 0);
        double way = timeLeft / FLY_TIME; // from 1 to 0
        dragon.setHeight(HEIGHT * Math.pow(way, 1.5), 1 - 0.65 * way); // the shadow grows

        if (timeLeft <= 0) {
            landingEffect.showReach(dragon.getCenterX(), dragon.getCenterY() + 20);
            landingEffect.start();
            battleView.shakeScreen(7, 0.3);
            dragon.pushCloseHero(battleView, REACH, PUSH);
        }
    }

    public boolean isActive() {
        return timeLeft > 0;
    }

    public SlamEffect getLandingEffect() {
        return landingEffect;
    }
}
