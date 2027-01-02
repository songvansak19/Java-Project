package com.arena.ui.knight;

import java.util.List;

import com.arena.ui.BattleView;
import com.arena.ui.effect.Animator;

import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

// An impact frame, like in an anime: for a split second the game stands still, and we see the hit only in black,
// white and ice blue. It comes when the Frostfire Knight stamps his foot at the end of his movie scene
// (see KnightEntrance). BattleView updates nothing else while it is running.
public class ImpactFrame {
    private final double PICTURE_TIME = 0.06; // seconds
    private final int COUNT = 3;

    // 3 pictures for the whole screen: white, black, and white again. The knight isn't in them.
    private static final Image PICTURES = new Image("assets/monsters/knight/Knight_Impact.png");
    private final int WIDTH = 420; // small pixels of one picture, enough for a very wide monitor
    private final int HEIGHT = 170;
    private final double SQUARE = 4; // every small pixel becomes a square of this size

    // The knight in these 3 pictures, as an ink drawing: big and black, big and white, and black in his normal size
    private static final Image KNIGHT_IMAGE = new Image("assets/monsters/knight/Knight_Ink.png");
    private final double FEET_X = 192; // the place between his feet in his pictures
    private final double FEET_Y = 285;

    private final Canvas canvas = new Canvas(WIDTH * SQUARE, HEIGHT * SQUARE);
    private final ImageView knight = new ImageView(); // in front of the canvas
    private final Animator animator = new Animator(knight);

    private int shown; // the picture that we see now: 0 is the first one
    private double time; // seconds since the start
    private boolean isActive = false;

    public ImpactFrame() {
        canvas.getGraphicsContext2D().setImageSmoothing(false); // sharp squares
        canvas.setViewOrder(BattleView.IMPACT);
        knight.setViewOrder(BattleView.IMPACT - 0.01);
        knight.setSmooth(false);
        animator.makeSharp();
        animator.addAnimation("ink", KNIGHT_IMAGE);
        stop();
    }

    // x, y: the place between his feet. It is in the middle of the pictures.
    public void start(double x, double y) {
        canvas.setLayoutX(x - canvas.getWidth() / 2);
        canvas.setLayoutY(y - canvas.getHeight() / 2);
        knight.setLayoutX(x - FEET_X);
        knight.setLayoutY(y - FEET_Y);
        canvas.setVisible(true);
        knight.setVisible(true);
        isActive = true;
        time = 0;
        show(0);
    }

    public void update(double dt) {
        time += dt;
        int picture = (int) (time / PICTURE_TIME);
        if (picture >= COUNT)
            stop();
        else if (picture != shown)
            show(picture);
    }

    public void stop() {
        isActive = false;
        canvas.setVisible(false);
        knight.setVisible(false);
    }

    private void show(int picture) {
        shown = picture;
        canvas.getGraphicsContext2D().drawImage(PICTURES, picture * WIDTH, 0, WIDTH, HEIGHT, 0, 0, canvas.getWidth(),
                canvas.getHeight());
        animator.showFrame("ink", picture);
    }

    public boolean isActive() {
        return isActive;
    }

    // From back to front
    public List<Node> getNodes() {
        return List.of(canvas, knight);
    }
}
