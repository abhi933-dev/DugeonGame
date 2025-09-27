package com.dungeon.engine;

import com.dungeon.model.*;
import com.dungeon.world.World;
import com.dungeon.util.Text;

import java.util.*;
import java.util.function.Consumer;

public class CommandRouter {
    private final Scanner in = new Scanner(System.in);
    private final World world;
    private final Player player;
    private SavedGame saved = null;

    public CommandRouter(World world, Player player){
        this.world = world; this.player = player;
    }

    public void loop(){
        println("=");
        System.out.println("Type 'help' for commands.");
        while (player.hp > 0) {
            describeRoom();
            System.out.print("\n> ");
            String line = in.nextLine();
            String norm = Text.normalize(line);
            if (norm.isEmpty()) continue;
            if (dispatch(norm)) continue;
            System.out.println("I don't understand. Type 'help'.");
        }
        System.out.println("\nYou collapse. Broken in chains. THE END.");
    }

    private boolean dispatch(String norm){
        String[] parts = norm.split(" ", 2);
        String cmd = parts[0];
        String arg = parts.length > 1 ? parts[1] : "";

        switch (cmd){
            case "help": help(); return true;
            case "look": case "l": look(); return true;
            case "exits": exits(); return true;
            case "inventory": case "inv": inventory(); return true;
            case "stats": stats(); return true;
            case "say": say(arg); return true;
            case "get": case "take": case "pick": get(arg); return true;
            case "drop": case "put": drop(arg); return true;
            case "use": use(arg); return true;
            case "wield": wield(arg); return true;
            case "wear": wear(arg); return true;
            case "remove": remove(arg); return true;
            case "kill": case "attack": attack(arg); return true;
            case "flee": flee(); return true;
            case "save": save(); return true;
            case "load": load(); return true;
            case "quit": System.exit(0);
        }

        // movement aliases
        if (Arrays.asList("north","n","east","e","south","s","west","w","up","u","down","d").contains(cmd)){
            String dir = dirAlias(cmd);
            move(dir);
            return true;
        }
        return false;
    }

    private void help(){
        println("-");
        System.out.println("help | look[l] | exits | n/e/s/w/u/d | stats | inventory[inv]");
        System.out.println("get/take/pick <item> | drop/put <item> | use <item>");
        System.out.println("wield <weapon> | wear <armor> | remove <item>");
        System.out.println("kill/attack <target> | flee | say <msg> | save | load | quit");
    }

    private void look(){
        println("-");
        System.out.println(player.room.name + ": " + player.room.description);
        if (!player.room.items.isEmpty()){
            System.out.println("You see: " + join(player.room.items, Item::toString));
        }
        if (!player.room.enemies.isEmpty()){
            System.out.println("Threats: " + join(player.room.enemies, Enemy::toString));
        }
        exits();
    }

    private void exits(){
        if (player.room.exits.isEmpty()) { System.out.println("No exits."); return; }

        Map<String,String> names = Map.of("n","north","e","east","s","south","w","west","u","up","d","down");
        List<String> labels = new ArrayList<>();
        for (String k: player.room.exits.keySet()){
            String label = names.getOrDefault(k, k);

            // Show lock state for the cell's east exit until wire is used
            if (player.room.id.equals("cell") && k.equals("e") && !player.cellDoorUnlocked) {
                label += " (locked)";
            }

            // Show lock state for corridor exits (n/e/d) until keys are used
            if (player.room.id.equals("corridor")
                    && (k.equals("n") || k.equals("e") || k.equals("d"))
                    && !player.corridorExitsUnlocked) {
                label += " (locked)";
            }

            labels.add(label);
        }
        System.out.println("Exits: " + String.join(", ", labels));
    }

    private void inventory(){
        if (player.inventory.isEmpty()) System.out.println("Inventory: (empty)");
        else System.out.println("Inventory: " + join(player.inventory, Item::toString));
        if (player.weapon != null) System.out.println("Wielding: " + player.weapon.name);
        if (player.armorItem != null) System.out.println("Wearing: " + player.armorItem.name);
    }

    private void stats(){
        System.out.println("HP: " + player.hp + "  ATK: " + player.atk() + "  DEF: " + player.def());
    }

    private void say(String msg){
        if (msg.isBlank()) System.out.println("Say what?");
        else System.out.println("You say: \"" + msg + "\"");
    }

