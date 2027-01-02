package com.arena.ui.monster;

import java.util.ArrayList;

import com.arena.model.Monster;
import com.arena.service.BattleService;
import com.arena.ui.BattleView;
import com.arena.ui.dragon.DragonEntity;
import com.arena.ui.knight.KnightEntity;

// Decides when and where new monsters appear
public class MonsterSpawner {
    // Monster types in BattleService.createMonster()
    private final int SKELETON = 1;
    private final int ORC = 2;
    private final int DRAGON = 3;
    private final int VAMPIRE = 4;
    private final int KNIGHT = 5;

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
    private final int[] BOSSES = { VAMPIRE, DRAGON, KNIGHT }; // in this order, and then from the beginning again
    private int nextBoss = 0; // its place in this list

    private int onlyBoss = 0; // used by DragonTest and KnightTest: no other monsters, only this boss

    public MonsterSpawner(BattleView battleView, ArrayList<MonsterEntity> monsters) {
        this.battleView = battleView;
        this.monsters = monsters;
        // Load the pictures of the big bosses now, so the game doesn't stop for a moment when they appear
        new DragonEntity(battleService.createMonster(DRAGON), 0, 0);
        new KnightEntity(battleService.createMonster(KNIGHT), 0, 0);
    }

    // For DragonTest: no other monsters, and a new Dragon comes when the last one dies
    public void setOnlyDragon() {
        onlyBoss = DRAGON;
    }

    // The same for KnightTest. A new Knight comes when the body of the last one is gone.
    public void setOnlyKnight() {
        onlyBoss = KNIGHT;
    }

    public void update(double dt) {
        if (onlyBoss != 0) {
            // A new Knight waits until the last one has disappeared, because his movie scene stops everything else
            boolean mustWait = onlyBoss == KNIGHT && !monsters.isEmpty();
            if (boss == null && !mustWait)
                boss = spawn(onlyBoss);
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
            boss = spawn(BOSSES[nextBoss]);
            nextBoss = (nextBoss + 1) % BOSSES.length;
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
        // Free space for the body. The Knight needs the most, because of the half sphere in his movie scene.
        double width = type == KNIGHT ? 200 : type == DRAGON ? 90 : 44;
        double height = type == KNIGHT ? 100 : type == DRAGON ? 60 : 56;
        double x, y;
        int tries = 0;
        do { // pick again if the place is bad, but stop being picky after 50 tries
            x = Math.random() * (battleView.getMapWidth() - 200);
            y = Math.random() * (battleView.getMapHeight() - 200);
            tries++;
        } while (battleView.hitsWall(x, y, width, height) || (tries < 50 && isTooClose(x, y)));

        Monster data = battleService.createMonster(type);
        MonsterEntity monster;
        if (type == DRAGON)
            monster = new DragonEntity(data, x, y);
        else if (type == KNIGHT)
            monster = new KnightEntity(data, x, y);
        else
            monster = new MonsterEntity(data, x, y, 1, 1);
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
