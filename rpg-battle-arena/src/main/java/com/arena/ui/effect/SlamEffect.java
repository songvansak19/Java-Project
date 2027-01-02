package com.arena.ui.effect;

import java.util.ArrayList;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

// Everything on the floor for the Warrior's ground slam.
// In the air: a circle shows the reach and fills up.
// On landing: a flash, two shockwaves, glowing cracks, rocks, dust and sparks.
public class SlamEffect {
    private final double CHARGE_TIME = 0.5; // seconds from the jump to the landing
    private final double PIXEL = 4; // the cracks and flying pieces are made of squares of this size
    private final double TOTAL_TIME = 1.4; // seconds until everything is gone

    private final Color GOLD = Color.web("#ffd15c");
    private final Color LAVA = Color.web("#ff7a1e");
    private final Color HOT = Color.web("#fff1b8");
    private final Color EMBER = Color.web("#b5311c");
    private final Color DARK = Color.web("#140b16");
    private final Color DUST = Color.web("#b9a08f");
    private final Color[] ROCK_COLORS = { Color.web("#8a6355"), Color.web("#b9a08f"), Color.web("#6d4a4f") };

    private final double radius;
    private boolean isCharging = false;
    private double time = TOTAL_TIME; // seconds since the jump, then since the landing

    // In the air
    private Circle reach = new Circle();
    private Circle charge = new Circle();

    // On landing
    private Circle flash = new Circle();
    private Circle bigWave = new Circle();
    private Circle smallWave = new Circle();
    private Canvas cracks = new Canvas();
    private Canvas lava = new Canvas(); // the glowing middle of the cracks
    private Group flyingPieces = new Group();
    private ArrayList<Piece> pieces = new ArrayList<>();

    private Group group = new Group(cracks, lava, reach, charge, flash, bigWave, smallWave, flyingPieces);

    // A rock, dust cloud or spark that flies from the middle to endX, endY
    private record Piece(Node node, double endX, double endY, double height, double flyTime, boolean isRock) {
    }

    public SlamEffect(double radius) {
        this.radius = radius;

        reach.setRadius(radius);
        reach.setFill(Color.web("#ffd15c", 0.12));
        reach.setStroke(GOLD);
        reach.setStrokeWidth(3);
        reach.getStrokeDashArray().addAll(18.0, 10.0); // a dashed line that turns
        charge.setFill(Color.web("#ff7a1e", 0.25));

        flash.setFill(HOT);
        bigWave.setFill(null);
        bigWave.setStroke(GOLD);
        smallWave.setFill(null);
        smallWave.setStroke(Color.WHITE);

        setUpCanvas(cracks);
        setUpCanvas(lava);
        group.setVisible(false);
    }

    // A square around the whole circle, with 0, 0 in the middle
    private void setUpCanvas(Canvas canvas) {
        double half = snap(radius) + 2 * PIXEL;
        canvas.setWidth(half * 2);
        canvas.setHeight(half * 2);
        canvas.setLayoutX(-half);
        canvas.setLayoutY(-half);
        canvas.getGraphicsContext2D().translate(half, half);
    }

    private void clear(Canvas canvas) {
        canvas.getGraphicsContext2D().clearRect(-canvas.getWidth() / 2, -canvas.getHeight() / 2, canvas.getWidth(),
                canvas.getHeight());
    }

    // The Warrior jumps
    public void showReach(double x, double y) {
        isCharging = true;
        time = 0;
        clear(cracks);
        clear(lava);
        flyingPieces.getChildren().clear();
        pieces.clear();

        group.setLayoutX(Math.round(x)); // whole numbers keep the squares sharp
        group.setLayoutY(Math.round(y));
        showCharging(true);
        group.setVisible(true);
        updateCharge();
    }

    // Show either the circles in the air or the ones on landing
    private void showCharging(boolean charging) {
        reach.setVisible(charging);
        charge.setVisible(charging);
        flash.setVisible(!charging);
        bigWave.setVisible(!charging);
        smallWave.setVisible(!charging);
    }

    // The slam was stopped in the air. Does nothing after the landing.
    public void cancel() {
        if (isCharging) {
            isCharging = false;
            time = TOTAL_TIME;
            group.setVisible(false);
        }
    }

    // The Warrior hits the ground
    public void start() {
        isCharging = false;
        time = 0;
        showCharging(false);

        final int CRACKS = 10;
        for (int i = 0; i < CRACKS; i++) {
            double angle = 2 * Math.PI * i / CRACKS + random(-0.15, 0.15);
            addCrack(angle, 12, radius * random(0.7, 1));
            // A short branch that starts in the middle of the crack
            addCrack(angle + random(0.25, 0.4), radius * 0.45, radius * random(0.65, 0.85));
        }
        addRocks(26);
        addDust(22);
        addSparks(24);
        updateLanding();
    }

