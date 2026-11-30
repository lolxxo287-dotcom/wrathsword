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
import org.bukkit.event.entity.EntityDamageEvent;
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
import java.util.HashSet;
import java.util.Set;
import java.util.Map;
import java.util.UUID;

public class WrathPlugin extends JavaPlugin implements Listener {

    // ---- Beam (right click) ----
    private static final double RANGE = 40.0;
    private static final double DAMAGE = 10.0;       // 10 HP = 5 hearts
    private static final long COOLDOWN_MS = 3000;    // 3 seconds between shots

    // ---- Ring (shift + right click) ----
    private static final double RING_RADIUS = 3.0;
    private static final double RING_DAMAGE = 4.0;                // 4 HP = 2 hearts
    private static final int RING_INTERVAL_TICKS = 2;             // how often the ring updates (particles)
    private static final int RING_DAMAGE_INTERVAL_TICKS = 10;     // damage every 10 ticks
    private static final int RING_DURATION_TICKS = 200;     // lasts 10 seconds
    private static final long RING_COOLDOWN_MS = 15000;    // 15 seconds between summons

    // ---- Patience mace (right click) ----
    private static final double LAUNCH_VELOCITY = 1.8;         // upward launch strength
    private static final long LAUNCH_COOLDOWN_MS = 10000;      // 10 seconds

    // ---- Patience mace (shift + right click) ----
    private static final double DASH_VELOCITY = 2.0;           // forward launch strength
    private static final double DASH_LIFT = 0.4;               // small upward boost
    private static final long DASH_COOLDOWN_MS = 10000;        // 10 seconds

    private NamespacedKey wrathKey;
    private NamespacedKey patienceKey;
    private final Map<UUID, Long> launchCooldowns = new HashMap<>();
    private final Map<UUID, Long> dashCooldowns = new HashMap<>();
    private final Set<UUID> noFall = new HashSet<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private final Map<UUID, Long> ringCooldowns = new HashMap<>();
    private final Map<UUID, BukkitTask> rings = new HashMap<>();

    @Override
    public void onEnable() {
        wrathKey = new NamespacedKey(this, "wrath_sword");
        patienceKey = new NamespacedKey(this, "patience_mace");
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

    private ItemStack createPatience() {
        ItemStack mace = new ItemStack(Material.MACE);
        ItemMeta meta = mace.getItemMeta();
        meta.displayName(Component.text("Patience", NamedTextColor.AQUA)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.List.of(
                Component.text("Right-click: launch yourself into the air", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Shift + right-click: launch yourself forward", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(patienceKey, PersistentDataType.BYTE, (byte) 1);
        mace.setItemMeta(meta);
        return mace;
    }

    private boolean isPatience(ItemStack item) {
        if (item == null || item.getType() != Material.MACE || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(patienceKey, PersistentDataType.BYTE);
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
        if (cmd.getName().equalsIgnoreCase("patience")) {
            player.getInventory().addItem(createPatience());
            player.sendMessage(Component.text("You have received Patience.", NamedTextColor.AQUA));
        } else {
            player.getInventory().addItem(createWrath());
            player.sendMessage(Component.text("You have received Wrath.", NamedTextColor.RED));
        }
        return true;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack held = player.getInventory().getItemInMainHand();

        if (isPatience(held)) {
            if (player.isSneaking()) {
                dash(player);
            } else {
                launch(player);
            }
            return;
        }
        if (!isWrath(held)) return;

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
        launchCooldowns.remove(id);
        dashCooldowns.remove(id);
        noFall.remove(id);
        BukkitTask task = rings.remove(id);
        if (task != null) task.cancel();
    }

    // ---------------- Patience ----------------

    private void launch(Player player) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long last = launchCooldowns.get(id);
        if (last != null && now - last < LAUNCH_COOLDOWN_MS) {
            sendCooldown(player, "Launch", LAUNCH_COOLDOWN_MS - (now - last));
            return;
        }
        launchCooldowns.put(id, now);

        player.setFallDistance(0f);
        player.setVelocity(player.getVelocity().setY(LAUNCH_VELOCITY));

        // Safe landing from the launch: cancel the next fall damage (expires after 10s)
        noFall.add(id);
        getServer().getScheduler().runTaskLater(this, () -> noFall.remove(id), 200L);

        Location loc = player.getLocation();
        loc.getWorld().spawnParticle(Particle.CLOUD, loc, 30, 0.4, 0.1, 0.4, 0.05);
        loc.getWorld().playSound(loc, Sound.ENTITY_BREEZE_JUMP, 1.0f, 1.0f);
    }

    private void dash(Player player) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long last = dashCooldowns.get(id);
        if (last != null && now - last < DASH_COOLDOWN_MS) {
            sendCooldown(player, "Dash", DASH_COOLDOWN_MS - (now - last));
            return;
        }
        dashCooldowns.put(id, now);

        // Fly in the direction you're looking, flattened so it stays a forward dash
        Vector dir = player.getEyeLocation().getDirection().setY(0);
        if (dir.lengthSquared() < 0.0001) {
            dir = new Vector(0, 0, 1);
        }
        dir.normalize().multiply(DASH_VELOCITY).setY(DASH_LIFT);

        player.setFallDistance(0f);
        player.setVelocity(dir);

        // Safe landing from the dash: cancel the next fall damage (expires after 10s)
        noFall.add(id);
        getServer().getScheduler().runTaskLater(this, () -> noFall.remove(id), 200L);

        Location loc = player.getLocation();
        loc.getWorld().spawnParticle(Particle.CLOUD, loc, 30, 0.4, 0.1, 0.4, 0.05);
        loc.getWorld().playSound(loc, Sound.ENTITY_BREEZE_JUMP, 1.0f, 1.3f);
    }

    @EventHandler
    public void onFall(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) return;
        if (event.getEntity() instanceof Player p && noFall.remove(p.getUniqueId())) {
            event.setCancelled(true);
        }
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

                // Damage everything inside the ring every 10 ticks
                if (ticks % RING_DAMAGE_INTERVAL_TICKS == 0) {
                    for (Entity e : player.getNearbyEntities(RING_RADIUS, RING_RADIUS, RING_RADIUS)) {
                        if (!(e instanceof LivingEntity target) || e instanceof ArmorStand) continue;
                        if (target.getLocation().distanceSquared(center) > RING_RADIUS * RING_RADIUS) continue;
                        target.setNoDamageTicks(0); // make sure each hit lands
                        target.damage(RING_DAMAGE, player);
                    }
                }

                ticks += RING_INTERVAL_TICKS;
            }
        }.runTaskTimer(this, 0L, RING_INTERVAL_TICKS);

        rings.put(id, task);
    }
}
