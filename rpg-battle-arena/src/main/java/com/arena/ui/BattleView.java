package com.arena.ui;

import java.util.ArrayList;

import com.arena.model.Mage;
import com.arena.model.Character;

import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;

public class BattleView extends Pane {
    private final double SCALEX = 1;
    private final double SCALEY = 1;

    private Character hero;

    private ProgressBar heroHpBar = new ProgressBar(1.0);

    // Player
    private ImageView imageView;
    private Animator heroAnim;

    private Rectangle hitbox;
    private Rectangle attackHitbox;
    private final double HITBOX_W = 30;
    private final double HITBOX_H = 40;
    private final int MAGE_SIZE = 64;

    // Stamina
    private Stamina dashStamina = new Stamina("#3aa0ff");
    private Stamina attackStamina = new Stamina("#ff9a2e");
    private final double DASH_COST = 30;
    private final double FIREBALL_COST = 15;
    private final double POWER_STRIKE_COST = 30;
    private final double FIRE_RING_COST = 60;

    // Special attacks (Q key)
    private final double POWER_STRIKE_SIZE = 70; // width and height of the hit area
    private final int FIRE_RING_COUNT = 8; // number of fireballs
    private final double FIRE_RING_RADIUS = 20; // how far from the Mage they start

    // Aiming arc around the player
    private Arc aimArc;
    private final double ARC_RADIUS = 35;
    private final double ARC_LENGTH = 60; // degrees
    private double mouseX, mouseY; // mouse position on the screen

    // Mosnters array list
    private ArrayList<MonsterEntity> monsters = new ArrayList<>();

    private int kills = 0;
    private Label killLabel = whiteLabel("Kills: 0");

    private MonsterSpawner monsterSpawner = new MonsterSpawner(this, monsters);

    private ArrayList<FireBall> fireballs = new ArrayList<>();

    private MapView mapView = new MapView();

    private Movement movement;

    private boolean isAttack = false;
    private boolean isSpecial = false; // true if the current attack is the special attack
    private boolean isDead = false;
    private boolean hasShot = false; // shoot only once per attack

    // The Vampire's dash stuns the hero
    private final double STUN_TIME = 1; // seconds
    private double stunTimeLeft = 0;
    private Label stunLabel = new Label("Stunned!");

    private boolean isPaused = false; // true while the menu is open

    // Runs once, a moment after the hero dies
    private Runnable onGameOver;
    private double gameOverDelay = 1; // seconds

    public BattleView(Character hero) {
        this.hero = hero;
        // Player sprite
        imageView = new ImageView();
        characterConfig(imageView, 100, 100);

        // Hp bar
        heroHpBar.setPrefWidth(70);
        heroHpBar.setPrefSize(70, 10);
        heroHpBar.setStyle("-fx-border-width: 1px; -fx-accent: #2ec42e;");
        heroHpBar.setProgress((double) hero.getHp() / hero.getMaxHp());

        // Player animations
        heroAnim = new Animator(imageView);
        if (hero instanceof Mage) {
            loadMageAnimations();
        } else {
            loadWarriorAnimations();
        }
        heroAnim.switchAnimation("idle", true);

        // Player hitbox
        hitbox = new Rectangle((200 - HITBOX_W) / 2.0, (200 - HITBOX_H) / 2.0, HITBOX_W, HITBOX_H);
        hitbox.setFill(Color.TRANSPARENT);

        // Player attack hitbox
        attackHitbox = new Rectangle(HITBOX_W, HITBOX_H);
        attackHitbox.setFill(Color.TRANSPARENT);
        attackHitbox.setVisible(isAttack);

        // Player movement controller
        // The Mage image is drawn facing left, so flip it to face right
        double facingRight = hero instanceof Mage ? -SCALEX : SCALEX;
        imageView.setScaleX(facingRight);
        movement = new Movement(imageView, facingRight, hitbox, attackHitbox, mapView.getWalls(), heroHpBar);

        // Aiming arc
        aimArc = new Arc(0, 0, ARC_RADIUS, ARC_RADIUS, 0, ARC_LENGTH);
        aimArc.setType(ArcType.OPEN);
        aimArc.setFill(null);
        aimArc.setStroke(Color.WHITE);
        aimArc.setStrokeWidth(3);
        aimArc.setStrokeLineCap(StrokeLineCap.ROUND);
        aimArc.setOpacity(0.7);

        // Add map and floor to the bottom on the screen
        getChildren().addAll(mapView.getCanvas(), aimArc, attackHitbox, hitbox);

        // Add monsters to the screeen after map
        for (MonsterEntity monsterEntity : monsters) {
            monsterEntity.addToPane(this);
        }

        // Add player sprite to the screen at last
        stunLabel.setStyle("-fx-text-fill: #ffd15c; -fx-font-size: 16px; -fx-font-weight: bold;");
        stunLabel.setVisible(false);
        getChildren().addAll(imageView, heroHpBar, stunLabel);
    }

