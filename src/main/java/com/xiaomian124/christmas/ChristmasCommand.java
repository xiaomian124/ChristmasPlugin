package com.xiaomian124.christmas;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

public class ChristmasCommand implements CommandExecutor, TabCompleter {

    private final ChristmasPlugin plugin;

    public ChristmasCommand(ChristmasPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) return true;

        if (args.length == 0) {
            sendMainMenu(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("snow")) {
            if (!plugin.isEventActive()) {
                ChristmasPlugin.sendBoxedMessage(player, Component.text("圣诞节活动尚未开始或已结束，无法使用此功能！", NamedTextColor.RED));
                return true;
            }

            boolean isSnowing = plugin.toggleSnow(player.getUniqueId());
            player.playSound(player.getLocation(), Sound.BLOCK_DISPENSER_DISPENSE, 1f, 1f);

            if (isSnowing) {
                ChristmasPlugin.sendBoxedMessage(player, Component.text("已启用下雪天气场景", NamedTextColor.GREEN));
            } else {
                ChristmasPlugin.sendBoxedMessage(player, Component.text("已禁用下雪天气场景", NamedTextColor.RED));
            }

            // 只有带 ui 参数的才返回主菜单
            if (args.length > 1 && args[1].equals("ui")) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> sendMainMenu(player), 60L);
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("resourcepack")) {
            if (!plugin.isEventActive()) {
                ChristmasPlugin.sendBoxedMessage(player, Component.text("圣诞节活动尚未开始或已结束，无法使用此功能！", NamedTextColor.RED));
                return true;
            }

            player.playSound(player.getLocation(), Sound.BLOCK_DISPENSER_DISPENSE, 1f, 1f);
            if (args.length > 1 && args[1].equalsIgnoreCase("accept")) {
                // 资源包链接
                String url = "https://github.com/xiaomian124/ChristmasPlugin/releases/download/1.0/Christmas.v1.1.zip";

                java.util.UUID packUUID = java.util.UUID.nameUUIDFromBytes("ChristmasPack".getBytes());
                String hash = "";
                Component prompt = Component.text("下载圣诞节主题资源包获得最佳体验！");

                // false 表示非强制，玩家可以点击取消
                player.setResourcePack(packUUID, url, hash, prompt, false);
                return true;
            }

            sendResourcePackMenu(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("rank")) {
            // 翻页音效
            player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1f, 1f);

            int page = 1;
            if (args.length > 1) {
                try { page = Integer.parseInt(args[1]); } catch (NumberFormatException ignored) {}
            }
            sendRankMenu(player, page);
            return true;
        }

        if (args[0].equalsIgnoreCase("admin")) {
            if (!player.hasPermission("christmas.admin")) {
                player.sendMessage(Component.text("你没有权限使用此指令！", NamedTextColor.RED));
                return true;
            }

            if (args.length == 1) {
                sendAdminMenu(player);
                return true;
            }

            if (args[1].equalsIgnoreCase("limit")) {
                plugin.setLimitEnabled(!plugin.isLimitEnabled());
                player.playSound(player.getLocation(), Sound.BLOCK_DISPENSER_DISPENSE, 1f, 1f);
                ChristmasPlugin.sendBoxedMessage(player, Component.text(
                        plugin.isLimitEnabled() ? "已启用奖励限制" : "已禁用奖励限制",
                        plugin.isLimitEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED));
                if (args.length > 2 && args[2].equals("ui")) {
                    Bukkit.getScheduler().runTaskLater(plugin, () -> sendAdminMenu(player), 60L);
                }
                return true;
            }

            if (args[1].equalsIgnoreCase("resetlimit")) {
                if (args.length < 3) {
                    sendError(player, "请输入有效的目标值", "/christmas admin resetlimit ");
                    return true;
                }
                String target = args[2];
                if (target.equalsIgnoreCase("@a")) {
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        p.getPersistentDataContainer().remove(new NamespacedKey(plugin, "got_christmas_helmet"));
                        p.getPersistentDataContainer().remove(new NamespacedKey(plugin, "got_christmas_chestplate"));
                        p.getPersistentDataContainer().remove(new NamespacedKey(plugin, "got_christmas_leggings"));
                        p.getPersistentDataContainer().remove(new NamespacedKey(plugin, "got_christmas_boots"));
                        p.getPersistentDataContainer().remove(new NamespacedKey(plugin, "got_tree"));
                    }
                    player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
                    ChristmasPlugin.sendBoxedMessage(player, Component.text("处理完成\n\n已重置全部玩家的圣诞礼物限制", NamedTextColor.GREEN));
                } else {
                    Player p = Bukkit.getPlayer(target);
                    if (p != null) {
                        p.getPersistentDataContainer().remove(new NamespacedKey(plugin, "got_christmas_helmet"));
                        p.getPersistentDataContainer().remove(new NamespacedKey(plugin, "got_christmas_chestplate"));
                        p.getPersistentDataContainer().remove(new NamespacedKey(plugin, "got_christmas_leggings"));
                        p.getPersistentDataContainer().remove(new NamespacedKey(plugin, "got_christmas_boots"));
                        p.getPersistentDataContainer().remove(new NamespacedKey(plugin, "got_tree"));
                        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
                        ChristmasPlugin.sendBoxedMessage(player, Component.text("处理完成\n\n已重置" + p.getName() + "的圣诞礼物限制", NamedTextColor.GREEN));
                    } else {
                        sendError(player, "请输入有效的目标值", "/christmas admin resetlimit ");
                    }
                }
                return true;
            }

