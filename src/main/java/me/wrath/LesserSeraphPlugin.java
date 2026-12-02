package me.wrath;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Vex;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Plugin entry point that adds the lesser Seraph encounter while retaining
 * WrathPlugin's existing commands and systems.
 */
public final class LesserSeraphPlugin extends WrathPlugin implements Listener, CommandExecutor {
    private static final double LESSER_SERAPH_HEALTH = 120.0;
    private static final int JUDGMENT_INTERVAL_TICKS = 160;
    private static final int GUST_INTERVAL_TICKS = 240;
    private static final double JUDGMENT_RADIUS = 2.5;
    private static final double GUST_RADIUS = 7.0;
    private static final double TEMPERANCE_BASE_MULTIPLIER = 7.0;
    private static final double TEMPERANCE_CRIT_CHANCE = 0.05;
    private static final double TEMPERANCE_CRIT_MULTIPLIER = 3.0;

    private final Map<UUID, LesserSeraphState> lesserSeraphs = new HashMap<>();
    private final Map<EntityDamageByEntityEvent, Double> temperanceBaseDamage = new IdentityHashMap<>();
    private NamespacedKey lesserSeraphKey;
    private NamespacedKey temperanceKey;
    private NamespacedKey heavensSorrowsKey;
    private HeavensSorrowsFeature heavensSorrowsFeature;

    private static final class LesserSeraphState {
        private final UUID ownerId;
        private final Vex entity;
        private final BossBar bar;
        private BukkitTask task;
        private int ticks;

        private LesserSeraphState(UUID ownerId, Vex entity, BossBar bar) {
            this.ownerId = ownerId;
            this.entity = entity;
            this.bar = bar;
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        lesserSeraphKey = new NamespacedKey(this, "lesser_seraph");
        temperanceKey = new NamespacedKey(this, "temperance_scythe");
        heavensSorrowsKey = new NamespacedKey(this, "heavens_sorrows_book");

        heavensSorrowsFeature = new HeavensSorrowsFeature(this);

        PluginCommand lesserCommand = getCommand("lesserseraph");
        if (lesserCommand != null) lesserCommand.setExecutor(this);

        PluginCommand heavensCommand = getCommand("heavenssorrows");
        if (heavensCommand != null) heavensCommand.setExecutor(this);

        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        for (LesserSeraphState state : lesserSeraphs.values()) {
            if (state.task != null) state.task.cancel();
            state.bar.removeAll();
            if (state.entity.isValid()) state.entity.remove();
        }
        lesserSeraphs.clear();
        temperanceBaseDamage.clear();
        super.onDisable();
    }

    @Override
    public boolean onCommand(CommandSender sender, org.bukkit.command.Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("heavenssorrows")) {
            return handleHeavensSorrowsCommand(sender, args);
        }

        if (!command.getName().equalsIgnoreCase("lesserseraph")) {
            return super.onCommand(sender, command, label, args);
        }

        Player target;
        if (args.length > 0) {
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage(Component.text("Player not found: " + args[0], NamedTextColor.RED));
                return true;
            }
        } else if (sender instanceof Player player) {
            target = player;
        } else {
            sender.sendMessage("Usage: /lesserseraph <player>");
            return true;
        }

