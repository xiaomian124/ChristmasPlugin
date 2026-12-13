package com.xiaomian124.christmas;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedLeaveEvent;
import org.bukkit.event.world.TimeSkipEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SleepListener implements Listener {

    // 用来存放“因夜晚跳过而自然醒来”的玩家UUID
    private final Set<UUID> naturallyWokeUp = new HashSet<>();

    /**
     * 监听时间跳过事件。
     * 当所有玩家睡觉导致夜晚跳过时，将这个世界里的所有玩家标记为“自然醒来”。
     */
    @EventHandler
    public void onTimeSkip(TimeSkipEvent event) {
        if (event.getSkipReason() == TimeSkipEvent.SkipReason.NIGHT_SKIP) {
            // 将当前世界所有在线玩家标记为自然醒来
            for (Player player : event.getWorld().getPlayers()) {
                naturallyWokeUp.add(player.getUniqueId());
            }
        }
    }

    /**
     * 监听离开床事件。
     * 只给那些被标记为“自然醒来”的玩家发放礼物。
     */
    @EventHandler
    public void onBedLeave(PlayerBedLeaveEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        // 检查玩家是否在我们的“自然醒来”名单里
        if (naturallyWokeUp.remove(uuid)) { // 使用 remove 方法，检查后立即清除标记
            giveGift(player);
        }
        // 如果不在名单里，说明是手动起床或别的原因，什么都不做
    }

    private void giveGift(Player player) {
        if (!ChristmasPlugin.getInstance().isEventActive()) {
            return;
        }

        ItemStack gift = ItemFactory.createGift();

        if (player.getInventory().firstEmpty() == -1) {
            player.getWorld().dropItemNaturally(player.getLocation(), gift);
            player.sendActionBar(Component.text("你收到了一份圣诞礼物", NamedTextColor.GOLD)
                    .append(Component.text(" 但你的物品栏已满，圣诞礼物已掉落在附近！", NamedTextColor.RED)));
        } else {
            player.getInventory().addItem(gift);
            player.sendActionBar(Component.text("你收到了一份圣诞礼物", NamedTextColor.GOLD));
        }

        player.playSound(player.getLocation(), Sound.ENTITY_DONKEY_CHEST, 1.0f, 1.0f);
    }
}