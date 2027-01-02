package com.arena.ui.dragon;

import com.arena.ui.BattleView;
import com.arena.ui.effect.CircleWarning;

// The Dragon's tail hit, against a hero who is near:
// wait -> wind-up -> it spins around once -> the heavy tail swings too far, comes back and rests.
// Wind-up: a circle blinks, it lifts its tail, rattles with it, and pulls it back to one side.
// The spin is like a whip: slow at first, very fast in the middle and slow again.
// The tail hits the hero at the moment when it passes, and pushes the hero away.
// Every picture stays for 0.08 seconds, so the three parts look like one movement.
public class DragonTail {
    public static final double RADIUS = 119.5; // a hero inside this circle is "near"

    private final double WAIT = 3; // seconds
    private final double ANGRY_WAIT = 2;
    private double aimTime = 0.8; // the wind-up, shorter when it is angry
    private final double SPIN_TIME = 0.8;
    private final int SPIN_PICTURES = 10;
    private final double END_TIME = 0.4;
    private final double CROUCH = 0.7; // after this part of the wind-up it crouches and pulls its tail back

    private final int DAMAGE = 15;
    private final double PUSH = 100; // at least 2 tiles
    private final double SAFE_DISTANCE = 160; // the push ends at least this far from the Dragon

    // Degrees, measured from straight behind the Dragon in the direction of the spin
    private final double PULLED = -37; // the tail starts here, because it was pulled to one side
    private final double SWING = 56; // during the spin it catches up with the body, and runs past it
    private final double TAIL_WIDTH = 20;

    private double waitTime = 0;
    private double time = 0; // seconds since the circle appeared
    private double back; // the angle straight behind the Dragon
    private int way; // 1: it spins clockwise, -1: the other way
    private double tailTurn; // where the tail is
    private boolean isActive = false;
    private boolean isAngry = false;
    private boolean hasHitHero = false;

    private CircleWarning warning = new CircleWarning(RADIUS);
    private TailTrail trail = new TailTrail(RADIUS);

    // From now on, wait less and attack faster
    public void becomeAngry() {
        isAngry = true;
        aimTime = 0.6;
    }

    public void updateWait(double dt) {
        waitTime -= dt;
    }

    public boolean isReady() {
        return waitTime <= 0;
    }

    public void start(DragonEntity dragon) {
        isActive = true;
        time = 0;
        hasHitHero = false;
        back = dragon.getDirection() * 45 + 180;
        way = dragon.isLookingLeft() ? -1 : 1; // its left pictures are mirrored, so it also spins mirrored
        tailTurn = PULLED;
        trail.start(dragon.getCenterX(), dragon.getCenterY(), way, isAngry);
    }

    public void stop() {
        isActive = false;
        waitTime = isAngry ? ANGRY_WAIT : WAIT;
        warning.hide();
        trail.hide();
    }

    public void update(double dt, DragonEntity dragon, BattleView battleView) {
        time += dt;
        if (isAiming()) {
            windUp(dt, dragon, battleView);
        } else if (isSpinning()) {
            warning.hide(); // the attack starts, so the warning is over
            spin(dt, dragon, battleView);
        } else {
            // The trail fades out
            if (time >= aimTime + SPIN_TIME + END_TIME)
                stop();
        }
        trail.update(dt);
    }

    private void windUp(double dt, DragonEntity dragon, BattleView battleView) {
        double progress = time / aimTime; // from 0 to 1
        boolean isBright = (int) (time / 0.1) % 2 == 1; // blink
        warning.draw(dragon.getCenterX(), dragon.getCenterY(), time, progress, isBright);
        trail.addWind(back + way * PULLED, progress);

        if (progress < CROUCH)
            return;
        if (Math.random() < 28 * dt) // about 28 per second: dust where the claws scratch the floor
            battleView.getDragonFire().addSmoke(dragon.getCenterX() + Math.random() * 150 - 75,
                    dragon.getCenterY() + 36 + Math.random() * 14);
        if (isAngry && Math.random() < 50 * dt)
            addTailEmbers(dragon, battleView);
    }

    // Embers from the glowing end of the tail. We look from the side, so up and down are drawn shorter.
    private void addTailEmbers(DragonEntity dragon, BattleView battleView) {
        double angle = Math.toRadians(back + way * PULLED);
        battleView.getDragonFire().addEmbers(dragon.getCenterX() + Math.cos(angle) * 115,
                dragon.getCenterY() + 13 + Math.sin(angle) * 41, 24, 24, 2);
    }

