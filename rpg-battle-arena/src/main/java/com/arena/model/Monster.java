package com.arena.model;

public class Monster extends Character {
    private int rewardGold;

    public Monster(
        String name,
        int maxHp,
        int attack,
        int rewardGold
    ) {
        super(name, maxHp, attack);
        this.rewardGold = rewardGold;
    }

    public int getRewardGold() {
        return rewardGold;
    }

    @Override
    public int specialAttack(Character target) {
        target.takeDamage((int) (attack * 1.3));
        return (int) (attack * 1.3);
    }
}