    private void get(String token){
        if (token.isBlank()){ System.out.println("Get what?"); return; }
        Optional<Item> item = player.room.items.stream().filter(i -> i.id.equals(token) || i.name.toLowerCase().contains(token)).findFirst();
        if (item.isPresent()){
            player.room.items.remove(item.get());
            player.inventory.add(item.get());
            System.out.println("Taken: " + item.get().name);
        } else System.out.println("No such item here.");
    }

    private void drop(String token){
        if (token.isBlank()){ System.out.println("Drop what?"); return; }
        Optional<Item> it = player.findInInventory(token);
        if (it.isPresent()){
            player.inventory.remove(it.get());
            player.room.items.add(it.get());
            System.out.println("Dropped: " + it.get().name);
        } else System.out.println("You don't have that.");
    }

    private void use(String token){
        if (token.isBlank()){ System.out.println("Use what?"); return; }

        Optional<Item> it = player.findInInventory(token);
        if (it.isEmpty()){ System.out.println("You don't have that."); return; }
        Item item = it.get();

        // Use Bent Wire in the cell to unlock the cell door
        if (item.id.equals("wire") || item.name.toLowerCase().contains("wire")) {
            if (!player.room.id.equals("cell")) {
                System.out.println("You toy with the bent wire, but there's no lock here that yields.");
                return;
            }
            if (player.cellDoorUnlocked) {
                System.out.println("The cell door is already unlocked.");
                return;
            }
            player.cellDoorUnlocked = true;
            System.out.println("You pick the lock with the Bent Wire. The cell door clicks open.");
            return;
        }

        // Use Guard's Keys in the corridor to unlock corridor exits (n/e/d)
        if (item.id.equals("keys") || item.name.toLowerCase().contains("key")) {
            if (!player.room.id.equals("corridor")) {
                System.out.println("You jingle the keys, but there's nothing here that yields.");
                return;
            }
            if (player.corridorExitsUnlocked) {
                System.out.println("The corridor doors are already unlocked.");
                return;
            }
            player.corridorExitsUnlocked = true;
            System.out.println("You try several teeth; shackles and bars release. The corridor routes open.");
            return;
        }

        // Default item behavior
        switch (item.type){
            case CONSUMABLE:
                player.hp = Math.min(30, player.hp + item.power);
                player.inventory.remove(item);
                System.out.println("You use " + item.name + " and feel better. (+" + item.power + " HP)");
                break;
            default:
                System.out.println("Nothing happens.");
        }
    }

    private void wield(String token){
        Optional<Item> it = player.findInInventory(token);
        if (it.isEmpty()){ System.out.println("Weapon not found."); return; }
        if (it.get().type != Item.ItemType.WEAPON){ System.out.println("That's not a weapon."); return; }
        player.weapon = it.get();
        System.out.println("You wield " + player.weapon.name + ".");
    }

    private void wear(String token){
        Optional<Item> it = player.findInInventory(token);
        if (it.isEmpty()){ System.out.println("Armor not found."); return; }
        if (it.get().type != Item.ItemType.ARMOR){ System.out.println("That's not armor."); return; }
        player.armorItem = it.get();
        System.out.println("You wear " + player.armorItem.name + ".");
    }

    private void remove(String token){
        if (player.weapon != null && player.weapon.name.toLowerCase().contains(token)){
            System.out.println("You put away " + player.weapon.name + ".");
            player.weapon = null; return;
        }
        if (player.armorItem != null && player.armorItem.name.toLowerCase().contains(token)){
            System.out.println("You remove " + player.armorItem.name + ".");
            player.armorItem = null; return;
        }
        System.out.println("Nothing to remove.");
    }

    private void attack(String token){
        if (player.room.enemies.isEmpty()){ System.out.println("No enemies here."); return; }
        Enemy target = null;
        if (!token.isBlank()){
            for (Enemy e : player.room.enemies){
                if (e.name.toLowerCase().contains(token) || e.id.equals(token)) { target = e; break; }
            }
        }
        if (target == null) target = player.room.enemies.get(0);

        // round of combat
        int dmgToEnemy = Math.max(1, player.atk() - 0);
        target.hp -= dmgToEnemy;
        System.out.println("You strike " + target.name + " for " + dmgToEnemy + ".");
        if (!target.isAlive()){
            System.out.println(target.name + " falls.");
            player.room.enemies.remove(target);
            // drop keys from guard on death
            if (target.id.equals("guard")){
                player.room.items.add(new Item("keys", "Guard's Keys", "Taken from the fallen guard.", Item.ItemType.KEY, 0));
                System.out.println("The guard drops a ring of keys.");
            }
            return;
        }

        int dmgToPlayer = Math.max(1, target.atk - player.def());
        player.hp -= dmgToPlayer;
        System.out.println(target.name + " hits you for " + dmgToPlayer + ". (HP " + player.hp + ")");
    }

