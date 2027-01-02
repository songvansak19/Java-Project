package com.arena.ui;

import java.util.ArrayList;
import java.util.List;

import com.arena.model.Character;
import com.arena.model.Mage;
import com.arena.ui.effect.FireParticles;
import com.arena.ui.effect.MovieBars;
import com.arena.ui.effect.MovieScene;
import com.arena.ui.hero.FireBall;
import com.arena.ui.hero.HeroEntity;
import com.arena.ui.hero.MageEntity;
import com.arena.ui.hero.WarriorEntity;
import com.arena.ui.knight.ImpactFrame;
import com.arena.ui.monster.BossBar;
import com.arena.ui.monster.MonsterEntity;
import com.arena.ui.monster.MonsterSpawner;

import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Translate;

// The battle: the map, the game loop, the camera, and the keyboard and mouse.
// The hero is in HeroEntity, and the monsters are in MonsterEntity.
public class BattleView extends Pane {
    // What is drawn in front: JavaFX draws the small numbers last.
    // 0 is the floor, then come the characters (see getDepth), and then these:
    public static final double FIREBALLS = -0.9;
    public static final double FLAMES = -1;
    public static final double FLYING = -2; // the Dragon in the air
    public static final double BARS = -3;
    public static final double DARKNESS = -3.5; // in a movie scene everyone is under it, except the Dragon
    public static final double MOVIE = -4;
    public static final double IMPACT = -5; // covers everything

    private MapView mapView = new MapView();
    private HeroEntity heroEntity;

    private ArrayList<MonsterEntity> monsters = new ArrayList<>();
    private MonsterSpawner monsterSpawner = new MonsterSpawner(this, monsters);
    private BossBar bossBar = new BossBar();

    private ArrayList<FireBall> fireballs = new ArrayList<>();
    private FireParticles fireParticles = new FireParticles(getMapWidth(), getMapHeight());
    private FireParticles dragonFire = new FireParticles(getMapWidth(), getMapHeight()); // right in front of the Dragon
    // Flames in the Dragon's circles. They are under everyone, so the player can still see the hero.
    private FireParticles floorFire = new FireParticles(getMapWidth(), getMapHeight());

    // Result of the battle
    private int kills = 0;
    private double playTime = 0; // seconds, without the time in the menu
    private String killer = ""; // name of the monster that killed the hero
    private Label killLabel = whiteLabel("Kills: 0");
    private VBox staminaBox;

    // The scene when the Dragon gets angry. null if no scene is running.
    private MovieScene movie;
    private MovieBars movieBars = new MovieBars();

    // When the Frostfire Knight stamps his foot in his scene. Everything stands still while it is active.
    private ImpactFrame impactFrame = new ImpactFrame();

    // Screen shake
    private double shakeSize = 0; // pixels
    private double shakeTime = 1; // seconds, for the whole shake
    private double shakeLeft = 0; // seconds
    private Translate shake = new Translate();

    private double mouseX, mouseY; // mouse position on the screen
    private boolean isPaused = false; // true while the menu is open

    // Runs once, a moment after the hero dies
    private Runnable onGameOver;
    private double gameOverDelay = 1; // seconds

    public BattleView(Character hero) {
        heroEntity = hero instanceof Mage ? new MageEntity(hero, this) : new WarriorEntity(hero, this);

        // From the floor to the front. Monsters are added later.
        getChildren().addAll(mapView.getCanvas(), floorFire.getCanvas(), dragonFire.getCanvas());
        heroEntity.addToPane();
        getChildren().add(fireParticles.getCanvas());
        fireParticles.getCanvas().setViewOrder(FLAMES);
        getChildren().addAll(impactFrame.getNodes());
        staminaBox = heroEntity.getStaminaBox();
        getTransforms().add(shake);
    }

    // ---- Keyboard and mouse ----

    // Listen to the keyboard and the mouse, and start the battle
    public void update(Scene scene) {
        // Point right until the mouse moves
        mouseX = scene.getWidth();
        mouseY = scene.getHeight() / 2;
        scene.setOnMouseMoved(e -> saveMousePosition(e));
        scene.setOnMouseDragged(e -> saveMousePosition(e)); // moving while holding a button

        scene.setOnKeyPressed(e -> pressKey(e));
        scene.setOnKeyReleased(e -> heroEntity.getKeys().remove(e.getCode()));
        scene.setOnMousePressed(e -> pressMouse(e));
        scene.setOnMouseReleased(e -> {
            if (e.getButton() == MouseButton.PRIMARY)
                heroEntity.releaseAttack();
        });
        loop.start();
    }

    private void pressKey(KeyEvent e) {
        if (isPaused)
            return;
        // add() returns false when the key is already held down
        boolean firstPress = heroEntity.getKeys().add(e.getCode());
        if (movie != null) {
            if (e.getCode() == KeyCode.SPACE) {
                impactFrame.stop();
                movie.skip();
            }
            return; // held keys work again after the scene
        }
        if (e.getCode() == KeyCode.SHIFT && firstPress)
            heroEntity.tryDash();
        if (e.getCode() == KeyCode.Q && firstPress)
            heroEntity.pressSpecial();
    }

