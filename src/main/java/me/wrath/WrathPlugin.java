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
}name: WrathSword
version: 1.0
main: me.wrath.WrathPlugin
api-version: "1.21"
commands:
  wrath:
    description: Gives you the Wrath sword
    usage: /wrath
    permission: wrath.give
  patience:
    description: Gives you the Patience mace
    usage: /patience
    permission: patience.give
permissions:
  wrath.give:
    description: Allows giving yourself the Wrath sword
    default: op
  patience.give:
    description: Allows giving yourself the Patience mace
    default: op
