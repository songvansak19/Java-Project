package com.arena.service;

import com.arena.model.Monster;
import com.arena.model.Warrior;
import com.arena.model.Character;
import com.arena.model.Mage;

public class BattleService {
    public Monster createMonster(int difficulty) {
        return new Monster(null, 0, 0, 0);
    }

    public int playerAttack(Character hero, Monster monster) {
        hero.attack(monster);
        return 0;
    }

    public int playerSpecialSkill(Character hero, Monster monster) {
        hero.specialAttack(monster);
        return 0;
    }

    public int monsterTurn(Monster monster, Character hero) {
        if (Math.random() >= 0.3) {
            monster.attack(hero);
        } else {
            monster.specialAttack(hero);
        }
        return 0;
    }

    public void applyVictoryRewards(Character hero, Monster monster) {
        hero.restoreHp();
        if (hero instanceof Warrior warrior) {
            warrior.addGold(monster.getRewardGold());
            warrior.addWin();
        } else if (hero instanceof Mage mage) {
            mage.addGold(monster.getRewardGold());
            mage.addWin();
        }
    }
}