    // A zigzag line of squares: wide and dark, with a thin glowing line on top
    private void addCrack(double angle, double start, double end) {
        GraphicsContext dark = cracks.getGraphicsContext2D();
        GraphicsContext glow = lava.getGraphicsContext2D();
        double pointAngle = angle;
        double nextAngle = angle;
        double nextTurn = start;

        for (double distance = start; distance < end; distance += PIXEL / 2) {
            if (distance >= nextTurn) { // choose a new direction every few squares
                nextAngle = angle + random(-0.16, 0.16);
                nextTurn += 4 * PIXEL;
            }
            pointAngle += (nextAngle - pointAngle) * 0.3;
            double x = snap(Math.cos(pointAngle) * distance);
            double y = snap(Math.sin(pointAngle) * distance);
            double way = distance / end; // from 0 to 1

            dark.setFill(DARK);
            if (way < 0.6) // the crack gets thinner at the end
                dark.fillRect(x - PIXEL, y - PIXEL, 3 * PIXEL, 3 * PIXEL);
            else
                dark.fillRect(x, y, way < 0.85 ? 2 * PIXEL : PIXEL, PIXEL);

            // The glow is hot in the middle and colder outside
            if (way < 0.85) {
                glow.setFill(way < 0.3 ? GOLD : way < 0.6 ? LAVA : EMBER);
                glow.fillRect(x, y, PIXEL, PIXEL);
            }
        }
    }

    private void addRocks(int count) {
        for (int i = 0; i < count; i++) {
            double size = PIXEL * (i % 3 + 1); // 1, 2 or 3 squares big
            Group rock = new Group(new Rectangle(size, size, ROCK_COLORS[i % ROCK_COLORS.length]));
            Rectangle lowerEdge = new Rectangle(0, size, size, PIXEL);
            lowerEdge.setFill(DARK);
            rock.getChildren().add(lowerEdge);
            addPiece(rock, i * 7, count, random(0.45, 1.1), random(30, 70), 0.6, true);
        }
    }

    // A cloud is a square without its corners
    private void addDust(int count) {
        for (int i = 0; i < count; i++) {
            double size = PIXEL * (i % 3 + 3);
            Group dust = new Group(new Rectangle(PIXEL, 0, size - 2 * PIXEL, size),
                    new Rectangle(0, PIXEL, size, size - 2 * PIXEL));
            for (Node part : dust.getChildren()) {
                ((Rectangle) part).setFill(DUST);
            }
            addPiece(dust, i, count, random(0.8, 1.1), 0, random(0.7, 1), false);
        }
    }

    private void addSparks(int count) {
        for (int i = 0; i < count; i++) {
            addPiece(new Rectangle(PIXEL, PIXEL, i % 2 == 0 ? GOLD : LAVA), i, count, random(0.2, 0.9), random(60, 120),
                    random(0.5, 0.9), false);
        }
    }

    // way: how far it flies, 1 is the edge of the circle
    private void addPiece(Node node, int number, int count, double way, double height, double flyTime,
            boolean isRock) {
        double angle = 2 * Math.PI * number / count + random(-0.1, 0.1);
        pieces.add(new Piece(node, Math.cos(angle) * radius * way, Math.sin(angle) * radius * way, height, flyTime,
                isRock));
        flyingPieces.getChildren().add(node);
    }

    public void update(double dt) {
        if (!group.isVisible())
            return;

        time += dt;
        if (isCharging) {
            updateCharge();
        } else if (time < TOTAL_TIME) {
            updateLanding();
        } else {
            group.setVisible(false);
        }
    }

    // The inner circle grows until the Warrior lands
    private void updateCharge() {
        double progress = getProgress(0, CHARGE_TIME);
        charge.setRadius(radius * progress);
        reach.setStrokeDashOffset(time * 120);
        reach.setOpacity(0.4 + 0.6 * progress);
    }

    private void updateLanding() {
        double flashProgress = getProgress(0, 0.18);
        flash.setRadius(radius * (0.3 + 0.4 * flashProgress));
        flash.setOpacity(0.9 * (1 - flashProgress));

        updateWave(bigWave, getProgress(0, 0.4), 16);
        updateWave(smallWave, getProgress(0.1, 0.5), 7);

        // The lava cools down first, then the cracks fade
        lava.setOpacity(fadeInSteps(getProgress(0.25, 1.1)));
        cracks.setOpacity(fadeInSteps(getProgress(0.7, TOTAL_TIME)));

        for (Piece piece : pieces) {
            updatePiece(piece);
        }
    }

    // Starts fast and wide, then gets slower, thinner and weaker
    private void updateWave(Circle wave, double progress, double width) {
        wave.setRadius(radius * slowDown(progress));
        wave.setStrokeWidth(1 + width * (1 - progress));
        wave.setOpacity(progress == 0 ? 0 : 1 - progress);
    }

    private void updatePiece(Piece piece) {
        double fly = getProgress(0, piece.flyTime());
        double way = slowDown(fly);
        double jump = Math.sin(fly * Math.PI) * piece.height(); // up and down again
        Node node = piece.node();
        node.setTranslateX(snap(piece.endX() * way));
        node.setTranslateY(snap(piece.endY() * way - jump));
        // Dust and sparks fade while they fly, rocks stay on the floor for a moment
        node.setOpacity(fadeInSteps(piece.isRock() ? getProgress(0.8, TOTAL_TIME) : fly));
    }

    // Move a number to the pixel grid
    private double snap(double value) {
        return Math.round(value / PIXEL) * PIXEL;
    }

    // Opacity 1, 0.75, 0.5, 0.25 and 0 instead of a smooth fade, like in old games
    private double fadeInSteps(double progress) {
        return 1 - Math.floor(progress * 4) / 4;
    }

    // Goes from 0 to 1 between the two times
    private double getProgress(double start, double end) {
        return Math.max(0, Math.min((time - start) / (end - start), 1));
    }

    // Changes an even movement to one that starts fast and slows down
    private double slowDown(double progress) {
        return 1 - (1 - progress) * (1 - progress);
    }

    private double random(double min, double max) {
        return min + Math.random() * (max - min);
    }

    public Group getGroup() {
        return group;
    }
}
