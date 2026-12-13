package com.xiaomian124.christmas;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.persistence.PersistentDataType;

public class ArrangeListener implements Listener {

    @EventHandler
    public void onEditClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!EggManager.editModePlayers.contains(player.getUniqueId())) return;

        boolean hasSapling = player.getInventory().getItemInMainHand().getType() == Material.SPRUCE_SAPLING
                || player.getInventory().getItemInOffHand().getType() == Material.SPRUCE_SAPLING;
        if (!hasSapling) return;

        if (event.getAction() == Action.RIGHT_CLICK_BLOCK || event.getAction() == Action.RIGHT_CLICK_AIR) {
            event.setCancelled(true);
            return;
        }

        if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
            event.setCancelled(true);
            Block clicked = event.getClickedBlock();
            if (clicked == null) return;

            double offsetX = (Math.random() > 0.5 ? 0.25 : 0.75);
            double offsetZ = (Math.random() > 0.5 ? 0.25 : 0.75);
            org.bukkit.Location spawnLoc = clicked.getRelative(event.getBlockFace()).getLocation().add(offsetX, 0.2, offsetZ);

            EggManager.spawnEgg(player, spawnLoc);
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 1f, 1f);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onArmorStandManipulate(PlayerArmorStandManipulateEvent event) {
        if (event.getRightClicked().getPersistentDataContainer().has(ChristmasPlugin.EGG_KEY, PersistentDataType.BYTE)) {
            event.setCancelled(true);
            handleEggClick(event.getPlayer(), event.getRightClicked());
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteractAtEntity(PlayerInteractAtEntityEvent event) {
        if (event.getRightClicked() instanceof ArmorStand stand) {
            if (stand.getPersistentDataContainer().has(ChristmasPlugin.EGG_KEY, PersistentDataType.BYTE)) {
                event.setCancelled(true);
                handleEggClick(event.getPlayer(), stand);
            }
        }
    }

    private void handleEggClick(Player player, org.bukkit.entity.Entity stand) {
        // ⭐ 获取 eggId
        String eggId = stand.getPersistentDataContainer().get(ChristmasPlugin.EGG_ID_KEY, PersistentDataType.STRING);
        if (eggId == null) return;
        EggManager.EggData egg = EggManager.getEggById(eggId);
        if (egg == null) return;

        if (EggManager.editModePlayers.contains(player.getUniqueId())) {
            boolean hasSapling = player.getInventory().getItemInMainHand().getType() == Material.SPRUCE_SAPLING
                    || player.getInventory().getItemInOffHand().getType() == Material.SPRUCE_SAPLING;

            if (hasSapling) {
                EggManager.removeEgg(player, egg);
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 1f);
            }
        }
        else {
            // 时间锁
            if (!ChristmasPlugin.getInstance().isEventActive()) {
                player.sendActionBar(net.kyori.adventure.text.Component.text("彩蛋已过期，你无法获取！", net.kyori.adventure.text.format.NamedTextColor.RED));
                player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
                return;
            }

            if (!player.getPersistentDataContainer().has(new org.bukkit.NamespacedKey(ChristmasPlugin.getInstance(), "found_egg_" + egg.eggId), PersistentDataType.BYTE)) {
                Particle.Spell spellData = new Particle.Spell(org.bukkit.Color.WHITE, 1.0f);
                stand.getWorld().spawnParticle(Particle.INSTANT_EFFECT, stand.getLocation().add(0, 0.5, 0), 1, 0, 0, 0, 0, spellData);
            }
            EggManager.claimEgg(player, egg);
        }
    }
}