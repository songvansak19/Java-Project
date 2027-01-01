package com.arena;

import com.arena.ui.MiraView;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// Temporary: opens only Mira, to see how she moves and talks
public class MiraTest {
    public static void main(String[] args) {
        Platform.startup(() -> {
            MiraView mira = new MiraView();
            HBox buttons = new HBox(8,
                    button("Greet", mira::greet),
                    button("Special item", mira::admire),
                    button("Buy", mira::thankYou),
                    button("No gold", mira::notEnoughGold));
            buttons.setAlignment(Pos.CENTER);

            VBox root = new VBox(20, mira, buttons);
            root.setAlignment(Pos.CENTER);
            root.setStyle("-fx-background-color: #4a2d47;");

            Stage stage = new Stage();
            stage.setTitle("Mira Test");
            stage.setScene(new Scene(root, 400, 440));
            stage.show();
        });
    }

    private static Button button(String text, Runnable action) {
        Button button = new Button(text);
        button.setOnAction(e -> action.run());
        return button;
    }
}