    private void loadWarriorAnimations() {
        heroAnim.addAnimation("idle", new Image("assets/heroes/Soldier_Idle.png", 0, 200, true, false));
        heroAnim.addAnimation("walk", new Image("assets/heroes/Soldier_Walk.png", 0, 200, true, false));
        heroAnim.addAnimation("attack", new Image("assets/heroes/Soldier_Attack01.png", 0, 200, true, false));
        heroAnim.addAnimation("special", new Image("assets/heroes/Soldier_Attack02.png", 0, 200, true, false));
        heroAnim.addAnimation("death", new Image("assets/heroes/Soldier_Death.png", 0, 200, true, false));
    }

    private void loadMageAnimations() {
        Image walk = new Image("assets/heroes/Mage_Walk.png", 0, MAGE_SIZE, true, false);
        // The Mage has no idle image, so use the first walk frame
        Image standing = new WritableImage(walk.getPixelReader(), MAGE_SIZE, MAGE_SIZE);

        heroAnim.addAnimation("idle", standing);
        heroAnim.addAnimation("walk", walk);
        heroAnim.addAnimation("attack", new Image("assets/heroes/Mage_Attack.png", 0, MAGE_SIZE, true, false));
        heroAnim.addAnimation("special", new Image("assets/heroes/Mage_Special.png", 0, MAGE_SIZE, true, false));
        heroAnim.addAnimation("death", new Image("assets/heroes/Mage_Death.png", 0, MAGE_SIZE, true, false));

        // The Mage image is smaller than 200x200, so move it to the center
        imageView.setTranslateX((200 - MAGE_SIZE) / 2.0);
        imageView.setTranslateY((200 - MAGE_SIZE) / 2.0);
    }

    // Left click: the normal attack
    private void tryAttack() {
        if (isAttack || isDead || isStunned())
            return;
        // The Mage pays stamina for each fireball, the Warrior attacks for free
        if (hero instanceof Mage && !attackStamina.use(FIREBALL_COST))
            return;
        startAttack("attack");
        isSpecial = false;
        setAttackSize(HITBOX_W, HITBOX_H);
    }

    // Q key: Fire Ring for the Mage, Power Strike for the Warrior
    private void trySpecialAttack() {
        if (isAttack || isDead || isStunned())
            return;
        double cost = hero instanceof Mage ? FIRE_RING_COST : POWER_STRIKE_COST;
        if (!attackStamina.use(cost))
            return;
        startAttack("special");
        isSpecial = true;
        setAttackSize(POWER_STRIKE_SIZE, POWER_STRIKE_SIZE);
    }

    // Play the animation and aim at the mouse
    private void startAttack(String animation) {
        isAttack = true;
        hasShot = false;
        heroAnim.switchAnimation(animation, false);
        Point2D mouse = sceneToLocal(mouseX, mouseY);
        movement.setMousePos(mouse.getX(), mouse.getY());
    }

    // The area where the Warrior's sword hits
    private void setAttackSize(double width, double height) {
        attackHitbox.setWidth(width);
        attackHitbox.setHeight(height);
    }

    // The Mage shoots when the staff glows (frame 4), or hits the floor (frame 5)
    private void shootFireBalls() {
        int shootFrame = isSpecial ? 5 : 4;
        if (!(hero instanceof Mage) || !isAttack || hasShot || heroAnim.getFrameIndex() != shootFrame)
            return;

        hasShot = true;
        if (isSpecial) {
            for (int i = 0; i < FIRE_RING_COUNT; i++) {
                double angle = 2 * Math.PI * i / FIRE_RING_COUNT; // spread around the circle
                addFireBall(angle, FIRE_RING_RADIUS);
            }
        } else {
            addFireBall(movement.getAttackAngle(), 0);
        }
    }

    // distance: how far from the Mage the fireball starts
    private void addFireBall(double angle, double distance) {
        double x = imageView.getLayoutX() + 100 + Math.cos(angle) * distance;
        double y = imageView.getLayoutY() + 100 + Math.sin(angle) * distance;
        FireBall fireBall = new FireBall(x, y, angle);
        fireballs.add(fireBall);
        fireBall.addToPane(this);
    }

