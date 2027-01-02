package com.arena.ui.dragon;

import com.arena.ui.BattleView;

// The Dragon gets away from a hero who stays near for too long or hides behind a wall,
// and it jumps closer to a hero who is too far away for its fire:
// crouch -> take off, the wind pushes and stuns a near hero -> hover and breathe fire for a moment -> land.
// Then it breathes fire again, this time longer (see DragonEntity).
// It lands as far away as its fire can reach.
public class DragonLeap {
    private final double NEAR_TIME = 5; // seconds
    private final double ANGRY_NEAR_TIME = 3.5;
    private final double FAR_TIME = 2;
    private final double ANGRY_FAR_TIME = 1.2;
    private final double HIDE_RANGE = 300; // a hero who hides behind a wall this close counts as near

    private final double CROUCH_TIME = 0.35;
    private final double FLY_TIME = 1.2;
    private final double LAND_TIME = 0.15;
    private final double HEIGHT = 110; // pixels
    private final double WIND = 50; // pushes the hero 1 tile

    // How far from the hero it lands, in pixels
    private double farthest = DragonBreath.RANGE;
    private final double NEAREST = 170;
    // So the player can always see the Dragon. Above the hero it is less, because it also hovers higher.
    private final double MAX_UP = 140;
    private final double MAX_DOWN = 255;

    private double nearTime = 0;
    private double farTime = 0; // how long its fire can't reach the hero
    private double time = 0; // seconds since the crouch started
    private double startX, startY, endX, endY; // where it takes off and lands
    private boolean isActive = false;
    private boolean isAngry = false;

    private DragonBurst burst = new DragonBurst();

    // From now on, get away sooner and farther
    public void becomeAngry() {
        isAngry = true;
        farthest = DragonBreath.ANGRY_RANGE;
    }

    // The near time adds up, also if the hero goes away for a moment
    public void updateTimes(double dt, DragonEntity dragon, BattleView battleView) {
        if (isNearOrHidden(dragon, battleView))
            nearTime += dt;
        farTime = isOutOfReach(dragon, battleView) ? farTime + dt : 0;
    }

    public void resetTimes() {
        nearTime = 0;
        farTime = 0;
    }

    public boolean canStart(DragonEntity dragon, BattleView battleView) {
        boolean isTooLongNear = nearTime >= (isAngry ? ANGRY_NEAR_TIME : NEAR_TIME)
                && isNearOrHidden(dragon, battleView);
        return isTooLongNear || farTime >= (isAngry ? ANGRY_FAR_TIME : FAR_TIME);
    }

    // Too far for its fire, or behind a wall and not close to it
    private boolean isOutOfReach(DragonEntity dragon, BattleView battleView) {
        double distance = dragon.getHeroDistance(battleView);
        return distance > farthest || distance > HIDE_RANGE && !dragon.canSeeHero(battleView);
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
        resetTimes();
        burst.stop();
    }

    public void update(double dt, DragonEntity dragon, BattleView battleView) {
        boolean wasInAir = isInAir();
        time += dt;
        if (isInAir()) {
            if (!wasInAir) {
                chooseSpot(dragon, battleView);
                // Stuns a near hero, also in the middle of a slam
                burst.start(dragon.isNear(battleView) && dragon.canSeeHero(battleView), battleView);
                dragon.takeOff(battleView, WIND);
            }
            double part = (time - CROUCH_TIME) / FLY_TIME; // from 0 to 1
            double way = 1 - (1 - part) * (1 - part); // fast at first, so it is almost there before the fire
            dragon.moveTo(startX + (endX - startX) * way, startY + (endY - startY) * way);
            // From 0 to 1 and back to 0. The power of 4 makes it stay up longer: fast up, hover, fast down.
            double height = 1 - Math.pow(2 * part - 1, 4);
            dragon.setHeight(HEIGHT * height, 0.8 - 0.3 * height);
            if (battleView.isDead())
                burst.stop();
            else if (burst.isActive())
                burst.update(dt, dragon, battleView);
        } else if (wasInAir) {
            dragon.moveTo(endX, endY);
            dragon.touchDown(battleView);
        }
        if (time >= CROUCH_TIME + FLY_TIME + LAND_TIME)
            stop();
    }

    // Find a good place. Try the farthest ones first: straight back, then more and more to the sides,
    // and at last behind the hero.
    private void chooseSpot(DragonEntity dragon, BattleView battleView) {
        startX = dragon.getX();
        startY = dragon.getY();
        endX = startX; // if there is no free place, it lands where it was
        endY = startY;

        // Where the wind will push a near hero: follow the push in small steps until a wall is in the way
        double heroAngle = Math.toRadians(dragon.getHeroAngle(battleView));
        double heroX = battleView.getHeroEntity().getCenterX();
        double heroY = battleView.getHeroEntity().getCenterY();
        final double PUSH_STEP = 10;
        for (double pushed = 0; pushed < WIND && dragon.isNear(battleView); pushed += PUSH_STEP) {
            double nextX = heroX + Math.cos(heroAngle) * PUSH_STEP;
            double nextY = heroY + Math.sin(heroAngle) * PUSH_STEP;
            if (battleView.getHeroEntity().hitsWall(nextX - 100, nextY - 100))
                break;
            heroX = nextX;
            heroY = nextY;
        }

        final double STEP = Math.PI / 8; // 16 directions
        for (double distance = farthest; distance >= NEAREST; distance -= 20) {
            for (int i = 0; i <= 8; i++) {
                for (int side = -1; side <= 1; side += 2) {
                    double angle = heroAngle + Math.PI + i * side * STEP;
                    double x = heroX + Math.cos(angle) * distance;
                    double y = heroY + Math.sin(angle) * distance;
                    boolean isFree = !dragon.hitsWall(battleView, x - 100, y - 100);
                    boolean isOnScreen = y >= heroY - MAX_UP && y <= heroY + MAX_DOWN;
                    if (isFree && isOnScreen && battleView.canSee(x, y, heroX, heroY)) {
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

    // Which of the 12 "Leap" pictures to show
    public int getPicture() {
        if (time < CROUCH_TIME)
            return time < CROUCH_TIME / 2 ? 0 : 1;
        double airTime = time - CROUCH_TIME; // seconds since the take-off
        if (airTime < 0.12)
            return 2; // the wings push down
        if (airTime >= FLY_TIME)
            return 11; // landing
        if (burst.isFiring())
            return 8 + (int) (airTime / 0.09) % 2; // the wings beat while it breathes
        if (!burst.isActive())
            return 10; // the fire is over
        if (airTime < 0.64)
            return 3 + (int) ((airTime - 0.12) / 0.13); // 3 to 6: the head goes back and the chest glows
        return 7; // the head comes forward
    }

    // Degrees from its landing place to the circle of the burst
    public double getBurstAngle() {
        return Math.toDegrees(Math.atan2(burst.getTargetY() - (endY + 100), burst.getTargetX() - (endX + 100)));
    }

    public DragonBurst getBurst() {
        return burst;
    }
}
