package me.wrath;

import org.bukkit.FluidCollisionMode;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Soul-priced choices unlocked by defeating Seraphs. */
public final class HeavensSorrowsFeature implements Listener {
    private static final int REQUIRED_SERAPH_KILLS = 3;
    private static final int TELEPORT_COST = 10_000;
    private static final int EFFECT_COST = 500;
    private static final int EFFECT_DURATION_TICKS = 1200;
    private static final int BEAM_COST = 60;
    private static final int SMITE_COST = 100;
    private static final double BEAM_RANGE = 40.0;
    private static final double BEAM_DAMAGE = 6.0;

    private static final String MENU_MAIN = "main";
    private static final String MENU_TARGET = "target";
    private static final String MENU_EFFECT = "effect";
    private static final String MENU_LEVEL = "level";
    private static final String TARGET_EFFECT = "effect_target";
    private static final String TARGET_BEAM = "beam_target";
    private static final String TARGET_SMITE = "smite_target";

    private final WrathPlugin plugin;
    private final NamespacedKey bookKey;
    private final NamespacedKey actionKey;
    private final NamespacedKey targetKey;
    private final NamespacedKey effectKey;
    private final NamespacedKey levelKey;
    private final NamespacedKey seraphKey;
    private final Map<UUID, Boolean> awaitingCoordinates = new HashMap<>();
    private final Map<UUID, Integer> souls;
    private final Field soulsDirtyField;
    private final Method saveSoulsMethod;

    private record MenuHolder(String kind, UUID targetId, String selectedEffect) implements InventoryHolder {
        @Override
        public Inventory getInventory() {
            return null;
        }
    }

    private record EffectChoice(String key, String name, PotionEffectType type) {}

    private static final List<EffectChoice> EFFECTS = List.of(
            new EffectChoice("speed", "Speed", PotionEffectType.SPEED),
            new EffectChoice("strength", "Strength", PotionEffectType.STRENGTH),
            new EffectChoice("resistance", "Resistance", PotionEffectType.RESISTANCE),
            new EffectChoice("regeneration", "Regeneration", PotionEffectType.REGENERATION),
            new EffectChoice("haste", "Haste", PotionEffectType.HASTE),
            new EffectChoice("jump", "Jump Boost", PotionEffectType.JUMP_BOOST),
            new EffectChoice("fire_resistance", "Fire Resistance", PotionEffectType.FIRE_RESISTANCE),
            new EffectChoice("night_vision", "Night Vision", PotionEffectType.NIGHT_VISION),
            new EffectChoice("water_breathing", "Water Breathing", PotionEffectType.WATER_BREATHING),
            new EffectChoice("slow_falling", "Slow Falling", PotionEffectType.SLOW_FALLING),
            new EffectChoice("absorption", "Absorption", PotionEffectType.ABSORPTION),
            new EffectChoice("invisibility", "Invisibility", PotionEffectType.INVISIBILITY)
    );

    public HeavensSorrowsFeature(WrathPlugin plugin) {
        this.plugin = plugin;
        bookKey = new NamespacedKey(plugin, "heavens_sorrows_book");
        actionKey = new NamespacedKey(plugin, "heavens_sorrows_action");
        targetKey = new NamespacedKey(plugin, "heavens_sorrows_target");
        effectKey = new NamespacedKey(plugin, "heavens_sorrows_effect");
        levelKey = new NamespacedKey(plugin, "heavens_sorrows_level");
        seraphKey = new NamespacedKey(plugin, "seraph");
        try {
            Field soulsField = WrathPlugin.class.getDeclaredField("souls");
            soulsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<UUID, Integer> soulsMap = (Map<UUID, Integer>) soulsField.get(plugin);
            souls = soulsMap;
            soulsDirtyField = WrathPlugin.class.getDeclaredField("soulsDirty");
            soulsDirtyField.setAccessible(true);
            saveSoulsMethod = WrathPlugin.class.getDeclaredMethod("saveSouls");
            saveSoulsMethod.setAccessible(true);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Could not connect Heavens Sorrows to the soul balance", ex);
        }
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        new SeraphBlockModel(plugin);
    }

