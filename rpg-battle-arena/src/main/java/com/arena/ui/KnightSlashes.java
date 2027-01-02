package com.arena.ui;

import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Point2D;
import javafx.scene.Node;

// The Frostfire Knight's special attack, against a hero who stays close to him for too long:
// he lifts his leg -> he slams his foot down, and a close hero is pushed away and stunned
// -> he charges his sword above his head -> he stands completely still -> he leans forward, as if he will dash
// -> but he stays there, and cuts three times in this low pose: left, right, left. Each cut sends a slash through
// the air to the hero -> he slowly stands up and rests.
// The stun ends when the first cut starts, just before its slash arrives. Then only a dash helps.
public class KnightSlashes {
    private final double NEAR_TIME = 6; // seconds close to him, they add up
    private final double NEAR_DISTANCE = 120; // pixels, also the size of the slam

    // The signs on the floor: a red circle before the slam, and a line before the first slash. Off for now.
    private final boolean SHOW_WARNINGS = false;

    // Seconds since the start
    private final double SLAM_TIME = 0.5;
    private final double SLIDE_START = 0.75; // the hero's push is over
    private final double SLIDE_END = 0.98; // now we know how far away the hero is, so we know the end of the stun
    private final double CHARGE_TIME = 0.7;
    private final double FULL_TIME = 1.5; // the sword is full, and he stands still
    private final double LEAN_TIME = 2.5; // he drops into the dash pose
    private final double BACK_FOOT_TIME = 2.65; // his back foot hits the floor
    private final double[] CUT_TIMES = { 3, 3.4, 3.86 };
    private final double FLY_START = 0.06; // after the start of each cut, the slash leaves the sword
    private final double CUT_LENGTH = 0.2; // he can't turn while he cuts
    private final double REST_TIME = 4; // the cuts are over

    // The six rows of pictures: when each one ends, and how many pictures it has
    private final String[] ROWS = { "Slam", "Charge", "Full", "Lean", "Slashes", "Rest" };
    private final double[] ROW_ENDS = { 0.7, 1.5, 2.5, 3, 4, 5.2 };
    private final int[] PICTURES = { 14, 10, 8, 10, 25, 12 };

    private final double PUSH = 140;
    // If a wall stopped the hero's push, the knight slides back until they are this far apart
    private final double SAFE_DISTANCE = 195;
    private final double SLIDE_SPEED = 700; // pixels per second
    // The stun ends and his aim is locked this long before the first slash arrives
    private final double DODGE_TIME = 0.3;
    private final double SLOW_TIME = 0.7; // the flames still hold the hero this long after the last cut
    private final double STAMP_LENGTH = 14;
    private final double BACK_FOOT = 45; // pixels behind him, when he leans forward
    private final double TILT = 12; // degrees: the first two slashes lean to different sides

    private final double LINE_LENGTH = 420; // pixels, at most
    private final double LINE_BEHIND_HERO = 60;
    private final double LINE_HALF_WIDTH = 24;

    private double nearTime = 0;
    private double time = 0;
    private boolean isActive = false;
    private boolean hasCaughtHero = false; // by the slam
    private double lineAngle, lineLength, arriveTime; // for the first slash
    private boolean isLocked = false; // he doesn't follow the hero with his aim any more
    private double aimAngle; // for the other two

    private CircleWarning circle = new CircleWarning(NEAR_DISTANCE);
    private DashWarning line = new DashWarning(LINE_LENGTH, LINE_HALF_WIDTH);
    private ArrayList<FlyingSlash> flying = new ArrayList<>();

    // ---- When does he use it? ----

    public void updateNear(double dt, KnightEntity knight, BattleView battleView) {
        if (isNear(knight, battleView))
            nearTime += dt;
    }

    public boolean canStart(KnightEntity knight, BattleView battleView) {
        return nearTime >= NEAR_TIME && isNear(knight, battleView);
    }

