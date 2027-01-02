package com.arena.ui.dragon;

import java.util.ArrayList;
import java.util.List;

import com.arena.model.Character;
import com.arena.model.Monster;
import com.arena.ui.BattleView;
import com.arena.ui.monster.MonsterEntity;

import javafx.scene.Node;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorInput;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;

// The second boss: big and slow, and it can look in 8 directions.
// It flies in and lands, then walks to the hero. Near the hero it bites or uses its tail, from far away
// it breathes fire, and it leaps away from a hero who stays near for too long.
// At half health it gets angry: faster, and with two bigger fire circles in a row.
public class DragonEntity extends MonsterEntity {
    // Directions: 0 is right, then clockwise in steps of 45 degrees.
    // There are only 5 different pictures. The left ones are the right ones, mirrored.
    private final String[] VIEWS = { "Right", "DownRight", "Down", "DownRight", "Right", "UpRight", "Up", "UpRight" };
    // Where the fire starts for each direction, from the middle of the Dragon
    private final double[] MOUTH_X = { 83, 59, 0, -59, -83, -59, 0, 59 };
    private final double[] MOUTH_Y = { -24, -4, 4, -4, -24, -44, -90, -44 };

    private final double TURN_TIME = 0.25; // seconds for 45 degrees
    private int direction = 2; // it lands looking down
    private double turnTimer = 0;

    private Ellipse shadow = new Ellipse(90, 32); // only while it is in the air
    private double height = 0; // pixels above the floor
    private ArrayList<Node> floorNodes = new ArrayList<>(); // everything that it draws on the floor

    private boolean isAngry = false;
    private final double ANGRY_SPEED = 65;

    // What it can do
    private DragonEntrance entrance = new DragonEntrance();
    private DragonRoar roar = new DragonRoar();
    private DragonBite bite = new DragonBite();
    private DragonTail tail = new DragonTail();
    private DragonBreath breath = new DragonBreath();
    private DragonLeap leap = new DragonLeap();
    private DragonRage rage = new DragonRage(this);
    private final double BITE_RANGE = 90;
    private final int BITES_BEFORE_TAIL = 2;

    // Death
    private final int FLOOR_FRAME = 7; // the picture where the body hits the floor
    private double deathTime = 0; // seconds
    private boolean hasHitFloor = false;

    // It turns red for a moment after a hit
    private final double FLASH_TIME = 0.12; // seconds
    private final Blend RED = new Blend(BlendMode.SRC_ATOP, null,
            new ColorInput(0, 0, 256, 256, Color.web("#ff2a2a", 0.5)));
    private double flashLeft = 0;

    public DragonEntity(Monster data, double spawnX, double spawnY) {
        super(data, spawnX, spawnY, 1, 1);
        shadow.setFill(Color.web("#100a14", 0.5));
        animator.switchAnimation("Fly_Down", true);
    }

    @Override
    public void addToPane(BattleView battleView) {
        super.addToPane(battleView);
        // On the floor, under everyone
        floorNodes.addAll(rage.getNodes());
        floorNodes.addAll(List.of(entrance.getLandingEffect().getGroup(), shadow, breath.getWarning().getCanvas(),
                tail.getWarning().getCanvas(), tail.getTrail().getCanvas(),
                leap.getBurst().getWarning().getCanvas()));
        battleView.getChildren().addAll(1, floorNodes);
        // Right behind its fire
        battleView.getChildren().remove(imageView);
        int place = battleView.getChildren().indexOf(battleView.getDragonFire().getCanvas());
        battleView.getChildren().add(place, imageView);
    }

    @Override
    public void removeFromPane(long now) {
        super.removeFromPane(now);
        if (isRemoved())
            pane.getChildren().removeAll(floorNodes);
    }