    @EventHandler
    public void onSeraphDeath(EntityDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (!dead.getPersistentDataContainer().has(seraphKey, PersistentDataType.STRING)) return;
        Player killer = dead.getKiller();
        if (killer == null) return;

        UUID id = killer.getUniqueId();
        String killsPath = "heavens_sorrows.seraph_kills." + id;
        int kills = plugin.getConfig().getInt(killsPath) + 1;
        plugin.getConfig().set(killsPath, kills);

        String unlockedPath = "heavens_sorrows.book_given." + id;
        if (kills >= REQUIRED_SERAPH_KILLS && !plugin.getConfig().getBoolean(unlockedPath)) {
            plugin.getConfig().set(unlockedPath, true);
            giveBook(killer);
            killer.sendMessage(Component.text("The third Seraph's fall reveals Heavens Sorrows.", NamedTextColor.GOLD));
            plugin.getServer().broadcast(Component.text(killer.getName() + " has obtained Heavens Sorrows.", NamedTextColor.GOLD));
        } else if (kills < REQUIRED_SERAPH_KILLS) {
            killer.sendMessage(Component.text("Seraphs slain: " + kills + " / " + REQUIRED_SERAPH_KILLS, NamedTextColor.GOLD));
        }
        plugin.saveConfig();
    }

