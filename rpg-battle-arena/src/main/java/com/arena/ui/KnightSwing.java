package com.arena.ui;

import javafx.geometry.Point2D;

// The Frostfire Knight's sword swing:
// wait -> slow: he pulls the sword back, and light fills the blade as the warning
// -> very fast: he stamps his foot on the floor, and the sword flies around him in a wide circle
// -> slow again: the heavy sword swings out, and he stands there with his arms stretched.
// He can't turn during the swing, so the hero can also dash behind him.
// The light and the arc of fire and ice are in the pictures. The line that burns on the floor does no damage.
public class KnightSwing {
    private final double WAIT = 0.9; // seconds between two swings
    private final double AIM_TIME = 1; // slow, and at the end he holds still for a moment
    private final double CUT_TIME = 0.16; // very fast
    private final double END_TIME = 1; // slow again: the chance for the player

    // How many pictures each part has
    private final int AIM_PICTURES = 16;
    private final int CUT_PICTURES = 8;
    private final int END_PICTURES = 20;
    private final int STAMP_PICTURE = 1; // here his foot hits the floor
    private final int HIT_PICTURE = 3; // from here on the sword is in front of him

    private final int DAMAGE = 20;
    private final double PUSH = 60;
    private final double START_RANGE = 80; // he starts a swing when the hero is this close
    private final double REACH = 110; // the sword hits this far
    private final double WIDTH = 100; // degrees to both sides: it also hits a hero right next to him
    private final double SWORD_HEIGHT = 20; // the sword is higher on the screen than the middle of his hitbox
    private final double STEP_SPEED = 60; // pixels per second
    private final double STAMP_LENGTH = 32; // how far in front of him his foot hits the floor

    // The burning line under the sword, in degrees: it starts next to him, passes his front (0) and ends at the other side
    private final double LINE_START = 105;
    private final double LINE_END = -45;
    private final double LINE_DISTANCE = 92;
    private final double LINE_START_TIME = 0.025; // seconds after the cut starts
    private final double LINE_TIME = 0.085;

    private double waitTime = 0;
    private double time = 0; // seconds since he started to pull the sword back
    private boolean isActive = false;
    private boolean hasHitHero = false;
    private boolean hasStamped = false;
    private double lineAngle; // the line burns up to here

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
        hasStamped = false;
        lineAngle = LINE_START;
    }

    public void stop() {
        isActive = false;
        waitTime = WAIT;
    }

    public void update(double dt, KnightEntity knight, BattleView battleView) {
        time += dt;
        if (isCutting()) {
            knight.stepForward(STEP_SPEED * dt, battleView);
            if (getPicture() >= STAMP_PICTURE && !hasStamped) {
                hasStamped = true;
                knight.stamp(STAMP_LENGTH, 4, battleView);
            }
            burnFloor(knight, battleView);
            if (getPicture() >= HIT_PICTURE)
                hitHero(knight, battleView);
        }
        if (time >= AIM_TIME + CUT_TIME + END_TIME)
            stop();
    }

    // The line follows the sword: add a flame every 3 degrees, up to where the sword is now
    private void burnFloor(KnightEntity knight, BattleView battleView) {
        double progress = (time - AIM_TIME - LINE_START_TIME) / LINE_TIME;
        double swordAngle = LINE_START + (LINE_END - LINE_START) * progress;
        while (lineAngle > swordAngle && lineAngle > LINE_END) {
            Point2D place = knight.getFloorPlace(lineAngle, LINE_DISTANCE);
            battleView.getFloorFire().addBlueFlame(place.getX(), place.getY(), true);
            lineAngle -= 3;
        }
    }

    // Each swing hits only once
    private void hitHero(KnightEntity knight, BattleView battleView) {
        if (hasHitHero || Math.abs(knight.getHeroTurn(battleView)) > WIDTH || !canReach(REACH, knight, battleView))
            return;

        hasHitHero = true;
        battleView.getHero().takeDamage(DAMAGE);
        battleView.shakeScreen(9, 0.25);
        battleView.getFireParticles().addIceHit(battleView.getHeroEntity().getCenterX(),
                battleView.getHeroEntity().getCenterY());
        battleView.getHeroEntity().push(Math.toRadians(knight.getHeroAngle(battleView)), PUSH);
    }

    // Close enough to start a swing
    public boolean isHeroClose(KnightEntity knight, BattleView battleView) {
        return canReach(START_RANGE, knight, battleView);
    }

    // Is the hero closer than this, and no wall between them?
    // We look from above, so up and down distances look shorter. Count them more.
    private boolean canReach(double range, KnightEntity knight, BattleView battleView) {
        double heroX = battleView.getHeroEntity().getCenterX();
        double heroY = battleView.getHeroEntity().getCenterY();
        double dx = heroX - knight.getCenterX();
        double dy = heroY - (knight.getCenterY() - SWORD_HEIGHT);
        return Math.hypot(dx, dy * 1.3) <= range
                && battleView.canSee(knight.getCenterX(), knight.getCenterY(), heroX, heroY);
    }

    // True from the start until he has rested
    public boolean isActive() {
        return isActive;
    }

    private boolean isAiming() {
        return time < AIM_TIME;
    }

    private boolean isCutting() {
        return !isAiming() && time < AIM_TIME + CUT_TIME;
    }

    public String getPictureName() {
        if (isAiming())
            return "SwingAim";
        return isCutting() ? "SwingCut" : "SwingEnd";
    }

    public int getPicture() {
        if (isAiming())
            return (int) (time / AIM_TIME * AIM_PICTURES);
        if (isCutting())
            return (int) ((time - AIM_TIME) / CUT_TIME * CUT_PICTURES);
        return Math.min((int) ((time - AIM_TIME - CUT_TIME) / END_TIME * END_PICTURES), END_PICTURES - 1);
    }
}
