package com.arena.service;

import com.arena.model.Monster;
import com.arena.model.Warrior;
import com.arena.model.Character;
import com.arena.model.Mage;

public class BattleService {
    public Monster createMonster(int difficulty) {
        switch (difficulty) {
            case 1 -> {
                return new Monster("Skeleton", 50, 5, 25);
            }
            case 2 -> {
                return new Monster("Orc", 120, 10, 60);
            }
            case 3 -> {
                return new Monster("Dragon", 2500, 15, 250);
            }
            case 4 -> {
                return new Monster("Vampire", 400, 15, 150);
            }
            case 5 -> {
                return new Monster("Frostfire Knight", 5000, 20, 200);
            }
            default -> {
                return new Monster("Skeleton", 50, 5, 25);
            }
        }
    }

    public int playerAttack(Character hero, Monster monster) {
        return hero.attack(monster);
    }

    public int playerSpecialSkill(Character hero, Monster monster) {
        return hero.specialAttack(monster);
    }

    public int monsterAttack(Monster monster, Character hero) {
        if (Math.random() >= 0.3) {
            return monster.attack(hero);
        }
        return monster.specialAttack(hero);
    }

    public void victoryRewards(Character hero, Monster monster) {
        hero.heal();
        if (hero instanceof Warrior warrior) {
            warrior.addGold(monster.getRewardGold());
            warrior.addWin();
        } else if (hero instanceof Mage mage) {
            mage.addGold(monster.getRewardGold());
            mage.addWin();
        }
    }
}