    private void updateFireBalls(long now, double dt) {
        for (FireBall fireBall : fireballs) {
            fireBall.update(now, dt, mapView.getWalls(), monsters, hero);
            if (!fireBall.isAlive()) {
                fireBall.removeFromPane(this);
            }
        }
        fireballs.removeIf(fireBall -> !fireBall.isAlive());
    }

    private boolean isWalking() {
        return movement.getKeys().contains(KeyCode.W) || movement.getKeys().contains(KeyCode.S)
                || movement.getKeys().contains(KeyCode.A) || movement.getKeys().contains(KeyCode.D);
    }

    // Player dash while moving
    private void tryDash() {
        if (!isDead && !isStunned() && !movement.isDashing() && isWalking() && dashStamina.use(DASH_COST)) {
            movement.startDash();
        }
    }

    // Stop everything the hero is doing (called when the Vampire's dash hits)
    public void stunHero() {
        stunTimeLeft = STUN_TIME;
        isAttack = false;
        movement.stopDash();
    }

    public boolean isStunned() {
        return stunTimeLeft > 0;
    }

    private void updateStun(double dt) {
        stunTimeLeft -= dt;
        stunLabel.setVisible(isStunned() && !isDead);
        stunLabel.setLayoutX(imageView.getLayoutX() + 65);
        stunLabel.setLayoutY(imageView.getLayoutY() + 25); // above the HP bar
    }

    // Called once for each monster that dies
    public void addKill(MonsterEntity monster) {
        monsterSpawner.addKill(monster);
        kills++;
        killLabel.setText("Kills: " + kills);
    }

    // Kill count for the corner of the screen (added in MainApp)
    public Label getKillLabel() {
        return killLabel;
    }

    // Labels and bars for the corner of the screen (added in MainApp)
    public VBox getStaminaBox() {
        String attackName = hero instanceof Mage ? "Fireball / Fire Ring (Q)" : "Power Strike (Q)";
        VBox box = new VBox(4, whiteLabel("Dash (Shift)"), dashStamina.getBar(),
                whiteLabel(attackName), attackStamina.getBar());
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        box.setMouseTransparent(true); // clicks go through to the game
        return box;
    }

