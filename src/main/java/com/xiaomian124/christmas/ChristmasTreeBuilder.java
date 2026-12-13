package com.xiaomian124.christmas;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.EulerAngle;

import java.util.UUID;

public final class ChristmasTreeBuilder {

    private static final UUID UUID_LEAF = UUID.nameUUIDFromBytes("christmas_tree_leaf".getBytes());
    private static final UUID UUID_TRUNK = UUID.nameUUIDFromBytes("christmas_tree_trunk".getBytes());
    private static final UUID UUID_OTHER = UUID.nameUUIDFromBytes("christmas_tree_other".getBytes());

    public static void spawn(World world, Location origin, String treeId) {
        for (ChristmasTreeData.Stand d : ChristmasTreeData.STANDS) {
            Location loc = origin.clone().add(d.x(), d.y(), d.z());
            ArmorStand stand = world.spawn(loc, ArmorStand.class, as -> {
                as.setSmall(d.small());

                // ⭐ 核心修复：必须使用 Marker，绝对免疫物理推挤，永远不会浮空！
                as.setMarker(true);

                as.setInvisible(true);
                as.setGravity(false);
                as.setBasePlate(false);
                as.setInvulnerable(true);
                as.setArms(false);
                as.setSilent(true);
                as.setCanPickupItems(false);
                as.setRotation(d.yaw(), d.pitch());

                as.setHeadPose(new EulerAngle(
                        Math.toRadians(d.headX()), Math.toRadians(d.headY()), Math.toRadians(d.headZ())));
                as.setRightArmPose(new EulerAngle(
                        Math.toRadians(d.rightArmX()), Math.toRadians(d.rightArmY()), Math.toRadians(d.rightArmZ())));
                as.setLeftArmPose(new EulerAngle(0, 0, 0));
                as.setLeftLegPose(new EulerAngle(0, 0, 0));
                as.setRightLegPose(new EulerAngle(0, 0, 0));
                as.setBodyPose(new EulerAngle(0, Math.toRadians(0.001), 0));

                as.getPersistentDataContainer().set(
                        ChristmasPlugin.TREE_ENTITY_KEY, PersistentDataType.STRING, treeId);

                if (d.id() == 1) {
                    as.getPersistentDataContainer().set(
                            ChristmasPlugin.TREE_ROOT_KEY, PersistentDataType.STRING, treeId);
                }
            });

            if (d.slot() == null) continue;
            ItemStack item = itemFor(d.item(), d.textureKey());
            EquipmentSlot slot = "head".equals(d.slot()) ? EquipmentSlot.HEAD : EquipmentSlot.HAND;
            stand.getEquipment().setItem(slot, item);
        }
    }

    private static ItemStack itemFor(String itemId, String textureBase64) {
        if (textureBase64 != null) {
            ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) skull.getItemMeta();

            UUID uuid = UUID_OTHER;
            if (ChristmasTreeData.TEXTURE_LEAF.equals(textureBase64)) uuid = UUID_LEAF;
            else if (ChristmasTreeData.TEXTURE_TRUNK.equals(textureBase64)) uuid = UUID_TRUNK;

            PlayerProfile profile = Bukkit.createProfile(uuid, "ChristmasTree");
            profile.setProperty(new ProfileProperty("textures", textureBase64));

            meta.setPlayerProfile(profile);
            skull.setItemMeta(meta);
            return skull;
        }
        Material mat = Material.matchMaterial(itemId);
        return new ItemStack(mat == null ? Material.LANTERN : mat, 1);
    }
}