            if (args[1].equalsIgnoreCase("give")) {
                if (args.length < 5) {
                    // ⭐ 直接提示请输入，把用法留在悬浮里
                    sendError(player, "请输入有效的物品、玩家及数量", "/christmas admin give ");
                    return true;
                }
                String itemKey = args[2].toUpperCase();
                String target = args[3];
                int amount;
                try { amount = Integer.parseInt(args[4]); } catch (Exception e) { amount = 1; }

                ItemStack giveItem;
                switch (itemKey) {
                    case "GIFT": giveItem = ItemFactory.createGift(); break;
                    case "HELMET": giveItem = ItemFactory.createChristmasHelmet(); break;
                    case "CHESTPLATE": giveItem = ItemFactory.createChristmasChestplate(); break;
                    case "LEGGINGS": giveItem = ItemFactory.createChristmasLeggings(); break;
                    case "BOOTS": giveItem = ItemFactory.createChristmasBoots(); break;
                    case "COOKIE": giveItem = ItemFactory.createChristmasCookie(); break;
                    case "TURKEY": giveItem = ItemFactory.createChristmasTurkey(); break;
                    case "HAM": giveItem = ItemFactory.createChristmasHam(); break;
                    case "SALMON": giveItem = ItemFactory.createChristmasSalmon(); break;
                    case "PUDDING": giveItem = ItemFactory.createChristmasPudding(); break;
                    case "WINE": giveItem = ItemFactory.createChristmasWine(); break;
                    case "COCOA": giveItem = ItemFactory.createChristmasCocoa(); break;
                    case "TREE": giveItem = ItemFactory.createChristmasTreeItem(); break;
                    case "SOUVENIR": giveItem = ItemFactory.createSouvenir(); break;
                    default:
                        sendError(player, "未知的物品类型", "/christmas admin give ");
                        return true;
                }
                giveItem.setAmount(amount);

                if (target.equalsIgnoreCase("@a")) {
                    for (Player p : Bukkit.getOnlinePlayers()) p.getInventory().addItem(giveItem);
                    player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
                    ChristmasPlugin.sendBoxedMessage(player, Component.text("处理完成\n\n已给予全部玩家物品 ").append(giveItem.getItemMeta().displayName()));
                } else {
                    Player p = Bukkit.getPlayer(target);
                    if (p != null) {
                        p.getInventory().addItem(giveItem);
                        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
                        ChristmasPlugin.sendBoxedMessage(player, Component.text("处理完成\n\n已给予" + p.getName() + "物品 ").append(giveItem.getItemMeta().displayName()));
                    } else {
                        sendError(player, "找不到该玩家", "/christmas admin give ");
                    }
                }
                return true;
            }

