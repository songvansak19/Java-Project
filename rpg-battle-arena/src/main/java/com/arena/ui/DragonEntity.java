package com.arena.ui;

import java.util.List;

import com.arena.model.Character;
import com.arena.model.Monster;

import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorInput;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;

// The second boss: big and slow, and it can look in 8 directions.
// It flies in and lands, then walks to the hero, bites, hits with its tail and breathes fire.
// At half health it gets angry: faster, and with two fire circles in a row.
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

    // Landing
    private final double FLY_TIME = 2; // seconds
    private final double FLY_HEIGHT = 420; // pixels
    private final double LANDING_RADIUS = 110;
    private double flyTimeLeft = FLY_TIME;
    private Ellipse shadow = new Ellipse(90, 32);
    private SlamEffect landingEffect = new SlamEffect(LANDING_RADIUS);

    // Bite
    private final double BITE_RANGE = 90;
    private final double BITE_WAIT = 0.8; // seconds between two bites
    private final double ANGRY_BITE_WAIT = 0.5;
    private final int BITE_FRAME = 3; // the picture where the mouth closes
    private double biteTimer = 0;
    private boolean isBiting = false;
    private boolean hasBitten = false;

    private DragonBreath breath = new DragonBreath();
    private DragonTail tail = new DragonTail();

    // It roars after the landing, and when it gets angry
    private final double ROAR_TIME = 1; // seconds
    private final double ROAR_START = 0.2; // before this it only lowers its head
    private double roarTime = ROAR_TIME; // seconds since the roar started
    private boolean isAngry = false;
    private final double ANGRY_SPEED = 65;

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
        updateFlying(0);
    }

    @Override
    public void addToPane(BattleView battleView) {
        super.addToPane(battleView);
        // On the floor, under everyone
        battleView.getChildren().addAll(1, List.of(landingEffect.getGroup(), shadow,
                breath.getWarning().getCanvas(), tail.getWarning().getCanvas()));
        // The Dragon is big, so draw it behind the hero. Then the player can always see the hero.
        battleView.getChildren().remove(imageView);
        int place = battleView.getChildren().indexOf(battleView.getDragonFire().getCanvas());
        battleView.getChildren().add(place, imageView);
    }

    @Override
    public void removeFromPane(long now) {
        super.removeFromPane(now);
        if (isRemoved())
            pane.getChildren().removeAll(landingEffect.getGroup(), shadow, breath.getWarning().getCanvas(),
                    tail.getWarning().getCanvas());
    }

    @Override
    public void update(long now, double dt, Character hero, BattleView battleView) {
        animator.setFrameTime(getFrameTime());
        animator.update(now);
        landingEffect.update(dt);
        flashLeft -= dt;
        imageView.setEffect(flashLeft > 0 ? RED : null);

        if (!isAlive()) {
            stopAttacks();
            updateDeath(now, battleView);
            updateDeathEffects(dt, battleView);
            return;
        }
        if (flyTimeLeft > 0) {
            updateFlying(dt);
            if (flyTimeLeft <= 0)
                land(battleView);
            return;
        }
        if (battleView.isDead()) {
            stopAttacks();
            show("Idle", true);
            return;
        }

        checkSword(hero, battleView);
        turnTimer -= dt;
        biteTimer -= dt;
        if (!breath.isActive())
            breath.updateWait(dt);
        if (!tail.isActive())
            tail.updateWait(dt);

        if (isAngry && Math.random() < 14 * dt) // about 14 embers per second
            battleView.getDragonFire().addEmbers(getCenterX(), getCenterY(), 90, 40, 1);

        if (isRoaring()) {
            updateRoar(dt, battleView);
        } else if (breath.isActive()) {
            updateBreath(dt, battleView);
        } else if (tail.isActive()) {
            updateTail(dt, battleView);
        } else if (isBiting) {
            updateBite(hero, battleView);
        } else {
            chooseAction(dt, battleView);
        }
    }

    private void chooseAction(double dt, BattleView battleView) {
        double heroAngle = getHeroAngle(battleView);
        boolean isClose = isClose(battleView);

        if (!isAngry && data.getHp() <= data.getMaxHp() / 2) {
            becomeAngry();
        } else if (isClose && tail.isReady() && Math.abs(getTurn(heroAngle)) > 110) { // the hero is behind it
            tail.start();
            show("Idle", true);
        } else if (breath.canStart(this, battleView)) {
            breath.start();
        } else if (!isClose) {
            walk(dt, battleView);
        } else if (!isInFront(heroAngle)) {
            show("Walk", true);
            turnTo(heroAngle);
        } else if (biteTimer <= 0) {
            isBiting = true;
            hasBitten = false;
            show("Bite", false);
        } else {
            turnTo(heroAngle);
            show("Idle", true);
        }
    }

    private void becomeAngry() {
        isAngry = true;
        speed = ANGRY_SPEED;
        breath.becomeAngry();
        tail.becomeAngry();
        roarTime = 0;
    }

    private boolean isRoaring() {
        return roarTime < ROAR_TIME;
    }

    private void updateRoar(double dt, BattleView battleView) {
        boolean isLoud = roarTime >= ROAR_START;
        roarTime += dt;
        if (roarTime < ROAR_START) {
            showFrame("Roar", 0);
            return;
        }

        showFrame("Roar", 1 + (int) (roarTime / 0.08) % 3);
        battleView.shakeScreen(3, 0.1);
        if (isAngry && !isLoud) { // the angry roar just got loud
            battleView.getDragonFire().addEmbers(getCenterX(), getCenterY() - 10, 130, 70, 50);
            pushCloseHero(battleView);
        }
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

    private void updateBite(Character hero, BattleView battleView) {
        if (animator.getFrameIndex() >= BITE_FRAME && !hasBitten) {
            hasBitten = true;
            if (isClose(battleView) && isInFront(getHeroAngle(battleView)))
                biteHero(hero, battleView);
        }
        if (animator.isFinished()) {
            isBiting = false;
            biteTimer = isAngry ? ANGRY_BITE_WAIT : BITE_WAIT;
        }
    }

    private void biteHero(Character hero, BattleView battleView) {
        data.attack(hero);
        battleView.shakeScreen(2, 0.12);
    }

    private void updateBreath(double dt, BattleView battleView) {
        breath.update(dt, this, battleView);
        if (breath.isClosing()) {
            show("BreatheEnd", false);
            return;
        }
        turnTo(Math.toDegrees(Math.atan2(breath.getTargetY() - getCenterY(), breath.getTargetX() - getCenterX())));
        if (breath.isFiring())
            show("Fire", true);
        else
            showFrame("Aim", breath.getAimFrame());
    }

    private void updateTail(double dt, BattleView battleView) {
        tail.update(dt, this, battleView);
        if (tail.isSpinning()) {
            int start = direction;
            direction = (direction + tail.getSpinSteps()) % 8;
            show("Idle", true);
            direction = start; // after the full turn it looks the same way again
        }
    }

    // The shadow grows while the Dragon comes down
    private void updateFlying(double dt) {
        flyTimeLeft = Math.max(flyTimeLeft - dt, 0);
        double height = flyTimeLeft / FLY_TIME; // from 1 to 0
        imageView.setViewOrder(-2); // in front of everyone
        imageView.setTranslateY(DRAGON_Y - FLY_HEIGHT * Math.pow(height, 1.5));
        shadow.setCenterX(getCenterX());
        shadow.setCenterY(getCenterY() + 34); // at its feet
        shadow.setScaleX(1 - 0.65 * height);
        shadow.setScaleY(1 - 0.65 * height);
    }

    private void land(BattleView battleView) {
        imageView.setViewOrder(0);
        shadow.setVisible(false); // the other pictures have their own shadow
        landingEffect.showReach(getCenterX(), getCenterY() + 20);
        landingEffect.start();
        battleView.shakeScreen(7, 0.3);
        pushCloseHero(battleView);
        roarTime = 0;
    }

    // Push a hero who stands too close 2 tiles away, without damage
    private void pushCloseHero(BattleView battleView) {
        double distance = Math.hypot(battleView.getHeroEntity().getCenterX() - getCenterX(),
                battleView.getHeroEntity().getCenterY() - getCenterY());
        if (distance < LANDING_RADIUS)
            battleView.getHeroEntity().push(Math.toRadians(getHeroAngle(battleView)), 100);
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
        isBiting = false;
        roarTime = ROAR_TIME;
        if (breath.isActive())
            breath.stop();
        if (tail.isActive())
            tail.stop();
        shadow.setVisible(false);
    }

    // Play an animation in the direction it is looking
    private void show(String name, boolean loop) {
        animator.switchAnimation(getAnimationName(name), loop);
        mirror();
    }

    // Show one picture of an animation in the direction it is looking
    private void showFrame(String name, int index) {
        animator.showFrame(getAnimationName(name), index);
        mirror();
    }

    private String getAnimationName(String name) {
        return (isAngry ? "Rage_" : "") + name + "_" + VIEWS[direction];
    }

    private void mirror() {
        boolean isLeft = direction >= 3 && direction <= 5;
        imageView.setScaleX(isLeft ? -1 : 1);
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

    private double getHeroAngle(BattleView battleView) {
        return Math.toDegrees(Math.atan2(battleView.getHeroEntity().getCenterY() - getCenterY(),
                battleView.getHeroEntity().getCenterX() - getCenterX()));
    }

    // We look from above, so up and down distances look shorter. Count them more.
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

    // Nothing can hit it in the air
    @Override
    public boolean canBeHit() {
        return isAlive() && flyTimeLeft <= 0;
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
        return isBiting ? 90 : 130;
    }

    public double getMouthX() {
        return getCenterX() + MOUTH_X[direction];
    }

    public double getMouthY() {
        return getCenterY() + MOUTH_Y[direction];
    }
}
