package com.example.bermuda;

import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class WeeklyScheduler {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final Path STATE_FILE = Path.of("plugins", "BermudaTriangle", "schedule.properties");

    private final BermudaPlugin plugin;
    private final Random random = new Random();

    private Instant nextRun;
    private List<Announcement> announcements = new ArrayList<>();
    private boolean[] announced = new boolean[0];
    private BukkitTask task;

    private record Announcement(int offsetMinutes, String message) {}

    public WeeklyScheduler(BermudaPlugin plugin) {
        this.plugin = plugin;
        reloadAnnouncements();
        loadState();

        if (plugin.getConfig().getBoolean("weekly.enabled", true)) {
            if (nextRun == null || isMissed(nextRun)) {
                scheduleNextFrom(Instant.now());
            }
            task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 40L, 20L);
        } else {
            if (nextRun == null) scheduleNextFrom(Instant.now()); // только чтобы /bermuda next показывал
        }
    }

    public void reloadAnnouncements() {
        List<Announcement> list = new ArrayList<>();
        var section = plugin.getConfig().getMapList("weekly.announcements");
        for (Object o : section) {
            if (o instanceof java.util.Map<?, ?> m
                    && m.get("offset-minutes") instanceof Number n
                    && m.get("message") instanceof String s) {
                list.add(new Announcement(n.intValue(), s));
            }
        }
        list.sort((a, b) -> Integer.compare(b.offsetMinutes(), a.offsetMinutes()));
        announcements = list;
        announced = new boolean[list.size()];
    }

    private ZoneId zoneId() {
        return ZoneId.of(plugin.getConfig().getString("weekly.timezone", "Europe/Moscow"));
    }

    private LocalTime startTime() {
        try {
            return LocalTime.parse(plugin.getConfig().getString("weekly.time", "17:00"));
        } catch (Exception e) {
            return LocalTime.of(17, 0);
        }
    }

    private boolean isMissed(Instant run) {
        long catchup = plugin.getConfig().getLong("weekly.catchup-minutes", 120);
        return Instant.now().isAfter(run) && Instant.now().toEpochMilli() - run.toEpochMilli() > catchup * 60_000L;
    }

    /** Выбирает случайный день недели (или фиксированный из конфига) и ставит следующий запуск на 17:00. */
    private void scheduleNextFrom(Instant from) {
        int dayValue;
        if (plugin.getConfig().getBoolean("weekly.random-day", true)) {
            dayValue = 1 + random.nextInt(7); // 1 = понедельник ... 7 = воскресенье
        } else {
            try {
                dayValue = DayOfWeek.valueOf(plugin.getConfig().getString("weekly.day", "THURSDAY")).getValue();
            } catch (Exception e) {
                dayValue = 4;
            }
        }

        ZonedDateTime nowZ = from.atZone(zoneId());
        ZonedDateTime candidate = ZonedDateTime.of(nowZ.toLocalDate(), startTime(), zoneId());
        int delta = (dayValue - candidate.getDayOfWeek().getValue() + 7) % 7;
        candidate = candidate.plusDays(delta);
        if (!candidate.toInstant().isAfter(from)) {
            candidate = candidate.plusWeeks(1);
        }

        nextRun = candidate.toInstant();
        Arrays.fill(announced, false);
        saveState();
    }

    private void tick() {
        Instant now = Instant.now();
        if (nextRun == null) return;

        // Оповещения: за день, час, 15 минут, 5 минут (и меньше, если сервер проснулся позже)
        for (int i = 0; i < announcements.size(); i++) {
            if (announced[i]) continue;
            Instant fireAt = nextRun.minusSeconds(announcements.get(i).offsetMinutes() * 60L);
            if (!now.isBefore(fireAt)) {
                announced[i] = true;
                Bukkit.broadcastMessage(color(announcements.get(i).message()));
            }
        }

        if (!now.isBefore(nextRun)) {
            startEvent();
        }
    }

    private void startEvent() {
        int duration = plugin.getConfig().getInt("weekly.duration-minutes", 60);
        plugin.getWaveManager().startSession(duration);
        scheduleNextFrom(Instant.now());
    }

    /** Ручной запуск из команды: стартует сейчас и переносит расписание на следующую неделю. */
    public void forceRun() {
        startEvent();
    }

    public String nextRunText() {
        if (nextRun == null) return "расписание выключено";
        ZonedDateTime z = nextRun.atZone(zoneId());
        String day = z.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, new java.util.Locale("ru"));
        return day + ", " + z.format(FMT) + " (" + zoneId().getId() + ")";
    }

    private static String color(String s) {
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', s);
    }

    private void loadState() {
        try {
            if (!Files.exists(STATE_FILE)) return;
            try (InputStream in = Files.newInputStream(STATE_FILE)) {
                java.util.Properties props = new java.util.Properties();
                props.load(in);
                String v = props.getProperty("nextRunEpochMilli");
                if (v != null) {
                    nextRun = Instant.ofEpochMilli(Long.parseLong(v));
                }
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Не удалось прочитать schedule.properties: " + e.getMessage());
        }
    }

    private void saveState() {
        try {
            Files.createDirectories(STATE_FILE.getParent());
            java.util.Properties props = new java.util.Properties();
            if (nextRun != null) props.setProperty("nextRunEpochMilli", Long.toString(nextRun.toEpochMilli()));
            try (OutputStream out = Files.newOutputStream(STATE_FILE)) {
                props.store(out, "BermudaTriangle schedule (epoch millis)");
            }
        } catch (IOException e) {
            plugin.getLogger().warning("Не удалось сохранить schedule.properties: " + e.getMessage());
        }
    }

    public void shutdown() {
        if (task != null) task.cancel();
    }
}
