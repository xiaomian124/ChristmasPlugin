package com.xiaomian124.christmas;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class TreeListener implements Listener {

    // ==================== 放置相关 ====================

    @EventHandler
    public void onPlace(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;
        if (!item.getItemMeta().getPersistentDataContainer().has(ChristmasPlugin.TREE_ITEM_KEY, PersistentDataType.BYTE)) return;

        // 拦截事件，防止变成原版头颅
        event.setCancelled(true);
        Player player = event.getPlayer();

        // 主副手防连放
        if (event.getHand() == EquipmentSlot.OFF_HAND) {
            ItemStack mainHand = player.getInventory().getItemInMainHand();
            if (mainHand.hasItemMeta() && mainHand.getItemMeta().getPersistentDataContainer().has(ChristmasPlugin.TREE_ITEM_KEY, PersistentDataType.BYTE)) {
                return;
            }
        }

        Location base = player.getLocation();
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getClickedBlock() != null) {
            base = event.getClickedBlock().getRelative(event.getBlockFace()).getLocation().add(0.5, 0, 0.5);
        } else {
            base = new Location(base.getWorld(), base.getBlockX() + 0.5, base.getBlockY(), base.getBlockZ() + 0.5);
        }

        if (!canPlaceTree(base)) {
            ChristmasPlugin.sendBoxedMessage(player, Component.text("你无法放置圣诞树", NamedTextColor.RED)
                    .append(Component.newline()).append(Component.newline())
                    .append(Component.text("因为此地方空间不足或无法放置此处！", NamedTextColor.RED)));
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 0.5f);
            return;
        }

        item.setAmount(item.getAmount() - 1);
        placeTree(base);
    }

    private void placeTree(Location base) {
        String treeId = UUID.randomUUID().toString();
        Location origin = base.clone().add(0, -1.45, 0);

        ChristmasTreeBuilder.spawn(base.getWorld(), origin, treeId);

        // 放置方块
        Block centerBlock = base.getBlock();
        centerBlock.setType(Material.SPRUCE_FENCE);

        // 设置持久化树叶，防止自然凋落
        Block leavesBlock = centerBlock.getRelative(BlockFace.UP);
        leavesBlock.setType(Material.SPRUCE_LEAVES);
        Leaves leavesData = (Leaves) leavesBlock.getBlockData();
        leavesData.setPersistent(true);
        leavesBlock.setBlockData(leavesData);

        centerBlock.getRelative(BlockFace.UP).getRelative(BlockFace.UP).setType(Material.GRANITE_WALL);

        base.getWorld().playSound(base, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1f, 1f);
    }

    // ==================== 交互相关 ====================

    @EventHandler
    public void onManipulate(PlayerArmorStandManipulateEvent event) {
        Entity stand = event.getRightClicked();
        if (stand.getPersistentDataContainer().has(ChristmasPlugin.TREE_ENTITY_KEY, PersistentDataType.STRING)) {
            event.setCancelled(true);
        }
    }

    // 右键音效：精准判断是否为树方块（带实体）
    @EventHandler
    public void onTreeRightClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_AIR) return;

        Block target = event.getClickedBlock();
        if (target == null) target = event.getPlayer().getTargetBlockExact(5);
        if (target == null) return;

        String treeId = findTreeIdByBlock(target);
        if (treeId != null) {
            event.setCancelled(true);
            target.getWorld().playSound(target.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1f, 1f);
        }
    }

    // 左键收回：精准判断是否为树方块（带实体）
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBlockLeftClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.LEFT_CLICK_BLOCK) return;

        Block block = event.getClickedBlock();
        if (block == null) return;

        String treeId = findTreeIdByBlock(block);
        if (treeId == null) return; // 普通栅栏直接放过

        event.setCancelled(true);
        Player player = event.getPlayer();

        if (!player.isSneaking()) {
            player.sendActionBar(Component.text("请潜行（Shift） + 左键点击树中心来收回", NamedTextColor.YELLOW));
            return;
        }

        if (player.getInventory().firstEmpty() == -1) {
            player.sendActionBar(Component.text("你无法收回圣诞树，因为你的物品栏已满！", NamedTextColor.RED));
            player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
            return;
        }

        destroyTree(treeId, block.getLocation(), false, false);

        player.getInventory().addItem(ItemFactory.createChristmasTreeItem());
        player.playSound(player.getLocation(), Sound.ENTITY_DONKEY_CHEST, 1f, 1f);
    }

    // ==================== 外界破坏事件拦截 ====================

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        handleExplosion(event.blockList());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        handleExplosion(event.blockList());
    }

    private void handleExplosion(List<Block> blocks) {
        Set<String> destroyedTrees = new HashSet<>();
        for (Block block : blocks) {
            String treeId = findTreeIdByBlock(block);
            if (treeId != null && !destroyedTrees.contains(treeId)) {
                destroyedTrees.add(treeId);
                destroyTree(treeId, block.getLocation(), true, false);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        handlePiston(event.getBlocks());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        handlePiston(event.getBlocks());
    }

    private void handlePiston(List<Block> blocks) {
        for (Block block : blocks) {
            String treeId = findTreeIdByBlock(block);
            if (treeId != null) {
                destroyTree(treeId, block.getLocation(), true, false);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockFromTo(BlockFromToEvent event) {
        Block toBlock = event.getToBlock();
        String treeId = findTreeIdByBlock(toBlock);
        if (treeId != null) {
            event.setCancelled(true);
            boolean isLava = event.getBlock().getType() == Material.LAVA;
            destroyTree(treeId, toBlock.getLocation(), !isLava, isLava);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBurn(BlockBurnEvent event) {
        Block block = event.getBlock();
        String treeId = findTreeIdByBlock(block);
        if (treeId != null) {
            destroyTree(treeId, block.getLocation(), false, true);
        }
    }

    @EventHandler
    public void onTreeDeath(EntityDeathEvent event) {
        if (event.getEntity().getPersistentDataContainer().has(ChristmasPlugin.TREE_ENTITY_KEY, PersistentDataType.STRING)) {
            event.getDrops().clear();
        }
    }

    // ==================== 核心逻辑 ====================

    public static void destroyTree(String treeId, Location loc, boolean dropItem, boolean isBurnt) {
        // 1. 清理实体
        for (Entity entity : loc.getWorld().getNearbyEntities(loc, 10, 10, 10)) {
            String id = entity.getPersistentDataContainer().get(ChristmasPlugin.TREE_ENTITY_KEY, PersistentDataType.STRING);
            if (treeId.equals(id)) {
                entity.remove();
            }
        }

        // 2. 寻找树干（栅栏）并清理方块
        Block centerBlock = loc.getBlock();
        for (int y = 2; y >= -3; y--) {
            Block check = centerBlock.getRelative(0, y, 0);
            if (check.getType() == Material.SPRUCE_FENCE) {
                centerBlock = check;
                break;
            }
        }

        for (int x = -1; x <= 1; x++) {
            for (int y = 0; y <= 3; y++) {
                for (int z = -1; z <= 1; z++) {
                    Block b = centerBlock.getRelative(x, y, z);
                    if (isTreeBlock(b)) {
                        b.setType(Material.AIR);
                    }
                }
            }
        }

        // 3. 掉落物
        if (dropItem) {
            loc.getWorld().dropItemNaturally(centerBlock.getLocation().add(0.5, 0.5, 0.5), ItemFactory.createChristmasTreeItem());
        }

        // 4. 音效
        if (isBurnt) {
            loc.getWorld().playSound(loc, Sound.BLOCK_FIRE_EXTINGUISH, 1f, 1f);
        }
    }

    // 核心防伪：只有方块附近存在树实体，才认作是树方块
    private static String findTreeIdByBlock(Block block) {
        if (!isTreeBlock(block)) return null;

        Location loc = block.getLocation().add(0.5, 0.5, 0.5);
        for (Entity entity : loc.getWorld().getNearbyEntities(loc, 4.0, 4.0, 4.0)) {
            if (entity.getPersistentDataContainer().has(ChristmasPlugin.TREE_ENTITY_KEY, PersistentDataType.STRING)) {
                return entity.getPersistentDataContainer().get(ChristmasPlugin.TREE_ENTITY_KEY, PersistentDataType.STRING);
            }
        }
        return null;
    }

    private static boolean isTreeBlock(Block block) {
        Material type = block.getType();
        return type == Material.SPRUCE_FENCE || type == Material.SPRUCE_LEAVES || type == Material.GRANITE_WALL;
    }

    private boolean canPlaceTree(Location base) {
        Block center = base.getBlock();

        // 底部必须是实体方块
        Block down = center.getRelative(BlockFace.DOWN);
        if (!down.getType().isSolid() || down.isLiquid()) {
            return false;
        }

        if (!isReplaceable(center) || !isReplaceable(center.getRelative(BlockFace.UP)) || !isReplaceable(center.getRelative(BlockFace.UP).getRelative(BlockFace.UP))) {
            return false;
        }

        for (int x = -1; x <= 1; x++) {
            for (int y = 0; y <= 3; y++) {
                for (int z = -1; z <= 1; z++) {
                    Block block = base.getBlock().getRelative(x, y, z);
                    if (!isReplaceable(block)) return false;
                }
            }
        }
        return true;
    }

    private boolean isReplaceable(Block block) {
        Material type = block.getType();
        return type.isAir() || type == Material.SHORT_GRASS || type == Material.TALL_GRASS
                || type == Material.SNOW || type == Material.VINE;
    }
}