package com.arena.ui.knight;

import com.arena.ui.BattleView;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;

// The flash when the Frostfire Knight disappears or appears (see KnightDodge): a star of light, its light
// on the floor, and his white figure. When he disappears, the figure shrinks into a thin line of light.
// When he appears, it opens again.
public class KnightBlink {
    // First row: the star flashes. Second row: its light on the floor. Third row: a small star that twinkles,
    // for KnightEntrance. 8 pictures each.
    public static final Image STAR_IMAGE = new Image("assets/monsters/knight/Knight_Star.png");
    public static final double SIZE = 256; // pixels of one picture
    public static final int PICTURES = 8;
    public static final double PICTURE_TIME = 0.022; // seconds
    private final double STAR_HEIGHT = 25; // the star is so far above the middle of his body
    private final double FEET = 30; // the floor is so far under it
    private final double FEET_IN_PICTURE = 62; // and so far under the middle of his picture

    private final double LINE_TIME = 0.08; // seconds from his full figure to the line, or back
    private final double FADE_TIME = 0.05; // then the line goes out, or he gets his normal colors
    private final double THIN = 0.07; // the line is so wide, compared to him
    private final double TALL = 0.9; // and so much taller than him
    private final int WHITE = 0xffffffff;
    private final int COLD_WHITE = 0xffaee6ff; // when he appears, so he doesn't look gray while it fades

    private final boolean isAppearing;
    private final ImageView star = new ImageView(STAR_IMAGE);
    private final ImageView light = new ImageView(STAR_IMAGE);
    private final ImageView figure = new ImageView();
    private double side; // -1: his picture is mirrored
    private double figureY;
    private double time = 0;
    private boolean isActive = false;

    // isAppearing: the line opens. false: he becomes the line.
    public KnightBlink(boolean isAppearing) {
        this.isAppearing = isAppearing;
        figure.setSmooth(false);
        star.setSmooth(false);
    }

    public void start(KnightEntity knight, BattleView battleView) {
        stop(battleView); // the last one
        ImageView original = knight.getImageView();
        figure.setImage(makeWhite(knight.getPixels()));
        figure.setFitWidth(original.getFitWidth());
        figure.setFitHeight(original.getFitHeight());
        figure.setLayoutX(original.getLayoutX() + original.getTranslateX());
        figure.setLayoutY(original.getLayoutY() + original.getTranslateY());
        figureY = figure.getLayoutY();
        side = original.getScaleX();
        double depth = original.getViewOrder();
        figure.setViewOrder(depth - 0.0002); // in front of the ice copy
        star.setViewOrder(depth - 0.0003);

        star.setLayoutX(knight.getCenterX() - SIZE / 2);
        star.setLayoutY(knight.getCenterY() - STAR_HEIGHT - SIZE / 2);
        light.setLayoutX(knight.getCenterX() - SIZE / 2);
        light.setLayoutY(knight.getCenterY() + FEET - SIZE / 2);
        battleView.getChildren().addAll(figure, star);
        battleView.getChildren().add(1, light); // on the floor, under everyone

        isActive = true;
        time = 0;
        draw();
    }

    // His shape in one color. His shadow isn't solid enough, so it isn't part of it.
    private Image makeWhite(int[] pixels) {
        int color = isAppearing ? COLD_WHITE : WHITE;
        int size = (int) Math.sqrt(pixels.length); // the picture is a square
        for (int i = 0; i < pixels.length; i++)
            pixels[i] = pixels[i] >>> 24 >= IceCrystal.SOLID ? color : 0;
        WritableImage white = new WritableImage(size, size);
        white.getPixelWriter().setPixels(0, 0, size, size, PixelFormat.getIntArgbInstance(), pixels, 0, size);
        return white;
    }

    public void update(double dt, BattleView battleView) {
        if (!isActive)
            return;
        time += dt;
        if (time >= PICTURES * PICTURE_TIME)
            stop(battleView);
        else
            draw();
    }

    private void draw() {
        int picture = (int) (time / PICTURE_TIME);
        star.setViewport(new Rectangle2D(picture * SIZE, 0, SIZE, SIZE));
        light.setViewport(new Rectangle2D(picture * SIZE, SIZE, SIZE, SIZE));

        double part = Math.min(time / LINE_TIME, 1); // from 0 to 1
        double width = isAppearing ? part * part : 1 - part * part; // 1: his full figure, 0: the line
        double height = 1 + TALL * (1 - width);
        figure.setScaleX(side * Math.max(width, THIN));
        figure.setScaleY(height);
        figure.setLayoutY(figureY - FEET_IN_PICTURE * (height - 1)); // it grows up from the floor
        figure.setOpacity(Math.max(0, Math.min(1 - (time - LINE_TIME) / FADE_TIME, 1)));
    }

    private void stop(BattleView battleView) {
        isActive = false;
        battleView.getChildren().removeAll(figure, star, light);
    }

    // True until the line is completely open: so long we don't see the knight himself
    public boolean isHidingHim() {
        return isActive && isAppearing && time < LINE_TIME;
    }
}
