package com.arena.ui;

import java.util.function.Consumer;

import com.arena.model.Character;
import com.arena.model.Mage;
import com.arena.model.Monster;
import com.arena.model.Warrior;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Separator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.util.Duration;

// Screen shown after login: pick the Mage or the Warrior
public class HeroSelectView extends VBox {
    private final int ZOOM = 6; // the pictures are drawn 6 times bigger

    private final int IDLE_FRAMES = 6; // pictures in each idle image
    private final Timeline idleAnimation = new Timeline();

    // The best hero stats, used to fill the bars
    private final double BEST_HEALTH = 150;
    private final double BEST_ATTACK = 30;

    private final Consumer<Character> onChoose; // what to do with the chosen hero

    public HeroSelectView(String username, Consumer<Character> onChoose) {
        super(22);
        this.onChoose = onChoose;

        Font.loadFont(getClass().getResourceAsStream("/assets/fonts/PixelifySans.ttf"), 16);
        getStylesheets().add(getClass().getResource("/hero-select.css").toExternalForm());
        getStyleClass().add("hero-select");
        setAlignment(Pos.CENTER);

        // File, image height, then the x and y where the hero starts in the image
        ImageView magePicture = createPicture("Mage_Idle.png", 32, 3, 4);
        magePicture.setScaleX(-1); // drawn facing left, so flip it
        ImageView warriorPicture = createPicture("Soldier_Idle.png", 100, 37, 37);

        VBox mageCard = createCard(new Mage("Mage", username), magePicture,
                "Shoots from far away, but can't take many hits.", "Fire Ring (Q)");
        VBox warriorCard = createCard(new Warrior("Warrior", username), warriorPicture,
                "Fights up close and lasts longer. Sword swings are free.", "Power Strike (Q)");

        HBox cards = new HBox(30, mageCard, warriorCard);
        cards.setAlignment(Pos.CENTER);
        getChildren().addAll(createLabel("Choose your hero", "title"), cards);

        idleAnimation.setCycleCount(Animation.INDEFINITE);
        idleAnimation.play();
    }

    private VBox createCard(Character hero, ImageView picture, String description, String specialName) {
        StackPane pictureBox = new StackPane(picture);
        pictureBox.getStyleClass().add("picture-box");

        Label descriptionLabel = createLabel(description, "description");
        descriptionLabel.setWrapText(true);
        descriptionLabel.setMinHeight(44); // room for two lines

        // Try the special attack on a fake monster to get its damage
        int specialDamage = hero.specialAttack(new Monster("Test", 1, 0, 0));
        HBox special = new HBox(createLabel(specialName, "stat"), createSpace(),
                createLabel(specialDamage + " damage", "damage"));

        Button playButton = new Button("Play as " + hero.getName());
        playButton.setMaxWidth(Double.MAX_VALUE);
        playButton.setOnAction(e -> {
            idleAnimation.stop();
            onChoose.accept(hero);
        });

        VBox card = new VBox(10, pictureBox, createLabel(hero.getName(), "hero-name"), descriptionLabel,
                createStat("Health", hero.getMaxHp(), BEST_HEALTH, "health-bar"),
                createStat("Attack", hero.getAttack(), BEST_ATTACK, "attack-bar"),
                new Separator(), special, playButton);
        card.getStyleClass().add("card");
        return card;
    }

    // Cuts 25x25 pictures of the hero out of the image and plays them one after another
    private ImageView createPicture(String fileName, int imageHeight, int x, int y) {
        // The last "false" keeps the pixels sharp
        Image image = new Image("assets/heroes/" + fileName, 0, imageHeight * ZOOM, true, false);
        ImageView picture = new ImageView(image);
        for (int i = 0; i <= IDLE_FRAMES; i++) {
            // The pictures in the image are squares next to each other. The last step is the first picture again.
            int frameX = x + (i % IDLE_FRAMES) * imageHeight;
            Rectangle2D frame = new Rectangle2D(frameX * ZOOM, y * ZOOM, 25 * ZOOM, 25 * ZOOM);
            idleAnimation.getKeyFrames().add(
                    new KeyFrame(Duration.millis(i * 150), e -> picture.setViewport(frame)));
        }
        picture.setViewport(new Rectangle2D(x * ZOOM, y * ZOOM, 25 * ZOOM, 25 * ZOOM));
        return picture;
    }

    // One row: name, bar and number
    private HBox createStat(String name, int value, double best, String barStyle) {
        Label nameLabel = createLabel(name, "stat");
        nameLabel.setPrefWidth(80);

        ProgressBar bar = new ProgressBar(value / best);
        bar.getStyleClass().add(barStyle);
        bar.setPrefSize(180, 16);

        HBox row = new HBox(nameLabel, bar, createSpace(), createLabel("" + value, "stat"));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // Empty space that pushes the next label to the right
    private Region createSpace() {
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        return space;
    }

    private Label createLabel(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }
}