    private boolean isNear(KnightEntity knight, BattleView battleView) {
        return knight.getHeroDistance(battleView) <= NEAR_DISTANCE && knight.canSeeHero(battleView);
    }

    public void start() {
        isActive = true;
        time = 0;
        nearTime = 0;
        hasCaughtHero = false;
        isLocked = false;
    }

    public void stop() {
        isActive = false;
        circle.hide();
        line.hide();
    }

    // ---- The attack ----

    public void update(double dt, KnightEntity knight, BattleView battleView) {
        double lastTime = time;
        time += dt;

        if (isNow(SLAM_TIME, lastTime))
            slam(knight, battleView);
        if (hasCaughtHero && time >= SLIDE_START && time < SLIDE_END)
            knight.slideBack(SLIDE_SPEED * dt, SAFE_DISTANCE, battleView);
        if (hasCaughtHero && isNow(SLIDE_END, lastTime))
            setStunEnd(knight, battleView);
        if (time >= CHARGE_TIME && time < FULL_TIME && Math.random() < 50 * dt) // about 50 times per second
            battleView.getFireParticles().addIceInto(knight.getCenterX(), knight.getSwordTopY(), 2);
        if (isNow(FULL_TIME, lastTime))
            battleView.getFireParticles().addIceHit(knight.getCenterX(), knight.getSwordTopY());
        if (isNow(BACK_FOOT_TIME, lastTime))
            knight.stamp(-BACK_FOOT, 4, battleView);
        if (time >= BACK_FOOT_TIME && time < REST_TIME)
            knight.blowFlames(BACK_FOOT, dt, battleView);
        if (time >= LEAN_TIME && !isLocked)
            aim(knight, battleView);
        if (SHOW_WARNINGS)
            drawWarnings(knight);

        for (int i = 0; i < CUT_TIMES.length; i++) {
            if (isNow(CUT_TIMES[i], lastTime))
                aimAngle = Math.toRadians(knight.getHeroAngle(battleView));
            if (isNow(CUT_TIMES[i] + FLY_START, lastTime))
                sendSlash(i, knight, battleView);
        }
        if (time >= ROW_ENDS[ROW_ENDS.length - 1])
            stop();
    }

    // True in the one frame when this moment comes
    private boolean isNow(double moment, double lastTime) {
        return lastTime < moment && time >= moment;
    }

    // First stun, then push: so it also works on a Warrior who is in the middle of a jump
    private void slam(KnightEntity knight, BattleView battleView) {
        knight.stamp(STAMP_LENGTH, 9, battleView);
        battleView.getFloorFire().addIceRing(knight.getCenterX(), knight.getCenterY(), NEAR_DISTANCE);
        Point2D foot = knight.getFloorPlace(0, STAMP_LENGTH);
        battleView.getFloorFire().addCracks(foot.getX(), foot.getY(), NEAR_DISTANCE);
        if (!isNear(knight, battleView))
            return; // the hero got away in time

        hasCaughtHero = true;
        double lastCut = CUT_TIMES[CUT_TIMES.length - 1];
        HeroEntity hero = battleView.getHeroEntity();
        hero.stun(CUT_TIMES[0] - time); // setStunEnd() sets the exact time later
        hero.slow(lastCut + SLOW_TIME - time);
        hero.fillDash(); // so there is enough energy for three dashes
        hero.push(Math.toRadians(knight.getHeroAngle(battleView)), PUSH);
    }

    // A hero who is closer gets the same time to dash, so the stun ends earlier
    private void setStunEnd(KnightEntity knight, BattleView battleView) {
        double arrive = CUT_TIMES[0] + FLY_START + FlyingSlash.getFlyTime(knight.getHeroDistance(battleView));
        battleView.getHeroEntity().stun(arrive - DODGE_TIME - time);
    }

