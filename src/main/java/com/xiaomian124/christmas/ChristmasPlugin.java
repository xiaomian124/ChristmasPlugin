package com.xiaomian124.christmas;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class ChristmasPlugin extends JavaPlugin implements Listener {

    private static ChristmasPlugin instance;
    public static ChristmasPlugin getInstance() { return instance; }

    // ==================== PDC Keys ====================
    public static NamespacedKey GIFT_KEY;
    public static NamespacedKey EQUIP_KEY;
    public static NamespacedKey TREE_ITEM_KEY;
    public static NamespacedKey TREE_ENTITY_KEY;
    public static NamespacedKey TREE_ROOT_KEY;
    public static NamespacedKey SOUVENIR_KEY;
    public static NamespacedKey EGG_KEY;
    public static NamespacedKey EGG_LINK_KEY;
    public static NamespacedKey EGG_ID_KEY;
    public static NamespacedKey GREETING_KEY;
    public static NamespacedKey SOUVENIR_DAMAGE_KEY;
    public static NamespacedKey SOUVENIR_LUCK_KEY;

    // 数据文件
    private File dataFile;
    private FileConfiguration dataConfig;

    // 内存状态
    private final Set<UUID> snowingPlayers = new HashSet<>();
    private boolean limitEnabled = true;

    // 时间系统
    private long startTime = 0;
    private long endTime = 0;
    private boolean wasActive = false;

    public boolean isLimitEnabled() { return limitEnabled; }
    public void setLimitEnabled(boolean limitEnabled) { this.limitEnabled = limitEnabled; }

    public boolean isEventActive() {
        long now = System.currentTimeMillis();
        return now >= startTime && now <= endTime;
    }

    @Override
    public void onEnable() {
        instance = this;

        // 1. 加载配置和 Key
        saveDefaultConfig();
        loadConfig();

        GIFT_KEY = new NamespacedKey(this, "gift");
        EQUIP_KEY = new NamespacedKey(this, "equip");
        TREE_ITEM_KEY = new NamespacedKey(this, "tree_item");
        TREE_ENTITY_KEY = new NamespacedKey(this, "tree_entity");
        TREE_ROOT_KEY = new NamespacedKey(this, "tree_root");
        SOUVENIR_KEY = new NamespacedKey(this, "souvenir");
        EGG_KEY = new NamespacedKey(this, "egg");
        EGG_LINK_KEY = new NamespacedKey(this, "egg_link");
        EGG_ID_KEY = new NamespacedKey(this, "egg_id");
        GREETING_KEY = new NamespacedKey(this, "greeting");
        SOUVENIR_DAMAGE_KEY = new NamespacedKey(this, "souvenir_damage");
        SOUVENIR_LUCK_KEY = new NamespacedKey(this, "souvenir_luck");

        // 2. 注册指令和事件
        if (getCommand("christmas") != null) {
            getCommand("christmas").setExecutor(new ChristmasCommand(this));
        }

        getServer().getPluginManager().registerEvents(this, this); // 进服监听
        getServer().getPluginManager().registerEvents(new SleepListener(), this);
        getServer().getPluginManager().registerEvents(new GiftOpenListener(this), this);
        getServer().getPluginManager().registerEvents(new EquipmentListener(), this);
        getServer().getPluginManager().registerEvents(new TreeListener(), this);
        getServer().getPluginManager().registerEvents(new SouvenirListener(), this);
        getServer().getPluginManager().registerEvents(new ArrangeListener(), this);

        // 3. 加载数据文件
        dataFile = new File(getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            try { dataFile.createNewFile(); } catch (IOException e) { e.printStackTrace(); }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        EggManager.load(dataConfig);

        // 4. 启动定时任务
        startSnowTask();
        startBuffTask();
        startTreeCheckTask();
        startEggParticleTask();
        startTimeTask();

        getLogger().info("圣诞节插件已启用");
    }

    public void loadConfig() {
        reloadConfig();
        FileConfiguration config = getConfig();
        String range = config.getString("event-time-range", "2026.12.24.00:00-2026.12.25.23:59");
        try {
            String[] parts = range.split("-");
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd.HH:mm");
            startTime = sdf.parse(parts[0]).getTime();
            endTime = sdf.parse(parts[1]).getTime();
            wasActive = isEventActive();
        } catch (Exception e) {
            getLogger().warning("时间格式配置错误，请检查 config.yml，格式示例: 2026.12.24.00:00-2026.12.25.23:59");
        }
    }

    @Override
    public void onDisable() {
        Bukkit.getScheduler().cancelTasks(this);
        // 保存数据（不删除实体）
        if (dataConfig != null && dataFile != null) {
            EggManager.save(dataConfig);
            try { dataConfig.save(dataFile); } catch (IOException e) { e.printStackTrace(); }
        }
        getLogger().info("圣诞节插件已禁用");
    }

    // ==================== 时间与欢迎系统 ====================

    private void sendEventGreeting(Player p) {
        List<String> msgList = getConfig().getStringList("greeting.message");
        Component message = Component.empty();
        for (int i = 0; i < msgList.size(); i++) {
            message = message.append(LegacyComponentSerializer.legacyAmpersand().deserialize(msgList.get(i)));
            if (i < msgList.size() - 1) message = message.append(Component.newline());
        }

        String title = getConfig().getString("greeting.title", "&2圣诞节快乐");
        String subtitle = getConfig().getString("greeting.subtitle", "&eMerry Christmas");

        p.showTitle(Title.title(
                LegacyComponentSerializer.legacyAmpersand().deserialize(title),
                LegacyComponentSerializer.legacyAmpersand().deserialize(subtitle),
                Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(3), Duration.ofMillis(500))
        ));
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
        sendBoxedMessage(p, message);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player p = event.getPlayer();
        if (isEventActive() && !p.getPersistentDataContainer().has(GREETING_KEY, PersistentDataType.BYTE)) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (p.isOnline()) {
                    sendEventGreeting(p);
                    p.getPersistentDataContainer().set(GREETING_KEY, PersistentDataType.BYTE, (byte)1);
                }
            }, 100L);
        }
    }

    @EventHandler
    public void onChunkLoad(org.bukkit.event.world.ChunkLoadEvent event) {
        EggManager.loadPendingEggs(event.getChunk());
    }

    private void startTimeTask() {
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            long now = System.currentTimeMillis();
            long diffStart = startTime - now;
            long diffEnd = endTime - now;

            if (diffStart > 0 && diffStart <= 10000) {
                int seconds = (int) Math.ceil(diffStart / 1000.0);
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.sendActionBar(Component.text("圣诞节还有 ", NamedTextColor.DARK_GREEN)
                            .append(Component.text(seconds, NamedTextColor.GOLD))
                            .append(Component.text(" 秒开始", NamedTextColor.DARK_GREEN)));
                }
            } else if (diffEnd > 0 && diffEnd <= 10000) {
                int seconds = (int) Math.ceil(diffEnd / 1000.0);
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.sendActionBar(Component.text("圣诞节还有 ", NamedTextColor.DARK_GREEN)
                            .append(Component.text(seconds, NamedTextColor.GOLD))
                            .append(Component.text(" 秒结束", NamedTextColor.DARK_GREEN)));
                }
            }

            boolean isActiveNow = isEventActive();
            if (isActiveNow && !wasActive) {
                wasActive = true;
                for (Player p : Bukkit.getOnlinePlayers()) {
                    sendEventGreeting(p);
                }
            } else if (!isActiveNow && wasActive) {
                wasActive = false;
                for (Player p : Bukkit.getOnlinePlayers()) {
                    sendBoxedMessage(p, LegacyComponentSerializer.legacyAmpersand().deserialize("&e圣诞节已结束，期待下一次圣诞节\n\n&7插件部分功能已禁用"));
                    p.playSound(p.getLocation(), Sound.ENTITY_WOLF_WHINE, 1f, 1f);
                }
            }
        }, 0L, 20L);
    }

    // ==================== 静态 UI 工具 ====================

    public static Component centerComponentWithEvents(Component content) {
        String plain = PlainTextComponentSerializer.plainText().serialize(content);
        String firstLine = plain.split("\n")[0];
        int width = 0;
        for (char c : firstLine.toCharArray()) {
            if (c >= 0x4E00 && c <= 0x9FFF) width += 2;
            else width += 1;
        }
        int pad = Math.max(0, (24 - width) / 2);
        if (pad > 0) {
            return Component.text(" ".repeat(pad)).append(content);
        }
        return content;
    }

    public static void sendBoxedMessage(Player player, Component content) {
        Component message = Component.text("\n\n\n\n\n\n\n\n\n\n")
                .append(Component.text("==== ", NamedTextColor.DARK_GREEN, TextDecoration.BOLD))
                .append(Component.text("★ Christmas ★", NamedTextColor.GOLD))
                .append(Component.text(" ====", NamedTextColor.DARK_GREEN, TextDecoration.BOLD))
                .append(Component.newline()).append(Component.newline())
                .append(centerComponentWithEvents(content))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("====================", NamedTextColor.DARK_GREEN, TextDecoration.BOLD));
        player.sendMessage(message);
    }

    // ==================== 雪花与 Buff 任务 ====================

    public boolean toggleSnow(UUID uuid) {
        if (snowingPlayers.contains(uuid)) {
            snowingPlayers.remove(uuid);
            return false;
        } else {
            snowingPlayers.add(uuid);
            return true;
        }
    }

    public boolean isSnowing(UUID uuid) {
        return snowingPlayers.contains(uuid);
    }

    private void startSnowTask() {
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (UUID uuid : snowingPlayers) {
                Player p = Bukkit.getPlayer(uuid);
                if (p != null && p.isOnline()) {
                    p.getWorld().spawnParticle(Particle.SNOWFLAKE, p.getLocation().add(0, 5, 0), 15, 3.5, 2, 3.5, 0.01, null, true);
                }
            }
        }, 0L, 2L);
    }

    private void startBuffTask() {
        PotionEffectType strength = Registry.POTION_EFFECT_TYPE.get(NamespacedKey.minecraft("strength"));
        PotionEffectType speed = Registry.POTION_EFFECT_TYPE.get(NamespacedKey.minecraft("speed"));
        PotionEffectType resistance = Registry.POTION_EFFECT_TYPE.get(NamespacedKey.minecraft("resistance"));
        PotionEffectType regeneration = Registry.POTION_EFFECT_TYPE.get(NamespacedKey.minecraft("regeneration"));
        if (strength == null || speed == null || resistance == null || regeneration == null) return;

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (EquipmentListener.hasEquip(p, EquipmentSlot.FEET, "christmas_boots")) {
                    p.addPotionEffect(new PotionEffect(strength, 40, 1, true, false, true));
                    p.addPotionEffect(new PotionEffect(speed, 40, 1, true, false, true));
                    p.addPotionEffect(new PotionEffect(resistance, 40, 0, true, false, true));
                }
                ItemStack helmet = p.getInventory().getHelmet();
                if (helmet != null && helmet.hasItemMeta() && helmet.getItemMeta().getPersistentDataContainer().has(SOUVENIR_KEY, PersistentDataType.BYTE)) {
                    p.addPotionEffect(new PotionEffect(strength, 40, 1, true, false, true));
                    p.addPotionEffect(new PotionEffect(regeneration, 40, 1, true, false, true));
                    p.addPotionEffect(new PotionEffect(speed, 40, 0, true, false, true));
                }
            }
        }, 0L, 20L);
    }

    // ==================== 圣诞树与彩蛋粒子任务 ====================

    private void startTreeCheckTask() {
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (World world : Bukkit.getWorlds()) {
                for (Entity entity : world.getEntities()) {
                    if (entity.getPersistentDataContainer().has(TREE_ROOT_KEY, PersistentDataType.STRING)) {
                        Location rootLoc = entity.getLocation();
                        Block centerFence = rootLoc.getBlock();
                        for (int y = 2; y >= -3; y--) {
                            Block check = centerFence.getRelative(0, y, 0);
                            if (check.getType() == Material.SPRUCE_FENCE) {
                                centerFence = check;
                                break;
                            }
                        }
                        if (centerFence.getType() != Material.SPRUCE_FENCE) continue;
                        Block leaves = centerFence.getRelative(BlockFace.UP);
                        Block wall = leaves.getRelative(BlockFace.UP);
                        Block[] treeBlocks = { centerFence, leaves, wall };
                        boolean destroy = false, burnt = false;
                        BlockFace[] faces = {BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST};

                        for (Block tb : treeBlocks) {
                            for (BlockFace face : faces) {
                                Material type = tb.getRelative(face).getType();
                                if (type == Material.WATER) destroy = true;
                                else if (type == Material.FIRE || type == Material.SOUL_FIRE || type == Material.LAVA) {
                                    destroy = true; burnt = true;
                                }
                            }
                        }
                        if (destroy) {
                            String treeId = entity.getPersistentDataContainer().get(TREE_ROOT_KEY, PersistentDataType.STRING);
                            TreeListener.destroyTree(treeId, centerFence.getLocation(), !burnt, burnt);
                        }
                    }
                }
            }
        }, 0L, 10L);
    }

    private void startEggParticleTask() {
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (EggManager.EggData egg : EggManager.eggs) {
                Entity entity = Bukkit.getEntity(egg.entityId);
                if (entity == null) continue;
                Location loc = entity.getLocation();

                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (p.getWorld() != loc.getWorld()) continue;
                    double distSq = p.getLocation().distanceSquared(loc);

                    if (distSq > 16 * 16) {
                        Set<UUID> near = EggManager.nearParticles.get(p.getUniqueId());
                        if (near != null) near.remove(egg.entityId);
                        continue;
                    }

                    if (EggManager.editModePlayers.contains(p.getUniqueId())) {
                        // ⭐ 修复后的红框，带穿墙显示 true
                        Location boxLoc = loc.clone().add(0, 0.25, 0);
                        double s = 0.25;
                        Particle.DustOptions red = new Particle.DustOptions(Color.RED, 1.0f);

                        for (double x = -s; x <= s; x += 0.15) {
                            p.spawnParticle(Particle.DUST, boxLoc.clone().add(x, -s, -s), 1, 0, 0, 0, 0, red, true);
                            p.spawnParticle(Particle.DUST, boxLoc.clone().add(x, -s, s), 1, 0, 0, 0, 0, red, true);
                            p.spawnParticle(Particle.DUST, boxLoc.clone().add(x, s, -s), 1, 0, 0, 0, 0, red, true);
                            p.spawnParticle(Particle.DUST, boxLoc.clone().add(x, s, s), 1, 0, 0, 0, 0, red, true);
                        }
                        for (double z = -s; z <= s; z += 0.15) {
                            p.spawnParticle(Particle.DUST, boxLoc.clone().add(-s, -s, z), 1, 0, 0, 0, 0, red, true);
                            p.spawnParticle(Particle.DUST, boxLoc.clone().add(s, -s, z), 1, 0, 0, 0, 0, red, true);
                            p.spawnParticle(Particle.DUST, boxLoc.clone().add(-s, s, z), 1, 0, 0, 0, 0, red, true);
                            p.spawnParticle(Particle.DUST, boxLoc.clone().add(s, s, z), 1, 0, 0, 0, 0, red, true);
                        }
                        for (double y = -s; y <= s; y += 0.15) {
                            p.spawnParticle(Particle.DUST, boxLoc.clone().add(-s, y, -s), 1, 0, 0, 0, 0, red, true);
                            p.spawnParticle(Particle.DUST, boxLoc.clone().add(s, y, -s), 1, 0, 0, 0, 0, red, true);
                            p.spawnParticle(Particle.DUST, boxLoc.clone().add(-s, y, s), 1, 0, 0, 0, 0, red, true);
                            p.spawnParticle(Particle.DUST, boxLoc.clone().add(s, y, s), 1, 0, 0, 0, 0, red, true);
                        }
                    } else if (!EggManager.playerFoundEggs.getOrDefault(p.getUniqueId(), new HashSet<>()).contains(egg.eggId)) {
                        if (Math.random() < 0.2) {
                            p.spawnParticle(Particle.DRAGON_BREATH, loc.clone().add(0, 0.5, 0), 2, 0.1, 0.1, 0.1, 0.01, 0.0f);
                        }
                    }
                }
            }
        }, 0L, 10L);
    }
}