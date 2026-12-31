package com.arena.ui;

import java.util.ArrayList;

import com.arena.model.Mage;
import com.arena.model.Character;
import com.arena.service.BattleService;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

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

    // Mosnters array list
    private ArrayList<MonsterEntity> monsters = new ArrayList<>();

    private ArrayList<FireBall> fireballs = new ArrayList<>();

    private MapView mapView = new MapView();

    private Movement movement;

    private boolean isAttack = false;
    private boolean isDeath = false;
    private boolean hasShot = false; // one fireball per attack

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

        // Add map and floor to the bottom on the screen
        getChildren().addAll(mapView.getCanvas(), attackHitbox, hitbox);

        // Add monsters to the screeen after map
        for (MonsterEntity monsterEntity : monsters) {
            monsterEntity.addToPane(this);
        }

        // Add player sprite to the screen at last
        getChildren().addAll(imageView, heroHpBar);
    }

    private void loadWarriorAnimations() {
        heroAnim.addAnimation("idle", new Image("assets/heroes/Soldier_Idle.png", 0, 200, true, false));
        heroAnim.addAnimation("walk", new Image("assets/heroes/Soldier_Walk.png", 0, 200, true, false));
        heroAnim.addAnimation("attack", new Image("assets/heroes/Soldier_Attack01.png", 0, 200, true, false));
        heroAnim.addAnimation("death", new Image("assets/heroes/Soldier_Death.png", 0, 200, true, false));
    }

    private void loadMageAnimations() {
        Image walk = new Image("assets/heroes/Mage_Walk.png", 0, MAGE_SIZE, true, false);
        // The Mage has no idle or death image, so use the first walk frame
        Image standing = new WritableImage(walk.getPixelReader(), MAGE_SIZE, MAGE_SIZE);

        heroAnim.addAnimation("idle", standing);
        heroAnim.addAnimation("walk", walk);
        heroAnim.addAnimation("attack", new Image("assets/heroes/Mage_Attack.png", 0, MAGE_SIZE, true, false));
        heroAnim.addAnimation("death", standing);

        // The Mage image is smaller than 200x200, so move it to the center
        imageView.setTranslateX((200 - MAGE_SIZE) / 2.0);
        imageView.setTranslateY((200 - MAGE_SIZE) / 2.0);
    }

    // The Mage shoots one fireball when the staff glows (frame 4)
    private void shootFireBall() {
        if (hero instanceof Mage && isAttack && !hasShot && heroAnim.getFrameIndex() == 4) {
            hasShot = true;
            double centerX = imageView.getLayoutX() + 100;
            double centerY = imageView.getLayoutY() + 100;
            FireBall fireBall = new FireBall(centerX, centerY, movement.getAttackAngle());
            fireballs.add(fireBall);
            fireBall.addToPane(this);
        }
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

    public void characterConfig(ImageView imageView, int posX, int posY) {
        imageView.setScaleX(SCALEX);
        imageView.setScaleY(SCALEY);
        imageView.setLayoutX(posX);
        imageView.setLayoutY(posY);
        imageView.setSmooth(false);
    }                   

    public void update(Scene scene) {
        if (hero.getHp() > 0 && !isDeath) {
            scene.setOnKeyPressed(e -> {
                movement.getKeys().add(e.getCode());
                // Player dash while moveing
                if (e.getCode() == KeyCode.SHIFT && !movement.getShift()
                        && (movement.getKeys().contains(KeyCode.W) || movement.getKeys().contains(KeyCode.S)
                                || movement.getKeys().contains(KeyCode.A) || movement.getKeys().contains(KeyCode.D)))
                    movement.isShift();
            });
            scene.setOnKeyReleased(e -> movement.getKeys().remove(e.getCode())); // Remove key when keyboard release
            // get all keyborad input event
            scene.setOnMousePressed(e -> {
                // Attack on the left mouse click
                if (e.getButton() == MouseButton.PRIMARY && !isAttack && !isDeath) {
                    isAttack = true;
                    hasShot = false;
                    heroAnim.switchAnimation("attack", false);
                    javafx.geometry.Point2D pos = sceneToLocal(e.getSceneX(), e.getSceneY());
                    movement.setMousePos(pos.getX(), pos.getY());
                }
                // Also dash on right mouse click
                if (e.getButton() == MouseButton.SECONDARY && !movement.getShift()
                        && (movement.getKeys().contains(KeyCode.W) || movement.getKeys().contains(KeyCode.S)
                                || movement.getKeys().contains(KeyCode.A) || movement.getKeys().contains(KeyCode.D)))
                    movement.isShift();
            });
        }
        // Start the animation loop and timer from the below AnimationTimer class
        loop.start();
    }

    AnimationTimer loop = new AnimationTimer() { // Alternative method beside While loop.
        private long lastTime = 0;
        private double dt;
        private long spawnTime = 0;

        @Override
        public void handle(long now) {
            // Monster spawn timer
            if (now - spawnTime >= 3_000_000_000L && !isDeath) {
                spawnTime = now;
                double spawnX = Math.random() * (getMapWidth() - 200);
                double spawnY = Math.random() * (getMapHeight() - 200);
                MonsterEntity newMonsterEntity = new MonsterEntity(new BattleService().createMonster(2), spawnX, spawnY,
                        SCALEX, SCALEY);
                monsters.add(newMonsterEntity);
                newMonsterEntity.addToPane(BattleView.this);
            }

            // Camera
            double playerCenterX = imageView.getLayoutX() + 100;
            double playerCenterY = imageView.getLayoutY() + 100;

            double targetX = -(playerCenterX - getMapWidth() / 2.0) * getScaleX();
            double targetY = -(playerCenterY - getMapHeight() / 2.0) * getScaleY();

            // time between frames (use to set system FPS)
            dt = Math.min((now - lastTime) / 1_000_000_000.0, 0.05);
            lastTime = now;

            setTranslateX(getTranslateX() + (targetX - getTranslateX()) * 2 * dt);
            setTranslateY(getTranslateY() + (targetY - getTranslateY()) * 2 * dt);

            // update monster movement & state
            for (MonsterEntity monsterEntity : monsters) {
                monsterEntity.update(now, dt, hero, BattleView.this);
            }
            updateFireBalls(now, dt);
            monsters.removeIf(monster -> monster.isDead());

            // Update player hp bar
            heroHpBar.setProgress((double) hero.getHp() / hero.getMaxHp());

            // Update character state (animations, death, states)
            if (hero.getHp() <= 0) {
                if (!isDeath) {
                    isDeath = true;
                    heroAnim.switchAnimation("death", false);
                    if (hero instanceof Mage)
                        imageView.setRotate(90); // lie down
                }
            } else if (isAttack) {
                if (heroAnim.isFinished()) {
                    isAttack = false;
                }
            } else if (movement.getKeys().contains(KeyCode.W) || movement.getKeys().contains(KeyCode.S)
                    || movement.getKeys().contains(KeyCode.A) || movement.getKeys().contains(KeyCode.D)) {
                heroAnim.switchAnimation("walk", true);
            } else {
                heroAnim.switchAnimation("idle", true);
            }
            heroAnim.update(now);
            shootFireBall();

            if (!isDeath && hero.getAttack() > 0)
                movement.update(dt, isAttack);
        }
    };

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

    public boolean isDeath() {
        return isDeath;
    }

}
