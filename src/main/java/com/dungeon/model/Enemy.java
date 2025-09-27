package com.dungeon.model;

public class Enemy {
    public final String id;
    public final String name;
    public int hp;
    public int atk;

    public Enemy(String id, String name, int hp, int atk) {
        this.id = id; this.name = name; this.hp = hp; this.atk = atk;
    }
    public boolean isAlive(){ return hp > 0; }

    @Override public String toString(){ return name + " (HP " + hp + ")"; }
}
