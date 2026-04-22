package com.pixelcatt.simplespawnmob;

import org.bukkit.command.*;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import java.util.*;


public class TabCompleter implements org.bukkit.command.TabCompleter {

    private final SimpleSpawnMob plugin;
    private final MobSpawnManager manager;

    public TabCompleter(SimpleSpawnMob plugin, MobSpawnManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {

        if (sender instanceof Player) {
            String cmd = command.getName().toLowerCase();

            switch (cmd) {
                case "spawnmob":
                    return autocompleteSpawnMob(args);

                case "spawnmobxyz":
                    return autocompleteSpawnMobXYZ(args);

                default:
                    return Collections.emptyList();
            }
        } else {
            return Collections.emptyList();
        }
    }

    private List<String> autocompleteSpawnMob(String[] args) {

        List<String> result = new ArrayList<>();

        if (args.length == 1) {
            String input = args[0].toLowerCase();

            for (EntityType type : EntityType.values()) {
                if (type == null || type == EntityType.UNKNOWN) continue;

                String name = type.getKey().getKey();

                if (name.toLowerCase().startsWith(input)) {
                    result.add(name);
                }
            }

            return result;
        }

        if (args.length == 2) {
            List<String> amounts = Arrays.asList("1", "5", "10", "25", "50", "100");

            for (String amount : amounts) {
                if (amount.startsWith(args[1])) {
                    result.add(amount);
                }
            }

            return result;
        }

        if (args.length >= 3) {
            result.add("[nbt]");

            return result;
        }

        return result;
    }

    private List<String> autocompleteSpawnMobXYZ(String[] args) {

        List<String> result = new ArrayList<>();

        if (args.length == 1) {
            String input = args[0].toLowerCase();

            for (EntityType type : EntityType.values()) {
                if (type == null || type == EntityType.UNKNOWN) continue;

                String name = type.getKey().getKey();

                if (name.toLowerCase().startsWith(input)) {
                    result.add(name);
                }
            }

            return result;
        }

        if (args.length == 2) {
            List<String> amounts = Arrays.asList("1", "5", "10", "25", "50", "100");

            for (String amount : amounts) {
                if (amount.startsWith(args[1])) {
                    result.add(amount);
                }
            }

            return result;
        }

        if (args.length == 3) {
            result.add("[x]");

            return result;
        }

        if (args.length == 4) {
            result.add("[y]");

            return result;
        }

        if (args.length == 5) {
            result.add("[z]");

            return result;
        }

        if (args.length >= 6) {
            result.add("[nbt]");

            return result;
        }

        return result;
    }
}