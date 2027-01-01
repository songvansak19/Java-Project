package com.arena.ui;

import java.util.ArrayList;

import com.arena.model.Monster;
import com.arena.service.BattleService;

// Decides when and where new monsters appear
public class MonsterSpawner {
    // Monster types in BattleService.createMonster()
    private final int SKELETON = 1;
    private final int ORC = 2;
    private final int DRAGON = 3;
    private final int VAMPIRE = 4;

    // Seconds between two monsters of the same type
    private final double SKELETON_DELAY = 5;
    private final double ORC_DELAY = 8;
    private final int KILLS_FOR_BOSS = 10;

    // Distance in pixels from a new monster to the others
    private final double HERO_DISTANCE = 250;
    private final double MONSTER_DISTANCE = 80;

    private final BattleView battleView;
    private final ArrayList<MonsterEntity> monsters;
    private final BattleService battleService = new BattleService();

    private double skeletonTimer = 0; // the first Skeleton appears at once
    private double orcTimer = ORC_DELAY;
    private int kills = 0;
    private MonsterEntity boss; // null when there is no boss
    private int nextBoss = VAMPIRE; // the Vampire and the Dragon take turns

    private boolean isOnlyDragon = false; // used by DragonTest

    public MonsterSpawner(BattleView battleView, ArrayList<MonsterEntity> monsters) {
        this.battleView = battleView;
        this.monsters = monsters;
        // Load the Dragon's pictures now, so the game doesn't stop for a moment when it appears
        new DragonEntity(battleService.createMonster(DRAGON), 0, 0);
    }

    // For DragonTest: no other monsters, and a new Dragon comes when the last one dies
    public void setOnlyDragon() {
        isOnlyDragon = true;
    }

    public void update(double dt) {
        if (isOnlyDragon) {
            if (boss == null)
                boss = spawn(DRAGON);
            return;
        }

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

        if (boss == null && kills >= KILLS_FOR_BOSS) {
            boss = spawn(nextBoss);
            nextBoss = nextBoss == VAMPIRE ? DRAGON : VAMPIRE;
        }
    }

    // Called once for each monster that dies
    public void addKill(MonsterEntity monster) {
        if (monster == boss) {
            boss = null;
            kills = 0; // start counting for the next boss
        } else if (boss == null) {
            kills++;
        }
    }

    public MonsterEntity getBoss() {
        return boss;
    }

    private MonsterEntity spawn(int type) {
        // Free space for the body: the Dragon needs more, the others fit in the size of the Vampire
        double width = type == DRAGON ? 90 : 40;
        double height = type == DRAGON ? 60 : 52;
        double x, y;
        int tries = 0;
        do { // pick again if the place is bad, but stop being picky after 50 tries
            x = Math.random() * (battleView.getMapWidth() - 200);
            y = Math.random() * (battleView.getMapHeight() - 200);
            tries++;
        } while (battleView.hitsWall(x, y, width, height) || (tries < 50 && isTooClose(x, y)));

        Monster data = battleService.createMonster(type);
        MonsterEntity monster = type == DRAGON ? new DragonEntity(data, x, y) : new MonsterEntity(data, x, y, 1, 1);
        monsters.add(monster);
        monster.addToPane(battleView);
        return monster;
    }

    private boolean isTooClose(double x, double y) {
        double heroX = battleView.getHeroEntity().getX();
        double heroY = battleView.getHeroEntity().getY();
        if (Math.hypot(heroX - x, heroY - y) < HERO_DISTANCE)
            return true;

        for (MonsterEntity monster : monsters) {
            if (monster.isAlive() && Math.hypot(monster.getX() - x, monster.getY() - y) < MONSTER_DISTANCE)
                return true;
        }
        return false;
    }
}
