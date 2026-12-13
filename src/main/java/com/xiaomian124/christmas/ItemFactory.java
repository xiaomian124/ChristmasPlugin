package com.xiaomian124.christmas;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class ItemFactory {

    private static final List<String> TEXTURES = List.of(
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWQ1YzM4ZmI1NjMyMGZhMTM2MzdhY2ZlODIwNzdiNmQ3ODBiODg5Zjc3NDJkNjliY2M2ZTVhZTAzNWVhZmQyNyJ9fX0=",
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDA4OTQ3ODE4MjBmODFiNzA2YTA4MTU3N2Q3MzkxYTZjMzBmMmM0NzRiMDg3YWNhMTRkNTRiNmY2NTlmMmVhNyJ9fX0=",
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTc4NjY4MDVmODc1MzM5ZWZiOTRlNjY3ODM3YzE5M2YyYTFiY2VkZWM4YjQxYmFiYmJmMGJiN2E3YzhmNjE0OCJ9fX0=",
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmIwOWRmOGYzODc1Yjk1YzlkMDU3NzI4MTUyZjlmNDRlNTQwZmQ3YWY4MjVkZjQ0YjNkYjQxNTVjY2VlYzQyOSJ9fX0="
    );

    public static ItemStack createGift() {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        item.editMeta(SkullMeta.class, meta -> {
            String randomTexture = TEXTURES.get(ThreadLocalRandom.current().nextInt(TEXTURES.size()));
            PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
            profile.setProperty(new ProfileProperty("textures", randomTexture));
            meta.setPlayerProfile(profile);

            meta.displayName(Component.text("圣诞礼物", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));

            List<Component> lore = new ArrayList<>();
            lore.add(Component.empty());
            lore.add(Component.text("圣诞老人在夜里给你塞的礼物！", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.empty());
            meta.lore(lore);

            meta.getPersistentDataContainer().set(ChristmasPlugin.GIFT_KEY, PersistentDataType.BYTE, (byte) 1);
        });
        return item;
    }

    // ==================== 装备相关 ====================

    public static ItemStack createChristmasHelmet() {
        return buildEquipment(Material.NETHERITE_HELMET, "圣诞帽子", NamedTextColor.DARK_GREEN, "christmas_helmet");
    }

    public static ItemStack createChristmasChestplate() {
        return buildEquipment(Material.NETHERITE_CHESTPLATE, "圣诞胸甲", NamedTextColor.DARK_GREEN, "christmas_chestplate");
    }

    public static ItemStack createChristmasLeggings() {
        return buildEquipment(Material.NETHERITE_LEGGINGS, "圣诞护腿", NamedTextColor.DARK_GREEN, "christmas_leggings");
    }

    public static ItemStack createChristmasBoots() {
        return buildEquipment(Material.NETHERITE_BOOTS, "圣诞靴子", NamedTextColor.DARK_GREEN, "christmas_boots");
    }

    private static ItemStack buildEquipment(Material material, String name, NamedTextColor color, String key) {
        Enchantment protection = Registry.ENCHANTMENT.get(NamespacedKey.minecraft("protection"));
        Enchantment unbreaking = Registry.ENCHANTMENT.get(NamespacedKey.minecraft("unbreaking"));

        ItemStack item = new ItemStack(material);
        item.editMeta(meta -> {
            meta.displayName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));
            if (protection != null) meta.addEnchant(protection, 5, true);
            if (unbreaking != null) meta.addEnchant(unbreaking, 8, true);
            meta.getPersistentDataContainer().set(ChristmasPlugin.EQUIP_KEY, PersistentDataType.STRING, key);
        });
        return item;
    }

    // ==================== 圣诞物品 =====================

    public static ItemStack createChristmasCookie()  { return buildFood(Material.COOKIE,      "姜饼人",   NamedTextColor.YELLOW, "christmas_cookie"); }
    public static ItemStack createChristmasTurkey()  { return buildFood(Material.COOKED_CHICKEN,"烤火鸡",   NamedTextColor.YELLOW, "christmas_turkey"); }
    public static ItemStack createChristmasHam()     { return buildFood(Material.RABBIT_FOOT, "烟熏火腿", NamedTextColor.GOLD,   "christmas_ham"); }
    public static ItemStack createChristmasSalmon()  { return buildFood(Material.TROPICAL_FISH,"三文鱼",   NamedTextColor.YELLOW, "christmas_salmon"); }
    public static ItemStack createChristmasPudding() { return buildFood(Material.RABBIT_STEW, "圣诞布丁", NamedTextColor.GOLD,   "christmas_pudding"); }
    public static ItemStack createChristmasWine()    { return buildFood(Material.HONEY_BOTTLE,"热红酒",   NamedTextColor.GOLD,   "christmas_wine"); }
    public static ItemStack createChristmasCocoa()   { return buildFood(Material.MILK_BUCKET, "热可可",   NamedTextColor.GOLD,   "christmas_cocoa"); }

    private static ItemStack buildFood(Material material, String name, NamedTextColor color, String key) {
        ItemStack item = new ItemStack(material);
        item.editMeta(meta -> {
            meta.displayName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));
            meta.getPersistentDataContainer().set(ChristmasPlugin.EQUIP_KEY, PersistentDataType.STRING, key);
        });
        return item;
    }

    // ==================== 圣诞树物品 ====================

    public static ItemStack createChristmasTreeItem() {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        item.editMeta(SkullMeta.class, meta -> {
            PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
            profile.setProperty(new ProfileProperty("textures", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2NlMmEyMWM0MTRkOGM5ZGMzMTZiNjQ4N2JjYmQxZTA5OGM4ZWM4MDhhYjYyNmUwZDUxMGM3NjMyM2U5YTEzYiJ9fX0="));
            meta.setPlayerProfile(profile);

            meta.displayName(Component.text("圣诞树", NamedTextColor.DARK_RED).decoration(TextDecoration.ITALIC, false));

            List<Component> lore = new ArrayList<>();
            lore.add(Component.empty());
            lore.add(Component.text("叮叮当~", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.empty());
            meta.lore(lore);

            meta.setMaxStackSize(1);
            meta.getPersistentDataContainer().set(ChristmasPlugin.TREE_ITEM_KEY, PersistentDataType.BYTE, (byte) 1);
        });
        return item;
    }

    // ==================== 纪念品相关 ====================

    public static ItemStack createSouvenir() {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        item.editMeta(SkullMeta.class, meta -> {
            PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
            profile.setProperty(new ProfileProperty("textures", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGZjMDVmZDY5MzM4YzkwMTNmMzJhMjVhOTQyMDk5NDIyMDgyZDA1OTY4YmI1YjU0OTc2MDdjZjAxYmU5MWE5ZSJ9fX0="));
            meta.setPlayerProfile(profile);

            meta.displayName(Component.text("卡皮巴拉玩偶", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));

            List<Component> lore = new ArrayList<>();
            lore.add(Component.empty());
            lore.add(Component.text("软软的卡皮巴拉玩偶，可爱捏", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("BDWL 2026 圣诞节纪念品", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.empty());

            lore.add(Component.text("戴在头上时：", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("力量 II", NamedTextColor.BLUE).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("生命恢复 II", NamedTextColor.BLUE).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("速度 I", NamedTextColor.BLUE).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("+2 攻击伤害", NamedTextColor.BLUE).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("+5 幸运", NamedTextColor.BLUE).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("-20% 受到的攻击伤害", NamedTextColor.BLUE).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("+10% 爆炸抗性", NamedTextColor.BLUE).decoration(TextDecoration.ITALIC, false));
            meta.lore(lore);

            meta.setMaxStackSize(1);
            meta.getPersistentDataContainer().set(ChristmasPlugin.SOUVENIR_KEY, PersistentDataType.BYTE, (byte) 1);
        });
        return item;
    }
}