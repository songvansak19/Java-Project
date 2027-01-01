package com.arena.ui;

import java.util.ArrayList;

import com.arena.model.Monster;
import com.arena.service.BattleService;

// Decides when and where new monsters appear
public class MonsterSpawner {
    // Monster types in BattleService.createMonster()
    private final int SKELETON = 1;
    private final int ORC = 2;
    private final int VAMPIRE = 4;

    // Seconds between two monsters of the same type
    private final double SKELETON_DELAY = 5;
    private final double ORC_DELAY = 8;
    private final int KILLS_FOR_VAMPIRE = 10;

    // Distance in pixels from a new monster to the others
    private final double MAX_WIDTH = 40; // size of the biggest monster, the Vampire
    private final double MAX_HEIGHT = 52;
    private final double HERO_DISTANCE = 250;
    private final double MONSTER_DISTANCE = 80;

    private final BattleView battleView;
    private final ArrayList<MonsterEntity> monsters;
    private final BattleService battleService = new BattleService();

    private double skeletonTimer = 0; // the first Skeleton appears at once
    private double orcTimer = ORC_DELAY;
    private int kills = 0;
    private MonsterEntity vampire; // null when there is no Vampire

    public MonsterSpawner(BattleView battleView, ArrayList<MonsterEntity> monsters) {
        this.battleView = battleView;
        this.monsters = monsters;
    }

    public void update(double dt) {
        skeletonTimer -= dt;
        if (skeletonTimer <= 0) {
            skeletonTimer = SKELETON_DELAY;
            spawn(SKELETON);
        }

        orcTimer -= dt;
        if (orcTimer <= 0) {
            orcTimer = ORC_DELAY;
            spawn(ORC);
        }

        if (vampire == null && kills >= KILLS_FOR_VAMPIRE) {
            vampire = spawn(VAMPIRE);
        }
    }

    // Called once for each monster that dies
    public void addKill(MonsterEntity monster) {
        if (monster == vampire) {
            vampire = null;
            kills = 0; // start counting for the next Vampire
        } else if (vampire == null) {
            kills++;
        }
    }

    private MonsterEntity spawn(int type) {
        double x, y;
        int tries = 0;
        do { // pick again if the place is bad, but stop being picky after 50 tries
            x = Math.random() * (battleView.getMapWidth() - 200);
            y = Math.random() * (battleView.getMapHeight() - 200);
            tries++;
        } while (battleView.hitsWall(x, y, MAX_WIDTH, MAX_HEIGHT) || (tries < 50 && isTooClose(x, y)));

        Monster data = battleService.createMonster(type);
        MonsterEntity monster = new MonsterEntity(data, x, y, 1, 1);
        monsters.add(monster);
        monster.addToPane(battleView);
        return monster;
    }

    private boolean isTooClose(double x, double y) {
        double heroX = battleView.getImageView().getLayoutX();
        double heroY = battleView.getImageView().getLayoutY();
        if (Math.hypot(heroX - x, heroY - y) < HERO_DISTANCE)
            return true;

        for (MonsterEntity monster : monsters) {
            if (monster.isAlive() && Math.hypot(monster.getX() - x, monster.getY() - y) < MONSTER_DISTANCE)
                return true;
        }
        return false;
    }
}
