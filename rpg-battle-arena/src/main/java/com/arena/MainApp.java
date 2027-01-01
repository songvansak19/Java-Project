// JavaFX Application entry point & scene switching

package com.arena;

import java.io.IOException;

import com.arena.ui.BattleView;
import com.arena.ui.GameOverView;
import com.arena.ui.LoginView;
import com.arena.ui.MenuView;
import com.arena.model.Character;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import com.arena.model.Item;
import com.arena.model.Mage;
import com.arena.model.Warrior;
import com.arena.service.AuthService;
import com.arena.service.ItemService;
import com.arena.storage.FileManager;

// import com.arena.ui.MenuView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class MainApp extends Application {
    private Scene scene;
    private final double SCALEX = 1;
    private final double SCALEY = 1;

    // Change to false to play as the Warrior
    private final boolean PLAY_AS_MAGE = false;

    private final int SCREEN_W = 800;
    private final int SCREEN_H = 600;

    @Override
    public void start(Stage stage) throws IOException {
        AuthService auth = new AuthService(new FileManager());
        LoginView login = new LoginView(auth, user -> {
            System.out.println("Logged in: " + user.getUsername());
            showBattle(stage, user.getUsername());
        });
        Scene loginScene = new Scene(login, 800, 600);

        stage.setTitle("Dungeon Arena");
        stage.setResizable(false);
        stage.setScene(loginScene);
        stage.centerOnScreen();
        stage.show();
    }

    private Character createHero(String username) {
        if (PLAY_AS_MAGE) {
            return new Mage("Mage", username);
        }
        return new Warrior("Warrior", username);
    }

    // Starts a new battle with a new hero (also used by the Restart button)
    private void showBattle(Stage stage, String username) {
        BattleView battleView = new BattleView(createHero(username));
        battleView.setScaleX(SCALEX);
        battleView.setScaleY(SCALEY);
        double mapWidth = battleView.getMapWidth();
        double mapHeight = battleView.getMapHeight();

        battleView.setMinSize(mapWidth, mapHeight);
        battleView.setPrefSize(mapWidth, mapHeight);
        battleView.setMaxSize(mapWidth, mapHeight);

        StackPane root = new StackPane(battleView);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #111116;");

        // Stamina bars stay in the bottom left corner of the screen
        VBox staminaBox = battleView.getStaminaBox();
        StackPane.setAlignment(staminaBox, Pos.BOTTOM_LEFT);
        StackPane.setMargin(staminaBox, new Insets(15));
        root.getChildren().add(staminaBox);

        scene = new Scene(root, SCREEN_W, SCREEN_H, Color.web("#111116"));
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        battleView.update(scene);
        // press "I" opens and closes the shop menu, the battle is paused while it is open
        ItemService shop = new ItemService();
        shop.addItem(new Item("S1", "Iron Sword", "Sword", 30, 5));
        shop.addItem(new Item("R1", "Power Ring", "Ring", 50, 8));
        MenuView menu = new MenuView(shop, battleView.getHero());
        menu.setMaxSize(SCREEN_W, SCREEN_H);
        menu.setOnMousePressed(e -> e.consume()); // clicks don't reach the game
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            boolean isTyping = scene.getFocusOwner() instanceof TextInputControl;
            if (e.getCode() != KeyCode.I || isTyping || battleView.isDead())
                return;
            if (root.getChildren().remove(menu)) {
                battleView.resume();
            } else {
                root.getChildren().add(menu);
                battleView.pause();
            }
            e.consume();
        });

        // Game Over screen with the Restart and Quit buttons
        battleView.setOnGameOver(() -> {
            Runnable restart = () -> {
                battleView.pause(); // stop the old battle
                showBattle(stage, username);
            };
            root.getChildren().add(new GameOverView(restart, () -> Platform.exit()));
        });

        stage.setScene(scene);
        stage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
