package com.arena.ui;

import com.arena.model.Character;
import com.arena.model.Mage;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.Transition;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.util.Duration;

// Screen shown on top of the battle after the hero dies.
// It fades in, then the kills and the time count up from 0.
public class GameOverView extends StackPane {
    private final int ZOOM = 5; // the hero is drawn 5 times bigger
    private final double PANEL_WIDTH = 440;
    private final Duration FADE_TIME = Duration.millis(400);
    private final Duration COUNT_TIME = Duration.millis(800);

    private final Label killsLabel = new Label("0");
    private final Label timeLabel = new Label("0:00");

    // killer: name of the monster that killed the hero. seconds: how long the battle took.
    public GameOverView(Character hero, String killer, int kills, int seconds,
            Runnable onRestart, Runnable onChangeHero, Runnable onQuit) {
        Font.loadFont(getClass().getResourceAsStream("/assets/fonts/PixelifySans.ttf"), 16);
        Font.loadFont(getClass().getResourceAsStream("/assets/fonts/VT323.ttf"), 16); // for the numbers
        getStylesheets().add(getClass().getResource("/game-over.css").toExternalForm());
        getStyleClass().add("game-over");

        Button restart = createButton("Try again", onRestart);
        restart.getStyleClass().add("main-button");
        HBox otherButtons = new HBox(10, createButton("Change hero", onChangeHero), createButton("Quit", onQuit));

        VBox rows = new VBox(createRow("Kills", killsLabel), createRow("Time", timeLabel));
        VBox buttons = new VBox(10, restart, otherButtons);

        VBox panel = new VBox(18, createPicture(hero), createLabel("Game over", "title"),
                createLabel(getMessage(killer), "message"), rows, buttons);
        panel.getStyleClass().add("panel");
        panel.setAlignment(Pos.CENTER);
        panel.setMaxSize(PANEL_WIDTH, Region.USE_PREF_SIZE);
        getChildren().add(panel);

        playAnimation(kills, seconds);
    }

    private void playAnimation(int kills, int seconds) {
        // Goes from 0 to 1 and shows that part of both numbers
        Transition countUp = new Transition() {
            {
                setCycleDuration(COUNT_TIME);
                setInterpolator(Interpolator.EASE_OUT); // slower at the end
            }

            @Override
            protected void interpolate(double progress) {
                killsLabel.setText("" + Math.round(kills * progress));
                timeLabel.setText(formatTime((int) Math.round(seconds * progress)));
            }
        };

        setOpacity(0); // hidden until the fade starts
        FadeTransition fadeIn = new FadeTransition(FADE_TIME, this);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.setOnFinished(e -> countUp.play());
        fadeIn.play();
    }

    // 118 seconds is shown as 1:58
    private String formatTime(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    private String getMessage(String killer) {
        // There is only one boss at a time, but many Orcs and Skeletons
        boolean isBoss = killer.equals("Vampire") || killer.equals("Dragon");
        return isBoss ? "The " + killer + " got you." : "The " + killer + "s got you.";
    }

    // The last picture of the death animation
    private ImageView createPicture(Character hero) {
        // File, image height, then where the fallen hero is in the last picture
        if (hero instanceof Mage)
            return cutPicture("Mage_Death.png", 32, 0, 13, 30, 14);
        return cutPicture("Soldier_Death.png", 100, 42, 46, 30, 14);
    }

    private ImageView cutPicture(String fileName, int imageHeight, int x, int y, int width, int height) {
        // The last "false" keeps the pixels sharp
        Image image = new Image("assets/heroes/" + fileName, 0, imageHeight * ZOOM, true, false);
        double lastPictureX = image.getWidth() - imageHeight * ZOOM; // the pictures are squares next to each other
        ImageView picture = new ImageView(image);
        picture.setViewport(new Rectangle2D(lastPictureX + x * ZOOM, y * ZOOM, width * ZOOM, height * ZOOM));
        return picture;
    }

    // One row: name on the left, number on the right
    private HBox createRow(String name, Label value) {
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox row = new HBox(new Label(name), space, value);
        row.getStyleClass().add("row");
        value.getStyleClass().add("number");
        row.setAlignment(Pos.CENTER);
        return row;
    }

    private Label createLabel(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    private Button createButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setPrefWidth(PANEL_WIDTH);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> action.run());
        return button;
    }
}
