package com.arena.ui.knight;

import java.util.ArrayList;

import com.arena.ui.BattleView;
import com.arena.ui.hero.HeroEntity;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

// Spikes of ice that shoot out of the floor when the Frostfire Knight slams his foot down (see KnightSlashes).
// They stand for a moment and break into pieces. They are only for the looks, and do no damage.
public class IceSpikes {
    // 3 different spikes (rows), and 10 pictures of each: it comes out, stands and shines, and breaks
    private static final Image IMAGE = new Image("assets/monsters/knight/Knight_Spikes.png");
    private final int SHAPES = 3;
    private final double SIZE = 96; // pixels of one picture
    private final double FOOT = 84; // the floor is this far under the top of the picture
    private final double[] PICTURE_ENDS = { 0.03, 0.06, 0.1, 0.17, 0.24, 0.31, 0.38, 0.44, 0.52, 0.62 }; // seconds

    // Two half rings: the inner one comes first
    private final double[] RADIUS = { 62, 106 }; // pixels
    private final int[] COUNT = { 4, 7 };
    private final double[] START = { 0, 0.07 }; // seconds
    private final double[] SCALE = { 0.8, 1 };
    private final double SPREAD = 105; // degrees to both sides
    private final double HERO_SPACE = 45; // pixels: no spike comes out next to the hero, so we always see him

    private static class Spike {
        ImageView imageView;
        int shape;
        double x, y; // its foot
        double time; // below 0: it is still under the floor
    }

    private final ArrayList<Spike> spikes = new ArrayList<>();

    // x, y: the floor under his foot. angle: to the hero, in radians. Nothing comes out behind him.
    public void start(double x, double y, double angle, BattleView battleView) {
        for (int ring = 0; ring < RADIUS.length; ring++) {
            for (int i = 0; i < COUNT[ring]; i++) {
                double part = (double) i / (COUNT[ring] - 1) * 2 - 1; // from -1 to 1
                double direction = angle + Math.toRadians(part * SPREAD) + random(-0.1, 0.1);
                double distance = RADIUS[ring] + random(-8, 8);
                double spikeX = x + Math.cos(direction) * distance;
                double spikeY = y + Math.sin(direction) * distance;
                if (!FlyingSlash.isWall(spikeX, spikeY, battleView))
                    addSpike(spikeX, spikeY, SCALE[ring], START[ring] + random(0, 0.05), battleView);
            }
        }
    }

    // Some small ones around the feet of the crystal copy (see IceCopy)
    public void startSmall(double x, double y, BattleView battleView) {
        final int SMALL_COUNT = 6;
        for (int i = 0; i < SMALL_COUNT; i++) {
            double angle = 2 * Math.PI * (i + random(0, 0.5)) / SMALL_COUNT;
            addSpike(x + Math.cos(angle) * 30, y + Math.sin(angle) * 11, random(0.35, 0.55), random(0, 0.05),
                    battleView);
        }
    }

    // A full ring of big ones, at the edge of the half sphere in the movie scene (see KnightEntrance)
    public void startRing(double x, double y, double radiusX, double radiusY, BattleView battleView) {
        final int RING_COUNT = 18;
        for (int i = 0; i < RING_COUNT; i++) {
            double angle = 2 * Math.PI * (i + random(0, 0.6)) / RING_COUNT;
            addSpike(x + Math.cos(angle) * radiusX, y + Math.sin(angle) * radiusY, random(0.6, 1), random(0, 0.12),
                    battleView);
            // The lower ones stand in front of the half sphere, the others behind it
            spikes.getLast().imageView.setViewOrder(BattleView.MOVIE - (Math.sin(angle) > 0 ? 0.02 : 0));
        }
    }

    private void addSpike(double x, double y, double scale, double wait, BattleView battleView) {
        Spike spike = new Spike();
        spike.shape = (int) (Math.random() * SHAPES);
        spike.x = x;
        spike.y = y;
        spike.time = -wait;
        spike.imageView = new ImageView(IMAGE);
        spike.imageView.setSmooth(false);
        spike.imageView.setVisible(false);
        spike.imageView.setLayoutX(Math.round(x - SIZE / 2));
        double lower = (1 - scale) * (FOOT - SIZE / 2); // so a small one stands on the floor too
        spike.imageView.setLayoutY(Math.round(y - FOOT + lower));
        spike.imageView.setScaleX(Math.random() < 0.5 ? scale : -scale);
        spike.imageView.setScaleY(scale);
        spike.imageView.setViewOrder(BattleView.getDepth(y)); // in front of everyone who stands further up
        spikes.add(spike);
        battleView.getChildren().add(spike.imageView);
    }

    public void update(double dt, BattleView battleView) {
        double lastTime = PICTURE_ENDS[PICTURE_ENDS.length - 1];
        for (Spike spike : spikes) {
            boolean comesOut = spike.time < 0 && spike.time + dt >= 0;
            spike.time += dt;
            if (comesOut && isNextToHero(spike, battleView))
                spike.time = lastTime;
            spike.imageView.setVisible(spike.time >= 0 && spike.time < lastTime);
            spike.imageView.setViewport(new Rectangle2D(getPicture(spike.time) * SIZE, spike.shape * SIZE, SIZE, SIZE));
            if (spike.time >= lastTime)
                battleView.getChildren().remove(spike.imageView);
        }
        spikes.removeIf(spike -> spike.time >= lastTime);
    }

    private boolean isNextToHero(Spike spike, BattleView battleView) {
        HeroEntity hero = battleView.getHeroEntity();
        return Math.hypot(hero.getCenterX() - spike.x, hero.getCenterY() - spike.y) < HERO_SPACE;
    }

    private int getPicture(double time) {
        int picture = 0;
        while (picture < PICTURE_ENDS.length - 1 && time >= PICTURE_ENDS[picture])
            picture++;
        return picture;
    }

    private double random(double min, double max) {
        return min + Math.random() * (max - min);
    }
}
