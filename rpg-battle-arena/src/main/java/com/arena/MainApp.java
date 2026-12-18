// JavaFX Application entry point & scene switching

package com.arena;

import com.arena.model.Character;
import com.arena.model.Warrior;
import com.arena.service.BattleService;
import com.arena.ui.BattleView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainApp extends Application {
    private Scene scene;
    private final BattleService battleService = new BattleService();

    @Override
    public void start(Stage stage) {
        scene = new Scene(new StackPane(), 900, 600);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        // Temporary test hero so you can jump straight into BattleView:
        Character testHero = new Warrior("Arthur", "sak");
        showBattle(testHero, 1);

        stage.setTitle("RPG Battle Arena");
        stage.setScene(scene);
        stage.show();
    }

    public void showBattle(Character hero, int difficulty) {
        BattleView battleView = new BattleView(hero, difficulty, battleService, () -> {
            // Later: showDashboard();
            System.out.println("Returning to dashboard...");
        });
        scene.setRoot(battleView);
    }

    public static void main(String[] args) {
        launch(args);
    }
}