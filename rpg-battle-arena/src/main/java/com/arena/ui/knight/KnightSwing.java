package com.arena.ui.knight;

import com.arena.ui.BattleView;

import javafx.geometry.Point2D;

// The Frostfire Knight's basic attack:
// wait -> he leans forward and pulls his sword back at his side. Light fills the blade: that is the warning.
// -> very fast: he stays low, and the sword flies around him in a wide circle
// -> slow again: he stays low for a moment, then he stands up.
// His feet stay where they are, and he can't turn. So the hero can also dash behind him.
// The light and the arc of fire and ice are in the pictures. The crack in the floor does no damage.
public class KnightSwing {
    private final double WAIT = 0.65; // seconds between two swings. Then he finishes his breath, and swings.
    private final double AIM_TIME = 0.7; // he leans like a spring, and light fills the blade
    private final double CUT_TIME = 0.16; // very fast
    private final double END_TIME = 1; // slow again: the chance for the player

    // How many pictures each part has
    private final int AIM_PICTURES = 14;
    private final int CUT_PICTURES = 8;
    private final int END_PICTURES = 20;
    private final int HIT_PICTURE = 3; // from here on the sword is in front of him

    private final int DAMAGE = 20;
    private final double PUSH = 60;
    private final double REACH = 110; // the sword hits this far in front of him
    private final double SIDE_REACH = 88; // and this far next to him, because he leans forward
    private final double WIDTH = 100; // degrees to both sides: it also hits a hero right next to him
    private final double SWORD_HEIGHT = 20; // the sword is higher on the screen than the middle of his hitbox
    private final double STAMP_TIME = 0.19; // seconds. His front foot hits the floor when he leans forward.
    private final double STAMP_LENGTH = 26; // how far in front of him

    // The floor breaks in a half circle under the sword. In degrees: it starts next to him,
    // passes his front (0) and ends at the other side.
    private final double CRACK_START = 105;
    private final double CRACK_END = -45;
    private final double CRACK_DISTANCE = 92;
    private final double CRACK_HEIGHT = 12; // pixels further up, so it looks closer to the sword
    private final double CRACK_START_TIME = 0.025; // seconds after the cut starts
    private final double CRACK_TIME = 0.085;

    private double waitTime = 0;
    private double time = 0; // seconds since he started to lean forward
    private boolean isActive = false;
    private boolean hasHitHero = false;
    private boolean hasStamped = false;
    private double crackAngle; // the floor is broken up to here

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
        crackAngle = CRACK_START;
    }

    public void stop() {
        isActive = false;
        waitTime = WAIT;
    }

    public void update(double dt, KnightEntity knight, BattleView battleView) {
        time += dt;
        if (time >= STAMP_TIME && !hasStamped) {
            hasStamped = true;
            knight.stamp(STAMP_LENGTH, 2, battleView);
        }
        if (time >= AIM_TIME + CRACK_START_TIME && crackAngle > CRACK_END)
            breakFloor(knight, battleView);
        if (isCutting() && getPicture() >= HIT_PICTURE)
            hitHero(knight, battleView);
        if (time >= AIM_TIME + CUT_TIME + END_TIME)
            stop();
    }

    // The sword flies just above the floor, and the floor breaks under it.
    // The crack follows the sword: one part every 3 degrees, up to where the sword is now.
    private void breakFloor(KnightEntity knight, BattleView battleView) {
        double progress = (time - AIM_TIME - CRACK_START_TIME) / CRACK_TIME;
        double swordAngle = CRACK_START + (CRACK_END - CRACK_START) * progress;
        while (crackAngle > swordAngle && crackAngle > CRACK_END) {
            double distance = CRACK_DISTANCE + Math.random() * 12 - 6; // a real crack isn't a perfect circle
            Point2D place = knight.getFloorPlace(crackAngle, distance).subtract(0, CRACK_HEIGHT);
            battleView.getFloorFire().addCrackPart(place.getX(), place.getY(), 2);
            if (Math.random() < 0.2) { // a small crack that runs away from him
                double outward = Math.atan2(place.getY() - knight.getCenterY(), place.getX() - knight.getCenterX());
                battleView.getFloorFire().addCrack(place.getX(), place.getY(), outward, 24, false);
            }
            if (Math.random() < 0.4)
                battleView.getFloorFire().addBlueFlame(place.getX(), place.getY(), true);
            crackAngle -= 3;
        }
    }

    // Each swing hits only once
    private void hitHero(KnightEntity knight, BattleView battleView) {
        if (hasHitHero || battleView.isDead())
            return;
        double turn = Math.abs(knight.getHeroTurn(battleView)); // 0: the hero is in front of him, 90: next to him
        double reach = REACH - (REACH - SIDE_REACH) * turn / 90;
        if (turn > WIDTH || !canReach(reach, knight, battleView))
            return;

        hasHitHero = true;
        battleView.getHero().takeDamage(DAMAGE);
        battleView.shakeScreen(9, 0.25);
        battleView.getFireParticles().addIceHit(battleView.getHeroEntity().getCenterX(),
                battleView.getHeroEntity().getCenterY());
        battleView.getHeroEntity().push(Math.toRadians(knight.getHeroAngle(battleView)), PUSH);
    }

    // Is the hero close enough?
    public boolean isHeroClose(double range, KnightEntity knight, BattleView battleView) {
        return canReach(range, knight, battleView);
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

    // Called after the swing, to count his misses
    public boolean hasHitHero() {
        return hasHitHero;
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
