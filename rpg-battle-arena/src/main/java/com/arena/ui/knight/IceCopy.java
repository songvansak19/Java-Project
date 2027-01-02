package com.arena.ui.knight;

import java.util.ArrayList;

import com.arena.ui.BattleView;
import com.arena.ui.hero.FireBall;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;

// A crystal copy of the Frostfire Knight. It stays at his old place when he dodges (see KnightDodge).
// When the hero's attack hits it, light runs through all its edges, and then it bursts:
// each facet of the crystal flies away as a shard. All of this is only for the looks.
public class IceCopy {
    private final double HIT_TIME = 0.17; // seconds until the sword or the slam hits it
    private final double LONGEST = 0.5; // a fireball hits it when it arrives, or it breaks by itself
    private final double CRACK_TIME = 0.06; // so long the edges shine before it bursts

    // A band of light runs over it once, from the left to the right
    private final double SHINE_START = 0.07; // seconds
    private final double SHINE_SPEED = 2600; // pixels per second
    private final double SHINE_STEP = 22; // pixels: it moves in steps of this size
    private final double SHINE_END = 420;

    private final ImageView imageView = new ImageView();
    private IceCrystal crystal;
    private double pictureX, pictureY; // the corner of the knight's picture on the map
    private boolean isMirrored;
    private double shine; // where the band of light is now

    private Rectangle body; // here a fireball hits it
    private FireBall fireBall; // null: no fireball flies to it
    private double time = 0;
    private double hitTime; // it cracks at this time
    private double hitAngle; // from the hero to the copy, in radians
    private boolean isStanding = false;
    private boolean isCracking = false;
    private final ArrayList<IceShard> shards = new ArrayList<>();
    private final IceSpikes spikes = new IceSpikes(); // around its feet

    // Called just before the knight disappears: it looks like him in this moment
    public void start(KnightEntity knight, FireBall fireBall, BattleView battleView) {
        if (isStanding)
            burst(battleView); // the last one
        ImageView original = knight.getImageView();
        pictureX = original.getLayoutX() + original.getTranslateX();
        pictureY = original.getLayoutY() + original.getTranslateY();
        isMirrored = original.getScaleX() < 0;
        crystal = new IceCrystal(knight.getPixels());
        shine = -SHINE_STEP;
        show(imageView, crystal.drawAll(shine, false), crystal.getBox());
        imageView.setViewOrder(original.getViewOrder());
        battleView.getChildren().add(imageView);
        spikes.startSmall(knight.getCenterX(), knight.getCenterY() + 30, battleView);

        Rectangle hitbox = knight.getHitbox();
        body = new Rectangle(hitbox.getX(), hitbox.getY(), hitbox.getWidth(), hitbox.getHeight());
        body.setLayoutX(hitbox.getLayoutX());
        body.setLayoutY(hitbox.getLayoutY());
        this.fireBall = fireBall;
        hitTime = battleView.getHeroEntity().isAboutToHit(knight) ? HIT_TIME : LONGEST;
        hitAngle = Math.toRadians(knight.getHeroAngle(battleView) + 180);
        time = 0;
        isStanding = true;
        isCracking = false;
    }

    // Show a part of the crystal exactly where this part of the knight was
    private void show(ImageView view, Image image, IceCrystal.Box box) {
        view.setImage(image);
        view.setSmooth(false);
        view.setFitWidth(box.getWidth());
        view.setFitHeight(box.getHeight());
        view.setScaleX(isMirrored ? -1 : 1);
        view.setLayoutX(pictureX + box.getLeft(isMirrored));
        view.setLayoutY(pictureY + box.getTop());
    }

    // Called every frame, also when the knight attacks or dies, so nothing stays on the map
    public void update(double dt, BattleView battleView) {
        spikes.update(dt, battleView);
        for (IceShard shard : shards)
            shard.update(dt, battleView);
        shards.removeIf(shard -> shard.isGone());
        if (!isStanding)
            return;

        time += dt;
        if (time < hitTime && fireBall != null && fireBall.isAlive() && fireBall.willHit(body, 0)) {
            fireBall.explode();
            hitTime = time;
        }
        if (time >= hitTime + CRACK_TIME)
            burst(battleView);
        else if (time >= hitTime)
            crack();
        else
            moveShine();
    }

    private void moveShine() {
        double newShine = (time - SHINE_START) * SHINE_SPEED;
        if (newShine < shine + SHINE_STEP || shine > SHINE_END)
            return;
        shine = newShine;
        imageView.setImage(crystal.drawAll(shine, false));
    }

    private void crack() {
        if (!isCracking)
            imageView.setImage(crystal.drawAll(-SHINE_STEP, true));
        isCracking = true;
    }

    // Each facet becomes a shard
    private void burst(BattleView battleView) {
        isStanding = false;
        battleView.getChildren().remove(imageView);
        double floorY = body.getLayoutY() + 130;
        for (int facet = 0; facet < crystal.getFacetCount(); facet++) {
            ImageView view = new ImageView();
            show(view, crystal.drawFacet(facet), crystal.getFacetBox(facet));
            view.setViewOrder(imageView.getViewOrder());
            shards.add(new IceShard(view, floorY, hitAngle, battleView));
        }
        battleView.getFireParticles().addIceSparks(body.getLayoutX() + 100, body.getLayoutY() + 90, hitAngle);
    }
}