    // Where will the first slash fly? He follows the hero with his aim. Just before the slash arrives,
    // the aim is locked, so there is enough time for a dash.
    private void aim(KnightEntity knight, BattleView battleView) {
        lineAngle = Math.toRadians(knight.getHeroAngle(battleView));
        lineLength = getLineLength(knight, battleView);
        arriveTime = CUT_TIMES[0] + FLY_START + FlyingSlash.getFlyTime(knight.getHeroDistance(battleView));
        isLocked = time >= arriveTime - DODGE_TIME;
    }

    // The line shows where the first slash will fly. It turns white when the hero has to dash.
    private void drawWarnings(KnightEntity knight) {
        if (time < SLAM_TIME)
            circle.draw(knight.getCenterX(), knight.getCenterY(), time, time / SLAM_TIME, true);
        else
            circle.hide();

        if (time >= LEAN_TIME && time < arriveTime) {
            double progress = (time - LEAN_TIME) / (CUT_TIMES[0] + FLY_START - LEAN_TIME); // from 0 to 1
            line.setWhite(isLocked);
            line.show();
            line.draw(knight.getCenterX(), knight.getCenterY(), lineAngle, lineLength, time, progress, false);
        } else {
            line.hide();
        }
    }

    // The line ends behind the hero, or at a wall
    private double getLineLength(KnightEntity knight, BattleView battleView) {
        final double STEP = 8;
        double longest = Math.min(knight.getHeroDistance(battleView) + LINE_BEHIND_HERO, LINE_LENGTH);
        double length = 0;
        while (length < longest && !FlyingSlash.isWall(knight.getCenterX() + Math.cos(lineAngle) * length,
                knight.getCenterY() + Math.sin(lineAngle) * length, battleView)) {
            length += STEP;
        }
        return length;
    }

    private void sendSlash(int number, KnightEntity knight, BattleView battleView) {
        boolean isBig = number == CUT_TIMES.length - 1;
        double tilt = isBig ? 0 : number == 0 ? TILT : -TILT;
        // The first one follows the line, the others fly to where the hero was when the cut started
        double angle = number == 0 ? lineAngle : aimAngle;
        FlyingSlash slash = new FlyingSlash(knight.getCenterX(), knight.getCenterY(), angle, tilt, isBig);
        flying.add(slash);
        battleView.getChildren().add(slash.getImageView());
        battleView.shakeScreen(isBig ? 7 : 4, 0.2);
    }

    // ---- The slashes in the air. They also fly on when he rests. ----

    public void updateFlying(long now, double dt, BattleView battleView) {
        for (FlyingSlash slash : flying) {
            slash.update(now, dt, battleView);
            if (slash.isGone())
                battleView.getChildren().remove(slash.getImageView());
        }
        flying.removeIf(slash -> slash.isGone());
    }

    // When he or the hero dies
    public void removeFlying(BattleView battleView) {
        for (FlyingSlash slash : flying)
            battleView.getChildren().remove(slash.getImageView());
        flying.clear();
    }

    // ---- For KnightEntity ----

    public boolean isActive() {
        return isActive;
    }

    // He turns to the hero, but not after he locked his aim, not in the middle of a cut, and not while he rests
    public boolean canTurn() {
        if (isLocked && time < CUT_TIMES[0])
            return false;
        for (double cut : CUT_TIMES) {
            if (time >= cut && time < cut + CUT_LENGTH)
                return false;
        }
        return time < REST_TIME;
    }

    private int getRow() {
        int row = 0;
        while (row < ROWS.length - 1 && time >= ROW_ENDS[row])
            row++;
        return row;
    }

    public String getPictureName() {
        return ROWS[getRow()];
    }

    public int getPicture() {
        int row = getRow();
        double start = row == 0 ? 0 : ROW_ENDS[row - 1];
        double part = (time - start) / (ROW_ENDS[row] - start); // from 0 to 1
        return Math.min((int) (part * PICTURES[row]), PICTURES[row] - 1);
    }

    // What lies on the floor
    public List<Node> getWarnings() {
        return List.of(circle.getCanvas(), line.getCanvas());
    }
}
