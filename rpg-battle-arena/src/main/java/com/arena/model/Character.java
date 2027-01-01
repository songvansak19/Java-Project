package com.arena.model;

public abstract class Character {

    // Attributes
    protected String name;
    protected int hp;
    protected int maxHp;
    protected int attack;

    public Character(
        String name,
        int maxHp,
        int attack
    ) {
        this.name = name;
        this.hp = maxHp;
        this.maxHp = maxHp;
        this.attack = attack;
    }

    // Behaviors
    public int attack(Character target) {
        target.takeDamage(this.attack);
        return this.attack;
    }

    public void takeDamage(int amount) {
        hp -= amount;
        if (hp < 0) hp = 0;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public void heal() {
        heal(10);
    }

    // Never more than full health
    public void heal(int amount) {
        hp = Math.min(hp + amount, maxHp);
    }

    public void restoreHp() {
        hp = maxHp;
    }

    public abstract int specialAttack(Character target);
    
    // Getter and Setter
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getAttack() {
        return attack;
    }

    public void setAttack(int attack) {
        this.attack = attack;
    }
}