    public void giveBook(Player player) {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        ItemMeta meta = book.getItemMeta();
        meta.displayName(Component.text("Heavens Sorrows", NamedTextColor.GOLD)
                .decoration(TextDecoration.BOLD, true).decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Right-click to open its soul-bound choices", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                Component.text("Teleport: 10,000 souls", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false),
                Component.text("Grant an effect: 500 souls", NamedTextColor.LIGHT_PURPLE).decoration(TextDecoration.ITALIC, false),
                Component.text("Beam of light: 60 souls", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false),
                Component.text("Smite: 100 souls", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(bookKey, PersistentDataType.BYTE, (byte) 1);
        book.setItemMeta(meta);
        Map<Integer, ItemStack> remaining = player.getInventory().addItem(book);
        remaining.values().forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
    }

    @EventHandler
    public void onBookUse(PlayerInteractEvent event) {
        if (event.getHand() != org.bukkit.inventory.EquipmentSlot.HAND
                || (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK)) return;
        ItemStack held = event.getPlayer().getInventory().getItemInMainHand();
        if (held.getType() != Material.WRITTEN_BOOK || !held.hasItemMeta()
                || !held.getItemMeta().getPersistentDataContainer().has(bookKey, PersistentDataType.BYTE)) return;
        event.setCancelled(true);
        openMainMenu(event.getPlayer());
    }

    private void openMainMenu(Player player) {
        Inventory inventory = Bukkit.createInventory(new MenuHolder(MENU_MAIN, null, null), 27,
                Component.text("Heavens Sorrows", NamedTextColor.GOLD));
        inventory.setItem(10, menuItem(Material.ENDER_PEARL, "Paid teleport", NamedTextColor.AQUA,
                "Teleport to coordinates for " + TELEPORT_COST + " souls", "teleport"));
        inventory.setItem(12, menuItem(Material.POTION, "Grant an effect", NamedTextColor.LIGHT_PURPLE,
                "Apply an effect to a player for " + EFFECT_COST + " souls", "effects"));
        inventory.setItem(14, menuItem(Material.BEACON, "Beam of light", NamedTextColor.YELLOW,
                "Fire at a player for " + BEAM_COST + " souls", "beam"));
        inventory.setItem(16, menuItem(Material.LIGHTNING_ROD, "Smite", NamedTextColor.GOLD,
                "Strike a player for " + SMITE_COST + " souls", "smite"));
        player.openInventory(inventory);
    }

    private ItemStack menuItem(Material material, String name, NamedTextColor color, String lore, String action) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(Component.text(lore, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(actionKey, PersistentDataType.STRING, action);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof MenuHolder holder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)
                || event.getClickedInventory() != event.getView().getTopInventory()) return;
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;
        String action = clicked.getItemMeta().getPersistentDataContainer().get(actionKey, PersistentDataType.STRING);
        if (action == null) return;

        switch (holder.kind()) {
            case MENU_MAIN -> {
                if (action.equals("teleport")) {
                    awaitingCoordinates.put(player.getUniqueId(), true);
                    player.closeInventory();
                    player.sendMessage(Component.text("Enter x y z in chat (or /cancel).", NamedTextColor.AQUA));
                } else if (action.equals("effects")) {
                    openTargetMenu(player, TARGET_EFFECT);
                } else if (action.equals("beam")) {
                    openTargetMenu(player, TARGET_BEAM);
                } else if (action.equals("smite")) {
                    openTargetMenu(player, TARGET_SMITE);
                }
            }
            case TARGET_EFFECT, TARGET_BEAM, TARGET_SMITE -> {
                if (action.equals("back")) {
                    openMainMenu(player);
                    return;
                }
                String targetText = clicked.getItemMeta().getPersistentDataContainer().get(targetKey, PersistentDataType.STRING);
                if (targetText == null) return;
                UUID targetId;
                try {
                    targetId = UUID.fromString(targetText);
                } catch (IllegalArgumentException ex) {
                    return;
                }
                Player target = Bukkit.getPlayer(targetId);
                if (target == null) {
                    player.sendMessage(Component.text("That player is no longer online.", NamedTextColor.RED));
                    return;
                }
                if (holder.kind().equals(TARGET_EFFECT)) openEffectMenu(player, targetId);
                else if (holder.kind().equals(TARGET_BEAM)) fireLightBeam(player, target);
                else smitePlayer(player, target);
            }
            case MENU_EFFECT -> {
                if (action.equals("back")) {
                    openTargetMenu(player, TARGET_EFFECT);
                    return;
                }
                String effect = clicked.getItemMeta().getPersistentDataContainer().get(effectKey, PersistentDataType.STRING);
                if (effect != null) openLevelMenu(player, holder.targetId(), effect);
            }
            case MENU_LEVEL -> {
                if (action.equals("back")) {
                    openEffectMenu(player, holder.targetId());
                    return;
                }
                Integer level = clicked.getItemMeta().getPersistentDataContainer().get(levelKey, PersistentDataType.INTEGER);
                String effect = clicked.getItemMeta().getPersistentDataContainer().get(effectKey, PersistentDataType.STRING);
                if (level != null && level >= 1 && level <= 3) grantEffect(player, holder.targetId(), effect, level);
            }
            default -> { }
        }
    }

    private void openTargetMenu(Player player, String purpose) {
        Inventory inventory = Bukkit.createInventory(new MenuHolder(purpose, null, null), 54,
                Component.text("Choose a player", NamedTextColor.GOLD));
        int slot = 0;
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (slot >= 45) break;
            ItemStack item = menuItem(Material.PAPER, online.getName(), NamedTextColor.WHITE, "Choose this player", "target");
            ItemMeta meta = item.getItemMeta();
            meta.getPersistentDataContainer().set(targetKey, PersistentDataType.STRING, online.getUniqueId().toString());
            item.setItemMeta(meta);
            inventory.setItem(slot++, item);
        }
        inventory.setItem(49, menuItem(Material.ARROW, "Back", NamedTextColor.GRAY, "Return to the book", "back"));
        player.openInventory(inventory);
    }

