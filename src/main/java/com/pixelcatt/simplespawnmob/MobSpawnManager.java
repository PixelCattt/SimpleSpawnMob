package com.pixelcatt.simplespawnmob;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;

import java.util.Arrays;
import java.util.stream.Collectors;


public class MobSpawnManager {

    private final SimpleSpawnMob plugin;

    private Integer maxAmount = -1;

    public MobSpawnManager(SimpleSpawnMob plugin) {
        this.plugin = plugin;
    }

    public EntityType getMobType(String name) {
        if (name == null || name.isEmpty()) return null;

        String formatted = name.toLowerCase();

        if (formatted.startsWith("minecraft:")) {
            formatted = formatted.substring("minecraft:".length());
        }

        formatted = formatted.toUpperCase();

        try {
            EntityType type = EntityType.valueOf(formatted);

            return type;

        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public Location getPlayerLookAtLocation(Player player) {

        RayTraceResult result = player.getWorld().rayTraceBlocks(
                player.getEyeLocation(),
                player.getEyeLocation().getDirection(),
                500
        );

        if (result == null || result.getHitBlock() == null) {
            return null;
        }

        Block block = result.getHitBlock();
        BlockFace face = result.getHitBlockFace();

        if (face == null) {
            return block.getLocation();
        }

        Block target = block.getRelative(face);

        return target.getLocation().add(0.5, 0.5, 0.5);
    }

    public double parseCoord(String s, double base) {
        if (s.startsWith("~")) {
            return base + (s.length() > 1 ? Double.parseDouble(s.substring(1)) : 0);
        }
        return Double.parseDouble(s);
    }

    public void spawnMob(CommandSender sender, boolean isConsole, EntityType mob, int amount, Location loc, String nbt) {
        if (mob == null) {
            sender.sendMessage("§cInvalid Mob Type.");
            return;
        }

        if (amount > maxAmount && maxAmount != -1) {
            sender.sendMessage("§cYou can only Spawn up to " + maxAmount + " Mobs with one Command.");
            return;
        }

        String entityName = mob.getKey().getKey();

        if (loc == null) {
            if (!isConsole) {
                Player player = (Player) sender;
                loc = player.getLocation();
            } else {
                loc = Bukkit.getWorlds().get(0).getSpawnLocation();
            }
        } else if (loc.getWorld() == null) {
            sender.sendMessage("§cInvalid World Name.");
            return;
        }

        if (nbt != null && !nbt.isEmpty()) {
            if (amount == 0) {
                sender.sendMessage("§cAmount must be a Positive Number.");
                return;
            }

            String worldName = loc.getWorld().getKey().toString();
            double x = loc.getX();
            double y = loc.getY();
            double z = loc.getZ();

            String summonCommand = "execute in " + worldName + " run summon " + entityName + " " + x + " " + y + " " + z + " " + nbt;

            for (int i = 0; i < amount; i++) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), summonCommand);
            }
        } else {
            for (int i = 0; i < amount; i++) {
                loc.getWorld().spawnEntity(loc, mob);
            }
        }

        String prettyName = Arrays.stream(entityName.toLowerCase().replace("minecraft:", "").split("_"))
            .map(w -> Character.toUpperCase(w.charAt(0)) + w.substring(1))
            .collect(Collectors.joining(" ")
        );

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            sender.sendMessage("§aSpawned §6" + prettyName + " §c" + amount + "x");
        }, 2L);
    }


    public void setMaxAmount(Integer value) {
        this.maxAmount = value;
    }
}