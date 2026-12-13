package com.xiaomian124.christmas;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class EquipmentListener implements Listener {

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet != null && helmet.hasItemMeta() && helmet.getItemMeta().getPersistentDataContainer().has(ChristmasPlugin.SOUVENIR_KEY, PersistentDataType.BYTE)) {

            // 1. 受到的攻击伤害 -20%
            if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK) {
                event.setDamage(event.getDamage() * 0.8);
            }

            // 2. 爆炸抗性 +10% (受到爆炸伤害减少10%)
            if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION
                    || event.getCause() == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION) {
                event.setDamage(event.getDamage() * 0.9);
            }
        }

        // 胸甲：免疫所有弹射物伤害
        if (hasEquip(player, EquipmentSlot.CHEST, "christmas_chestplate")
                && event.getCause() == EntityDamageEvent.DamageCause.PROJECTILE) {
            event.setCancelled(true);
            return;
        }

        double multiplier = 1.0;

        // 头盔：受到的攻击伤害 -40%
        if (hasEquip(player, EquipmentSlot.HEAD, "christmas_helmet")
                && event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK) {
            multiplier *= 0.60;
        }

        // 护腿：受到的爆炸伤害 -50%
        if (hasEquip(player, EquipmentSlot.LEGS, "christmas_leggings")
                && (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION
                || event.getCause() == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION)) {
            multiplier *= 0.50;
        }

        // 靴子：受到的火焰伤害 -20%
        if (hasEquip(player, EquipmentSlot.FEET, "christmas_boots")
                && (event.getCause() == EntityDamageEvent.DamageCause.FIRE
                || event.getCause() == EntityDamageEvent.DamageCause.FIRE_TICK
                || event.getCause() == EntityDamageEvent.DamageCause.LAVA)) {
            multiplier *= 0.80;
        }

        if (multiplier < 1.0) {
            event.setDamage(event.getDamage() * multiplier);
        }
    }

    public static boolean hasEquip(Player player, EquipmentSlot slot, String key) {
        ItemStack item = player.getInventory().getItem(slot);
        if (item == null || !item.hasItemMeta()) return false;
        String stored = item.getItemMeta().getPersistentDataContainer()
                .get(ChristmasPlugin.EQUIP_KEY, PersistentDataType.STRING);
        return key.equals(stored);
    }
}