    private void flee(){
        if (player.previousRoom != null){
            Room tmp = player.room;
            player.room = player.previousRoom;
            player.previousRoom = tmp;
            System.out.println("You flee back to " + player.room.name + ".");
        } else System.out.println("Nowhere to flee.");
    }

    private void move(String dir){
        // Cell: block east until Bent Wire has been used
        if (player.room.id.equals("cell") && "e".equals(dir)) {
            if (!player.cellDoorUnlocked) {
                System.out.println("The cell door is locked. Use the Bent Wire to pick it first (try: 'use wire').");
                return;
            }
        }

        // Corridor: block n/e/d until Guard's Keys have been used here
        if (player.room.id.equals("corridor")
                && (dir.equals("n") || dir.equals("e") || dir.equals("d"))
                && !player.corridorExitsUnlocked) {
            System.out.println("Bars and chains hold fast. Use the Guard's Keys here to open the routes (try: 'use keys').");
            return;
        }

        Room next = player.room.exits.get(dir);
        if (next == null){ System.out.println("You can't go that way."); return; }

        player.previousRoom = player.room;
        player.room = next;

        // win conditions for end rooms
        if (next.id.equals("shore")){ System.out.println("You take the skiff and escape along the coast. THE END."); System.exit(0); }
        if (next.id.equals("streets")){ System.out.println("You vanish into the waking city. THE END."); System.exit(0); }
        if (next.id.equals("marsh")){ System.out.println("You emerge in the marsh beyond the walls. THE END."); System.exit(0); }
    }

    private void describeRoom(){
        println("=");
        System.out.println(player.room.name + " - " + player.room.description);
        System.out.println("HP " + player.hp + " | ATK " + player.atk() + " | DEF " + player.def());
        if (!player.room.items.isEmpty()){
            System.out.println("On the ground: " + join(player.room.items, Item::toString));
        }
        if (!player.room.enemies.isEmpty()){
            System.out.println("Enemies: " + join(player.room.enemies, Enemy::toString));
        }
        exits();
    }

    private void save(){
        saved = SavedGame.capture(player);
        System.out.println("Game saved.");
    }

    private void load(){
        if (saved == null){ System.out.println("No save found."); return; }
        saved.restore(player);
        System.out.println("Game loaded.");
    }

    private String dirAlias(String cmd){
        switch (cmd){
            case "north": case "n": return "n";
            case "east": case "e": return "e";
            case "south": case "s": return "s";
            case "west": case "w": return "w";
            case "up": case "u": return "u";
            case "down": case "d": return "d";
        }
        return cmd;
    }

    private static <T> String join(Collection<T> xs, java.util.function.Function<T,String> f){
        List<String> out = new ArrayList<>();
        for (T x: xs) out.add(f.apply(x));
        return String.join(", ", out);
    }

    private static void println(String ch){
        for (int i=0;i<72;i++) System.out.print(ch);
        System.out.println();
    }

    // simple save structure (same session only)
    private static class SavedGame {
        final String roomId; final int hp; final String weaponId; final String armorId; final List<String> inv;

        SavedGame(String roomId, int hp, String weaponId, String armorId, List<String> inv){
            this.roomId = roomId; this.hp = hp; this.weaponId = weaponId; this.armorId = armorId; this.inv = inv;
        }

        static SavedGame capture(Player p){
            List<String> ids = new ArrayList<>();
            for (Item it: p.inventory) ids.add(it.id);
            return new SavedGame(p.room.id, p.hp, p.weapon==null?null:p.weapon.id, p.armorItem==null?null:p.armorItem.id, ids);
        }

        void restore(Player p){
            // shallow restore; assumes same world instance
            p.hp = hp;
            p.weapon = null; p.armorItem = null; p.inventory.clear();
            // Minimal demo restore; items not rebuilt here.
        }
    }
}