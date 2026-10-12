package com.pixelcatt.simplespawnmob;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.*;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import java.util.Arrays;


public class CommandHandler implements CommandExecutor {

    private final SimpleSpawnMob plugin;
    private final MobSpawnManager manager;

    public CommandHandler(SimpleSpawnMob plugin, MobSpawnManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        boolean isConsole = false;

        if (sender instanceof ConsoleCommandSender || sender instanceof Player) {
            if (sender instanceof ConsoleCommandSender) {
                isConsole = true;
            }
        } else {
            return false;
        }

        String cmd = command.getName().toLowerCase();

        switch (cmd) {
            case "spawnmob":
                if (sender.hasPermission("simplespawnmob.spawnmob")) {
                    if (args.length < 1) {
                        return false;
                    }

                    return handleSpawnMob(sender, isConsole, args);

                } else {
                    sender.sendMessage("§cYou do not have permission to use this command.");
                    return true;
                }

            case "spawnmobxyz":
                if (sender.hasPermission("simplespawnmob.spawnmobxyz")) {
                    if (args.length < 5) {
                        return false;
                    }

                    return handleSpawnMobXYZ(sender, isConsole, args);

                } else {
                    sender.sendMessage("§cYou do not have permission to use this command.");
                    return true;
                }

            default:
                return false;
        }
    }

    private boolean handleSpawnMob(CommandSender sender, boolean isConsole, String[] args) {
        Location loc = Bukkit.getWorlds().get(0).getSpawnLocation();

        if (!isConsole) {
            Player player = (Player) sender;
            loc = manager.getPlayerLookAtLocation(player);
        }

        EntityType mobType = manager.getMobType(args[0]);
        int amount = args.length >= 2 ? Integer.parseInt(args[1]) : 1;
        String nbt = args.length >= 3 ? String.join(" ", Arrays.copyOfRange(args, 2, args.length)) : "";

        try {
            manager.spawnMob(sender, isConsole, mobType, amount, loc, nbt);
        } catch (Exception e) {
            return false;
        }

        return true;
    }

    private boolean handleSpawnMobXYZ(CommandSender sender, boolean isConsole, String[] args) {
        Location origin = isConsole
                ? Bukkit.getWorlds().get(0).getSpawnLocation()
                : ((Player) sender).getLocation();

        Location loc = new Location(
                origin.getWorld(),
                manager.parseCoord(args[2], origin.getX()),
                manager.parseCoord(args[3], origin.getY()),
                manager.parseCoord(args[4], origin.getZ())
        );

        EntityType mobType = manager.getMobType(args[0]);
        int amount = args.length >= 2 ? Integer.parseInt(args[1]) : 1;
        String nbt = args.length >= 6 ? String.join(" ", Arrays.copyOfRange(args, 5, args.length)) : "";

        try {
            manager.spawnMob(sender, isConsole, mobType, amount, loc, nbt);
        } catch (Exception e) {
            return false;
        }

        return true;
    }
}