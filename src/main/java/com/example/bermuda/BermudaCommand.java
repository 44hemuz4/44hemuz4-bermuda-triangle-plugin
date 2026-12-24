package com.example.bermuda;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;

public class BermudaCommand implements CommandExecutor, TabCompleter {

    private final BermudaPlugin plugin;

    public BermudaCommand(BermudaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§9/bermuda info §7- зона и состояние");
            sender.sendMessage("§9/bermuda next §7- следующий запуск и оповещения");
            sender.sendMessage("§9/bermuda start §7- запустить сессию вручную");
            sender.sendMessage("§9/bermuda force §7- запуск ивента сейчас (учитывается в расписании)");
            sender.sendMessage("§9/bermuda chest §7- разложить сундуки с лутом");
            sender.sendMessage("§9/bermuda reload §7- перезагрузить конфиг");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "info" -> {
                StringBuilder sb = new StringBuilder("§9Вершины зоны:§7 ");
                for (double[] v : plugin.getZone().getVertices()) {
                    sb.append("(int) Math.round(").append(v[0]).append(", ").append(v[1]).append(") ");
                }
                sender.sendMessage(sb.toString().replace("(int) Math.round(", "("));
                sender.sendMessage("§9Ивент сейчас: §7"
                        + (plugin.getWaveManager().isSessionActive() ? "§aидёт" : "§cне идёт"));
            }
            case "next" -> {
                sender.sendMessage("§9Следующий запуск: §e" + plugin.getWeeklyScheduler().nextRunText());
            }
            case "start" -> {
                int duration = plugin.getConfig().getInt("weekly.duration-minutes", 60);
                plugin.getWaveManager().startSession(duration);
                sender.sendMessage("§aСессия запущена вручную.");
            }
            case "force" -> {
                plugin.getWeeklyScheduler().forceRun();
                sender.sendMessage("§aИвент запущен, расписание сдвинуто на следующую неделю.");
            }
            case "chest" -> {
                World w = Bukkit.getWorld(plugin.getConfig().getString("world", "world"));
                if (w == null) {
                    sender.sendMessage("§cМир не найден: " + plugin.getConfig().getString("world", "world"));
                } else {
                    plugin.getWaveManager().spawnLootChests(w);
                    sender.sendMessage("§aСундуки расставлены (если чанки загружены).");
                }
            }
            case "reload" -> {
                plugin.reloadConfig();
                sender.sendMessage("§aКонфиг перезагружен.");
            }
            default -> sender.sendMessage("§cНеизвестная подкоманда. /bermuda - список.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("info", "next", "start", "force", "chest", "reload").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}
