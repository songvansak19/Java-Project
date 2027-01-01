package com.arena.ui;

import javafx.animation.AnimationTimer;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.InputEvent;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;

// Mira, the shop seller: she breathes, blinks and talks.
// She greets the player by herself when she is shown, and stops when the shop closes.
public class MiraView extends VBox {
    private static final double WIDTH = 232;
    private static final int PICTURE_SIZE = 256;

    // Each face: the first picture is shown when she is quiet, the others are used while talking.
    // The numbers are the pictures in Mira_Faces.png, from left to right.
    private static final int[] SMILE = { 0, 3, 4, 3 };
    private static final int[] LAUGH = { 5, 3 };
    private static final int[] SAD = { 6, 7 };
    private static final int[] SURPRISED = { 3, 4 };
    private static final int[] BLINK = { 1, 2, 1 }; // half closed, closed, half closed

    private static final String[] GREETINGS = { "Welcome back! Still in one piece?",
            "Need a better sword?", "Fresh blades, warm scarves!" };
    private static final String[] ADMIRE = { "Ooh, good eye! That one is special.",
            "Careful, that one is powerful!" };
    private static final String[] THANKS = { "Great choice! Go get them!", "That one suits you!" };
    private static final String[] NO_GOLD = { "Oh, you need more gold for that one.",
            "Come back when you have more gold!" };
    private static final String[] WAITING = { "Take your time, the monsters can wait.",
            "Just looking? That's fine!", "The Vampire asked for garlic bread. Strange.",
            "No refunds if you get eaten!", "Browsing is free. Swords are not." };

    private final double LETTERS_PER_SECOND = 30;
    private final double MOUTH_TIME = 0.1; // seconds per mouth picture
    private final double FACE_TIME = 2; // seconds until she smiles again after talking
    private final double BREATH_TIME = 3; // seconds per breath
    private final double BREATH_SIZE = 4; // pixels
    private final double BLINK_TIME = 0.07; // seconds per blink picture
    private final double WAIT_TIME = 10; // seconds without a click or key

    private final ImageView picture;
    // The whole line is always there, but the second part is invisible.
    // This way the words don't jump to the next line while she talks.
    private final Text shownText = new Text();
    private final Text hiddenText = new Text();

    private String line = "";
    private int[] face = SMILE;
    private double breathTime = 0;
    private double talkTime = 0; // seconds since she started this line
    private double nextBlink = 3; // seconds until she blinks
    private double waitTime = 0; // seconds since the last click or key
    private boolean hasWaited = false; // true after the waiting line, until the next click or key

    private final EventHandler<InputEvent> onInput = e -> {
        waitTime = 0;
        hasWaited = false;
    };

    private final AnimationTimer timer = new AnimationTimer() {
        private long lastTime = 0;

        @Override
        public void start() {
            lastTime = 0;
            super.start();
        }

        @Override
        public void handle(long now) {
            if (lastTime != 0)
                update(Math.min((now - lastTime) / 1_000_000_000.0, 0.05));
            lastTime = now;
        }
    };

    public MiraView() {
        setAlignment(Pos.TOP_CENTER);
        setMaxWidth(WIDTH);

        picture = new ImageView(new Image("assets/shop/Mira_Faces.png"));
        picture.setSmooth(false);
        showPicture(SMILE[0]);

        // Cut off what sinks below the edge while she breathes
        Pane pictureBox = new Pane(picture);
        pictureBox.setMinSize(WIDTH, PICTURE_SIZE);
        pictureBox.setMaxSize(WIDTH, PICTURE_SIZE);
        pictureBox.setClip(new Rectangle(WIDTH, PICTURE_SIZE));

        Polygon arrow = new Polygon(0, 0, 14, 0, 7, 8);
        arrow.setFill(Color.web("#f7ead6"));

        getChildren().addAll(createBubble(), arrow, pictureBox);

        // Start when she is shown, stop when the shop closes
        sceneProperty().addListener((o, oldScene, newScene) -> changeScene(oldScene, newScene));
    }

