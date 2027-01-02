package com.arena.ui.hero;

import java.util.Set;

import com.arena.model.Character;
import com.arena.ui.BattleView;
import com.arena.ui.effect.Animator;
import com.arena.ui.monster.MonsterEntity;

import javafx.geometry.Point2D;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;

// The hero in the arena: picture, movement, dash, stun, HP bar and stamina.
// The attacks are different for each hero, so they are in MageEntity and WarriorEntity.
public abstract class HeroEntity {
    private final double START = 100; // x and y at the start of the battle
    private final double HITBOX_WIDTH = 30;
    private final double HITBOX_HEIGHT = 40;

    protected BattleView battleView;
    protected Character data;

    protected ImageView imageView = new ImageView();
    protected Animator animator = new Animator(imageView);
    protected Movement movement;
    private Rectangle hitbox;
    private Rectangle attackHitbox;
    private ProgressBar hpBar = new ProgressBar(1.0);

    protected boolean isAttack = false;
    protected boolean isSpecial = false; // true if the current attack is the special attack
    protected boolean hasShot = false; // shoot or slam only once per attack
    private boolean isDead = false;

    // Stamina
    protected final String ATTACK_COLOR = "#ff9a2e";
    private final double DASH_COST = 30;
    private Stamina dashStamina = new Stamina("#3aa0ff");
    protected Stamina attackStamina = new Stamina(ATTACK_COLOR);
    protected Label attackLabel = BattleView.whiteLabel("");

    // Aiming arc around the hero
    private final double ARC_RADIUS = 35;
    private final double ARC_LENGTH = 60; // degrees
    private Arc aimArc = new Arc(0, 0, ARC_RADIUS, ARC_RADIUS, 0, ARC_LENGTH);

    // The Vampire's dash, the Dragon's leap and the Frostfire Knight's slam stun the hero
    private final double STUN_TIME = 1; // seconds
    private final double EARLY_DASH = 0.1; // the dash key already works this long before the stun ends
    private double stunTimeLeft = 0;
    private boolean isDashWaiting = false; // the dash key was pressed just before the end of the stun
    private Label stunLabel = new Label("Stunned!");

    // The Frostfire Knight's flames hold the hero: walking is slow, but a dash works as always
    private double slowTimeLeft = 0;

    // The Dragon and the Frostfire Knight push the hero away
    private final double PUSH_SPEED = 600; // pixels per second
    private double pushLeft = 0; // pixels
    private double pushAngle = 0;

    // facingRight: 1 if the pictures look to the right, -1 if they look to the left
    public HeroEntity(Character data, BattleView battleView, double facingRight) {
        this.data = data;
        this.battleView = battleView;

        imageView.setLayoutX(START);
        imageView.setLayoutY(START);
        imageView.setScaleX(facingRight);
        imageView.setSmooth(false);
        animator.makeSharp();

        hpBar.setPrefSize(70, 10);
        hpBar.setStyle("-fx-border-width: 1px; -fx-accent: #2ec42e;");

        hitbox = new Rectangle((200 - HITBOX_WIDTH) / 2, (200 - HITBOX_HEIGHT) / 2, HITBOX_WIDTH, HITBOX_HEIGHT);
        hitbox.setFill(Color.TRANSPARENT);
        attackHitbox = new Rectangle(HITBOX_WIDTH, HITBOX_HEIGHT);
        attackHitbox.setFill(Color.TRANSPARENT);
        attackHitbox.setVisible(false);

        movement = new Movement(imageView, facingRight, hitbox, attackHitbox, battleView.getWalls(), hpBar);

        aimArc.setType(ArcType.OPEN);
        aimArc.setFill(null);
        aimArc.setStroke(Color.WHITE);
        aimArc.setStrokeWidth(3);
        aimArc.setStrokeLineCap(StrokeLineCap.ROUND);
        aimArc.setOpacity(0.7);

        stunLabel.setStyle("-fx-text-fill: #ffd15c; -fx-font-size: 16px; -fx-font-weight: bold;");
        stunLabel.setVisible(false);

        aimArc.setViewOrder(BattleView.BARS);
        hpBar.setViewOrder(BattleView.BARS);
        stunLabel.setViewOrder(BattleView.BARS);
    }

