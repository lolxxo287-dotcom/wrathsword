package me.wrath;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Ghast;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Adds block-display body, eyes, halo and six wings to the invisible Seraph entity. */
final class SeraphBlockModel implements Listener {
    private final Plugin plugin;
    private final NamespacedKey seraphKey;
    private final NamespacedKey displayKey;
    private final Map<UUID, List<BlockDisplay>> models = new HashMap<>();

    private record Piece(double x, double y, double z, Material material, float scale) {}

    SeraphBlockModel(Plugin plugin) {
        this.plugin = plugin;
        seraphKey = new NamespacedKey(plugin, "seraph");
        displayKey = new NamespacedKey(plugin, "seraph_block_model");
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        new BukkitRunnable() {
            @Override
            public void run() {
                updateModels();
            }
        }.runTaskTimer(plugin, 1L, 5L);
    }

    private void updateModels() {
        List<UUID> seen = new ArrayList<>();
        for (World world : Bukkit.getWorlds()) {
            for (Ghast ghast : world.getEntitiesByClass(Ghast.class)) {
                if (!ghast.getPersistentDataContainer().has(seraphKey, PersistentDataType.STRING)) continue;
                UUID id = ghast.getUniqueId();
                seen.add(id);
                List<BlockDisplay> displays = models.get(id);
                if (displays == null) {
                    displays = createModel(ghast);
                    models.put(id, displays);
                }
                updatePositions(ghast, displays);
            }
        }
        Iterator<Map.Entry<UUID, List<BlockDisplay>>> iterator = models.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, List<BlockDisplay>> entry = iterator.next();
            if (seen.contains(entry.getKey())) continue;
            entry.getValue().forEach(display -> {
                if (display.isValid()) display.remove();
            });
            iterator.remove();
        }
    }

    private List<BlockDisplay> createModel(Ghast ghast) {
        List<Piece> pieces = new ArrayList<>();
        pieces.add(new Piece(0, 2.0, 0, Material.SEA_LANTERN, 0.85f));
        pieces.add(new Piece(0, 2.0, 0.48, Material.GOLD_BLOCK, 0.45f));
        pieces.add(new Piece(0, 2.0, 0.82, Material.BLACK_CONCRETE, 0.18f));

        // Gold halo above the core.
        for (int i = 0; i < 12; i++) {
            double angle = 2 * Math.PI * i / 12;
            pieces.add(new Piece(Math.cos(angle) * 1.0, 4.0, Math.sin(angle) * 1.0,
                    i % 3 == 0 ? Material.SEA_LANTERN : Material.GOLD_BLOCK, 0.35f));
        }

        // Three pairs of swept block-feather wings.
        double[] roots = {3.15, 2.35, 1.55};
        for (int pair = 0; pair < roots.length; pair++) {
            for (int side : new int[]{-1, 1}) {
                for (int feather = 0; feather < 6; feather++) {
                    double length = 1.0 + feather * 0.48;
                    pieces.add(new Piece(side * (0.55 + length), roots[pair] + (5 - feather) * 0.14,
                            -0.35 - length * 0.10,
                            feather == 2 || feather == 4 ? Material.SEA_LANTERN : Material.QUARTZ_BLOCK,
                            feather == 2 || feather == 4 ? 0.28f : 0.40f));
                }
            }
        }

        List<BlockDisplay> result = new ArrayList<>(pieces.size());
        for (Piece piece : pieces) {
            Location at = ghast.getLocation().clone().add(0, 2, 0);
            BlockDisplay display = ghast.getWorld().spawn(at, BlockDisplay.class, blockDisplay -> {
                blockDisplay.setBlock(piece.material().createBlockData());
                blockDisplay.setPersistent(false);
                blockDisplay.setGravity(false);
                blockDisplay.setInvulnerable(true);
                blockDisplay.setViewRange(1.5f);
                blockDisplay.setInterpolationDuration(5);
                blockDisplay.setTransformation(new Transformation(new Vector3f(-0.5f, -0.5f, -0.5f),
                        new Quaternionf(), new Vector3f(piece.scale()), new Quaternionf()));
                blockDisplay.getPersistentDataContainer().set(displayKey, PersistentDataType.BYTE, (byte) 1);
            });
            result.add(display);
        }
        return result;
    }

    private void updatePositions(Ghast ghast, List<BlockDisplay> displays) {
        List<Piece> pieces = pieces();
        Location base = ghast.getLocation();
        double yaw = Math.toRadians(base.getYaw());
        double rightX = -Math.cos(yaw);
        double rightZ = -Math.sin(yaw);
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);
        int count = Math.min(pieces.size(), displays.size());
        for (int i = 0; i < count; i++) {
            Piece piece = pieces.get(i);
            Location loc = base.clone().add(rightX * piece.x() + forwardX * piece.z(), piece.y(),
                    rightZ * piece.x() + forwardZ * piece.z());
            loc.setYaw(base.getYaw());
            loc.setPitch(0);
            BlockDisplay display = displays.get(i);
            if (display.isValid()) display.teleport(loc);
        }
    }

    private List<Piece> pieces() {
        List<Piece> pieces = new ArrayList<>();
        pieces.add(new Piece(0, 2.0, 0, Material.SEA_LANTERN, 0.85f));
        pieces.add(new Piece(0, 2.0, 0.48, Material.GOLD_BLOCK, 0.45f));
        pieces.add(new Piece(0, 2.0, 0.82, Material.BLACK_CONCRETE, 0.18f));
        for (int i = 0; i < 12; i++) {
            double angle = 2 * Math.PI * i / 12;
            pieces.add(new Piece(Math.cos(angle) * 1.0, 4.0, Math.sin(angle) * 1.0,
                    i % 3 == 0 ? Material.SEA_LANTERN : Material.GOLD_BLOCK, 0.35f));
        }
        double[] roots = {3.15, 2.35, 1.55};
        for (int pair = 0; pair < roots.length; pair++) {
            for (int side : new int[]{-1, 1}) {
                for (int feather = 0; feather < 6; feather++) {
                    double length = 1.0 + feather * 0.48;
                    pieces.add(new Piece(side * (0.55 + length), roots[pair] + (5 - feather) * 0.14,
                            -0.35 - length * 0.10,
                            feather == 2 || feather == 4 ? Material.SEA_LANTERN : Material.QUARTZ_BLOCK,
                            feather == 2 || feather == 4 ? 0.28f : 0.40f));
                }
            }
        }
        return pieces;
    }

    @EventHandler
    public void onPluginDisable(PluginDisableEvent event) {
        if (!event.getPlugin().equals(plugin)) return;
        models.values().forEach(displays -> displays.forEach(display -> {
            if (display.isValid()) display.remove();
        }));
        models.clear();
    }
}