    private StackPane createBubble() {
        Font font = Font.loadFont(getClass().getResourceAsStream("/assets/fonts/PixelifySans.ttf"), 16);
        shownText.setFont(font);
        shownText.setFill(Color.web("#24141c"));
        hiddenText.setFont(font);
        hiddenText.setFill(Color.TRANSPARENT);

        TextFlow textFlow = new TextFlow(shownText, hiddenText);
        textFlow.setTextAlignment(TextAlignment.CENTER);
        textFlow.setMaxHeight(USE_PREF_SIZE); // keeps the text in the middle

        StackPane bubble = new StackPane(textFlow);
        bubble.setStyle("-fx-background-color: #f7ead6; -fx-border-color: #24141c; -fx-border-width: 2; -fx-padding: 6;");
        bubble.setMinSize(WIDTH - 24, 62);
        bubble.setMaxSize(WIDTH - 24, 62);
        return bubble;
    }

    private void changeScene(Scene oldScene, Scene newScene) {
        if (oldScene != null) {
            oldScene.removeEventFilter(MouseEvent.MOUSE_PRESSED, onInput);
            oldScene.removeEventFilter(KeyEvent.KEY_PRESSED, onInput);
            timer.stop();
        }
        if (newScene != null) {
            newScene.addEventFilter(MouseEvent.MOUSE_PRESSED, onInput);
            newScene.addEventFilter(KeyEvent.KEY_PRESSED, onInput);
            greet();
            timer.start();
        }
    }

    // What the shop can tell her to say
    public void greet() {
        say(GREETINGS, SMILE);
    }

    public void admire() { // the player looks at an Epic or Legendary item
        say(ADMIRE, SURPRISED);
    }

    public void thankYou() { // the player bought something
        say(THANKS, LAUGH);
    }

    public void notEnoughGold() {
        say(NO_GOLD, SAD);
    }

    // Start a random line, but never the same one twice in a row
    private void say(String[] lines, int[] newFace) {
        String newLine = line;
        while (newLine.equals(line)) {
            newLine = lines[(int) (Math.random() * lines.length)];
        }
        line = newLine;
        face = newFace;
        talkTime = 0;
        waitTime = 0;
        showText(0);
    }

    private void showText(int letters) {
        shownText.setText(line.substring(0, letters));
        hiddenText.setText(line.substring(letters));
    }

    private void showPicture(int number) {
        // The picture is a bit wider than the view, so start 2 pixels later
        picture.setViewport(new Rectangle2D(number * PICTURE_SIZE + 2, 0, WIDTH, PICTURE_SIZE));
    }

    private void update(double dt) {
        breathe(dt);
        talk(dt);
        waitForPlayer(dt);
    }

    // Slowly down and up again
    private void breathe(double dt) {
        breathTime += dt;
        double wave = (1 - Math.cos(2 * Math.PI * breathTime / BREATH_TIME)) / 2; // from 0 to 1
        picture.setTranslateY(Math.round(wave * BREATH_SIZE));
    }

    private void talk(double dt) {
        talkTime += dt;
        double lineTime = line.length() / LETTERS_PER_SECOND;

        if (talkTime < lineTime) {
            showText((int) (talkTime * LETTERS_PER_SECOND));
            showPicture(face[(int) (talkTime / MOUTH_TIME) % face.length]);
            return;
        }

        showText(line.length());
        if (talkTime > lineTime + FACE_TIME)
            face = SMILE;
        blink(dt);
    }

    // She only blinks while she smiles and doesn't talk
    private void blink(double dt) {
        nextBlink -= dt;
        int step = (int) (-nextBlink / BLINK_TIME); // which blink picture is next
        if (step >= BLINK.length) {
            nextBlink = 2 + Math.random() * 3;
        }
        boolean isBlinking = nextBlink <= 0 && face == SMILE;
        showPicture(isBlinking ? BLINK[step] : face[0]);
    }

    private void waitForPlayer(double dt) {
        waitTime += dt;
        if (waitTime >= WAIT_TIME && !hasWaited) {
            hasWaited = true;
            say(WAITING, SMILE);
        }
    }
}