    private void spin(double dt, DragonEntity dragon, BattleView battleView) {
        double lastTurn = tailTurn;
        tailTurn = 360 * getSpinProgress() + PULLED + SWING * getSpinPart() * getSpinPart();
        double tailAngle = back + way * tailTurn;
        if (tailTurn > lastTurn) // the next picture
            trail.addTail(tailAngle, tailTurn - lastTurn, getSpinSpeed());
        if (lastTurn < 180 && tailTurn >= 180) // about half a turn: here it is the fastest
            battleView.shakeScreen(6, 0.3);
        addDust(dt, tailAngle, dragon, battleView);

        // Did the tail pass the hero since the last frame?
        double heroTurn = getHeroTurn(dragon, battleView);
        boolean isPassing = heroTurn >= lastTurn - TAIL_WIDTH && heroTurn <= tailTurn + TAIL_WIDTH;
        if (isPassing && !hasHitHero && dragon.isNear(battleView)) {
            hasHitHero = true;
            battleView.getHero().takeDamage(DAMAGE);
            battleView.shakeScreen(9, 0.25);
            battleView.getFireParticles().addHit(battleView.getHeroEntity().getCenterX(),
                    battleView.getHeroEntity().getCenterY(), isAngry);
            double push = Math.max(PUSH, SAFE_DISTANCE - dragon.getHeroDistance(battleView));
            battleView.getHeroEntity().push(Math.toRadians(dragon.getHeroAngle(battleView)), push);
        }
    }

    // Where the hero is, in the same degrees as tailTurn
    private double getHeroTurn(DragonEntity dragon, BattleView battleView) {
        double first = PULLED - TAIL_WIDTH; // the first place that the tail can hit
        double turn = way * (dragon.getHeroAngle(battleView) - back) - first;
        return (turn % 360 + 360) % 360 + first;
    }

    // Dust around the end of the tail, or sparks that fly off if it's angry. The faster the tail, the more.
    private void addDust(double dt, double tailAngle, DragonEntity dragon, BattleView battleView) {
        if (Math.random() > 130 * getSpinSpeed() * dt) // up to 130 per second
            return;
        double distance = RADIUS - 40 + Math.random() * 60;
        double x = dragon.getCenterX() + Math.cos(Math.toRadians(tailAngle)) * distance;
        double y = dragon.getCenterY() + Math.sin(Math.toRadians(tailAngle)) * distance;
        if (isAngry)
            battleView.getDragonFire().addSparks(x, y, Math.toRadians(tailAngle + way * 90), 3);
        else
            battleView.getDragonFire().addSmoke(x, y);
    }

    private int getSpinPicture() {
        return Math.min((int) ((time - aimTime) / SPIN_TIME * SPIN_PICTURES), SPIN_PICTURES - 1);
    }

    // How much time of the spin is over, from 0 to 1. It jumps from picture to picture, and the trail
    // and the hit use it too. So the tail hits exactly where we see it.
    private double getSpinPart() {
        return (getSpinPicture() + 0.5) / SPIN_PICTURES;
    }

    // How much of the turn is done, from 0 to 1. Small numbers to the power of 3 get very small,
    // so it starts slowly, is 3 times as fast in the middle, and ends slowly.
    private double getSpinProgress() {
        double part = getSpinPart();
        if (part < 0.5)
            return 4 * Math.pow(part, 3);
        return 1 - 4 * Math.pow(1 - part, 3); // the second half is the first one backwards
    }

    // From 0 (slow) to 1 (the fastest moment, in the middle)
    private double getSpinSpeed() {
        double toEnd = Math.min(getSpinPart(), 1 - getSpinPart()); // from 0 to 0.5 and back to 0
        return 4 * toEnd * toEnd;
    }

    // True from the first warning until the tail rests
    public boolean isActive() {
        return isActive;
    }

    public boolean isAiming() {
        return isActive && time < aimTime;
    }

    public boolean isSpinning() {
        return isActive && time >= aimTime && time < aimTime + SPIN_TIME;
    }

    // Which of the 10 "TailAim", 10 "TailSpin" or 5 "TailEnd" pictures to show
    public int getPicture() {
        if (isAiming())
            return (int) (time / aimTime * 10);
        if (isSpinning())
            return getSpinPicture();
        return Math.min((int) ((time - aimTime - SPIN_TIME) / END_TIME * 5), 4);
    }

    public CircleWarning getWarning() {
        return warning;
    }

    public TailTrail getTrail() {
        return trail;
    }
}
