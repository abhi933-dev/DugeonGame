package com.dungeon.world;

import com.dungeon.model.*;
import java.util.*;

public class World {
    public final Map<String, Room> rooms = new HashMap<>();
    public final Map<String, Item> items = new HashMap<>();
    public final Map<String, Enemy> enemies = new HashMap<>();

    public World(){
        // Items
        Item wire = item(new Item("wire", "Bent Wire", "Could pick a simple lock.", Item.ItemType.MISC, 0));
        Item keys = item(new Item("keys", "Guard's Keys", "A ring of rusty keys.", Item.ItemType.KEY, 0));
        Item bread = item(new Item("bread", "Stale Bread", "Restores a little health.", Item.ItemType.CONSUMABLE, 5));
        Item dagger = item(new Item("dagger", "Rusty Dagger", "Better than nothing.", Item.ItemType.WEAPON, 2));
        Item vest = item(new Item("vest", "Padded Vest", "Offers minimal protection.", Item.ItemType.ARMOR, 1));

        // Rooms
        Room cell = room(new Room("cell", "Cold Stone Cell",
            "Moonlight leaks through a slit window. A rusted door bars the way."));
        Room corridor = room(new Room("corridor", "Outer Corridor",
            "Torchlit passage with three ways: salt air, clink of armor, deep draft."));
        Room sea1 = room(new Room("sea1", "Salt and Shadow",
            "The corridor slopes up; you hear gulls."));
        Room city1 = room(new Room("city1", "Muted Clamor",
            "Lanterns sway near a postern to the city."));
        Room deep1 = room(new Room("deep1", "Steps into the Dark",
            "The air turns damp. Rough steps lead down."));
        Room shore = room(new Room("shore", "Spray and Moonlight",
            "Waves crash below a narrow stair. A skiff bobs in darkness."));
        Room streets = room(new Room("streets", "Streets at Last",
            "You melt into the waking city."));
        Room marsh = room(new Room("marsh", "The Deep Path",
            "You emerge at dawn in a marsh beyond the walls."));

        // Connections (n/e/s/w/u/d aliases allowed by engine)
        cell.connect("e", corridor);
        corridor.connect("w", cell);
        corridor.connect("n", sea1);
        corridor.connect("e", city1);
        corridor.connect("d", deep1);
        sea1.connect("n", shore);
        city1.connect("e", streets);
        deep1.connect("d", marsh);

        // Populate
        cell.items.add(wire);
        cell.items.add(bread);
        corridor.items.add(dagger);
        corridor.items.add(vest);
        enemies.put("guard", new Enemy("guard", "Drowsy Guard", 10, 3));
        corridor.enemies.add(enemies.get("guard"));
    }

    private Room room(Room r){ rooms.put(r.id, r); return r; }
    private Item item(Item i){ items.put(i.id, i); return i; }
}