    private void pressMouse(MouseEvent e) {
        if (isPaused || movie != null)
            return;
        saveMousePosition(e);
        if (e.getButton() == MouseButton.PRIMARY)
            heroEntity.pressAttack();
        if (e.getButton() == MouseButton.SECONDARY)
            heroEntity.tryDash();
    }

    private void saveMousePosition(MouseEvent e) {
        mouseX = e.getSceneX();
        mouseY = e.getSceneY();
    }

    // The mouse position on the map
    public Point2D getMouse() {
        return sceneToLocal(mouseX, mouseY);
    }

    // ---- Game loop ----

    AnimationTimer loop = new AnimationTimer() { // runs handle() for every frame
        private long lastTime = 0;
        private long gameTime = 1_000_000_000L; // game clock, stands still while paused

        @Override
        public void handle(long now) {
            // Seconds since the last frame
            double dt = Math.min((now - lastTime) / 1_000_000_000.0, 0.05);
            lastTime = now;
            if (impactFrame.isActive())
                impactFrame.update(dt);
            if (impactFrame.isActive())
                return; // everything else stands still, also the movie scene
            if (movie != null) {
                updateMovie(dt);
                return; // everything else stands still
            }
            gameTime += (long) (dt * 1_000_000_000L);

            if (!isDead()) {
                monsterSpawner.update(dt);
                playTime += dt;
            }
            updateCamera(dt);
            updateMonsters(gameTime, dt);
            updateFireBalls(gameTime, dt);
            heroEntity.update(gameTime, dt);
            if (movie == null) // it may have just started
                updateDepth();
            updateShake(dt);
            updateGameOver(dt);
        }
    };

    // The camera follows the hero, a bit slower than the hero moves
    private void updateCamera(double dt) {
        double targetX = -(heroEntity.getCenterX() - getMapWidth() / 2) * getScaleX();
        double targetY = -(heroEntity.getCenterY() - getMapHeight() / 2) * getScaleY();
        setTranslateX(getTranslateX() + (targetX - getTranslateX()) * 2 * dt);
        setTranslateY(getTranslateY() + (targetY - getTranslateY()) * 2 * dt);
    }

    // The map position in the middle of the screen
    public double getCameraX() {
        return getMapWidth() / 2 - getTranslateX() / getScaleX();
    }

    public double getCameraY() {
        return getMapHeight() / 2 - getTranslateY() / getScaleY();
    }

    // Move the camera at once. zoom: 1 is normal, 2 is twice as big.
    public void lookAt(double x, double y, double zoom) {
        setScaleX(zoom);
        setScaleY(zoom);
        setTranslateX(-(x - getMapWidth() / 2) * zoom);
        setTranslateY(-(y - getMapHeight() / 2) * zoom);
    }

    private void updateMonsters(long now, double dt) {
        for (MonsterEntity monster : monsters) {
            monster.update(now, dt, getHero(), this);
            if (!getHero().isAlive() && killer.isEmpty())
                killer = monster.getData().getName(); // this monster did the last hit
        }
        monsters.removeIf(monster -> monster.isRemoved());
        bossBar.update(monsterSpawner.getBoss());
    }

    private void updateFireBalls(long now, double dt) {
        for (FireBall fireBall : fireballs) {
            fireBall.update(now, dt, getWalls(), monsters, getHero());
            if (fireBall.isAlive()) {
                fireParticles.addTrail(fireBall, dt);
            } else {
                fireParticles.addExplosion(fireBall);
                fireBall.removeFromPane(this);
            }
        }
        fireballs.removeIf(fireBall -> !fireBall.isAlive());
        fireParticles.update(dt);
        dragonFire.update(dt);
        floorFire.update(dt);
    }

    // Whoever stands lower on the screen is drawn in front
    private void updateDepth() {
        heroEntity.updateDepth();
        for (MonsterEntity monster : monsters) {
            monster.updateDepth();
        }
    }

    // feetY: where the feet are on the map. The result is between 0 and -0.75, because the map is 750 pixels high.
    public static double getDepth(double feetY) {
        return -feetY / 1000;
    }

    // ---- Movie scene ----

    // Called by the Dragon when it gets angry, and by the Frostfire Knight when he appears
    public void startMovie(MovieScene scene) {
        movie = scene;
        movieBars.setFlashColor(scene.getFlashColor());
        movie.start(this);
    }

    private void updateMovie(double dt) {
        movie.update(dt);
        bossBar.update(monsterSpawner.getBoss()); // it turns orange-red
        dragonFire.update(dt);
        floorFire.update(dt);
        updateShake(dt);
        if (!movie.isActive()) {
            movie = null;
            updateDepth();
        }
    }

