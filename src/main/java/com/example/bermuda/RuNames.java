package com.example.bermuda;

import org.bukkit.Material;

import java.util.HashMap;
import java.util.Map;

public final class RuNames {

    private static final Map<Material, String> NAMES = new HashMap<>();

    static {
        put("алмаз", Material.DIAMOND);
        put("изумруд", Material.EMERALD);
        put("золотой слиток", Material.GOLD_INGOT);
        put("железный слиток", Material.IRON_INGOT);
        put("медный слиток", Material.COPPER_INGOT);
        put("слиток незерита", Material.NETHERITE_INGOT);
        put("уголь", Material.COAL);
        put("древесный уголь", Material.CHARCOAL);
        put("хлеб", Material.BREAD);
        put("жареная говядина", Material.COOKED_BEEF);
        put("жареная свинина", Material.COOKED_PORKCHOP);
        put("жареная курица", Material.COOKED_CHICKEN);
        put("пшеница", Material.WHEAT);
        put("морковь", Material.CARROT);
        put("картофель", Material.POTATO);
        put("яблоко", Material.APPLE);
        put("золотое яблоко", Material.GOLDEN_APPLE);
        put("зачарованное золотое яблоко", Material.ENCHANTED_GOLDEN_APPLE);
        put("дубовое бревно", Material.OAK_LOG);
        put("камень", Material.STONE);
        put("булыжник", Material.COBBLESTONE);
        put("факел", Material.TORCH);
        put("динамит", Material.TNT);
        put("жемчуг Края", Material.ENDER_PEARL);
        put("огненный стержень", Material.BLAZE_ROD);
        put("кость", Material.BONE);
        put("нить", Material.STRING);
        put("кожа", Material.LEATHER);
        put("порох", Material.GUNPOWDER);
        put("красная пыль", Material.REDSTONE);
        put("лазурит", Material.LAPIS_LAZULI);
        put("кварц", Material.QUARTZ);
        put("обсидиан", Material.OBSIDIAN);
        put("трезубец", Material.TRIDENT);
        put("тотем бессмертия", Material.TOTEM_OF_UNDYING);
        put("сердце моря", Material.HEART_OF_THE_SEA);
        put("раковина наутилуса", Material.NAUTILUS_SHELL);
        put("осколок призмарина", Material.PRISMARINE_SHARD);
        put("кристаллы призмарина", Material.PRISMARINE_CRYSTALS);
        put("подзорная труба", Material.SPYGLASS);
        put("компас", Material.COMPASS);
        put("часы", Material.CLOCK);
        put("карта", Material.MAP);
        put("книга", Material.BOOK);
        put("бумага", Material.PAPER);
        put("стрела", Material.ARROW);
        put("лук", Material.BOW);
        put("железный меч", Material.IRON_SWORD);
        put("алмазный меч", Material.DIAMOND_SWORD);
        put("железная кирка", Material.IRON_PICKAXE);
        put("алмазная кирка", Material.DIAMOND_PICKAXE);
        put("алмазный шлем", Material.DIAMOND_HELMET);
        put("элитры", Material.ELYTRA);
        put("шалкеровый ящик", Material.SHULKER_BOX);
        put("пузырёк опыта", Material.EXPERIENCE_BOTTLE);
        put("осколок аметиста", Material.AMETHYST_SHARD);
        put("сахар", Material.SUGAR);
        put("яйцо", Material.EGG);
        put("мёд", Material.HONEY_BOTTLE);
        put("слизь", Material.SLIME_BALL);
        put("перепонка фантома", Material.PHANTOM_MEMBRANE);
        put("чернильный мешок", Material.INK_SAC);
        put("колба", Material.GLASS_BOTTLE);
        put("удочка", Material.FISHING_ROD);
        put("седло", Material.SADDLE);
        put("бирка", Material.NAME_TAG);
        put("гнилая плоть", Material.ROTTEN_FLESH);
        put("паутина", Material.COBWEB);
    }

    private static void put(String ru, Material m) {
        if (m != null) NAMES.put(m, ru);
    }

    public static String name(Material m) {
        return NAMES.getOrDefault(m, m.name().toLowerCase().replace('_', ' '));
    }

    private RuNames() {}
}