        if (lesserSeraphs.values().stream().anyMatch(state -> state.ownerId.equals(target.getUniqueId()))) {
            sender.sendMessage(Component.text(target.getName() + " already has a Lesser Seraph.", NamedTextColor.RED));
            return true;
        }
        spawnLesserSeraph(target);
        sender.sendMessage(Component.text("Summoned a Lesser Seraph for " + target.getName() + ".", NamedTextColor.GOLD));
        return true;
    }

    private boolean handleHeavensSorrowsCommand(CommandSender sender, String[] args) {
        if (!sender.hasPermission("heavenssorrows.give")) {
            sender.sendMessage(Component.text("You don't have permission to use that.", NamedTextColor.RED));
            return true;
        }

        if (args.length == 0) {
            if (sender instanceof Player player) {
                giveHeavensSorrowsBook(player);
                sender.sendMessage(Component.text("You received Heavens Sorrows.", NamedTextColor.GOLD));
            } else {
                sender.sendMessage("Usage: /heavenssorrows give <player>");
            }
            return true;
        }

        if (!args[0].equalsIgnoreCase("give") || args.length < 2) {
            sender.sendMessage(Component.text("Usage: /heavenssorrows give <player>", NamedTextColor.RED));
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(Component.text("Player not found: " + args[1], NamedTextColor.RED));
            return true;
        }

        giveHeavensSorrowsBook(target);
        target.sendMessage(Component.text("You received Heavens Sorrows.", NamedTextColor.GOLD));
        sender.sendMessage(Component.text("Gave Heavens Sorrows to " + target.getName() + ".", NamedTextColor.GREEN));
        return true;
    }

    private void giveHeavensSorrowsBook(Player player) {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        ItemMeta meta = book.getItemMeta();
        meta.displayName(Component.text("Heavens Sorrows", NamedTextColor.GOLD)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.List.of(
                Component.text("Right-click to open its soul-bound choices", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Teleport: 10,000 souls", NamedTextColor.AQUA)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Grant an effect: 500 souls", NamedTextColor.LIGHT_PURPLE)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(heavensSorrowsKey, PersistentDataType.BYTE, (byte) 1);
        book.setItemMeta(meta);

        java.util.Map<Integer, ItemStack> remaining = player.getInventory().addItem(book);
        remaining.values().forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
    }

    // Capture vanilla damage before WrathPlugin's original Temperance listener
    @EventHandler(priority = EventPriority.LOWEST)
    public void captureTemperanceBaseDamage(EntityDamageByEntityEvent event) {
        if (event.isCancelled() || !(event.getDamager() instanceof Player player)
                || !(event.getEntity() instanceof LivingEntity) || !isTemperance(player.getInventory().getItemInMainHand())) {
            return;
        }
        temperanceBaseDamage.put(event, event.getDamage());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void applyTemperanceBalance(EntityDamageByEntityEvent event) {
        Double baseDamage = temperanceBaseDamage.remove(event);
        if (baseDamage == null || event.isCancelled() || !(event.getDamager() instanceof Player player)
                || !isTemperance(player.getInventory().getItemInMainHand())) {
            return;
        }
        if (Double.compare(event.getDamage(), baseDamage) == 0) return;

        double damage = baseDamage * TEMPERANCE_BASE_MULTIPLIER;
        if (ThreadLocalRandom.current().nextDouble() < TEMPERANCE_CRIT_CHANCE) {
            damage *= TEMPERANCE_CRIT_MULTIPLIER;
            Location loc = event.getEntity().getLocation().add(0, 1, 0);
            event.getEntity().getWorld().spawnParticle(Particle.CRIT, loc, 30, 0.4, 0.6, 0.4, 0.3);
            event.getEntity().getWorld().playSound(loc, Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 0.8f);
        }
        event.setDamage(damage);
    }

    private boolean isTemperance(ItemStack item) {
        return item != null && item.getType() == Material.NETHERITE_HOE && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(temperanceKey, PersistentDataType.BYTE);
    }

    private void spawnLesserSeraph(Player owner) {
        Location spawn = owner.getLocation().add(owner.getLocation().getDirection().normalize().multiply(4)).add(0, 2, 0);
        Vex vex = spawn.getWorld().spawn(spawn, Vex.class);
        vex.customName(Component.text("Lesser Seraph", NamedTextColor.YELLOW).decoration(TextDecoration.BOLD, true));
        vex.setCustomNameVisible(true);
        vex.setPersistent(false);
        vex.setRemoveWhenFarAway(false);
        vex.setMaxHealth(LESSER_SERAPH_HEALTH);
        vex.setHealth(LESSER_SERAPH_HEALTH);
        vex.getPersistentDataContainer().set(lesserSeraphKey, PersistentDataType.BYTE, (byte) 1);
        vex.addPotionEffect(new org.bukkit.potion.PotionEffect(
                org.bukkit.potion.PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 0, false, false));
        vex.setTarget(owner);

        EntityEquipment equipment = vex.getEquipment();
        if (equipment != null) {
            equipment.setItemInMainHand(new ItemStack(Material.IRON_SWORD));
            equipment.setItemInMainHandDropChance(0f);
        }

        BossBar bar = getServer().createBossBar("Lesser Seraph", BarColor.YELLOW, BarStyle.SEGMENTED_10);
        bar.addPlayer(owner);
        LesserSeraphState state = new LesserSeraphState(owner.getUniqueId(), vex, bar);
        lesserSeraphs.put(vex.getUniqueId(), state);

        vex.getWorld().spawnParticle(Particle.END_ROD, spawn.clone().add(0, 1, 0), 35, 0.8, 1.0, 0.8, 0.04);
        vex.getWorld().playSound(spawn, Sound.BLOCK_BEACON_ACTIVATE, 1.2f, 1.4f);
        owner.showTitle(net.kyori.adventure.title.Title.title(
                Component.text("A LESSER SERAPH", NamedTextColor.YELLOW).decoration(TextDecoration.BOLD, true),
                Component.text("A fragment of the heavenly judgment", NamedTextColor.GRAY)));

        state.task = new BukkitRunnable() {
            @Override
            public void run() {
                if (!vex.isValid() || vex.isDead()) {
                    removeLesserSeraph(vex.getUniqueId(), false);
                    cancel();
                    return;
                }
                Player target = getServer().getPlayer(state.ownerId);
                if (target == null || !target.isOnline() || target.isDead()
                        || !target.getWorld().equals(vex.getWorld())) {
                    removeLesserSeraph(vex.getUniqueId(), true);
                    cancel();
                    return;
                }

                state.ticks += 10;
                state.bar.setProgress(Math.max(0.0, Math.min(1.0, vex.getHealth() / vex.getMaxHealth())));
                if (vex.getTarget() == null) vex.setTarget(target);
                drawLesserWings(vex, state.ticks);

                if (state.ticks % JUDGMENT_INTERVAL_TICKS == 0
                        && target.getLocation().distanceSquared(vex.getLocation()) <= 32 * 32) {
                    lesserJudgment(vex, target);
                }
                if (state.ticks % GUST_INTERVAL_TICKS == 0) lesserGust(vex);
            }
        }.runTaskTimer(this, 10L, 10L);
    }

    private void drawLesserWings(Vex vex, int ticks) {
        Location base = vex.getLocation().add(0, 0.7, 0);
        double flap = Math.sin(ticks * 0.12) * 0.25;
        Particle.DustOptions white = new Particle.DustOptions(Color.fromRGB(245, 240, 225), 1.0f);
        Particle.DustOptions gold = new Particle.DustOptions(Color.fromRGB(240, 205, 90), 1.0f);
        for (int side : new int[]{-1, 1}) {
            for (int i = 0; i < 5; i++) {
                Location feather = base.clone().add(side * (0.4 + i * 0.22), 0.5 + flap + i * 0.12, -0.25);
                vex.getWorld().spawnParticle(Particle.DUST, feather, 1, 0, 0, 0, 0, white);
                if (i == 2) vex.getWorld().spawnParticle(Particle.END_ROD, feather, 1, 0.02, 0.02, 0.02, 0);
            }
        }
        for (int i = 0; i < 12; i++) {
            double angle = 2 * Math.PI * i / 12;
            vex.getWorld().spawnParticle(Particle.DUST,
                    base.clone().add(Math.cos(angle) * 0.45, 1.5, Math.sin(angle) * 0.45),
                    1, 0, 0, 0, 0, gold);
        }
    }

    private void lesserJudgment(LivingEntity seraph, Player target) {
        Location marked = target.getLocation().clone();
        Particle.DustOptions gold = new Particle.DustOptions(Color.fromRGB(240, 205, 90), 1.2f);
        new BukkitRunnable() {
            private int ticks;

            @Override
            public void run() {
                if (!target.isOnline() || !target.getWorld().equals(marked.getWorld())) {
                    cancel();
                    return;
                }
                ticks += 2;
                for (int i = 0; i < 16; i++) {
                    double angle = 2 * Math.PI * i / 16;
                    marked.getWorld().spawnParticle(Particle.DUST,
                            marked.clone().add(Math.cos(angle) * JUDGMENT_RADIUS, 0.15, Math.sin(angle) * JUDGMENT_RADIUS),
                            1, 0, 0, 0, 0, gold);
                }
                if (ticks >= 20) {
                    marked.getWorld().spawnParticle(Particle.END_ROD, marked.clone().add(0, 2, 0), 24, 0.3, 1.0, 0.3, 0.03);
                    marked.getWorld().playSound(marked, Sound.BLOCK_BEACON_POWER_SELECT, 1.0f, 1.5f);
                    if (target.getGameMode() != org.bukkit.GameMode.CREATIVE
                            && target.getGameMode() != org.bukkit.GameMode.SPECTATOR) {
                        double dx = target.getLocation().getX() - marked.getX();
                        double dz = target.getLocation().getZ() - marked.getZ();
                        if (dx * dx + dz * dz <= JUDGMENT_RADIUS * JUDGMENT_RADIUS
                                && Math.abs(target.getLocation().getY() - marked.getY()) <= 3) {
                            target.damage(6.0, seraph);
                        }
                    }
                    cancel();
                }
            }
        }.runTaskTimer(this, 0L, 2L);
    }

    private void lesserGust(LivingEntity seraph) {
        Location center = seraph.getLocation();
        for (int i = 0; i < 24; i++) {
            double angle = 2 * Math.PI * i / 24;
            center.getWorld().spawnParticle(Particle.CLOUD,
                    center.clone().add(Math.cos(angle) * GUST_RADIUS, 0.5, Math.sin(angle) * GUST_RADIUS),
                    1, 0, 0, 0, 0);
        }
        center.getWorld().playSound(center, Sound.ENTITY_ENDER_DRAGON_FLAP, 1.0f, 1.4f);
        for (Entity entity : center.getWorld().getNearbyEntities(center, GUST_RADIUS, 3, GUST_RADIUS)) {
            if (!(entity instanceof Player player) || player.getGameMode() == org.bukkit.GameMode.CREATIVE
                    || player.getGameMode() == org.bukkit.GameMode.SPECTATOR) continue;
            if (player.getLocation().distanceSquared(center) > GUST_RADIUS * GUST_RADIUS) continue;
            player.damage(3.0, seraph);
            Vector push = player.getLocation().toVector().subtract(center.toVector()).setY(0);
            if (push.lengthSquared() > 0.01) player.setVelocity(push.normalize().multiply(0.7).setY(0.25));
        }
    }

    @EventHandler
    public void onLesserSeraphDeath(EntityDeathEvent event) {
        Entity dead = event.getEntity();
        if (!dead.getPersistentDataContainer().has(lesserSeraphKey, PersistentDataType.BYTE)) return;
        event.getDrops().clear();
        event.setDroppedExp(0);
        removeLesserSeraph(dead.getUniqueId(), false);
        dead.getWorld().spawnParticle(Particle.END_ROD, dead.getLocation().add(0, 1, 0), 45, 0.8, 1.2, 0.8, 0.08);
        dead.getWorld().playSound(dead.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 1.0f, 1.3f);
    }

    private void removeLesserSeraph(UUID entityId, boolean removeEntity) {
        LesserSeraphState state = lesserSeraphs.remove(entityId);
        if (state == null) return;
        if (state.task != null) state.task.cancel();
        state.bar.removeAll();
        if (removeEntity && state.entity.isValid()) state.entity.remove();
    }
}
