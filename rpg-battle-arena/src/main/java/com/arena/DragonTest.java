package com.arena;

import com.arena.model.Character;
import com.arena.model.Mage;
import com.arena.model.Monster;
import com.arena.model.Warrior;
import com.arena.ui.BattleView;
import com.arena.ui.MonsterEntity;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

// Only for testing: a battle against the Dragon, without login and without other monsters.
// Run it with: mvn compile javafx:run -Dmain.class=com.arena.DragonTest
public class DragonTest extends Application {
    private Stage stage;
    private BattleView battleView;
    private Label help = BattleView.whiteLabel("");
    private boolean isImmortal = false; // stays on for the next battle

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Dragon Test");
        stage.setResizable(false);
        showBattle(new Mage("Mage", "test"));
        stage.show();

        help.setMouseTransparent(true); // clicks go through to the game
        showHelp();
        AnimationTimer timer = new AnimationTimer() { // runs handle() for every frame
            @Override
            public void handle(long now) {
                keepAlive();
            }
        };
        timer.start();
    }

    private void showHelp() {
        help.setText("1: Mage\n2: Warrior\nR: Dragon to half health (rage)\nH: heal the hero\nI: immortal "
                + (isImmortal ? "(on)" : "(off)"));
    }

    // An immortal hero still loses health, so we can see every hit. At half health it is filled up again.
    private void keepAlive() {
        Character hero = battleView.getHero();
        if (isImmortal && !battleView.isDead() && hero.getHp() <= hero.getMaxHp() / 2)
            hero.restoreHp();
    }

    private void showBattle(Character hero) {
        if (battleView != null)
            battleView.pause(); // stop the old battle

        battleView = new BattleView(hero);
        battleView.getMonsterSpawner().setOnlyDragon();
        battleView.setMinSize(battleView.getMapWidth(), battleView.getMapHeight());
        battleView.setMaxSize(battleView.getMapWidth(), battleView.getMapHeight());

        VBox staminaBox = battleView.getStaminaBox();

        StackPane root = new StackPane(battleView, staminaBox, battleView.getBossBar(), help,
                battleView.getMovieBars());
        root.setStyle("-fx-background-color: #111116;");
        StackPane.setAlignment(staminaBox, Pos.BOTTOM_LEFT);
        StackPane.setAlignment(battleView.getBossBar(), Pos.TOP_CENTER);
        StackPane.setAlignment(help, Pos.TOP_LEFT);
        StackPane.setMargin(staminaBox, new Insets(15));
        StackPane.setMargin(battleView.getBossBar(), new Insets(12));
        StackPane.setMargin(help, new Insets(15));

        Scene scene = new Scene(root, 800, 600, Color.web("#111116"));
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> pressTestKey(e.getCode()));
        battleView.update(scene);
        battleView.setOnGameOver(() -> showBattle(createSameHero(hero))); // try again at once
        stage.setScene(scene);
    }

    private void pressTestKey(KeyCode key) {
        if (key == KeyCode.DIGIT1)
            showBattle(new Mage("Mage", "test"));
        if (key == KeyCode.DIGIT2)
            showBattle(new Warrior("Warrior", "test"));
        if (key == KeyCode.R)
            weakenDragon();
        if (key == KeyCode.H && !battleView.isDead())
            battleView.getHero().restoreHp();
        if (key == KeyCode.I) {
            isImmortal = !isImmortal;
            showHelp();
        }
    }

    private Character createSameHero(Character hero) {
        if (hero instanceof Mage)
            return new Mage("Mage", "test");
        return new Warrior("Warrior", "test");
    }

    // Down to half health, so the scene starts and it gets angry
    private void weakenDragon() {
        MonsterEntity dragon = battleView.getMonsterSpawner().getBoss();
        if (dragon == null)
            return;
        Monster data = dragon.getData();
        int damage = data.getHp() - data.getMaxHp() / 2;
        if (damage > 0)
            data.takeDamage(damage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
