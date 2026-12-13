package com.xiaomian124.christmas;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.concurrent.ThreadLocalRandom;

public class GiftOpenListener implements Listener {

    private final ChristmasPlugin plugin;

    public GiftOpenListener(ChristmasPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        // ⭐ 删除原来的 if (event.getHand() != EquipmentSlot.HAND) return;

        if (event.getAction() != Action.RIGHT_CLICK_AIR
                && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.PLAYER_HEAD) return;
        if (!item.hasItemMeta()) return;
        if (!item.getItemMeta().getPersistentDataContainer()
                .has(ChristmasPlugin.GIFT_KEY, PersistentDataType.BYTE)) return;

        // 如果是副手触发的，且主手也拿着礼物，优先让主手处理，防止同时扣两个
        if (event.getHand() == EquipmentSlot.OFF_HAND) {
            ItemStack mainHand = event.getPlayer().getInventory().getItemInMainHand();
            if (mainHand.getType() == Material.PLAYER_HEAD && mainHand.hasItemMeta()
                    && mainHand.getItemMeta().getPersistentDataContainer().has(ChristmasPlugin.GIFT_KEY, PersistentDataType.BYTE)) {
                return;
            }
        }

        event.setCancelled(true);

        Player player = event.getPlayer();
        item.setAmount(item.getAmount() - 1);

        player.playSound(player.getLocation(), Sound.ENTITY_BAT_TAKEOFF, 1f, 1f);
        spawnFirework(player);
        giveLoot(player);
    }

    /**
     * 在玩家头顶 2 格生成无伤害烟花。
     * 只带 FireworkEffect（纯粒子），不带 firework star，所以天然不会伤害实体。
     */
    private void spawnFirework(Player player) {
        Location loc = player.getLocation().add(0, 2, 0);
        Firework firework = player.getWorld().spawn(loc, Firework.class);

        FireworkMeta meta = firework.getFireworkMeta();

        // ⭐ 修改 1：将类型改为 STAR（星型），它的扩散粒子范围是最大的
        FireworkEffect effect = FireworkEffect.builder()
                .with(FireworkEffect.Type.STAR)
                .withColor(
                        Color.YELLOW,
                        Color.ORANGE,
                        Color.LIME,
                        Color.GREEN,
                        Color.PURPLE
                )
                .trail(true)
                .flicker(true)
                .build();

        meta.addEffect(effect);
        // ⭐ 修改 2：把飞行高度改为 2，让它飞得更高，炸开时的视野更开阔
        meta.setPower(2);
        firework.setFireworkMeta(meta);
    }

    /**
     * 每个条目独立掷骰，一次礼物可能同时抽中多个物品。
     */
    private void giveLoot(Player player) {
        ItemStack result;
        // ⭐ 循环抽取，如果抽到了被限制的物品，就重新抽
        do {
            result = rollOneItem(player);
        } while (plugin.isLimitEnabled() && isLimited(player, result));

        giveOrDrop(player, result);

        // 只有装备和树才发全服公告
        if (isEquipmentOrTree(result)) {
            broadcastLoot(player, result);
            // ⭐ 记录玩家已获得该限制物
            markAsReceived(player, result);
        }
    }

    private ItemStack rollOneItem(Player player) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        double roll = r.nextDouble(145.0);
        if (roll < 54) return new ItemStack(Material.DIAMOND, r.nextInt(3, 9));  // 54
        else if (roll < 86) return new ItemStack(Material.NETHERITE_INGOT, r.nextInt(2, 6));  // 32
        else if (roll < 111) return new ItemStack(Material.NETHER_STAR, r.nextInt(1, 4));  // 25
        else if (roll < 121) return ItemFactory.createChristmasHelmet();  // 10
        else if (roll < 130) return ItemFactory.createChristmasChestplate();  // 9
        else if (roll < 138) return ItemFactory.createChristmasLeggings();  // 8
        else if (roll < 143) return ItemFactory.createChristmasBoots();  // 5
        else if (roll < 198) return ItemFactory.createChristmasCookie(); // 55
        else if (roll < 246) return ItemFactory.createChristmasTurkey(); // 48
        else if (roll < 298) return ItemFactory.createChristmasHam(); // 52
        else if (roll < 350) return ItemFactory.createChristmasSalmon(); // 52
        else if (roll < 402) return ItemFactory.createChristmasPudding(); // 52
        else if (roll < 454) return ItemFactory.createChristmasWine(); // 52
        else if (roll < 506) return ItemFactory.createChristmasCocoa(); //52
        else return ItemFactory.createChristmasTreeItem();
    }

    private boolean isLimited(Player player, ItemStack item) {
        if (item.getItemMeta() == null) return false;
        String equipKey = item.getItemMeta().getPersistentDataContainer().get(ChristmasPlugin.EQUIP_KEY, PersistentDataType.STRING);
        if (equipKey != null) {
            return player.getPersistentDataContainer().has(new NamespacedKey(plugin, "got_" + equipKey), PersistentDataType.BYTE);
        }
        if (item.getItemMeta().getPersistentDataContainer().has(ChristmasPlugin.TREE_ITEM_KEY, PersistentDataType.BYTE)) {
            return player.getPersistentDataContainer().has(new NamespacedKey(plugin, "got_tree"), PersistentDataType.BYTE);
        }
        return false;
    }

    private void markAsReceived(Player player, ItemStack item) {
        String equipKey = item.getItemMeta().getPersistentDataContainer().get(ChristmasPlugin.EQUIP_KEY, PersistentDataType.STRING);
        if (equipKey != null) {
            player.getPersistentDataContainer().set(new NamespacedKey(plugin, "got_" + equipKey), PersistentDataType.BYTE, (byte) 1);
        } else if (item.getItemMeta().getPersistentDataContainer().has(ChristmasPlugin.TREE_ITEM_KEY, PersistentDataType.BYTE)) {
            player.getPersistentDataContainer().set(new NamespacedKey(plugin, "got_tree"), PersistentDataType.BYTE, (byte) 1);
        }
    }

    private boolean isEquipmentOrTree(ItemStack item) {
        return item.getType() == Material.NETHERITE_HELMET || item.getType() == Material.NETHERITE_CHESTPLATE ||
                item.getType() == Material.NETHERITE_LEGGINGS || item.getType() == Material.NETHERITE_BOOTS ||
                item.getItemMeta().getPersistentDataContainer().has(ChristmasPlugin.TREE_ITEM_KEY, PersistentDataType.BYTE);
    }

    /**
     * 背包有空位放背包，满了掉落在脚下。
     */
    private void giveOrDrop(Player player, ItemStack item) {
        if (player.getInventory().firstEmpty() == -1) {
            player.getWorld().dropItemNaturally(player.getLocation(), item);
        } else {
            player.getInventory().addItem(item);
        }
    }

    /**
     * 全服公告，%item% 直接使用物品的 displayName Component，
     * 所以公告中物品名称颜色与物品实际名称颜色一致。
     */
    private void broadcastLoot(Player player, ItemStack item) {
        Component itemName = item.getItemMeta().displayName();

        Component msg = Component.text()
                .append(Component.text(player.getName(), NamedTextColor.GOLD))
                .append(Component.text("在圣诞礼物中拆出了", NamedTextColor.GOLD))
                .append(itemName)
                .build();

        // ⭐ 只发给在线玩家，并且套用框框，避免发到控制台
        for (Player online : Bukkit.getOnlinePlayers()) {
            ChristmasPlugin.sendBoxedMessage(online, msg);
            online.playSound(online.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1f, 1f);
        }
    }
}