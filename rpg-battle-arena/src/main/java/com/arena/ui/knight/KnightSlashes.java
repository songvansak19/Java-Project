package com.arena.ui.knight;

import java.util.ArrayList;
import java.util.List;

import com.arena.ui.BattleView;
import com.arena.ui.effect.CircleWarning;
import com.arena.ui.effect.DashWarning;
import com.arena.ui.effect.FloatingStones;
import com.arena.ui.hero.HeroEntity;

import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.image.Image;

// The Frostfire Knight's special attack, against a hero who stays close to him for too long:
// he lifts his leg -> he slams his foot down, and a close hero is pushed away and stunned
// -> he dashes backward and lands low, with his sword behind him
// -> he stays low and charges: light, ice and fire fill the sword, stones lift off, and the screen trembles
// -> when the sword is full, the floor breaks, and he cuts three times: left, right, left. Each cut sends a slash
// through the air to the hero -> he slowly stands up and rests.
// The stun ends just before the first slash arrives. Then only a dash helps.
public class KnightSlashes {
    // Loaded together with the knight, so the game doesn't stop for a moment in the fight
    private static final Image SLASH_IMAGE = new Image("assets/monsters/knight/Knight_Slash.png");
    private static final Image BIG_SLASH_IMAGE = new Image("assets/monsters/knight/Knight_SlashBig.png");

    private final double NEAR_TIME = 6; // seconds close to him, they add up
    private final double NEAR_DISTANCE = 120; // pixels, also the size of the slam

    // The signs on the floor: a red circle before the slam, and a line before the first slash. Off for now.
    private final boolean SHOW_WARNINGS = false;

    // Seconds since the start
    private final double SLAM_TIME = 0.5;
    private final double JUMP_TIME = 0.69; // his feet leave the floor: the dash backward starts
    private final double LAND_TIME = 0.88; // his feet are on the floor again, and he brakes
    private final double CHARGE_TIME = 1; // light starts to fill the sword
    private final double STAND_TIME = 1.1; // the dash is over, so we know how far away the hero is
    private final double[] CUT_TIMES = { 1.9, 2.3, 2.76 }; // at the first one the sword is full, and the floor breaks
    private final double FLY_START = 0.06; // after the start of each cut, the slash leaves the sword
    private final double CUT_LENGTH = 0.2; // he can't turn while he cuts
    private final double REST_TIME = 2.9; // the cuts are over

    // The five rows of pictures: when each one ends, and how many pictures it has
    private final String[] ROWS = { "Slam", "Back", "Charge", "Slashes", "Rest" };
    private final double[] ROW_ENDS = { 0.6, 1.1, 1.9, 2.9, 4.1 };
    private final int[] PICTURES = { 12, 12, 14, 25, 12 };

    private final double PUSH = 110;
    // He dashes backward until they are this far apart, so there is always enough space for the slashes.
    // Near a wall he dashes further, because the wall stopped the hero's push.
    private final double SAFE_DISTANCE = 230;
    private final double SHORTEST_DASH = 100; // pixels
    private final double LONGEST_DASH = 180;
    // The stun ends and his aim is locked this long before the first slash arrives
    private final double DODGE_TIME = 0.3;
    private final double SLOW_TIME = 0.7; // the flames still hold the hero this long after the last cut
    private final double STAMP_LENGTH = 14;
    private final double FLOOR_HEIGHT = 12; // the middle of the spikes is a bit further up than his foot
    private final double BACK_FOOT = 45; // pixels behind him, when he leans forward
    private final double FRONT_FOOT = 26; // pixels in front of him, when he leans forward
    private final double CRACK_LENGTH = 130; // pixels
    private final double CRACK_STRETCH = 0.6; // the cracks that run to the hero are longer
    private final double LIFT_TIME = 0.1; // seconds. So often the stones get a push up, while he charges.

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
    private double dashAngle, dashDistance; // for the dash backward
    private double dashed = 0; // pixels, up to now
    private double liftTime = 0; // since the last push for the stones

