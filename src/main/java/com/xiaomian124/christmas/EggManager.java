package com.xiaomian124.christmas;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class EggManager {

    public static final Set<UUID> editModePlayers = new HashSet<>();
    public static final List<EggData> eggs = new ArrayList<>();
    public static final Map<UUID, Set<UUID>> nearParticles = new HashMap<>();
    public static final Map<UUID, Set<String>> playerFoundEggs = new HashMap<>();
    public static final Map<UUID, Long> completionRecords = new HashMap<>();

    // ⭐ 新增：区块未加载时的延迟生成列表
    public static final Map<String, EggData> pendingEggs = new HashMap<>();

    public static final List<String> EGG_TEXTURES = List.of(
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTRiM2FlZDM0M2FmYjIyZDUzNmNhNjBjZjk1ZTU2Y2YzMzRjNjhiYzQxYjEzNjllYzliMDZmNGRkMDUwZTZjYiJ9fX0=",
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMmJjNjViNjU5ZWFmYTM3ZGY2YzRiMTFkZGU4OTA3M2RiNzFhNWY1YjIyNTEzODgyMDEzZTEwMWZlNDY2Mzk5In19fQ==",
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzBkYWMyNTAxYzllNzU2NzY3ZjY5NDMzMjNhZDU5NTViNWE5NzViYjA5YmUxMjM2NGVmODBlYTNmMWNhN2IwNiJ9fX0=",
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjYwNWM2NjM0N2YzMjdjNWVlZDI3NjcyZDdhMGUzNDdmNGUzNmMwMDYzNTNjOTFiNzg5MzViYTI4MTE2NTA0In19fQ==",
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODZmOTAxYmJkZThjZDY3NTIwZmEwYzdhZTQ2MWVlN2NhNjZjZTNjNGM0ODFjZDVjMTJmYjQzNzEyZWVhNmI2MyJ9fX0=",
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDMxZDkwMWNlZWIzOGQwZjljNjNhZTY2Y2Q1YTQ2ZTMzYTA5YzAzNDlkMzgzZjVhNWM3YzM3MjZlMGUwZTM3MSJ9fX0="
    );

    public static class EggData {
        public String eggId;
        public UUID entityId;
        public UUID standId;
        public Location location;

        public EggData(String eggId, UUID entityId, UUID standId, Location location) {
            this.eggId = eggId;
            this.entityId = entityId;
            this.standId = standId;
            this.location = location;
        }
    }

    public static void load(FileConfiguration config) {
        eggs.clear();
        playerFoundEggs.clear();
        completionRecords.clear();
        pendingEggs.clear();

        // 1. 扫描当前已加载的实体
        Map<String, UUID> loadedDisplays = new HashMap<>();
        Map<String, UUID> loadedStands = new HashMap<>();
        Map<String, Location> loadedLocs = new HashMap<>();

        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (entity.getPersistentDataContainer().has(ChristmasPlugin.EGG_KEY, PersistentDataType.BYTE)) {
                    String eggId = entity.getPersistentDataContainer().get(ChristmasPlugin.EGG_ID_KEY, PersistentDataType.STRING);
                    if (eggId != null) {
                        if (entity instanceof ItemDisplay) {
                            loadedDisplays.put(eggId, entity.getUniqueId());
                            loadedLocs.put(eggId, entity.getLocation());
                        } else if (entity instanceof ArmorStand) {
                            loadedStands.put(eggId, entity.getUniqueId());
                        }
                    }
                }
            }
        }

        // 2. 读取玩家数据
        if (config.contains("completionRecords")) {
            for (String uuidStr : config.getConfigurationSection("completionRecords").getKeys(false)) {
                completionRecords.put(UUID.fromString(uuidStr), config.getLong("completionRecords." + uuidStr));
            }
        }
        if (config.contains("playerProgress")) {
            for (String uuidStr : config.getConfigurationSection("playerProgress").getKeys(false)) {
                playerFoundEggs.put(UUID.fromString(uuidStr), new HashSet<>(config.getStringList("playerProgress." + uuidStr)));
            }
        }

        // 3. 处理彩蛋坐标（防重叠核心逻辑）
        if (config.contains("eggs")) {
            for (String eggId : config.getConfigurationSection("eggs").getKeys(false)) {
                String worldName = config.getString("eggs." + eggId + ".world");
                double x = config.getDouble("eggs." + eggId + ".x");
                double y = config.getDouble("eggs." + eggId + ".y");
                double z = config.getDouble("eggs." + eggId + ".z");
                World world = Bukkit.getWorld(worldName);

                if (world != null) {
                    Location loc = new Location(world, x, y, z);
                    if (loadedDisplays.containsKey(eggId)) {
                        // 原版已经成功加载了实体，直接认领，不再生成
                        UUID displayId = loadedDisplays.get(eggId);
                        UUID standId = loadedStands.getOrDefault(eggId, null);
                        if (standId == null) {
                            standId = spawnStandInternal(eggId, loc); // 补齐丢失的判定框
                        }
                        eggs.add(new EggData(eggId, displayId, standId, loc));
                    } else {
                        if (world.isChunkLoaded((int)x >> 4, (int)z >> 4)) {
                            // 区块已加载但没扫到，说明真的被删了，重新生成
                            spawnEggInternal(eggId, loc);
                        } else {
                            // ⭐ 区块未加载，存入 pending 列表，绝对不要在这里生成！
                            pendingEggs.put(eggId, new EggData(eggId, null, null, loc));
                        }
                    }
                }
            }
        }
    }

    public static void loadPendingEggs(Chunk chunk) {
        List<String> toRemove = new ArrayList<>();
        for (Map.Entry<String, EggData> entry : pendingEggs.entrySet()) {
            EggData data = entry.getValue();
            if (data.location.getChunk().equals(chunk)) {
                // 检查区块里是否原版已经加载了实体
                boolean found = false;
                for (Entity entity : chunk.getEntities()) {
                    if (entity.getPersistentDataContainer().has(ChristmasPlugin.EGG_KEY, PersistentDataType.BYTE)) {
                        String id = entity.getPersistentDataContainer().get(ChristmasPlugin.EGG_ID_KEY, PersistentDataType.STRING);
                        if (data.eggId.equals(id) && entity instanceof ItemDisplay) {
                            UUID standId = null;
                            for (Entity e2 : chunk.getEntities()) {
                                if (e2 instanceof ArmorStand && data.eggId.equals(e2.getPersistentDataContainer().get(ChristmasPlugin.EGG_ID_KEY, PersistentDataType.STRING))) {
                                    standId = e2.getUniqueId();
                                }
                            }
                            if (standId == null) standId = spawnStandInternal(data.eggId, entity.getLocation());
                            eggs.add(new EggData(data.eggId, entity.getUniqueId(), standId, entity.getLocation()));
                            found = true;
                            break;
                        }
                    }
                }

                if (!found) {
                    // 原版没保存或者被误删了，补生成
                    spawnEggInternal(data.eggId, data.location);
                }
                toRemove.add(entry.getKey());
            }
        }
        for (String id : toRemove) pendingEggs.remove(id);
    }

    public static void save(FileConfiguration config) {
        config.set("eggs", null);
        config.set("completionRecords", null);
        config.set("playerProgress", null);

        // 只保存加载完成的或待生成的
        List<EggData> allEggs = new ArrayList<>(eggs);
        allEggs.addAll(pendingEggs.values());

        for (EggData egg : allEggs) {
            String path = "eggs." + egg.eggId + ".";
            config.set(path + "world", egg.location.getWorld().getName());
            config.set(path + "x", egg.location.getX());
            config.set(path + "y", egg.location.getY());
            config.set(path + "z", egg.location.getZ());
        }

        for (Map.Entry<UUID, Long> entry : completionRecords.entrySet()) {
            config.set("completionRecords." + entry.getKey().toString(), entry.getValue());
        }
        for (Map.Entry<UUID, Set<String>> entry : playerFoundEggs.entrySet()) {
            config.set("playerProgress." + entry.getKey().toString(), new ArrayList<>(entry.getValue()));
        }
    }

    public static void spawnEgg(Player player, Location loc) {
        String eggId = UUID.randomUUID().toString();
        spawnEggInternal(eggId, loc);
        player.sendActionBar(Component.text("已摆放彩蛋 " + formatLoc(loc) + " ", NamedTextColor.YELLOW)
                .append(Component.text("[" + eggs.size() + "]", NamedTextColor.AQUA)));
    }

    private static void spawnEggInternal(String eggId, Location loc) {
        UUID displayId = spawnDisplayInternal(eggId, loc);
        UUID standId = spawnStandInternal(eggId, loc);
        eggs.add(new EggData(eggId, displayId, standId, loc));
    }

    private static UUID spawnDisplayInternal(String eggId, Location loc) {
        String texture = EGG_TEXTURES.get(ThreadLocalRandom.current().nextInt(EGG_TEXTURES.size()));
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        head.editMeta(SkullMeta.class, meta -> {
            com.destroystokyo.paper.profile.PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
            profile.setProperty(new com.destroystokyo.paper.profile.ProfileProperty("textures", texture));
            meta.setPlayerProfile(profile);
            meta.displayName(Component.text("圣诞神秘彩蛋").decoration(TextDecoration.ITALIC, false));
        });

        ItemDisplay display = loc.getWorld().spawn(loc, ItemDisplay.class, d -> {
            d.setItemStack(head);
            d.setBillboard(Display.Billboard.FIXED);
            d.setRotation(ThreadLocalRandom.current().nextFloat() * 360, 0);
            d.setDisplayWidth(0.8f);
            d.setDisplayHeight(0.8f);
            d.setTransformation(new Transformation(new Vector3f(0, 0, 0), new AxisAngle4f(), new Vector3f(0.6f, 0.6f, 0.6f), new AxisAngle4f()));
            d.getPersistentDataContainer().set(ChristmasPlugin.EGG_KEY, PersistentDataType.BYTE, (byte) 1);
            d.getPersistentDataContainer().set(ChristmasPlugin.EGG_ID_KEY, PersistentDataType.STRING, eggId);
        });
        return display.getUniqueId();
    }

    private static UUID spawnStandInternal(String eggId, Location loc) {
        ArmorStand stand = loc.getWorld().spawn(loc, ArmorStand.class, as -> {
            as.setInvisible(true);
            as.setGravity(false);
            as.setBasePlate(false);
            as.setSmall(true);
            as.setMarker(false);
            as.setSilent(true);
            as.setInvulnerable(true);
            as.getPersistentDataContainer().set(ChristmasPlugin.EGG_KEY, PersistentDataType.BYTE, (byte) 1);
            as.getPersistentDataContainer().set(ChristmasPlugin.EGG_ID_KEY, PersistentDataType.STRING, eggId);
        });
        return stand.getUniqueId();
    }

    public static void removeEgg(Player player, EggData egg) {
        Entity display = Bukkit.getEntity(egg.entityId);
        if (display != null) display.remove();
        Entity stand = Bukkit.getEntity(egg.standId);
        if (stand != null) stand.remove();
        eggs.remove(egg);
        pendingEggs.remove(egg.eggId);
        player.sendActionBar(Component.text("已移除彩蛋 " + formatLoc(egg.location) + " ", NamedTextColor.YELLOW)
                .append(Component.text("[" + eggs.size() + "]", NamedTextColor.AQUA)));
    }

    public static void resetAll() {
        for (EggData egg : eggs) {
            Entity display = Bukkit.getEntity(egg.entityId);
            if (display != null) display.remove();
            Entity stand = Bukkit.getEntity(egg.standId);
            if (stand != null) stand.remove();
        }
        eggs.clear();
        pendingEggs.clear();
        nearParticles.clear();
        completionRecords.clear();
        playerFoundEggs.clear();
    }

    public static void claimEgg(Player player, EggData egg) {
        Set<String> found = playerFoundEggs.computeIfAbsent(player.getUniqueId(), k -> new HashSet<>());
        if (found.contains(egg.eggId)) {
            player.sendActionBar(Component.text("你已经找到过这个彩蛋！", NamedTextColor.RED));
            player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
            return;
        }

        if (player.getInventory().firstEmpty() == -1) {
            player.sendActionBar(Component.text("你的物品栏已满，请尝试清理再获取此彩蛋！", NamedTextColor.RED));
            return;
        }

        found.add(egg.eggId);
        player.getPersistentDataContainer().set(new NamespacedKey(ChristmasPlugin.getInstance(), "found_egg_" + egg.eggId), PersistentDataType.BYTE, (byte) 1);
        player.playSound(player.getLocation(), Sound.ENTITY_DONKEY_CHEST, 1f, 1f);

        ThreadLocalRandom r = ThreadLocalRandom.current();
        int type = r.nextInt(4);
        ItemStack reward;
        if (type == 0) reward = new ItemStack(Material.DIAMOND, r.nextInt(2, 6));
        else if (type == 1) reward = new ItemStack(Material.NETHERITE_INGOT, r.nextInt(1, 3));
        else if (type == 2) reward = new ItemStack(Material.GOLD_INGOT, r.nextInt(4, 8));
        else reward = new ItemStack(Material.IRON_INGOT, r.nextInt(6, 10));

        player.getInventory().addItem(reward);

        long myFoundCount = found.size();
        player.sendActionBar(Component.text("你找到了一个彩蛋！ ", NamedTextColor.DARK_GREEN)
                .append(Component.text("(" + myFoundCount + "/" + eggs.size() + ")", NamedTextColor.GRAY)));

        if (myFoundCount == eggs.size() && !completionRecords.containsKey(player.getUniqueId())) {
            completionRecords.put(player.getUniqueId(), System.currentTimeMillis());
            int rank = completionRecords.size();
            ChristmasPlugin.sendBoxedMessage(player, Component.text("恭喜你找到了所有的圣诞神秘彩蛋！", NamedTextColor.GOLD)
                    .append(Component.newline()).append(Component.newline())
                    .append(Component.text("你是服务器里第 " + rank + " 位找齐彩蛋的玩家", NamedTextColor.GRAY)));
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
            Location loc = player.getLocation();
            for (int i = 0; i < 5; i++) {
                Firework fw = loc.getWorld().spawn(loc, Firework.class);
                FireworkMeta meta = fw.getFireworkMeta();
                meta.addEffect(FireworkEffect.builder().with(FireworkEffect.Type.BALL_LARGE).withColor(Color.RED, Color.YELLOW, Color.BLUE, Color.GREEN, Color.PURPLE).trail(true).flicker(true).build());
                meta.setPower(1);
                fw.setFireworkMeta(meta);
            }
        }
    }

    public static EggData getEggById(String eggId) {
        for (EggData e : eggs) if (e.eggId.equals(eggId)) return e;
        return null;
    }

    private static String formatLoc(Location loc) {
        return "(" + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ() + ")";
    }
}