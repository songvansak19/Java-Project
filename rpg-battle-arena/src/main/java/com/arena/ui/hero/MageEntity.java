package com.arena.ui.hero;

import com.arena.model.Character;
import com.arena.ui.BattleView;

import javafx.collections.ObservableList;
import javafx.scene.Node;

// The Mage in the arena: shoots fireballs, and a ring of 8 big ones with Q (Fire Ring).
// After the Fire Ring, the Mage shoots free and faster blue fireballs for a while.
public class MageEntity extends HeroEntity {
    private final double FIREBALL_COST = 15;
    private final double FIRE_RING_COST = 60;
    private final int FIRE_RING_COUNT = 8; // number of fireballs
    private final double FIRE_RING_RADIUS = 20; // how far from the Mage they start
    private FireBallType fireBallType = FireBallType.NORMAL;

    // Blue fire
    private final double BLUE_FIRE_TIME = 5; // seconds
    private final String BLUE_COLOR = "#2ce8f5";
    private final int BLUE_LAST_FRAME = 6; // blue shots skip the end of the staff swing
    private double blueFireLeft = 0;
    private BlueFireEffect blueFireEffect = new BlueFireEffect(imageView);

    private boolean isHoldingMouse = false; // keeps shooting while it is held
    private boolean isSpecialWaiting = false; // Q was pressed during a shot

    public MageEntity(Character data, BattleView battleView) {
        super(data, battleView, -1); // the pictures look to the left
        final double SIZE = 64;
        addAnimation("idle", "Mage_Idle.png", SIZE);
        addAnimation("walk", "Mage_Walk.png", SIZE);
        addAnimation("attack", "Mage_Attack.png", SIZE);
        addAnimation("special", "Mage_Special.png", SIZE);
        addAnimation("death", "Mage_Death.png", SIZE);
        animator.switchAnimation("idle", true);

        // The Mage image is smaller than 200x200, so move it to the center
        imageView.setTranslateX((200 - SIZE) / 2);
        imageView.setTranslateY((200 - SIZE) / 2);
    }

    @Override
    public void addToPane() {
        super.addToPane();
        ObservableList<Node> children = battleView.getChildren();
        children.add(children.indexOf(imageView) + 1, blueFireEffect.getSparks()); // in front of the Mage
        blueFireEffect.getSparks().viewOrderProperty().bind(imageView.viewOrderProperty()); // always together
        children.add(1, blueFireEffect.getCircle()); // on the floor, under everyone
    }

    // ---- Keyboard and mouse ----

    @Override
    public void pressAttack() {
        isHoldingMouse = true;
        super.pressAttack();
    }

    @Override
    public void releaseAttack() {
        isHoldingMouse = false;
    }

    @Override
    public void pressSpecial() {
        if (isAttack)
            isSpecialWaiting = true; // use it after this shot
        else
            super.pressSpecial();
    }

    @Override
    public void releaseAll() {
        super.releaseAll();
        isHoldingMouse = false;
        isSpecialWaiting = false;
    }

    // ---- Attacks ----

    // Each fireball costs stamina, but blue ones are free
    @Override
    protected void tryAttack() {
        if (!canAttack() || (!isBlueFire() && !attackStamina.use(FIREBALL_COST)))
            return;
        fireBallType = isBlueFire() ? FireBallType.BLUE : FireBallType.NORMAL;
        startAttack("attack", false);
    }

    @Override
    protected void trySpecialAttack() {
        if (!canAttack() || isBlueFire() || !attackStamina.use(FIRE_RING_COST))
            return;
        fireBallType = FireBallType.BIG;
        startAttack("special", true);
    }

    @Override
    protected void updateState() {
        super.updateState();
        if (!isAttack)
            keepAttacking();
    }

    // Keep shooting while the left mouse button is held
    private void keepAttacking() {
        if (isSpecialWaiting) {
            isSpecialWaiting = false;
            trySpecialAttack();
        }
        if (isHoldingMouse)
            tryAttack(); // does nothing if the Fire Ring just started
    }

    private boolean isBlueShot() {
        return isAttack && fireBallType == FireBallType.BLUE;
    }

    @Override
    protected boolean isAttackOver() {
        return super.isAttackOver() || (isBlueShot() && animator.getFrameIndex() >= BLUE_LAST_FRAME);
    }

    // The Mage shoots when the staff glows (frame 4), or hits the floor (frame 5)
    @Override
    protected void updateAttack() {
        int shootFrame = isSpecial ? 5 : 4;
        if (!isAttack || hasShot || animator.getFrameIndex() != shootFrame)
            return;

        hasShot = true;
        if (isSpecial) {
            for (int i = 0; i < FIRE_RING_COUNT; i++) {
                double angle = 2 * Math.PI * i / FIRE_RING_COUNT; // spread around the circle
                shoot(angle, FIRE_RING_RADIUS);
            }
            battleView.getFireParticles().addBlast(getCenterX(), getCenterY());
            battleView.shakeScreen(3.5, 0.15); // half as strong as the slam
            startBlueFire();
        } else {
            shoot(movement.getAttackAngle(), 0);
        }
    }

    // distance: how far from the Mage the fireball starts
    private void shoot(double angle, double distance) {
        double x = getCenterX() + Math.cos(angle) * distance;
        double y = getCenterY() + Math.sin(angle) * distance;
        battleView.addFireBall(new FireBall(x, y, angle, fireBallType));
    }

    // ---- Blue fire ----

    private boolean isBlueFire() {
        return blueFireLeft > 0;
    }

    private void startBlueFire() {
        blueFireLeft = BLUE_FIRE_TIME;
        attackStamina.setColor(BLUE_COLOR);
        blueFireEffect.start();
    }

    private void stopBlueFire() {
        blueFireLeft = 0;
        attackStamina.setColor(ATTACK_COLOR);
        attackLabel.setText(getAttackName());
        blueFireEffect.stop();
    }

    @Override
    protected void updateEffects(double dt) {
        if (!isBlueFire())
            return;

        blueFireLeft -= dt;
        if (blueFireLeft <= 0 || isDead()) {
            stopBlueFire();
            return;
        }
        attackLabel.setText(String.format("Blue fire: %.1f s", blueFireLeft));
        blueFireEffect.update(dt);
    }

    // The attack bar waits until the blue fire is over
    @Override
    protected boolean canRefillAttack() {
        return !isBlueFire();
    }

    @Override
    protected String getAttackName() {
        return "Fireball / Fire Ring (Q)";
    }

    // The Mage attacks faster than the normal animation speed
    @Override
    protected long getFrameTime() {
        if (isBlueShot())
            return 30; // 2 times faster than a normal shot
        if (isAttack)
            return isSpecial ? 70 : 45;
        return 100;
    }
}
