package com.dungeon.model;

import java.util.*;

public class Player {
    public String name = "Prisoner";
    public int hp = 20;
    public int baseAtk = 3;
    public int armor = 0;
    public final List<Item> inventory = new ArrayList<>();
    public Item weapon = null;
    public Item armorItem = null;
    public Room room;
    public Room previousRoom = null;
    
    public boolean corridorExitsUnlocked = false;
    public boolean cellDoorUnlocked = false;

    public int atk() { return baseAtk + (weapon != null ? weapon.power : 0); }
    public int def() { return armor + (armorItem != null ? armorItem.power : 0); }

    public Optional<Item> findInInventory(String token){
        String t = token.toLowerCase(Locale.ROOT);
        return inventory.stream().filter(i -> i.id.equals(t) || i.name.toLowerCase(Locale.ROOT).contains(t)).findFirst();
    }
}
