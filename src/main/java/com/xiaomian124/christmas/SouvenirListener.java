package com.xiaomian124.christmas;

import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Skull;
import org.bukkit.block.data.Rotatable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.UUID;

public class SouvenirListener implements Listener {

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_AIR) return;

        Player player = event.getPlayer();
        Block clickedBlock = event.getClickedBlock();

        // 1. 处理手持玩偶的情况（放置）
        ItemStack item = event.getItem();
        if (item != null && item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(ChristmasPlugin.SOUVENIR_KEY, PersistentDataType.BYTE)) {
            event.setCancelled(true);

            // 防双放
            if (event.getHand() == EquipmentSlot.OFF_HAND) {
                if (player.getInventory().getItemInMainHand().hasItemMeta()
                        && player.getInventory().getItemInMainHand().getItemMeta().getPersistentDataContainer().has(ChristmasPlugin.SOUVENIR_KEY, PersistentDataType.BYTE)) {
                    return;
                }
            }

            if (event.getAction() == Action.RIGHT_CLICK_BLOCK && clickedBlock != null && event.getBlockFace() == BlockFace.UP) {
                Block targetBlock = clickedBlock.getRelative(BlockFace.UP);
                if (!targetBlock.getType().isAir()) return;

                BlockFace rotation = getRotation(player);
                if (rotation == null) return;

                // 放置方块并设置纹理
                targetBlock.setType(Material.PLAYER_HEAD);
                Rotatable data = (Rotatable) targetBlock.getBlockData();
                data.setRotation(rotation);
                targetBlock.setBlockData(data);

                // ⭐ 关键：设置头颅纹理，防止变史蒂夫
                Skull skull = (Skull) targetBlock.getState();
                PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
                profile.setProperty(new com.destroystokyo.paper.profile.ProfileProperty("textures", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGZjMDVmZDY5MzM4YzkwMTNmMzJhMjVhOTQyMDk5NDIyMDgyZDA1OTY4YmI1YjU0OTc2MDdjZjAxYmU5MWE5ZSJ9fX0="));
                skull.setPlayerProfile(profile);
                skull.update(true, false);

                item.setAmount(item.getAmount() - 1);
            }
            return; // 拿着玩偶已经处理完毕，直接返回
        }

        // 2. 处理右键地上的玩偶（不拿玩偶时）
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && clickedBlock != null && clickedBlock.getType() == Material.PLAYER_HEAD) {
            // 这里简单判断：如果是头颅，就触发治疗
            // 更严谨的做法是判断 SkullState 的纹理 Hash，但为了性能简化
            player.playSound(player.getLocation(), Sound.ENTITY_PANDA_AMBIENT, 1f, 1f);
            player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 30, 2));
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() == Material.PLAYER_HEAD) {
            Skull skull = (Skull) block.getState();
            if (skull.getPlayerProfile() != null && skull.getPlayerProfile().getProperties().stream()
                    .anyMatch(p -> p.getValue().equals("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGZjMDVmZDY5MzM4YzkwMTNmMzJhMjVhOTQyMDk5NDIyMDgyZDA1OTY4YmI1YjU0OTc2MDdjZjAxYmU5MWE5ZSJ9fX0="))) {
                event.setDropItems(false);
                block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5), ItemFactory.createSouvenir());
            }
        }
    }

    // ⭐ 修复资源包取消提示
    @EventHandler
    public void onResourcePackStatus(PlayerResourcePackStatusEvent event) {
        if (event.getStatus() == PlayerResourcePackStatusEvent.Status.ACCEPTED) {
            net.kyori.adventure.text.Component msg = net.kyori.adventure.text.Component.text("已开始下载", net.kyori.adventure.text.format.NamedTextColor.GREEN)
                    .append(net.kyori.adventure.text.Component.newline())
                    .append(net.kyori.adventure.text.Component.newline())
                    .append(net.kyori.adventure.text.Component.text("这可能需要一些时间…", net.kyori.adventure.text.format.NamedTextColor.YELLOW));

            ChristmasPlugin.sendBoxedMessage(event.getPlayer(), msg);
        } else if (event.getStatus() == PlayerResourcePackStatusEvent.Status.DECLINED) {
            ChristmasPlugin.sendBoxedMessage(event.getPlayer(), net.kyori.adventure.text.Component.text("你取消了资源包下载。", net.kyori.adventure.text.format.NamedTextColor.RED));
        }
    }

    private BlockFace getRotation(Player player) {
        float yaw = player.getLocation().getYaw();
        if (yaw >= -22.5 && yaw < 22.5) return BlockFace.SOUTH;
        if (yaw >= 22.5 && yaw < 67.5) return BlockFace.SOUTH_WEST;
        if (yaw >= 67.5 && yaw < 112.5) return BlockFace.WEST;
        if (yaw >= 112.5 && yaw < 157.5) return BlockFace.NORTH_WEST;
        if (yaw >= 157.5 || yaw < -157.5) return BlockFace.NORTH;
        if (yaw >= -157.5 && yaw < -112.5) return BlockFace.NORTH_EAST;
        if (yaw >= -112.5 && yaw < -67.5) return BlockFace.EAST;
        if (yaw >= -67.5 && yaw < -22.5) return BlockFace.SOUTH_EAST;
        return BlockFace.NORTH;
    }
}