    @Override
    public void update(long now, double dt, Character hero, BattleView battleView) {
        stopAtHalfHealth();
        animator.setFrameTime(getFrameTime());
        animator.update(now);
        entrance.getLandingEffect().update(dt);
        flashLeft -= dt;
        imageView.setEffect(flashLeft > 0 ? RED : null);

        if (!isAlive()) {
            stopAttacks();
            updateDeath(now, battleView);
            updateDeathEffects(dt, battleView);
            return;
        }
        if (entrance.isActive()) {
            updateEntrance(dt, battleView);
            return;
        }
        if (leap.isInAir()) { // it always finishes the flight, also when the hero dies
            updateLeap(dt, battleView);
            return;
        }
        if (battleView.isDead()) {
            stopAttacks();
            show("Idle", true);
            return;
        }

        if (canBeHit())
            checkSword(hero, battleView);
        if (!isAlive())
            return; // it falls down in the next frame
        updateWaiting(dt, battleView);

        if (isAngry)
            rage.updateAfter(dt);
        if (isAngry && Math.random() < 14 * dt) // about 14 embers per second
            battleView.getDragonFire().addEmbers(getCenterX(), getCenterY(), 90, 40, 1);

        if (roar.isActive()) {
            roar.update(dt, battleView);
            showPicture("Roar", roar.getPicture());
        } else if (leap.isActive()) {
            updateLeap(dt, battleView);
        } else if (breath.isActive()) {
            updateBreath(dt, battleView);
        } else if (tail.isActive()) {
            updateTail(dt, battleView);
        } else if (bite.isActive()) {
            bite.update(dt, this, battleView);
            showPicture("Bite", bite.getPicture());
        } else {
            chooseAction(dt, battleView);
        }
    }

    private void updateWaiting(double dt, BattleView battleView) {
        turnTimer -= dt;
        if (!bite.isActive())
            bite.updateWait(dt);
        if (!tail.isActive())
            tail.updateWait(dt);
        if (!breath.isActive())
            breath.updateWait(dt);
        if (!roar.isActive() && !breath.isActive() && !leap.isActive())
            leap.updateTimes(dt, this, battleView);
    }

    // The first rule that fits wins
    private void chooseAction(double dt, BattleView battleView) {
        double heroAngle = getHeroAngle(battleView);
        boolean isBeside = Math.abs(getTurn(heroAngle)) > 70; // beside or behind the Dragon
        boolean wantsTail = isBeside || bite.getCount() >= BITES_BEFORE_TAIL;

        if (isWaitingForRage()) {
            battleView.startMovie(rage); // it gets angry in there
        } else if (leap.canStart(this, battleView)) {
            leap.start();
            bite.resetCount();
        } else if (isNear(battleView) && wantsTail && tail.isReady()) {
            tail.start(this);
            bite.resetCount();
        } else if (breath.canStart(this, battleView)) {
            breath.start(battleView);
        } else if (!isClose(battleView)) {
            walk(dt, battleView);
        } else if (!isInFront(heroAngle)) {
            show("Walk", true);
            turnTo(heroAngle);
        } else if (bite.isReady()) {
            bite.start();
        } else {
            turnTo(heroAngle);
            show("Idle", true);
        }
    }

    // Called by DragonRage
    public void becomeAngry() {
        isAngry = true;
        speed = ANGRY_SPEED;
        bite.becomeAngry();
        tail.becomeAngry();
        breath.becomeAngry();
        leap.becomeAngry();
    }

    // ---- For the movie scene in DragonRage ----

    public void startMovie() {
        imageView.setEffect(null); // not red from the last hit
        imageView.setViewOrder(BattleView.MOVIE);
        ((BattleView) pane).getDragonFire().getCanvas().setViewOrder(BattleView.MOVIE);
    }

    public void turnToPlayer(double dt) {
        turnTimer -= 3 * dt;
        turnTo(90); // down
        showPicture("Idle", 0);
    }

    public void showMoviePicture(int index) {
        direction = 2; // down
        animator.showFrame("Rage", index);
        mirror();
    }

    public void showRoarPicture(int index) {
        showPicture("Roar", index);
    }

    // Walk to the hero, but only in the direction it is looking
    private void walk(double dt, BattleView battleView) {
        double oldX = getX();
        double oldY = getY();
        walkToHero(speed * dt, battleView);

        double angle = getHeroAngle(battleView);
        if (getX() != oldX || getY() != oldY)
            angle = Math.toDegrees(Math.atan2(getY() - oldY, getX() - oldX)); // it can walk around a wall
        turnTo(angle);
        if (isInFront(angle))
            moveTo(getX(), getY()); // the hitbox too
        else
            moveTo(oldX, oldY); // still turning
        show("Walk", true);
    }

