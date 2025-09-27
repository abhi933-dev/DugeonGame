package com.dungeon.model;

import java.util.*;

public class Room {
    public final String id;
    public final String name;
    public final String description;
    public final Map<String, Room> exits = new HashMap<>(); // n,e,s,w,u,d
    public final List<Item> items = new ArrayList<>();
    public final List<Enemy> enemies = new ArrayList<>();

    public Room(String id, String name, String description){
        this.id = id; this.name = name; this.description = description;
    }

    public void connect(String dir, Room target){
        exits.put(dir, target);
    }
}
