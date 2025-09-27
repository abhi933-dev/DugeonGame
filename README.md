# MUD Dungeon (Java, Maven)

Free‑text command dungeon game inspired by classic MUDs.

## Build & Run
```bash
cd mud-dungeon
mvn -q package
java -jar target/mud-dungeon-0.1.0.jar
```

## Commands (aliases in [])
help • look[l] • exits • north/east/south/west/up/down [n/e/s/w/u/d] • stats • inventory[inv]
get/take/pick <item> • drop/put <item> • use <item> • wield <weapon> • wear <armor> • remove <item>
kill/attack <target> • flee • say <message> • save • load • quit

Add rooms/items in `world/World.java`.
