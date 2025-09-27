package com.dungeon.model;

public class Item {
    public enum ItemType { CONSUMABLE, WEAPON, ARMOR, KEY, MISC }
    public final String id;
    public final String name;
    public final String description;
    public final ItemType type;
    public final int power; // heal amount or atk/def bonus

    public Item(String id, String name, String description, ItemType type, int power) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.type = type;
        this.power = power;
    }

    @Override public String toString() { return name; }
}