    protected void addAnimation(String name, String fileName, double size) {
        animator.addAnimation(name, new Image("assets/heroes/" + fileName, 0, size, true, false));
    }

    public void addToPane() {
        battleView.getChildren().addAll(aimArc, attackHitbox, hitbox, hpBar, imageView, stunLabel);
    }

    // ---- Different for each hero ----

    // Left click
    protected abstract void tryAttack();

    // Q key
    protected abstract void trySpecialAttack();

    // Called every frame: do the damage at the right picture of the attack
    protected abstract void updateAttack();

    // Called every frame: move the effects around the hero
    protected abstract void updateEffects(double dt);

    protected abstract String getAttackName();

    // Milliseconds per picture
    protected abstract long getFrameTime();

    // True while the sword can hit a monster
    public boolean isSwinging() {
        return false;
    }

    protected boolean canMove() {
        return true;
    }

    protected boolean canRefillAttack() {
        return true;
    }

    protected boolean isAttackOver() {
        return animator.isFinished();
    }

    // ---- Keyboard and mouse (called by BattleView) ----

    public void pressAttack() {
        tryAttack();
    }

    public void releaseAttack() {
    }

    public void pressSpecial() {
        trySpecialAttack();
    }

    // Forget held keys (used by the menu)
    public void releaseAll() {
        movement.getKeys().clear();
    }

    public Set<KeyCode> getKeys() {
        return movement.getKeys();
    }

    private boolean isWalking() {
        return getKeys().contains(KeyCode.W) || getKeys().contains(KeyCode.S)
                || getKeys().contains(KeyCode.A) || getKeys().contains(KeyCode.D);
    }

    // Dash while moving
    public void tryDash() {
        if (isStunned())
            isDashWaiting = stunTimeLeft <= EARLY_DASH;
        else if (!isDead && canMove() && !movement.isDashing() && isWalking()
                && dashStamina.use(DASH_COST)) {
            movement.startDash();
        }
    }

    // ---- Attacks ----

    protected boolean canAttack() {
        return !isAttack && !isDead && !isStunned();
    }

    // Play the animation and aim at the mouse
    protected void startAttack(String animation, boolean isSpecial) {
        isAttack = true;
        hasShot = false;
        this.isSpecial = isSpecial;
        animator.switchAnimation(animation, false);
        Point2D mouse = battleView.getMouse();
        movement.setMousePos(mouse.getX(), mouse.getY());
    }

    // True in the last moment before the sword or the slam hits this monster. Fireballs know it themselves.
    public boolean isAboutToHit(MonsterEntity monster) {
        return false;
    }

    // ---- Every frame ----

    public void update(long now, double dt) {
        hpBar.setProgress((double) data.getHp() / data.getMaxHp());
        updateState();
        animator.setFrameTime(getFrameTime());
        animator.update(now);
        updateAttack();

        if (!isDead && !isStunned() && canMove())
            movement.update(dt, isAttack);
        updatePush(dt);
        updateStun(dt);
        updateSlow(dt);
        dashStamina.update(dt);
        if (canRefillAttack())
            attackStamina.update(dt);
        updateEffects(dt);
        updateAimArc();
    }

    // Called every frame by BattleView
    public void updateDepth() {
        imageView.setViewOrder(BattleView.getDepth(getCenterY() + HITBOX_HEIGHT / 2));
    }

    // Die, finish an attack, walk or stand
    protected void updateState() {
        if (!data.isAlive()) {
            if (!isDead) {
                isDead = true;
                isAttack = false; // stop an attack that was not finished
                animator.switchAnimation("death", false);
            }
        } else if (isAttack) {
            if (isAttackOver()) {
                isAttack = false;
                animator.switchAnimation("idle", true); // so the next attack can start
            }
        } else if (isWalking() && !isStunned()) {
            animator.switchAnimation("walk", true);
        } else {
            animator.switchAnimation("idle", true);
        }
    }