    // See MovieBars. The labels and bars of the game fade out.
    public void showMovieBars(double amount, double flash) {
        movieBars.show(amount, impactFrame.isActive() ? 0 : flash); // the flash comes after the impact frame
        bossBar.setOpacity(1 - amount);
        killLabel.setOpacity(1 - amount);
        staminaBox.setOpacity(1 - amount);
    }

    // See ImpactFrame. x, y: the place between the feet of the Frostfire Knight.
    public void showImpactFrame(double x, double y) {
        impactFrame.start(x, y);
    }

    // Count down after the hero dies, then show the Game Over screen
    private void updateGameOver(double dt) {
        if (!isDead() || onGameOver == null)
            return;

        gameOverDelay -= dt;
        if (gameOverDelay <= 0) {
            Runnable action = onGameOver;
            onGameOver = null; // only run it once
            action.run();
        }
    }

    // ---- Screen shake ----

    // A weak shake never replaces a stronger one that is still running
    public void shakeScreen(double size, double time) {
        if (size < getShakeNow())
            return;
        shakeSize = size;
        shakeTime = time;
        shakeLeft = time;
    }

    // Pixels. It gets smaller until the time is over.
    private double getShakeNow() {
        return shakeSize * shakeLeft / shakeTime;
    }

    private void updateShake(double dt) {
        shakeLeft = Math.max(shakeLeft - dt, 0);
        double size = getShakeNow();
        shake.setX((Math.random() * 2 - 1) * size);
        shake.setY((Math.random() * 2 - 1) * size);
    }

    // ---- Used by the hero and the monsters ----

    public List<FireBall> getFireBalls() {
        return fireballs;
    }

    public void addFireBall(FireBall fireBall) {
        fireballs.add(fireBall);
        fireBall.addToPane(this);
    }

    // Called once for each monster that dies
    public void addKill(MonsterEntity monster) {
        if (monster == monsterSpawner.getBoss() && getHero().isAlive())
            getHero().heal(getHero().getMaxHp() / 2); // the reward for beating a boss
        monsterSpawner.addKill(monster);
        kills++;
        killLabel.setText("Kills: " + kills);
    }

    // True if a character of this size standing at x, y would touch a wall
    public boolean hitsWall(double x, double y, double width, double height) {
        double left = x + (200 - width) / 2.0;
        double top = y + (200 - height) / 2.0;
        for (Rectangle wall : getWalls()) {
            if (wall.intersects(left, top, width, height))
                return true;
        }
        return false;
    }

    // True if there is no wall between these two points
    public boolean canSee(double x1, double y1, double x2, double y2) {
        final int STEPS = 40;
        final double SIZE = 10;
        for (int i = 0; i <= STEPS; i++) {
            double x = x1 + (x2 - x1) * i / STEPS;
            double y = y1 + (y2 - y1) * i / STEPS;
            if (hitsWall(x - 100, y - 100, SIZE, SIZE)) // hitsWall() needs the corner, not the middle
                return false;
        }
        return true;
    }

    // ---- Used by MainApp ----

    // Stop the whole battle (used by the menu)
    public void pause() {
        isPaused = true;
        impactFrame.stop(); // it must not stay behind the menu
        heroEntity.releaseAll();
        loop.stop();
    }

    public void resume() {
        isPaused = false;
        heroEntity.releaseAll();
        loop.start();
    }

    public void setOnGameOver(Runnable action) {
        onGameOver = action;
    }

    public static Label whiteLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        return label;
    }

    // Kill count, boss bar and stamina bars for the edges of the screen
    public Label getKillLabel() {
        return killLabel;
    }

    public BossBar getBossBar() {
        return bossBar;
    }

    public VBox getStaminaBox() {
        return staminaBox;
    }

    public MovieBars getMovieBars() {
        return movieBars;
    }

    // ---- Getter methods ----

    public double getMapWidth() {
        return mapView.getCanvas().getWidth();
    }

    public double getMapHeight() {
        return mapView.getCanvas().getHeight();
    }

    public ArrayList<Rectangle> getWalls() {
        return mapView.getWalls();
    }

    public HeroEntity getHeroEntity() {
        return heroEntity;
    }

    public Character getHero() {
        return heroEntity.getData();
    }

    public boolean isDead() {
        return heroEntity.isDead();
    }

    public MonsterSpawner getMonsterSpawner() {
        return monsterSpawner;
    }

    public ArrayList<MonsterEntity> getMonsters() {
        return monsters;
    }

    public FireParticles getFireParticles() {
        return fireParticles;
    }

    public FireParticles getFloorFire() {
        return floorFire;
    }

    public FireParticles getDragonFire() {
        return dragonFire;
    }

    public int getKills() {
        return kills;
    }

    public int getPlayTime() {
        return (int) playTime;
    }

    public String getKiller() {
        return killer;
    }
}
