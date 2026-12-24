package com.example.bermuda;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class WaveManager {

    private static final String[] TITLES = {
            "...за тобой наблюдают...",
            "Туман шепчет твоё имя",
            "Компас сошёл с ума",
            "Под водой что-то движется...",
            "Небо здесь неправильного цвета"
    };

    private final BermudaPlugin plugin;
    private final Zone zone;
    private final Random random = new Random();

    private boolean sessionActive = false;
    private BukkitTask waveTask;
    private BukkitTask sessionEndTask;

    public WaveManager(BermudaPlugin plugin, Zone zone) {
        this.plugin = plugin;
        this.zone = zone;
    }

    public boolean isSessionActive() {
        return sessionActive;
    }

    public void startSession(int durationMinutes) {
        if (sessionActive) return;
        sessionActive = true;
        Bukkit.broadcastMessage("§9⚔ Туман опустился над Бермудским треугольником. Ивент начался!");

        long intervalTicks = Math.max(30, plugin.getConfig().getInt("wave.interval-seconds", 300)) * 20L;
        waveTask = Bukkit.getScheduler().runTaskTimer(plugin, this::runWave, 5L, intervalTicks);

        long durationTicks = Math.max(1, durationMinutes) * 60L * 20L;
        sessionEndTask = Bukkit.getScheduler().runTaskLater(plugin, this::endSession, durationTicks);
    }

    public void endSession() {
        if (!sessionActive) return;
        sessionActive = false;
        if (waveTask != null) { waveTask.cancel(); waveTask = null; }
        if (sessionEndTask != null) { sessionEndTask.cancel(); sessionEndTask = null; }
        Bukkit.broadcastMessage("§9Туман над Бермудами рассеялся. Треугольник затих до следующего раза...");
    }

    public void shutdown() {
        if (waveTask != null) waveTask.cancel();
        if (sessionEndTask != null) sessionEndTask.cancel();
        sessionActive = false;
    }

    private void runWave() {
        String worldName = plugin.getConfig().getString("world", "world");
        World w = Bukkit.getWorld(worldName);
        if (w == null) return;

        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!p.getWorld().equals(w)) continue;
            Location loc = p.getLocation();
            if (!zone.contains(loc.getX(), loc.getZ())) continue;
            runAnomalies(p);
        }
        spawnLootChests(w);
    }

    private void runAnomalies(Player p) {
        String title = TITLES[random.nextInt(TITLES.length)];
        p.sendTitle("§8☠ §9" + title, "", 10, 60, 20);
        p.playSound(p.getLocation(), Sound.ENTITY_ELDER_GUARDIAN_CURSE, 1.0f, 0.7f);

        PotionEffectType[] pool = {
                PotionEffectType.BLINDNESS,
                PotionEffectType.DARKNESS,
                PotionEffectType.NAUSEA,
                PotionEffectType.SLOWNESS
        };
        PotionEffectType effectType = pool[random.nextInt(pool.length)];
        p.addPotionEffect(new PotionEffect(effectType, 20 * 15, 0));

        if (random.nextDouble() < plugin.getConfig().getDouble("wave.lightning-chance", 0.4)) {
            p.getWorld().strikeLightningEffect(p.getLocation());
            p.damage(2.0);
        }

        vanishItems(p);
        startFog(p);
    }

    /** Забирает случайные предметы из основного инвентаря (броня и левая рука защищены). */
    private void vanishItems(Player p) {
        int min = plugin.getConfig().getInt("wave.vanish-min", 1);
        int max = plugin.getConfig().getInt("wave.vanish-max", 2);
        int count = min + random.nextInt(Math.max(1, max - min + 1));

        PlayerInventory inv = p.getInventory();
        ItemStack[] storage = inv.getStorageContents();

        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < storage.length; i++) {
            ItemStack it = storage[i];
            if (it != null && !it.getType().isAir()) slots.add(i);
        }
        if (slots.isEmpty()) return;

        Collections.shuffle(slots, random);
        Map<String, Integer> lost = new LinkedHashMap<>();
        int taken = Math.min(count, slots.size());
        for (int i = 0; i < taken; i++) {
            int slot = slots.get(i);
            ItemStack it = inv.getItem(slot);
            if (it == null || it.getType().isAir()) continue;
            String name = RuNames.name(it.getType());
            lost.merge(name, it.getAmount(), Integer::sum);
            inv.setItem(slot, null);
        }
        if (lost.isEmpty()) return;

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : lost.entrySet()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(e.getKey()).append(" ×").append(e.getValue());
        }
        p.sendMessage("§8☠ §fТуман забрал ваше имущество: §e" + sb);
        p.sendActionBar("§7Вы потеряли предметов: " + lost.size());
    }

    private void startFog(Player p) {
        int seconds = plugin.getConfig().getInt("wave.fog-seconds", 25);
        new BukkitRunnable() {
            int remaining = Math.max(1, seconds) * 4; // каждые 5 тиков

            @Override
            public void run() {
                if (!p.isOnline()) { cancel(); return; }
                Location loc = p.getLocation();
                if (!zone.contains(loc.getX(), loc.getZ())) { cancel(); return; }
                loc.add(0, 1.2, 0);
                p.getWorld().spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, loc, 12, 1.2, 0.8, 1.2, 0.01);
                p.getWorld().spawnParticle(Particle.ASH, loc, 30, 2.0, 1.0, 2.0, 0.02);
                if (--remaining <= 0) cancel();
            }
        }.runTaskTimer(plugin, 0L, 5L);
    }

    /** Раскладывает сундуки с лутом на дне в случайных точках треугольника. */
    public void spawnLootChests(World w) {
        int chests = plugin.getConfig().getInt("loot.chests-per-wave", 2);
        int depth = plugin.getConfig().getInt("loot.min-depth", 4);
        List<double[]> v = zone.getVertices();
        if (v.size() < 3) return;

        for (int n = 0; n < chests; n++) {
            double[] pt = randomPointInTriangle(v);
            int x = (int) Math.floor(pt[0]);
            int z = (int) Math.floor(pt[1]);
            if (!w.isChunkLoaded(x >> 4, z >> 4)) continue;

            boolean placed = false;
            for (int y = 55; y >= 20 && !placed; y--) {
                Block at = w.getBlockAt(x, y, z);
                Block below = w.getBlockAt(x, y - 1, z);
                if (at.getType() == Material.WATER && below.getType().isSolid()) {
                    int waterAbove = 0;
                    for (int yy = y + 1; yy <= 63; yy++) {
                        if (w.getBlockAt(x, yy, z).getType() == Material.WATER) waterAbove++;
                    }
                    if (waterAbove < depth) continue;

                    Block chestBlock = w.getBlockAt(x, y, z);
                    chestBlock.setType(Material.CHEST);
                    if (chestBlock.getState() instanceof Chest chest) {
                        fillChest(chest.getBlockInventory());
                    }
                    placed = true;
                }
            }
        }
    }

    private void fillChest(org.bukkit.inventory.Inventory inv) {
        var section = plugin.getConfig().getConfigurationSection("loot.items");
        if (section == null) return;
        for (String key : section.getKeys(false)) {
            double chance = section.getDouble(key);
            if (chance <= 0) continue;
            if (random.nextDouble() < chance) {
                Material m = Material.matchMaterial(key);
                if (m == null) continue;
                inv.setItem(inv.firstEmpty(), new ItemStack(m, 1));
                if (inv.firstEmpty() == -1) break;
            }
        }
    }

    private double[] randomPointInTriangle(List<double[]> v) {
        double r1 = Math.sqrt(random.nextDouble());
        double r2 = random.nextDouble();
        double a = 1.0 - r1;
        double b = r1 * (1.0 - r2);
        double c = r1 * r2;
        return new double[]{
                a * v.get(0)[0] + b * v.get(1)[0] + c * v.get(2)[0],
                a * v.get(0)[1] + b * v.get(1)[1] + c * v.get(2)[1]
        };
    }
}
