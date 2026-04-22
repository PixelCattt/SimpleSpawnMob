package com.pixelcatt.simplespawnmob;

import org.bukkit.Location;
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
                if (sender.hasPermission("simplespawnmob.spawnmob") && !isConsole) {
                    if (args.length < 1) {
                        return false;
                    }

                    return handleSpawnMob(sender, args);

                } else {
                    sender.sendMessage("§cYou do not have permission to use this command.");
                    return true;
                }

            case "spawnmobxyz":
                if (sender.hasPermission("simplespawnmob.spawnmobxyz") || isConsole) {
                    if (args.length < 5) {
                        return false;
                    }

                    return handleSpawnMobXYZ(sender, args);

                } else {
                    sender.sendMessage("§cYou do not have permission to use this command.");
                    return true;
                }

            default:
                return false;
        }
    }

    private boolean handleSpawnMob(CommandSender sender, String[] args) {
        Player player = (Player) sender;
        EntityType mobType = manager.getMobType(args[0]);
        int amount = args.length >= 2 ? Integer.parseInt(args[1]) : 1;
        Location loc = manager.getPlayerLookAtLocation(player);
        String nbt = args.length >= 3 ? String.join(" ", Arrays.copyOfRange(args, 2, args.length)) : "";

        try {
            manager.spawnMob(player, mobType, amount, loc, nbt);
        } catch (Exception e) {
            return false;
        }

        return true;
    }

    private boolean handleSpawnMobXYZ(CommandSender sender, String[] args) {
        Player player = (Player) sender;
        EntityType mobType = manager.getMobType(args[0]);
        int amount = args.length >= 2 ? Integer.parseInt(args[1]) : 1;
        Location loc = new Location(player.getWorld(), Double.parseDouble(args[2]), Double.parseDouble(args[3]), Double.parseDouble(args[4]));
        String nbt = args.length >= 6 ? String.join(" ", Arrays.copyOfRange(args, 5, args.length)) : "";

        try {
            manager.spawnMob(player, mobType, amount, loc, nbt);
        } catch (Exception e) {
            return false;
        }

        return true;
    }
}