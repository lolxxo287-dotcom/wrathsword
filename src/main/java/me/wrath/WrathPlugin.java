package me.wrath;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Color;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WrathPlugin extends JavaPlugin implements Listener {

    // ---- Beam (right click) ----
    private static final double RANGE = 40.0;
    private static final double DAMAGE = 10.0;       // 10 HP = 5 hearts
    private static final long COOLDOWN_MS = 3000;    // 3 seconds between shots

    // ---- Ring (shift + right click) ----
    private static final double RING_RADIUS = 3.0;
    private static final double RING_DAMAGE = 2.0;          // 2 HP = 1 heart
    private static final int RING_INTERVAL_TICKS = 2;       // damage every 2 ticks
    private static final int RING_DURATION_TICKS = 200;     // lasts 10 seconds
    private static final long RING_COOLDOWN_MS = 15000;    // 15 seconds between summons

    private NamespacedKey wrathKey;
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private final Map<UUID, Long> ringCooldowns = new HashMap<>();
    private final Map<UUID, BukkitTask> rings = new HashMap<>();

    @Override
    public void onEnable() {
        wrathKey = new NamespacedKey(this, "wrath_sword");
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("WrathSword enabled.");
    }

    @Override
    public void onDisable() {
        rings.values().forEach(BukkitTask::cancel);
        rings.clear();
    }

    private ItemStack createWrath() {
        ItemStack sword = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = sword.getItemMeta();
        meta.displayName(Component.text("Wrath", NamedTextColor.DARK_RED)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.List.of(
                Component.text("Right-click: fire a beam of rage", NamedTextColor.RED)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Shift + right-click: summon a ring of wrath", NamedTextColor.RED)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(wrathKey, PersistentDataType.BYTE, (byte) 1);
        sword.setItemMeta(meta);
        return sword;
    }

    private boolean isWrath(ItemStack item) {
        if (item == null || item.getType() != Material.NETHERITE_SWORD || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(wrathKey, PersistentDataType.BYTE);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        player.getInventory().addItem(createWrath());
        player.sendMessage(Component.text("You have received Wrath.", NamedTextColor.RED));
        return true;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        if (!isWrath(player.getInventory().getItemInMainHand())) return;

        if (player.isSneaking()) {
            toggleRing(player);
            return;
        }

        long now = System.currentTimeMillis();
        Long last = cooldowns.get(player.getUniqueId());
        if (last != null && now - last < COOLDOWN_MS) {
            sendCooldown(player, "Beam", COOLDOWN_MS - (now - last));
            return;
        }
        cooldowns.put(player.getUniqueId(), now);

        fireBeam(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        cooldowns.remove(id);
        ringCooldowns.remove(id);
        BukkitTask task = rings.remove(id);
        if (task != null) task.cancel();
    }

    private void sendCooldown(Player player, String ability, long remainingMs) {
        double seconds = Math.ceil(remainingMs / 100.0) / 10.0;
        player.sendActionBar(Component.text(ability + " ready in " + seconds + "s", NamedTextColor.GRAY));
    }

    // ---------------- Beam ----------------

    private void fireBeam(Player player) {
        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();

        RayTraceResult result = player.getWorld().rayTrace(
                eye, dir, RANGE, FluidCollisionMode.NEVER, true, 0.3,
                e -> e instanceof LivingEntity && !e.equals(player));

        double length = RANGE;
        if (result != null) {
            length = result.getHitPosition().distance(eye.toVector());
            if (result.getHitEntity() instanceof LivingEntity target) {
                target.damage(DAMAGE, player);
            }
        }

        Particle.DustOptions red = new Particle.DustOptions(Color.RED, 1.6f);
        for (double d = 1.0; d <= length; d += 0.25) {
            Location point = eye.clone().add(dir.clone().multiply(d));
            player.getWorld().spawnParticle(Particle.DUST, point, 1, 0, 0, 0, 0, red);
        }

        player.getWorld().playSound(eye, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.7f);
    }

    // ---------------- Ring ----------------

    private void toggleRing(Player player) {
        UUID id = player.getUniqueId();
        BukkitTask existing = rings.remove(id);
        if (existing != null) {
            existing.cancel();
            player.sendMessage(Component.text("The ring fades.", NamedTextColor.GRAY));
            return;
        }

        long now = System.currentTimeMillis();
        Long last = ringCooldowns.get(id);
        if (last != null && now - last < RING_COOLDOWN_MS) {
            sendCooldown(player, "Ring", RING_COOLDOWN_MS - (now - last));
            return;
        }
        ringCooldowns.put(id, now);

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.6f, 1.5f);
        Particle.DustOptions red = new Particle.DustOptions(Color.RED, 1.5f);

        BukkitTask task = new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || player.isDead()
                        || !isWrath(player.getInventory().getItemInMainHand())
                        || ticks >= RING_DURATION_TICKS) {
                    rings.remove(id);
                    cancel();
                    return;
                }

                Location center = player.getLocation();

                // Draw a spinning ring that follows the player
                double spin = ticks * 0.15;
                int points = 32;
                for (int i = 0; i < points; i++) {
                    double angle = spin + (2 * Math.PI * i / points);
                    double x = Math.cos(angle) * RING_RADIUS;
                    double z = Math.sin(angle) * RING_RADIUS;
                    Location p = center.clone().add(x, 1.0, z);
                    center.getWorld().spawnParticle(Particle.DUST, p, 1, 0, 0, 0, 0, red);
                }

                // Damage everything inside the ring
                for (Entity e : player.getNearbyEntities(RING_RADIUS, RING_RADIUS, RING_RADIUS)) {
                    if (!(e instanceof LivingEntity target) || e instanceof ArmorStand) continue;
                    if (target.getLocation().distanceSquared(center) > RING_RADIUS * RING_RADIUS) continue;
                    target.setNoDamageTicks(0); // allow hits every 2 ticks
                    target.damage(RING_DAMAGE, player);
                }

                ticks += RING_INTERVAL_TICKS;
            }
        }.runTaskTimer(this, 0L, RING_INTERVAL_TICKS);

        rings.put(id, task);
    }
}
