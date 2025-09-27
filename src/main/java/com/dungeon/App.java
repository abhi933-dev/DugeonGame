package com.dungeon;

import com.dungeon.engine.CommandRouter;
import com.dungeon.model.Player;
import com.dungeon.world.World;

public class App {
    public static void main(String[] args){
        World world = new World();
        Player player = new Player();
        player.room = world.rooms.get("cell");
        CommandRouter router = new CommandRouter(world, player);
        router.loop();
    }
}
