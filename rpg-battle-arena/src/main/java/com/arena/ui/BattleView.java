package com.arena.ui;

import com.arena.model.Item;
import com.arena.model.Monster;
import com.arena.model.Warrior;
import com.arena.service.BattleService;
import com.arena.service.ItemService;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class BattleView extends Pane {

    private final double SCALEX = 1;
    private final double SCALEY = 1;
    private BattleService battleService = new BattleService();
    private Warrior warrior = new Warrior("Warrior", "Sak");
    private Monster monster = battleService.createMonster(2);

    private ProgressBar heroHpBar = new ProgressBar(1.0);
    private ProgressBar monsHpBar = new ProgressBar(1.0);

    // Player
    private ImageView imageView;
    private Animator heroAnim;
    private Image idleImage = new Image("assets/heroes/Soldier_Idle.png", 0, 200, true, false);
    private Image walkImage = new Image("assets/heroes/Soldier_Walk.png", 0, 200, true, false);
    private Image attackImage = new Image("assets/heroes/Soldier_Attack01.png", 0, 200, true, false);
    private Image hurtImage = new Image("assets/heroes/Soldier_Hurt.png", 0, 200, true, false);
    private Image deathImage = new Image("assets/heroes/Soldier_Death.png", 0, 200, true, false);

    private Rectangle hitbox;
    private Rectangle attackHitbox;
    private Rectangle monsAttackHitbox;
    private Rectangle monsHitbox;
    private final double HITBOX_W = 30;
    private final double HITBOX_H = 40;

    // Mosnter
    private ImageView monsImageView;
    private Animator monsAnim;
    private Image monsIdleImage = new Image("assets/monsters/Orc_Idle.png", 0, 200, true, false);
    private Image monsWalkImage = new Image("assets/monsters/Orc_Walk.png", 0, 200, true, false);
    private Image monsAttackImage = new Image("assets/monsters/Orc_Attack01.png", 0, 200, true, false);
    private Image monsSpecAttackImage = new Image("assets/monsters/Orc_Attack02.png", 0, 200, true, false);
    private Image monsHurt = new Image("assets/monsters/Orc_Hurt.png", 0, 200, true, false);
    private Image monsDeath = new Image("assets/monsters/Orc_Death.png", 0, 200, true, false);

    private MapView mapView;

    private Movement movement;

    private boolean isAttack = false;
    private boolean isMonsAttack = false;
    private boolean isMonsSpecAttack = false;
    private boolean isMonsDeath = false;
    private boolean isDeath = false;

    private boolean heroTakeDamage = false;
    private boolean monsTakeDamage = false;

    public BattleView() {
        mapView = new MapView();

        // Player
        imageView = new ImageView(idleImage);
        characterConfig(imageView, 100, 100);

        heroHpBar.setPrefWidth(70);
        heroHpBar.setPrefSize(70, 10);
        heroHpBar.setStyle("-fx-border-width: 1px; -fx-accent: #2ec42e;");

        // Whenever HP changes:
        heroHpBar.setProgress((double) warrior.getHp() / warrior.getMaxHp());

        heroAnim = new Animator(imageView);
        heroAnim.addAnimation("idle", idleImage);
        heroAnim.addAnimation("walk", walkImage);
        heroAnim.addAnimation("attack", attackImage);
        heroAnim.addAnimation("hurt", hurtImage);
        heroAnim.addAnimation("death", deathImage);
        heroAnim.switchAnimation("idle", true);

        hitbox = new Rectangle((200 - HITBOX_W) / 2.0, (200 - HITBOX_H) / 2.0, HITBOX_W, HITBOX_H);
        hitbox.setFill(Color.TRANSPARENT);

        attackHitbox = new Rectangle(HITBOX_W, HITBOX_H);
        attackHitbox.setFill(Color.TRANSPARENT);
        attackHitbox.setVisible(isAttack);

        // Monster
        monsImageView = new ImageView(monsIdleImage);
        characterConfig(monsImageView, 500, 100);

        monsHpBar.setPrefWidth(70);
        monsHpBar.setPrefSize(70, 10);
        monsHpBar.setStyle("-fx-border-width: 1px; -fx-accent: #c42e2e;");

        // Whenever HP changes:
        monsHpBar.setProgress((double) monster.getHp() / monster.getMaxHp());

        monsAnim = new Animator(monsImageView);
        monsAnim.addAnimation("idle", monsIdleImage);
        monsAnim.addAnimation("walk", monsWalkImage);
        monsAnim.addAnimation("attack", monsAttackImage);
        monsAnim.addAnimation("spec_attack", monsSpecAttackImage);
        monsAnim.addAnimation("hurt", monsHurt);
        monsAnim.addAnimation("death", monsDeath);
        monsAnim.switchAnimation("idle", false);

        monsHitbox = new Rectangle((200 - HITBOX_W) / 2.0, (200 - HITBOX_H) / 2.0, HITBOX_W, HITBOX_H);
        monsHitbox.setFill(Color.TRANSPARENT);

        monsAttackHitbox = new Rectangle(HITBOX_W, HITBOX_H);
        monsAttackHitbox.setFill(Color.TRANSPARENT);
        monsAttackHitbox.setVisible(isMonsAttack);

        monsHitbox.setLayoutX(monsImageView.getLayoutX());
        monsHitbox.setLayoutY(monsImageView.getLayoutY());
        monsHpBar.setLayoutX(monsImageView.getLayoutX() + 60);
        monsHpBar.setLayoutY(monsImageView.getLayoutY() + 50);

        movement = new Movement(imageView, SCALEX, hitbox, attackHitbox, mapView.getWalls(), heroHpBar);

        getChildren().add(mapView.getCanvas());
        getChildren().add(attackHitbox);
        getChildren().add(hitbox);

        getChildren().add(monsHitbox);
        getChildren().add(monsImageView);
        getChildren().add(monsAttackHitbox);

        getChildren().add(imageView);
        getChildren().add(heroHpBar);
        getChildren().add(monsHpBar);
    }

    public void characterConfig(ImageView imageView, int posX, int posY) {
        imageView.setScaleX(SCALEX);
        imageView.setScaleY(SCALEY);
        imageView.setLayoutX(posX);
        imageView.setLayoutY(posY);
        imageView.setSmooth(false);
    }

    public double getMapWidth() {
        return mapView.getCanvas().getWidth();
    }

    public double getMapHeight() {
        return mapView.getCanvas().getHeight();
    }

    public void update(Scene scene) {
        if (warrior.getHp() > 0 && !isDeath) {
            scene.setOnKeyPressed(e -> {
                movement.getKeys().add(e.getCode());
                if (e.getCode() == KeyCode.SHIFT && !movement.getShift()
                        && (movement.getKeys().contains(KeyCode.W) || movement.getKeys().contains(KeyCode.S)
                                || movement.getKeys().contains(KeyCode.A) || movement.getKeys().contains(KeyCode.D)))
                    movement.isShift();
            });
            scene.setOnKeyReleased(e -> movement.getKeys().remove(e.getCode()));

            scene.setOnMousePressed(e -> {
                if (e.getButton() == MouseButton.PRIMARY && !isAttack && !isDeath) {
                    isAttack = true;
                    heroAnim.switchAnimation("attack", false);
                    javafx.geometry.Point2D pos = sceneToLocal(e.getSceneX(), e.getSceneY());
                    movement.setMousePos(pos.getX(), pos.getY());
                }
                if (e.getButton() == MouseButton.SECONDARY && !movement.getShift()
                        && (movement.getKeys().contains(KeyCode.W) || movement.getKeys().contains(KeyCode.S)
                                || movement.getKeys().contains(KeyCode.A) || movement.getKeys().contains(KeyCode.D)))
                    movement.isShift();
            });
        }
        loop.start();
    }

    AnimationTimer loop = new AnimationTimer() { // Alternative method beside While loop.
        private long lastTime = 0;
        private double dt;

        @Override
        public void handle(long now) {
            if (lastTime == 0) {
                lastTime = now;
                return;
            }
            // Camera
            double playerCenterX = imageView.getLayoutX() + 100;
            double playerCenterY = imageView.getLayoutY() + 100;

            double targetX = -(playerCenterX - getMapWidth() / 2.0) * getScaleX();
            double targetY = -(playerCenterY - getMapHeight() / 2.0) * getScaleY();

            dt = Math.min((now - lastTime) / 1_000_000_000.0, 0.05);
            lastTime = now;

            setTranslateX(getTranslateX() + (targetX - getTranslateX()) * 2 * dt);
            setTranslateY(getTranslateY() + (targetY - getTranslateY()) * 2 * dt);

            // monster movement & state
            double dx = imageView.getLayoutX() - monsImageView.getLayoutX();
            double dy = imageView.getLayoutY() - monsImageView.getLayoutY();
            double dist = Math.hypot(dx, dy);

            final double ATTACK_RADIUS = 30;
            double px = monsImageView.getLayoutX() + 100;
            double py = monsImageView.getLayoutY() + 100;
            double attackAngle = Math.atan2(dy, dx);
            double hitX = px + Math.cos(attackAngle) * ATTACK_RADIUS - (monsAttackHitbox.getWidth() / 2.0);
            double hitY = py + Math.sin(attackAngle) * ATTACK_RADIUS - (monsAttackHitbox.getHeight() / 2.0);

            // F1 opens and closes the shop menu
            ItemService shop = new ItemService();
            shop.addItem(new Item("S1", "Iron Sword", "Sword", 30, 5));
            shop.addItem(new Item("R1", "Power Ring", "Ring", 50, 8));
            // MenuView menu = new MenuView(shop, battleView.getHero());
            // menu.setMaxSize(720, 600);
            // menu.setOnMousePressed(e -> e.consume()); // clicks don't reach the game
            // scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            //     if (e.getCode() != KeyCode.F1)
            //         return;
            //     if (!root.getChildren().remove(menu))
            //         root.getChildren().add(menu);
            //     e.consume();
            // });

            // ============================= //
            boolean activeMonsHitFrame = (monsAnim.getFrameIndex() == 3 || monsAnim.getFrameIndex() == 4)
                    && isMonsAttack ? true
                            : false;
            monsAttackHitbox.setVisible(activeMonsHitFrame);
            if (activeMonsHitFrame && isMonsAttack && !heroTakeDamage
                    && monsAttackHitbox.getBoundsInParent().intersects(hitbox.getBoundsInParent())) {
                if (!movement.getShift()) {
                    if (isMonsSpecAttack) {
                        monster.specialAttack(warrior);
                    } else {
                        monster.attack(warrior);
                    }
                }
                heroTakeDamage = true;
                heroHpBar.setProgress((double) warrior.getHp() / warrior.getMaxHp());
            }
            if (!activeMonsHitFrame)
                heroTakeDamage = false;
            // ============================= //

            boolean activeHitFrame = (heroAnim.getFrameIndex() == 3 || heroAnim.getFrameIndex() == 4) && isAttack ? true
                    : false;
            attackHitbox.setVisible(activeHitFrame);
            if (isDeath && warrior.getHp() <= 0) {
                if (monsAnim.isFinished())
                    monsAnim.switchAnimation("idle", true);
            } else if (monster.getHp() <= 0) {
                if (!isMonsDeath) {
                    isMonsDeath = true;
                    isMonsAttack = false;
                    monsAnim.switchAnimation("death", false);
                }
            } else if (activeHitFrame && isAttack
                    && attackHitbox.getBoundsInParent().intersects(monsHitbox.getBoundsInParent())) {
                monsAnim.switchAnimation("hurt", false);
                isMonsAttack = false;
                if (!monsTakeDamage) {
                    warrior.attack(monster);
                    monsHpBar.setProgress((double) monster.getHp() / monster.getMaxHp());
                    monsTakeDamage = true;
                }
            } else if (isMonsAttack) {
                if (monsAnim.isFinished()) {
                    isMonsAttack = false;
                }
            } else if (dist <= 50) {
                isMonsAttack = true;
                monsImageView.setScaleX(dx < 0 ? -SCALEX : SCALEX);
                monsAttackHitbox.setLayoutX(hitX);
                monsAttackHitbox.setLayoutY(hitY);
                monsAttackHitbox.setRotate(Math.toDegrees(attackAngle));
                isMonsSpecAttack = Math.random() < 0.3;
                if (isMonsSpecAttack) {
                    monsAnim.switchAnimation("spec_attack", false);
                } else {
                    monsAnim.switchAnimation("attack", false);
                }
            } else {
                if (monsAnim.isFinished()) {
                    monsAnim.switchAnimation("walk", true);
                }
                if ("walk".equals(monsAnim.getCurrentName()) || isDeath) {
                    monsImageView.setLayoutX(monsImageView.getLayoutX() + (dx / dist) * 75 * dt);
                    monsImageView.setLayoutY(monsImageView.getLayoutY() + (dy / dist) * 75 * dt);
                    monsHitbox.setLayoutX(monsImageView.getLayoutX());
                    monsHitbox.setLayoutY(monsImageView.getLayoutY());
                    monsHpBar.setLayoutX(monsImageView.getLayoutX() + 60);
                    monsHpBar.setLayoutY(monsImageView.getLayoutY() + 50);
                    monsImageView.setScaleX(dx < 0 ? -SCALEX : SCALEX);

                    monsAttackHitbox.setLayoutX(hitX);
                    monsAttackHitbox.setLayoutY(hitY);
                    monsAttackHitbox.setRotate(Math.toDegrees(attackAngle));
                }
            }
            if (!activeHitFrame)
                monsTakeDamage = false;

            // Character state
            if (warrior.getHp() <= 0) {
                if (!isDeath) {
                    isDeath = true;
                    heroAnim.switchAnimation("death", false);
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
            monsAnim.update(now);
            if (!isDeath && warrior.getAttack() > 0)
                movement.update(dt, isAttack);
        }
    };

    public Warrior getHero() {
        return warrior;
    }

}