    private void updateBreath(double dt, BattleView battleView) {
        breath.update(dt, this, battleView);
        if (!breath.isActive()) {
            leap.resetTimes();
            show("Idle", true);
            return;
        }
        if (breath.isClosing()) {
            show("BreatheEnd", false);
            return;
        }
        turnTo(Math.toDegrees(Math.atan2(breath.getTargetY() - getCenterY(), breath.getTargetX() - getCenterX())));
        if (breath.isFiring())
            show("Fire", true);
        else
            showPicture("Aim", breath.getAimFrame());
    }

    private void updateTail(double dt, BattleView battleView) {
        tail.update(dt, this, battleView);
        if (tail.isAiming())
            showPicture("TailAim", tail.getPicture());
        else if (tail.isSpinning())
            showPicture("TailSpin", tail.getPicture());
        else
            showPicture("TailEnd", tail.getPicture());
    }

    // After the landing, the fire always comes, also if the hero is near again
    private void updateLeap(double dt, BattleView battleView) {
        leap.update(dt, this, battleView);
        if (leap.isInAir()) {
            turnTimer -= 3 * dt; // it turns 3 times as fast in the air
            turnTo(leap.getBurstAngle());
        } else {
            turnTo(getHeroAngle(battleView));
        }
        showPicture("Leap", leap.getPicture());
        if (!leap.isActive() && canSeeHero(battleView))
            breath.start(battleView);
    }

    // Called by DragonLeap. wind: how far it pushes a near hero.
    public void takeOff(BattleView battleView, double wind) {
        pushCloseHero(battleView, DragonTail.RADIUS, wind);
        addDust(battleView);
        shadow.setVisible(true);
    }

    // Called by DragonLeap
    public void touchDown(BattleView battleView) {
        setHeight(0, 1);
        shadow.setVisible(false); // the landing picture has its own shadow
        addDust(battleView);
        battleView.shakeScreen(3, 0.2);
    }

    private void addDust(BattleView battleView) {
        for (int i = 0; i < 16; i++) {
            battleView.getDragonFire().addSmoke(getCenterX() + Math.random() * 180 - 90,
                    getCenterY() + 25 + Math.random() * 30);
        }
    }

    // height: pixels above the floor. shadowSize: 1 is the full size.
    public void setHeight(double height, double shadowSize) {
        this.height = height;
        imageView.setTranslateY(DRAGON_Y - height);
        shadow.setCenterX(getCenterX());
        shadow.setCenterY(getCenterY() + 34); // at its feet
        shadow.setScaleX(shadowSize);
        shadow.setScaleY(shadowSize);
    }

    private void updateEntrance(double dt, BattleView battleView) {
        entrance.update(dt, this, battleView);
        if (!entrance.isActive()) { // it just landed
            shadow.setVisible(false); // the other pictures have their own shadow
            roar.start();
        }
    }

    // Push a hero who is closer than reach away, without damage
    public void pushCloseHero(BattleView battleView, double reach, double push) {
        if (getHeroDistance(battleView) < reach)
            battleView.getHeroEntity().push(Math.toRadians(getHeroAngle(battleView)), push);
    }

    // The screen shakes when the body hits the floor. Embers and smoke rise for 2 seconds.
    private void updateDeathEffects(double dt, BattleView battleView) {
        deathTime += dt;
        if (!hasHitFloor && animator.getFrameIndex() >= FLOOR_FRAME) {
            hasHitFloor = true;
            battleView.shakeScreen(6, 0.4);
            battleView.getDragonFire().addEmbers(getCenterX(), getCenterY() + 20, 140, 30, 30);
        }
        if (deathTime > 0.9 && deathTime < 2.9 && Math.random() < 25 * dt) {
            battleView.getDragonFire().addEmbers(getCenterX(), getCenterY() + 15, 120, 30, 1);
            battleView.getDragonFire().addSmoke(getCenterX() + Math.random() * 120 - 60, getCenterY() + 10);
        }
    }

    private void stopAttacks() {
        roar.stop();
        bite.stop();
        tail.stop();
        breath.stop();
        leap.stop();
        rage.hideGlow();
        shadow.setVisible(false);
    }

    // In the air it is in front of everyone, until its fire has to reach the hero. Its fire moves with it.
    @Override
    public void updateDepth() {
        super.updateDepth();
        boolean isBeforeBurst = leap.getBurst().isActive() && !leap.getBurst().isFiring();
        if (isAlive() && (entrance.isActive() || isBeforeBurst))
            imageView.setViewOrder(BattleView.FLYING);
        ((BattleView) pane).getDragonFire().getCanvas().setViewOrder(imageView.getViewOrder());
    }