    // The arc points at the mouse, or at the clicked direction while attacking
    private void updateAimArc() {
        Point2D mouse = battleView.getMouse();
        double angle = Math.atan2(mouse.getY() - getCenterY(), mouse.getX() - getCenterX());
        if (isAttack)
            angle = movement.getAttackAngle();

        aimArc.setCenterX(getCenterX());
        aimArc.setCenterY(getCenterY());
        // JavaFX arcs turn the opposite way, so the angle is negative
        aimArc.setStartAngle(-Math.toDegrees(angle) - ARC_LENGTH / 2);
        aimArc.setVisible(!isDead);
    }

    // ---- What monsters do to the hero ----

    // Stop everything the hero is doing (called when the Vampire's dash hits)
    public void stun() {
        stun(STUN_TIME);
    }

    public void stun(double seconds) {
        stunTimeLeft = seconds;
        isDashWaiting = false;
        isAttack = false;
        movement.stopDash();
    }

    public boolean isStunned() {
        return stunTimeLeft > 0;
    }

    private void updateStun(double dt) {
        stunTimeLeft -= dt;
        if (isDashWaiting && !isStunned()) {
            isDashWaiting = false;
            tryDash();
        }
        stunLabel.setVisible(isStunned() && !isDead);
        stunLabel.setLayoutX(getX() + 65);
        stunLabel.setLayoutY(getY() + 25); // above the HP bar
    }

    // Walk slowly for some time
    public void slow(double seconds) {
        slowTimeLeft = seconds;
    }

    private void updateSlow(double dt) {
        slowTimeLeft -= dt;
        boolean isSlow = slowTimeLeft > 0 && !isDead;
        movement.setSlow(isSlow);
        if (isSlow && Math.random() < 30 * dt) // about 30 small flames per second at the feet
            battleView.getFloorFire().addBlueFlame(getCenterX() + Math.random() * 30 - 15,
                    getCenterY() + HITBOX_HEIGHT / 2, true);
    }

    // All the dash energy is back at once
    public void fillDash() {
        dashStamina.fill();
    }

    // Push the hero in this direction. A Warrior who jumps for the slam can't be pushed.
    public void push(double angle, double distance) {
        if (!canMove())
            return;
        movement.stopDash();
        pushAngle = angle;
        pushLeft = distance;
    }

    private void updatePush(double dt) {
        if (pushLeft <= 0)
            return;

        double step = Math.min(PUSH_SPEED * dt, pushLeft);
        double x = getX() + Math.cos(pushAngle) * step;
        double y = getY() + Math.sin(pushAngle) * step;
        if (hitsWall(x, y)) {
            pushLeft = 0;
            return;
        }
        pushLeft -= step;
        imageView.setLayoutX(x);
        imageView.setLayoutY(y);
        hitbox.setLayoutX(x);
        hitbox.setLayoutY(y);
        hpBar.setLayoutX(x + 60);
        hpBar.setLayoutY(y + 50);
    }

    // True if the hero would touch a wall at x, y
    public boolean hitsWall(double x, double y) {
        return battleView.hitsWall(x, y, HITBOX_WIDTH, HITBOX_HEIGHT);
    }

    // ---- Getter methods ----

    // Labels and bars for the corner of the screen
    public VBox getStaminaBox() {
        attackLabel.setText(getAttackName());
        VBox box = new VBox(4, BattleView.whiteLabel("Dash (Shift)"), dashStamina.getBar(),
                attackLabel, attackStamina.getBar());
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        box.setMouseTransparent(true); // clicks go through to the game
        return box;
    }

    public Character getData() {
        return data;
    }

    public double getX() {
        return imageView.getLayoutX();
    }

    public double getY() {
        return imageView.getLayoutY();
    }

    // The middle of the body
    public double getCenterX() {
        return getX() + 100;
    }

    public double getCenterY() {
        return getY() + 100;
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public Rectangle getAttackHitbox() {
        return attackHitbox;
    }

    public boolean isDead() {
        return isDead;
    }
}
