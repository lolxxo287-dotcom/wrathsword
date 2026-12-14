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
import org.bukkit.inventory.PlayerInventory;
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
import java.util.ArrayList;
import java.util.List;
import org.bukkit.World;
import org.bukkit.entity.Wolf;
import org.bukkit.entity.Mob;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Lightable;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.HeightMap;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Enemy;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Fireball;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Display;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerFishEvent;
import java.util.LinkedHashSet;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.meta.CrossbowMeta;
import java.util.UUID;
import org.bukkit.GameMode;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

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

    // ---- Sloth axe ----
    private static final long SLOTH_SUMMON_COOLDOWN_MS = 60000;   // 60 seconds (right click)
    private static final int SLOTH_MINION_LIFETIME_TICKS = 600;   // zombies last 30 seconds
    private static final long STUN_COOLDOWN_MS = 30000;           // 30 seconds (shift + right click)
    private static final double STUN_RADIUS = 8.0;                // blocks
    private static final int STUN_TICKS = 100;                    // 5 seconds

    // ---- Diligence trident ----
    private static final double DILIGENCE_DASH_SPEED = 1.0;          // blocks per tick while dashing
    private static final int DILIGENCE_DASH_TICKS = 400;             // dash lasts 20 seconds
    private static final long DILIGENCE_DASH_COOLDOWN_MS = 120000;   // 120 seconds (right click)
    private static final double DILIGENCE_HIT_DAMAGE = 6.0;          // 6 HP = 3 hearts
    private static final int DILIGENCE_HIT_INTERVAL_TICKS = 10;      // same target can be hit every 10 ticks
    private static final double DILIGENCE_HIT_RANGE = 2.0;           // how close you must be to hit
    private static final int DILIGENCE_BUFF_TICKS = 1200;            // Speed 3 + Haste 3 for 60 seconds
    private static final long DILIGENCE_BUFF_COOLDOWN_MS = 300000;   // 300 seconds (shift + right click)

    // ---- Gluttony crossbow ----
    private static final double GLUTTONY_BEAM_RANGE = 40.0;            // blocks
    private static final double GLUTTONY_BEAM_DAMAGE = 10.0;           // 10 HP = 5 hearts
    private static final double GLUTTONY_BEAM_WIDTH = 1.75;            // how far around the beam it hits
    private static final long GLUTTONY_BEAM_COOLDOWN_MS = 70000;       // 70 seconds (right click)
    private static final double GLUTTONY_DISARM_RANGE = 30.0;          // blocks
    private static final long GLUTTONY_DISARM_COOLDOWN_MS = 30000;     // 30 seconds (shift + right click)

    // ---- Sins & Virtues (the Games) ----
    private static final String GAMES_HOST = "RyzetheMC";       // the only player who can see/use /games
    private static final int SIN_SPEED_AMP = 1;                 // permanent Speed 2
    private static final int SIN_STRENGTH_AMP = 0;              // permanent Strength 1
    private static final int VIRTUE_REGEN_AMP = 0;              // permanent Regeneration 1
    private static final int VIRTUE_HEALTH_BOOST_AMP = 1;       // permanent Health Boost 2 (+4 hearts)
    private static final int POWER_DURATION_TICKS = 200;        // wings / horns last 10 seconds
    private static final int HORN_STRENGTH_AMP = 2;             // Strength 3 while horned
    private static final long POWER_COOLDOWN_MS = 60000;        // 60 seconds between uses of each power
    private static final long FIREBALL_COOLDOWN_MS = 500;       // shift + left-click while horned

    // ---- Souls ----
    private static final int SOUL_MAX_LEVEL = 5;
    private static final int SOUL_LIMIT = 20000;                // the most souls anyone can hold; reaching it unlocks a final form
    private static final int SOUL_BASE_COST = 25;               // level 1 costs 25 souls, then 50, 100, 200, 400

    // ---- The Demon (boss) ----
    private static final double DEMON_HEALTH = 400.0;           // 200 hearts
    private static final int DEMON_SOULS = 150;                 // every player near the kill gets this many souls
    private static final int DEMON_MINIONS = 6;                 // servants it calls at half health

    // ---- The Seraph (boss) ----
    private static final int SERAPH_DEMON_KILLS = 15;           // demons you must slay to draw it out
    private static final double SERAPH_HEALTH = 600.0;          // 300 hearts (fight mode)
    private static final int SERAPH_SOULS = 300;                // souls for slaying it, on top of Pride
    private static final int SERAPH_SPAWN_DELAY_TICKS = 100;    // it arrives 5 seconds after the 15th demon falls
    private static final int SERAPH_BLESSING_TICKS = 160;       // gift mode: stay near it for 8 seconds
    private static final int SERAPH_TIMEOUT_TICKS = 2400;       // it leaves after 2 minutes if ignored

    // ---- Lust chestplate ----
    private static final double LUST_BASE_HEALTH = 20.0;          // normal max health (10 hearts)
    private static final double LUST_MAX_BONUS_HP = 40.0;         // +20 hearts is the most it can steal
    private static final double LUST_HP_PER_SOUL = 0.5;           // a mob worth 1 soul steals half a point of health

    // ---- Wrath tentacles ----
    private static final int TENTACLE_COUNT = 5;
    private static final double TENTACLE_RANGE = 12.0;               // how far from you they can grab
    private static final int TENTACLE_DURATION_TICKS = 100;          // they last 5 seconds
    private static final double TENTACLE_DAMAGE = 2.0;               // 1 heart every half second while held
    private static final int TENTACLE_HIT_INTERVAL_TICKS = 10;
    private static final long TENTACLE_COOLDOWN_MS = 20000;          // 20 seconds
    private static final double GREAT_TENTACLE_RADIUS = 15.0;        // how far the smash wave travels
    private static final double GREAT_TENTACLE_DAMAGE = 14.0;        // 14 HP = 7 hearts
    private static final long GREAT_TENTACLE_COOLDOWN_MS = 500L * 60_000L;   // 500 minutes

    // ---- Fallen Angel race ----
    private static final int FALLEN_FLIGHT_TICKS = 600;               // fly for 30 seconds
    private static final long FALLEN_FLIGHT_COOLDOWN_MS = 90000;
    private static final int FALLEN_INVIS_TICKS = 800;                // invisible for 40 seconds
    private static final long FALLEN_INVIS_COOLDOWN_MS = 120000;
    private static final int FALLEN_STUN_TICKS = 120;                 // stunned mobs are frozen for 6 seconds
    private static final double FALLEN_STUN_RADIUS = 15.0;
    private static final long FALLEN_STUN_COOLDOWN_MS = 30000;

    // ---- The Fallen Angel (boss) ----
    private static final double FALLEN_HEALTH = 800.0;                // 400 hearts
    private static final int FALLEN_SOULS_KILLER = 400;
    private static final int FALLEN_SOULS_NEAR = 150;
    private static final long FALLEN_RESPAWN_MS = 1_800_000;          // it returns to the tower after 30 minutes

    // ---- The Citadel (structure at 0, 0) ----
    private static final int CITADEL_HALF = 50;                       // 100 blocks wide: x and z from -50 to 49
    private static final int CITADEL_WALL_HEIGHT = 30;                // 30 blocks tall (the tower rises higher)
    private static final int CITADEL_LAYER_PERIOD = 8;                // each underground layer is 8 blocks tall
    private static final int CITADEL_TRIAL_EVERY = 5;                 // a trial chamber on every 5th layer
    private static final int CITADEL_COLUMNS_PER_TICK = 20;           // builds in slices so the server doesn't freeze
    private static final int CITADEL_PLACEMENTS_PER_TICK = 2500;
    private static final int TOWER_RADIUS = 10;
    private static final int TOWER_HEIGHT = 60;                       // height of the boss arena above the courtyard

    // ---- Trials (/trial) ----
    private static final int TRIAL_HALF = 15;                   // chamber is 31x31
    private static final int TRIAL_HEIGHT = 13;                // floor to ceiling
    private static final int TRIAL_BUILD_COLUMNS_PER_TICK = 60;
    private static final int TRIAL_WAVES = 4;
    private static final int TRIAL_FIRST_SIZE = 6;             // enemies in wave 1
    private static final int TRIAL_SIZE_GROWTH = 3;            // extra enemies each wave
    private static final int TRIAL_WAVE_DELAY_SECONDS = 6;
    private static final double TRIAL_TRIGGER_RADIUS = 10.0;   // walk this close to the vault to start the trial
    private static final int TRIAL_ABANDON_SECONDS = 30;       // trial resets if everyone leaves for this long
    private static final long TRIAL_OPEN_MS = 300_000;         // vault stays open 5 minutes
    private static final long TRIAL_COOLDOWN_MS = 600_000;     // then recharges for 10 minutes
    private static final int TRIAL_RANDOM_MIN = 200;           // random trials appear this far from world spawn...
    private static final int TRIAL_RANDOM_MAX = 1200;          // ...and no farther than this

    // ---- Events (/events) ----
    private static final int ARENA_RADIUS = 50;                // arena is 100 blocks across
    private static final int ARENA_WALL_HEIGHT = 30;           // wall height at the edge
    private static final double ARENA_DOME_SLOPE = 0.4;        // roof rises to 50 blocks tall in the middle
    private static final int ARENA_SNAPSHOT_TOP = 52;          // how high above the floor the arena is saved/restored
    private static final int BUILD_COLUMNS_PER_TICK = 40;      // builds in pieces so the server doesn't lag
    private static final int RESTORE_COLUMNS_PER_TICK = 30;
    private static final double WAVE_SPAWN_MIN = 22.0;         // enemies spawn this far from the pedestal...
    private static final double WAVE_SPAWN_RANGE = 12.0;       // ...plus up to this much more
    private static final int EVENT_WAVES = 5;
    private static final int WAVE_FIRST_SIZE = 10;             // enemies in wave 1
    private static final int WAVE_SIZE_GROWTH = 5;             // extra enemies each wave
    private static final int WAVE_DELAY_SECONDS = 8;           // pause between waves
    private static final int FINAL_WAVE_RAVAGERS = 2;          // extra heavy hitters in the last wave
    private static final Set<EntityType> ARMORABLE_MOBS = Set.of(
            EntityType.HUSK, EntityType.VINDICATOR, EntityType.PILLAGER, EntityType.WITHER_SKELETON,
            EntityType.ZOMBIE, EntityType.SKELETON);
    private static final int ARENA_RESTORE_DELAY_TICKS = 600;  // arena collapses 30 seconds after someone claims
    private static final List<String> EVENT_WEAPONS = List.of(
            "wrath", "patience", "sloth", "diligence", "envy",
            "charity", "gluttony", "greed", "temperance", "pride");

    // ---- Dogs fishing rod ----
    private static final int DOG_COUNT = 50;
    private static final int DOG_STRENGTH_AMP = 1;   // Strength 2
    private static final int DOG_SPEED_AMP = 1;      // Speed 2

    // ---- Pride helmet ----
    private static final int PRIDE_STRENGTH_AMP = 1;          // Strength 2
    private static final double PRIDE_GLOW_RANGE = 30.0;      // players this close get highlighted (for the wearer only)
    private static final double PRIDE_LOOK_RANGE = 40.0;      // how far you can "look at" something
    private static final int PRIDE_LOOK_TICKS = 200;          // look at something for 10 seconds to curse it
    private static final int PRIDE_CHECK_TICKS = 5;           // how often Pride updates

    // ---- Temperance scythe ----
    private static final double TEMPERANCE_BASE_MULTIPLIER = 9.0;     // base hit damage: 9 HP (4.5 hearts) at full charge
    private static final double TEMPERANCE_CRIT_CHANCE = 0.5;         // 50% chance on hit
    private static final double TEMPERANCE_CRIT_MULTIPLIER = 3.0;     // 3x damage
    private static final double WAVE_DAMAGE = 16.0;                   // 16 HP = 8 hearts
    private static final double WAVE_RANGE = 20.0;                    // how far the wave travels
    private static final double WAVE_HALF_WIDTH = 3.0;                // wave is 6 blocks wide
    private static final long WAVE_COOLDOWN_MS = 100000;              // 100 seconds (right click)
    private static final int PILLAR_COUNT = 10;
    private static final double PILLAR_DISTANCE = 5.0;                // blocks from the player (tight ring, no gaps)
    private static final double PILLAR_RADIUS = 1.7;                  // how wide each beam hits (beams overlap)
    private static final double PILLAR_HEIGHT = 12.0;
    private static final double PILLAR_DAMAGE = 10.0;                 // 10 HP = 5 hearts
    private static final int PILLAR_DAMAGE_INTERVAL_TICKS = 10;       // damage every 10 ticks
    private static final int PILLAR_DURATION_TICKS = 200;             // pillars last 10 seconds
    private static final long PILLAR_COOLDOWN_MS = 60000;             // 60 seconds (shift + right click)

    // ---- Greed crossbow ----
    private static final double GREED_BEAM_DAMAGE = 10.0;          // 10 HP = 5 hearts
    private static final double GREED_BEAM_RANGE = 50.0;           // blocks
    private static final double GREED_BEAM_THICKNESS = 1.5;        // how wide the beam is
    private static final long GREED_BEAM_COOLDOWN_MS = 70000;      // 70 seconds (right click)
    private static final double GREED_DISARM_RANGE = 40.0;         // shift + right click targeting range
    private static final long GREED_DISARM_COOLDOWN_MS = 20000;    // 20 seconds (shift + right click)
    private static final int GREED_PICKUP_DELAY_TICKS = 60;        // dropped item can't be picked up for 3 seconds

    // ---- Charity shield ----
    private static final int CHARITY_ABSORPTION_AMP = 6;   // Absorption 7 (amplifier is level - 1)
    private static final int CHARITY_RESISTANCE_AMP = 1;   // Resistance 2

    // ---- Envy spear ----
    private static final double ENVY_EXPLOSION_DAMAGE = 14.0;         // 14 HP = 7 hearts
    private static final double ENVY_EXPLOSION_RADIUS = 3.0;          // blocks around the hit target
    private static final long ENVY_EXPLOSION_COOLDOWN_MS = 100000;    // 100 seconds (on hit)
    private static final double ENVY_CURSE_RANGE = 30.0;              // how far you can target (shift + right click)
    private static final int ENVY_CURSE_TICKS = 200;                  // Slowness 3 + Wither 4 for 10 seconds
    private static final long ENVY_CURSE_COOLDOWN_MS = 30000;         // 30 seconds

    private NamespacedKey wrathKey;
    private NamespacedKey envyKey;
    private NamespacedKey charityKey;
    private NamespacedKey greedKey;
    private NamespacedKey temperanceKey;
    private NamespacedKey prideKey;
    private NamespacedKey dogsKey;

    private record Theme(Material floor, Material floorAlt, Material wall, Material pillar, Material light,
                         NamedTextColor color, EntityType[] mobs) {}

    private static class ArenaEvent {
        String key;
        String name;
        Theme theme;
        ItemStack reward;
        World world;
        int cx, cy, cz;                       // cy is the floor level
        final List<int[]> savedColumns = new ArrayList<>();       // {dx, dz}
        final List<BlockData[]> savedData = new ArrayList<>();    // the blocks in each column
        final List<BlockState> savedStates = new ArrayList<>();   // blocks with contents (chests, signs...)
        final Set<Block> protectedBlocks = new HashSet<>();
        Block pedestalTop;
        ItemDisplay display;
        final Set<UUID> mobs = new HashSet<>();
        int wave = 0;
        boolean waveActive = false;
        int countdown = 3;
        boolean unlocked = false;
        boolean ended = false;
        boolean restored = false;
        BukkitTask task;
        BukkitTask buildTask;
        UUID starterId;
    }

    private ArenaEvent activeEvent = null;

    private boolean gamesActive = false;
    private final Map<UUID, String> powers = new HashMap<>();   // SIN, VIRTUE or ARCHANGEL
    private final Set<UUID> powerActive = new HashSet<>();
    private final Map<UUID, Long> wingCooldowns = new HashMap<>();
    private final Map<UUID, Long> hornCooldowns = new HashMap<>();
    private final Map<UUID, Long> fireballCooldowns = new HashMap<>();
    private final Map<UUID, BukkitTask> wingTasks = new HashMap<>();
    private final Map<UUID, BukkitTask> hornTasks = new HashMap<>();
    private final Map<UUID, Boolean> wingHadFlight = new HashMap<>();

    private enum TrialState { IDLE, ACTIVE, COMPLETE, COOLDOWN }

    private static class TrialSite {
        String type;                           // "SIN" or "VIRTUE"
        World world;
        int cx, cy, cz;                        // cy is the floor level
        TrialState state = TrialState.IDLE;
        int wave = 0;
        boolean waveActive = false;
        int countdown = 3;
        int emptySeconds = 0;
        long stateUntil = 0;
        final Set<UUID> mobs = new HashSet<>();
        final Set<Block> pedestal = new HashSet<>();
        Block vaultBlock;
        ItemDisplay display;
        int height = TRIAL_HEIGHT;          // floor to ceiling
    }

    private final List<TrialSite> trials = new ArrayList<>();
    private boolean trialBuilding = false;
    private NamespacedKey trialKey;

    private final Map<UUID, Integer> souls = new HashMap<>();
    private final Map<UUID, Integer> enhanceLevels = new HashMap<>();
    private boolean soulsDirty = false;
    private NamespacedKey demonKey;
    private NamespacedKey soulKey;          // marks an echo shard and holds its soul value
    private NamespacedKey lustKey;
    private final Map<UUID, Double> lustBonus = new HashMap<>();   // stolen health, in HP (2 per heart)
    private final Set<UUID> lustActive = new HashSet<>();
    private NamespacedKey soulDropKey;      // who a dropped soul belongs to, and when it dropped
    private final List<BossBar> demonBars = new ArrayList<>();

    private final Map<UUID, Integer> kills = new HashMap<>();
    private final Set<UUID> formUnlocked = new HashSet<>();               // reached the soul limit
    private final Map<UUID, String> archangelPick = new HashMap<>();      // DEMON or SERAPH
    private final Set<UUID> hudOff = new HashSet<>();
    private final Map<UUID, Long> hudPause = new HashMap<>();
    private int formTick = 0;

    private static class SeraphState {
        UUID owner;
        String mode;               // "GIFT" or "FIGHT"
        LivingEntity entity;
        BossBar bar;
        int ritual = 0;            // gift mode progress
        int idle = 0;              // how long it has been waiting
        boolean phaseTwo = false;
        AngelModel model;
    }

    private NamespacedKey seraphKey;
    private final Map<UUID, Integer> demonKills = new HashMap<>();
    private final Map<UUID, SeraphState> seraphs = new HashMap<>();
    private final Set<UUID> seraphPending = new HashSet<>();

    private record Placement(int x, int y, int z, Material material, BlockFace face) {}

    private NamespacedKey fallenKey;
    private LivingEntity fallenBoss;
    private long fallenNextSpawn = 0;
    private boolean citadelBuilt = false;
    private boolean citadelBuilding = false;
    private World citadelWorld;
    private int citadelY0 = 0;
    private int citadelLayers = 0;
    private final Map<UUID, Long> fallenFlightCooldowns = new HashMap<>();
    private final Map<UUID, Long> fallenInvisCooldowns = new HashMap<>();
    private final Map<UUID, Long> fallenStunCooldowns = new HashMap<>();
    private final Map<UUID, BukkitTask> invisTasks = new HashMap<>();
    private final Map<UUID, Long> tentacleCooldowns = new HashMap<>();
    private final Map<UUID, Long> greatTentacleCooldowns = new HashMap<>();

    private static class Tentacle {
        Location root;
        LivingEntity target;
        double phase;
        int born = 0;
        Chain chain;
    }
    private final Set<UUID> prideActive = new HashSet<>();
    private final Map<UUID, UUID> lookTargets = new HashMap<>();
    private final Map<UUID, Integer> lookTicks = new HashMap<>();
    private boolean inTemperanceDamage = false;
    private final Map<UUID, Long> waveCooldowns = new HashMap<>();
    private final Map<UUID, Long> pillarCooldowns = new HashMap<>();
    private final Map<UUID, Long> greedCooldowns = new HashMap<>();
    private final Map<UUID, Long> greedDisarmCooldowns = new HashMap<>();
    private NamespacedKey gluttonyKey;
    private final Map<UUID, Long> gluttonyBeamCooldowns = new HashMap<>();
    private final Map<UUID, Long> gluttonyDisarmCooldowns = new HashMap<>();
    private final Set<UUID> charityActive = new HashSet<>();
    private Material envyMaterial = Material.TRIDENT;   // becomes a Netherite Spear on servers that have spears
    private boolean inEnvyExplosion = false;
    private final Map<UUID, Long> envyCooldowns = new HashMap<>();
    private final Map<UUID, Long> curseCooldowns = new HashMap<>();
    private NamespacedKey diligenceKey;
    private NamespacedKey slothKey;
    private NamespacedKey minionKey;
    private NamespacedKey patienceKey;
    private final Map<UUID, Long> launchCooldowns = new HashMap<>();
    private final Map<UUID, Long> dashCooldowns = new HashMap<>();
    private final Set<UUID> noFall = new HashSet<>();
    private final Map<UUID, Long> tridentDashCooldowns = new HashMap<>();
    private final Map<UUID, Long> tridentBuffCooldowns = new HashMap<>();
    private final Map<UUID, BukkitTask> tridentDashes = new HashMap<>();
    private final Map<UUID, Boolean> tridentHadFlight = new HashMap<>();
    private final Map<UUID, Long> summonCooldowns = new HashMap<>();
    private final Map<UUID, Long> stunCooldowns = new HashMap<>();
    private final Map<UUID, List<Zombie>> minions = new HashMap<>();
    private final Map<UUID, BukkitTask> minionTasks = new HashMap<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private final Map<UUID, Long> ringCooldowns = new HashMap<>();
    private final Map<UUID, BukkitTask> rings = new HashMap<>();

    @Override
    public void onEnable() {
        wrathKey = new NamespacedKey(this, "wrath_sword");
        patienceKey = new NamespacedKey(this, "patience_mace");
        slothKey = new NamespacedKey(this, "sloth_axe");
        diligenceKey = new NamespacedKey(this, "diligence_trident");
        envyKey = new NamespacedKey(this, "envy_spear");
        Material spear = Material.matchMaterial("NETHERITE_SPEAR");
        envyMaterial = spear != null ? spear : Material.TRIDENT;
        charityKey = new NamespacedKey(this, "charity_shield");
        greedKey = new NamespacedKey(this, "greed_crossbow");
        temperanceKey = new NamespacedKey(this, "temperance_scythe");
        prideKey = new NamespacedKey(this, "pride_helmet");
        dogsKey = new NamespacedKey(this, "dogs_rod");
        loadGames();
        trialKey = new NamespacedKey(this, "trial_display");
        demonKey = new NamespacedKey(this, "demon");
        soulKey = new NamespacedKey(this, "soul_value");
        lustKey = new NamespacedKey(this, "lust_chestplate");
        getServer().getScheduler().runTaskTimer(this, this::tickLust, 10L, 10L);
        soulDropKey = new NamespacedKey(this, "soul_drop");
        seraphKey = new NamespacedKey(this, "seraph");
        fallenKey = new NamespacedKey(this, "fallen_angel");
        loadCitadel();
        getServer().getScheduler().runTaskTimer(this, this::tickCitadel, 20L, 20L);
        loadSouls();
        getServer().getScheduler().runTaskTimer(this, this::tickHud, 20L, 20L);
        getServer().getScheduler().runTaskTimer(this, this::tickForms, 4L, 4L);
        getServer().getScheduler().runTaskTimer(this, () -> {
            if (soulsDirty) saveSouls();
        }, 600L, 600L);
        loadTrials();
        getServer().getScheduler().runTaskTimer(this, this::tickTrials, 20L, 20L);
        getServer().getScheduler().runTaskTimer(this, this::tickPowers, 5L, 5L);
        getServer().getOnlinePlayers().forEach(this::grantHostPermission);
        getServer().getScheduler().runTaskTimer(this, this::tickPride, PRIDE_CHECK_TICKS, PRIDE_CHECK_TICKS);
        gluttonyKey = new NamespacedKey(this, "gluttony_crossbow");
        getServer().getScheduler().runTaskTimer(this, this::tickCharity, 5L, 5L);
        minionKey = new NamespacedKey(this, "sloth_minion");
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("WrathSword enabled.");
    }

    @Override
    public void onDisable() {
        rings.values().forEach(BukkitTask::cancel);
        rings.clear();
        new ArrayList<>(minions.keySet()).forEach(this::removeMinions);
        new ArrayList<>(tridentDashes.keySet()).forEach(this::stopTridentDash);
        getServer().getOnlinePlayers().forEach(this::removeCharity);
        getServer().getOnlinePlayers().forEach(this::removePride);
        if (activeEvent != null) restoreArenaNow(activeEvent);
        new ArrayList<>(wingTasks.keySet()).forEach(this::endWings);
        new ArrayList<>(hornTasks.keySet()).forEach(this::endHorns);
        trials.forEach(this::removeTrialMobs);
        saveSouls();
        for (Player pl : getServer().getOnlinePlayers()) {
            if (lustActive.remove(pl.getUniqueId())) setBaseHealth(pl, LUST_BASE_HEALTH);
        }
        demonBars.forEach(BossBar::removeAll);
        demonBars.clear();
        new ArrayList<>(seraphs.keySet()).forEach(this::endSeraph);
        new ArrayList<>(invisTasks.keySet()).forEach(this::endInvis);
        if (fallenBoss != null && fallenBoss.isValid()) fallenBoss.remove();
        clearAllDisplays();
    }

    private ItemStack createWrath() {
        ItemStack sword = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = sword.getItemMeta();
        applyItemModel(meta, "wrath");
        meta.displayName(Component.text("Wrath", NamedTextColor.DARK_RED)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.List.of(
                Component.text("Right-click: fire a beam of rage", NamedTextColor.RED)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Shift + right-click: summon 5 grasping tentacles", NamedTextColor.RED)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("F: the Great Tentacle smashes the ground", NamedTextColor.RED)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Sprint + right-click: summon a ring of wrath", NamedTextColor.RED)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(wrathKey, PersistentDataType.BYTE, (byte) 1);
        sword.setItemMeta(meta);
        return sword;
    }

    private ItemStack createPatience() {
        ItemStack mace = new ItemStack(Material.MACE);
        ItemMeta meta = mace.getItemMeta();
        applyItemModel(meta, "patience");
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

    private ItemStack createDogsRod() {
        ItemStack rod = new ItemStack(Material.FISHING_ROD);
        ItemMeta meta = rod.getItemMeta();
        applyItemModel(meta, "dogs");
        meta.displayName(Component.text("Dogs", NamedTextColor.GREEN)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.List.of(
                Component.text("Use: summon 50 armored dogs", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Use again: call your dogs back to you", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Shift + use: send your dogs away", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(dogsKey, PersistentDataType.BYTE, (byte) 1);
        rod.setItemMeta(meta);
        return rod;
    }

    private boolean isDogsRod(ItemStack item) {
        if (item == null || item.getType() != Material.FISHING_ROD || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(dogsKey, PersistentDataType.BYTE);
    }

    private ItemStack createPride() {
        ItemStack helmet = new ItemStack(Material.NETHERITE_HELMET);
        ItemMeta meta = helmet.getItemMeta();
        applyItemModel(meta, "pride");
        meta.displayName(Component.text("Pride", NamedTextColor.LIGHT_PURPLE)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.List.of(
                Component.text("While worn: Strength 2", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Nearby players are highlighted (only you see it)", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Look at something for 10 seconds to curse it", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(prideKey, PersistentDataType.BYTE, (byte) 1);
        helmet.setItemMeta(meta);
        return helmet;
    }

    private boolean isPride(ItemStack item) {
        if (item == null || item.getType() != Material.NETHERITE_HELMET || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(prideKey, PersistentDataType.BYTE);
    }

    private ItemStack createTemperance() {
        ItemStack scythe = new ItemStack(Material.NETHERITE_HOE);
        ItemMeta meta = scythe.getItemMeta();
        applyItemModel(meta, "temperance");
        meta.displayName(Component.text("Temperance", NamedTextColor.BLUE)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.List.of(
                Component.text("Hit: 50% chance to deal 3x damage", NamedTextColor.AQUA)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Right-click: send a wave of water", NamedTextColor.AQUA)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Shift + right-click: summon 10 pillars of beams", NamedTextColor.AQUA)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(temperanceKey, PersistentDataType.BYTE, (byte) 1);
        scythe.setItemMeta(meta);
        return scythe;
    }

    private boolean isTemperance(ItemStack item) {
        if (item == null || item.getType() != Material.NETHERITE_HOE || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(temperanceKey, PersistentDataType.BYTE);
    }

    private ItemStack createGreed() {
        ItemStack crossbow = new ItemStack(Material.CROSSBOW);
        ItemMeta meta = crossbow.getItemMeta();
        applyItemModel(meta, "greed");
        meta.displayName(Component.text("Greed", NamedTextColor.GOLD)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.List.of(
                Component.text("Loaded + right-click: fire a thick golden beam", NamedTextColor.YELLOW)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Loaded + shift + right-click: make a player drop their item", NamedTextColor.YELLOW)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(greedKey, PersistentDataType.BYTE, (byte) 1);
        crossbow.setItemMeta(meta);
        return crossbow;
    }

    private boolean isGreed(ItemStack item) {
        if (item == null || item.getType() != Material.CROSSBOW || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(greedKey, PersistentDataType.BYTE);
    }

    private ItemStack createCharity() {
        ItemStack shield = new ItemStack(Material.SHIELD);
        ItemMeta meta = shield.getItemMeta();
        applyItemModel(meta, "charity");
        meta.displayName(Component.text("Charity", NamedTextColor.WHITE)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.List.of(
                Component.text("While held: Absorption 7 and Resistance 2", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(charityKey, PersistentDataType.BYTE, (byte) 1);
        shield.setItemMeta(meta);
        return shield;
    }

    private boolean isCharity(ItemStack item) {
        if (item == null || item.getType() != Material.SHIELD || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(charityKey, PersistentDataType.BYTE);
    }

    private ItemStack createGluttony() {
        ItemStack crossbow = new ItemStack(Material.CROSSBOW);
        ItemMeta meta = crossbow.getItemMeta();
        applyItemModel(meta, "gluttony");
        meta.displayName(Component.text("Gluttony", NamedTextColor.YELLOW)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.List.of(
                Component.text("Right-click (loaded): fire a thick beam", NamedTextColor.GOLD)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Shift + right-click (loaded): disarm a player", NamedTextColor.GOLD)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(gluttonyKey, PersistentDataType.BYTE, (byte) 1);
        crossbow.setItemMeta(meta);
        return crossbow;
    }

    private boolean isGluttony(ItemStack item) {
        if (item == null || item.getType() != Material.CROSSBOW || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(gluttonyKey, PersistentDataType.BYTE);
    }

    private boolean isLoadedWithArrow(ItemStack crossbow) {
        if (!(crossbow.getItemMeta() instanceof CrossbowMeta cm) || !cm.hasChargedProjectiles()) return false;
        for (ItemStack projectile : cm.getChargedProjectiles()) {
            Material m = projectile.getType();
            if (m == Material.ARROW || m == Material.SPECTRAL_ARROW || m == Material.TIPPED_ARROW) return true;
        }
        return false;
    }

    private ItemStack createEnvy() {
        ItemStack spear = new ItemStack(envyMaterial);
        ItemMeta meta = spear.getItemMeta();
        applyItemModel(meta, "envy");
        meta.displayName(Component.text("Envy", NamedTextColor.DARK_PURPLE)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.List.of(
                Component.text("Hit an enemy: cause an explosion", NamedTextColor.LIGHT_PURPLE)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Shift + right-click: curse what you look at", NamedTextColor.LIGHT_PURPLE)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(envyKey, PersistentDataType.BYTE, (byte) 1);
        spear.setItemMeta(meta);
        return spear;
    }

    private boolean isEnvy(ItemStack item) {
        if (item == null || item.getType() != envyMaterial || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(envyKey, PersistentDataType.BYTE);
    }

    private void clearCooldowns(UUID id) {
        cooldowns.remove(id);              // Wrath beam
        ringCooldowns.remove(id);          // Wrath ring
        launchCooldowns.remove(id);        // Patience launch
        dashCooldowns.remove(id);          // Patience dash
        summonCooldowns.remove(id);        // Sloth summon
        stunCooldowns.remove(id);          // Sloth stun
        tridentDashCooldowns.remove(id);   // Diligence dash
        tridentBuffCooldowns.remove(id);   // Diligence boost
        envyCooldowns.remove(id);          // Envy explosion
        curseCooldowns.remove(id);         // Envy curse
        greedCooldowns.remove(id);         // Greed beam
        greedDisarmCooldowns.remove(id);   // Greed disarm
        waveCooldowns.remove(id);          // Temperance wave
        pillarCooldowns.remove(id);        // Temperance pillars
        wingCooldowns.remove(id);          // Virtue wings
        hornCooldowns.remove(id);          // Sin horns
        fallenFlightCooldowns.remove(id);  // Fallen Angel flight
        fallenInvisCooldowns.remove(id);   // Fallen Angel invisibility
        fallenStunCooldowns.remove(id);    // Fallen Angel stun
        tentacleCooldowns.remove(id);      // Wrath tentacles
        greatTentacleCooldowns.remove(id); // Wrath great tentacle
        gluttonyBeamCooldowns.remove(id);  // Gluttony beam
        gluttonyDisarmCooldowns.remove(id); // Gluttony disarm
    }

    private ItemStack createDiligence() {
        ItemStack trident = new ItemStack(Material.TRIDENT);
        ItemMeta meta = trident.getItemMeta();
        applyItemModel(meta, "diligence");
        meta.displayName(Component.text("Diligence", NamedTextColor.GOLD)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.List.of(
                Component.text("Right-click: dash where you look", NamedTextColor.YELLOW)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Shift + right-click: Speed 3 and Haste 3", NamedTextColor.YELLOW)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(diligenceKey, PersistentDataType.BYTE, (byte) 1);
        trident.setItemMeta(meta);
        return trident;
    }

    private boolean isDiligence(ItemStack item) {
        if (item == null || item.getType() != Material.TRIDENT || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(diligenceKey, PersistentDataType.BYTE);
    }

    private ItemStack createSloth() {
        ItemStack axe = new ItemStack(Material.NETHERITE_AXE);
        ItemMeta meta = axe.getItemMeta();
        applyItemModel(meta, "sloth");
        meta.displayName(Component.text("Sloth", NamedTextColor.DARK_GREEN)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.List.of(
                Component.text("Right-click: summon 3 netherite zombies", NamedTextColor.GREEN)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Shift + right-click: stun everything nearby", NamedTextColor.GREEN)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(slothKey, PersistentDataType.BYTE, (byte) 1);
        axe.setItemMeta(meta);
        return axe;
    }

    private boolean isSloth(ItemStack item) {
        if (item == null || item.getType() != Material.NETHERITE_AXE || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(slothKey, PersistentDataType.BYTE);
    }

    private boolean isMinion(Entity e) {
        return e.getPersistentDataContainer().has(minionKey, PersistentDataType.STRING);
    }

    private boolean isWrath(ItemStack item) {
        if (item == null || item.getType() != Material.NETHERITE_SWORD || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(wrathKey, PersistentDataType.BYTE);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (cmd.getName().equalsIgnoreCase("souls")) {
            handleSouls(sender, args);
            return true;
        }
        if (cmd.getName().equalsIgnoreCase("wrathpack")) {
            handleWrathPack(sender, args);
            return true;
        }
        if (cmd.getName().equalsIgnoreCase("structure")) {
            handleStructure(sender, args);
            return true;
        }
        if (cmd.getName().equalsIgnoreCase("fallenangel")) {
            handleFallenAngel(sender, args);
            return true;
        }
        if (cmd.getName().equalsIgnoreCase("seraph")) {
            handleSeraph(sender, args);
            return true;
        }
        if (cmd.getName().equalsIgnoreCase("demon")) {
            if (!(sender instanceof Player p)) {
                sender.sendMessage("Only players can summon the Demon.");
                return true;
            }
            Vector ahead = p.getLocation().getDirection().setY(0);
            if (ahead.lengthSquared() < 0.001) ahead = new Vector(0, 0, 1);
            Location spot = p.getLocation().add(ahead.normalize().multiply(8));
            if (!spot.getBlock().isPassable() || !spot.clone().add(0, 1, 0).getBlock().isPassable()) {
                spot = p.getLocation();
            }
            spawnDemon(spot, null);
            p.sendMessage(Component.text("You summoned the Demon.", NamedTextColor.DARK_RED));
            return true;
        }
        if (cmd.getName().equalsIgnoreCase("trial")) {
            handleTrial(sender, args);
            return true;
        }
        if (cmd.getName().equalsIgnoreCase("games")) {
            // Hidden command: only RyzetheMC. Everyone else is told it doesn't exist.
            if (!(sender instanceof Player host) || !host.getName().equalsIgnoreCase(GAMES_HOST)) {
                sender.sendMessage(Component.text("Unknown command. Type \"/help\" for help."));
                return true;
            }
            handleGames(host, args);
            return true;
        }
        if (cmd.getName().equalsIgnoreCase("archangel")) {
            handleArchangel(sender, args);
            return true;
        }
        if (cmd.getName().equalsIgnoreCase("announce")) {
            if (args.length == 0) {
                sender.sendMessage(Component.text("Usage: /announce <message>", NamedTextColor.RED));
                return true;
            }
            announce(String.join(" ", args));
            return true;
        }
        if (cmd.getName().equalsIgnoreCase("events")) {
            handleEventsCommand(sender, args);
            return true;
        }
        if (cmd.getName().equalsIgnoreCase("clearcooldowns")) {
            Player target;
            if (args.length > 0) {
                target = getServer().getPlayerExact(args[0]);
                if (target == null) {
                    sender.sendMessage(Component.text("Player not found: " + args[0], NamedTextColor.RED));
                    return true;
                }
            } else if (sender instanceof Player self) {
                target = self;
            } else {
                sender.sendMessage("Usage: /clearcooldowns <player>");
                return true;
            }
            clearCooldowns(target.getUniqueId());
            target.sendMessage(Component.text("Your weapon cooldowns were cleared.", NamedTextColor.GREEN));
            if (!sender.equals(target)) {
                sender.sendMessage(Component.text("Cleared weapon cooldowns for " + target.getName() + ".", NamedTextColor.GREEN));
            }
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (cmd.getName().equalsIgnoreCase("sinners")) {
            Map<Integer, ItemStack> leftover = player.getInventory().addItem(
                    createWrath(), createPatience(), createSloth(), createDiligence(), createEnvy(), createCharity(), createGluttony(), createGreed(), createTemperance(), createPride(), createLust());
            // If the inventory is full, drop whatever didn't fit at your feet
            leftover.values().forEach(i -> player.getWorld().dropItemNaturally(player.getLocation(), i));
            player.sendMessage(Component.text("You have received all eleven sinner items.", NamedTextColor.DARK_RED));
        } else if (cmd.getName().equalsIgnoreCase("patience")) {
            player.getInventory().addItem(createPatience());
            player.sendMessage(Component.text("You have received Patience.", NamedTextColor.AQUA));
        } else if (cmd.getName().equalsIgnoreCase("gluttony")) {
            player.getInventory().addItem(createGluttony());
            player.sendMessage(Component.text("You have received Gluttony.", NamedTextColor.YELLOW));
        } else if (cmd.getName().equalsIgnoreCase("dogs")) {
            player.getInventory().addItem(createDogsRod());
            player.sendMessage(Component.text("You have received the Dogs rod.", NamedTextColor.GREEN));
        } else if (cmd.getName().equalsIgnoreCase("pride")) {
            player.getInventory().addItem(createPride());
            player.sendMessage(Component.text("You have received Pride.", NamedTextColor.LIGHT_PURPLE));
        } else if (cmd.getName().equalsIgnoreCase("temperance")) {
            player.getInventory().addItem(createTemperance());
            player.sendMessage(Component.text("You have received Temperance.", NamedTextColor.BLUE));
        } else if (cmd.getName().equalsIgnoreCase("lust")) {
            player.getInventory().addItem(createLust());
            player.sendMessage(Component.text("You have received Lust.", TextColor.color(255, 79, 163)));
        } else if (cmd.getName().equalsIgnoreCase("greed")) {
            player.getInventory().addItem(createGreed());
            player.sendMessage(Component.text("You have received Greed.", NamedTextColor.GOLD));
        } else if (cmd.getName().equalsIgnoreCase("charity")) {
            player.getInventory().addItem(createCharity());
            player.sendMessage(Component.text("You have received Charity.", NamedTextColor.WHITE));
        } else if (cmd.getName().equalsIgnoreCase("envy")) {
            player.getInventory().addItem(createEnvy());
            player.sendMessage(Component.text("You have received Envy.", NamedTextColor.DARK_PURPLE));
        } else if (cmd.getName().equalsIgnoreCase("diligence")) {
            player.getInventory().addItem(createDiligence());
            player.sendMessage(Component.text("You have received Diligence.", NamedTextColor.GOLD));
        } else if (cmd.getName().equalsIgnoreCase("sloth")) {
            player.getInventory().addItem(createSloth());
            player.sendMessage(Component.text("You have received Sloth.", NamedTextColor.DARK_GREEN));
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
        if (isDogsRod(held)) {
            event.setCancelled(true); // stops the bobber from being cast
            if (player.isSneaking()) {
                dismissDogs(player);
            } else {
                useDogsRod(player);
            }
            return;
        }
        if (isTemperance(held)) {
            event.setCancelled(true); // stops the hoe from tilling soil
            if (player.isSneaking()) {
                beamPillars(player);
            } else {
                waterWave(player);
            }
            return;
        }
        if (isGreed(held)) {
            // Only take over the click when the crossbow is loaded; otherwise let it load normally
            if (isLoadedWithArrow(held)) {
                event.setCancelled(true); // stops the normal arrow from firing
                if (player.isSneaking()) {
                    greedDisarm(player);
                } else {
                    greedBeam(player);
                }
            }
            return;
        }
        if (isGluttony(held)) {
            if (!isLoadedWithArrow(held)) return;   // not loaded: let the player load it normally
            event.setCancelled(true);               // loaded: stop the normal arrow shot
            if (player.isSneaking()) {
                gluttonyDisarm(player, held);
            } else {
                fireGluttonyBeam(player, held);
            }
            return;
        }
        if (isEnvy(held)) {
            event.setCancelled(true); // stops a trident from being thrown
            if (player.isSneaking()) {
                curse(player);
            }
            return;
        }
        if (isDiligence(held)) {
            event.setCancelled(true); // stops the trident from being thrown
            if (player.isSneaking()) {
                tridentBuff(player);
            } else {
                startTridentDash(player);
            }
            return;
        }
        if (isSloth(held)) {
            if (player.isSneaking()) {
                stun(player);
            } else {
                summonZombies(player);
            }
            return;
        }
        if (!isWrath(held)) return;

        if (player.isSneaking()) {          // Shift + right-click: tentacles
            wrathTentacles(player);
            return;
        }
        if (player.isSprinting()) {         // Sprint + right-click: the ring (moved here)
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
        summonCooldowns.remove(id);
        stunCooldowns.remove(id);
        tridentDashCooldowns.remove(id);
        tridentBuffCooldowns.remove(id);
        envyCooldowns.remove(id);
        curseCooldowns.remove(id);
        stopTridentDash(id);
        gluttonyBeamCooldowns.remove(id);
        gluttonyDisarmCooldowns.remove(id);
        charityActive.remove(id);
        removeCharity(event.getPlayer());
        greedCooldowns.remove(id);
        greedDisarmCooldowns.remove(id);
        waveCooldowns.remove(id);
        pillarCooldowns.remove(id);
        prideActive.remove(id);
        lookTargets.remove(id);
        lookTicks.remove(id);
        removePride(event.getPlayer());
        endWings(id);
        endHorns(id);
        endSeraph(id);
        seraphPending.remove(id);
        hudPause.remove(id);
        if (lustActive.remove(id)) setBaseHealth(event.getPlayer(), LUST_BASE_HEALTH);
        endInvis(id);
        fallenFlightCooldowns.remove(id);
        fallenInvisCooldowns.remove(id);
        fallenStunCooldowns.remove(id);
        tentacleCooldowns.remove(id);
        greatTentacleCooldowns.remove(id);
        wingCooldowns.remove(id);
        hornCooldowns.remove(id);
        fireballCooldowns.remove(id);
        removeMinions(id);
        noFall.remove(id);
        BukkitTask task = rings.remove(id);
        if (task != null) task.cancel();
        removeRingBlocks(id);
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
        hudPause.put(player.getUniqueId(), System.currentTimeMillis() + 1500);
        double seconds = Math.ceil(remainingMs / 100.0) / 10.0;
        player.sendActionBar(Component.text(ability + " ready in " + seconds + "s", NamedTextColor.GRAY));
    }

    // ---------------- Gluttony ----------------

    @EventHandler
    public void onGluttonyShoot(EntityShootBowEvent event) {
        ItemStack bow = event.getBow();
        if (bow != null && isGluttony(bow)) {
            event.setCancelled(true); // Gluttony never fires normal arrows
        }
    }

    private void consumeArrow(Player player, ItemStack crossbow) {
        CrossbowMeta cm = (CrossbowMeta) crossbow.getItemMeta();
        cm.setChargedProjectiles(null);
        crossbow.setItemMeta(cm);
        player.getInventory().setItemInMainHand(crossbow);
    }

    private void fireGluttonyBeam(Player player, ItemStack crossbow) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long last = gluttonyBeamCooldowns.get(id);
        if (last != null && now - last < GLUTTONY_BEAM_COOLDOWN_MS) {
            sendCooldown(player, "Beam", GLUTTONY_BEAM_COOLDOWN_MS - (now - last));
            return;
        }
        gluttonyBeamCooldowns.put(id, now);
        consumeArrow(player, crossbow);

        World world = player.getWorld();
        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();

        // The beam stops at the first block in the way
        double length = GLUTTONY_BEAM_RANGE;
        RayTraceResult blockHit = world.rayTraceBlocks(eye, dir, GLUTTONY_BEAM_RANGE, FluidCollisionMode.NEVER, true);
        if (blockHit != null) {
            length = blockHit.getHitPosition().distance(eye.toVector());
        }

        // Thick beam of particles
        Particle.DustOptions orange = new Particle.DustOptions(Color.ORANGE, 2.5f);
        for (double d = 0.5; d <= length; d += 0.5) {
            Location point = eye.clone().add(dir.clone().multiply(d));
            world.spawnParticle(Particle.DUST, point, 3, 0.35, 0.35, 0.35, 0, orange);
        }

        // Find everything in and around the beam
        Set<UUID> seen = new HashSet<>();
        List<LivingEntity> targets = new ArrayList<>();
        double r = GLUTTONY_BEAM_WIDTH;
        for (double d = 0.0; d <= length + 1.0; d += 1.0) {
            Location point = eye.clone().add(dir.clone().multiply(Math.min(d, length)));
            for (Entity e : world.getNearbyEntities(point, r, r, r)) {
                if (!(e instanceof LivingEntity target) || e instanceof ArmorStand || e.equals(player)) continue;
                if (e instanceof Player p && p.getGameMode() == GameMode.SPECTATOR) continue;
                String owner = e.getPersistentDataContainer().get(minionKey, PersistentDataType.STRING);
                if (owner != null && owner.equals(id.toString())) continue; // don't hit your own zombies
                if (seen.add(e.getUniqueId())) targets.add(target);
            }
        }

        for (LivingEntity target : targets) {
            target.setNoDamageTicks(0);
            target.damage(GLUTTONY_BEAM_DAMAGE, player);
        }

        world.playSound(eye, Sound.ENTITY_WARDEN_SONIC_BOOM, 1.0f, 1.2f);
    }

    private void gluttonyDisarm(Player player, ItemStack crossbow) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long last = gluttonyDisarmCooldowns.get(id);
        if (last != null && now - last < GLUTTONY_DISARM_COOLDOWN_MS) {
            sendCooldown(player, "Disarm", GLUTTONY_DISARM_COOLDOWN_MS - (now - last));
            return;
        }

        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        RayTraceResult result = player.getWorld().rayTraceEntities(
                eye, dir, GLUTTONY_DISARM_RANGE, 0.5,
                e -> e instanceof Player p && !p.equals(player) && p.getGameMode() != GameMode.SPECTATOR);

        if (result == null || !(result.getHitEntity() instanceof Player target)) {
            player.sendActionBar(Component.text("No player in sight", NamedTextColor.GRAY));
            return;
        }

        ItemStack held = target.getInventory().getItemInMainHand();
        if (held == null || held.getType() == Material.AIR) {
            player.sendActionBar(Component.text("They aren't holding anything", NamedTextColor.GRAY));
            return;
        }

        gluttonyDisarmCooldowns.put(id, now);
        consumeArrow(player, crossbow);

        // Throw their held item out in front of them
        target.getInventory().setItemInMainHand(null);
        Location dropLoc = target.getEyeLocation();
        org.bukkit.entity.Item dropped = target.getWorld().dropItem(dropLoc, held);
        dropped.setVelocity(dropLoc.getDirection().multiply(0.3));
        dropped.setPickupDelay(40); // 2 seconds before anyone can pick it up

        target.getWorld().playSound(target.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0f, 0.8f);
        target.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0, 1, 0), 20, 0.4, 0.6, 0.4, 0.1);
        target.sendMessage(Component.text("Gluttony forced you to drop your item!", NamedTextColor.YELLOW));
    }

    // ---------------- Sins & Virtues ----------------

    private void grantHostPermission(Player p) {
        if (p.getName().equalsIgnoreCase(GAMES_HOST)) {
            p.addAttachment(this, "wrath.games", true);
            p.updateCommands(); // makes /games show up for them
        }
    }

    private void loadGames() {
        gamesActive = getConfig().getBoolean("games.active", false);
        ConfigurationSection sec = getConfig().getConfigurationSection("powers");
        if (sec == null) return;
        for (String key : sec.getKeys(false)) {
            try {
                String value = sec.getString(key);
                if (value != null) powers.put(UUID.fromString(key), value);
            } catch (IllegalArgumentException ignored) {
                // skip a bad entry
            }
        }
    }

    private void saveGames() {
        getConfig().set("games.active", gamesActive);
        getConfig().set("powers", null);
        for (Map.Entry<UUID, String> e : powers.entrySet()) {
            getConfig().set("powers." + e.getKey(), e.getValue());
        }
        saveConfig();
    }

    private void handleGames(Player host, String[] args) {
        if (args.length == 0) {
            host.sendMessage(Component.text("Usage: /games <start|end>", NamedTextColor.RED));
            return;
        }
        switch (args[0].toLowerCase()) {
            case "start" -> startGames(host);
            case "end" -> endGames(host);
            default -> host.sendMessage(Component.text("Usage: /games <start|end>", NamedTextColor.RED));
        }
    }

    private void startGames(Player host) {
        if (gamesActive) {
            host.sendMessage(Component.text("The Games are already running.", NamedTextColor.RED));
            return;
        }
        gamesActive = true;
        for (Player p : getServer().getOnlinePlayers()) {
            String power = powers.get(p.getUniqueId());
            if (power != null) announcePower(p, power); // roles are only earned in trials
            String form = currentForm(p.getUniqueId());
            if (form != null) playTransformation(p, form);
        }
        saveGames();
        Title title = Title.title(Component.text("THE GAMES BEGIN", NamedTextColor.DARK_RED)
                .decoration(TextDecoration.BOLD, true), Component.text("Earn your power in the trials.", NamedTextColor.GRAY));
        for (Player p : getServer().getOnlinePlayers()) {
            p.showTitle(title);
            p.playSound(p.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.8f, 1.0f);
        }
        getServer().broadcast(Component.text("The Games have begun.", NamedTextColor.DARK_RED));
    }

    private void endGames(Player host) {
        if (!gamesActive) {
            host.sendMessage(Component.text("The Games aren't running.", NamedTextColor.RED));
            return;
        }
        gamesActive = false;
        powers.clear();
        for (Player p : getServer().getOnlinePlayers()) {
            endWings(p.getUniqueId());
            endHorns(p.getUniqueId());
            endInvis(p.getUniqueId());
            clearPowerEffects(p);
        }
        powerActive.clear();
        saveGames();
        getServer().broadcast(Component.text("The Games have ended.", NamedTextColor.GRAY));
    }

    private void announcePower(Player p, String power) {
        Component name;
        String hint;
        switch (power) {
            case "SIN" -> {
                name = Component.text("SINS", NamedTextColor.DARK_RED);
                hint = "Permanent Speed and Strength. Press F to grow horns.";
            }
            case "ARCHANGEL" -> {
                name = Component.text("ARCHANGEL", NamedTextColor.LIGHT_PURPLE);
                hint = "Both powers. F grows wings, Shift + F grows horns.";
            }
            case "FALLEN_ANGEL" -> {
                name = Component.text("FALLEN ANGEL", NamedTextColor.DARK_PURPLE);
                hint = "F: vanish 40s. Sprint + F: fly 30s. Shift + F: stun mobs.";
            }
            default -> {
                name = Component.text("VIRTUES", NamedTextColor.WHITE);
                hint = "Permanent Regeneration and Health Boost. Press F to grow wings.";
            }
        }
        p.showTitle(Title.title(name.decoration(TextDecoration.BOLD, true),
                Component.text(hint, NamedTextColor.GRAY)));
        p.sendMessage(Component.text("Your power: ", NamedTextColor.GRAY).append(name));
    }

    private void handleArchangel(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Component.text("Usage: /archangel <give|remove> <player>", NamedTextColor.RED));
            return;
        }
        Player target = getServer().getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(Component.text("Player not found: " + args[1], NamedTextColor.RED));
            return;
        }
        UUID id = target.getUniqueId();
        switch (args[0].toLowerCase()) {
            case "give" -> {
                powers.put(id, "ARCHANGEL");
                saveGames();
                if (gamesActive) {
                    announcePower(target, "ARCHANGEL");
                } else {
                    target.sendMessage(Component.text("You were chosen as ARCHANGEL. It awakens when the Games begin.",
                            NamedTextColor.LIGHT_PURPLE));
                }
                sender.sendMessage(Component.text(target.getName() + " is now an Archangel.", NamedTextColor.GREEN));
            }
            case "remove" -> {
                powers.remove(id);
                endWings(id);
                endHorns(id);
                clearPowerEffects(target);
                saveGames();
                sender.sendMessage(Component.text("Removed " + target.getName() + "'s Archangel power.", NamedTextColor.GREEN));
            }
            default -> sender.sendMessage(Component.text("Usage: /archangel <give|remove> <player>", NamedTextColor.RED));
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player p = event.getPlayer();
        grantHostPermission(p);
    }

    // Keeps the permanent effects going while the Games are on
    private void tickPowers() {
        for (Player p : getServer().getOnlinePlayers()) {
            UUID id = p.getUniqueId();
            if (!gamesActive) {
                if (powerActive.remove(id)) clearPowerEffects(p);
                continue;
            }
            powerActive.add(id);
            String power = powers.get(id);                 // null means human
            int level = enhanceLevels.getOrDefault(id, 0); // bought with souls
            boolean sin = "SIN".equals(power) || "ARCHANGEL".equals(power);
            boolean virtue = "VIRTUE".equals(power) || "ARCHANGEL".equals(power);

            if (sin) {
                int strength = SIN_STRENGTH_AMP + (level >= 2 ? 1 : 0) + (level >= 4 ? 1 : 0);
                int speed = SIN_SPEED_AMP + (level >= 3 ? 1 : 0);
                applyCharityEffect(p, PotionEffectType.SPEED, speed);
                applyCharityEffect(p, PotionEffectType.STRENGTH, strength);
                if (level >= 3) applyCharityEffect(p, PotionEffectType.FIRE_RESISTANCE, 0);
                if (level >= 5) applyCharityEffect(p, PotionEffectType.RESISTANCE, 0);
            }
            if (virtue) {
                int regen = VIRTUE_REGEN_AMP + (level >= 3 ? 1 : 0) + (level >= 5 ? 1 : 0);
                int boost = VIRTUE_HEALTH_BOOST_AMP + (level >= 2 ? 1 : 0) + (level >= 4 ? 1 : 0);
                applyCharityEffect(p, PotionEffectType.REGENERATION, regen);
                applyCharityEffect(p, PotionEffectType.HEALTH_BOOST, boost);
                if (level >= 3) applyCharityEffect(p, PotionEffectType.RESISTANCE, 0);
            }
            if (power == null && level > 0) {
                applyCharityEffect(p, PotionEffectType.HEALTH_BOOST, level >= 5 ? 1 : 0);
                if (level >= 2) applyCharityEffect(p, PotionEffectType.SPEED, 0);
                if (level >= 3) applyCharityEffect(p, PotionEffectType.RESISTANCE, 0);
                if (level >= 4) applyCharityEffect(p, PotionEffectType.STRENGTH, 0);
                if (level >= 5) applyCharityEffect(p, PotionEffectType.REGENERATION, 0);
            }
            String form = currentForm(id);
            if (form != null) applyFormEffects(p, form);
        }
    }

    // Only removes the permanent (infinite) effects the powers gave
    private void clearPowerEffects(Player p) {
        PotionEffectType[] types = {PotionEffectType.SPEED, PotionEffectType.STRENGTH,
                PotionEffectType.REGENERATION, PotionEffectType.HEALTH_BOOST,
                PotionEffectType.FIRE_RESISTANCE, PotionEffectType.RESISTANCE};
        for (PotionEffectType type : types) {
            PotionEffect current = p.getPotionEffect(type);
            if (current != null && current.getDuration() == PotionEffect.INFINITE_DURATION) {
                p.removePotionEffect(type);
            }
        }
    }

    // F key (swap hands) uses your power
    @EventHandler
    public void onPowerKey(PlayerSwapHandItemsEvent event) {
        Player p = event.getPlayer();
        if (isWrath(p.getInventory().getItemInMainHand())) {   // holding Wrath: F smashes with the Great Tentacle
            event.setCancelled(true);
            greatTentacle(p);
            return;
        }
        String power = gamesActive ? powers.get(p.getUniqueId()) : null;
        if (power == null) return;
        event.setCancelled(true);
        switch (power) {
            case "SIN" -> hornPower(p);
            case "VIRTUE" -> wingPower(p);
            case "ARCHANGEL" -> {
                if (p.isSneaking()) hornPower(p);
                else wingPower(p);
            }
            case "FALLEN_ANGEL" -> fallenAbility(p);
            default -> { }
        }
    }

    private void wingPower(Player p) {
        UUID id = p.getUniqueId();
        if (wingTasks.containsKey(id)) {
            endWings(id); // press again to land early
            return;
        }
        long now = System.currentTimeMillis();
        Long last = wingCooldowns.get(id);
        if (last != null && now - last < powerCooldown(p)) {
            sendCooldown(p, "Wings", powerCooldown(p) - (now - last));
            return;
        }
        wingCooldowns.put(id, now);

        int duration = powerDuration(p);
        wingHadFlight.put(id, p.getAllowFlight());
        p.setAllowFlight(true);
        p.setFlying(true);
        p.setVelocity(p.getVelocity().setY(0.5));
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 1.0f, 1.2f);

        BukkitTask task = new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!p.isOnline() || p.isDead() || ticks >= duration) {
                    endWings(id);
                    return;
                }
                drawWings(p);
                ticks += 2;
            }
        }.runTaskTimer(this, 0L, 2L);
        wingTasks.put(id, task);
    }

    private void endWings(UUID id) {
        BukkitTask task = wingTasks.remove(id);
        if (task != null) task.cancel();
        Boolean had = wingHadFlight.remove(id);
        Player p = getServer().getPlayer(id);
        if (p == null || task == null) return;
        if (had != null && !had && p.getGameMode() != GameMode.CREATIVE && p.getGameMode() != GameMode.SPECTATOR) {
            p.setFlying(false);
            p.setAllowFlight(false);
        }
        p.setFallDistance(0f);
        noFall.add(id);
        getServer().getScheduler().runTaskLater(this, () -> noFall.remove(id), 200L);
    }

    private void hornPower(Player p) {
        UUID id = p.getUniqueId();
        if (hornTasks.containsKey(id)) return; // already horned
        long now = System.currentTimeMillis();
        Long last = hornCooldowns.get(id);
        if (last != null && now - last < powerCooldown(p)) {
            sendCooldown(p, "Horns", powerCooldown(p) - (now - last));
            return;
        }
        hornCooldowns.put(id, now);
        int duration = powerDuration(p);

        p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, duration, HORN_STRENGTH_AMP + (enhanceLevel(p) >= 5 ? 1 : 0), false, true));
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.6f, 1.6f);
        p.sendActionBar(Component.text("Horns grown. Shift + left-click shoots fireballs.", NamedTextColor.DARK_RED));

        BukkitTask task = new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!p.isOnline() || p.isDead() || ticks >= duration) {
                    endHorns(id);
                    return;
                }
                drawHorns(p);
                ticks += 2;
            }
        }.runTaskTimer(this, 0L, 2L);
        hornTasks.put(id, task);
    }

    private void endHorns(UUID id) {
        BukkitTask task = hornTasks.remove(id);
        if (task != null) task.cancel();
    }

    // Shift + left-click while horned shoots a fireball
    @EventHandler
    public void onFireballClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.LEFT_CLICK_AIR && event.getAction() != Action.LEFT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;
        Player p = event.getPlayer();
        UUID id = p.getUniqueId();
        if (!p.isSneaking() || !hornTasks.containsKey(id)) return;

        event.setCancelled(true); // don't break blocks while shooting
        long now = System.currentTimeMillis();
        Long last = fireballCooldowns.get(id);
        if (last != null && now - last < FIREBALL_COOLDOWN_MS) return;
        fireballCooldowns.put(id, now);

        Vector dir = p.getEyeLocation().getDirection().normalize();
        Fireball fb = p.launchProjectile(Fireball.class, dir.clone().multiply(1.5));
        fb.setDirection(dir);
        fb.setYield(1.5f + 0.3f * enhanceLevel(p));
        fb.setIsIncendiary(false);
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.8f);
    }

    // Feathered wings behind the player (particles, so everyone sees them)
    private void drawWings(Player p) {
        drawWings(p, new Particle.DustOptions(Color.WHITE, 1.1f));
    }

    private void drawWings(Player p, Particle.DustOptions white) {
        Location base = p.getLocation();
        double yaw = Math.toRadians(base.getYaw());
        double backX = Math.sin(yaw);
        double backZ = -Math.cos(yaw);
        double rightX = -Math.cos(yaw);
        double rightZ = -Math.sin(yaw);
        double[] angles = {-25, 0, 25, 50, 70};
        double[] lengths = {1.3, 1.6, 1.8, 1.6, 1.2};

        for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < angles.length; k++) {
                double th = Math.toRadians(angles[k]);
                for (double s = 0.25; s <= lengths[k]; s += 0.25) {
                    double lat = 0.2 + s * Math.cos(th);
                    double up = 1.35 + s * Math.sin(th);
                    double back = 0.3 + s * 0.15;
                    Location pt = base.clone().add(
                            rightX * lat * side + backX * back, up, rightZ * lat * side + backZ * back);
                    p.getWorld().spawnParticle(Particle.DUST, pt, 1, 0, 0, 0, 0, white);
                }
            }
        }
    }

    // Two curved red horns on the head
    private void drawHorns(Player p) {
        Location base = p.getLocation();
        double yaw = Math.toRadians(base.getYaw());
        double rightX = -Math.cos(yaw);
        double rightZ = -Math.sin(yaw);
        double fwdX = -Math.sin(yaw);
        double fwdZ = Math.cos(yaw);
        Particle.DustOptions red = new Particle.DustOptions(Color.fromRGB(190, 20, 20), 1.3f);
        double headY = p.isSneaking() ? 1.5 : 1.8;

        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i <= 6; i++) {
                double t = i / 6.0;
                double lat = 0.2 + 0.35 * Math.sin(t * Math.PI * 0.6);
                double up = headY + 0.7 * t;
                Location pt = base.clone().add(rightX * lat * side + fwdX * 0.05, up, rightZ * lat * side + fwdZ * 0.05);
                p.getWorld().spawnParticle(Particle.DUST, pt, 1, 0, 0, 0, 0, red);
                if (i == 6) p.getWorld().spawnParticle(Particle.FLAME, pt, 1, 0.02, 0.02, 0.02, 0.0);
            }
        }
    }

    // ---------------- Souls ----------------

    private static final String[] SIN_BONUS = {"Fireballs hit harder", "Strength +1",
            "Speed +1 and Fire Resistance", "Strength +1", "Resistance and a stronger horn blast"};
    private static final String[] VIRTUE_BONUS = {"", "Health Boost +1",
            "Regeneration +1 and Resistance", "Health Boost +1", "Regeneration +1"};
    private static final String[] HUMAN_BONUS = {"Health Boost", "Speed", "Resistance", "Strength",
            "Regeneration and extra Health Boost"};

    private void loadSouls() {
        loadIntMap("souls", souls);
        loadIntMap("enhance", enhanceLevels);
        loadIntMap("demonkills", demonKills);
        loadIntMap("kills", kills);
        ConfigurationSection lustSec = getConfig().getConfigurationSection("lust");
        if (lustSec != null) {
            for (String key : lustSec.getKeys(false)) {
                try {
                    lustBonus.put(UUID.fromString(key), lustSec.getDouble(key));
                } catch (IllegalArgumentException ignored) {
                    // skip a bad entry
                }
            }
        }
        for (String entry : getConfig().getStringList("formunlocked")) {
            try {
                formUnlocked.add(UUID.fromString(entry));
            } catch (IllegalArgumentException ignored) {
                // skip a bad entry
            }
        }
        for (String entry : getConfig().getStringList("hudoff")) {
            try {
                hudOff.add(UUID.fromString(entry));
            } catch (IllegalArgumentException ignored) {
                // skip a bad entry
            }
        }
        ConfigurationSection pickSec = getConfig().getConfigurationSection("archangelpick");
        if (pickSec != null) {
            for (String key : pickSec.getKeys(false)) {
                try {
                    String value = pickSec.getString(key);
                    if (value != null) archangelPick.put(UUID.fromString(key), value);
                } catch (IllegalArgumentException ignored) {
                    // skip a bad entry
                }
            }
        }
    }

    private void loadIntMap(String path, Map<UUID, Integer> target) {
        ConfigurationSection sec = getConfig().getConfigurationSection(path);
        if (sec == null) return;
        for (String key : sec.getKeys(false)) {
            try {
                target.put(UUID.fromString(key), sec.getInt(key));
            } catch (IllegalArgumentException ignored) {
                // skip a bad entry
            }
        }
    }

    private void saveSouls() {
        getConfig().set("souls", null);
        for (Map.Entry<UUID, Integer> e : souls.entrySet()) {
            getConfig().set("souls." + e.getKey(), e.getValue());
        }
        getConfig().set("enhance", null);
        for (Map.Entry<UUID, Integer> e : enhanceLevels.entrySet()) {
            getConfig().set("enhance." + e.getKey(), e.getValue());
        }
        getConfig().set("demonkills", null);
        for (Map.Entry<UUID, Integer> e : demonKills.entrySet()) {
            getConfig().set("demonkills." + e.getKey(), e.getValue());
        }
        getConfig().set("kills", null);
        for (Map.Entry<UUID, Integer> e : kills.entrySet()) {
            getConfig().set("kills." + e.getKey(), e.getValue());
        }
        getConfig().set("lust", null);
        for (Map.Entry<UUID, Double> e : lustBonus.entrySet()) {
            getConfig().set("lust." + e.getKey(), e.getValue());
        }
        getConfig().set("formunlocked", formUnlocked.stream().map(UUID::toString).toList());
        getConfig().set("hudoff", hudOff.stream().map(UUID::toString).toList());
        getConfig().set("archangelpick", null);
        for (Map.Entry<UUID, String> e : archangelPick.entrySet()) {
            getConfig().set("archangelpick." + e.getKey(), e.getValue());
        }
        saveConfig();
        soulsDirty = false;
    }

    private String raceKey(UUID id) {
        return powers.getOrDefault(id, "HUMAN");
    }

    private String raceName(String key) {
        return switch (key) {
            case "SIN" -> "Sin";
            case "VIRTUE" -> "Virtue";
            case "ARCHANGEL" -> "Archangel";
            case "FALLEN_ANGEL" -> "Fallen Angel";
            default -> "Human";
        };
    }

    private int enhanceLevel(Player p) {
        return enhanceLevels.getOrDefault(p.getUniqueId(), 0);
    }

    // Each enhancement level makes wings and horns last 2 seconds longer and recharge 8 seconds faster
    private int powerDuration(Player p) {
        return POWER_DURATION_TICKS + 40 * enhanceLevel(p);
    }

    private long powerCooldown(Player p) {
        return Math.max(15000L, POWER_COOLDOWN_MS - 8000L * enhanceLevel(p));
    }

    private String enhanceBonus(String race, int level) {
        int i = level - 1;
        if (race.equals("FALLEN_ANGEL")) {
            return "Flight and invisibility last 5s longer, stun lasts 1s longer, abilities recharge 5s faster";
        }
        if (race.equals("HUMAN")) return HUMAN_BONUS[i];
        List<String> parts = new ArrayList<>();
        if (race.equals("SIN") || race.equals("ARCHANGEL")) parts.add(SIN_BONUS[i]);
        if ((race.equals("VIRTUE") || race.equals("ARCHANGEL")) && !VIRTUE_BONUS[i].isEmpty()) parts.add(VIRTUE_BONUS[i]);
        String specific = String.join(" and ", parts);
        String shared = "Your power lasts 2s longer and recharges 8s faster";
        return specific.isEmpty() ? shared : specific + ". " + shared;
    }

    private int soulValue(EntityType type) {
        return switch (type) {
            case ENDER_DRAGON, WITHER -> 100;
            case WARDEN -> 80;
            case RAVAGER, ELDER_GUARDIAN -> 10;
            case EVOKER, BREEZE, PIGLIN_BRUTE -> 5;
            case WITHER_SKELETON, ENDERMAN, BLAZE, VINDICATOR, PILLAGER, GHAST, SHULKER, GUARDIAN, WITCH -> 3;
            default -> 1;
        };
    }

    private void addSouls(Player p, int amount, Location from) {
        if (amount <= 0) return;
        UUID id = p.getUniqueId();
        int before = souls.getOrDefault(id, 0);
        int total = Math.min(SOUL_LIMIT, before + amount);
        int gained = total - before;
        souls.put(id, total);
        soulsDirty = true;

        // A trail of souls flows from the kill into the killer
        Location start = from.clone().add(0, 1, 0);
        Location end = p.getLocation().add(0, 1, 0);
        if (start.getWorld() != null && start.getWorld().equals(end.getWorld())) {
            Vector step = end.toVector().subtract(start.toVector());
            for (int i = 0; i <= 10; i++) {
                Location pt = start.clone().add(step.clone().multiply(i / 10.0));
                start.getWorld().spawnParticle(Particle.SOUL, pt, 1, 0.05, 0.05, 0.05, 0.01);
            }
        }
        p.playSound(p.getLocation(), Sound.PARTICLE_SOUL_ESCAPE, 0.8f, 1.2f);
        hudPause.put(id, System.currentTimeMillis() + 1500);
        if (gained > 0) {
            p.sendActionBar(Component.text("+" + gained + " soul" + (gained == 1 ? "" : "s")
                    + "  (" + fmt(total) + " / " + fmt(SOUL_LIMIT) + ")", NamedTextColor.AQUA));
        } else {
            p.sendActionBar(Component.text("Soul limit reached", NamedTextColor.GOLD));
        }
        if (total >= SOUL_LIMIT && formUnlocked.add(id)) {
            soulsDirty = true;
            onFinalFormUnlocked(p);
        }
    }

    // Kill a hostile mob and take its soul
    @EventHandler
    public void onSoulHarvest(EntityDeathEvent event) {
        LivingEntity dead = event.getEntity();
        Player killer = dead.getKiller();
        if (killer == null || dead instanceof Player || !(dead instanceof Enemy)) return;
        if (dead.getPersistentDataContainer().has(minionKey, PersistentDataType.STRING)) return; // your own summons
        if ("boss".equals(dead.getPersistentDataContainer().get(demonKey, PersistentDataType.STRING))) return; // handled below
        if (dead.getPersistentDataContainer().has(seraphKey, PersistentDataType.STRING)) return; // handled separately
        if (dead.getPersistentDataContainer().has(fallenKey, PersistentDataType.STRING)) return; // handled separately
        dropSoul(dead.getLocation(), soulValue(dead.getType()), killer);
        addKill(killer);
    }

    private void handleSouls(CommandSender sender, String[] args) {
        String sub = args.length == 0 ? "info" : args[0].toLowerCase();
        switch (sub) {
            case "info" -> {
                if (sender instanceof Player p) showSouls(p);
                else sender.sendMessage("Only players have souls.");
            }
            case "enhance" -> {
                if (sender instanceof Player p) enhanceRace(p);
                else sender.sendMessage("Only players can enhance.");
            }
            case "ascend" -> {
                if (sender instanceof Player p) ascendCommand(p, args);
                else sender.sendMessage("Only players can ascend.");
            }
            case "hud" -> {
                if (sender instanceof Player p) toggleHud(p);
                else sender.sendMessage("Only players have a display.");
            }
            case "withdraw" -> {
                if (sender instanceof Player p) withdrawSouls(p, args);
                else sender.sendMessage("Only players have souls.");
            }
            case "give", "reset" -> adminSouls(sender, sub, args);
            default -> sender.sendMessage(Component.text("Usage: /souls [info|enhance]", NamedTextColor.RED));
        }
    }

    private void showSouls(Player p) {
        UUID id = p.getUniqueId();
        String race = raceKey(id);
        int level = enhanceLevels.getOrDefault(id, 0);
        p.sendMessage(Component.text("Souls: ", NamedTextColor.AQUA)
                .append(Component.text(fmt(souls.getOrDefault(id, 0)) + " / " + fmt(SOUL_LIMIT), NamedTextColor.WHITE))
                .append(Component.text("   Kills: ", NamedTextColor.RED))
                .append(Component.text(fmt(kills.getOrDefault(id, 0)), NamedTextColor.WHITE)));
        p.sendMessage(Component.text("Race: " + raceName(race) + "   Enhancement: " + level + " / " + SOUL_MAX_LEVEL,
                NamedTextColor.GRAY));
        if (level >= SOUL_MAX_LEVEL) {
            p.sendMessage(Component.text("Fully enhanced.", NamedTextColor.GOLD));
        } else {
            int cost = SOUL_BASE_COST * (1 << level);
            p.sendMessage(Component.text("Next level costs " + cost + " souls: " + enhanceBonus(race, level + 1)
                    + ". Use /souls enhance.", NamedTextColor.GRAY));
        }
    }

    private void enhanceRace(Player p) {
        UUID id = p.getUniqueId();
        String race = raceKey(id);
        int level = enhanceLevels.getOrDefault(id, 0);
        if (level >= SOUL_MAX_LEVEL) {
            p.sendMessage(Component.text("You are already fully enhanced.", NamedTextColor.GOLD));
            return;
        }
        int cost = SOUL_BASE_COST * (1 << level);
        int have = souls.getOrDefault(id, 0);
        if (have < cost) {
            p.sendMessage(Component.text("You need " + cost + " souls (you have " + have + "). Kill hostile mobs to collect more.",
                    NamedTextColor.RED));
            return;
        }
        souls.put(id, have - cost);
        enhanceLevels.put(id, level + 1);
        soulsDirty = true;
        p.sendMessage(Component.text("Your " + raceName(race) + " race is now level " + (level + 1) + ": "
                + enhanceBonus(race, level + 1) + ".", NamedTextColor.GREEN));
        if (!gamesActive) {
            p.sendMessage(Component.text("Enhancements take effect while the Games are running.", NamedTextColor.GRAY));
        }
        p.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, p.getLocation().add(0, 1, 0), 40, 0.5, 0.9, 0.5, 0.05);
        p.playSound(p.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, 1.0f, 1.3f);
    }

    private void adminSouls(CommandSender sender, String sub, String[] args) {
        if (!sender.hasPermission("souls.admin")) {
            sender.sendMessage(Component.text("You can't use that.", NamedTextColor.RED));
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(Component.text("Usage: /souls " + sub + " <player>" + (sub.equals("give") ? " <amount>" : ""),
                    NamedTextColor.RED));
            return;
        }
        Player target = getServer().getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(Component.text("Player not found: " + args[1], NamedTextColor.RED));
            return;
        }
        UUID id = target.getUniqueId();
        if (sub.equals("give")) {
            int amount;
            try {
                amount = args.length >= 3 ? Integer.parseInt(args[2]) : 0;
            } catch (NumberFormatException e) {
                amount = 0;
            }
            if (amount <= 0) {
                sender.sendMessage(Component.text("Give a positive number of souls.", NamedTextColor.RED));
                return;
            }
            addSouls(target, amount, target.getLocation());
            sender.sendMessage(Component.text("Gave " + amount + " souls to " + target.getName() + ".", NamedTextColor.GREEN));
        } else {
            souls.remove(id);
            enhanceLevels.remove(id);
            formUnlocked.remove(id);
            archangelPick.remove(id);
            soulsDirty = true;
            clearPowerEffects(target);
            sender.sendMessage(Component.text("Reset " + target.getName() + "'s souls and enhancements.", NamedTextColor.GREEN));
        }
    }

    // ---------------- The Demon ----------------

    private Player nearestPlayerTo(Location from, double range) {
        Player best = null;
        double bestDist = range * range;
        for (Player p : from.getWorld().getPlayers()) {
            if (p.isDead() || p.getGameMode() == GameMode.SPECTATOR || p.getGameMode() == GameMode.CREATIVE) continue;
            double d = p.getLocation().distanceSquared(from);
            if (d < bestDist) {
                bestDist = d;
                best = p;
            }
        }
        return best;
    }

    // Spawns the Demon. If it belongs to an event, its servants count toward the final wave too.
    private Entity spawnDemon(Location loc, ArenaEvent ev) {
        World w = loc.getWorld();
        Entity e = w.spawnEntity(loc, EntityType.WITHER_SKELETON);
        if (!(e instanceof LivingEntity demon)) {
            e.remove();
            return null;
        }
        demon.customName(Component.text("The Demon", NamedTextColor.DARK_RED).decoration(TextDecoration.BOLD, true));
        demon.setCustomNameVisible(true);
        demon.setRemoveWhenFarAway(false);
        demon.setMaxHealth(DEMON_HEALTH);
        demon.setHealth(DEMON_HEALTH);
        demon.setGlowing(true);
        demon.getPersistentDataContainer().set(demonKey, PersistentDataType.STRING, "boss");

        EntityEquipment eq = demon.getEquipment();
        if (eq != null) {
            eq.setHelmet(new ItemStack(Material.NETHERITE_HELMET));
            eq.setChestplate(new ItemStack(Material.NETHERITE_CHESTPLATE));
            eq.setLeggings(new ItemStack(Material.NETHERITE_LEGGINGS));
            eq.setBoots(new ItemStack(Material.NETHERITE_BOOTS));
            eq.setItemInMainHand(new ItemStack(Material.NETHERITE_AXE));
            eq.setHelmetDropChance(0f);
            eq.setChestplateDropChance(0f);
            eq.setLeggingsDropChance(0f);
            eq.setBootsDropChance(0f);
            eq.setItemInMainHandDropChance(0f);
        }
        demon.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, PotionEffect.INFINITE_DURATION, 2, false, false));
        demon.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, PotionEffect.INFINITE_DURATION, 0, false, false));
        demon.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, PotionEffect.INFINITE_DURATION, 0, false, false));
        demon.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, PotionEffect.INFINITE_DURATION, 1, false, false));

        w.strikeLightningEffect(loc);
        w.playSound(loc, Sound.ENTITY_WITHER_SPAWN, 2.0f, 0.6f);
        Title title = Title.title(Component.text("THE DEMON AWAKENS", NamedTextColor.DARK_RED)
                .decoration(TextDecoration.BOLD, true), Component.text("Slay it to claim its souls", NamedTextColor.GRAY));
        for (Player p : w.getPlayers()) {
            if (p.getLocation().distanceSquared(loc) <= 100 * 100) p.showTitle(title);
        }

        BossBar bar = getServer().createBossBar("The Demon", BarColor.RED, BarStyle.SEGMENTED_10);
        demonBars.add(bar);

        new BukkitRunnable() {
            int ticks = 0;
            boolean phaseTwo = false;

            @Override
            public void run() {
                if (!demon.isValid() || demon.isDead()) {
                    bar.removeAll();
                    demonBars.remove(bar);
                    cancel();
                    return;
                }
                ticks += 10;
                Location dl = demon.getLocation();
                double max = demon.getMaxHealth();
                bar.setProgress(Math.max(0.0, Math.min(1.0, demon.getHealth() / max)));
                for (Player p : demon.getWorld().getPlayers()) {
                    if (p.getLocation().distanceSquared(dl) <= 80 * 80) bar.addPlayer(p);
                    else bar.removePlayer(p);
                }
                demon.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, dl.clone().add(0, 1, 0), 8, 0.5, 0.9, 0.5, 0.02);

                Player target = nearestPlayerTo(dl, 60);
                if (demon instanceof Mob m && target != null && m.getTarget() == null) m.setTarget(target);

                // Phase two at half health: it enrages and calls its servants
                if (!phaseTwo && demon.getHealth() <= max / 2) {
                    phaseTwo = true;
                    demon.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, PotionEffect.INFINITE_DURATION, 1, false, false));
                    demon.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, PotionEffect.INFINITE_DURATION, 3, false, false));
                    Title rage = Title.title(Component.text("THE DEMON RAGES", NamedTextColor.DARK_RED)
                            .decoration(TextDecoration.BOLD, true), Component.text("It calls its servants...", NamedTextColor.GRAY));
                    for (Player p : demon.getWorld().getPlayers()) {
                        if (p.getLocation().distanceSquared(dl) <= 80 * 80) p.showTitle(rage);
                    }
                    demonMinions(demon, ev);
                }

                if (target != null && ticks % (phaseTwo ? 60 : 100) == 0) demonVolley(demon, target);
                if (ticks % 160 == 0) demonNova(demon);
            }
        }.runTaskTimer(this, 10L, 10L);

        return demon;
    }

    private void demonMinions(LivingEntity demon, ArenaEvent ev) {
        World w = demon.getWorld();
        for (int i = 0; i < DEMON_MINIONS; i++) {
            double angle = 2 * Math.PI * i / DEMON_MINIONS;
            Location spot = demon.getLocation().add(Math.cos(angle) * 3, 0, Math.sin(angle) * 3);
            if (!spot.getBlock().isPassable()) spot = demon.getLocation();
            Entity e = w.spawnEntity(spot, EntityType.WITHER_SKELETON);
            e.getPersistentDataContainer().set(demonKey, PersistentDataType.STRING, "minion");
            if (e instanceof LivingEntity le) buffWaveMob(le, EntityType.WITHER_SKELETON, 4);
            if (e instanceof Mob m) {
                Player t = nearestPlayerTo(spot, 60);
                if (t != null) m.setTarget(t);
            }
            if (ev != null) ev.mobs.add(e.getUniqueId());
            w.spawnParticle(Particle.SOUL_FIRE_FLAME, spot.clone().add(0, 1, 0), 15, 0.3, 0.6, 0.3, 0.05);
        }
        w.playSound(demon.getLocation(), Sound.ENTITY_EVOKER_PREPARE_SUMMON, 1.5f, 0.6f);
    }

    private void demonVolley(LivingEntity demon, Player target) {
        Location from = demon.getEyeLocation();
        Vector base = target.getEyeLocation().toVector().subtract(from.toVector()).normalize();
        for (int i = -1; i <= 1; i++) {
            Vector dir = base.clone().rotateAroundY(i * 0.25);
            Fireball fb = demon.launchProjectile(Fireball.class, dir.clone().multiply(1.2));
            fb.setDirection(dir);
            fb.setYield(1.5f);
            fb.setIsIncendiary(false);
        }
        demon.getWorld().playSound(from, Sound.ENTITY_BLAZE_SHOOT, 1.5f, 0.6f);
    }

    // A ring of fire that burns and throws back anyone close
    private void demonNova(LivingEntity demon) {
        Location c = demon.getLocation();
        World w = c.getWorld();
        for (double r = 2; r <= 8; r += 2) {
            for (int i = 0; i < 40; i++) {
                double a = 2 * Math.PI * i / 40;
                w.spawnParticle(Particle.FLAME, c.clone().add(Math.cos(a) * r, 0.3, Math.sin(a) * r), 1, 0, 0, 0, 0);
            }
        }
        w.playSound(c, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.7f);
        for (Player p : w.getPlayers()) {
            if (p.getGameMode() == GameMode.CREATIVE || p.getGameMode() == GameMode.SPECTATOR) continue;
            if (p.getLocation().distanceSquared(c) > 64) continue;
            p.damage(10.0, demon);
            p.setFireTicks(100);
            Vector away = p.getLocation().toVector().subtract(c.toVector()).setY(0);
            if (away.lengthSquared() > 0.01) p.setVelocity(away.normalize().multiply(1.2).setY(0.5));
        }
    }

    @EventHandler
    public void onDemonDeath(EntityDeathEvent event) {
        LivingEntity dead = event.getEntity();
        String tag = dead.getPersistentDataContainer().get(demonKey, PersistentDataType.STRING);
        if (tag == null) return;
        event.getDrops().clear();
        event.setDroppedExp(0);
        if (!tag.equals("boss")) return;

        Location loc = dead.getLocation();
        World w = loc.getWorld();
        w.strikeLightningEffect(loc);
        w.spawnParticle(Particle.SOUL, loc.clone().add(0, 1, 0), 80, 0.8, 1.2, 0.8, 0.1);
        w.playSound(loc, Sound.ENTITY_WITHER_DEATH, 2.0f, 0.7f);

        for (Player p : w.getPlayers()) {
            if (p.getLocation().distanceSquared(loc) <= 80 * 80) {
                dropSoul(loc, DEMON_SOULS, p);
                countDemonKill(p);
            }
        }
        Player killer = dead.getKiller();
        if (killer != null) addKill(killer);
        getServer().broadcast(Component.text("The Demon has fallen", NamedTextColor.DARK_RED)
                .append(Component.text(killer != null ? " to " + killer.getName() : "", NamedTextColor.WHITE))
                .append(Component.text("!", NamedTextColor.DARK_RED)));
    }

    // ---------------- Lust (heart-stealing chestplate) ----------------

    private ItemStack createLust() {
        ItemStack chest = new ItemStack(Material.NETHERITE_CHESTPLATE);
        ItemMeta meta = chest.getItemMeta();
        applyItemModel(meta, "lust");
        meta.displayName(Component.text("Lust", TextColor.color(255, 79, 163))
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.List.of(
                Component.text("Slay hostile mobs and players to steal their hearts", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Every stolen heart raises your maximum health", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Up to +20 hearts, and only while you wear it", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(lustKey, PersistentDataType.BYTE, (byte) 1);
        chest.setItemMeta(meta);
        return chest;
    }

    private boolean isLust(ItemStack item) {
        if (item == null || item.getType() != Material.NETHERITE_CHESTPLATE || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(lustKey, PersistentDataType.BYTE);
    }

    private void setBaseHealth(Player p, double value) {
        AttributeInstance inst = p.getAttribute(Attribute.MAX_HEALTH);
        if (inst == null) return;
        inst.setBaseValue(value);
        if (p.getHealth() > inst.getValue()) p.setHealth(inst.getValue());
    }

    // While Lust is worn, the stolen hearts count; take it off and your health goes back to normal
    private void tickLust() {
        for (Player p : getServer().getOnlinePlayers()) {
            UUID id = p.getUniqueId();
            AttributeInstance inst = p.getAttribute(Attribute.MAX_HEALTH);
            if (inst == null) continue;
            if (isLust(p.getInventory().getChestplate())) {
                double desired = LUST_BASE_HEALTH + lustBonus.getOrDefault(id, 0.0);
                if (Math.abs(inst.getBaseValue() - desired) > 0.001) inst.setBaseValue(desired);
                lustActive.add(id);
            } else if (lustActive.remove(id)) {
                setBaseHealth(p, LUST_BASE_HEALTH);
            }
        }
    }

    private void stealHearts(Player p, double hp, Location from) {
        UUID id = p.getUniqueId();
        double have = lustBonus.getOrDefault(id, 0.0);
        hudPause.put(id, System.currentTimeMillis() + 1500);
        if (have >= LUST_MAX_BONUS_HP) {
            p.sendActionBar(Component.text("Lust is sated: +" + (int) (LUST_MAX_BONUS_HP / 2) + " hearts",
                    TextColor.color(255, 79, 163)));
            return;
        }
        double gained = Math.min(hp, LUST_MAX_BONUS_HP - have);
        double total = have + gained;
        lustBonus.put(id, total);
        soulsDirty = true;

        AttributeInstance inst = p.getAttribute(Attribute.MAX_HEALTH);
        if (inst != null) {
            inst.setBaseValue(LUST_BASE_HEALTH + total);
            p.setHealth(Math.min(inst.getValue(), p.getHealth() + gained)); // the stolen hearts arrive full
        }

        // A trail of hearts flows from the victim into you
        Location start = from.clone().add(0, 1, 0);
        Location end = p.getLocation().add(0, 1, 0);
        if (start.getWorld() != null && start.getWorld().equals(end.getWorld())) {
            Vector step = end.toVector().subtract(start.toVector());
            for (int i = 0; i <= 10; i++) {
                start.getWorld().spawnParticle(Particle.HEART, start.clone().add(step.clone().multiply(i / 10.0)),
                        1, 0.1, 0.1, 0.1, 0);
            }
        }
        p.playSound(p.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 1.5f);
        p.sendActionBar(Component.text("Stole " + String.format("%.1f", gained / 2.0) + " hearts  (Lust +"
                + String.format("%.1f", total / 2.0) + " / " + (int) (LUST_MAX_BONUS_HP / 2) + ")",
                TextColor.color(255, 79, 163)));
        if (total >= LUST_MAX_BONUS_HP) {
            p.showTitle(Title.title(Component.text("LUST IS SATED", TextColor.color(255, 79, 163))
                    .decoration(TextDecoration.BOLD, true), Component.text("+" + (int) (LUST_MAX_BONUS_HP / 2)
                    + " hearts stolen", NamedTextColor.GRAY)));
        }
    }

    // Kills made while wearing Lust steal hearts from hostile mobs, bosses and players
    @EventHandler
    public void onLustKill(EntityDeathEvent event) {
        LivingEntity dead = event.getEntity();
        Player killer = dead.getKiller();
        if (killer == null || dead.equals(killer)) return;
        if (!isLust(killer.getInventory().getChestplate())) return;
        if (dead.getPersistentDataContainer().has(minionKey, PersistentDataType.STRING)) return; // your own summons

        double hp;
        if ("boss".equals(dead.getPersistentDataContainer().get(demonKey, PersistentDataType.STRING))) hp = 10.0;
        else if (dead.getPersistentDataContainer().has(seraphKey, PersistentDataType.STRING)) hp = 20.0;
        else if ("boss".equals(dead.getPersistentDataContainer().get(fallenKey, PersistentDataType.STRING))) hp = 20.0;
        else if (dead instanceof Player) hp = 4.0;
        else if (dead instanceof Enemy) hp = soulValue(dead.getType()) * LUST_HP_PER_SOUL;
        else return;
        stealHearts(killer, hp, dead.getLocation());
    }

    // ---------------- Soul shards (souls as echo shard items) ----------------

    private ItemStack createSoulShard(int value) {
        ItemStack shard = new ItemStack(Material.ECHO_SHARD);
        ItemMeta meta = shard.getItemMeta();
        applyItemModel(meta, "soul");
        meta.displayName(Component.text("Soul", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Worth " + fmt(value) + " soul" + (value == 1 ? "" : "s"), NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Pick it up or right-click to absorb it", NamedTextColor.DARK_GRAY)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(soulKey, PersistentDataType.INTEGER, value);
        shard.setItemMeta(meta);
        return shard;
    }

    private int soulValueOf(ItemStack item) {
        if (item == null || item.getType() != Material.ECHO_SHARD || !item.hasItemMeta()) return 0;
        Integer value = item.getItemMeta().getPersistentDataContainer().get(soulKey, PersistentDataType.INTEGER);
        return value == null ? 0 : value;
    }

    // A soul drops where a mob died. For 30 seconds only the one who earned it can take it.
    private void dropSoul(Location loc, int value, Player owner) {
        if (value <= 0) return;
        World w = loc.getWorld();
        java.util.concurrent.ThreadLocalRandom rnd = java.util.concurrent.ThreadLocalRandom.current();
        Item item = w.dropItem(loc.clone().add(0, 0.5, 0), createSoulShard(value));
        item.setVelocity(new Vector(rnd.nextDouble(-0.1, 0.1), 0.25, rnd.nextDouble(-0.1, 0.1)));
        item.setGlowing(true);
        item.setInvulnerable(true);
        item.setPickupDelay(10);
        item.customName(Component.text(value == 1 ? "Soul" : "Soul x" + fmt(value), NamedTextColor.AQUA));
        item.setCustomNameVisible(true);
        if (owner != null) {
            item.getPersistentDataContainer().set(soulDropKey, PersistentDataType.STRING,
                    owner.getUniqueId() + ";" + System.currentTimeMillis());
        }
        w.spawnParticle(Particle.SOUL, loc.clone().add(0, 1, 0), 10, 0.3, 0.4, 0.3, 0.02);
    }

    private boolean canTakeSoul(Item item, Player p) {
        String tag = item.getPersistentDataContainer().get(soulDropKey, PersistentDataType.STRING);
        if (tag == null) return true;
        String[] parts = tag.split(";");
        if (parts.length != 2) return true;
        if (parts[0].equals(p.getUniqueId().toString())) return true;
        try {
            return System.currentTimeMillis() - Long.parseLong(parts[1]) >= 30000;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    // Absorbs as many shards from the stack as fit under the soul limit; returns how many were used
    private int absorbShards(Player p, ItemStack stack, Location from) {
        int value = soulValueOf(stack);
        if (value <= 0) return 0;
        int space = SOUL_LIMIT - souls.getOrDefault(p.getUniqueId(), 0);
        if (space <= 0) return 0;
        int needed = (int) Math.ceil(space / (double) value);
        int used = Math.min(stack.getAmount(), needed);
        addSouls(p, value * used, from);
        return used;
    }

    @EventHandler
    public void onSoulPickup(EntityPickupItemEvent event) {
        Item item = event.getItem();
        if (soulValueOf(item.getItemStack()) <= 0) return;
        if (!(event.getEntity() instanceof Player p)) {
            event.setCancelled(true); // mobs never take souls
            return;
        }
        if (!canTakeSoul(item, p)) {
            event.setCancelled(true); // someone else's kill
            return;
        }
        if (souls.getOrDefault(p.getUniqueId(), 0) >= SOUL_LIMIT) return; // full: it goes into the inventory instead
        event.setCancelled(true);
        ItemStack stack = item.getItemStack();
        int used = absorbShards(p, stack, item.getLocation());
        int left = stack.getAmount() - used;
        if (left <= 0) {
            item.remove();
        } else {
            stack.setAmount(left);
            item.setItemStack(stack);
        }
    }

    @EventHandler
    public void onSoulHopper(InventoryPickupItemEvent event) {
        if (soulValueOf(event.getItem().getItemStack()) > 0) event.setCancelled(true);
    }

    // Right-click a soul in your hand to absorb it
    @EventHandler
    public void onSoulShardUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Player p = event.getPlayer();
        ItemStack held = p.getInventory().getItemInMainHand();
        if (soulValueOf(held) <= 0) return;
        event.setCancelled(true);

        int used = absorbShards(p, held, p.getLocation());
        if (used <= 0) {
            p.sendActionBar(Component.text("You can't hold any more souls", NamedTextColor.GOLD));
            return;
        }
        if (used >= held.getAmount()) {
            p.getInventory().setItemInMainHand(null);
        } else {
            held.setAmount(held.getAmount() - used);
            p.getInventory().setItemInMainHand(held);
        }
    }

    // Turn some of your souls into a shard you can drop, trade or store
    private void withdrawSouls(Player p, String[] args) {
        if (args.length < 2) {
            p.sendMessage(Component.text("Usage: /souls withdraw <amount>", NamedTextColor.RED));
            return;
        }
        int amount;
        try {
            amount = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            amount = 0;
        }
        UUID id = p.getUniqueId();
        int have = souls.getOrDefault(id, 0);
        if (amount <= 0) {
            p.sendMessage(Component.text("Give a positive number of souls.", NamedTextColor.RED));
            return;
        }
        if (amount > have) {
            p.sendMessage(Component.text("You only have " + fmt(have) + " souls.", NamedTextColor.RED));
            return;
        }
        souls.put(id, have - amount);
        soulsDirty = true;
        giveOrDrop(p, createSoulShard(amount));
        p.sendMessage(Component.text("You drew " + fmt(amount) + " souls into an echo shard. Drop it to trade it, or "
                + "right-click it to take it back.", NamedTextColor.AQUA));
    }

    // ---------------- HUD, kills and final forms ----------------

    private String fmt(int n) {
        return String.format("%,d", n);
    }

    private void addKill(Player p) {
        kills.merge(p.getUniqueId(), 1, Integer::sum);
        soulsDirty = true;
    }

    @EventHandler
    public void onPlayerKill(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer != null && !killer.equals(event.getEntity())) addKill(killer);
    }

    private void toggleHud(Player p) {
        UUID id = p.getUniqueId();
        if (hudOff.remove(id)) {
            p.sendMessage(Component.text("Soul display on.", NamedTextColor.AQUA));
        } else {
            hudOff.add(id);
            p.sendMessage(Component.text("Soul display off.", NamedTextColor.GRAY));
        }
        soulsDirty = true;
    }

    // The line above the hotbar and XP bar: souls and kills
    private void tickHud() {
        long now = System.currentTimeMillis();
        for (Player p : getServer().getOnlinePlayers()) {
            UUID id = p.getUniqueId();
            if (hudOff.contains(id)) continue;
            Long until = hudPause.get(id);
            if (until != null && now < until) continue; // another message is showing
            p.sendActionBar(buildHud(id));
        }
    }

    private String formLabel(UUID id) {
        if (!formUnlocked.contains(id)) return null;
        String race = raceKey(id);
        if (race.equals("ARCHANGEL") && !archangelPick.containsKey(id)) return "CHOOSE YOUR FORM: /souls ascend";
        String form = currentForm(id);
        if (form == null) return "FINAL FORM READY";
        return switch (form) {
            case "DEMON" -> "DEMON";
            case "SERAPH" -> "SERAPH";
            default -> "DEMON + SERAPH";
        };
    }

    private Component buildHud(UUID id) {
        int have = souls.getOrDefault(id, 0);
        int filled = (int) Math.floor(have * 20.0 / SOUL_LIMIT);
        Component hud = Component.text("✦ Souls ", NamedTextColor.AQUA)
                .append(Component.text("|".repeat(filled), NamedTextColor.AQUA))
                .append(Component.text("|".repeat(20 - filled), NamedTextColor.DARK_GRAY))
                .append(Component.text(" " + fmt(have) + " / " + fmt(SOUL_LIMIT), NamedTextColor.WHITE))
                .append(Component.text("    Kills ", NamedTextColor.RED))
                .append(Component.text(fmt(kills.getOrDefault(id, 0)), NamedTextColor.WHITE));
        double stolen = lustBonus.getOrDefault(id, 0.0);
        if (stolen > 0 && lustActive.contains(id)) {
            hud = hud.append(Component.text("    Lust +" + String.format("%.1f", stolen / 2.0) + "/"
                    + (int) (LUST_MAX_BONUS_HP / 2) + " hearts", TextColor.color(255, 79, 163)));
        }
        String label = formLabel(id);
        if (label != null) {
            hud = hud.append(Component.text("    " + label, NamedTextColor.GOLD).decoration(TextDecoration.BOLD, true));
        }
        return hud;
    }

    // Sins become Demons, Virtues become Seraphs, Fallen Angels become both, Archangels choose
    private String currentForm(UUID id) {
        if (!gamesActive || !formUnlocked.contains(id)) return null;
        return switch (raceKey(id)) {
            case "SIN" -> "DEMON";
            case "VIRTUE" -> "SERAPH";
            case "FALLEN_ANGEL" -> "BOTH";
            case "ARCHANGEL" -> archangelPick.get(id);   // null until they choose
            default -> null;
        };
    }

    private void onFinalFormUnlocked(Player p) {
        UUID id = p.getUniqueId();
        String race = raceKey(id);
        p.showTitle(Title.title(Component.text("FINAL FORM", NamedTextColor.GOLD).decoration(TextDecoration.BOLD, true),
                Component.text(fmt(SOUL_LIMIT) + " souls gathered", NamedTextColor.GRAY)));
        p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 0.8f);
        p.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, p.getLocation().add(0, 1, 0), 80, 0.6, 1.0, 0.6, 0.1);

        switch (race) {
            case "ARCHANGEL" -> sendFormChoice(p);
            case "SIN", "VIRTUE", "FALLEN_ANGEL" -> {
                if (gamesActive) {
                    playTransformation(p, currentForm(id));
                } else {
                    p.sendMessage(Component.text("Your final form awakens when the Games begin.", NamedTextColor.GRAY));
                }
            }
            default -> p.sendMessage(Component.text("A human soul can't ascend on its own. Earn a role in the trials, and your "
                    + "final form will be waiting.", NamedTextColor.GRAY));
        }
        if (!race.equals("HUMAN")) {
            getServer().broadcast(Component.text("✦ ", NamedTextColor.GOLD)
                    .append(Component.text(p.getName(), NamedTextColor.WHITE).decoration(TextDecoration.BOLD, true))
                    .append(Component.text(" has gathered " + fmt(SOUL_LIMIT) + " souls and reached their final form!",
                            NamedTextColor.GOLD)));
        }
    }

    private void sendFormChoice(Player p) {
        Component demon = Component.text("[DEMON]", NamedTextColor.DARK_RED).decoration(TextDecoration.BOLD, true)
                .clickEvent(ClickEvent.runCommand("/souls ascend demon"));
        Component seraph = Component.text("[SERAPH]", NamedTextColor.WHITE).decoration(TextDecoration.BOLD, true)
                .clickEvent(ClickEvent.runCommand("/souls ascend seraph"));
        p.sendMessage(Component.text("Choose your final form: ", NamedTextColor.GOLD)
                .append(demon).append(Component.text("  ")).append(seraph));
    }

    private void ascendCommand(Player p, String[] args) {
        UUID id = p.getUniqueId();
        if (!formUnlocked.contains(id)) {
            p.sendMessage(Component.text("Gather " + fmt(SOUL_LIMIT) + " souls to unlock your final form. You have "
                    + fmt(souls.getOrDefault(id, 0)) + ".", NamedTextColor.GRAY));
            return;
        }
        String race = raceKey(id);
        if (race.equals("ARCHANGEL")) {
            if (archangelPick.containsKey(id)) {
                p.sendMessage(Component.text("You already chose to become a "
                        + archangelPick.get(id).toLowerCase() + ".", NamedTextColor.GRAY));
                return;
            }
            if (args.length < 2) {
                sendFormChoice(p);
                return;
            }
            String pick = args[1].toLowerCase();
            if (!pick.equals("demon") && !pick.equals("seraph")) {
                sendFormChoice(p);
                return;
            }
            archangelPick.put(id, pick.toUpperCase());
            soulsDirty = true;
            if (gamesActive) playTransformation(p, pick.toUpperCase());
            else p.sendMessage(Component.text("Your final form awakens when the Games begin.", NamedTextColor.GRAY));
            return;
        }
        String label = formLabel(id);
        p.sendMessage(Component.text(label == null ? "Humans have no final form." : "Your final form: " + label
                + (gamesActive ? "" : " (awakens when the Games begin)"), NamedTextColor.GOLD));
    }

    private void playTransformation(Player p, String form) {
        String name = form.equals("DEMON") ? "A DEMON" : form.equals("SERAPH") ? "A SERAPH" : "DEMON AND SERAPH";
        NamedTextColor color = form.equals("DEMON") ? NamedTextColor.DARK_RED
                : form.equals("SERAPH") ? NamedTextColor.WHITE : NamedTextColor.LIGHT_PURPLE;
        p.showTitle(Title.title(Component.text("YOU BECOME " + name, color).decoration(TextDecoration.BOLD, true),
                Component.text("Your final form awakens", NamedTextColor.GRAY)));
        World w = p.getWorld();
        Location l = p.getLocation();
        w.strikeLightningEffect(l);
        if (!form.equals("SERAPH")) w.spawnParticle(Particle.FLAME, l.clone().add(0, 1, 0), 120, 0.8, 1.2, 0.8, 0.1);
        if (!form.equals("DEMON")) w.spawnParticle(Particle.END_ROD, l.clone().add(0, 1, 0), 120, 0.8, 1.2, 0.8, 0.1);
        w.playSound(l, Sound.ENTITY_WITHER_SPAWN, 1.5f, 0.8f);
    }

    // The permanent power-ups of a final form
    private void applyFormEffects(Player p, String form) {
        boolean demon = form.equals("DEMON") || form.equals("BOTH");
        boolean seraph = form.equals("SERAPH") || form.equals("BOTH");
        if (demon) {
            applyCharityEffect(p, PotionEffectType.STRENGTH, 3);
            applyCharityEffect(p, PotionEffectType.SPEED, 2);
            applyCharityEffect(p, PotionEffectType.FIRE_RESISTANCE, 0);
            applyCharityEffect(p, PotionEffectType.RESISTANCE, 1);
            applyCharityEffect(p, PotionEffectType.HEALTH_BOOST, 2);
        }
        if (seraph) {
            applyCharityEffect(p, PotionEffectType.REGENERATION, 2);
            applyCharityEffect(p, PotionEffectType.HEALTH_BOOST, 4);
            applyCharityEffect(p, PotionEffectType.RESISTANCE, 1);
            applyCharityEffect(p, PotionEffectType.SPEED, 1);
        }
    }

    // Draws the forms around players, and runs their auras once a second
    private void tickForms() {
        formTick++;
        for (Player p : getServer().getOnlinePlayers()) {
            UUID id = p.getUniqueId();
            String form = currentForm(id);
            if (form == null) continue;
            boolean demon = form.equals("DEMON") || form.equals("BOTH");
            boolean seraph = form.equals("SERAPH") || form.equals("BOTH");
            if (!invisTasks.containsKey(id)) { // a vanished Fallen Angel stays hidden
                if (seraph) drawSeraphForm(p, formTick);
                if (demon) drawDemonForm(p, formTick);
            }
            if (formTick % 5 == 0) {
                if (demon) demonAura(p);
                if (seraph) seraphAura(p);
            }
        }
    }

    // A ring of hellfire that burns any mob that gets close
    private void demonAura(Player p) {
        Location c = p.getLocation();
        for (Entity e : p.getNearbyEntities(5, 5, 5)) {
            if (!(e instanceof LivingEntity le) || e instanceof Player || e instanceof ArmorStand || isMinion(e)) continue;
            if (le.getLocation().distanceSquared(c) > 25) continue;
            le.setFireTicks(60);
            le.damage(2.0);
        }
    }

    // A holy glow that mends nearby allies
    private void seraphAura(Player p) {
        Location c = p.getLocation();
        for (Player other : p.getWorld().getPlayers()) {
            if (other.equals(p) || other.isDead() || other.getGameMode() == GameMode.SPECTATOR) continue;
            if (other.getLocation().distanceSquared(c) > 64) continue;
            other.setHealth(Math.min(other.getMaxHealth(), other.getHealth() + 2.0));
            other.getWorld().spawnParticle(Particle.HEART, other.getLocation().add(0, 2, 0), 2, 0.3, 0.2, 0.3, 0);
        }
    }

    private void drawFormWings(Player p, int ticks, Particle.DustOptions feather, Particle.DustOptions iris,
                               Particle.DustOptions pupil, double[][] pairs, boolean eyes) {
        World w = p.getWorld();
        Location base = p.getLocation().add(0, 1.2, 0);
        double yaw = Math.toRadians(p.getLocation().getYaw());
        double backX = Math.sin(yaw);
        double backZ = -Math.cos(yaw);
        double rightX = -Math.cos(yaw);
        double rightZ = -Math.sin(yaw);
        double flap = Math.sin(ticks * 0.6) * 8;

        for (double[] pair : pairs) {
            for (int side = -1; side <= 1; side += 2) {
                for (int f = 0; f < 4; f++) {
                    double ang = Math.toRadians(pair[1] + (pair[2] - pair[1]) * f / 3.0 + flap * pair[4]);
                    double len = pair[3] * (0.7 + 0.3 * (1 - Math.abs(f - 1.5) / 1.5));
                    for (int k = 0; k < 8; k++) {
                        double s = 0.35 + 0.4 * k;
                        if (s > len) break;
                        double lat = 0.3 + s * Math.cos(ang);
                        double up = pair[0] + s * Math.sin(ang);
                        double back = 0.25 + s * 0.1;
                        Location pt = base.clone().add(rightX * lat * side + backX * back, up, rightZ * lat * side + backZ * back);
                        w.spawnParticle(Particle.DUST, pt, 1, 0.02, 0.02, 0.02, 0, feather);
                        if (eyes && f == 1 && (k == 2 || k == 5)) {
                            w.spawnParticle(Particle.DUST, pt, 1, 0, 0, 0, 0, iris);
                            w.spawnParticle(Particle.DUST, pt, 1, 0, 0, 0, 0, pupil);
                        }
                    }
                }
            }
        }
    }

    // Wings covered in eyes, and a halo
    private void drawSeraphForm(Player p, int ticks) {
        Particle.DustOptions cream = new Particle.DustOptions(Color.fromRGB(228, 208, 172), 1.2f);
        Particle.DustOptions gold = new Particle.DustOptions(Color.fromRGB(240, 205, 90), 1.3f);
        Particle.DustOptions iris = new Particle.DustOptions(Color.fromRGB(120, 145, 125), 1.0f);
        Particle.DustOptions pupil = new Particle.DustOptions(Color.fromRGB(35, 35, 35), 0.6f);
        double[][] pairs = {{0.5, 40, 80, 2.2, 1}, {0.1, -5, 30, 3.0, 1}, {-0.3, -30, -65, 2.1, -1}};
        drawFormWings(p, ticks, cream, iris, pupil, pairs, true);

        Location halo = p.getLocation().add(0, 2.4, 0);
        for (int i = 0; i < 16; i++) {
            double a = 2 * Math.PI * i / 16;
            p.getWorld().spawnParticle(Particle.DUST, halo.clone().add(Math.cos(a) * 0.5, 0, Math.sin(a) * 0.5), 1, 0, 0, 0, 0, gold);
        }
    }

    // Blood-red wings, horns and a ring of fire
    private void drawDemonForm(Player p, int ticks) {
        Particle.DustOptions blood = new Particle.DustOptions(Color.fromRGB(120, 15, 15), 1.3f);
        Particle.DustOptions none = new Particle.DustOptions(Color.fromRGB(0, 0, 0), 0.5f);
        double[][] pairs = {{0.5, 25, 75, 3.2, 1}, {0.0, -15, 20, 2.8, 1}};
        drawFormWings(p, ticks, blood, none, none, pairs, false);
        drawHorns(p);
        p.getWorld().spawnParticle(Particle.FLAME, p.getLocation().add(0, 0.2, 0), 3, 0.4, 0.1, 0.4, 0.01);
        p.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, p.getLocation().add(0, 1.0, 0), 2, 0.4, 0.6, 0.4, 0.01);
    }

    // ---------------- The Seraph ----------------

    private void giveOrDrop(Player p, ItemStack item) {
        Map<Integer, ItemStack> leftover = p.getInventory().addItem(item);
        leftover.values().forEach(i -> p.getWorld().dropItemNaturally(p.getLocation(), i));
    }

    // Virtues and Archangels are blessed; everyone else is judged
    private String seraphModeFor(UUID id) {
        String race = raceKey(id);
        return (race.equals("VIRTUE") || race.equals("ARCHANGEL")) ? "GIFT" : "FIGHT";
    }

    private void countDemonKill(Player p) {
        UUID id = p.getUniqueId();
        int n = demonKills.merge(id, 1, Integer::sum);
        soulsDirty = true;
        if (n >= SERAPH_DEMON_KILLS) {
            if (!seraphs.containsKey(id) && seraphPending.add(id)) queueSeraph(p);
        } else {
            p.sendMessage(Component.text("Demons slain: " + n + " / " + SERAPH_DEMON_KILLS, NamedTextColor.DARK_RED));
        }
    }

    private void queueSeraph(Player p) {
        UUID id = p.getUniqueId();
        p.showTitle(Title.title(Component.text("The sky opens...", NamedTextColor.GOLD),
                Component.text(SERAPH_DEMON_KILLS + " demons slain", NamedTextColor.GRAY)));
        p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.5f, 0.6f);
        getServer().getScheduler().runTaskLater(this, () -> {
            seraphPending.remove(id);
            if (p.isOnline() && !seraphs.containsKey(id)) spawnSeraph(p, seraphModeFor(id));
        }, SERAPH_SPAWN_DELAY_TICKS);
    }

    private boolean seraphHasRoom(Location c) {
        int[][] offsets = {{0, 0, 0}, {2, 0, 0}, {-2, 0, 0}, {0, 0, 2}, {0, 0, -2}, {0, 2, 0}, {0, 4, 0}};
        for (int[] o : offsets) {
            if (!c.clone().add(o[0], o[1], o[2]).getBlock().isPassable()) return false;
        }
        return true;
    }

    private Location findSeraphSpot(Player owner) {
        Location base = owner.getLocation();
        Vector fwd = base.getDirection().setY(0);
        if (fwd.lengthSquared() < 0.001) fwd = new Vector(0, 0, 1);
        fwd.normalize();
        double[] turns = {0, 1.0, -1.0, 2.0, -2.0, Math.PI};
        for (double turn : turns) {
            Vector dir = fwd.clone().rotateAroundY(turn);
            Location spot = base.clone().add(dir.multiply(10)).add(0, 2, 0);
            if (seraphHasRoom(spot)) return spot;
        }
        return base.clone().add(0, 8, 0);
    }

    private void spawnSeraph(Player owner, String mode) {
        UUID id = owner.getUniqueId();
        if (seraphs.containsKey(id)) return;
        Location spot = findSeraphSpot(owner);
        World w = spot.getWorld();

        // The body is an invisible ghast; the wings, eyes and halo are drawn with particles
        Entity e = w.spawnEntity(spot, EntityType.GHAST);
        if (!(e instanceof LivingEntity seraph)) {
            e.remove();
            return;
        }
        boolean gift = mode.equals("GIFT");
        seraph.customName(Component.text("Seraph", NamedTextColor.GOLD).decoration(TextDecoration.BOLD, true));
        seraph.setCustomNameVisible(true);
        seraph.setInvisible(true);
        seraph.setSilent(true);
        seraph.setGravity(false);
        seraph.setRemoveWhenFarAway(false);
        seraph.setPersistent(false);
        seraph.setMaxHealth(SERAPH_HEALTH);
        seraph.setHealth(SERAPH_HEALTH);
        seraph.getPersistentDataContainer().set(seraphKey, PersistentDataType.STRING, id.toString());
        if (gift) {
            seraph.setAI(false);
            seraph.setInvulnerable(true);
        } else if (seraph instanceof Mob m) {
            m.setTarget(owner);
        }

        BossBar bar = getServer().createBossBar(gift ? "The Seraph's Blessing" : "The Seraph",
                gift ? BarColor.YELLOW : BarColor.WHITE, BarStyle.SEGMENTED_10);
        bar.addPlayer(owner);

        SeraphState st = new SeraphState();
        st.owner = id;
        st.mode = mode;
        st.entity = seraph;
        st.bar = bar;
        seraphs.put(id, st);
        st.model = new AngelModel(seraph, false, !gift, !gift, 10.0);

        w.strikeLightningEffect(spot);
        w.playSound(spot, Sound.BLOCK_BELL_RESONATE, 2.0f, 0.6f);
        w.playSound(spot, Sound.BLOCK_BEACON_AMBIENT, 2.0f, 0.5f);
        Title title = Title.title(Component.text("THE SERAPH", NamedTextColor.GOLD).decoration(TextDecoration.BOLD, true),
                Component.text(gift ? "It descends to bless you." : "It descends to judge you.", NamedTextColor.GRAY));
        for (Player p : w.getPlayers()) {
            if (p.getLocation().distanceSquared(spot) <= 100 * 100) p.showTitle(title);
        }

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                SeraphState state = seraphs.get(id);
                if (state == null || state.entity != seraph || !seraph.isValid() || seraph.isDead()) {
                    if (state != null && state.entity == seraph) endSeraph(id);
                    cancel();
                    return;
                }
                Player o = getServer().getPlayer(id);
                if (o == null) {
                    endSeraph(id);
                    cancel();
                    return;
                }
                ticks += 4;
                if (state.model != null) {
                    state.model.movement(o, ticks);
                    state.model.update(ticks);
                }

                if (state.mode.equals("GIFT")) {
                    tickSeraphGift(state, o, seraph);
                } else {
                    tickSeraphFight(state, o, seraph, ticks);
                }
            }
        }.runTaskTimer(this, 4L, 4L);
    }

    private void tickSeraphGift(SeraphState st, Player owner, LivingEntity seraph) {
        // Turn to face the one it is blessing
        Location sl = seraph.getLocation();
        sl.setDirection(owner.getLocation().toVector().subtract(sl.toVector()));
        seraph.teleport(sl);

        boolean near = owner.getWorld().equals(sl.getWorld()) && owner.getLocation().distanceSquared(sl) <= 25 * 25;
        st.idle += 4;
        if (near) {
            st.ritual += 4;
            for (int y = 0; y <= 12; y++) { // a shaft of light over the one being blessed
                owner.getWorld().spawnParticle(Particle.END_ROD, owner.getLocation().add(0, y, 0), 1, 0.15, 0, 0.15, 0.0);
            }
        }
        st.bar.setProgress(Math.min(1.0, st.ritual / (double) SERAPH_BLESSING_TICKS));

        if (st.ritual >= SERAPH_BLESSING_TICKS) {
            giveOrDrop(owner, createTemperance());
            demonKills.put(owner.getUniqueId(), 0);
            soulsDirty = true;
            owner.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, owner.getLocation().add(0, 1, 0), 80, 0.6, 1.0, 0.6, 0.3);
            owner.playSound(owner.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
            getServer().broadcast(Component.text("✦ ", NamedTextColor.GOLD)
                    .append(Component.text(owner.getName(), NamedTextColor.WHITE).decoration(TextDecoration.BOLD, true))
                    .append(Component.text(" was blessed by the Seraph with ", NamedTextColor.GOLD))
                    .append(Component.text("Temperance", NamedTextColor.BLUE).decoration(TextDecoration.BOLD, true))
                    .append(Component.text("!", NamedTextColor.GOLD)));
            endSeraph(owner.getUniqueId());
        } else if (st.idle >= SERAPH_TIMEOUT_TICKS) {
            owner.sendMessage(Component.text("The Seraph fades. It will return after another demon falls.", NamedTextColor.GRAY));
            endSeraph(owner.getUniqueId());
        }
    }

    private void tickSeraphFight(SeraphState st, Player owner, LivingEntity seraph, int ticks) {
        if (owner.isDead()) {
            owner.sendMessage(Component.text("The Seraph departs. It will return after another demon falls.", NamedTextColor.GRAY));
            endSeraph(owner.getUniqueId());
            return;
        }
        double max = seraph.getMaxHealth();
        st.bar.setProgress(Math.max(0.0, Math.min(1.0, seraph.getHealth() / max)));
        for (Player p : seraph.getWorld().getPlayers()) {
            if (p.getLocation().distanceSquared(seraph.getLocation()) <= 80 * 80) st.bar.addPlayer(p);
            else st.bar.removePlayer(p);
        }
        if (seraph instanceof Mob m && owner.getWorld().equals(seraph.getWorld())
                && owner.getLocation().distanceSquared(seraph.getLocation()) <= 64 * 64) {
            m.setTarget(owner);
        }

        if (!st.phaseTwo && seraph.getHealth() <= max / 2) {
            st.phaseTwo = true;
            Title t = Title.title(Component.text("THE SERAPH UNVEILS ITS EYES", NamedTextColor.GOLD)
                    .decoration(TextDecoration.BOLD, true), Component.text("Judgment falls faster", NamedTextColor.GRAY));
            for (Player p : seraph.getWorld().getPlayers()) {
                if (p.getLocation().distanceSquared(seraph.getLocation()) <= 80 * 80) p.showTitle(t);
            }
        }
        if (ticks % (st.phaseTwo ? 80 : 120) == 0) {
            seraphJudgment(seraph, owner);
            if (st.phaseTwo) { // in phase two, others near it are judged too
                int extra = 0;
                for (Player p : seraph.getWorld().getPlayers()) {
                    if (extra >= 2) break;
                    if (p.equals(owner) || p.getGameMode() == GameMode.SPECTATOR || p.getGameMode() == GameMode.CREATIVE) continue;
                    if (p.getLocation().distanceSquared(seraph.getLocation()) <= 40 * 40) {
                        seraphJudgment(seraph, p);
                        extra++;
                    }
                }
            }
        }
        if (ticks % 200 == 0) seraphGust(seraph);
    }

    // A circle of light marks the spot, then a pillar of light strikes it
    private void seraphJudgment(LivingEntity seraph, Player target) {
        Location spot = target.getLocation().clone();
        World w = spot.getWorld();
        Particle.DustOptions gold = new Particle.DustOptions(Color.fromRGB(240, 205, 90), 1.5f);
        new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                t += 2;
                for (int i = 0; i < 24; i++) {
                    double a = 2 * Math.PI * i / 24;
                    w.spawnParticle(Particle.DUST, spot.clone().add(Math.cos(a) * 3, 0.2, Math.sin(a) * 3), 1, 0, 0, 0, 0, gold);
                }
                if (t >= 30) {
                    for (int y = 0; y < 30; y++) {
                        w.spawnParticle(Particle.END_ROD, spot.clone().add(0, y, 0), 2, 0.25, 0, 0.25, 0.0);
                    }
                    w.playSound(spot, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.5f, 1.4f);
                    for (Player p : w.getPlayers()) {
                        if (p.getGameMode() == GameMode.CREATIVE || p.getGameMode() == GameMode.SPECTATOR) continue;
                        double dx = p.getLocation().getX() - spot.getX();
                        double dz = p.getLocation().getZ() - spot.getZ();
                        if (dx * dx + dz * dz <= 9 && Math.abs(p.getLocation().getY() - spot.getY()) <= 4) {
                            p.damage(14.0, seraph);
                        }
                    }
                    cancel();
                }
            }
        }.runTaskTimer(this, 0L, 2L);
    }

    // A beat of its wings that shoves everyone near it away
    private void seraphGust(LivingEntity seraph) {
        Location c = seraph.getLocation().add(0, 2, 0);
        World w = c.getWorld();
        for (double r = 2; r <= 10; r += 2) {
            for (int i = 0; i < 40; i++) {
                double a = 2 * Math.PI * i / 40;
                w.spawnParticle(Particle.CLOUD, c.clone().add(Math.cos(a) * r, 0, Math.sin(a) * r), 1, 0, 0, 0, 0);
            }
        }
        w.playSound(c, Sound.ENTITY_ENDER_DRAGON_FLAP, 2.0f, 0.6f);
        for (Player p : w.getPlayers()) {
            if (p.getGameMode() == GameMode.CREATIVE || p.getGameMode() == GameMode.SPECTATOR) continue;
            if (p.getLocation().distanceSquared(c) > 100) continue;
            p.damage(8.0, seraph);
            Vector away = p.getLocation().toVector().subtract(c.toVector()).setY(0);
            if (away.lengthSquared() > 0.01) p.setVelocity(away.normalize().multiply(1.4).setY(0.6));
        }
    }

    private void endSeraph(UUID id) {
        SeraphState st = seraphs.remove(id);
        if (st == null) return;
        if (st.model != null) st.model.remove();
        st.bar.removeAll();
        if (st.entity.isValid()) {
            Location l = st.entity.getLocation().add(0, 2, 0);
            l.getWorld().spawnParticle(Particle.END_ROD, l, 60, 1.5, 2.0, 1.5, 0.1);
            st.entity.remove();
        }
    }

    // Slaying the Seraph in fight mode earns Pride
    @EventHandler
    public void onSeraphDeath(EntityDeathEvent event) {
        LivingEntity dead = event.getEntity();
        String ownerText = dead.getPersistentDataContainer().get(seraphKey, PersistentDataType.STRING);
        if (ownerText == null) return;
        event.getDrops().clear();
        event.setDroppedExp(0);

        UUID ownerId;
        try {
            ownerId = UUID.fromString(ownerText);
        } catch (IllegalArgumentException ex) {
            return;
        }
        SeraphState st = seraphs.get(ownerId);
        Location loc = dead.getLocation();
        loc.getWorld().strikeLightningEffect(loc);
        loc.getWorld().spawnParticle(Particle.END_ROD, loc.clone().add(0, 2, 0), 120, 2.0, 2.0, 2.0, 0.15);
        loc.getWorld().playSound(loc, Sound.ENTITY_WITHER_DEATH, 2.0f, 1.4f);

        Player killer = dead.getKiller();
        if (killer != null) addKill(killer);
        if (st != null && st.mode.equals("FIGHT") && killer != null) {
            giveOrDrop(killer, createPride());
            dropSoul(loc, SERAPH_SOULS, killer);
            demonKills.put(ownerId, 0);
            soulsDirty = true;
            getServer().broadcast(Component.text("✦ ", NamedTextColor.GOLD)
                    .append(Component.text(killer.getName(), NamedTextColor.WHITE).decoration(TextDecoration.BOLD, true))
                    .append(Component.text(" slew the Seraph and claimed ", NamedTextColor.GOLD))
                    .append(Component.text("Pride", NamedTextColor.LIGHT_PURPLE).decoration(TextDecoration.BOLD, true))
                    .append(Component.text("!", NamedTextColor.GOLD)));
        }
        endSeraph(ownerId);
    }

    private void handleSeraph(CommandSender sender, String[] args) {
        Player target;
        if (args.length >= 1) {
            target = getServer().getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage(Component.text("Player not found: " + args[0], NamedTextColor.RED));
                return;
            }
        } else if (sender instanceof Player self) {
            target = self;
        } else {
            sender.sendMessage("Usage: /seraph <player> [gift|fight]");
            return;
        }
        String mode = seraphModeFor(target.getUniqueId());
        if (args.length >= 2) {
            if (args[1].equalsIgnoreCase("gift")) mode = "GIFT";
            else if (args[1].equalsIgnoreCase("fight")) mode = "FIGHT";
            else {
                sender.sendMessage(Component.text("Mode must be gift or fight.", NamedTextColor.RED));
                return;
            }
        }
        if (seraphs.containsKey(target.getUniqueId())) {
            sender.sendMessage(Component.text(target.getName() + " already has a Seraph.", NamedTextColor.RED));
            return;
        }
        spawnSeraph(target, mode);
        sender.sendMessage(Component.text("Summoned the Seraph (" + mode.toLowerCase() + ") for " + target.getName() + ".",
                NamedTextColor.GOLD));
    }

    // Draws the Seraph: three pairs of feathered wings covered in eyes, a central eye, and a halo
    private void drawSeraph(LivingEntity seraph, int ticks) {
        drawAngel(seraph, ticks, false);
    }

    // Draws a winged being: bright and holy, or (fallen) dark, ragged and burning
    private void drawAngel(LivingEntity seraph, int ticks, boolean fallen) {
        World w = seraph.getWorld();
        Location base = seraph.getLocation().add(0, 2.0, 0);
        double yaw = Math.toRadians(seraph.getLocation().getYaw());
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        double rx = -Math.cos(yaw);
        double rz = -Math.sin(yaw);

        Particle.DustOptions cream = fallen ? new Particle.DustOptions(Color.fromRGB(28, 24, 38), 1.5f)
                : new Particle.DustOptions(Color.fromRGB(228, 208, 172), 1.4f);
        Particle.DustOptions gold = fallen ? new Particle.DustOptions(Color.fromRGB(150, 115, 40), 1.3f)
                : new Particle.DustOptions(Color.fromRGB(240, 205, 90), 1.5f);
        Particle.DustOptions white = fallen ? new Particle.DustOptions(Color.fromRGB(150, 140, 160), 1.2f)
                : new Particle.DustOptions(Color.fromRGB(245, 240, 225), 1.2f);
        Particle.DustOptions iris = fallen ? new Particle.DustOptions(Color.fromRGB(210, 30, 30), 1.3f)
                : new Particle.DustOptions(Color.fromRGB(120, 145, 125), 1.1f);
        Particle.DustOptions pupil = new Particle.DustOptions(Color.fromRGB(35, 35, 35), 0.7f);

        // Halo
        for (int i = 0; i < 20; i++) {
            if (fallen && i >= 13 && i <= 17) continue; // a broken halo
            double a = 2 * Math.PI * i / 20;
            w.spawnParticle(Particle.DUST, base.clone().add(Math.cos(a), 2.7, Math.sin(a)), 1, 0, 0, 0, 0, gold);
        }

        // The great central eye
        Location eye = base.clone().add(fx * 0.9, 0.3, fz * 0.9);
        for (int i = 0; i < 16; i++) {
            double a = 2 * Math.PI * i / 16;
            double lat = Math.cos(a) * 0.8;
            double up = Math.sin(a) * 0.4;
            w.spawnParticle(Particle.DUST, eye.clone().add(rx * lat, up, rz * lat), 1, 0, 0, 0, 0, white);
        }
        w.spawnParticle(Particle.DUST, eye, 3, 0.15, 0.1, 0.15, 0, iris);
        w.spawnParticle(Particle.DUST, eye.clone().add(fx * 0.1, 0, fz * 0.1), 1, 0, 0, 0, 0, pupil);
        if (fallen) w.spawnParticle(Particle.SOUL_FIRE_FLAME, base, 6, 1.5, 1.5, 1.5, 0.02);

        // Wings: {root height, start angle, end angle, length, flap direction}
        double flap = Math.sin(ticks * 0.15) * 10;
        double[][] pairs = {
                {0.9, 40, 80, 4.2, 1},      // upper pair, swept up
                {0.3, -5, 30, 5.6, 1},      // middle pair, wide
                {-0.3, -30, -65, 4.0, -1}   // lower pair, swept down
        };
        for (double[] pair : pairs) {
            for (int side = -1; side <= 1; side += 2) {
                for (int f = 0; f < 5; f++) {
                    double ang = Math.toRadians(pair[1] + (pair[2] - pair[1]) * f / 4.0 + flap * pair[4]);
                    double len = pair[3] * (0.65 + 0.35 * (1 - Math.abs(f - 2) / 2.0)); // middle feathers longest
                    for (int k = 0; k < 9; k++) {
                        double s = 0.6 + 0.5 * k;
                        if (s > len) break;
                        double lat = 0.8 + s * Math.cos(ang);
                        double up = pair[0] + s * Math.sin(ang);
                        double back = 0.2 + s * 0.12;
                        Location pt = base.clone().add(rx * lat * side - fx * back, up, rz * lat * side - fz * back);
                        if (!fallen || java.util.concurrent.ThreadLocalRandom.current().nextInt(4) != 0) { // fallen wings are tattered
                            w.spawnParticle(Particle.DUST, pt, 1, 0.03, 0.03, 0.03, 0, cream);
                        }
                        if (f == 2 && (k == 2 || k == 5 || k == 8)) { // an eye on the wing
                            w.spawnParticle(Particle.DUST, pt, 1, 0, 0, 0, 0, iris);
                            w.spawnParticle(Particle.DUST, pt, 1, 0, 0, 0, 0, pupil);
                        }
                    }
                }
            }
        }
    }

    // ---------------- Resource pack (3D models) ----------------

    // Only gives items the pack's model when it is turned on, so players without the pack never see a missing model
    private void applyItemModel(ItemMeta meta, String id) {
        if (getConfig().getBoolean("resourcepack.models", false)) {
            meta.setItemModel(new NamespacedKey(this, id));
        }
    }

    private String modelIdFor(ItemStack item) {
        if (item == null || item.getType().isAir()) return null;
        if (isWrath(item)) return "wrath";
        if (isPatience(item)) return "patience";
        if (isSloth(item)) return "sloth";
        if (isDiligence(item)) return "diligence";
        if (isEnvy(item)) return "envy";
        if (isCharity(item)) return "charity";
        if (isGluttony(item)) return "gluttony";
        if (isGreed(item)) return "greed";
        if (isTemperance(item)) return "temperance";
        if (isPride(item)) return "pride";
        if (isLust(item)) return "lust";
        if (isDogsRod(item)) return "dogs";
        if (soulValueOf(item) > 0) return "soul";
        return null;
    }

    private void handleWrathPack(CommandSender sender, String[] args) {
        String sub = args.length == 0 ? "status" : args[0].toLowerCase();
        boolean on = getConfig().getBoolean("resourcepack.models", false);
        switch (sub) {
            case "on", "off" -> {
                if (!sender.hasPermission("wrathpack.admin")) {
                    sender.sendMessage(Component.text("You can't use that.", NamedTextColor.RED));
                    return;
                }
                getConfig().set("resourcepack.models", sub.equals("on"));
                saveConfig();
                sender.sendMessage(Component.text("3D models are now " + sub.toUpperCase()
                        + " for newly created items. Use /wrathpack refresh to update items you already hold.",
                        NamedTextColor.GREEN));
            }
            case "refresh" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage("Only players hold items.");
                    return;
                }
                PlayerInventory inv = p.getInventory();
                int changed = 0;
                for (int i = 0; i < inv.getSize(); i++) {
                    ItemStack item = inv.getItem(i);
                    String id = modelIdFor(item);
                    if (id == null) continue;
                    ItemMeta meta = item.getItemMeta();
                    meta.setItemModel(on ? new NamespacedKey(this, id) : null);
                    item.setItemMeta(meta);
                    inv.setItem(i, item);
                    changed++;
                }
                p.sendMessage(Component.text("Updated " + changed + " item" + (changed == 1 ? "" : "s")
                        + (on ? " to use the 3D models." : " back to normal."), NamedTextColor.GREEN));
            }
            default -> sender.sendMessage(Component.text("3D models are " + (on ? "ON" : "OFF")
                    + ". Use /wrathpack <on|off|refresh>.", NamedTextColor.GRAY));
        }
    }

    // ---------------- Block models (real blocks, drawn with display entities) ----------------

    private final Set<Display> trackedDisplays = new HashSet<>();
    private final Map<UUID, List<BlockDisplay>> ringBlocks = new HashMap<>();
    private static final Material[] TENTACLE_MATS = {Material.NETHER_WART_BLOCK, Material.RED_NETHER_BRICKS,
            Material.NETHER_WART_BLOCK, Material.RED_CONCRETE};
    private static final Material[] GREAT_TENTACLE_MATS = {Material.NETHER_WART_BLOCK, Material.RED_NETHER_BRICKS,
            Material.CRIMSON_HYPHAE, Material.RED_CONCRETE};

    private static class Chain {
        final List<BlockDisplay> parts = new ArrayList<>();
        Location origin;
    }

    private void killDisplay(Display d) {
        if (d == null) return;
        trackedDisplays.remove(d);
        if (d.isValid()) d.remove();
    }

    private void clearAllDisplays() {
        for (Display d : new ArrayList<>(trackedDisplays)) {
            if (d.isValid()) d.remove();
        }
        trackedDisplays.clear();
    }

    private void removeRingBlocks(UUID id) {
        List<BlockDisplay> list = ringBlocks.remove(id);
        if (list != null) list.forEach(this::killDisplay);
    }

    // Makes teleports glide instead of snap, on servers that support it
    private void smoothTeleport(Display d, int ticks) {
        try {
            Display.class.getMethod("setTeleportDuration", int.class).invoke(d, ticks);
        } catch (ReflectiveOperationException ignored) {
            // older servers just snap
        }
    }

    // A display's own yaw and pitch would turn everything drawn on it, so they are always kept at zero
    private Location flat(Location l) {
        Location f = l.clone();
        f.setYaw(0f);
        f.setPitch(0f);
        return f;
    }

    private void moveDisplay(Display d, Location to) {
        d.teleport(flat(to));
    }

    private BlockDisplay spawnBlockDisplay(Location at, Material material, boolean bright) {
        BlockDisplay d = at.getWorld().spawn(flat(at), BlockDisplay.class, bd -> {
            bd.setBlock(material.createBlockData());
            bd.setPersistent(false);
            bd.setDisplayWidth(24f);
            bd.setDisplayHeight(24f);
            bd.setViewRange(2.0f);
            bd.setInterpolationDuration(2);
            bd.setInterpolationDelay(0);
            if (bright) bd.setBrightness(new Display.Brightness(15, 15));
        });
        trackedDisplays.add(d);
        smoothTeleport(d, 2);
        return d;
    }

    // Puts a block's centre at "offset" from the display's position, turned by rot and stretched by scale
    private Transformation blockTransform(Vector3f offset, Quaternionf rot, Vector3f scale) {
        Vector3f t = new Vector3f(offset);
        Vector3f half = new Vector3f(scale).mul(0.5f).rotate(rot);
        t.sub(half);
        return new Transformation(t, new Quaternionf(rot), new Vector3f(scale), new Quaternionf());
    }

    private void setTransform(Display d, Transformation t, int interpolationTicks) {
        d.setInterpolationDelay(0);
        d.setInterpolationDuration(interpolationTicks);
        d.setTransformation(t);
    }

    private Vector bezier(Vector p0, Vector p1, Vector p2, double t) {
        double u = 1 - t;
        return p0.clone().multiply(u * u).add(p1.clone().multiply(2 * u * t)).add(p2.clone().multiply(t * t));
    }

    private Chain createChain(Location root, int segments, Material[] mats, Material tip) {
        Chain c = new Chain();
        c.origin = root.clone();
        for (int i = 0; i < segments; i++) {
            boolean last = i == segments - 1;
            c.parts.add(spawnBlockDisplay(root, last ? tip : mats[i % mats.length], last));
        }
        return c;
    }

    private void moveChain(Chain c, Location newOrigin) {
        if (c == null) return;
        c.origin = newOrigin.clone();
        for (BlockDisplay d : c.parts) moveDisplay(d, newOrigin);
    }

    private void removeChain(Chain c) {
        if (c == null) return;
        for (BlockDisplay d : c.parts) killDisplay(d);
        c.parts.clear();
    }

    // Lays the chain of blocks along a curve, thick at the base and thin at the tip
    private void updateChain(Chain c, Vector p0, Vector p1, Vector p2, double widthBase, double widthTip, int interp) {
        int n = c.parts.size();
        if (n == 0) return;
        Vector origin = c.origin.toVector();
        double segLen = (p0.distance(p1) + p1.distance(p2)) / n;
        for (int i = 0; i < n; i++) {
            double t = n == 1 ? 0 : (double) i / (n - 1);
            Vector pt = bezier(p0, p1, p2, t);
            Vector tan = bezier(p0, p1, p2, Math.min(1.0, t + 0.02)).subtract(bezier(p0, p1, p2, Math.max(0.0, t - 0.02)));
            if (tan.lengthSquared() < 1e-8) tan = new Vector(0, 1, 0);
            tan.normalize();
            double w = widthBase + (widthTip - widthBase) * t;
            double len = Math.max(w, segLen * 1.3);
            Quaternionf rot = new Quaternionf().rotationTo(new Vector3f(0, 1, 0),
                    new Vector3f((float) tan.getX(), (float) tan.getY(), (float) tan.getZ()));
            Vector3f off = new Vector3f((float) (pt.getX() - origin.getX()), (float) (pt.getY() - origin.getY()),
                    (float) (pt.getZ() - origin.getZ()));
            setTransform(c.parts.get(i), blockTransform(off, rot, new Vector3f((float) w, (float) len, (float) w)), interp);
        }
    }

    // A glowing beam made of one long stretched block that thins out and vanishes
    private void blockBeam(Location from, Vector dir, double length, Material mat, float thickness, int life) {
        Vector d = dir.clone().normalize();
        Location mid = from.clone().add(d.clone().multiply(length / 2));
        BlockDisplay bd = spawnBlockDisplay(mid, mat, true);
        Quaternionf rot = new Quaternionf().rotationTo(new Vector3f(0, 0, 1),
                new Vector3f((float) d.getX(), (float) d.getY(), (float) d.getZ()));
        setTransform(bd, blockTransform(new Vector3f(), rot, new Vector3f(thickness, thickness, (float) length)), 1);
        getServer().getScheduler().runTaskLater(this, () -> {
            if (bd.isValid()) {
                setTransform(bd, blockTransform(new Vector3f(), rot, new Vector3f(0.02f, 0.02f, (float) length)), life);
            }
        }, 2L);
        getServer().getScheduler().runTaskLater(this, () -> killDisplay(bd), life + 4L);
    }

    // ---------------- Seraph and Fallen Angel models ----------------

    private enum PartKind { STATIC, FEATHER, WING_EYE, HALO, LIMB }

    private static class ModelPart {
        PartKind kind = PartKind.STATIC;
        Material mat;
        boolean bright;
        float cx, cy, cz, sx, sy, sz, rx, ry, rz;          // a fixed block (angles in degrees)
        int side;                                          // wings: -1 left, +1 right
        float rootY, zOff, theta, len, flapDir, along;     // wings
        float haloAngle, haloRadius, haloY;                // halo
        float px, py, pz, limbLen, limbAt, baseAngle, swing, phaseSign;   // arms and legs hang from a pivot and swing
        boolean arm;
    }

    // A blocky, mob-like body with a halo, swinging arms and legs, and layered wings, all made of real blocks.
    // It hovers low over the ground, and every so often lands, folds its wings and walks.
    private class AngelModel {
        final LivingEntity boss;
        final boolean fallen;
        final boolean hostile;        // walks up and strikes
        final boolean aiWanted;       // turn the ghast's own flying AI off while walking
        final double meleeDamage;
        final double stopDistance;
        final List<ModelPart> parts = new ArrayList<>();
        final List<BlockDisplay> displays = new ArrayList<>();
        Location lastBase;
        boolean walking = false;
        boolean walkMoving = false;
        int modeUntil;
        int attackCd = 0;
        int slam = 0;
        double walkPhase = 0;
        double fold = 0;

        AngelModel(LivingEntity boss, boolean fallen, boolean hostile, boolean aiWanted, double meleeDamage) {
            this.boss = boss;
            this.fallen = fallen;
            this.hostile = hostile;
            this.aiWanted = aiWanted;
            this.meleeDamage = meleeDamage;
            this.stopDistance = hostile ? 2.4 : 6.0;
            this.modeUntil = java.util.concurrent.ThreadLocalRandom.current().nextInt(60, 140);
            buildParts();
            Location base = boss.getLocation();
            for (ModelPart p : parts) displays.add(spawnBlockDisplay(base, p.mat, p.bright));
            update(0);
        }

        void remove() {
            for (BlockDisplay d : displays) killDisplay(d);
            displays.clear();
        }

        private void st(Material m, double cx, double cy, double cz, double sx, double sy, double sz,
                        double rx, double ry, double rz, boolean bright) {
            ModelPart p = new ModelPart();
            p.mat = m;
            p.bright = bright;
            p.cx = (float) cx; p.cy = (float) cy; p.cz = (float) cz;
            p.sx = (float) sx; p.sy = (float) sy; p.sz = (float) sz;
            p.rx = (float) rx; p.ry = (float) ry; p.rz = (float) rz;
            parts.add(p);
        }

        private void st(Material m, double cx, double cy, double cz, double sx, double sy, double sz, boolean bright) {
            st(m, cx, cy, cz, sx, sy, sz, 0, 0, 0, bright);
        }

        // A box that hangs from a pivot and swings forward and back (an arm, a leg, a hand, a foot)
        private void limb(Material m, double px, double py, double pz, double len, double at,
                          double sx, double sy, double sz, double baseAngle, double swing, double phaseSign, boolean arm) {
            ModelPart p = new ModelPart();
            p.kind = PartKind.LIMB;
            p.mat = m;
            p.px = (float) px; p.py = (float) py; p.pz = (float) pz;
            p.limbLen = (float) len; p.limbAt = (float) at;
            p.sx = (float) sx; p.sy = (float) sy; p.sz = (float) sz;
            p.baseAngle = (float) baseAngle; p.swing = (float) swing; p.phaseSign = (float) phaseSign;
            p.arm = arm;
            parts.add(p);
        }

        private void buildParts() {
            Material robe = fallen ? Material.BLACK_CONCRETE : Material.WHITE_CONCRETE;
            Material body = fallen ? Material.COAL_BLOCK : Material.QUARTZ_BLOCK;
            Material head = fallen ? Material.POLISHED_BLACKSTONE : Material.QUARTZ_BLOCK;
            Material trim = fallen ? Material.CRYING_OBSIDIAN : Material.GOLD_BLOCK;
            Material hand = fallen ? Material.POLISHED_BLACKSTONE : Material.SMOOTH_QUARTZ;
            Material leg = fallen ? Material.BLACKSTONE : Material.WHITE_CONCRETE;
            Material foot = fallen ? Material.POLISHED_BLACKSTONE : Material.GOLD_BLOCK;

            // robe, torso and sash
            st(robe, 0, 1.3, 0, 1.5, 0.7, 1.0, false);
            st(robe, fallen ? 0.12 : 0, 1.72, 0, 1.3, 0.4, 0.9, 0, 0, fallen ? 5 : 0, false);
            st(body, 0, 2.25, 0, 1.05, 0.85, 0.7, false);
            st(trim, 0, 1.9, 0, 1.1, 0.16, 0.75, true);

            // legs and feet, arms and hands: they swing when it walks
            for (int s = -1; s <= 1; s += 2) {
                limb(leg, s * 0.28, 0.95, 0, 0.95, 0.5, 0.34, 0.95, 0.34, 8, 35, s, false);
                limb(foot, s * 0.28, 0.95, 0, 0.95, 1.0, 0.36, 0.14, 0.5, 8, 35, s, false);
                limb(body, s * 0.72, 2.6, 0.1, 0.85, 0.5, 0.3, 0.85, 0.3, -25, 30, -s, true);
                limb(hand, s * 0.72, 2.6, 0.1, 0.85, 1.0, 0.28, 0.28, 0.28, -25, 30, -s, true);
            }

            // head and face
            st(head, 0, 3.0, 0, 0.78, 0.78, 0.78, false);
            if (fallen) {
                for (int s = -1; s <= 1; s += 2) {
                    st(Material.RED_CONCRETE, s * 0.19, 3.05, 0.395, 0.2, 0.1, 0.02, true);        // burning eyes
                    st(Material.POLISHED_BLACKSTONE, s * 0.28, 3.6, 0, 0.14, 0.5, 0.14, 0, 0, -25 * s, false); // horns
                }
                st(Material.MAGMA_BLOCK, 0, 2.3, 0.36, 0.3, 0.55, 0.03, true);                     // a glowing crack in the chest
                st(Material.CRYING_OBSIDIAN, 0.28, 2.1, 0.36, 0.12, 0.35, 0.03, true);
                st(Material.CRYING_OBSIDIAN, -0.3, 2.45, 0.36, 0.1, 0.3, 0.03, true);
            } else {
                st(Material.GOLD_BLOCK, 0, 3.42, 0, 0.82, 0.1, 0.82, true);                          // a circlet
                for (int s = -1; s <= 1; s += 2) {
                    st(Material.WHITE_CONCRETE, s * 0.19, 3.05, 0.395, 0.22, 0.15, 0.02, true);
                    st(Material.GREEN_CONCRETE, s * 0.19, 3.05, 0.41, 0.1, 0.1, 0.02, false);
                    st(Material.BLACK_CONCRETE, s * 0.19, 3.05, 0.42, 0.04, 0.06, 0.02, false);
                }
                // the great eye on the chest
                st(Material.WHITE_CONCRETE, 0, 2.3, 0.36, 0.55, 0.32, 0.03, true);
                st(Material.GREEN_CONCRETE, 0, 2.3, 0.38, 0.22, 0.22, 0.03, false);
                st(Material.BLACK_CONCRETE, 0, 2.3, 0.4, 0.09, 0.14, 0.03, false);
            }

            // the halo: whole for the Seraph, broken for the Fallen Angel
            int ring = 12;
            for (int i = 0; i < ring; i++) {
                if (fallen && i > 6) continue;
                ModelPart h = new ModelPart();
                h.kind = PartKind.HALO;
                h.mat = Material.GOLD_BLOCK;
                h.bright = !fallen;
                h.haloAngle = (float) (2 * Math.PI * i / ring);
                h.haloRadius = 0.9f;
                h.haloY = 3.95f;
                parts.add(h);
            }
            if (fallen) { // pieces of the halo falling away
                st(Material.GOLD_BLOCK, 0.7, 3.3, -0.5, 0.2, 0.2, 0.2, 20, 30, 10, false);
                st(Material.GOLD_BLOCK, -0.8, 2.9, -0.2, 0.18, 0.18, 0.18, 35, 10, 40, false);
                st(Material.GOLD_BLOCK, 0.2, 2.6, -0.8, 0.16, 0.16, 0.16, 10, 50, 20, false);
            }

            // three pairs of wings: {root height, start angle, end angle, longest feather, flap direction, depth}
            double[][] pairs = {{2.75, 50, 85, 2.6, 1, -0.30}, {2.45, -5, 35, 3.6, 1, -0.40}, {2.10, -35, -70, 2.6, -1, -0.50}};
            for (int pi = 0; pi < pairs.length; pi++) {
                double[] pr = pairs[pi];
                for (int side = -1; side <= 1; side += 2) {
                    for (int f = 0; f < 5; f++) {
                        if (fallen && (f + pi * 2 + (side > 0 ? 1 : 0)) % 4 == 3) continue;   // tattered: feathers missing
                        double len = pr[3] * (0.65 + 0.35 * (1 - Math.abs(f - 2) / 2.0)) * (fallen ? 0.8 + 0.1 * ((f + pi) % 3) : 1.0);
                        ModelPart w = new ModelPart();
                        w.kind = PartKind.FEATHER;
                        w.mat = fallen ? (f % 2 == 0 ? Material.BLACK_CONCRETE : Material.COAL_BLOCK)
                                : (f % 2 == 0 ? Material.BONE_BLOCK : Material.WHITE_WOOL);
                        w.side = side;
                        w.rootY = (float) pr[0];
                        w.theta = (float) (pr[1] + (pr[2] - pr[1]) * f / 4.0);
                        w.len = (float) len;
                        w.flapDir = (float) pr[4];
                        w.zOff = (float) pr[5];
                        parts.add(w);
                        if (f == 2) { // eyes along the middle feather
                            double[] spots = fallen ? new double[]{0.6} : new double[]{0.5, 0.8};
                            for (double along : spots) {
                                for (int layer = 0; layer < 2; layer++) {
                                    ModelPart e = new ModelPart();
                                    e.kind = PartKind.WING_EYE;
                                    e.side = side;
                                    e.rootY = w.rootY;
                                    e.theta = w.theta;
                                    e.len = w.len;
                                    e.flapDir = w.flapDir;
                                    e.zOff = w.zOff;
                                    e.along = (float) along;
                                    e.bright = layer == 0;
                                    e.mat = layer == 0 ? (fallen ? Material.RED_CONCRETE : Material.WHITE_CONCRETE) : Material.BLACK_CONCRETE;
                                    float size = layer == 0 ? 0.16f : 0.07f;
                                    e.sx = size; e.sy = size; e.sz = layer == 0 ? 0.04f : 0.05f;
                                    parts.add(e);
                                }
                            }
                        }
                    }
                }
            }
        }

        private double groundBelow(Location loc) {
            RayTraceResult r = loc.getWorld().rayTraceBlocks(loc.clone().add(0, 2, 0), new Vector(0, -1, 0), 40,
                    FluidCollisionMode.NEVER, true);
            return r == null ? loc.getY() : r.getHitPosition().getY();
        }

        private boolean roomAt(Location loc) {
            for (int y = 0; y <= 3; y++) {
                if (!loc.clone().add(0, y, 0).getBlock().isPassable()) return false;
            }
            return true;
        }

        // Keeps it close to the ground, and every so often has it land, fold its wings and walk toward its target
        void movement(LivingEntity target, int ticks) {
            if (!boss.isValid()) return;
            java.util.concurrent.ThreadLocalRandom rnd = java.util.concurrent.ThreadLocalRandom.current();
            if (ticks >= modeUntil) {
                walking = !walking;
                modeUntil = ticks + (walking ? rnd.nextInt(100, 161) : rnd.nextInt(160, 261));
                if (aiWanted) boss.setAI(!walking);
            }

            Location loc = boss.getLocation();
            double wantY = groundBelow(loc) + (walking ? 0.0 : 1.2);
            double dy = wantY - loc.getY();
            Location next = loc.clone();
            boolean changed = false;
            if (Math.abs(dy) > 0.05) {
                next.add(0, Math.max(-0.7, Math.min(0.5, dy * 0.5)), 0);
                changed = true;
            }

            walkMoving = false;
            if (walking && target != null && target.getWorld().equals(loc.getWorld())) {
                Vector to = target.getLocation().toVector().subtract(loc.toVector()).setY(0);
                double dist = to.length();
                if (dist > 0.01) {
                    to.normalize();
                    next.setDirection(to);
                    next.setPitch(0f);
                    changed = true;
                    if (dist > stopDistance) {
                        Location ahead = next.clone().add(to.clone().multiply(Math.min(0.8, dist - stopDistance)));
                        if (roomAt(ahead)) {
                            next = ahead;
                            walkMoving = true;
                        }
                    }
                    if (hostile && attackCd <= 0 && dist <= stopDistance + 1.6) {   // a heavy blow when it reaches you
                        attackCd = 6;
                        slam = 2;
                        target.damage(meleeDamage, boss);
                        target.setVelocity(to.clone().multiply(0.9).setY(0.45));
                        boss.getWorld().playSound(loc, Sound.ENTITY_IRON_GOLEM_ATTACK, 1.2f, 0.6f);
                        boss.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0, 1, 0), 12, 0.3, 0.4, 0.3, 0.2);
                    }
                }
            }
            if (changed) boss.teleport(next);
            if (walkMoving && ticks % 8 == 0) boss.getWorld().playSound(loc, Sound.ENTITY_WARDEN_STEP, 1.0f, 0.8f);
            if (attackCd > 0) attackCd--;
            if (slam > 0) slam--;
        }

        void update(int ticks) {
            if (!boss.isValid()) return;
            Location base = boss.getLocation();
            boolean moved = lastBase == null || lastBase.getWorld() != base.getWorld() || lastBase.distanceSquared(base) > 0.0004;
            lastBase = base.clone();
            Quaternionf yawQ = new Quaternionf().rotateY((float) -Math.toRadians(base.getYaw()));
            if (walkMoving) walkPhase += 0.9;
            fold += ((walking ? 1.0 : 0.0) - fold) * 0.35;
            double flap = Math.sin(ticks * 0.12) * Math.toRadians(fallen ? 14 : 10) * (1 - 0.8 * fold);
            double step = walking ? Math.sin(walkPhase) : Math.sin(ticks * 0.1) * 0.12;
            float bob = walking ? (float) (Math.abs(Math.sin(walkPhase)) * 0.1) : (float) (Math.sin(ticks * 0.1) * 0.08);

            for (int i = 0; i < parts.size(); i++) {
                ModelPart p = parts.get(i);
                BlockDisplay d = displays.get(i);
                if (!d.isValid()) continue;
                Vector3f local;
                Quaternionf rot;
                Vector3f scale;
                switch (p.kind) {
                    case FEATHER, WING_EYE -> {
                        double rest = Math.toRadians(p.theta) + flap * p.flapDir;
                        double foldTo = Math.toRadians(p.flapDir < 0 ? -80 : 80);   // folded: upper wings up, lower ones down
                        double a = rest + (foldTo - rest) * fold;
                        double dx = p.side * Math.cos(a);
                        double dy = Math.sin(a);
                        Vector3f root = new Vector3f(p.side * 0.55f, p.rootY, p.zOff);
                        if (p.kind == PartKind.FEATHER) {
                            local = new Vector3f(root).add((float) (dx * p.len / 2), (float) (dy * p.len / 2), 0f);
                            rot = new Quaternionf().rotateZ((float) Math.atan2(-dx, dy));
                            scale = new Vector3f(0.34f, p.len, 0.07f);
                        } else {
                            local = new Vector3f(root).add((float) (dx * p.len * p.along), (float) (dy * p.len * p.along), 0.05f);
                            rot = new Quaternionf();
                            scale = new Vector3f(p.sx, p.sy, p.sz);
                        }
                    }
                    case HALO -> {
                        double a = p.haloAngle + ticks * 0.05;
                        local = new Vector3f((float) (Math.cos(a) * p.haloRadius), p.haloY, (float) (Math.sin(a) * p.haloRadius));
                        rot = new Quaternionf().rotateY((float) -a);
                        scale = new Vector3f(0.24f, 0.12f, 0.24f);
                    }
                    case LIMB -> {
                        double a = Math.toRadians(p.baseAngle) + Math.toRadians(p.swing) * step * p.phaseSign;
                        if (p.arm && slam > 0) a = Math.toRadians(-110);               // arms raised for a blow
                        double reach = p.limbLen * p.limbAt;
                        local = new Vector3f(p.px, p.py - (float) (reach * Math.cos(a)), p.pz - (float) (reach * Math.sin(a)));
                        rot = new Quaternionf().rotateX((float) a);
                        scale = new Vector3f(p.sx, p.sy, p.sz);
                    }
                    default -> {
                        local = new Vector3f(p.cx, p.cy, p.cz);
                        rot = new Quaternionf().rotationZYX((float) Math.toRadians(p.rz), (float) Math.toRadians(p.ry),
                                (float) Math.toRadians(p.rx));
                        scale = new Vector3f(p.sx, p.sy, p.sz);
                    }
                }
                local.y += bob;
                Quaternionf finalRot = new Quaternionf(yawQ).mul(rot);
                Vector3f offset = new Vector3f(local).rotate(yawQ);
                if (moved) moveDisplay(d, base);
                setTransform(d, blockTransform(offset, finalRot, scale), 4);
            }
        }
    }

    // ---------------- Wrath tentacles ----------------

    private boolean tentacleCanAffect(Entity e, Player caster) {
        if (!(e instanceof LivingEntity) || e instanceof ArmorStand || e.equals(caster) || isMinion(e)) return false;
        return !(e instanceof Player sp && (sp.getGameMode() == GameMode.SPECTATOR || sp.getGameMode() == GameMode.CREATIVE));
    }

    private String formatDuration(long ms) {
        long totalMin = ms / 60000;
        if (totalMin >= 60) return (totalMin / 60) + "h " + (totalMin % 60) + "m";
        if (totalMin >= 2) return totalMin + " min";
        return (long) Math.ceil(ms / 1000.0) + "s";
    }

    private void drawCurve(World w, Vector p0, Vector p1, Vector p2, int samples, Particle.DustOptions body,
                           Particle.DustOptions accent, int count, double spread) {
        for (int i = 0; i <= samples; i++) {
            double t = (double) i / samples;
            double u = 1 - t;
            Vector pt = p0.clone().multiply(u * u).add(p1.clone().multiply(2 * u * t)).add(p2.clone().multiply(t * t));
            w.spawnParticle(Particle.DUST, pt.toLocation(w), count, spread, spread, spread, 0, i % 3 == 0 ? accent : body);
        }
    }

    // Shift + right-click: five tentacles burst from the ground, seize things near you and crush them
    private void wrathTentacles(Player p) {
        UUID id = p.getUniqueId();
        long now = System.currentTimeMillis();
        Long last = tentacleCooldowns.get(id);
        if (last != null && now - last < TENTACLE_COOLDOWN_MS) {
            sendCooldown(p, "Tentacles", TENTACLE_COOLDOWN_MS - (now - last));
            return;
        }
        tentacleCooldowns.put(id, now);

        World w = p.getWorld();
        Location pl = p.getLocation();
        java.util.concurrent.ThreadLocalRandom rnd = java.util.concurrent.ThreadLocalRandom.current();
        Set<UUID> grabbed = new HashSet<>();
        List<Tentacle> list = new ArrayList<>();
        for (int i = 0; i < TENTACLE_COUNT; i++) {
            double a = 2 * Math.PI * i / TENTACLE_COUNT + rnd.nextDouble(0.4);
            Tentacle t = new Tentacle();
            t.root = pl.clone().add(Math.cos(a) * 4, 0, Math.sin(a) * 4);
            t.phase = rnd.nextDouble(2 * Math.PI);
            t.chain = createChain(t.root, 9, TENTACLE_MATS, Material.MAGMA_BLOCK);
            list.add(t);
        }
        w.playSound(pl, Sound.ENTITY_WARDEN_DIG, 1.5f, 0.7f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!p.isOnline() || p.isDead() || ticks >= TENTACLE_DURATION_TICKS) {
                    for (Tentacle t : list) {
                        if (t.target != null && t.target.isValid()) {
                            t.target.setVelocity(new Vector(0, 0.7, 0)); // flung into the air when released
                        }
                        removeChain(t.chain);
                    }
                    cancel();
                    return;
                }
                ticks += 2;
                for (Tentacle t : list) updateTentacle(p, t, ticks, grabbed);
            }
        }.runTaskTimer(this, 0L, 2L);
    }

    private void updateTentacle(Player p, Tentacle t, int ticks, Set<UUID> grabbed) {
        World w = t.root.getWorld();

        // Look for something to grab
        if (t.target == null || !t.target.isValid() || t.target.isDead()) {
            if (t.target != null) grabbed.remove(t.target.getUniqueId());
            t.target = null;
            LivingEntity best = null;
            double bestDist = TENTACLE_RANGE * TENTACLE_RANGE;
            for (Entity e : p.getNearbyEntities(TENTACLE_RANGE, TENTACLE_RANGE, TENTACLE_RANGE)) {
                if (!tentacleCanAffect(e, p) || grabbed.contains(e.getUniqueId())) continue;
                double d = e.getLocation().distanceSquared(p.getLocation());
                if (d < bestDist) {
                    bestDist = d;
                    best = (LivingEntity) e;
                }
            }
            if (best != null) {
                t.target = best;
                grabbed.add(best.getUniqueId());
                Vector away = p.getLocation().toVector().subtract(best.getLocation().toVector()).setY(0);
                if (away.lengthSquared() < 0.01) away = new Vector(1, 0, 0);
                t.root = best.getLocation().clone().add(away.normalize().multiply(1.5)); // it bursts up beside its prey
                moveChain(t.chain, t.root);
                t.born = ticks;
                w.playSound(best.getLocation(), Sound.ENTITY_WARDEN_TENDRIL_CLICKS, 1.5f, 0.6f);
            }
        }

        Location tip;
        if (t.target != null) {
            LivingEntity target = t.target;
            Location hold = t.root.clone().add(0, 2.5, 0);
            Vector pull = hold.toVector().subtract(target.getLocation().toVector());
            if (pull.length() > 0.15) {
                pull.multiply(0.35);
                if (pull.length() > 0.8) pull.normalize().multiply(0.8);
                target.setVelocity(pull);
            }
            target.setFallDistance(0f);
            tip = target.getLocation().add(0, 1.0, 0);
            if (ticks > t.born && (ticks - t.born) % TENTACLE_HIT_INTERVAL_TICKS == 0) {
                target.setNoDamageTicks(0);
                target.damage(TENTACLE_DAMAGE, p);
                w.spawnParticle(Particle.DAMAGE_INDICATOR, tip, 3, 0.3, 0.3, 0.3, 0.0);
            }
        } else {
            double a = t.phase + ticks * 0.2;
            tip = t.root.clone().add(Math.cos(a) * 1.5, 3 + Math.sin(ticks * 0.3) * 0.8, Math.sin(a) * 1.5);
        }

        // Draw it: grows out of the ground, then follows its prey
        double growth = Math.min(1.0, (ticks - t.born + 2) / 8.0);
        Vector r = t.root.toVector();
        Vector tipV = r.clone().add(tip.toVector().subtract(r).multiply(growth));
        Vector span = tipV.clone().subtract(r);
        Vector perp = new Vector(-span.getZ(), 0, span.getX());
        if (perp.lengthSquared() > 0.0001) perp.normalize();
        else perp = new Vector(1, 0, 0);
        Vector ctrl = r.clone().add(tipV).multiply(0.5).add(new Vector(0, 2.2 * growth, 0))
                .add(perp.multiply(Math.sin(ticks * 0.35) * 0.9 * growth));
        updateChain(t.chain, r, ctrl, tipV, 0.55 * growth + 0.05, 0.2 * growth + 0.05, 2);
        w.spawnParticle(Particle.SOUL_FIRE_FLAME, tipV.toLocation(w), 2, 0.1, 0.1, 0.1, 0.01);
    }

    // F while holding Wrath: one huge tentacle rises, smashes down, and sends a wave across the ground
    private void greatTentacle(Player p) {
        UUID id = p.getUniqueId();
        long now = System.currentTimeMillis();
        Long last = greatTentacleCooldowns.get(id);
        if (last != null && now - last < GREAT_TENTACLE_COOLDOWN_MS) {
            hudPause.put(id, now + 1500);
            p.sendActionBar(Component.text("Great Tentacle ready in "
                    + formatDuration(GREAT_TENTACLE_COOLDOWN_MS - (now - last)), NamedTextColor.GRAY));
            return;
        }

        World w = p.getWorld();
        Location eye = p.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        RayTraceResult hit = w.rayTraceBlocks(eye, dir, 25, FluidCollisionMode.NEVER, true);
        Location impact;
        if (hit != null) {
            impact = hit.getHitPosition().toLocation(w);
        } else {
            Vector flat = dir.clone().setY(0);
            if (flat.lengthSquared() < 0.001) flat = new Vector(0, 0, 1);
            impact = p.getLocation().add(flat.normalize().multiply(12));
        }
        greatTentacleCooldowns.put(id, now);

        final Location target = impact.clone();
        Vector horiz = target.toVector().subtract(p.getLocation().toVector()).setY(0);
        if (horiz.lengthSquared() < 0.01) horiz = new Vector(0, 0, 1);
        final Vector rootVec = target.toVector().add(horiz.normalize().multiply(8)); // it rises beyond the target...
        rootVec.setY(target.getY());
        w.playSound(target, Sound.ENTITY_WARDEN_EMERGE, 2.0f, 0.5f);
        final Chain chain = createChain(rootVec.toLocation(w), 16, GREAT_TENTACLE_MATS, Material.MAGMA_BLOCK);

        Particle.DustOptions body = new Particle.DustOptions(Color.fromRGB(105, 8, 24), 3.2f);
        Particle.DustOptions accent = new Particle.DustOptions(Color.fromRGB(215, 50, 70), 2.4f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                ticks += 2;
                // ...climbs 14 blocks into the air, then slams back down onto the target
                double height = ticks <= 24 ? 14.0 * ticks / 24.0 : Math.max(0.0, 14.0 * (1 - (ticks - 24) / 8.0));
                Vector tip = target.toVector().add(new Vector(0, height, 0));
                Vector ctrl = rootVec.clone().add(tip).multiply(0.5).add(new Vector(0, 6.0 * Math.min(1.0, ticks / 24.0), 0));
                updateChain(chain, rootVec, ctrl, tip, 1.5, 0.55, 2);
                w.spawnParticle(Particle.SOUL_FIRE_FLAME, tip.toLocation(w), 8, 0.3, 0.3, 0.3, 0.02);
                if (ticks <= 24 && ticks % 4 == 0) {
                    w.spawnParticle(Particle.CLOUD, rootVec.toLocation(w), 6, 0.8, 0.1, 0.8, 0.02);
                }
                if (ticks >= 32) {
                    cancel();
                    greatTentacleSmash(p, target);
                    getServer().getScheduler().runTaskLater(WrathPlugin.this, () -> removeChain(chain), 14L);
                }
            }
        }.runTaskTimer(this, 0L, 2L);
    }

    private void greatTentacleSmash(Player p, Location impact) {
        World w = impact.getWorld();
        w.spawnParticle(Particle.EXPLOSION_EMITTER, impact, 1);
        w.playSound(impact, Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 0.6f);
        w.playSound(impact, Sound.ENTITY_WARDEN_SONIC_BOOM, 1.5f, 0.6f);

        BlockData ground = impact.clone().add(0, -0.5, 0).getBlock().getBlockData();
        if (ground.getMaterial().isAir()) ground = Material.STONE.createBlockData();
        final BlockData groundData = ground;
        Set<UUID> struck = new HashSet<>();
        List<BlockDisplay> debris = new ArrayList<>();
        for (int i = 0; i < 24; i++) debris.add(spawnBlockDisplay(impact, groundData.getMaterial(), false));
        Particle.DustOptions red = new Particle.DustOptions(Color.fromRGB(210, 35, 45), 1.6f);

        // The wave rolls outward one block per tick until it reaches 15 blocks
        new BukkitRunnable() {
            double r = 1.0;

            @Override
            public void run() {
                r += 1.0;
                for (int i = 0; i < debris.size(); i++) { // a ring of torn-up ground rides the wave
                    double a = 2 * Math.PI * i / debris.size();
                    setTransform(debris.get(i), blockTransform(new Vector3f((float) (Math.cos(a) * r),
                            (float) (0.5 + 0.6 * Math.sin(r * 0.6)), (float) (Math.sin(a) * r)),
                            new Quaternionf().rotateXYZ((float) (r * 0.3 + i), (float) (i * 0.7), (float) (r * 0.2)),
                            new Vector3f(0.9f, 0.9f, 0.9f)), 1);
                }
                int points = Math.max(24, (int) (2 * Math.PI * r * 1.3));
                for (int i = 0; i < points; i++) {
                    double a = 2 * Math.PI * i / points;
                    Location pt = impact.clone().add(Math.cos(a) * r, 0.2, Math.sin(a) * r);
                    w.spawnParticle(Particle.BLOCK, pt, 3, 0.2, 0.3, 0.2, 0, groundData);
                    if (i % 2 == 0) w.spawnParticle(Particle.DUST, pt.clone().add(0, 0.6, 0), 1, 0, 0, 0, 0, red);
                }
                boolean first = r <= 2.0;
                for (Entity e : w.getNearbyEntities(impact, r + 1, 4, r + 1)) {
                    if (!tentacleCanAffect(e, p) || struck.contains(e.getUniqueId())) continue;
                    double dx = e.getLocation().getX() - impact.getX();
                    double dz = e.getLocation().getZ() - impact.getZ();
                    double d = Math.hypot(dx, dz);
                    if (d > r + 0.5 || (!first && d < r - 1.6)) continue;
                    struck.add(e.getUniqueId());
                    LivingEntity le = (LivingEntity) e;
                    le.setNoDamageTicks(0);
                    le.damage(GREAT_TENTACLE_DAMAGE, p);
                    Vector push = new Vector(dx, 0, dz);
                    if (push.lengthSquared() > 0.01) push.normalize().multiply(1.3);
                    push.setY(0.9);
                    le.setVelocity(push);
                }
                if (r >= GREAT_TENTACLE_RADIUS) {
                    debris.forEach(b -> killDisplay(b));
                    cancel();
                }
            }
        }.runTaskTimer(this, 0L, 1L);
    }

    // ---------------- Fallen Angel race ----------------

    private static final EquipmentSlot[] GEAR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
            EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.HAND, EquipmentSlot.OFF_HAND};

    // F = vanish, Sprint + F = fly, Shift + F = stun mobs
    private void fallenAbility(Player p) {
        if (p.isSneaking()) fallenStun(p);
        else if (p.isSprinting()) fallenFlight(p);
        else fallenInvisible(p);
    }

    private long fallenCooldown(Player p, long base) {
        return Math.max(15000L, base - 5000L * enhanceLevel(p));
    }

    private void fallenFlight(Player p) {
        UUID id = p.getUniqueId();
        if (wingTasks.containsKey(id)) {
            endWings(id); // press again to land early
            return;
        }
        long now = System.currentTimeMillis();
        long cd = fallenCooldown(p, FALLEN_FLIGHT_COOLDOWN_MS);
        Long last = fallenFlightCooldowns.get(id);
        if (last != null && now - last < cd) {
            sendCooldown(p, "Flight", cd - (now - last));
            return;
        }
        fallenFlightCooldowns.put(id, now);
        int duration = FALLEN_FLIGHT_TICKS + 100 * enhanceLevel(p);

        wingHadFlight.put(id, p.getAllowFlight());
        p.setAllowFlight(true);
        p.setFlying(true);
        p.setVelocity(p.getVelocity().setY(0.5));
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 1.0f, 0.6f);
        Particle.DustOptions dark = new Particle.DustOptions(Color.fromRGB(25, 20, 35), 1.3f);

        BukkitTask task = new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!p.isOnline() || p.isDead() || ticks >= duration) {
                    endWings(id);
                    return;
                }
                drawWings(p, dark);
                p.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, p.getLocation().add(0, 1, 0), 2, 0.4, 0.5, 0.4, 0.01);
                ticks += 2;
            }
        }.runTaskTimer(this, 0L, 2L);
        wingTasks.put(id, task);
    }

    private void fallenInvisible(Player p) {
        UUID id = p.getUniqueId();
        if (invisTasks.containsKey(id)) {
            endInvis(id); // press again to reappear
            return;
        }
        long now = System.currentTimeMillis();
        long cd = fallenCooldown(p, FALLEN_INVIS_COOLDOWN_MS);
        Long last = fallenInvisCooldowns.get(id);
        if (last != null && now - last < cd) {
            sendCooldown(p, "Vanish", cd - (now - last));
            return;
        }
        fallenInvisCooldowns.put(id, now);
        int duration = FALLEN_INVIS_TICKS + 100 * enhanceLevel(p);

        p.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, duration, 0, false, false));
        p.getWorld().spawnParticle(Particle.POOF, p.getLocation().add(0, 1, 0), 30, 0.4, 0.8, 0.4, 0.02);
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.6f);
        p.sendActionBar(Component.text("You vanish.", NamedTextColor.DARK_PURPLE));
        hideEquipment(p);

        BukkitTask task = new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!p.isOnline() || p.isDead() || ticks >= duration) {
                    endInvis(id);
                    return;
                }
                hideEquipment(p); // keeps armor and held items hidden too
                ticks += 10;
            }
        }.runTaskTimer(this, 10L, 10L);
        invisTasks.put(id, task);
    }

    private void endInvis(UUID id) {
        BukkitTask task = invisTasks.remove(id);
        if (task == null) return;
        task.cancel();
        Player p = getServer().getPlayer(id);
        if (p == null) return;
        p.removePotionEffect(PotionEffectType.INVISIBILITY);
        restoreEquipment(p);
        p.sendActionBar(Component.text("You reappear.", NamedTextColor.GRAY));
    }

    // Tells nearby players this player is wearing and holding nothing
    private void hideEquipment(Player target) {
        ItemStack air = new ItemStack(Material.AIR);
        for (Player viewer : target.getWorld().getPlayers()) {
            if (viewer.equals(target) || viewer.getLocation().distanceSquared(target.getLocation()) > 80 * 80) continue;
            for (EquipmentSlot slot : GEAR_SLOTS) {
                viewer.sendEquipmentChange(target, slot, air);
            }
        }
    }

    private void restoreEquipment(Player target) {
        for (Player viewer : target.getWorld().getPlayers()) {
            if (viewer.equals(target)) continue;
            for (EquipmentSlot slot : GEAR_SLOTS) {
                ItemStack real = target.getInventory().getItem(slot);
                viewer.sendEquipmentChange(target, slot, real == null ? new ItemStack(Material.AIR) : real);
            }
        }
    }

    private void fallenStun(Player p) {
        UUID id = p.getUniqueId();
        long now = System.currentTimeMillis();
        long cd = FALLEN_STUN_COOLDOWN_MS;
        Long last = fallenStunCooldowns.get(id);
        if (last != null && now - last < cd) {
            sendCooldown(p, "Stun", cd - (now - last));
            return;
        }
        fallenStunCooldowns.put(id, now);
        int ticks = FALLEN_STUN_TICKS + 20 * enhanceLevel(p);

        Location c = p.getLocation();
        double r = FALLEN_STUN_RADIUS;
        int stunned = 0;
        for (Entity e : p.getNearbyEntities(r, r, r)) {
            if (!(e instanceof LivingEntity target) || e instanceof Player || e instanceof ArmorStand || isMinion(e)) continue;
            if (target.getLocation().distanceSquared(c) > r * r) continue;
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, ticks, 255, false, true));
            if (target.hasAI()) {
                target.setAI(false);
                getServer().getScheduler().runTaskLater(this, () -> {
                    if (target.isValid()) target.setAI(true);
                }, ticks);
            }
            target.getWorld().spawnParticle(Particle.SOUL, target.getLocation().add(0, 1, 0), 15, 0.4, 0.6, 0.4, 0.02);
            stunned++;
        }
        Particle.DustOptions purple = new Particle.DustOptions(Color.fromRGB(90, 30, 140), 1.5f);
        for (int i = 0; i < 48; i++) {
            double a = 2 * Math.PI * i / 48;
            c.getWorld().spawnParticle(Particle.DUST, c.clone().add(Math.cos(a) * r, 0.3, Math.sin(a) * r), 1, 0, 0, 0, 0, purple);
        }
        c.getWorld().playSound(c, Sound.ENTITY_WITHER_AMBIENT, 1.2f, 0.5f);
        p.sendActionBar(Component.text("Stunned " + stunned + " mob" + (stunned == 1 ? "" : "s"), NamedTextColor.DARK_PURPLE));
    }

    // ---------------- The Fallen Angel (boss) ----------------

    private boolean fallenAlive() {
        return fallenBoss != null && fallenBoss.isValid() && !fallenBoss.isDead();
    }

    private Entity spawnFallenAngel(Location loc) {
        if (fallenAlive()) return null;
        World w = loc.getWorld();
        Entity e = w.spawnEntity(loc, EntityType.GHAST); // an invisible body; the wings and halo are particles
        if (!(e instanceof LivingEntity boss)) {
            e.remove();
            return null;
        }
        boss.customName(Component.text("Fallen Angel", NamedTextColor.DARK_PURPLE).decoration(TextDecoration.BOLD, true));
        boss.setCustomNameVisible(true);
        boss.setInvisible(true);
        boss.setSilent(true);
        boss.setGravity(false);
        boss.setRemoveWhenFarAway(false);
        boss.setPersistent(false);
        boss.setMaxHealth(FALLEN_HEALTH);
        boss.setHealth(FALLEN_HEALTH);
        boss.getPersistentDataContainer().set(fallenKey, PersistentDataType.STRING, "boss");
        fallenBoss = boss;
        final AngelModel model = new AngelModel(boss, true, true, true, 12.0);

        w.strikeLightningEffect(loc);
        w.playSound(loc, Sound.ENTITY_WITHER_SPAWN, 2.0f, 0.5f);
        Title title = Title.title(Component.text("THE FALLEN ANGEL", NamedTextColor.DARK_PURPLE)
                .decoration(TextDecoration.BOLD, true), Component.text("It remembers heaven.", NamedTextColor.GRAY));
        for (Player p : w.getPlayers()) {
            if (p.getLocation().distanceSquared(loc) <= 100 * 100) p.showTitle(title);
        }

        BossBar bar = getServer().createBossBar("The Fallen Angel", BarColor.PURPLE, BarStyle.SEGMENTED_10);

        new BukkitRunnable() {
            int ticks = 0;
            boolean phaseTwo = false;

            @Override
            public void run() {
                if (!boss.isValid() || boss.isDead()) {
                    bar.removeAll();
                    model.remove();
                    if (fallenBoss == boss) fallenBoss = null;
                    cancel();
                    return;
                }
                ticks += 4;
                Location bl = boss.getLocation();

                double max = boss.getMaxHealth();
                bar.setProgress(Math.max(0.0, Math.min(1.0, boss.getHealth() / max)));
                for (Player p : boss.getWorld().getPlayers()) {
                    if (p.getLocation().distanceSquared(bl) <= 80 * 80) bar.addPlayer(p);
                    else bar.removePlayer(p);
                }
                Player target = nearestPlayerTo(bl, 60);
                model.movement(target, ticks);
                model.update(ticks);
                if (boss instanceof Mob m && target != null && m.getTarget() == null) m.setTarget(target);

                if (!phaseTwo && boss.getHealth() <= max / 2) {
                    phaseTwo = true;
                    Title t = Title.title(Component.text("THE FALLEN ANGEL FALLS FURTHER", NamedTextColor.DARK_PURPLE)
                            .decoration(TextDecoration.BOLD, true), Component.text("Its servants rise", NamedTextColor.GRAY));
                    for (Player p : boss.getWorld().getPlayers()) {
                        if (p.getLocation().distanceSquared(bl) <= 80 * 80) p.showTitle(t);
                    }
                    demonMinions(boss, null);
                }
                if (ticks % (phaseTwo ? 90 : 140) == 0) fallenHellfire(boss, phaseTwo ? 4 : 2);
                if (ticks % 200 == 0) fallenDrain(boss);
                if (ticks % 240 == 0) seraphGust(boss);
            }
        }.runTaskTimer(this, 4L, 4L);

        return boss;
    }

    // Marks spots under players with red circles, then burns them
    private void fallenHellfire(LivingEntity boss, int strikes) {
        World w = boss.getWorld();
        List<Player> targets = new ArrayList<>();
        for (Player p : w.getPlayers()) {
            if (p.getGameMode() == GameMode.CREATIVE || p.getGameMode() == GameMode.SPECTATOR || p.isDead()) continue;
            if (p.getLocation().distanceSquared(boss.getLocation()) <= 50 * 50) targets.add(p);
        }
        if (targets.isEmpty()) return;
        java.util.concurrent.ThreadLocalRandom rnd = java.util.concurrent.ThreadLocalRandom.current();
        Particle.DustOptions red = new Particle.DustOptions(Color.fromRGB(200, 30, 20), 1.6f);
        for (int i = 0; i < strikes; i++) {
            Player t = targets.get(i % targets.size());
            Location spot = t.getLocation().clone();
            if (i >= targets.size()) spot.add(rnd.nextDouble(-5, 5), 0, rnd.nextDouble(-5, 5)); // near, not exactly on, them
            final Location strike = spot;
            new BukkitRunnable() {
                int tick = 0;

                @Override
                public void run() {
                    tick += 2;
                    for (int k = 0; k < 24; k++) {
                        double a = 2 * Math.PI * k / 24;
                        w.spawnParticle(Particle.DUST, strike.clone().add(Math.cos(a) * 3, 0.2, Math.sin(a) * 3), 1, 0, 0, 0, 0, red);
                    }
                    if (tick >= 28) {
                        w.spawnParticle(Particle.FLAME, strike.clone().add(0, 1, 0), 60, 1.2, 1.5, 1.2, 0.05);
                        w.spawnParticle(Particle.LAVA, strike.clone().add(0, 1, 0), 20, 1.2, 1.0, 1.2, 0.0);
                        w.playSound(strike, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.8f);
                        for (Player p : w.getPlayers()) {
                            if (p.getGameMode() == GameMode.CREATIVE || p.getGameMode() == GameMode.SPECTATOR) continue;
                            double dx = p.getLocation().getX() - strike.getX();
                            double dz = p.getLocation().getZ() - strike.getZ();
                            if (dx * dx + dz * dz <= 9 && Math.abs(p.getLocation().getY() - strike.getY()) <= 4) {
                                p.damage(12.0, boss);
                                p.setFireTicks(100);
                            }
                        }
                        cancel();
                    }
                }
            }.runTaskTimer(this, 0L, 2L);
        }
    }

    // Drains the life of everyone close and heals itself
    private void fallenDrain(LivingEntity boss) {
        World w = boss.getWorld();
        Location from = boss.getLocation().add(0, 2, 0);
        for (Player p : w.getPlayers()) {
            if (p.getGameMode() == GameMode.CREATIVE || p.getGameMode() == GameMode.SPECTATOR) continue;
            if (p.getLocation().distanceSquared(from) > 15 * 15) continue;
            p.damage(6.0, boss);
            boss.setHealth(Math.min(boss.getMaxHealth(), boss.getHealth() + 8.0));
            Vector step = from.toVector().subtract(p.getLocation().add(0, 1, 0).toVector());
            for (int i = 0; i <= 10; i++) {
                w.spawnParticle(Particle.SOUL, p.getLocation().add(0, 1, 0).add(step.clone().multiply(i / 10.0)), 1, 0.05, 0.05, 0.05, 0.01);
            }
        }
        w.playSound(from, Sound.ENTITY_WITHER_AMBIENT, 1.5f, 0.5f);
    }

    @EventHandler
    public void onFallenDeath(EntityDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (!dead.getPersistentDataContainer().has(fallenKey, PersistentDataType.STRING)) return;
        event.getDrops().clear();
        event.setDroppedExp(0);
        fallenNextSpawn = System.currentTimeMillis() + FALLEN_RESPAWN_MS;

        Location loc = dead.getLocation();
        World w = loc.getWorld();
        w.strikeLightningEffect(loc);
        w.spawnParticle(Particle.SOUL_FIRE_FLAME, loc.clone().add(0, 2, 0), 150, 2.0, 2.0, 2.0, 0.1);
        w.playSound(loc, Sound.ENTITY_WITHER_DEATH, 2.0f, 0.5f);

        for (Player p : w.getPlayers()) {
            if (p.getLocation().distanceSquared(loc) <= 80 * 80) dropSoul(loc, FALLEN_SOULS_NEAR, p);
        }
        Player killer = dead.getKiller();
        if (killer != null) {
            addKill(killer);
            dropSoul(loc, FALLEN_SOULS_KILLER, killer);
            UUID kid = killer.getUniqueId();
            if (!"ARCHANGEL".equals(powers.get(kid))) {
                endWings(kid);
                endHorns(kid);
                powers.put(kid, "FALLEN_ANGEL");
                saveGames();
                announcePower(killer, "FALLEN_ANGEL");
            }
            getServer().broadcast(Component.text("✦ ", NamedTextColor.GOLD)
                    .append(Component.text(killer.getName(), NamedTextColor.WHITE).decoration(TextDecoration.BOLD, true))
                    .append(Component.text(" slew the Fallen Angel and became one.", NamedTextColor.DARK_PURPLE)));
        } else {
            getServer().broadcast(Component.text("The Fallen Angel has been destroyed.", NamedTextColor.DARK_PURPLE));
        }
    }

    private void handleFallenAngel(CommandSender sender, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(Component.text("Usage: /fallenangel <summon|give|remove> [player]", NamedTextColor.RED));
            return;
        }
        switch (args[0].toLowerCase()) {
            case "summon" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage("Only players can summon it where they stand.");
                    return;
                }
                if (fallenAlive()) {
                    sender.sendMessage(Component.text("The Fallen Angel is already out there.", NamedTextColor.RED));
                    return;
                }
                Vector ahead = p.getLocation().getDirection().setY(0);
                if (ahead.lengthSquared() < 0.001) ahead = new Vector(0, 0, 1);
                Location spot = p.getLocation().add(ahead.normalize().multiply(10)).add(0, 4, 0);
                spawnFallenAngel(spot);
                sender.sendMessage(Component.text("You summoned the Fallen Angel.", NamedTextColor.DARK_PURPLE));
            }
            case "give", "remove" -> {
                if (args.length < 2) {
                    sender.sendMessage(Component.text("Usage: /fallenangel " + args[0].toLowerCase() + " <player>", NamedTextColor.RED));
                    return;
                }
                Player target = getServer().getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage(Component.text("Player not found: " + args[1], NamedTextColor.RED));
                    return;
                }
                UUID id = target.getUniqueId();
                endWings(id);
                endHorns(id);
                if (args[0].equalsIgnoreCase("give")) {
                    powers.put(id, "FALLEN_ANGEL");
                    saveGames();
                    announcePower(target, "FALLEN_ANGEL");
                    sender.sendMessage(Component.text(target.getName() + " is now a Fallen Angel.", NamedTextColor.GREEN));
                } else {
                    endInvis(id);
                    powers.remove(id);
                    saveGames();
                    clearPowerEffects(target);
                    sender.sendMessage(Component.text("Removed " + target.getName() + "'s Fallen Angel race.", NamedTextColor.GREEN));
                }
            }
            default -> sender.sendMessage(Component.text("Usage: /fallenangel <summon|give|remove> [player]", NamedTextColor.RED));
        }
    }

    // ---------------- The Citadel of the Fallen ----------------

    private void saveCitadel() {
        getConfig().set("citadel.built", citadelBuilt);
        getConfig().set("citadel.world", citadelWorld == null ? null : citadelWorld.getName());
        getConfig().set("citadel.y0", citadelY0);
        getConfig().set("citadel.layers", citadelLayers);
        saveConfig();
    }

    private void loadCitadel() {
        citadelBuilt = getConfig().getBoolean("citadel.built", false);
        String worldName = getConfig().getString("citadel.world");
        citadelWorld = worldName == null ? null : getServer().getWorld(worldName);
        citadelY0 = getConfig().getInt("citadel.y0", 0);
        citadelLayers = getConfig().getInt("citadel.layers", 0);
        if (citadelWorld == null) citadelBuilt = false;
    }

    // The Fallen Angel wakes when someone climbs to the top of the tower
    private void tickCitadel() {
        if (!citadelBuilt || citadelWorld == null || fallenAlive()) return;
        if (System.currentTimeMillis() < fallenNextSpawn || !citadelWorld.isChunkLoaded(0, 0)) return;
        double altarY = citadelY0 + TOWER_HEIGHT + 1;
        for (Player p : citadelWorld.getPlayers()) {
            if (p.isDead() || p.getGameMode() == GameMode.SPECTATOR) continue;
            double dx = p.getLocation().getX() - 0.5;
            double dz = p.getLocation().getZ() - 0.5;
            if (dx * dx + dz * dz <= 100 && Math.abs(p.getLocation().getY() - altarY) <= 8) {
                spawnFallenAngel(new Location(citadelWorld, 0.5, altarY + 6, 0.5));
                return;
            }
        }
    }

    private void handleStructure(CommandSender sender, String[] args) {
        if (!sender.hasPermission("structure.build")) {
            sender.sendMessage(Component.text("You can't use that.", NamedTextColor.RED));
            return;
        }
        String sub = args.length == 0 ? "info" : args[0].toLowerCase();
        switch (sub) {
            case "build" -> startCitadel(sender, args.length >= 2 && args[1].equalsIgnoreCase("confirm"));
            case "tp" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage("Only players can teleport.");
                } else if (!citadelBuilt) {
                    sender.sendMessage(Component.text("The Citadel hasn't been built yet.", NamedTextColor.RED));
                } else {
                    p.teleport(new Location(citadelWorld, 0.5, citadelY0 + 1, 30.5, 180f, 0f));
                }
            }
            default -> {
                if (!citadelBuilt) {
                    sender.sendMessage(Component.text(citadelBuilding
                            ? "The Citadel is being built..." : "The Citadel hasn't been built. Use /structure build.",
                            NamedTextColor.GRAY));
                } else {
                    sender.sendMessage(Component.text("Citadel of the Fallen at x 0, z 0 in " + citadelWorld.getName()
                            + ". Courtyard y " + citadelY0 + ", " + citadelLayers + " layers down, tower "
                            + TOWER_HEIGHT + " blocks tall.", NamedTextColor.GOLD));
                }
            }
        }
    }

    private void startCitadel(CommandSender sender, boolean confirmed) {
        if (citadelBuilding) {
            sender.sendMessage(Component.text("The Citadel is already being built.", NamedTextColor.RED));
            return;
        }
        if (citadelBuilt) {
            sender.sendMessage(Component.text("The Citadel already stands at 0, 0.", NamedTextColor.RED));
            return;
        }
        if (trialBuilding) {
            sender.sendMessage(Component.text("A trial is being built. Wait a moment.", NamedTextColor.RED));
            return;
        }
        World w = sender instanceof Player p ? p.getWorld() : getServer().getWorlds().get(0);
        if (w.getEnvironment() != World.Environment.NORMAL) {
            sender.sendMessage(Component.text("Build it in the overworld.", NamedTextColor.RED));
            return;
        }
        int y0 = w.getHighestBlockYAt(0, 0, HeightMap.MOTION_BLOCKING_NO_LEAVES);
        int layers = (y0 - w.getMinHeight() - 5) / CITADEL_LAYER_PERIOD;
        if (layers < 1 || y0 + TOWER_HEIGHT + 20 >= w.getMaxHeight()) {
            sender.sendMessage(Component.text("There isn't enough vertical room at 0, 0.", NamedTextColor.RED));
            return;
        }
        if (!confirmed) {
            sender.sendMessage(Component.text("This replaces EVERYTHING in a 100x100 area at 0, 0 from y " + y0
                    + " down toward bedrock (" + layers + " layers), and adds a 60-block tower. It can't be undone. "
                    + "Type /structure build confirm to go ahead.", NamedTextColor.RED));
            return;
        }

        citadelBuilding = true;
        List<int[]> columns = new ArrayList<>();
        for (int dx = -CITADEL_HALF; dx < CITADEL_HALF; dx++) {
            for (int dz = -CITADEL_HALF; dz < CITADEL_HALF; dz++) columns.add(new int[]{dx, dz});
        }
        List<Integer> trialLayers = new ArrayList<>();
        for (int i = CITADEL_TRIAL_EVERY; i <= layers; i += CITADEL_TRIAL_EVERY) trialLayers.add(i);

        sender.sendMessage(Component.text("Building the Citadel: " + layers + " layers, " + trialLayers.size()
                + " trials. This takes a few minutes; the server stays playable.", NamedTextColor.GOLD));

        new BukkitRunnable() {
            int phase = 0;
            int index = 0;
            int lastReport = 0;
            List<Placement> queue = null;
            int trialIdx = 0;

            @Override
            public void run() {
                if (phase == 0) {                       // the courtyard, walls and every layer
                    int end = Math.min(index + CITADEL_COLUMNS_PER_TICK, columns.size());
                    for (; index < end; index++) {
                        buildCitadelColumn(w, y0, layers, columns.get(index)[0], columns.get(index)[1]);
                    }
                    int pct = index * 100 / columns.size();
                    if (pct >= lastReport + 25) {
                        lastReport = pct;
                        sender.sendMessage(Component.text("Citadel: " + pct + "%", NamedTextColor.GRAY));
                    }
                    if (index >= columns.size()) {
                        queue = citadelPlacements(y0, layers);
                        index = 0;
                        phase = 1;
                    }
                } else if (phase == 1) {                // the tower, shaft, wings and halo
                    int end = Math.min(index + CITADEL_PLACEMENTS_PER_TICK, queue.size());
                    for (; index < end; index++) {
                        applyPlacement(w, queue.get(index));
                    }
                    if (index >= queue.size()) phase = 2;
                } else {                                // the trial chambers, one at a time
                    if (trialBuilding) return;
                    if (trialIdx < trialLayers.size()) {
                        int layer = trialLayers.get(trialIdx++);
                        int cy = y0 - CITADEL_LAYER_PERIOD * layer;
                        String type = (layer / CITADEL_TRIAL_EVERY) % 2 == 1 ? "SIN" : "VIRTUE";
                        startTrialBuild(sender, type, w, 0, cy, -25, null, CITADEL_LAYER_PERIOD - 1);
                    } else {
                        cancel();
                        citadelBuilt = true;
                        citadelBuilding = false;
                        citadelWorld = w;
                        citadelY0 = y0;
                        citadelLayers = layers;
                        fallenNextSpawn = 0;
                        saveCitadel();
                        getServer().broadcast(Component.text("The Citadel of the Fallen has risen at 0, 0.", NamedTextColor.DARK_PURPLE));
                    }
                }
            }
        }.runTaskTimer(this, 1L, 1L);
    }

    private void setBlock(World w, int x, int y, int z, Material m) {
        Block b = w.getBlockAt(x, y, z);
        if (b.getType() != m) b.setType(m, false);
    }

    private void applyPlacement(World w, Placement pl) {
        Block b = w.getBlockAt(pl.x(), pl.y(), pl.z());
        b.setType(pl.material(), false);
        if (pl.face() != null && b.getBlockData() instanceof Directional d) {
            d.setFacing(pl.face());
            b.setBlockData(d, false);
        }
    }

    private Material layerWall(int layer) {
        if (layer <= 5) return Material.POLISHED_BLACKSTONE_BRICKS;
        if (layer <= 10) return Material.DEEPSLATE_BRICKS;
        return Material.OBSIDIAN;
    }

    private Material layerFloor(int layer, int dx, int dz) {
        boolean alt = ((dx + dz) & 1) == 0;
        if (layer <= 5) return alt ? Material.POLISHED_BLACKSTONE : Material.BLACKSTONE;
        if (layer <= 10) return alt ? Material.DEEPSLATE_TILES : Material.POLISHED_DEEPSLATE;
        return alt ? Material.OBSIDIAN : Material.BLACKSTONE;
    }

    private Material courtyardFloor(int dx, int dz) {
        double d = Math.hypot(dx, dz);
        if (Math.abs(d - 30) < 0.8 || Math.abs(d - 18) < 0.8) return Material.GILDED_BLACKSTONE;
        if (Math.abs(dx) <= 2 || Math.abs(dz) <= 2) return Material.POLISHED_BLACKSTONE_BRICKS;
        return ((dx + dz) & 1) == 0 ? Material.POLISHED_BLACKSTONE : Material.BLACKSTONE;
    }

    private Material stoneBand(int dx, int dz, int y) {
        if (y % 6 == 0) return Material.CHISELED_POLISHED_BLACKSTONE;
        if (((dx * 7 + dz * 13 + y * 3) & 15) == 0) return Material.CRACKED_POLISHED_BLACKSTONE_BRICKS;
        return Material.POLISHED_BLACKSTONE_BRICKS;
    }

    // What belongs y blocks above the courtyard floor in this column: walls, gates, turrets, ruined pillars
    private Material citadelAbove(int dx, int dz, int y) {
        boolean ns = dz <= -CITADEL_HALF + 1 || dz >= CITADEL_HALF - 2;
        boolean ew = dx <= -CITADEL_HALF + 1 || dx >= CITADEL_HALF - 2;
        int tcx = dx < 0 ? -45 : 45;
        int tcz = dz < 0 ? -45 : 45;
        double cd = Math.hypot(dx - tcx, dz - tcz);
        boolean turret = cd <= 5.0 && Math.abs(dx) >= 40 && Math.abs(dz) >= 40;
        boolean crenel = ((dx + dz) & 1) == 0;
        int h = CITADEL_WALL_HEIGHT;

        if (turret) {
            int th = h + 12;
            if (cd > 3.5) {
                if (y < th) return stoneBand(dx, dz, y);
                return (y == th && crenel) ? stoneBand(dx, dz, y) : Material.AIR;
            }
            return Material.AIR;
        }
        if (ns || ew) {
            int lateral = ns ? Math.abs(dx) : Math.abs(dz);
            if (lateral <= 4 && y <= 12 - lateral) return Material.AIR;   // a gate arch in the middle of each side
            if (y < h) return stoneBand(dx, dz, y);
            return (y == h && crenel) ? stoneBand(dx, dz, y) : Material.AIR;
        }
        boolean avenue = (Math.floorMod(dx, 10) == 0 && Math.abs(dz) == 8)
                || (Math.floorMod(dz, 10) == 0 && Math.abs(dx) == 8);
        int far = Math.max(Math.abs(dx), Math.abs(dz));
        if (avenue && far >= 20 && far < 45) {
            int ph = 6 + ((dx * 31 + dz * 17) & 7);                       // some pillars are broken shorter
            if (y <= ph) return stoneBand(dx, dz, y);
            if (y == ph + 1 && ph >= 11) return Material.SOUL_LANTERN;
        }
        return Material.AIR;
    }

    private void buildCitadelColumn(World w, int y0, int layers, int dx, int dz) {
        int x = dx;
        int z = dz;
        boolean wall = dx <= -CITADEL_HALF + 1 || dx >= CITADEL_HALF - 2 || dz <= -CITADEL_HALF + 1 || dz >= CITADEL_HALF - 2;
        boolean shaftCenter = dx == 0 && dz == 0;
        boolean shaftRing = Math.abs(dx) <= 1 && Math.abs(dz) <= 1 && !shaftCenter;

        // The layers under the courtyard, one big hall after another, all the way down
        for (int i = 1; i <= layers; i++) {
            int f = y0 - CITADEL_LAYER_PERIOD * i;
            int top = f + CITADEL_LAYER_PERIOD - 1;
            Material solid = layerWall(i);
            boolean trialLayer = i % CITADEL_TRIAL_EVERY == 0;

            setBlock(w, x, f, z, (shaftCenter && i < layers) ? Material.AIR : layerFloor(i, dx, dz));

            boolean inTrialArea = trialLayer && Math.abs(dx) <= 16 && dz >= -41 && dz <= -2;
            boolean pillar = Math.floorMod(dx, 10) <= 1 && Math.floorMod(dz, 10) <= 1 && !wall && !shaftRing
                    && !shaftCenter && Math.max(Math.abs(dx), Math.abs(dz)) > 3 && !inTrialArea;

            for (int y = f + 1; y < top; y++) {
                Material m;
                if (wall) m = solid;
                else if (shaftRing) m = (dx == 0 && dz == -1 && y <= f + 2) ? Material.AIR : solid; // a doorway onto each layer
                else if (shaftCenter) m = Material.AIR;
                else if (pillar) m = solid;
                else m = Material.AIR;
                setBlock(w, x, y, z, m);
            }
            boolean light = Math.floorMod(dx, 6) == 3 && Math.floorMod(dz, 6) == 3 && !wall && !pillar && !shaftRing;
            setBlock(w, x, top, z, shaftCenter ? Material.AIR : (light ? Material.GLOWSTONE : solid));
        }

        // The courtyard floor, and everything above it
        setBlock(w, x, y0, z, shaftCenter ? Material.AIR : courtyardFloor(dx, dz));
        for (int y = 1; y <= CITADEL_WALL_HEIGHT + 13; y++) {
            setBlock(w, x, y0 + y, z, citadelAbove(dx, dz, y));
        }
    }

    // The tower, the kiosk over the shaft, the ladders, the altar, the broken wings and the shattered halo
    private List<Placement> citadelPlacements(int y0, int layers) {
        List<Placement> q = new ArrayList<>();
        int R = TOWER_RADIUS;
        int arena = y0 + TOWER_HEIGHT;

        // A small kiosk over the shaft that leads down through every layer
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int y = 1; y <= 3; y++) {
                    boolean center = dx == 0 && dz == 0;
                    boolean door = dx == 0 && dz == -1 && y <= 2;
                    q.add(new Placement(dx, y0 + y, dz, (center || door) ? Material.AIR : Material.POLISHED_BLACKSTONE_BRICKS, null));
                }
                q.add(new Placement(dx, y0 + 4, dz, Material.POLISHED_BLACKSTONE, null));
            }
        }
        int bottom = y0 - CITADEL_LAYER_PERIOD * layers + 1;
        for (int y = bottom; y <= y0 + 3; y++) {
            q.add(new Placement(0, y, 0, Material.LADDER, BlockFace.NORTH));
        }

        // The tower: two-block walls, a floor every 12 blocks, slit windows, one door on the south side
        for (int y = 1; y <= TOWER_HEIGHT + 3; y++) {
            int yy = y0 + y;
            boolean floorLevel = y % 12 == 0 && y < TOWER_HEIGHT;
            for (int dx = -R; dx <= R; dx++) {
                for (int dz = -R; dz <= R; dz++) {
                    if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1 && y <= 4) continue; // the kiosk
                    double d = Math.hypot(dx, dz);
                    if (d > R) continue;
                    Material m;
                    if (d >= R - 2) {
                        int band = y % 12;
                        boolean slit = y < TOWER_HEIGHT && band >= 4 && band <= 6
                                && ((Math.abs(dx) <= 1 && dz != 0) || (Math.abs(dz) <= 1 && dx < 0));
                        boolean door = dz > 0 && Math.abs(dx) <= 1 && y <= 4;
                        if (slit || door) m = Material.AIR;
                        else if (y > TOWER_HEIGHT) m = ((dx + dz) & 1) == 0 ? stoneBand(dx, dz, y) : Material.AIR;
                        else if (((dx * 5 + dz * 11 + y * 7) & 31) == 0) m = Material.CRYING_OBSIDIAN;
                        else m = stoneBand(dx, dz, y);
                    } else if (floorLevel) {
                        m = (dx == 7 && dz == 0) ? Material.AIR : ((dx + dz) & 1) == 0 ? Material.POLISHED_BLACKSTONE : Material.GILDED_BLACKSTONE;
                    } else {
                        m = Material.AIR;
                    }
                    q.add(new Placement(dx, yy, dz, m, null));
                }
            }
        }
        // The arena at the top: the tower's roof and a wide ledge around it, with a broken parapet
        for (int dx = -12; dx <= 12; dx++) {
            for (int dz = -12; dz <= 12; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 12.2) continue;
                q.add(new Placement(dx, arena, dz, (dx == 7 && dz == 0) ? Material.AIR : Material.DEEPSLATE_TILES, null));
                if (d > 10.5) {
                    int ph = (dx * 13 + dz * 7) & 3;
                    for (int y = 1; y <= ph; y++) q.add(new Placement(dx, arena + y, dz, Material.POLISHED_BLACKSTONE_BRICKS, null));
                }
            }
        }
        // The ladder up the inside of the tower, and a soul campfire on each floor
        for (int y = 1; y <= TOWER_HEIGHT + 2; y++) {
            q.add(new Placement(7, y0 + y, 0, Material.LADDER, BlockFace.WEST));
        }
        for (int k = 0; k <= 4; k++) {
            int fy = y0 + 12 * k + 1;
            q.add(new Placement(4, fy, 4, Material.SOUL_CAMPFIRE, null));
            q.add(new Placement(-4, fy, -4, Material.SOUL_CAMPFIRE, null));
        }
        // The altar where the Fallen Angel wakes
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) q.add(new Placement(dx, arena + 1, dz, Material.CRYING_OBSIDIAN, null));
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) q.add(new Placement(dx, arena + 2, dz, Material.OBSIDIAN, null));
        }
        q.add(new Placement(0, arena + 3, 0, Material.SOUL_SOIL, null));
        q.add(new Placement(0, arena + 4, 0, Material.SOUL_FIRE, null));

        // Two huge broken wings of black stone, spread across the tower's upper half
        int[] lens = {20, 26, 30, 28, 22, 16};
        for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < lens.length; k++) {
                double ang = Math.toRadians(55 - k * 20);
                for (int t = 0; t <= lens[k]; t++) {
                    int px = side * (R + (int) Math.round(t * Math.cos(ang)));
                    int py = y0 + 48 + (int) Math.round(t * Math.sin(ang));
                    if (t > 3 && ((px * 31 + py * 17 + k * 7) & 15) < 3) continue; // broken, missing feathers
                    Material m = t >= lens[k] - 2 ? Material.CRYING_OBSIDIAN
                            : (t % 2 == 0 ? Material.POLISHED_BLACKSTONE : Material.POLISHED_BLACKSTONE_BRICKS);
                    for (int pz = -1; pz <= 1; pz++) q.add(new Placement(px, py, pz, m, null));
                    if (t > 2 && t % 4 == 0) {
                        for (int b = 1; b <= 3; b++) q.add(new Placement(px, py - b, 0, Material.POLISHED_BLACKSTONE, null));
                    }
                }
            }
        }
        // A shattered golden halo above the tower, with pieces falling from it
        int haloY = arena + 9;
        for (int i = 0; i < 72; i++) {
            double a = Math.toRadians(i * 5.0);
            boolean broken = i >= 20 && i <= 38;
            int hx = (int) Math.round(Math.cos(a) * 9);
            int hz = (int) Math.round(Math.sin(a) * 9);
            if (!broken) {
                q.add(new Placement(hx, haloY, hz, Material.GOLD_BLOCK, null));
            } else if (i % 4 == 0) {
                q.add(new Placement(hx, haloY - 3 - (i - 20) / 3, hz, Material.GOLD_BLOCK, null)); // a fallen shard
            }
        }
        return q;
    }

    // ---------------- Trials ----------------

    private void loadTrials() {
        for (String entry : getConfig().getStringList("trials")) {
            String[] parts = entry.split(";");
            if (parts.length != 5) continue;
            World w = getServer().getWorld(parts[1]);
            if (w == null) continue;
            try {
                TrialSite site = new TrialSite();
                site.type = parts[0];
                site.world = w;
                site.cx = Integer.parseInt(parts[2]);
                site.cy = Integer.parseInt(parts[3]);
                site.cz = Integer.parseInt(parts[4]);
                setupTrialRefs(site);
                trials.add(site);
            } catch (NumberFormatException ignored) {
                // skip a bad entry
            }
        }
    }

    private void saveTrials() {
        List<String> lines = new ArrayList<>();
        for (TrialSite t : trials) {
            lines.add(t.type + ";" + t.world.getName() + ";" + t.cx + ";" + t.cy + ";" + t.cz);
        }
        getConfig().set("trials", lines);
        saveConfig();
    }

    private String roleName(String type) {
        return type.equals("SIN") ? "SINS" : "VIRTUES";
    }

    private NamedTextColor roleColor(String type) {
        return type.equals("SIN") ? NamedTextColor.DARK_RED : NamedTextColor.WHITE;
    }

    private void handleTrial(CommandSender sender, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(Component.text("Usage: /trial <search" + (sender.hasPermission("trial.spawn")
                    ? "|spawn <sin|virtue> [here]" : "") + ">", NamedTextColor.RED));
            return;
        }
        switch (args[0].toLowerCase()) {
            case "search" -> trialSearch(sender);
            case "spawn" -> trialSpawn(sender, args);
            default -> sender.sendMessage(Component.text("Unknown option. Use /trial search.", NamedTextColor.RED));
        }
    }

    private static final String[] DIRECTIONS = {"north", "north-east", "east", "south-east",
            "south", "south-west", "west", "north-west"};

    private void trialSearch(CommandSender sender) {
        if (trials.isEmpty()) {
            sender.sendMessage(Component.text("No trials have been found yet.", NamedTextColor.GRAY));
            return;
        }
        Player player = sender instanceof Player pl ? pl : null;
        List<TrialSite> sorted = new ArrayList<>(trials);
        if (player != null) {
            sorted.sort(java.util.Comparator.comparingDouble(t -> t.world.equals(player.getWorld())
                    ? trialDistance(player, t) : Double.MAX_VALUE));
        }

        sender.sendMessage(Component.text("Trial chambers:", NamedTextColor.GOLD).decoration(TextDecoration.BOLD, true));
        for (TrialSite t : sorted) {
            String status = switch (t.state) {
                case IDLE -> "ready";
                case ACTIVE -> "in progress";
                case COMPLETE -> "vault open";
                case COOLDOWN -> "recharging";
            };
            String where = "x " + t.cx + ", y " + (t.cy + 1) + ", z " + t.cz;
            String extra = "";
            if (player != null && t.world.equals(player.getWorld())) {
                double dx = t.cx - player.getLocation().getX();
                double dz = t.cz - player.getLocation().getZ();
                double angle = Math.toDegrees(Math.atan2(dx, -dz));
                if (angle < 0) angle += 360;
                String dir = DIRECTIONS[(int) Math.round(angle / 45.0) % 8];
                extra = " (" + Math.round(trialDistance(player, t)) + " blocks " + dir + ")";
            } else if (player != null) {
                extra = " (in " + t.world.getName() + ")";
            }
            sender.sendMessage(Component.text("Trial of ", NamedTextColor.GRAY)
                    .append(Component.text(roleName(t.type), roleColor(t.type)).decoration(TextDecoration.BOLD, true))
                    .append(Component.text(": " + where + extra + " [" + status + "]", NamedTextColor.GRAY)));
        }

        // Point their compass at the nearest one
        if (player != null) {
            for (TrialSite t : sorted) {
                if (t.world.equals(player.getWorld())) {
                    player.setCompassTarget(new Location(t.world, t.cx + 0.5, t.cy, t.cz + 0.5));
                    player.sendMessage(Component.text("Your compass now points to the nearest trial.", NamedTextColor.DARK_GRAY));
                    break;
                }
            }
        }
    }

    private double trialDistance(Player p, TrialSite t) {
        double dx = t.cx - p.getLocation().getX();
        double dz = t.cz - p.getLocation().getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }

    private void trialSpawn(CommandSender sender, String[] args) {
        if (!sender.hasPermission("trial.spawn")) {
            sender.sendMessage(Component.text("You can't spawn trials.", NamedTextColor.RED));
            return;
        }
        if (args.length < 2 || !(args[1].equalsIgnoreCase("sin") || args[1].equalsIgnoreCase("virtue"))) {
            sender.sendMessage(Component.text("Usage: /trial spawn <sin|virtue> [here]", NamedTextColor.RED));
            return;
        }
        String type = args[1].toUpperCase();
        boolean here = args.length >= 3 && args[2].equalsIgnoreCase("here");

        if (here) {
            if (!(sender instanceof Player p)) {
                sender.sendMessage("Only players can build a trial where they stand.");
                return;
            }
            Location loc = p.getLocation();
            int cy = loc.getBlockY() - 1;
            if (!trialFitsVertically(loc.getWorld(), cy)) {
                sender.sendMessage(Component.text("There isn't enough vertical space to build here.", NamedTextColor.RED));
                return;
            }
            startTrialBuild(sender, type, loc.getWorld(), loc.getBlockX(), cy, loc.getBlockZ(), p);
            return;
        }

        // Otherwise it appears somewhere out in the world, to be found with /trial search
        World world = sender instanceof Player p ? p.getWorld() : getServer().getWorlds().get(0);
        Location spot = findRandomTrialSpot(world);
        if (spot == null) {
            sender.sendMessage(Component.text("Couldn't find a good spot. Try again, or use /trial spawn "
                    + type.toLowerCase() + " here.", NamedTextColor.RED));
            return;
        }
        startTrialBuild(sender, type, world, spot.getBlockX(), spot.getBlockY(), spot.getBlockZ(), null);
    }

    private boolean trialFitsVertically(World w, int cy) {
        return cy - 12 >= w.getMinHeight() && cy + TRIAL_HEIGHT + 2 < w.getMaxHeight();
    }

    private Location findRandomTrialSpot(World world) {
        Location spawn = world.getSpawnLocation();
        java.util.concurrent.ThreadLocalRandom rnd = java.util.concurrent.ThreadLocalRandom.current();
        for (int attempt = 0; attempt < 25; attempt++) {
            double angle = rnd.nextDouble() * 2 * Math.PI;
            double dist = TRIAL_RANDOM_MIN + rnd.nextDouble() * (TRIAL_RANDOM_MAX - TRIAL_RANDOM_MIN);
            int x = (int) Math.round(spawn.getX() + Math.cos(angle) * dist);
            int z = (int) Math.round(spawn.getZ() + Math.sin(angle) * dist);
            int y = world.getHighestBlockYAt(x, z);
            Block ground = world.getBlockAt(x, y, z);
            if (ground.isLiquid() || ground.getType().name().endsWith("_LEAVES")) continue;
            if (!trialFitsVertically(world, y)) continue;
            boolean tooClose = false;
            for (TrialSite t : trials) {
                if (t.world.equals(world) && Math.hypot(t.cx - x, t.cz - z) < 150) tooClose = true;
            }
            if (tooClose) continue;
            return new Location(world, x, y, z);
        }
        return null;
    }

    private void startTrialBuild(CommandSender sender, String type, World world, int cx, int cy, int cz, Player teleportAfter) {
        startTrialBuild(sender, type, world, cx, cy, cz, teleportAfter, TRIAL_HEIGHT);
    }

    private void startTrialBuild(CommandSender sender, String type, World world, int cx, int cy, int cz, Player teleportAfter, int height) {
        if (trialBuilding) {
            sender.sendMessage(Component.text("A trial is already being built. Wait a moment.", NamedTextColor.RED));
            return;
        }
        trialBuilding = true;

        TrialSite site = new TrialSite();
        site.type = type;
        site.world = world;
        site.cx = cx;
        site.cy = cy;
        site.cz = cz;
        site.height = height;

        List<int[]> columns = new ArrayList<>();
        for (int dx = -TRIAL_HALF; dx <= TRIAL_HALF; dx++) {
            for (int dz = -TRIAL_HALF; dz <= TRIAL_HALF; dz++) columns.add(new int[]{dx, dz});
        }
        for (int dx = -1; dx <= 1; dx++) {                       // the walkway out of the entrance
            for (int dz = TRIAL_HALF + 1; dz <= TRIAL_HALF + 8; dz++) columns.add(new int[]{dx, dz});
        }

        sender.sendMessage(Component.text("Building the trial chamber...", NamedTextColor.GRAY));
        new BukkitRunnable() {
            int index = 0;

            @Override
            public void run() {
                int end = Math.min(index + TRIAL_BUILD_COLUMNS_PER_TICK, columns.size());
                for (; index < end; index++) {
                    buildTrialColumn(site, columns.get(index)[0], columns.get(index)[1]);
                }
                if (index >= columns.size()) {
                    cancel();
                    finishTrialBuild(site, sender, teleportAfter);
                }
            }
        }.runTaskTimer(this, 0L, 1L);
    }

    private void setLitBulb(Block b) {
        b.setType(Material.WAXED_COPPER_BULB, false);
        if (b.getBlockData() instanceof Lightable l) {
            l.setLit(true);
            b.setBlockData(l, false);
        }
    }

    // Tuff and copper, like a real trial chamber
    private void buildTrialColumn(TrialSite site, int dx, int dz) {
        World w = site.world;
        int x = site.cx + dx;
        int z = site.cz + dz;
        int cy = site.cy;

        // Support under the floor
        for (int y = cy - 1; y >= cy - 12; y--) {
            Block b = w.getBlockAt(x, y, z);
            if (b.getType().isSolid()) break;
            b.setType(Material.TUFF, false);
        }

        if (dz > TRIAL_HALF) { // walkway
            w.getBlockAt(x, cy, z).setType(Material.TUFF_BRICKS, false);
            for (int y = cy + 1; y <= cy + 5; y++) w.getBlockAt(x, y, z).setType(Material.AIR, false);
            return;
        }

        // Floor
        Material floor;
        if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) floor = Material.CHISELED_TUFF;
        else if (dx == 0 || dz == 0) floor = Material.WAXED_COPPER_GRATE;
        else floor = ((dx + dz) & 1) == 0 ? Material.POLISHED_TUFF : Material.TUFF_BRICKS;
        w.getBlockAt(x, cy, z).setType(floor, false);

        // Walls and open space
        boolean wall = Math.abs(dx) == TRIAL_HALF || Math.abs(dz) == TRIAL_HALF;
        for (int y = cy + 1; y < cy + site.height; y++) {
            Block b = w.getBlockAt(x, y, z);
            if (!wall) {
                b.setType(Material.AIR, false);
                continue;
            }
            int h = y - cy;
            boolean door = dz == TRIAL_HALF && Math.abs(dx) <= 1 && h <= 4;
            boolean frame = dz == TRIAL_HALF && ((Math.abs(dx) == 2 && h <= 5) || (Math.abs(dx) <= 1 && h == 5));
            if (door) b.setType(Material.AIR, false);
            else if (frame) b.setType(Material.WAXED_CHISELED_COPPER, false);
            else if (h == 3 && Math.floorMod(dx + dz, 6) == 0) setLitBulb(b);
            else if (h == 7 && Math.floorMod(dx + dz, 4) == 0) b.setType(Material.WAXED_COPPER_GRATE, false);
            else if (h % 4 == 0) b.setType(Material.CHISELED_TUFF_BRICKS, false);
            else b.setType(Material.TUFF_BRICKS, false);
        }

        // Ceiling with lit copper bulbs
        Block roof = w.getBlockAt(x, cy + site.height, z);
        if (Math.floorMod(dx, 4) == 0 && Math.floorMod(dz, 4) == 0) setLitBulb(roof);
        else roof.setType(Material.TUFF_BRICKS, false);
    }

    private void setupTrialRefs(TrialSite site) {
        site.pedestal.clear();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) site.pedestal.add(site.world.getBlockAt(site.cx + dx, site.cy + 1, site.cz + dz));
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) site.pedestal.add(site.world.getBlockAt(site.cx + dx, site.cy + 2, site.cz + dz));
        }
        site.vaultBlock = site.world.getBlockAt(site.cx, site.cy + 3, site.cz);
        site.pedestal.add(site.vaultBlock);
    }

    private void finishTrialBuild(TrialSite site, CommandSender sender, Player teleportAfter) {
        World w = site.world;

        // Four copper-and-tuff pillars
        int[][] spots = {{8, 8}, {8, -8}, {-8, 8}, {-8, -8}};
        for (int[] c : spots) {
            for (int y = site.cy + 1; y < site.cy + site.height; y++) {
                int h = y - site.cy;
                w.getBlockAt(site.cx + c[0], y, site.cz + c[1])
                        .setType(h % 3 == 0 ? Material.WAXED_COPPER_BLOCK : Material.CHISELED_TUFF, false);
            }
        }
        // Three spawner-style nooks in the walls
        int[][] nooks = {{TRIAL_HALF - 1, 0}, {-(TRIAL_HALF - 1), 0}, {0, -(TRIAL_HALF - 1)}};
        for (int[] c : nooks) {
            w.getBlockAt(site.cx + c[0], site.cy + 1, site.cz + c[1]).setType(Material.WAXED_CHISELED_COPPER, false);
            w.getBlockAt(site.cx + c[0], site.cy + 2, site.cz + c[1]).setType(Material.WAXED_COPPER_GRATE, false);
            setLitBulb(w.getBlockAt(site.cx + c[0], site.cy + 3, site.cz + c[1]));
        }
        // The vault pedestal
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) w.getBlockAt(site.cx + dx, site.cy + 1, site.cz + dz).setType(Material.TUFF_BRICKS, false);
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) w.getBlockAt(site.cx + dx, site.cy + 2, site.cz + dz).setType(Material.WAXED_CHISELED_COPPER, false);
        }
        setupTrialRefs(site);
        site.vaultBlock.setType(Material.BEDROCK, false); // locked
        ensureTrialDisplay(site);

        trials.add(site);
        saveTrials();
        trialBuilding = false;

        sender.sendMessage(Component.text("Trial of " + roleName(site.type) + " built at x " + site.cx
                + ", y " + (site.cy + 1) + ", z " + site.cz + ".", NamedTextColor.GREEN));
        if (teleportAfter != null && teleportAfter.isOnline()) {
            teleportAfter.teleport(new Location(w, site.cx + 0.5, site.cy + 1, site.cz + TRIAL_HALF + 5.5, 180f, 0f));
        }
    }

    private void ensureTrialDisplay(TrialSite site) {
        if (site.display != null && site.display.isValid()) return;
        Location loc = new Location(site.world, site.cx + 0.5, site.cy + 4.8, site.cz + 0.5);
        for (Entity e : site.world.getNearbyEntities(loc, 1.5, 2, 1.5)) {
            if (e instanceof ItemDisplay d && d.getPersistentDataContainer().has(trialKey, PersistentDataType.BYTE)) {
                site.display = d;
                return;
            }
        }
        ItemStack icon = new ItemStack(site.type.equals("SIN") ? Material.FIRE_CHARGE : Material.FEATHER);
        site.display = site.world.spawn(loc, ItemDisplay.class, d -> {
            d.setItemStack(icon);
            d.setBillboard(Display.Billboard.VERTICAL);
            d.setGlowing(true);
            d.getPersistentDataContainer().set(trialKey, PersistentDataType.BYTE, (byte) 1);
            d.setTransformation(new org.bukkit.util.Transformation(
                    new org.joml.Vector3f(), new org.joml.Quaternionf(),
                    new org.joml.Vector3f(2f, 2f, 2f), new org.joml.Quaternionf()));
        });
    }

    private void tickTrials() {
        long now = System.currentTimeMillis();
        for (TrialSite site : trials) {
            if (!site.world.isChunkLoaded(site.cx >> 4, site.cz >> 4)) continue;

            List<Player> near = new ArrayList<>();
            boolean inside = false;
            for (Player p : site.world.getPlayers()) {
                if (p.isDead() || p.getGameMode() == GameMode.SPECTATOR) continue;
                double dx = p.getLocation().getX() - (site.cx + 0.5);
                double dz = p.getLocation().getZ() - (site.cz + 0.5);
                double d2 = dx * dx + dz * dz;
                if (d2 <= 40 * 40) near.add(p);
                if (d2 <= TRIAL_TRIGGER_RADIUS * TRIAL_TRIGGER_RADIUS && Math.abs(p.getLocation().getY() - site.cy) <= 8) {
                    inside = true;
                }
            }
            if (!near.isEmpty()) ensureTrialDisplay(site);
            Location above = site.vaultBlock.getLocation().add(0.5, 1.6, 0.5);

            switch (site.state) {
                case IDLE -> {
                    if (site.vaultBlock.getType() != Material.BEDROCK) site.vaultBlock.setType(Material.BEDROCK, false);
                    if (!near.isEmpty()) site.world.spawnParticle(Particle.END_ROD, above, 2, 0.4, 0.5, 0.4, 0.02);
                    if (inside) startTrial(site);
                }
                case ACTIVE -> tickTrialActive(site, near);
                case COMPLETE -> {
                    site.world.spawnParticle(Particle.TOTEM_OF_UNDYING, above, 6, 0.4, 0.5, 0.4, 0.02);
                    if (now >= site.stateUntil) {
                        site.vaultBlock.setType(Material.BEDROCK, false);
                        site.state = TrialState.COOLDOWN;
                        site.stateUntil = now + TRIAL_COOLDOWN_MS;
                    }
                }
                case COOLDOWN -> {
                    if (now >= site.stateUntil) site.state = TrialState.IDLE;
                }
            }
        }
    }

    private void notifyTrial(TrialSite site, Component title, Component subtitle) {
        for (Player p : site.world.getPlayers()) {
            double dx = p.getLocation().getX() - site.cx;
            double dz = p.getLocation().getZ() - site.cz;
            if (dx * dx + dz * dz <= 40 * 40) p.showTitle(Title.title(title, subtitle));
        }
    }

    private void startTrial(TrialSite site) {
        site.state = TrialState.ACTIVE;
        site.wave = 0;
        site.waveActive = false;
        site.countdown = 3;
        site.emptySeconds = 0;
        site.world.playSound(site.vaultBlock.getLocation(), Sound.BLOCK_TRIAL_SPAWNER_OMINOUS_ACTIVATE, 1.5f, 1.0f);
        notifyTrial(site, Component.text("Trial of " + roleName(site.type), roleColor(site.type))
                        .decoration(TextDecoration.BOLD, true),
                Component.text("Survive " + TRIAL_WAVES + " waves", NamedTextColor.GRAY));
    }

    private void tickTrialActive(TrialSite site, List<Player> near) {
        if (near.isEmpty()) {
            site.emptySeconds++;
            if (site.emptySeconds >= TRIAL_ABANDON_SECONDS) resetTrial(site);
            return;
        }
        site.emptySeconds = 0;

        if (site.waveActive) {
            for (UUID id : site.mobs) {
                Entity e = getServer().getEntity(id);
                if (e instanceof Mob m && m.getTarget() == null) {
                    Player target = nearestTrialPlayer(near, m.getLocation());
                    if (target != null) m.setTarget(target);
                }
            }
            site.mobs.removeIf(id -> {
                Entity e = getServer().getEntity(id);
                return e == null || !e.isValid();
            });
            if (site.mobs.isEmpty()) {
                site.waveActive = false;
                if (site.wave >= TRIAL_WAVES) {
                    completeTrial(site);
                } else {
                    site.countdown = TRIAL_WAVE_DELAY_SECONDS;
                    notifyTrial(site, Component.text("Wave " + site.wave + " cleared", roleColor(site.type)),
                            Component.text("Next wave in " + TRIAL_WAVE_DELAY_SECONDS + " seconds", NamedTextColor.GRAY));
                }
            }
        } else {
            site.countdown--;
            if (site.countdown <= 0) spawnTrialWave(site, near);
        }
    }

    private Player nearestTrialPlayer(List<Player> candidates, Location from) {
        Player best = null;
        double bestDist = Double.MAX_VALUE;
        for (Player p : candidates) {
            if (p.getGameMode() == GameMode.CREATIVE) continue;
            double d = p.getLocation().distanceSquared(from);
            if (d < bestDist) {
                bestDist = d;
                best = p;
            }
        }
        return best;
    }

    private void spawnTrialWave(TrialSite site, List<Player> near) {
        site.wave++;
        site.waveActive = true;
        boolean sin = site.type.equals("SIN");
        boolean finalWave = site.wave >= TRIAL_WAVES;
        int count = TRIAL_FIRST_SIZE + TRIAL_SIZE_GROWTH * (site.wave - 1);
        int breezes = finalWave ? (sin ? 2 : 1) : 0;
        EntityType[] pool = sin
                ? new EntityType[]{EntityType.ZOMBIE, EntityType.SKELETON, EntityType.CAVE_SPIDER}
                : new EntityType[]{EntityType.SKELETON, EntityType.SPIDER, EntityType.SILVERFISH};
        java.util.concurrent.ThreadLocalRandom rnd = java.util.concurrent.ThreadLocalRandom.current();
        int buffWave = site.wave + (sin ? 1 : 0); // sin trials are the harder, "ominous" ones

        for (int i = 0; i < count + breezes; i++) {
            EntityType type = i < count ? pool[rnd.nextInt(pool.length)] : EntityType.BREEZE;
            Location spawn = null;
            for (int tries = 0; tries < 6 && spawn == null; tries++) {
                double angle = rnd.nextDouble() * 2 * Math.PI;
                double dist = 6 + rnd.nextDouble() * 7;
                Location candidate = new Location(site.world,
                        site.cx + 0.5 + Math.cos(angle) * dist, site.cy + 1, site.cz + 0.5 + Math.sin(angle) * dist);
                if (candidate.getBlock().isPassable() && candidate.clone().add(0, 1, 0).getBlock().isPassable()) {
                    spawn = candidate;
                }
            }
            if (spawn == null) continue;
            Entity e = site.world.spawnEntity(spawn, type);
            if (e instanceof LivingEntity le) buffWaveMob(le, type, buffWave);
            e.setPersistent(false); // never saved, so nothing is left behind after a restart
            if (e instanceof Mob m) {
                Player target = nearestTrialPlayer(near, spawn);
                if (target != null) m.setTarget(target);
            }
            site.mobs.add(e.getUniqueId());
            site.world.spawnParticle(Particle.POOF, spawn.clone().add(0, 1, 0), 6, 0.3, 0.5, 0.3, 0.02);
        }
        notifyTrial(site, Component.text("Wave " + site.wave + " / " + TRIAL_WAVES, roleColor(site.type)),
                Component.text(count + breezes + " enemies", NamedTextColor.GRAY));
    }

    private void completeTrial(TrialSite site) {
        site.state = TrialState.COMPLETE;
        site.stateUntil = System.currentTimeMillis() + TRIAL_OPEN_MS;
        site.vaultBlock.setType(Material.GOLD_BLOCK, false);
        notifyTrial(site, Component.text("Trial complete", roleColor(site.type)).decoration(TextDecoration.BOLD, true),
                Component.text("Right-click the vault to claim " + roleName(site.type), NamedTextColor.GRAY));
        site.world.playSound(site.vaultBlock.getLocation(), Sound.BLOCK_VAULT_OPEN_SHUTTER, 1.5f, 1.0f);
    }

    private void removeTrialMobs(TrialSite site) {
        for (UUID id : site.mobs) {
            Entity e = getServer().getEntity(id);
            if (e != null) e.remove();
        }
        site.mobs.clear();
    }

    private void resetTrial(TrialSite site) {
        removeTrialMobs(site);
        site.state = TrialState.IDLE;
        site.wave = 0;
        site.waveActive = false;
        site.vaultBlock.setType(Material.BEDROCK, false);
    }

    @EventHandler
    public void onTrialVaultClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block clicked = event.getClickedBlock();
        if (clicked == null) return;
        TrialSite site = null;
        for (TrialSite t : trials) {
            if (t.pedestal.contains(clicked)) {
                site = t;
                break;
            }
        }
        if (site == null) return;

        event.setCancelled(true);
        Player player = event.getPlayer();
        switch (site.state) {
            case IDLE -> player.sendActionBar(Component.text("Step closer to the vault to begin the trial", NamedTextColor.GRAY));
            case ACTIVE -> player.sendActionBar(Component.text("Locked. Survive the waves (wave "
                    + Math.max(site.wave, 1) + " of " + TRIAL_WAVES + ")", NamedTextColor.RED));
            case COOLDOWN -> player.sendActionBar(Component.text("The vault is recharging", NamedTextColor.GRAY));
            case COMPLETE -> claimRole(site, player);
        }
    }

    private void claimRole(TrialSite site, Player player) {
        UUID id = player.getUniqueId();
        String current = powers.get(id);
        if (current != null) {
            player.sendMessage(Component.text("You already carry a role, and a role can't be changed.", NamedTextColor.GRAY));
            return;
        }
        powers.put(id, site.type);
        saveGames();
        announcePower(player, site.type);
        if (!gamesActive) {
            player.sendMessage(Component.text("Your power wakes when the Games begin.", NamedTextColor.GRAY));
        }
        getServer().broadcast(Component.text("✦ ", NamedTextColor.GOLD)
                .append(Component.text(player.getName(), NamedTextColor.WHITE).decoration(TextDecoration.BOLD, true))
                .append(Component.text(" has earned the role of ", NamedTextColor.GOLD))
                .append(Component.text(roleName(site.type), roleColor(site.type)).decoration(TextDecoration.BOLD, true))
                .append(Component.text("!", NamedTextColor.GOLD)));
        site.world.spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1, 0), 60, 0.6, 1.0, 0.6, 0.3);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
    }

    @EventHandler
    public void onTrialBreak(BlockBreakEvent event) {
        for (TrialSite t : trials) {
            if (t.pedestal.contains(event.getBlock())) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onTrialExplode(EntityExplodeEvent event) {
        for (TrialSite t : trials) {
            event.blockList().removeIf(t.pedestal::contains);
        }
    }

    @EventHandler
    public void onTrialMobDeath(EntityDeathEvent event) {
        UUID id = event.getEntity().getUniqueId();
        for (TrialSite t : trials) {
            if (t.mobs.contains(id)) {
                event.getDrops().clear();
                event.setDroppedExp(0);
                return;
            }
        }
    }

    // ---------------- Events ----------------

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (cmd.getName().equalsIgnoreCase("events") && args.length == 1) {
            List<String> options = new ArrayList<>(EVENT_WEAPONS);
            options.add("stop");
            String prefix = args[0].toLowerCase();
            options.removeIf(o -> !o.startsWith(prefix));
            return options;
        }
        if (cmd.getName().equalsIgnoreCase("wrathpack")) {
            if (args.length == 1) {
                List<String> options = new ArrayList<>(List.of("refresh", "on", "off"));
                options.removeIf(o -> !o.startsWith(args[0].toLowerCase()));
                return options;
            }
            return java.util.Collections.emptyList();
        }
        if (cmd.getName().equalsIgnoreCase("structure")) {
            if (args.length == 1) {
                List<String> options = new ArrayList<>(List.of("build", "info", "tp"));
                options.removeIf(o -> !o.startsWith(args[0].toLowerCase()));
                return options;
            }
            if (args.length == 2 && args[0].equalsIgnoreCase("build")) return new ArrayList<>(List.of("confirm"));
            return java.util.Collections.emptyList();
        }
        if (cmd.getName().equalsIgnoreCase("fallenangel")) {
            if (args.length == 1) {
                List<String> options = new ArrayList<>(List.of("summon", "give", "remove"));
                options.removeIf(o -> !o.startsWith(args[0].toLowerCase()));
                return options;
            }
            if (args.length == 2) return null; // player names
            return java.util.Collections.emptyList();
        }
        if (cmd.getName().equalsIgnoreCase("seraph")) {
            if (args.length == 1) return null; // player names
            if (args.length == 2) {
                List<String> options = new ArrayList<>(List.of("gift", "fight"));
                options.removeIf(o -> !o.startsWith(args[1].toLowerCase()));
                return options;
            }
            return java.util.Collections.emptyList();
        }
        if (cmd.getName().equalsIgnoreCase("souls")) {
            if (args.length == 1) {
                List<String> options = new ArrayList<>(List.of("info", "enhance", "ascend", "hud", "withdraw"));
                if (sender.hasPermission("souls.admin")) options.addAll(List.of("give", "reset"));
                options.removeIf(o -> !o.startsWith(args[0].toLowerCase()));
                return options;
            }
            if (args.length == 2 && args[0].equalsIgnoreCase("ascend")) {
                List<String> options = new ArrayList<>(List.of("demon", "seraph"));
                options.removeIf(o -> !o.startsWith(args[1].toLowerCase()));
                return options;
            }
            if (args.length == 2 && sender.hasPermission("souls.admin")
                    && (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("reset"))) {
                return null; // player names
            }
            return java.util.Collections.emptyList();
        }
        if (cmd.getName().equalsIgnoreCase("trial")) {
            if (args.length == 1) {
                List<String> options = new ArrayList<>(List.of("search"));
                if (sender.hasPermission("trial.spawn")) options.add("spawn");
                options.removeIf(o -> !o.startsWith(args[0].toLowerCase()));
                return options;
            }
            if (args.length == 2 && args[0].equalsIgnoreCase("spawn") && sender.hasPermission("trial.spawn")) {
                List<String> options = new ArrayList<>(List.of("sin", "virtue"));
                options.removeIf(o -> !o.startsWith(args[1].toLowerCase()));
                return options;
            }
            if (args.length == 3 && args[0].equalsIgnoreCase("spawn") && sender.hasPermission("trial.spawn")) {
                return new ArrayList<>(List.of("here"));
            }
            return java.util.Collections.emptyList();
        }
        if (cmd.getName().equalsIgnoreCase("games")) {
            if (sender instanceof Player p && p.getName().equalsIgnoreCase(GAMES_HOST) && args.length == 1) {
                List<String> options = new ArrayList<>(List.of("start", "end"));
                options.removeIf(o -> !o.startsWith(args[0].toLowerCase()));
                return options;
            }
            return java.util.Collections.emptyList();
        }
        if (cmd.getName().equalsIgnoreCase("archangel")) {
            if (args.length == 1) {
                List<String> options = new ArrayList<>(List.of("give", "remove"));
                options.removeIf(o -> !o.startsWith(args[0].toLowerCase()));
                return options;
            }
            return null; // player names
        }
        return null;
    }

    private void announce(String message) {
        Component body = LegacyComponentSerializer.legacyAmpersand().deserialize(message)
                .colorIfAbsent(NamedTextColor.YELLOW);
        getServer().broadcast(Component.text("[Announcement] ", NamedTextColor.GOLD)
                .decoration(TextDecoration.BOLD, true)
                .append(body));
        Title title = Title.title(
                Component.text("Announcement", NamedTextColor.GOLD).decoration(TextDecoration.BOLD, true), body);
        for (Player p : getServer().getOnlinePlayers()) {
            p.showTitle(title);
            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
        }
    }

    private void handleEventsCommand(CommandSender sender, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(Component.text("Usage: /events <" + String.join("|", EVENT_WEAPONS) + "|stop>",
                    NamedTextColor.RED));
            return;
        }
        String arg = args[0].toLowerCase();

        if (arg.equals("stop")) {
            if (activeEvent == null) {
                sender.sendMessage(Component.text("There is no event running.", NamedTextColor.RED));
                return;
            }
            restoreArena(activeEvent);
            getServer().broadcast(Component.text("The event was cancelled.", NamedTextColor.GRAY));
            return;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can start an event, because it is built where you stand.");
            return;
        }
        if (!EVENT_WEAPONS.contains(arg)) {
            player.sendMessage(Component.text("Unknown weapon: " + arg, NamedTextColor.RED));
            return;
        }
        startEvent(player, arg);
    }

    private ItemStack makeEventWeapon(String key) {
        return switch (key) {
            case "wrath" -> createWrath();
            case "patience" -> createPatience();
            case "sloth" -> createSloth();
            case "diligence" -> createDiligence();
            case "envy" -> createEnvy();
            case "charity" -> createCharity();
            case "gluttony" -> createGluttony();
            case "greed" -> createGreed();
            case "temperance" -> createTemperance();
            case "pride" -> createPride();
            default -> null;
        };
    }

    private Theme themeFor(String key) {
        return switch (key) {
            case "wrath" -> new Theme(Material.NETHER_BRICKS, Material.RED_NETHER_BRICKS,
                    Material.POLISHED_BLACKSTONE_BRICKS, Material.CRYING_OBSIDIAN, Material.SHROOMLIGHT,
                    NamedTextColor.DARK_RED, new EntityType[]{EntityType.WITHER_SKELETON, EntityType.BLAZE});
            case "patience" -> new Theme(Material.WHITE_CONCRETE, Material.LIGHT_BLUE_CONCRETE,
                    Material.QUARTZ_BRICKS, Material.QUARTZ_PILLAR, Material.SEA_LANTERN,
                    NamedTextColor.AQUA, new EntityType[]{EntityType.HUSK, EntityType.SPIDER});
            case "sloth" -> new Theme(Material.MOSS_BLOCK, Material.MOSSY_COBBLESTONE,
                    Material.MOSSY_STONE_BRICKS, Material.MUD_BRICKS, Material.SHROOMLIGHT,
                    NamedTextColor.DARK_GREEN, new EntityType[]{EntityType.HUSK, EntityType.CAVE_SPIDER});
            case "diligence" -> new Theme(Material.SANDSTONE, Material.CUT_SANDSTONE,
                    Material.SMOOTH_SANDSTONE, Material.CHISELED_SANDSTONE, Material.GLOWSTONE,
                    NamedTextColor.GOLD, new EntityType[]{EntityType.HUSK, EntityType.VINDICATOR});
            case "envy" -> new Theme(Material.END_STONE_BRICKS, Material.PURPUR_BLOCK,
                    Material.PURPUR_PILLAR, Material.OBSIDIAN, Material.SEA_LANTERN,
                    NamedTextColor.DARK_PURPLE, new EntityType[]{EntityType.ENDERMITE, EntityType.PILLAGER});
            case "charity" -> new Theme(Material.QUARTZ_BLOCK, Material.SMOOTH_QUARTZ,
                    Material.QUARTZ_BRICKS, Material.CHISELED_QUARTZ_BLOCK, Material.GLOWSTONE,
                    NamedTextColor.WHITE, new EntityType[]{EntityType.VINDICATOR, EntityType.PILLAGER});
            case "gluttony" -> new Theme(Material.BROWN_MUSHROOM_BLOCK, Material.RED_MUSHROOM_BLOCK,
                    Material.MUSHROOM_STEM, Material.MUSHROOM_STEM, Material.SHROOMLIGHT,
                    NamedTextColor.YELLOW, new EntityType[]{EntityType.SPIDER, EntityType.HUSK});
            case "greed" -> new Theme(Material.GILDED_BLACKSTONE, Material.POLISHED_BLACKSTONE,
                    Material.POLISHED_BLACKSTONE_BRICKS, Material.GOLD_BLOCK, Material.GLOWSTONE,
                    NamedTextColor.GOLD, new EntityType[]{EntityType.VINDICATOR, EntityType.BLAZE});
            case "temperance" -> new Theme(Material.PRISMARINE_BRICKS, Material.DARK_PRISMARINE,
                    Material.PRISMARINE, Material.DARK_PRISMARINE, Material.SEA_LANTERN,
                    NamedTextColor.BLUE, new EntityType[]{EntityType.HUSK, EntityType.SPIDER});
            case "pride" -> new Theme(Material.PURPUR_BLOCK, Material.AMETHYST_BLOCK,
                    Material.PURPUR_PILLAR, Material.CRYING_OBSIDIAN, Material.SEA_LANTERN,
                    NamedTextColor.LIGHT_PURPLE, new EntityType[]{EntityType.VINDICATOR, EntityType.PILLAGER, EntityType.HUSK});
            default -> null;
        };
    }

    private void startEvent(Player starter, String key) {
        if (activeEvent != null) {
            starter.sendMessage(Component.text("An event is already running. Use /events stop to cancel it.",
                    NamedTextColor.RED));
            return;
        }
        ItemStack reward = makeEventWeapon(key);
        Theme theme = themeFor(key);
        if (reward == null || theme == null) {
            starter.sendMessage(Component.text("Unknown weapon: " + key, NamedTextColor.RED));
            return;
        }

        ArenaEvent ev = new ArenaEvent();
        ev.key = key;
        ev.name = key.substring(0, 1).toUpperCase() + key.substring(1);
        ev.theme = theme;
        ev.reward = reward;
        ev.starterId = starter.getUniqueId();
        Location loc = starter.getLocation();
        ev.world = loc.getWorld();
        ev.cx = loc.getBlockX();
        ev.cz = loc.getBlockZ();
        ev.cy = loc.getBlockY() - 1;
        if (ev.cy - 3 < ev.world.getMinHeight() || ev.cy + ARENA_SNAPSHOT_TOP >= ev.world.getMaxHeight()) {
            starter.sendMessage(Component.text("There isn't enough vertical space to build here. Try somewhere lower.",
                    NamedTextColor.RED));
            return;
        }
        activeEvent = ev;

        int R = ARENA_RADIUS;
        List<int[]> columns = new ArrayList<>();
        for (int dx = -R; dx <= R; dx++) {
            for (int dz = -R; dz <= R; dz++) {
                if (dx * dx + dz * dz <= R * R) columns.add(new int[]{dx, dz});
            }
        }

        starter.sendMessage(Component.text("Building the arena... this takes about 10 seconds.", theme.color()));

        // Build a slice at a time so the server doesn't freeze
        ev.buildTask = new BukkitRunnable() {
            int index = 0;

            @Override
            public void run() {
                int end = Math.min(index + BUILD_COLUMNS_PER_TICK, columns.size());
                for (; index < end; index++) {
                    buildColumn(ev, columns.get(index)[0], columns.get(index)[1]);
                }
                if (index >= columns.size()) {
                    cancel();
                    finishBuild(ev);
                }
            }
        }.runTaskTimer(this, 0L, 1L);
    }

    private void buildColumn(ArenaEvent ev, int dx, int dz) {
        World w = ev.world;
        Theme t = ev.theme;
        double dist = Math.sqrt(dx * dx + dz * dz);
        int x = ev.cx + dx;
        int z = ev.cz + dz;

        // Remember what was here so it can be restored later
        BlockData[] column = new BlockData[ARENA_SNAPSHOT_TOP + 4];
        for (int i = 0; i < column.length; i++) {
            Block b = w.getBlockAt(x, ev.cy - 3 + i, z);
            column[i] = b.getBlockData();
            if (hasContents(b.getType())) ev.savedStates.add(b.getState()); // keeps chest items, signs, etc.
        }
        ev.savedColumns.add(new int[]{dx, dz});
        ev.savedData.add(column);

        // Domed roof: lowest at the wall, highest in the middle
        int roofY = ev.cy + ARENA_WALL_HEIGHT + 1 + (int) Math.round((ARENA_RADIUS - dist) * ARENA_DOME_SLOPE);

        // Fill gaps under the floor
        for (int y = ev.cy - 3; y < ev.cy; y++) {
            Block b = w.getBlockAt(x, y, z);
            if (!b.getType().isSolid()) b.setType(t.floor(), false);
        }
        // Floor: checkered, with two decorative rings
        boolean ring = Math.abs(dist - 12) <= 0.5 || Math.abs(dist - 22) <= 0.5
                || Math.abs(dist - 34) <= 0.5 || Math.abs(dist - 44) <= 0.5;
        Material floor = ring ? t.pillar() : (((dx + dz) & 1) == 0 ? t.floor() : t.floorAlt());
        w.getBlockAt(x, ev.cy, z).setType(floor, false);

        // Clear the space inside
        for (int y = ev.cy + 1; y < roofY; y++) {
            w.getBlockAt(x, y, z).setType(Material.AIR, false);
        }
        // Outer wall with glowing windows
        if (dist > ARENA_RADIUS - 1.2) {
            for (int y = ev.cy + 1; y < roofY; y++) {
                boolean lit = (y - ev.cy) % 10 == 4 && Math.floorMod(dx + dz, 4) == 0;
                w.getBlockAt(x, y, z).setType(lit ? t.light() : t.wall(), false);
            }
        }
        // Roof, with lights set into it
        boolean roofLight = Math.floorMod(dx, 5) == 0 && Math.floorMod(dz, 5) == 0;
        w.getBlockAt(x, roofY, z).setType(roofLight ? t.light() : t.wall(), false);
    }

    // Blocks that hold items or text, so their contents are kept when the arena is restored
    private boolean hasContents(Material m) {
        if (m.isAir() || m.isOccluding()) return false;
        String n = m.name();
        return n.contains("CHEST") || n.contains("BARREL") || n.contains("FURNACE") || n.contains("SMOKER")
                || n.contains("HOPPER") || n.contains("DISPENSER") || n.contains("DROPPER")
                || n.contains("SHULKER_BOX") || n.contains("BREWING_STAND") || n.contains("SIGN")
                || n.contains("BANNER") || n.contains("SKULL") || n.endsWith("_HEAD") || n.endsWith("_BED")
                || n.contains("LECTERN") || n.contains("JUKEBOX") || n.contains("SPAWNER")
                || n.contains("CAMPFIRE") || n.contains("DECORATED_POT") || n.contains("BEACON")
                || n.contains("COMMAND_BLOCK") || n.contains("CRAFTER") || n.contains("BEEHIVE")
                || n.contains("BEE_NEST");
    }

    private void finishBuild(ArenaEvent ev) {
        if (ev.restored) return;
        World w = ev.world;
        Theme t = ev.theme;

        // Two rings of pillars holding up the roof (8 inner, 16 outer)
        int[][] pillarRings = {{20, 8}, {38, 16}};
        for (int[] ring : pillarRings) {
            for (int i = 0; i < ring[1]; i++) {
                double angle = 2 * Math.PI * i / ring[1];
                int px = (int) Math.round(Math.cos(angle) * ring[0]);
                int pz = (int) Math.round(Math.sin(angle) * ring[0]);
                double dist = Math.hypot(px, pz);
                int roofY = ev.cy + ARENA_WALL_HEIGHT + 1 + (int) Math.round((ARENA_RADIUS - dist) * ARENA_DOME_SLOPE);
                for (int y = ev.cy + 1; y < roofY; y++) {
                    boolean lit = (y - ev.cy) % 10 == 5;
                    w.getBlockAt(ev.cx + px, y, ev.cz + pz).setType(lit ? t.light() : t.pillar(), false);
                }
            }
        }

        // Four-tier pedestal (15x15, 11x11, 7x7, 3x3)
        int[] radii = {7, 5, 3, 1};
        Material[] tierMats = {t.wall(), t.floorAlt(), t.wall(), t.floorAlt()};
        for (int tier = 0; tier < radii.length; tier++) {
            for (int dx = -radii[tier]; dx <= radii[tier]; dx++) {
                for (int dz = -radii[tier]; dz <= radii[tier]; dz++) {
                    protectSet(ev, w.getBlockAt(ev.cx + dx, ev.cy + 1 + tier, ev.cz + dz), tierMats[tier]);
                }
            }
        }
        // Four tall lit corner posts
        int[][] posts = {{7, 7}, {7, -7}, {-7, 7}, {-7, -7}};
        for (int[] c : posts) {
            for (int y = ev.cy + 2; y <= ev.cy + 6; y++) {
                protectSet(ev, w.getBlockAt(ev.cx + c[0], y, ev.cz + c[1]), t.pillar());
            }
            protectSet(ev, w.getBlockAt(ev.cx + c[0], ev.cy + 7, ev.cz + c[1]), t.light());
        }
        // The locked block on top
        Block top = w.getBlockAt(ev.cx, ev.cy + 5, ev.cz);
        protectSet(ev, top, Material.BEDROCK);
        ev.pedestalTop = top;

        // The weapon floating above the pedestal, shown larger
        Location displayLoc = new Location(w, ev.cx + 0.5, ev.cy + 7.0, ev.cz + 0.5);
        ev.display = w.spawn(displayLoc, ItemDisplay.class, d -> {
            d.setItemStack(ev.reward);
            d.setBillboard(Display.Billboard.VERTICAL);
            d.setGlowing(true);
            d.setTransformation(new org.bukkit.util.Transformation(
                    new org.joml.Vector3f(), new org.joml.Quaternionf(),
                    new org.joml.Vector3f(3f, 3f, 3f), new org.joml.Quaternionf()));
        });

        // Step the starter off the pedestal and begin
        Player starter = getServer().getPlayer(ev.starterId);
        if (starter != null) {
            starter.teleport(new Location(w, ev.cx + 11.5, ev.cy + 1, ev.cz + 0.5, 90f, 0f));
        }
        getServer().broadcast(Component.text(starter != null ? starter.getName() : "Someone", NamedTextColor.WHITE)
                .append(Component.text(" has awakened the trial of ", t.color()))
                .append(Component.text(ev.name, t.color()).decoration(TextDecoration.BOLD, true))
                .append(Component.text("! Clear all " + EVENT_WAVES + " waves to claim it.", t.color())));

        ev.task = new BukkitRunnable() {
            @Override
            public void run() {
                tickEvent(ev);
            }
        }.runTaskTimer(this, 40L, 20L);
    }

    private void protectSet(ArenaEvent ev, Block block, Material material) {
        block.setType(material, false);
        ev.protectedBlocks.add(block);
    }

    private void tickEvent(ArenaEvent ev) {
        if (ev.ended) return;

        Location top = ev.pedestalTop.getLocation().add(0.5, 1.5, 0.5);
        if (ev.unlocked) {
            ev.world.spawnParticle(Particle.TOTEM_OF_UNDYING, top, 6, 0.4, 0.5, 0.4, 0.02);
            for (int i = 0; i < 40; i++) {
                ev.world.spawnParticle(Particle.END_ROD, top.clone().add(0, i, 0), 1, 0.05, 0, 0.05, 0);
            }
            return;
        }
        ev.world.spawnParticle(Particle.END_ROD, top, 2, 0.4, 0.5, 0.4, 0.02);

        if (ev.waveActive) {
            // Keep the enemies hunting the players
            for (UUID id : ev.mobs) {
                Entity e = getServer().getEntity(id);
                if (e instanceof Mob m && m.getTarget() == null) {
                    Player near = nearestArenaPlayer(ev, m.getLocation());
                    if (near != null) m.setTarget(near);
                }
            }
            ev.mobs.removeIf(id -> {
                Entity e = getServer().getEntity(id);
                return e == null || !e.isValid();
            });
            if (ev.mobs.isEmpty()) {
                ev.waveActive = false;
                if (ev.wave >= EVENT_WAVES) {
                    unlockEvent(ev);
                } else {
                    ev.countdown = WAVE_DELAY_SECONDS;
                    notifyNearby(ev, Component.text("Wave " + ev.wave + " cleared!", ev.theme.color()),
                            Component.text("Next wave in " + WAVE_DELAY_SECONDS + " seconds", NamedTextColor.GRAY));
                }
            }
        } else {
            ev.countdown--;
            if (ev.countdown <= 0) spawnWave(ev);
        }
    }

    private Player nearestArenaPlayer(ArenaEvent ev, Location from) {
        Player best = null;
        double bestDist = Double.MAX_VALUE;
        double limit = (ARENA_RADIUS + 5.0) * (ARENA_RADIUS + 5.0);
        Location center = new Location(ev.world, ev.cx, ev.cy, ev.cz);
        for (Player p : ev.world.getPlayers()) {
            if (p.isDead() || p.getGameMode() == GameMode.SPECTATOR || p.getGameMode() == GameMode.CREATIVE) continue;
            if (p.getLocation().distanceSquared(center) > limit) continue;
            double d = p.getLocation().distanceSquared(from);
            if (d < bestDist) {
                bestDist = d;
                best = p;
            }
        }
        return best;
    }

    private void spawnWave(ArenaEvent ev) {
        ev.wave++;
        ev.waveActive = true;
        int count = WAVE_FIRST_SIZE + WAVE_SIZE_GROWTH * (ev.wave - 1);
        boolean finalWave = ev.wave >= EVENT_WAVES;
        java.util.concurrent.ThreadLocalRandom rnd = java.util.concurrent.ThreadLocalRandom.current();

        for (int i = 0; i < count + (finalWave ? FINAL_WAVE_RAVAGERS : 0); i++) {
            EntityType type = i < count
                    ? ev.theme.mobs()[rnd.nextInt(ev.theme.mobs().length)]
                    : EntityType.RAVAGER;
            double angle = rnd.nextDouble() * 2 * Math.PI;
            double dist = WAVE_SPAWN_MIN + rnd.nextDouble() * WAVE_SPAWN_RANGE;
            Location spawn = new Location(ev.world,
                    ev.cx + 0.5 + Math.cos(angle) * dist, ev.cy + 1, ev.cz + 0.5 + Math.sin(angle) * dist);
            Entity e = ev.world.spawnEntity(spawn, type);
            if (e instanceof LivingEntity le) buffWaveMob(le, type, ev.wave);
            if (e instanceof Mob m) {
                Player near = nearestArenaPlayer(ev, spawn);
                if (near != null) m.setTarget(near);
            }
            ev.mobs.add(e.getUniqueId());
            ev.world.spawnParticle(Particle.POOF, spawn.clone().add(0, 1, 0), 6, 0.3, 0.5, 0.3, 0.02);
        }
        if (finalWave) {
            Entity demon = spawnDemon(new Location(ev.world, ev.cx + 15.5, ev.cy + 1, ev.cz + 0.5), ev);
            if (demon != null) ev.mobs.add(demon.getUniqueId());
        }
        notifyNearby(ev, Component.text("Wave " + ev.wave + " / " + EVENT_WAVES, ev.theme.color()),
                Component.text(count + " enemies" + (finalWave
                        ? ", " + FINAL_WAVE_RAVAGERS + " ravagers and THE DEMON" : ""), NamedTextColor.GRAY));
    }

    // Each wave hits harder: tougher, faster, stronger, and better armored
    private void buffWaveMob(LivingEntity le, EntityType type, int wave) {
        le.setRemoveWhenFarAway(false);
        le.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, PotionEffect.INFINITE_DURATION, wave - 1, false, false));
        if (wave >= 2) {
            le.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, PotionEffect.INFINITE_DURATION, 0, false, false));
        }
        if (wave >= 3) {
            le.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, PotionEffect.INFINITE_DURATION,
                    wave >= 5 ? 1 : 0, false, false));
        }
        if (wave >= 4) {
            le.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, PotionEffect.INFINITE_DURATION, 0, false, false));
        }

        if (wave >= 2 && ARMORABLE_MOBS.contains(type)) {
            String tier = wave >= 5 ? "NETHERITE" : wave >= 4 ? "DIAMOND" : wave >= 3 ? "IRON" : "CHAINMAIL";
            EntityEquipment eq = le.getEquipment();
            if (eq != null) {
                eq.setHelmet(new ItemStack(Material.valueOf(tier + "_HELMET")));
                eq.setChestplate(new ItemStack(Material.valueOf(tier + "_CHESTPLATE")));
                eq.setLeggings(new ItemStack(Material.valueOf(tier + "_LEGGINGS")));
                eq.setBoots(new ItemStack(Material.valueOf(tier + "_BOOTS")));
                eq.setHelmetDropChance(0f);
                eq.setChestplateDropChance(0f);
                eq.setLeggingsDropChance(0f);
                eq.setBootsDropChance(0f);
                if (wave >= 3 && (type == EntityType.HUSK || type == EntityType.WITHER_SKELETON || type == EntityType.ZOMBIE)) {
                    String sword = wave >= 5 ? "NETHERITE" : wave >= 4 ? "DIAMOND" : "IRON";
                    eq.setItemInMainHand(new ItemStack(Material.valueOf(sword + "_SWORD")));
                    eq.setItemInMainHandDropChance(0f);
                }
            }
        }
    }

    private void unlockEvent(ArenaEvent ev) {
        ev.unlocked = true;
        ev.pedestalTop.setType(Material.GOLD_BLOCK, false);
        getServer().broadcast(Component.text("The pedestal of ", NamedTextColor.GOLD)
                .append(Component.text(ev.name, ev.theme.color()).decoration(TextDecoration.BOLD, true))
                .append(Component.text(" is unlocked! The first person to right-click it claims the weapon!",
                        NamedTextColor.GOLD)));
        for (Player p : ev.world.getPlayers()) {
            p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.2f);
        }
    }

    private void notifyNearby(ArenaEvent ev, Component title, Component subtitle) {
        Location c = new Location(ev.world, ev.cx, ev.cy, ev.cz);
        for (Player p : ev.world.getPlayers()) {
            if (p.getLocation().distanceSquared(c) <= 90 * 90) {
                p.showTitle(Title.title(title, subtitle));
            }
        }
    }

    @EventHandler
    public void onPedestalClick(PlayerInteractEvent event) {
        ArenaEvent ev = activeEvent;
        if (ev == null || ev.ended) return;
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block clicked = event.getClickedBlock();
        if (clicked == null || !ev.protectedBlocks.contains(clicked)) return;

        event.setCancelled(true);
        Player player = event.getPlayer();
        if (!ev.unlocked) {
            player.sendActionBar(Component.text("Locked. Clear all " + EVENT_WAVES + " waves first (wave "
                    + Math.max(ev.wave, 1) + " of " + EVENT_WAVES + ")", NamedTextColor.RED));
            return;
        }
        claimEvent(ev, player);
    }

    private void claimEvent(ArenaEvent ev, Player player) {
        ev.ended = true;
        if (ev.task != null) ev.task.cancel();

        Map<Integer, ItemStack> leftover = player.getInventory().addItem(ev.reward.clone());
        leftover.values().forEach(i -> player.getWorld().dropItemNaturally(player.getLocation(), i));
        if (ev.display != null && ev.display.isValid()) ev.display.remove();

        Component name = Component.text(ev.name, ev.theme.color()).decoration(TextDecoration.BOLD, true);
        getServer().broadcast(Component.text("★ ", NamedTextColor.GOLD)
                .append(Component.text(player.getName(), NamedTextColor.WHITE).decoration(TextDecoration.BOLD, true))
                .append(Component.text(" has claimed ", NamedTextColor.GOLD))
                .append(name)
                .append(Component.text("!", NamedTextColor.GOLD)));

        Title title = Title.title(Component.text(ev.name + " claimed!", ev.theme.color()),
                Component.text("by " + player.getName(), NamedTextColor.WHITE));
        for (Player p : getServer().getOnlinePlayers()) {
            p.showTitle(title);
            p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        }
        Location top = ev.pedestalTop.getLocation().add(0.5, 1.5, 0.5);
        ev.world.spawnParticle(Particle.TOTEM_OF_UNDYING, top, 80, 1.0, 1.0, 1.0, 0.3);

        player.sendMessage(Component.text("The arena will collapse in 30 seconds.", NamedTextColor.GRAY));
        getServer().getScheduler().runTaskLater(this, () -> restoreArena(ev), ARENA_RESTORE_DELAY_TICKS);
    }

    private void removeEventEntities(ArenaEvent ev) {
        for (UUID id : ev.mobs) {
            Entity e = getServer().getEntity(id);
            if (e != null) e.remove();
        }
        ev.mobs.clear();
        if (ev.display != null && ev.display.isValid()) ev.display.remove();
    }

    // Moves anyone inside the arena out to the untouched ground beyond its edge before it is removed
    private void evacuatePlayers(ArenaEvent ev) {
        double limit = (ARENA_RADIUS + 1) * (ARENA_RADIUS + 1);
        for (Player p : ev.world.getPlayers()) {
            double dx = p.getLocation().getX() - ev.cx;
            double dz = p.getLocation().getZ() - ev.cz;
            if (dx * dx + dz * dz > limit) continue;
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len < 0.001) {
                dx = 1;
                dz = 0;
                len = 1;
            }
            double tx = ev.cx + dx / len * (ARENA_RADIUS + 4);
            double tz = ev.cz + dz / len * (ARENA_RADIUS + 4);
            int y = ev.world.getHighestBlockYAt((int) Math.floor(tx), (int) Math.floor(tz));
            p.teleport(new Location(ev.world, tx, y + 1, tz, p.getLocation().getYaw(), p.getLocation().getPitch()));
            p.sendMessage(Component.text("The arena collapsed and you were moved outside.", NamedTextColor.GRAY));
        }
    }

    // Puts the world back the way it was, a slice at a time so the server doesn't lag
    private void restoreArena(ArenaEvent ev) {
        if (ev.restored) return;
        ev.restored = true;
        ev.ended = true;
        if (ev.task != null) ev.task.cancel();
        if (ev.buildTask != null) ev.buildTask.cancel();
        removeEventEntities(ev);
        evacuatePlayers(ev);

        List<int[]> columns = new ArrayList<>(ev.savedColumns);
        List<BlockData[]> data = new ArrayList<>(ev.savedData);
        List<BlockState> states = new ArrayList<>(ev.savedStates);
        ev.savedColumns.clear();
        ev.savedData.clear();
        ev.savedStates.clear();
        ev.protectedBlocks.clear();

        new BukkitRunnable() {
            int index = 0;

            @Override
            public void run() {
                int end = Math.min(index + RESTORE_COLUMNS_PER_TICK, columns.size());
                for (; index < end; index++) {
                    restoreColumn(ev, columns.get(index), data.get(index));
                }
                if (index >= columns.size()) {
                    cancel();
                    for (BlockState st : states) {
                        st.update(true, false);
                    }
                    finishRestore(ev);
                }
            }
        }.runTaskTimer(this, 1L, 1L);
    }

    private void restoreColumn(ArenaEvent ev, int[] col, BlockData[] data) {
        for (int i = 0; i < data.length; i++) {
            ev.world.getBlockAt(ev.cx + col[0], ev.cy - 3 + i, ev.cz + col[1]).setBlockData(data[i], false);
        }
    }

    // Same thing, all at once (used when the server is shutting down)
    private void restoreArenaNow(ArenaEvent ev) {
        if (ev.restored) return;
        ev.restored = true;
        ev.ended = true;
        if (ev.task != null) ev.task.cancel();
        if (ev.buildTask != null) ev.buildTask.cancel();
        removeEventEntities(ev);
        evacuatePlayers(ev);
        for (int i = 0; i < ev.savedColumns.size(); i++) {
            restoreColumn(ev, ev.savedColumns.get(i), ev.savedData.get(i));
        }
        for (BlockState st : ev.savedStates) {
            st.update(true, false);
        }
        ev.savedColumns.clear();
        ev.savedData.clear();
        ev.savedStates.clear();
        ev.protectedBlocks.clear();
        finishRestore(ev);
    }

    private void finishRestore(ArenaEvent ev) {
        // Anyone still standing in the old arena gets lifted out of the ground
        double limit = (ARENA_RADIUS + 1) * (ARENA_RADIUS + 1);
        for (Player p : ev.world.getPlayers()) {
            double dx = p.getLocation().getX() - ev.cx;
            double dz = p.getLocation().getZ() - ev.cz;
            if (dx * dx + dz * dz > limit) continue;
            if (p.getLocation().getBlock().getType().isSolid()
                    || p.getLocation().clone().add(0, 1, 0).getBlock().getType().isSolid()) {
                int y = ev.world.getHighestBlockYAt(p.getLocation());
                Location safe = p.getLocation();
                safe.setY(y + 1);
                p.teleport(safe);
            }
        }
        if (activeEvent == ev) activeEvent = null;
    }

    @EventHandler
    public void onArenaBreak(BlockBreakEvent event) {
        ArenaEvent ev = activeEvent;
        if (ev != null && ev.protectedBlocks.contains(event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onArenaExplode(EntityExplodeEvent event) {
        ArenaEvent ev = activeEvent;
        if (ev != null) event.blockList().removeIf(ev.protectedBlocks::contains);
    }

    @EventHandler
    public void onArenaMobDeath(EntityDeathEvent event) {
        ArenaEvent ev = activeEvent;
        if (ev != null && ev.mobs.contains(event.getEntity().getUniqueId())) {
            event.getDrops().clear();
            event.setDroppedExp(0);
        }
    }

    // ---------------- Dogs ----------------

    @EventHandler
    public void onDogsRodCast(PlayerFishEvent event) {
        Player p = event.getPlayer();
        if (isDogsRod(p.getInventory().getItemInMainHand()) || isDogsRod(p.getInventory().getItemInOffHand())) {
            event.setCancelled(true); // the rod never actually fishes
        }
    }

    // Finds this player's dogs (works after restarts too, as long as their chunks are loaded)
    private List<Wolf> getPack(UUID owner) {
        List<Wolf> pack = new ArrayList<>();
        String ownerText = owner.toString();
        for (World w : getServer().getWorlds()) {
            for (Wolf wolf : w.getEntitiesByClass(Wolf.class)) {
                String o = wolf.getPersistentDataContainer().get(minionKey, PersistentDataType.STRING);
                if (ownerText.equals(o)) pack.add(wolf);
            }
        }
        return pack;
    }

    private Location spreadLocation(Location base) {
        java.util.concurrent.ThreadLocalRandom rnd = java.util.concurrent.ThreadLocalRandom.current();
        double angle = rnd.nextDouble() * 2 * Math.PI;
        double dist = 1.5 + rnd.nextDouble() * 2.5;
        Location loc = base.clone().add(Math.cos(angle) * dist, 0, Math.sin(angle) * dist);
        if (!loc.getBlock().isPassable() || !loc.clone().add(0, 1, 0).getBlock().isPassable()) {
            return base.clone(); // don't spawn inside walls
        }
        return loc;
    }

    private void useDogsRod(Player player) {
        List<Wolf> pack = getPack(player.getUniqueId());
        if (pack.isEmpty()) {
            summonDogs(player);
        } else {
            callBackDogs(player, pack);
        }
    }

    private void summonDogs(Player player) {
        UUID id = player.getUniqueId();
        World world = player.getWorld();
        Location base = player.getLocation();

        for (int i = 0; i < DOG_COUNT; i++) {
            Location spawn = spreadLocation(base);
            world.spawn(spawn, Wolf.class, w -> {
                w.setTamed(true);
                w.setOwner(player);
                w.setSitting(false);
                // Marks it as yours, so your abilities and zombies leave it alone
                w.getPersistentDataContainer().set(minionKey, PersistentDataType.STRING, id.toString());

                EntityEquipment eq = w.getEquipment();
                eq.setItem(EquipmentSlot.BODY, new ItemStack(Material.WOLF_ARMOR));
                eq.setDropChance(EquipmentSlot.BODY, 0f);

                w.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, PotionEffect.INFINITE_DURATION, DOG_STRENGTH_AMP, false, false));
                w.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, PotionEffect.INFINITE_DURATION, DOG_SPEED_AMP, false, false));
                w.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, PotionEffect.INFINITE_DURATION, 0, false, false));
            });
        }
        world.spawnParticle(Particle.CLOUD, base.clone().add(0, 0.5, 0), 60, 2.5, 0.3, 2.5, 0.05);
        world.playSound(base, Sound.ENTITY_WOLF_HOWL, 1.5f, 1.0f);
        player.sendMessage(Component.text("You summoned " + DOG_COUNT + " dogs.", NamedTextColor.GREEN));
    }

    private void callBackDogs(Player player, List<Wolf> pack) {
        Location base = player.getLocation();
        for (Wolf wolf : pack) {
            wolf.setSitting(false);
            wolf.setTarget(null);
            wolf.teleport(spreadLocation(base));
        }
        base.getWorld().spawnParticle(Particle.CLOUD, base.clone().add(0, 0.5, 0), 40, 2.5, 0.3, 2.5, 0.05);
        base.getWorld().playSound(base, Sound.ENTITY_WOLF_HOWL, 1.2f, 1.3f);
        player.sendMessage(Component.text("Called back " + pack.size() + " dogs.", NamedTextColor.GREEN));
    }

    private void dismissDogs(Player player) {
        List<Wolf> pack = getPack(player.getUniqueId());
        if (pack.isEmpty()) {
            player.sendActionBar(Component.text("You have no dogs out", NamedTextColor.GRAY));
            return;
        }
        for (Wolf wolf : pack) {
            wolf.getWorld().spawnParticle(Particle.POOF, wolf.getLocation().add(0, 0.5, 0), 8, 0.3, 0.3, 0.3, 0.02);
            wolf.remove();
        }
        player.sendMessage(Component.text("You sent " + pack.size() + " dogs away.", NamedTextColor.GRAY));
    }

    // ---------------- Pride ----------------

    private void tickPride() {
        for (Player p : getServer().getOnlinePlayers()) {
            UUID id = p.getUniqueId();
            if (!isPride(p.getInventory().getHelmet())) {
                if (prideActive.remove(id)) removePride(p);
                lookTargets.remove(id);
                lookTicks.remove(id);
                continue;
            }
            prideActive.add(id);

            // Strength 2 while worn
            PotionEffect current = p.getPotionEffect(PotionEffectType.STRENGTH);
            if (current == null || current.getAmplifier() < PRIDE_STRENGTH_AMP) {
                p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, PotionEffect.INFINITE_DURATION,
                        PRIDE_STRENGTH_AMP, false, false, true));
            }

            highlightNearbyPlayers(p);
            trackLook(p);
        }
    }

    // Particles are sent only to the wearer, so nobody else sees the highlight
    private void highlightNearbyPlayers(Player wearer) {
        Particle.DustOptions gold = new Particle.DustOptions(Color.fromRGB(255, 200, 40), 1.3f);
        Location wearerLoc = wearer.getLocation();
        for (Player other : wearer.getWorld().getPlayers()) {
            if (other.equals(wearer) || other.getGameMode() == GameMode.SPECTATOR) continue;
            if (other.getLocation().distanceSquared(wearerLoc) > PRIDE_GLOW_RANGE * PRIDE_GLOW_RANGE) continue;
            Location base = other.getLocation();
            for (double h = 0; h <= 2.0; h += 0.5) {
                wearer.spawnParticle(Particle.DUST, base.clone().add(0, h, 0), 2, 0.3, 0.05, 0.3, 0, gold);
            }
            wearer.spawnParticle(Particle.END_ROD, base.clone().add(0, 2.4, 0), 1, 0, 0, 0, 0);
        }
    }

    private void trackLook(Player p) {
        UUID id = p.getUniqueId();
        World world = p.getWorld();
        Location eye = p.getEyeLocation();
        Vector dir = eye.getDirection().normalize();

        RayTraceResult result = world.rayTraceEntities(eye, dir, PRIDE_LOOK_RANGE, 0.3, e ->
                e instanceof LivingEntity && !e.equals(p) && !(e instanceof ArmorStand)
                        && !(e instanceof Player sp && sp.getGameMode() == GameMode.SPECTATOR));

        // Something solid in the way means you aren't really looking at it
        RayTraceResult blockHit = world.rayTraceBlocks(eye, dir, PRIDE_LOOK_RANGE, FluidCollisionMode.NEVER, true);
        if (result != null && blockHit != null
                && blockHit.getHitPosition().distance(eye.toVector()) < result.getHitPosition().distance(eye.toVector())) {
            result = null;
        }

        LivingEntity target = null;
        if (result != null && result.getHitEntity() instanceof LivingEntity le) {
            String owner = le.getPersistentDataContainer().get(minionKey, PersistentDataType.STRING);
            if (owner == null || !owner.equals(id.toString())) target = le; // never curse your own zombies
        }

        if (target == null) {
            lookTargets.remove(id);
            lookTicks.remove(id);
            return;
        }

        UUID targetId = target.getUniqueId();
        if (!targetId.equals(lookTargets.get(id))) {
            lookTargets.put(id, targetId); // new target, restart the timer
            lookTicks.put(id, 0);
            return;
        }

        int ticks = lookTicks.getOrDefault(id, 0) + PRIDE_CHECK_TICKS;
        if (ticks >= PRIDE_LOOK_TICKS) {
            curseEntity(target);
            lookTicks.put(id, 0);
            p.sendActionBar(Component.text("Pride cursed " + target.getName(), NamedTextColor.LIGHT_PURPLE));
        } else {
            lookTicks.put(id, ticks);
            int secondsLeft = (int) Math.ceil((PRIDE_LOOK_TICKS - ticks) / 20.0);
            p.sendActionBar(Component.text("Pride: cursing in " + secondsLeft + "s", NamedTextColor.DARK_PURPLE));
        }
    }

    // Same curse as the Envy spear: Slowness 3 + Wither 4
    private void curseEntity(LivingEntity target) {
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, ENVY_CURSE_TICKS, 2, false, true));
        target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, ENVY_CURSE_TICKS, 3, false, true));
        Particle.DustOptions purple = new Particle.DustOptions(Color.fromRGB(90, 0, 130), 1.4f);
        target.getWorld().spawnParticle(Particle.DUST, target.getLocation().add(0, 1, 0), 25, 0.4, 0.6, 0.4, 0, purple);
        target.getWorld().playSound(target.getLocation(), Sound.ENTITY_WITHER_AMBIENT, 0.8f, 1.2f);
    }

    // Only removes the Strength that Pride gave (the infinite one)
    private void removePride(Player p) {
        PotionEffect current = p.getPotionEffect(PotionEffectType.STRENGTH);
        if (current != null && current.getDuration() == PotionEffect.INFINITE_DURATION) {
            p.removePotionEffect(PotionEffectType.STRENGTH);
        }
    }

    // ---------------- Temperance ----------------

    // Passive: stronger hits, with a 50% chance of 3x damage
    @EventHandler(ignoreCancelled = true)
    public void onTemperanceHit(EntityDamageByEntityEvent event) {
        if (inTemperanceDamage) return;
        if (!(event.getDamager() instanceof Player player)) return;
        if (!(event.getEntity() instanceof LivingEntity victim) || victim instanceof ArmorStand) return;
        if (!isTemperance(player.getInventory().getItemInMainHand())) return;

        double damage = event.getDamage() * TEMPERANCE_BASE_MULTIPLIER;
        if (java.util.concurrent.ThreadLocalRandom.current().nextDouble() < TEMPERANCE_CRIT_CHANCE) {
            damage *= TEMPERANCE_CRIT_MULTIPLIER;
            Location loc = victim.getLocation().add(0, 1, 0);
            victim.getWorld().spawnParticle(Particle.CRIT, loc, 30, 0.4, 0.6, 0.4, 0.3);
            victim.getWorld().playSound(loc, Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 0.8f);
        }
        event.setDamage(damage);
    }

    private void abilityDamage(LivingEntity target, double amount, Player source) {
        inTemperanceDamage = true;
        try {
            target.setNoDamageTicks(0);
            target.damage(amount, source);
        } finally {
            inTemperanceDamage = false;
        }
    }

    private boolean canTemperanceHit(Entity e, Player player) {
        if (!(e instanceof LivingEntity) || e instanceof ArmorStand || e.equals(player)) return false;
        String owner = e.getPersistentDataContainer().get(minionKey, PersistentDataType.STRING);
        if (owner != null && owner.equals(player.getUniqueId().toString())) return false; // your own zombies
        return !(e instanceof Player p && p.getGameMode() == GameMode.SPECTATOR);
    }

    private void waterWave(Player player) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long last = waveCooldowns.get(id);
        if (last != null && now - last < WAVE_COOLDOWN_MS) {
            sendCooldown(player, "Wave", WAVE_COOLDOWN_MS - (now - last));
            return;
        }
        waveCooldowns.put(id, now);

        World world = player.getWorld();
        Location origin = player.getLocation();
        Vector flat = player.getEyeLocation().getDirection().setY(0);
        if (flat.lengthSquared() < 0.0001) flat = new Vector(0, 0, 1);
        final Vector forward = flat.normalize();
        final Vector side = new Vector(-forward.getZ(), 0, forward.getX());

        world.playSound(origin, Sound.ENTITY_GENERIC_SPLASH, 1.5f, 0.7f);
        Particle.DustOptions blue = new Particle.DustOptions(Color.fromRGB(40, 120, 255), 1.8f);
        Set<UUID> alreadyHit = new HashSet<>();
        List<BlockDisplay> waveBlocks = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            waveBlocks.add(spawnBlockDisplay(origin, Material.LIGHT_BLUE_STAINED_GLASS, false));
            waveBlocks.add(spawnBlockDisplay(origin, Material.WHITE_STAINED_GLASS, false));
        }

        new BukkitRunnable() {
            double dist = 2.0;

            @Override
            public void run() {
                if (dist > WAVE_RANGE || !player.isOnline()) {
                    waveBlocks.forEach(b -> killDisplay(b));
                    cancel();
                    return;
                }
                Location center = origin.clone().add(forward.clone().multiply(dist));
                // Stop when the wave hits a wall
                if (center.getBlock().getType().isSolid() && center.clone().add(0, 1, 0).getBlock().getType().isSolid()) {
                    waveBlocks.forEach(b -> killDisplay(b));
                    cancel();
                    return;
                }

                // The wave is a wall of water-blue blocks with a foam crest, rolling forward
                Vector shift = center.toVector().subtract(origin.toVector());
                for (int i = 0; i < 7; i++) {
                    Vector spot = shift.clone().add(side.clone().multiply(i - 3));
                    float bob = (float) (Math.sin(dist * 0.9 + i) * 0.25);
                    setTransform(waveBlocks.get(i * 2), blockTransform(new Vector3f((float) spot.getX(),
                            1.1f + bob, (float) spot.getZ()), new Quaternionf(), new Vector3f(1.0f, 2.2f, 1.0f)), 1);
                    setTransform(waveBlocks.get(i * 2 + 1), blockTransform(new Vector3f((float) spot.getX(),
                            2.35f + bob, (float) spot.getZ()), new Quaternionf(), new Vector3f(1.0f, 0.45f, 1.0f)), 1);
                }

                // Draw the wave front
                for (double w = -WAVE_HALF_WIDTH; w <= WAVE_HALF_WIDTH; w += 0.75) {
                    for (double h = 0; h <= 2.5; h += 0.625) {
                        Location pt = center.clone().add(side.clone().multiply(w)).add(0, h, 0);
                        world.spawnParticle(Particle.SPLASH, pt, 2, 0.1, 0.1, 0.1, 0.05);
                        world.spawnParticle(Particle.DUST, pt, 1, 0, 0, 0, 0, blue);
                    }
                }

                // Hit everything in the wave front, once each
                for (Entity e : world.getNearbyEntities(center, WAVE_HALF_WIDTH + 2, 3, WAVE_HALF_WIDTH + 2)) {
                    if (!canTemperanceHit(e, player)) continue;
                    if (e.getLocation().getY() < origin.getY() - 1 || e.getLocation().getY() > origin.getY() + 3) continue;
                    Vector rel = e.getLocation().toVector().subtract(center.toVector()).setY(0);
                    if (Math.abs(rel.dot(side)) > WAVE_HALF_WIDTH + 0.5 || Math.abs(rel.dot(forward)) > 1.5) continue;
                    if (!alreadyHit.add(e.getUniqueId())) continue;

                    LivingEntity target = (LivingEntity) e;
                    abilityDamage(target, WAVE_DAMAGE, player);
                    target.setVelocity(forward.clone().multiply(1.0).setY(0.4)); // washed forward
                }
                dist += 1.0;
            }
        }.runTaskTimer(this, 0L, 1L);
    }

    private double groundY(Location loc, double fallbackY) {
        World w = loc.getWorld();
        int x = loc.getBlockX();
        int z = loc.getBlockZ();
        int start = (int) Math.floor(fallbackY) + 4;
        int end = (int) Math.floor(fallbackY) - 6;
        for (int y = start; y >= end; y--) {
            if (w.getBlockAt(x, y, z).getType().isSolid() && !w.getBlockAt(x, y + 1, z).getType().isSolid()) {
                return y + 1;
            }
        }
        return fallbackY;
    }

    private void beamPillars(Player player) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long last = pillarCooldowns.get(id);
        if (last != null && now - last < PILLAR_COOLDOWN_MS) {
            sendCooldown(player, "Pillars", PILLAR_COOLDOWN_MS - (now - last));
            return;
        }
        pillarCooldowns.put(id, now);

        World world = player.getWorld();
        Location center = player.getLocation();
        List<Location> pillars = new ArrayList<>();
        for (int i = 0; i < PILLAR_COUNT; i++) {
            double angle = 2 * Math.PI * i / PILLAR_COUNT;
            Location base = center.clone().add(Math.cos(angle) * PILLAR_DISTANCE, 0, Math.sin(angle) * PILLAR_DISTANCE);
            base.setY(groundY(base, center.getY()));
            pillars.add(base);
        }

        world.playSound(center, Sound.BLOCK_BEACON_ACTIVATE, 1.5f, 1.2f);
        List<BlockDisplay> pillarBlocks = new ArrayList<>();
        for (Location base : pillars) {
            Location mid = base.clone().add(0, PILLAR_HEIGHT / 2.0, 0);
            BlockDisplay shell = spawnBlockDisplay(mid, Material.LIGHT_BLUE_STAINED_GLASS, true);
            setTransform(shell, blockTransform(new Vector3f(), new Quaternionf().rotateY((float) Math.PI / 4),
                    new Vector3f((float) (PILLAR_RADIUS * 1.3), (float) PILLAR_HEIGHT, (float) (PILLAR_RADIUS * 1.3))), 2);
            BlockDisplay core = spawnBlockDisplay(mid, Material.WHITE_CONCRETE, true);
            setTransform(core, blockTransform(new Vector3f(), new Quaternionf().rotateY((float) Math.PI / 4),
                    new Vector3f(0.5f, (float) PILLAR_HEIGHT, 0.5f)), 2);
            pillarBlocks.add(shell);
            pillarBlocks.add(core);
        }
        Particle.DustOptions cyan = new Particle.DustOptions(Color.fromRGB(80, 220, 255), 1.6f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || ticks >= PILLAR_DURATION_TICKS) {
                    pillarBlocks.forEach(b -> killDisplay(b));
                    cancel();
                    return;
                }
                boolean damageTick = ticks % PILLAR_DAMAGE_INTERVAL_TICKS == 0;

                for (Location base : pillars) {
                    // Draw the beam
                    for (double y = 0; y <= PILLAR_HEIGHT; y += 0.75) {
                        Location pt = base.clone().add(0, y, 0);
                        world.spawnParticle(Particle.END_ROD, pt, 1, 0.1, 0, 0.1, 0);
                        world.spawnParticle(Particle.DUST, pt, 3, 0.8, 0, 0.8, 0, cyan);
                    }

                    // Damage everything inside the beam
                    if (damageTick) {
                        Location mid = base.clone().add(0, PILLAR_HEIGHT / 2, 0);
                        for (Entity e : world.getNearbyEntities(mid, PILLAR_RADIUS, PILLAR_HEIGHT / 2, PILLAR_RADIUS)) {
                            if (!canTemperanceHit(e, player)) continue;
                            double dx = e.getLocation().getX() - base.getX();
                            double dz = e.getLocation().getZ() - base.getZ();
                            if (dx * dx + dz * dz > PILLAR_RADIUS * PILLAR_RADIUS) continue;
                            abilityDamage((LivingEntity) e, PILLAR_DAMAGE, player);
                        }
                    }
                }
                ticks += 2;
            }
        }.runTaskTimer(this, 0L, 2L);
    }

    // ---------------- Greed ----------------

    private void unloadGreed(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getItemMeta() instanceof CrossbowMeta cm) {
            cm.setChargedProjectiles(null);
            item.setItemMeta(cm);
            player.getInventory().setItemInMainHand(item);
        }
    }

    private void greedBeam(Player player) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long last = greedCooldowns.get(id);
        if (last != null && now - last < GREED_BEAM_COOLDOWN_MS) {
            sendCooldown(player, "Beam", GREED_BEAM_COOLDOWN_MS - (now - last));
            return;
        }
        greedCooldowns.put(id, now);
        unloadGreed(player); // uses up the arrow

        World world = player.getWorld();
        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();

        // The beam stops at the first solid block
        RayTraceResult blockHit = world.rayTraceBlocks(eye, dir, GREED_BEAM_RANGE, FluidCollisionMode.NEVER, true);
        double length = blockHit != null ? blockHit.getHitPosition().distance(eye.toVector()) : GREED_BEAM_RANGE;

        // Collect everything along the beam
        double t = GREED_BEAM_THICKNESS;
        Set<LivingEntity> targets = new LinkedHashSet<>();
        for (double d = 0; d <= length; d += 1.0) {
            Location point = eye.clone().add(dir.clone().multiply(d));
            for (Entity e : world.getNearbyEntities(point, t, t, t)) {
                if (!(e instanceof LivingEntity le) || e instanceof ArmorStand || e.equals(player)) continue;
                String owner = e.getPersistentDataContainer().get(minionKey, PersistentDataType.STRING);
                if (owner != null && owner.equals(id.toString())) continue; // don't hit your own zombies
                if (e instanceof Player p && p.getGameMode() == GameMode.SPECTATOR) continue;
                targets.add(le);
            }
        }
        for (LivingEntity target : targets) {
            target.setNoDamageTicks(0);
            target.damage(GREED_BEAM_DAMAGE, player);
        }

        // Thick golden beam
        Particle.DustOptions gold = new Particle.DustOptions(Color.fromRGB(255, 200, 0), 2.0f);
        for (double d = 1.0; d <= length; d += 0.5) {
            Location point = eye.clone().add(dir.clone().multiply(d));
            world.spawnParticle(Particle.DUST, point, 6, 0.3, 0.3, 0.3, 0, gold);
        }
        blockBeam(eye.clone().add(dir.clone().multiply(1.5)), dir, Math.max(1.0, length - 1.5), Material.GOLD_BLOCK, 1.1f, 12);
        world.playSound(eye, Sound.ENTITY_WARDEN_SONIC_BOOM, 1.0f, 1.4f);
    }

    private void greedDisarm(Player player) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long last = greedDisarmCooldowns.get(id);
        if (last != null && now - last < GREED_DISARM_COOLDOWN_MS) {
            sendCooldown(player, "Disarm", GREED_DISARM_COOLDOWN_MS - (now - last));
            return;
        }

        Location eye = player.getEyeLocation();
        RayTraceResult result = player.getWorld().rayTraceEntities(
                eye, eye.getDirection().normalize(), GREED_DISARM_RANGE, 0.5,
                e -> e instanceof Player p && !p.equals(player) && p.getGameMode() != GameMode.SPECTATOR);

        if (result == null || !(result.getHitEntity() instanceof Player target)) {
            player.sendActionBar(Component.text("No player in sight", NamedTextColor.GRAY));
            return;
        }

        ItemStack held = target.getInventory().getItemInMainHand();
        if (held == null || held.getType().isAir()) {
            player.sendActionBar(Component.text("They aren't holding anything", NamedTextColor.GRAY));
            return;
        }

        greedDisarmCooldowns.put(id, now);
        unloadGreed(player); // uses up the arrow

        target.getInventory().setItemInMainHand(null);
        Item dropped = target.getWorld().dropItem(target.getEyeLocation(), held);
        dropped.setVelocity(target.getEyeLocation().getDirection().multiply(0.3));
        dropped.setPickupDelay(GREED_PICKUP_DELAY_TICKS);

        Particle.DustOptions gold = new Particle.DustOptions(Color.fromRGB(255, 200, 0), 1.5f);
        target.getWorld().spawnParticle(Particle.DUST, target.getLocation().add(0, 1, 0), 25, 0.4, 0.6, 0.4, 0, gold);
        target.getWorld().playSound(target.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0f, 0.8f);
        target.sendMessage(Component.text("Greed made you drop your item!", NamedTextColor.GOLD));
    }

    // ---------------- Charity ----------------

    private void tickCharity() {
        for (Player p : getServer().getOnlinePlayers()) {
            UUID id = p.getUniqueId();
            boolean holding = isCharity(p.getInventory().getItemInMainHand())
                    || isCharity(p.getInventory().getItemInOffHand());
            if (holding) {
                applyCharityEffect(p, PotionEffectType.ABSORPTION, CHARITY_ABSORPTION_AMP);
                applyCharityEffect(p, PotionEffectType.RESISTANCE, CHARITY_RESISTANCE_AMP);
                charityActive.add(id);
            } else if (charityActive.remove(id)) {
                removeCharity(p);
            }
        }
    }

    private void applyCharityEffect(Player p, PotionEffectType type, int amplifier) {
        PotionEffect current = p.getPotionEffect(type);
        if (current == null || current.getAmplifier() < amplifier) {
            p.addPotionEffect(new PotionEffect(type, PotionEffect.INFINITE_DURATION, amplifier, false, false, true));
        }
    }

    // Only removes the effects Charity gave (the infinite ones), not effects from other sources
    private void removeCharity(Player p) {
        for (PotionEffectType type : new PotionEffectType[]{PotionEffectType.ABSORPTION, PotionEffectType.RESISTANCE}) {
            PotionEffect current = p.getPotionEffect(type);
            if (current != null && current.getDuration() == PotionEffect.INFINITE_DURATION) {
                p.removePotionEffect(type);
            }
        }
    }

    // ---------------- Envy ----------------

    @EventHandler(ignoreCancelled = true)
    public void onEnvyHit(EntityDamageByEntityEvent event) {
        if (inEnvyExplosion) return;
        if (!(event.getDamager() instanceof Player player)) return;
        if (!(event.getEntity() instanceof LivingEntity victim) || victim instanceof ArmorStand) return;
        if (!isEnvy(player.getInventory().getItemInMainHand())) return;

        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long last = envyCooldowns.get(id);
        if (last != null && now - last < ENVY_EXPLOSION_COOLDOWN_MS) {
            sendCooldown(player, "Explosion", ENVY_EXPLOSION_COOLDOWN_MS - (now - last));
            return;
        }
        envyCooldowns.put(id, now);

        Location hitLoc = victim.getLocation().add(0, 1, 0);
        getServer().getScheduler().runTaskLater(this, () -> envyExplode(player, hitLoc), 1L);
    }

    private void envyExplode(Player player, Location loc) {
        World world = loc.getWorld();
        world.spawnParticle(Particle.EXPLOSION_EMITTER, loc, 1);
        world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 1.0f);

        UUID id = player.getUniqueId();
        inEnvyExplosion = true;
        try {
            for (Entity e : world.getNearbyEntities(loc, ENVY_EXPLOSION_RADIUS, ENVY_EXPLOSION_RADIUS, ENVY_EXPLOSION_RADIUS)) {
                if (!(e instanceof LivingEntity target) || e instanceof ArmorStand || e.equals(player)) continue;
                if (e.getLocation().add(0, 1, 0).distanceSquared(loc) > ENVY_EXPLOSION_RADIUS * ENVY_EXPLOSION_RADIUS) continue;
                String owner = e.getPersistentDataContainer().get(minionKey, PersistentDataType.STRING);
                if (owner != null && owner.equals(id.toString())) continue; // don't blow up your own zombies
                if (e instanceof Player p && p.getGameMode() == GameMode.SPECTATOR) continue;

                target.setNoDamageTicks(0);
                target.damage(ENVY_EXPLOSION_DAMAGE, player);
            }
        } finally {
            inEnvyExplosion = false;
        }
    }

    private void curse(Player player) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long last = curseCooldowns.get(id);
        if (last != null && now - last < ENVY_CURSE_COOLDOWN_MS) {
            sendCooldown(player, "Curse", ENVY_CURSE_COOLDOWN_MS - (now - last));
            return;
        }

        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        RayTraceResult result = player.getWorld().rayTraceEntities(
                eye, dir, ENVY_CURSE_RANGE, 0.5,
                e -> e instanceof LivingEntity && !e.equals(player) && !(e instanceof ArmorStand));

        if (result == null || !(result.getHitEntity() instanceof LivingEntity target)) {
            player.sendActionBar(Component.text("No target in sight", NamedTextColor.GRAY));
            return;
        }
        curseCooldowns.put(id, now);

        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, ENVY_CURSE_TICKS, 2, false, true));
        target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, ENVY_CURSE_TICKS, 3, false, true));

        // Draw a dark purple line from you to the target
        Particle.DustOptions purple = new Particle.DustOptions(Color.fromRGB(90, 0, 130), 1.4f);
        double dist = eye.distance(target.getLocation().add(0, 1, 0));
        for (double d = 1.0; d <= dist; d += 0.5) {
            Location point = eye.clone().add(dir.clone().multiply(d));
            player.getWorld().spawnParticle(Particle.DUST, point, 1, 0, 0, 0, 0, purple);
        }
        target.getWorld().spawnParticle(Particle.DUST, target.getLocation().add(0, 1, 0), 25, 0.4, 0.6, 0.4, 0, purple);
        target.getWorld().playSound(target.getLocation(), Sound.ENTITY_WITHER_AMBIENT, 0.8f, 1.2f);
    }

    // ---------------- Diligence ----------------

    private void startTridentDash(Player player) {
        UUID id = player.getUniqueId();

        // Right-clicking again while dashing ends the dash early
        if (tridentDashes.containsKey(id)) {
            stopTridentDash(id);
            player.sendMessage(Component.text("The dash ends.", NamedTextColor.GRAY));
            return;
        }

        long now = System.currentTimeMillis();
        Long last = tridentDashCooldowns.get(id);
        if (last != null && now - last < DILIGENCE_DASH_COOLDOWN_MS) {
            sendCooldown(player, "Dash", DILIGENCE_DASH_COOLDOWN_MS - (now - last));
            return;
        }
        tridentDashCooldowns.put(id, now);

        // Allow flight during the dash so the server doesn't kick for "flying"
        tridentHadFlight.put(id, player.getAllowFlight());
        player.setAllowFlight(true);

        player.getWorld().playSound(player.getLocation(), Sound.ITEM_TRIDENT_RIPTIDE_3, 1.0f, 1.0f);
        Particle.DustOptions aqua = new Particle.DustOptions(Color.AQUA, 1.4f);

        BukkitTask task = new BukkitRunnable() {
            int ticks = 0;
            final Map<UUID, Integer> lastHit = new HashMap<>();

            @Override
            public void run() {
                if (!player.isOnline() || player.isDead() || ticks >= DILIGENCE_DASH_TICKS) {
                    stopTridentDash(id);
                    return;
                }

                // Move in the direction the player is looking
                Vector dir = player.getEyeLocation().getDirection().normalize().multiply(DILIGENCE_DASH_SPEED);
                player.setVelocity(dir);
                player.setFallDistance(0f);

                Location loc = player.getLocation().add(0, 1, 0);
                player.getWorld().spawnParticle(Particle.DUST, loc, 6, 0.3, 0.4, 0.3, 0, aqua);

                // Hit anything we run into
                for (Entity e : player.getNearbyEntities(DILIGENCE_HIT_RANGE, DILIGENCE_HIT_RANGE, DILIGENCE_HIT_RANGE)) {
                    if (!(e instanceof LivingEntity target) || e instanceof ArmorStand) continue;
                    String owner = e.getPersistentDataContainer().get(minionKey, PersistentDataType.STRING);
                    if (owner != null && owner.equals(id.toString())) continue; // don't hit your own zombies
                    if (e instanceof Player p && p.getGameMode() == GameMode.SPECTATOR) continue;

                    Integer lh = lastHit.get(e.getUniqueId());
                    if (lh != null && ticks - lh < DILIGENCE_HIT_INTERVAL_TICKS) continue;
                    lastHit.put(e.getUniqueId(), ticks);

                    target.setNoDamageTicks(0);
                    target.damage(DILIGENCE_HIT_DAMAGE, player);
                    target.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_STRONG, 1.0f, 1.0f);
                }

                ticks++;
            }
        }.runTaskTimer(this, 0L, 1L);
        tridentDashes.put(id, task);
    }

    private void stopTridentDash(UUID id) {
        BukkitTask task = tridentDashes.remove(id);
        if (task != null) task.cancel();
        Boolean hadFlight = tridentHadFlight.remove(id);

        Player p = getServer().getPlayer(id);
        if (p == null) return;

        if (hadFlight != null && !hadFlight
                && p.getGameMode() != GameMode.CREATIVE && p.getGameMode() != GameMode.SPECTATOR) {
            p.setFlying(false);
            p.setAllowFlight(false);
        }

        // Safe landing after the dash
        p.setFallDistance(0f);
        noFall.add(id);
        getServer().getScheduler().runTaskLater(this, () -> noFall.remove(id), 200L);
    }

    private void tridentBuff(Player player) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long last = tridentBuffCooldowns.get(id);
        if (last != null && now - last < DILIGENCE_BUFF_COOLDOWN_MS) {
            sendCooldown(player, "Boost", DILIGENCE_BUFF_COOLDOWN_MS - (now - last));
            return;
        }
        tridentBuffCooldowns.put(id, now);

        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, DILIGENCE_BUFF_TICKS, 2, false, true));
        player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, DILIGENCE_BUFF_TICKS, 2, false, true));

        Location loc = player.getLocation();
        loc.getWorld().spawnParticle(Particle.CLOUD, loc.clone().add(0, 1, 0), 30, 0.5, 0.8, 0.5, 0.05);
        loc.getWorld().playSound(loc, Sound.BLOCK_BEACON_POWER_SELECT, 1.0f, 1.2f);
    }

    // ---------------- Sloth ----------------

    private void summonZombies(Player player) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long last = summonCooldowns.get(id);
        if (last != null && now - last < SLOTH_SUMMON_COOLDOWN_MS) {
            sendCooldown(player, "Summon", SLOTH_SUMMON_COOLDOWN_MS - (now - last));
            return;
        }
        summonCooldowns.put(id, now);

        removeMinions(id); // clear any leftovers from an earlier summon

        List<Zombie> list = new ArrayList<>();
        Location base = player.getLocation();
        for (int i = 0; i < 3; i++) {
            double angle = 2 * Math.PI * i / 3;
            Location spawn = base.clone().add(Math.cos(angle) * 2, 0, Math.sin(angle) * 2);
            Zombie zombie = base.getWorld().spawn(spawn, Zombie.class, z -> {
                z.setBaby(false);
                z.setCanPickupItems(false);
                z.customName(Component.text("Sloth's Minion", NamedTextColor.DARK_GREEN));
                z.setCustomNameVisible(false);
                z.getPersistentDataContainer().set(minionKey, PersistentDataType.STRING, id.toString());

                EntityEquipment eq = z.getEquipment();
                eq.setHelmet(new ItemStack(Material.NETHERITE_HELMET));
                eq.setChestplate(new ItemStack(Material.NETHERITE_CHESTPLATE));
                eq.setLeggings(new ItemStack(Material.NETHERITE_LEGGINGS));
                eq.setBoots(new ItemStack(Material.NETHERITE_BOOTS));
                eq.setItemInMainHand(new ItemStack(Material.NETHERITE_SWORD));
                eq.setHelmetDropChance(0f);
                eq.setChestplateDropChance(0f);
                eq.setLeggingsDropChance(0f);
                eq.setBootsDropChance(0f);
                eq.setItemInMainHandDropChance(0f);
            });
            list.add(zombie);
            base.getWorld().spawnParticle(Particle.CLOUD, spawn.clone().add(0, 1, 0), 15, 0.3, 0.5, 0.3, 0.02);
        }
        base.getWorld().playSound(base, Sound.ENTITY_ZOMBIE_VILLAGER_CONVERTED, 1.0f, 0.8f);
        minions.put(id, list);

        BukkitTask task = new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                ticks += 20;
                if (!player.isOnline() || ticks >= SLOTH_MINION_LIFETIME_TICKS) {
                    removeMinions(id);
                    return;
                }
                for (Zombie z : list) {
                    if (!z.isValid()) continue;
                    if (z.getTarget() != null && !z.getTarget().isDead()) continue;

                    LivingEntity best = null;
                    double bestDist = Double.MAX_VALUE;
                    for (Entity e : z.getNearbyEntities(16, 8, 16)) {
                        if (!(e instanceof LivingEntity le) || e.equals(player)
                                || e instanceof ArmorStand || isMinion(e)) continue;
                        if (!(e instanceof Monster) && !(e instanceof Player)) continue;
                        if (e instanceof Player p
                                && (p.getGameMode() == GameMode.CREATIVE || p.getGameMode() == GameMode.SPECTATOR)) continue;
                        double d = e.getLocation().distanceSquared(z.getLocation());
                        if (d < bestDist) {
                            bestDist = d;
                            best = le;
                        }
                    }
                    if (best != null) z.setTarget(best);
                }
            }
        }.runTaskTimer(this, 20L, 20L);
        minionTasks.put(id, task);
    }

    private void removeMinions(UUID id) {
        BukkitTask task = minionTasks.remove(id);
        if (task != null) task.cancel();
        List<Zombie> list = minions.remove(id);
        if (list == null) return;
        for (Zombie z : list) {
            if (z.isValid()) {
                z.getWorld().spawnParticle(Particle.POOF, z.getLocation().add(0, 1, 0), 15, 0.3, 0.5, 0.3, 0.02);
                z.remove();
            }
        }
    }

    private void stun(Player player) {
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        Long last = stunCooldowns.get(id);
        if (last != null && now - last < STUN_COOLDOWN_MS) {
            sendCooldown(player, "Stun", STUN_COOLDOWN_MS - (now - last));
            return;
        }
        stunCooldowns.put(id, now);

        Location center = player.getLocation();
        for (Entity e : player.getNearbyEntities(STUN_RADIUS, STUN_RADIUS, STUN_RADIUS)) {
            if (!(e instanceof LivingEntity target) || e instanceof ArmorStand || isMinion(e)) continue;
            if (target.getLocation().distanceSquared(center) > STUN_RADIUS * STUN_RADIUS) continue;

            // Can't move or jump
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, STUN_TICKS, 255, false, true));
            target.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, STUN_TICKS, 128, false, false));

            // Mobs also lose their AI so they can't attack or move
            if (!(target instanceof Player) && target.hasAI()) {
                target.setAI(false);
                getServer().getScheduler().runTaskLater(this, () -> {
                    if (target.isValid()) target.setAI(true);
                }, STUN_TICKS);
            }
            target.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0, 1, 0), 20, 0.4, 0.6, 0.4, 0.1);
        }

        // Shockwave ring
        Particle.DustOptions green = new Particle.DustOptions(Color.GREEN, 1.5f);
        for (int i = 0; i < 48; i++) {
            double angle = 2 * Math.PI * i / 48;
            Location p = center.clone().add(Math.cos(angle) * STUN_RADIUS, 0.2, Math.sin(angle) * STUN_RADIUS);
            center.getWorld().spawnParticle(Particle.DUST, p, 1, 0, 0, 0, 0, green);
        }
        center.getWorld().playSound(center, Sound.ENTITY_IRON_GOLEM_DAMAGE, 1.2f, 0.6f);
    }

    @EventHandler
    public void onMinionTarget(EntityTargetLivingEntityEvent event) {
        if (!(event.getTarget() instanceof Player p)) return;
        String owner = event.getEntity().getPersistentDataContainer().get(minionKey, PersistentDataType.STRING);
        if (owner != null && owner.equals(p.getUniqueId().toString())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onMinionDamage(EntityDamageByEntityEvent event) {
        String owner = event.getDamager().getPersistentDataContainer().get(minionKey, PersistentDataType.STRING);
        if (owner != null && owner.equals(event.getEntity().getUniqueId().toString())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onMinionDeath(EntityDeathEvent event) {
        if (isMinion(event.getEntity())) {
            event.getDrops().clear();
            event.setDroppedExp(0);
        }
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

        blockBeam(eye.clone().add(dir.clone().multiply(1.0)), dir, Math.max(1.0, length - 1.0), Material.RED_CONCRETE, 0.3f, 8);
        player.getWorld().playSound(eye, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.7f);
    }

    // ---------------- Ring ----------------

    private void toggleRing(Player player) {
        UUID id = player.getUniqueId();
        BukkitTask existing = rings.remove(id);
        if (existing != null) {
            existing.cancel();
            removeRingBlocks(id);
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
        List<BlockDisplay> ringList = new ArrayList<>();
        for (int i = 0; i < 16; i++) ringList.add(spawnBlockDisplay(player.getLocation(), Material.RED_NETHER_BRICKS, true));
        ringBlocks.put(id, ringList);

        BukkitTask task = new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || player.isDead()
                        || !isWrath(player.getInventory().getItemInMainHand())
                        || ticks >= RING_DURATION_TICKS) {
                    rings.remove(id);
                    removeRingBlocks(id);
                    cancel();
                    return;
                }

                Location center = player.getLocation();

                // The ring is a circle of orbiting blocks that follows the player
                List<BlockDisplay> blocks = ringBlocks.get(id);
                if (blocks != null) {
                    double orbit = ticks * 0.15;
                    for (int i = 0; i < blocks.size(); i++) {
                        double a = orbit + 2 * Math.PI * i / blocks.size();
                        BlockDisplay b = blocks.get(i);
                        moveDisplay(b, center);
                        setTransform(b, blockTransform(new Vector3f((float) (Math.cos(a) * RING_RADIUS),
                                (float) (0.9 + 0.25 * Math.sin(ticks * 0.2 + i)), (float) (Math.sin(a) * RING_RADIUS)),
                                new Quaternionf().rotateY((float) -a), new Vector3f(0.45f, 0.45f, 0.45f)), 2);
                    }
                }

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