    // Play an animation in the direction it is looking
    private void show(String name, boolean loop) {
        animator.switchAnimation(getAnimationName(name), loop);
        mirror();
    }

    // Show one picture of an animation in the direction it is looking
    private void showPicture(String name, int index) {
        animator.showFrame(getAnimationName(name), index);
        mirror();
    }

    private String getAnimationName(String name) {
        return (isAngry ? "Rage_" : "") + name + "_" + VIEWS[direction];
    }

    private void mirror() {
        imageView.setScaleX(isLookingLeft() ? -1 : 1);
    }

    public boolean isLookingLeft() {
        return direction >= 3 && direction <= 5;
    }

    public int getDirection() {
        return direction;
    }

    // Turn one step (45 degrees) to this angle, if it is time for it
    private void turnTo(double angle) {
        double turn = getTurn(angle);
        if (Math.abs(turn) > 30 && turnTimer <= 0) { // 30 and not 22.5, so it doesn't turn back and forth
            direction = (direction + (turn > 0 ? 1 : 7)) % 8; // 7 steps forward is 1 step back
            turnTimer = TURN_TIME;
        }
    }

    // Degrees from where it looks to this angle, from -180 to 180
    private double getTurn(double angle) {
        double turn = angle - direction * 45;
        while (turn > 180)
            turn -= 360;
        while (turn < -180)
            turn += 360;
        return turn;
    }

    private boolean isInFront(double angle) {
        return Math.abs(getTurn(angle)) <= 50;
    }

    // Degrees from the Dragon to the hero, and how far away the hero is
    public double getHeroAngle(BattleView battleView) {
        return Math.toDegrees(Math.atan2(battleView.getHeroEntity().getCenterY() - getCenterY(),
                battleView.getHeroEntity().getCenterX() - getCenterX()));
    }

    public double getHeroDistance(BattleView battleView) {
        return Math.hypot(battleView.getHeroEntity().getCenterX() - getCenterX(),
                battleView.getHeroEntity().getCenterY() - getCenterY());
    }

    public boolean canSeeHero(BattleView battleView) {
        return battleView.canSee(getCenterX(), getCenterY(), battleView.getHeroEntity().getCenterX(),
                battleView.getHeroEntity().getCenterY());
    }

    // Inside the reach of its tail: here it never starts a fire
    public boolean isNear(BattleView battleView) {
        return getHeroDistance(battleView) <= DragonTail.RADIUS;
    }

    public boolean canBite(BattleView battleView) {
        return isClose(battleView) && isInFront(getHeroAngle(battleView));
    }

    // Close enough for a bite. We look from above, so up and down distances look shorter. Count them more.
    private boolean isClose(BattleView battleView) {
        double dx = battleView.getHeroEntity().getCenterX() - getCenterX();
        double dy = battleView.getHeroEntity().getCenterY() - getCenterY();
        return Math.hypot(dx, dy * 1.3) <= BITE_RANGE;
    }

    // A hit never stops the Dragon
    @Override
    protected void showHurt() {
        flashLeft = FLASH_TIME;
    }

    // Nothing can hit it in the air, or at half health until the rage scene is over
    @Override
    public boolean canBeHit() {
        return isAlive() && !entrance.isActive() && !leap.isInAir() && !isWaitingForRage();
    }

    // At half health it finishes its attack first, and then the scene starts
    private boolean isWaitingForRage() {
        return !isAngry && data.getHp() <= data.getMaxHp() / 2;
    }

    // The last hit before the rage can't take more than half of the health
    private void stopAtHalfHealth() {
        if (isAlive() && isWaitingForRage())
            data.heal(data.getMaxHp() / 2 - data.getHp());
    }

    @Override
    public boolean isAngry() {
        return isAngry;
    }

    // Milliseconds per picture
    private long getFrameTime() {
        if (!isAlive())
            return 160;
        if (breath.isFiring())
            return 80;
        if (breath.isClosing())
            return 150;
        return 130;
    }

    public double getMouthX() {
        return getCenterX() + MOUTH_X[direction];
    }

    public double getMouthY() {
        return getCenterY() + MOUTH_Y[direction] - height;
    }
}
