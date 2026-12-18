package com.arena.model;

public class Warrior extends Character {
    private String ownerUsername;
    private int gold = 50;
    private int wins = 0;
    private String equippedItemName = "None";

    public Warrior(
        String name,
        int maxHp,
        int attack
    ) {
        super(name, 150, 20);
    }

    public Warrior(
        String name,
        int maxHp, 
        int attack,
        String ownerUsername,
        int gold,
        int wins, 
        String equippedItemName
    ) {
        super(name, maxHp, attack);
        this.ownerUsername = ownerUsername;
        this.gold = gold;
        this.wins = wins;
        this.equippedItemName = equippedItemName;
    }

    @Override
    public int specialAttack(Character target) {
        return (int) (attack * 1.5);
    }

    public String toCsvLine() {
        return null;
    }

    public void addGold(int rewardGold) {
        this.gold += rewardGold;
    }

    public void addWin() {
        this.wins += 1;
    }
}