            if (args[1].equalsIgnoreCase("kill")) {
                if (args.length < 3) {
                    sendError(player, "请输入有效的范围值", "/christmas admin kill ");
                    return true;
                }
                try {
                    int range = Integer.parseInt(args[2]);
                    int treeCount = 0;
                    int eggCount = 0;

                    // 1. 清理范围内的圣诞树
                    for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), range, range, range)) {
                        if (entity.getPersistentDataContainer().has(ChristmasPlugin.TREE_ROOT_KEY, PersistentDataType.STRING)) {
                            TreeListener.destroyTree(entity.getPersistentDataContainer().get(ChristmasPlugin.TREE_ROOT_KEY, PersistentDataType.STRING), entity.getLocation(), false, false);
                            treeCount++;
                        }
                    }

                    // 2. 清理范围内的彩蛋（包括已生成的）
                    java.util.Iterator<EggManager.EggData> eggIter = EggManager.eggs.iterator();
                    while (eggIter.hasNext()) {
                        EggManager.EggData egg = eggIter.next();
                        if (egg.location.getWorld().equals(player.getWorld()) && egg.location.distanceSquared(player.getLocation()) <= range * range) {
                            Entity display = Bukkit.getEntity(egg.entityId);
                            if (display != null) display.remove();
                            Entity stand = Bukkit.getEntity(egg.standId);
                            if (stand != null) stand.remove();
                            eggIter.remove();
                            eggCount++;
                        }
                    }

                    // 3. 清理范围内的彩蛋（包括未加载区块里的缓存）
                    java.util.Iterator<java.util.Map.Entry<String, EggManager.EggData>> pendingIter = EggManager.pendingEggs.entrySet().iterator();
                    while (pendingIter.hasNext()) {
                        EggManager.EggData egg = pendingIter.next().getValue();
                        if (egg.location.getWorld().equals(player.getWorld()) && egg.location.distanceSquared(player.getLocation()) <= range * range) {
                            pendingIter.remove();
                            eggCount++;
                        }
                    }

                    player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
                    String resultMsg = "已清理" + range + "格范围内残留的 " + treeCount + " 棵圣诞树 和 " + eggCount + " 个彩蛋";
                    ChristmasPlugin.sendBoxedMessage(player, Component.text("处理完成", NamedTextColor.GREEN)
                            .append(Component.newline()).append(Component.newline())
                            .append(Component.text(resultMsg, NamedTextColor.GREEN)));
                } catch (NumberFormatException e) {
                    sendError(player, "请输入有效的范围值", "/christmas admin kill ");
                }
                return true;
            }

            if (args[1].equalsIgnoreCase("reload")) {
                plugin.loadConfig(); // ⭐ 重新读取时间配置
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
                ChristmasPlugin.sendBoxedMessage(player, Component.text("已重载插件及配置文件", NamedTextColor.YELLOW));
                return true;
            }

            if (args[1].equalsIgnoreCase("souvenir")) {
                if (args.length < 3) {
                    sendError(player, "请输入有效的目标值", "/christmas admin souvenir ");
                    return true;
                }
                String target = args[2];
                if (target.equalsIgnoreCase("@a")) {
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        p.getInventory().addItem(ItemFactory.createSouvenir());
                    }
                    player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
                    ChristmasPlugin.sendBoxedMessage(player, Component.text("处理完成\n\n已给予全部玩家圣诞节纪念品", NamedTextColor.GREEN));
                } else {
                    Player targetPlayer = Bukkit.getPlayer(target);
                    if (targetPlayer != null) {
                        targetPlayer.getInventory().addItem(ItemFactory.createSouvenir());
                        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
                        ChristmasPlugin.sendBoxedMessage(player, Component.text("处理完成\n\n已给予" + targetPlayer.getName() + "圣诞节纪念品", NamedTextColor.GREEN));
                    } else {
                        sendError(player, "请输入有效的目标值", "/christmas admin souvenir ");
                    }
                }
                return true;
            }

            // ⭐ 修复路由：显示 arrange 菜单
            if (args[1].equalsIgnoreCase("arrange")) {
                if (args.length == 2) {
                    sendArrangeMenu(player); // 修复：不再显示 admin 界面
                    return true;
                }
                if (args[2].equalsIgnoreCase("mode")) {
                    boolean isEnable;
                    if (EggManager.editModePlayers.contains(player.getUniqueId())) {
                        EggManager.editModePlayers.remove(player.getUniqueId());
                        isEnable = false;
                    } else {
                        EggManager.editModePlayers.add(player.getUniqueId());
                        isEnable = true;
                    }
                    player.playSound(player.getLocation(), Sound.BLOCK_DISPENSER_DISPENSE, 1f, 1f);
                    ChristmasPlugin.sendBoxedMessage(player, Component.text(isEnable ? "已启用摆放编辑模式" : "已禁用摆放编辑模式", isEnable ? NamedTextColor.GREEN : NamedTextColor.RED));
                    if (args.length > 3 && args[3].equals("ui")) {
                        Bukkit.getScheduler().runTaskLater(plugin, () -> sendArrangeMenu(player), 60L);
                    }
                    return true;
                }
                if (args[2].equalsIgnoreCase("done")) {
                    EggManager.editModePlayers.remove(player.getUniqueId());
                    EggManager.nearParticles.clear(); // ⭐ 修复粒子：重置缓存
                    player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
                    ChristmasPlugin.sendBoxedMessage(player, Component.text("已应用并保存所有摆放！", NamedTextColor.GREEN));
                    return true;
                }
                if (args[2].equalsIgnoreCase("reset")) {
                    EggManager.resetAll();
                    player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
                    ChristmasPlugin.sendBoxedMessage(player, Component.text("已重置所有摆放！", NamedTextColor.GREEN));
                    return true;
                }
            }
        }
        return true;
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return Arrays.asList("snow", "resourcepack", "admin", "rank").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("admin")) {
            // ⭐ 补全添加了 limit, resetlimit, give
            return Arrays.asList("kill", "reload", "souvenir", "arrange", "limit", "resetlimit", "give").stream()
                    .filter(s -> s.startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("admin")) {
            if (args[1].equalsIgnoreCase("kill")) {
                return List.of("10", "50", "100");
            }
            if (args[1].equalsIgnoreCase("souvenir") || args[1].equalsIgnoreCase("resetlimit")) {
                List<String> targets = new ArrayList<>(Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList()));
                targets.add("@a");
                return targets.stream().filter(s -> s.toLowerCase().startsWith(args[2].toLowerCase())).collect(Collectors.toList());
            }
            if (args[1].equalsIgnoreCase("give")) {
                return Arrays.asList("GIFT", "HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS", "TREE", "SOUVENIR", "COOKIE", "TURKEY", "HAM", "SALMON", "PUDDING", "WINE", "COCOA").stream()
                        .filter(s -> s.toLowerCase().startsWith(args[2].toLowerCase()))
                        .collect(Collectors.toList());
            }
        }

        if (args.length == 4 && args[0].equalsIgnoreCase("admin") && args[1].equalsIgnoreCase("give")) {
            List<String> targets = new ArrayList<>(Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList()));
            targets.add("@a");
            return targets.stream().filter(s -> s.toLowerCase().startsWith(args[3].toLowerCase())).collect(Collectors.toList());
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("admin") && args[1].equalsIgnoreCase("arrange")) {
            return Arrays.asList("mode", "done", "reset").stream()
                    .filter(s -> s.startsWith(args[2].toLowerCase()))
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    // ==================== UI 组件 ====================

    private void sendError(Player player, String errorMsg, String suggestCmd) {
        Component content = Component.text("处理失败", NamedTextColor.RED)
                .append(Component.newline()).append(Component.newline())
                .append(Component.text(errorMsg + " ", NamedTextColor.RED))
                .append(Component.text("键入", NamedTextColor.DARK_GRAY)
                        .decoration(TextDecoration.UNDERLINED, true)
                        .clickEvent(ClickEvent.suggestCommand(suggestCmd))
                        .hoverEvent(HoverEvent.showText(Component.text("键入聊天栏输入框\n用法：" + suggestCmd + "{参数}")))); // 悬浮这里显示用法

        ChristmasPlugin.sendBoxedMessage(player, content);
    }

    private void sendMainMenu(Player player) {
        boolean isSnowing = plugin.isSnowing(player.getUniqueId());
        String snowIcon = isSnowing ? "🔳" : "🔲";
        String snowHover = isSnowing ? "点击禁用" : "点击启用";

        Component menu = Component.text("\n\n\n\n\n\n\n\n\n\n")
                .append(Component.text("==== ", NamedTextColor.DARK_GREEN, TextDecoration.BOLD))
                .append(Component.text("★ Christmas ★", NamedTextColor.GOLD))
                .append(Component.text(" ====", NamedTextColor.DARK_GREEN, TextDecoration.BOLD))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("  " + snowIcon + " ", NamedTextColor.GREEN)
                        .clickEvent(ClickEvent.runCommand("/christmas snow ui"))
                        .hoverEvent(HoverEvent.showText(Component.text(snowHover))))
                .append(Component.text("切换下雪天气场景", NamedTextColor.GRAY))
                .append(Component.newline()).append(Component.newline()) // 增加间距
                .append(Component.text("  ▶ ", NamedTextColor.GREEN)
                        .clickEvent(ClickEvent.runCommand("/christmas resourcepack"))
                        .hoverEvent(HoverEvent.showText(Component.text("执行操作"))))
                .append(Component.text("下载圣诞节主题资源包", NamedTextColor.GRAY))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("====================", NamedTextColor.DARK_GREEN, TextDecoration.BOLD));
        player.sendMessage(menu);
    }

    private void sendAdminMenu(Player player) {
        boolean limit = plugin.isLimitEnabled();
        String limitIcon = limit ? "🔳" : "🔲";

        // ⭐ 按钮之间增加换行，不再拥挤
        Component menu = Component.text("\n\n\n\n\n\n\n\n\n\n")
                .append(Component.text("==== ", NamedTextColor.DARK_GREEN, TextDecoration.BOLD))
                .append(Component.text("★ Christmas ★", NamedTextColor.GOLD))
                .append(Component.text(" ====", NamedTextColor.DARK_GREEN, TextDecoration.BOLD))
                .append(Component.newline()).append(Component.newline())

                .append(Component.text("  ▶ ", NamedTextColor.GREEN).clickEvent(ClickEvent.suggestCommand("/christmas admin kill ")).hoverEvent(HoverEvent.showText(Component.text("键入聊天栏输入框"))))
                .append(Component.text("清理范围内残留的圣诞树和彩蛋", NamedTextColor.GRAY)).append(Component.newline()).append(Component.newline())

                .append(Component.text("  ▶ ", NamedTextColor.GREEN).clickEvent(ClickEvent.runCommand("/christmas admin reload")).hoverEvent(HoverEvent.showText(Component.text("执行操作"))))
                .append(Component.text("重载插件", NamedTextColor.GRAY)).append(Component.newline()).append(Component.newline())

                .append(Component.text("  ▶ ", NamedTextColor.GREEN).clickEvent(ClickEvent.suggestCommand("/christmas admin souvenir ")).hoverEvent(HoverEvent.showText(Component.text("键入聊天栏输入框"))))
                .append(Component.text("给予玩家圣诞节纪念品", NamedTextColor.GRAY)).append(Component.newline()).append(Component.newline())

                .append(Component.text("  " + limitIcon + " ", NamedTextColor.GREEN).clickEvent(ClickEvent.runCommand("/christmas admin limit ui")).hoverEvent(HoverEvent.showText(Component.text(limit ? "点击禁用" : "点击启用"))))
                .append(Component.text("切换奖励限制功能", NamedTextColor.GRAY)).append(Component.newline()).append(Component.newline())

                .append(Component.text("  ▶ ", NamedTextColor.GREEN).clickEvent(ClickEvent.suggestCommand("/christmas admin resetlimit ")).hoverEvent(HoverEvent.showText(Component.text("键入聊天栏输入框"))))
                .append(Component.text("重置玩家圣诞礼物限制", NamedTextColor.GRAY)).append(Component.newline()).append(Component.newline())

                .append(Component.text("  ▶ ", NamedTextColor.GREEN).clickEvent(ClickEvent.suggestCommand("/christmas admin give ")).hoverEvent(HoverEvent.showText(Component.text("键入聊天栏输入框"))))
                .append(Component.text("给予玩家插件物品", NamedTextColor.GRAY)).append(Component.newline()).append(Component.newline())

                .append(Component.text("====================", NamedTextColor.DARK_GREEN, TextDecoration.BOLD));
        player.sendMessage(menu);
    }

    private void sendResourcePackMenu(Player player) {
        String url = "https://dmod.3dmgame.com/mod/Download2?code=eyJ1cmwiOiJodHRwczovL3Jtb2QuM2RtZ2FtZS5jb20vc3RhdGljL3VwbG9hZC9yZXNvdXJjZTIvMjAyNDEwLzIxMzUyNjI3XzIwMjQxMDA1MTAzMjUzXzMxNTIwLnppcCIsIm5hbWUiOiIzZG1tb2RzX+iIkuacjee7huiHtOadkOi0qOWMhTEuMjAr56e75qSN5rWL6K+V54mIX2lkMTk5ODk0X2ZpZDI4ODg0OC56aXAifQ==";
        // ⭐ 手动计算空格实现居中
        Component menu = Component.text("\n\n\n\n\n\n\n\n\n\n")
                .append(Component.text("==== ", NamedTextColor.DARK_GREEN, TextDecoration.BOLD))
                .append(Component.text("★ Christmas ★", NamedTextColor.GOLD))
                .append(Component.text(" ====", NamedTextColor.DARK_GREEN, TextDecoration.BOLD))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("      启用圣诞节主题资源包", NamedTextColor.YELLOW))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("         [启用]  ", NamedTextColor.GREEN)
                        .clickEvent(ClickEvent.runCommand("/christmas resourcepack accept"))
                        .hoverEvent(HoverEvent.showText(Component.text("自动下载并启用资源包"))))
                .append(Component.text("[链接]", NamedTextColor.BLUE)
                        .clickEvent(ClickEvent.openUrl(url))
                        .hoverEvent(HoverEvent.showText(Component.text("查看资源包链接"))))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("====================", NamedTextColor.DARK_GREEN, TextDecoration.BOLD));
        player.sendMessage(menu);
    }

    private void sendArrangeMenu(Player player) {
        boolean isEditing = EggManager.editModePlayers.contains(player.getUniqueId());
        String icon21 = isEditing ? "🔳" : "🔲";
        String hover21 = isEditing ? "点击禁用" : "点击启用";

        Component menu = Component.text("\n\n\n\n\n\n\n\n\n\n")
                .append(Component.text("==== ", NamedTextColor.DARK_GREEN, TextDecoration.BOLD))
                .append(Component.text("★ Christmas ★", NamedTextColor.GOLD))
                .append(Component.text(" ====", NamedTextColor.DARK_GREEN, TextDecoration.BOLD))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("  " + icon21 + " ", NamedTextColor.GREEN)
                        .clickEvent(ClickEvent.runCommand("/christmas admin arrange mode ui"))
                        .hoverEvent(HoverEvent.showText(Component.text(hover21))))
                .append(Component.text("切换摆放编辑模式", NamedTextColor.GRAY))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("  ▶ ", NamedTextColor.GREEN)
                        .clickEvent(ClickEvent.runCommand("/christmas admin arrange done"))
                        .hoverEvent(HoverEvent.showText(Component.text("执行操作"))))
                .append(Component.text("确定并应用摆放", NamedTextColor.GRAY))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("  ▶ ", NamedTextColor.GREEN)
                        .clickEvent(ClickEvent.runCommand("/christmas admin arrange reset"))
                        .hoverEvent(HoverEvent.showText(Component.text("执行操作"))))
                .append(Component.text("重置所有摆放", NamedTextColor.GRAY))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("====================", NamedTextColor.DARK_GREEN, TextDecoration.BOLD));
        player.sendMessage(menu);
    }

    // ⭐ 辅助类用于排序
    private static class RankData {
        String name;
        int found;
        int total;
        long completeTime;

        public RankData(String name, int found, int total, long completeTime) {
            this.name = name;
            this.found = found;
            this.total = total;
            this.completeTime = completeTime;
        }
    }

    private void sendRankMenu(Player player, int page) {
        List<RankData> rankList = new ArrayList<>();
        Set<String> currentEggIds = new HashSet<>();
        for (EggManager.EggData e : EggManager.eggs) currentEggIds.add(e.eggId);
        int totalEggs = EggManager.eggs.size();

        // ⭐ 增加判断：如果连彩蛋都没有，或者玩家没有任何进度，直接显示暂无排名
        if (totalEggs == 0 || EggManager.playerFoundEggs.isEmpty()) {
            ChristmasPlugin.sendBoxedMessage(player, Component.text("暂无排名", NamedTextColor.RED)
                    .append(Component.newline())
                    .append(Component.text("可能是活动未开始或已结束", NamedTextColor.RED)));
            return;
        }

        for (UUID uuid : EggManager.playerFoundEggs.keySet()) {
            org.bukkit.OfflinePlayer op = Bukkit.getOfflinePlayer(uuid);
            String name = op.getName() != null ? op.getName() : uuid.toString().substring(0, 8);

            // 只计算当前还在场上的彩蛋数量
            int validFound = 0;
            for (String id : EggManager.playerFoundEggs.get(uuid)) {
                if (currentEggIds.contains(id)) validFound++;
            }

            // 如果过滤后为 0，跳过该玩家（不将其算入排行榜）
            if (validFound == 0) continue;

            long completeTime = EggManager.completionRecords.getOrDefault(uuid, 0L);
            rankList.add(new RankData(name, validFound, totalEggs, completeTime));
        }

        // ⭐ 再次判断：如果过滤掉失效彩蛋后，没有任何有效排名
        if (rankList.isEmpty()) {
            ChristmasPlugin.sendBoxedMessage(player, Component.text("暂无排名", NamedTextColor.RED)
                    .append(Component.newline())
                    .append(Component.text("可能是活动未开始或已结束", NamedTextColor.RED)));
            return;
        }

        // 排序：先按收集数量降序；数量相同按完成时间升序（先完成在前）；都没完成按名字排
        rankList.sort((a, b) -> {
            if (a.found != b.found) return Integer.compare(b.found, a.found);
            if (a.completeTime > 0 && b.completeTime > 0) return Long.compare(a.completeTime, b.completeTime);
            if (a.completeTime > 0) return -1;
            if (b.completeTime > 0) return 1;
            return a.name.compareToIgnoreCase(b.name);
        });

        int pageSize = 10;
        int totalPages = (int) Math.ceil((double) rankList.size() / pageSize);
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;

        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, rankList.size());

        Component msg = Component.text("\n\n\n\n\n\n\n\n\n\n")
                .append(Component.text("==== ", NamedTextColor.DARK_GREEN, TextDecoration.BOLD))
                .append(Component.text("★ Christmas ★", NamedTextColor.GOLD))
                .append(Component.text(" ====", NamedTextColor.DARK_GREEN, TextDecoration.BOLD))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("彩蛋收集排行榜：", NamedTextColor.GOLD).decorate(TextDecoration.BOLD))
                .append(Component.newline()).append(Component.newline());

        for (int i = start; i < end; i++) {
            RankData data = rankList.get(i);
            Component line = Component.text("NO." + (i + 1) + " ", NamedTextColor.YELLOW)
                    .append(Component.text(data.name + "-", NamedTextColor.GRAY));

            if (data.found == data.total && data.total > 0) {
                // ⭐ 如果全收集，直接显示文字
                String dateStr = new java.text.SimpleDateFormat("yyyy.MM.dd HH:mm").format(new java.util.Date(data.completeTime));
                line = line.append(Component.text("全部收集完成", NamedTextColor.DARK_GREEN)
                        .hoverEvent(HoverEvent.showText(Component.text("完成于：" + dateStr, NamedTextColor.GRAY))));
            } else {
                // 没全收集则显示进度
                line = line.append(Component.text(data.found + "/" + data.total, NamedTextColor.GREEN));
            }
            msg = msg.append(line).append(Component.newline());
        }

        msg = msg.append(Component.newline());

        // 翻页按钮排版
        Component footer = Component.empty();
        if (page > 1) {
            footer = footer.append(Component.text("⬅ 上一页", NamedTextColor.GREEN)
                    .clickEvent(ClickEvent.runCommand("/christmas rank " + (page - 1)))
                    .hoverEvent(HoverEvent.showText(Component.text("点击翻至第 " + (page - 1) + " 页"))));
        } else {
            footer = footer.append(Component.text("        "));
        }

        footer = footer.append(Component.text("                "));

        if (page < totalPages) {
            footer = footer.append(Component.text("下一页 ➡", NamedTextColor.GREEN)
                    .clickEvent(ClickEvent.runCommand("/christmas rank " + (page + 1)))
                    .hoverEvent(HoverEvent.showText(Component.text("点击翻至第 " + (page + 1) + " 页"))));
        }

        msg = msg.append(footer).append(Component.newline()).append(Component.newline())
                .append(Component.text("====================", NamedTextColor.DARK_GREEN, TextDecoration.BOLD));

        player.sendMessage(msg);
    }
}
