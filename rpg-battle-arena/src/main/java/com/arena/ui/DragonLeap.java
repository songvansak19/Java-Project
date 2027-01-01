package com.arena.ui;

// The Dragon gets away from a hero who stays near for too long, or who hides behind a wall:
// crouch -> take off, the wind pushes the hero -> fly -> land. Then it breathes fire (see DragonEntity).
public class DragonLeap {
    private final double NEAR_TIME = 5; // seconds
    private final double ANGRY_NEAR_TIME = 3.5;
    private final double HIDE_RANGE = 300; // a hero who hides behind a wall this close counts as near

    private final double CROUCH_TIME = 0.35;
    private final double FLY_TIME = 0.6;
    private final double LAND_TIME = 0.15;
    private final double HEIGHT = 70; // pixels
    private final double WIND = 50; // pushes the hero 1 tile

    // How far from the hero it tries to land, in pixels
    private final double[] DISTANCES = { 230, 210, 190, 170 };

    private double nearTime = 0;
    private double time = 0; // seconds since the crouch started
    private double startX, startY, endX, endY; // where it takes off and lands
    private boolean isActive = false;
    private boolean isAngry = false;

    // From now on, get away sooner
    public void becomeAngry() {
        isAngry = true;
    }

    // The time adds up, also if the hero goes away for a moment
    public void updateNearTime(double dt, DragonEntity dragon, BattleView battleView) {
        if (isNearOrHidden(dragon, battleView))
            nearTime += dt;
    }

    public void resetNearTime() {
        nearTime = 0;
    }

    public boolean canStart(DragonEntity dragon, BattleView battleView) {
        return nearTime >= (isAngry ? ANGRY_NEAR_TIME : NEAR_TIME) && isNearOrHidden(dragon, battleView);
    }

    private boolean isNearOrHidden(DragonEntity dragon, BattleView battleView) {
        boolean isHidden = dragon.getHeroDistance(battleView) <= HIDE_RANGE && !dragon.canSeeHero(battleView);
        return dragon.isNear(battleView) || isHidden;
    }

    public void start() {
        isActive = true;
        time = 0;
    }

    public void stop() {
        isActive = false;
        nearTime = 0;
    }

    public void update(double dt, DragonEntity dragon, BattleView battleView) {
        boolean wasInAir = isInAir();
        time += dt;
        if (isInAir()) {
            if (!wasInAir) {
                chooseSpot(dragon, battleView);
                dragon.takeOff(battleView, WIND);
            }
            double way = (time - CROUCH_TIME) / FLY_TIME; // from 0 to 1
            dragon.moveTo(startX + (endX - startX) * way, startY + (endY - startY) * way);
            double height = 4 * way * (1 - way); // from 0 to 1 and back to 0
            dragon.setHeight(HEIGHT * height, 0.8 - 0.3 * height);
        } else if (wasInAir) {
            dragon.moveTo(endX, endY);
            dragon.touchDown(battleView);
        }
        if (time >= CROUCH_TIME + FLY_TIME + LAND_TIME)
            stop();
    }

    // Find a free place that can see the hero. Try straight back first, then more and more to the sides.
    private void chooseSpot(DragonEntity dragon, BattleView battleView) {
        startX = dragon.getX();
        startY = dragon.getY();
        endX = startX; // if there is no free place, it lands where it was
        endY = startY;

        // The wind will push a near hero
        double heroAngle = Math.toRadians(dragon.getHeroAngle(battleView));
        double heroX = battleView.getHeroEntity().getCenterX();
        double heroY = battleView.getHeroEntity().getCenterY();
        double pushedX = heroX + Math.cos(heroAngle) * WIND;
        double pushedY = heroY + Math.sin(heroAngle) * WIND;
        if (dragon.isNear(battleView) && battleView.canSee(heroX, heroY, pushedX, pushedY)) {
            heroX = pushedX;
            heroY = pushedY;
        }

        final double STEP = Math.PI / 8; // 16 directions
        for (int i = 0; i <= 8; i++) {
            for (int side = -1; side <= 1; side += 2) {
                double angle = heroAngle + Math.PI + i * side * STEP;
                for (double distance : DISTANCES) {
                    double x = heroX + Math.cos(angle) * distance;
                    double y = heroY + Math.sin(angle) * distance;
                    if (!dragon.hitsWall(battleView, x - 100, y - 100) && battleView.canSee(x, y, heroX, heroY)) {
                        endX = x - 100;
                        endY = y - 100;
                        return;
                    }
                }
            }
        }
    }

    // True from the crouch until the landing is over
    public boolean isActive() {
        return isActive;
    }

    public boolean isInAir() {
        return isActive && time >= CROUCH_TIME && time < CROUCH_TIME + FLY_TIME;
    }

    // Which of the 6 "Leap" pictures to show
    public int getPicture() {
        if (time < CROUCH_TIME)
            return time < CROUCH_TIME / 2 ? 0 : 1;
        if (time >= CROUCH_TIME + FLY_TIME)
            return 5; // landing
        if (time < CROUCH_TIME + 0.12)
            return 2; // the wings push down
        return 3 + (int) (time / 0.12) % 2; // glide
    }
}