    private Label whiteLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        return label;
    }

    // Refill both bars
    private void updateStamina(double dt) {
        dashStamina.update(dt);
        attackStamina.update(dt);
    }

    // The arc points at the mouse, or at the clicked direction while attacking
    private void updateAimArc() {
        double centerX = imageView.getLayoutX() + 100;
        double centerY = imageView.getLayoutY() + 100;
        Point2D mouse = sceneToLocal(mouseX, mouseY);

        double angle = Math.atan2(mouse.getY() - centerY, mouse.getX() - centerX);
        if (isAttack) {
            angle = movement.getAttackAngle();
        }

        aimArc.setCenterX(centerX);
        aimArc.setCenterY(centerY);
        // JavaFX arcs turn the opposite way, so the angle is negative
        aimArc.setStartAngle(-Math.toDegrees(angle) - ARC_LENGTH / 2);
        aimArc.setVisible(!isDead);
    }

    // Stop the whole battle (used by the menu)
    public void pause() {
        isPaused = true;
        movement.getKeys().clear(); // forget held keys
        loop.stop();
    }

    public void resume() {
        isPaused = false;
        movement.getKeys().clear();
        loop.start();
    }

    public void setOnGameOver(Runnable action) {
        onGameOver = action;
    }

    // Count down after the hero dies, then show the Game Over screen
    private void updateGameOver(double dt) {
        if (!isDead || onGameOver == null)
            return;

        gameOverDelay -= dt;
        if (gameOverDelay <= 0) {
            Runnable action = onGameOver;
            onGameOver = null; // only run it once
            action.run();
        }
    }

    private void saveMousePosition(MouseEvent e) {
        mouseX = e.getSceneX();
        mouseY = e.getSceneY();
    }

    public void characterConfig(ImageView imageView, int posX, int posY) {
        imageView.setScaleX(SCALEX);
        imageView.setScaleY(SCALEY);
        imageView.setLayoutX(posX);
        imageView.setLayoutY(posY);
        imageView.setSmooth(false);
    }                   

    public void update(Scene scene) {
        // Point right until the mouse moves
        mouseX = scene.getWidth();
        mouseY = scene.getHeight() / 2;
        scene.setOnMouseMoved(e -> saveMousePosition(e));
        scene.setOnMouseDragged(e -> saveMousePosition(e)); // moving while holding a button

        if (hero.getHp() > 0 && !isDead) {
            scene.setOnKeyPressed(e -> {
                if (isPaused)
                    return;
                // add() returns false when the key is already held down
                boolean firstPress = movement.getKeys().add(e.getCode());
                if (e.getCode() == KeyCode.SHIFT && firstPress)
                    tryDash();
                if (e.getCode() == KeyCode.Q && firstPress)
                    trySpecialAttack();
            });
            scene.setOnKeyReleased(e -> movement.getKeys().remove(e.getCode())); // Remove key when keyboard release
            // get all keyborad input event
            scene.setOnMousePressed(e -> {
                if (isPaused)
                    return;
                saveMousePosition(e);
                // Attack on the left mouse click
                if (e.getButton() == MouseButton.PRIMARY)
                    tryAttack();
                // Also dash on right mouse click
                if (e.getButton() == MouseButton.SECONDARY)
                    tryDash();
            });
        }
        // Start the animation loop and timer from the below AnimationTimer class
        loop.start();
    }

    AnimationTimer loop = new AnimationTimer() { // Alternative method beside While loop.
        private long lastTime = 0;
        private double dt;
        private long gameTime = 1_000_000_000L; // game clock, stands still while paused

        @Override
        public void handle(long now) {
            // time between frames (use to set system FPS)
            dt = Math.min((now - lastTime) / 1_000_000_000.0, 0.05);
            lastTime = now;
            gameTime += (long) (dt * 1_000_000_000L);

            // New monsters
            if (!isDead)
                monsterSpawner.update(dt);

            // Camera
            double playerCenterX = imageView.getLayoutX() + 100;
            double playerCenterY = imageView.getLayoutY() + 100;

            double targetX = -(playerCenterX - getMapWidth() / 2.0) * getScaleX();
            double targetY = -(playerCenterY - getMapHeight() / 2.0) * getScaleY();

            setTranslateX(getTranslateX() + (targetX - getTranslateX()) * 2 * dt);
            setTranslateY(getTranslateY() + (targetY - getTranslateY()) * 2 * dt);

            // update monster movement & state
            for (MonsterEntity monsterEntity : monsters) {
                monsterEntity.update(gameTime, dt, hero, BattleView.this);
            }
            updateFireBalls(gameTime, dt);
            monsters.removeIf(monster -> monster.isRemoved());

            // Update player hp bar
            heroHpBar.setProgress((double) hero.getHp() / hero.getMaxHp());

            // Update character state (animations, death, states)
            if (hero.getHp() <= 0) {
                if (!isDead) {
                    isDead = true;
                    isAttack = false; // stop an attack that was not finished
                    heroAnim.switchAnimation("death", false);
                }
            } else if (isAttack) {
                if (heroAnim.isFinished()) {
                    isAttack = false;
                }
            } else if (isWalking() && !isStunned()) {
                heroAnim.switchAnimation("walk", true);
            } else {
                heroAnim.switchAnimation("idle", true);
            }
            heroAnim.setFrameTime(getHeroFrameTime());
            heroAnim.update(gameTime);
            shootFireBalls();

            if (!isDead && !isStunned() && hero.getAttack() > 0)
                movement.update(dt, isAttack);
            updateStun(dt);
            updateStamina(dt);
            updateAimArc();
            updateGameOver(dt);
        }
    };

    // Milliseconds per picture: the Mage attacks faster than the normal animation speed
    private long getHeroFrameTime() {
        if (hero instanceof Mage && isAttack)
            return isSpecial ? 70 : 45;
        return 100;
    }

    // True if a character standing at x, y would touch a wall
    public boolean hitsWall(double x, double y) {
        double left = x + (200 - HITBOX_W) / 2.0;
        double top = y + (200 - HITBOX_H) / 2.0;
        for (Rectangle wall : mapView.getWalls()) {
            if (wall.intersects(left, top, HITBOX_W, HITBOX_H))
                return true;
        }
        return false;
    }

    // Getter methods
    public double getMapWidth() {
        return mapView.getCanvas().getWidth();
    }

    public double getMapHeight() {
        return mapView.getCanvas().getHeight();
    }

    public Character getHero() {
        return hero;
    }

    public ImageView getImageView() {
        return imageView;
    }

    public Animator getHeroAnim() {
        return heroAnim;
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public Rectangle getAttackHitbox() {
        return attackHitbox;
    }

    public boolean isAttack() {
        return isAttack;
    }

    public boolean isSpecial() {
        return isSpecial;
    }

    public boolean isDead() {
        return isDead;
    }

}