    private CircleWarning circle = new CircleWarning(NEAR_DISTANCE);
    private DashWarning line = new DashWarning(LINE_LENGTH, LINE_HALF_WIDTH);
    private ArrayList<FlyingSlash> flying = new ArrayList<>();
    private IceSpikes spikes = new IceSpikes();
    private FloatingStones stones = new FloatingStones();
    private double stoneLight = 0; // how well we can see the stones, from 0 to 1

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
        dashed = 0;
        dashDistance = 0;
    }

    public void stop() {
        isActive = false;
        circle.hide();
        line.hide();
        stones.fall();
    }

    // ---- The attack ----

    public void update(double dt, KnightEntity knight, BattleView battleView) {
        double lastTime = time;
        time += dt;

        if (isNow(SLAM_TIME, lastTime))
            slam(knight, battleView);
        if (isNow(JUMP_TIME, lastTime))
            startDash(knight, battleView);
        if (time >= JUMP_TIME && dashed < dashDistance)
            dashBackward(knight, battleView);
        if (isNow(LAND_TIME, lastTime))
            knight.stamp(-BACK_FOOT, 5, battleView);
        if (time >= LAND_TIME && time < REST_TIME)
            knight.blowFlames(BACK_FOOT, dt, battleView);
        if (isNow(STAND_TIME, lastTime)) {
            stones.start(knight.getCenterX(), knight.getCenterY());
            if (hasCaughtHero)
                setStunEnd(knight, battleView);
        }
        if (time >= CHARGE_TIME && time < CUT_TIMES[0])
            charge(dt, knight, battleView);
        if (isNow(CUT_TIMES[0], lastTime))
            breakFloor(knight, battleView);
        if (time >= CHARGE_TIME && !isLocked)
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
        Point2D foot = knight.getFloorPlace(0, STAMP_LENGTH);
        double angle = Math.toRadians(knight.getHeroAngle(battleView));
        battleView.shakeScreen(15, 0.35);
        battleView.getFloorFire().addShockWave(knight.getCenterX(), knight.getCenterY(), NEAR_DISTANCE);
        battleView.getFloorFire().addCracks(foot.getX(), foot.getY(), NEAR_DISTANCE, angle, 0, true);
        spikes.start(knight.getCenterX(), foot.getY() - FLOOR_HEIGHT, angle, battleView);
        if (!isNear(knight, battleView) || battleView.isDead())
            return; // the hero got away in time

        hasCaughtHero = true;
        double lastCut = CUT_TIMES[CUT_TIMES.length - 1];
        HeroEntity hero = battleView.getHeroEntity();
        hero.stun(CUT_TIMES[0] - time); // setStunEnd() sets the exact time later
        hero.slow(lastCut + SLOW_TIME - time);
        hero.fillDash(); // so there is enough energy for three dashes
        hero.push(angle, PUSH);
    }

    // How far does he have to dash, and in which direction? Away from the hero.
    private void startDash(KnightEntity knight, BattleView battleView) {
        double space = SAFE_DISTANCE - knight.getHeroDistance(battleView);
        dashDistance = Math.max(SHORTEST_DASH, Math.min(LONGEST_DASH, space));
        dashAngle = Math.toRadians(knight.getHeroAngle(battleView) + 180);
        dashed = 0;
    }

    // Very fast when he jumps off, then slower and slower until he stands
    private void dashBackward(KnightEntity knight, BattleView battleView) {
        double part = Math.min((time - JUMP_TIME) / (STAND_TIME - JUMP_TIME), 1); // from 0 to 1
        double way = dashDistance * (1 - (1 - part) * (1 - part));
        double step = way - dashed;
        dashed = way;
        knight.move(dashAngle, step, battleView);
        if (time >= LAND_TIME)
            knight.burnUnderBoots(FRONT_FOOT, BACK_FOOT, step, battleView);
    }

    // The power builds up: more and more ice and fire fly into his sword, the stones rise higher and higher,
    // and the screen trembles more and more
    private void charge(double dt, KnightEntity knight, BattleView battleView) {
        double power = (time - CHARGE_TIME) / (CUT_TIMES[0] - CHARGE_TIME); // from 0 to 1
        Point2D sword = knight.getChargePlace();
        if (Math.random() < 50 * dt) // about 50 times per second
            battleView.getFireParticles().addIceInto(sword.getX(), sword.getY(), 2 + (int) (4 * power));
        battleView.shakeScreen(1 + 4 * power, 0.1);

        liftTime += dt;
        if (liftTime >= LIFT_TIME) {
            liftTime = 0;
            stones.lift((int) (7 * power));
        }
    }

    // The sword is full, and all its power comes out at once: the stones fly away, and the floor breaks.
    // The longest cracks run to the hero.
    private void breakFloor(KnightEntity knight, BattleView battleView) {
        stones.flyAway();
        Point2D foot = knight.getFloorPlace(0, FRONT_FOOT);
        double angle = Math.toRadians(knight.getHeroAngle(battleView));
        battleView.getFloorFire().addCracks(foot.getX(), foot.getY(), CRACK_LENGTH, angle, CRACK_STRETCH, false);
        battleView.getFireParticles().addStones(foot.getX(), foot.getY(), 18);
        knight.stamp(-BACK_FOOT, 10, battleView);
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

        if (time >= CHARGE_TIME && time < arriveTime) {
            double progress = (time - CHARGE_TIME) / (CUT_TIMES[0] + FLY_START - CHARGE_TIME); // from 0 to 1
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
        // The first one follows the line, the others fly to where the hero was when the cut started
        double angle = number == 0 ? lineAngle : aimAngle;
        Image image = isBig ? BIG_SLASH_IMAGE : SLASH_IMAGE;
        FlyingSlash slash = new FlyingSlash(image, knight.getCenterX(), knight.getCenterY(), angle, number);
        flying.add(slash);
        battleView.getChildren().add(slash.getImageView());
        battleView.shakeScreen(isBig ? 7 : 4, 0.2);
    }

    // ---- The slashes in the air, the spikes and the stones. They go on by themselves, also when he rests or dies ----

    public void updateFlying(double dt, BattleView battleView) {
        spikes.update(dt, battleView);
        updateStones(dt);
        for (FlyingSlash slash : flying) {
            slash.update(dt, battleView);
            if (slash.isGone())
                battleView.getChildren().remove(slash.getImageView());
        }
        flying.removeIf(slash -> slash.isGone());
    }

    // The stones appear when he charges. After that they fly away or fall down, and disappear.
    private void updateStones(double dt) {
        boolean isCharging = isActive && time >= STAND_TIME && time < CUT_TIMES[0];
        stoneLight += isCharging ? 5 * dt : -1.5 * dt;
        stoneLight = Math.max(0, Math.min(stoneLight, 1));
        stones.update(dt, stoneLight);
        if (stoneLight == 0)
            stones.hide();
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
    public List<Node> getFloorNodes() {
        return List.of(circle.getCanvas(), line.getCanvas(), stones.getCanvas());
    }
}
