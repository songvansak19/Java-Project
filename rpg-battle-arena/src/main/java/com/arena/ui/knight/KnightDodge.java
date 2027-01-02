package com.arena.ui.knight;

import com.arena.ui.BattleView;
import com.arena.ui.hero.FireBall;

import javafx.geometry.Point2D;

// The Frostfire Knight gets careful when he misses the hero two times in a row, or can't reach him for a long time.
// Then he doesn't attack any more. He keeps his distance, and dodges everything the hero does:
// a flash, he is gone, and a crystal copy of him stays at his old place (see IceCopy).
// After another flash he stands behind the hero (see KnightBlink).
// After three dodges, or when the hero doesn't attack for 3 seconds, he starts his special attack
// right behind the hero (see KnightSlashes).
public class KnightDodge {
    // When does he start to dodge?
    private final int MISSES = 2; // in a row
    private final double CLOSE = 200; // pixels: after these misses the hero is still close to him
    private final double FAR = 150; // pixels: too far away for his sword
    private final double FAR_TIME = 5; // seconds, they add up
    private final double FIRST_WAY = 3; // seconds more at the beginning, because he has to walk to the hero first

    // When does he stop?
    private final int MOST_DODGES = 3;
    private final double PATIENCE = 3; // seconds without an attack that could hit him

    private final double REACTION = 0.25; // he waits until a fireball is so many seconds away
    private final double BEHIND = 90; // pixels behind the hero: from here he can reach the hero with his sword

    // One dodge, in seconds after the first flash
    private final double GONE_TIME = 0.13; // now he appears behind the hero
    private final double SAFE_TIME = 0.35; // until now nothing can hit him
    private final double SLAM_TIME = 0.52; // after the last dodge he just stands there, until the slam starts now

    // He walks backward when the hero is closer than this, and follows when the hero is further away
    private final double TOO_CLOSE = 72;
    private final double TOO_FAR = 125;

    private int misses = 0;
    private double farTime = -FIRST_WAY;
    private boolean isActive = false;
    private int dodges = 0;
    private double waitTime = 0; // since he started, or since the last dodge
    private double dodgeTime = SAFE_TIME; // since the first flash
    private boolean isGone = false; // between the two flashes
    private boolean isLast = false; // the special attack comes next
    private KnightBlink leaving = new KnightBlink(false);
    private KnightBlink arriving = new KnightBlink(true);
    private IceCopy copy = new IceCopy();

    // ---- When does he start? ----

    // Called after each swing of his sword
    public void countSwing(boolean hasHitHero) {
        misses = hasHitHero ? 0 : misses + 1;
        farTime = 0; // he could reach the hero
    }

    public void updateFar(double dt, double heroDistance) {
        if (heroDistance > FAR)
            farTime += dt;
    }

    public boolean canStart(double heroDistance) {
        return !isActive && (misses >= MISSES && heroDistance <= CLOSE || farTime >= FAR_TIME);
    }

    public void start() {
        isActive = true;
        isLast = false;
        dodges = 0;
        waitTime = 0;
        forget();
    }

    public void stop() {
        isActive = false;
        isLast = false;
    }

    // Also when he starts his special attack without dodging
    public void forget() {
        misses = 0;
        farTime = 0;
    }

    // ---- Dodging ----

    public void update(double dt, KnightEntity knight, BattleView battleView) {
        dodgeTime += dt;
        waitTime += dt;
        copy.update(dt, battleView);
        leaving.update(dt, battleView);
        arriving.update(dt, battleView);
        if (isGone && dodgeTime >= GONE_TIME)
            appear(knight, battleView);
        if (!isActive || isLast || !canBeHit())
            return; // right after a dodge he is safe, so one attack never costs two dodges

        FireBall fireBall = findFireBall(knight, battleView);
        if (fireBall != null || battleView.getHeroEntity().isAboutToHit(knight)) {
            dodges++;
            waitTime = 0;
            disappear(dodges == MOST_DODGES, fireBall, knight, battleView);
        } else if (waitTime >= PATIENCE) {
            disappear(true, null, knight, battleView);
        }
    }

    // The fireball that will hit him in the next moment, or null
    private FireBall findFireBall(KnightEntity knight, BattleView battleView) {
        for (FireBall fireBall : battleView.getFireBalls()) {
            if (fireBall.isAlive() && fireBall.willHit(knight.getHitbox(), REACTION))
                return fireBall;
        }
        return null;
    }

    private void disappear(boolean isLast, FireBall fireBall, KnightEntity knight, BattleView battleView) {
        this.isLast = isLast;
        isGone = true;
        dodgeTime = 0;
        copy.start(knight, fireBall, battleView);
        leaving.start(knight, battleView);
    }

    private void appear(KnightEntity knight, BattleView battleView) {
        isGone = false;
        if (!knight.isAlive())
            return;
        knight.stepTo(findPlace(knight, battleView), isLast ? SLAM_TIME - GONE_TIME : 0, battleView);
        arriving.start(knight, battleView);
    }

    // Right behind the hero. If there is a wall, the free place that is the nearest to it: a bit more to the left
    // or right, and so on, all around the hero.
    private Point2D findPlace(KnightEntity knight, BattleView battleView) {
        double heroX = battleView.getHeroEntity().getCenterX();
        double heroY = battleView.getHeroEntity().getCenterY();
        for (int turn = 0; turn <= 180; turn += 20) {
            for (int side = -1; side <= 1; side += 2) {
                double angle = Math.toRadians(knight.getHeroAngle(battleView) + turn * side);
                double x = heroX + Math.cos(angle) * BEHIND;
                double y = heroY + Math.sin(angle) * BEHIND;
                if (knight.canStandAt(x, y, battleView) && battleView.canSee(x, y, heroX, heroY))
                    return new Point2D(x, y);
            }
        }
        return new Point2D(knight.getCenterX(), knight.getCenterY()); // no free place: he stays where he is
    }

    // ---- For KnightEntity ----

    public boolean isActive() {
        return isActive;
    }

    public boolean canBeHit() {
        return dodgeTime >= SAFE_TIME;
    }

    // Between the two flashes he is nowhere, and can't do anything
    public boolean isGone() {
        return isGone;
    }

    // While he is gone, and while his figure opens from the line of light
    public boolean isInvisible() {
        return isGone || arriving.isHidingHim();
    }

    // He stood there calmly for a moment after the last dodge
    public boolean isReadyToSlam() {
        return isLast && dodgeTime >= SLAM_TIME;
    }

    // Where does he want to walk? 1: to the hero, -1: backward, away from the hero, 0: he stands.
    // way: where he walks now. wayToStop: pixels that he still needs to stop.
    public int getWay(int way, double wayToStop, double heroDistance) {
        if (isLast)
            return 0;
        if (way < 0)
            return heroDistance < BEHIND - wayToStop ? -1 : 0;
        if (way > 0)
            return heroDistance > BEHIND + wayToStop ? 1 : 0;
        if (heroDistance < TOO_CLOSE)
            return -1;
        return heroDistance > TOO_FAR ? 1 : 0;
    }
}