    private void openEffectMenu(Player player, UUID targetId) {
        Player target = Bukkit.getPlayer(targetId);
        if (target == null) return;
        Inventory inventory = Bukkit.createInventory(new MenuHolder(MENU_EFFECT, targetId, null), 27,
                Component.text("Effect for " + target.getName(), NamedTextColor.LIGHT_PURPLE));
        int[] slots = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23};
        for (int i = 0; i < EFFECTS.size(); i++) {
            EffectChoice choice = EFFECTS.get(i);
            ItemStack item = menuItem(Material.POTION, choice.name(), NamedTextColor.LIGHT_PURPLE,
                    "Choose effect; duration is 60 seconds", "effect");
            ItemMeta meta = item.getItemMeta();
            meta.getPersistentDataContainer().set(effectKey, PersistentDataType.STRING, choice.key());
            item.setItemMeta(meta);
            inventory.setItem(slots[i], item);
        }
        inventory.setItem(26, menuItem(Material.ARROW, "Back", NamedTextColor.GRAY, "Choose another player", "back"));
        player.openInventory(inventory);
    }

    private void openLevelMenu(Player player, UUID targetId, String effectKeyValue) {
        EffectChoice choice = effectByKey(effectKeyValue);
        if (choice == null) return;
        Player target = Bukkit.getPlayer(targetId);
        if (target == null) return;
        Inventory inventory = Bukkit.createInventory(new MenuHolder(MENU_LEVEL, targetId, effectKeyValue), 27,
                Component.text(choice.name() + " level", NamedTextColor.LIGHT_PURPLE));
        for (int level = 1; level <= 3; level++) {
            ItemStack item = menuItem(Material.EXPERIENCE_BOTTLE, "Level " + level, NamedTextColor.GREEN,
                    "Apply to " + target.getName() + " for " + EFFECT_COST + " souls", "level");
            ItemMeta meta = item.getItemMeta();
            meta.getPersistentDataContainer().set(effectKey, PersistentDataType.STRING, choice.key());
            meta.getPersistentDataContainer().set(levelKey, PersistentDataType.INTEGER, level);
            item.setItemMeta(meta);
            inventory.setItem(10 + level * 2, item);
        }
        inventory.setItem(26, menuItem(Material.ARROW, "Back", NamedTextColor.GRAY, "Choose a different effect", "back"));
        player.openInventory(inventory);
    }

    private EffectChoice effectByKey(String key) {
        if (key == null) return null;
        for (EffectChoice choice : EFFECTS) if (choice.key().equals(key)) return choice;
        return null;
    }

    private void grantEffect(Player payer, UUID targetId, String effectKeyValue, int level) {
        EffectChoice choice = effectByKey(effectKeyValue);
        Player target = Bukkit.getPlayer(targetId);
        if (choice == null || target == null || target.getGameMode() == GameMode.SPECTATOR) {
            payer.sendMessage(Component.text("The chosen player or effect is unavailable.", NamedTextColor.RED));
            return;
        }
        if (!chargeSouls(payer, EFFECT_COST)) return;
        target.addPotionEffect(new PotionEffect(choice.type(), EFFECT_DURATION_TICKS, level - 1, false, true), true);
        payer.closeInventory();
        payer.sendMessage(Component.text("Granted " + choice.name() + " " + level + " to " + target.getName()
                + " for " + EFFECT_COST + " souls.", NamedTextColor.GREEN));
        if (!payer.equals(target)) target.sendMessage(Component.text("Heavens Sorrows granted you " + choice.name()
                + " " + level + " for 60 seconds.", NamedTextColor.LIGHT_PURPLE));
    }

    private void fireLightBeam(Player caster, Player target) {
        if (!isValidTarget(caster, target)) return;
        Location eye = caster.getEyeLocation();
        Location targetPoint = target.getEyeLocation();
        Vector direction = targetPoint.toVector().subtract(eye.toVector());
        double distance = direction.length();
        if (distance < 0.1 || distance > BEAM_RANGE) {
            caster.sendMessage(Component.text("That player must be within " + (int) BEAM_RANGE + " blocks.", NamedTextColor.RED));
            return;
        }
        direction.normalize();
        RayTraceResult blockHit = caster.getWorld().rayTraceBlocks(eye, direction, distance, FluidCollisionMode.NEVER, true);
        if (blockHit != null && blockHit.getHitPosition().distance(eye.toVector()) < distance - 1.0) {
            caster.sendMessage(Component.text("A block obstructs the beam; no souls were spent.", NamedTextColor.RED));
            return;
        }
        if (!chargeSouls(caster, BEAM_COST)) return;

        World world = caster.getWorld();
        Particle.DustOptions white = new Particle.DustOptions(Color.fromRGB(245, 250, 255), 2.0f);
        for (double d = 0; d < distance; d += 0.35) {
            Location point = eye.clone().add(direction.clone().multiply(d));
            world.spawnParticle(Particle.END_ROD, point, 1, 0.02, 0.02, 0.02, 0.0);
            world.spawnParticle(Particle.DUST, point, 2, 0.05, 0.05, 0.05, 0.0, white);
        }
        target.setNoDamageTicks(0);
        target.damage(BEAM_DAMAGE, caster);
        world.playSound(target.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, 1.0f, 1.8f);
        caster.closeInventory();
        caster.sendMessage(Component.text("A beam of light struck " + target.getName() + " (" + BEAM_COST + " souls).", NamedTextColor.YELLOW));
    }

    private void smitePlayer(Player caster, Player target) {
        if (!isValidTarget(caster, target)) return;
        if (!chargeSouls(caster, SMITE_COST)) return;
        target.getWorld().strikeLightning(target.getLocation());
        caster.closeInventory();
        caster.sendMessage(Component.text("You smote " + target.getName() + " for " + SMITE_COST + " souls.", NamedTextColor.GOLD));
    }

    private boolean isValidTarget(Player caster, Player target) {
        if (!caster.getWorld().equals(target.getWorld()) || target.getGameMode() == GameMode.SPECTATOR
                || target.getGameMode() == GameMode.CREATIVE) {
            caster.sendMessage(Component.text("That player can't be targeted right now.", NamedTextColor.RED));
            return false;
        }
        return true;
    }

    @EventHandler
    public void onCoordinateChat(AsyncPlayerChatEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        if (!awaitingCoordinates.containsKey(id)) return;
        event.setCancelled(true);
        String input = event.getMessage();
        Player player = event.getPlayer();
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!awaitingCoordinates.remove(id)) return;
                if (input.equalsIgnoreCase("/cancel") || input.equalsIgnoreCase("cancel")) {
                    player.sendMessage(Component.text("Teleport cancelled; no souls were spent.", NamedTextColor.GRAY));
                    return;
                }
                teleportToCoordinates(player, input);
            }
        }.runTask(plugin);
    }

    private void teleportToCoordinates(Player player, String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length != 3) {
            player.sendMessage(Component.text("Enter exactly three coordinates: x y z. No souls were spent.", NamedTextColor.RED));
            return;
        }
        double x, y, z;
        try {
            x = Double.parseDouble(parts[0]);
            y = Double.parseDouble(parts[1]);
            z = Double.parseDouble(parts[2]);
        } catch (NumberFormatException ex) {
            player.sendMessage(Component.text("Those coordinates are invalid. No souls were spent.", NamedTextColor.RED));
            return;
        }
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
            player.sendMessage(Component.text("Those coordinates are invalid. No souls were spent.", NamedTextColor.RED));
            return;
        }
        World world = player.getWorld();
        if (y < world.getMinHeight() || y + 1 >= world.getMaxHeight()) {
            player.sendMessage(Component.text("That height is outside the world. No souls were spent.", NamedTextColor.RED));
            return;
        }
        Location destination = new Location(world, x, y, z, player.getLocation().getYaw(), player.getLocation().getPitch());
        if (!world.getWorldBorder().isInside(destination) || !destination.getBlock().isPassable()
                || !destination.clone().add(0, 1, 0).getBlock().isPassable()) {
            player.sendMessage(Component.text("That destination is blocked or outside the world border. No souls were spent.", NamedTextColor.RED));
            return;
        }
        if (!chargeSouls(player, TELEPORT_COST)) return;
        player.teleport(destination);
        player.sendMessage(Component.text("Heavens Sorrows carried you to " + (int) x + " " + (int) y + " " + (int) z
                + " for " + TELEPORT_COST + " souls.", NamedTextColor.AQUA));
    }

    private boolean chargeSouls(Player player, int amount) {
        UUID id = player.getUniqueId();
        int balance = souls.getOrDefault(id, 0);
        if (balance < amount) {
            player.sendMessage(Component.text("You need " + amount + " souls, but only have " + balance + ".", NamedTextColor.RED));
            return false;
        }
        souls.put(id, balance - amount);
        try {
            soulsDirtyField.setBoolean(plugin, true);
            saveSoulsMethod.invoke(plugin);
        } catch (ReflectiveOperationException ex) {
            souls.put(id, balance);
            player.sendMessage(Component.text("The soul transaction failed; no souls were spent.", NamedTextColor.RED));
            plugin.getLogger().severe("Unable to save a Heavens Sorrows soul transaction: " + ex.getMessage());
            return false;
        }
        return true;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        awaitingCoordinates.remove(event.getPlayer().getUniqueId());
    }
}
