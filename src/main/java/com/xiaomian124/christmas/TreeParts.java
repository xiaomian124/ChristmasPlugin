package com.xiaomian124.christmas;

import org.bukkit.Material;

import java.util.List;

public class TreeParts {

    // 文件里出现的两个头颅纹理
    public static final String TEX_STAR =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMmE5NWRkMmVkYTAzY2E0OTE3OTZmNTM4ZDYyNTU3OWE4MjhiNzE4NDNmYjYwODY5YjEyYzkxZWNlMTUxNiJ9fX0=";
    public static final String TEX_LEAF =
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjVmYjQyM2EwZjg5Nzc3YTVhNTNjYTJkZDJhOTZmYzMwMjMxMzgwNzA0M2ZkMjliMGUwODQ1YTM3NzA1Yzg5OCJ9fX0=";

    /**
     * small: 是否小盔甲架
     * yaw:   实体朝向
     * hx/hy/hz: 头部局部旋转
     * rx/ry/rz: 右臂局部旋转
     * headTex: 头部头颅纹理（null 表示无）
     * mainhand: 主手物品（null 表示无）
     */
    public record Part(boolean small, float yaw,
                       float hx, float hy, float hz,
                       float rx, float ry, float rz,
                       String headTex, Material mainhand) {}

    public static final List<Part> PARTS = List.of(
            new Part(false,   0,   0, 15.001f, 0,    0,   0,   0, TEX_STAR, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 270,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,  90,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,  90,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,  90,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,  90,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,  90,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(true,   90,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(true,  180,   0,  0,      0, -100,   0, -10, null, Material.LANTERN),
            new Part(true,  180,   0,  0,      0, -100, -20,   5, null, Material.SOUL_LANTERN),
            new Part(true,   90,   0,  0,      0, -100,   0,  10, null, Material.LANTERN),
            new Part(true,   90,   0,  0,      0, -100,   0,  10, null, Material.APPLE),
            new Part(true,   90,   0,  0,      0, -100, -55, -15, null, Material.APPLE),
            new Part(false,   0,   0, 15.001f, 0,    0,   0,   0, TEX_STAR, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 270,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 270,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 270,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 270,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 270,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 270,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 270,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 270,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 270,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 180,   0.24968415f, 0.13165951f, 0, 0, 0, 0, TEX_LEAF, null),
            new Part(false, 180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 270,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(true,    0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(true,  270,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(true,  180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false, 180,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(false,   0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(true,    0,   0,  0.001f, 0,    0,   0,   0, TEX_LEAF, null),
            new Part(true,    0,   0,  0,      0, -110,   0,  10, null, Material.BELL),
            new Part(true,    0,   0,  0,      0, -110,   0,  -5, null, Material.BELL),
            new Part(true,    0,   0,  0,      0,  -65,  -5, 175, null, Material.SWEET_BERRIES),
            new Part(true,    0,   0,  0,      0,  -65, -20, 205, null, Material.SWEET_BERRIES),
            new Part(true,    0,   0,  0,      0, -100,   0,   0, null, Material.LANTERN),
            new Part(true,    0,   0,  0,      0, -100,   0, -10, null, Material.SOUL_LANTERN),
            new Part(true,    0,   0,  0,      0, -100,   0, -10, null, Material.LANTERN),
            new Part(true,    0,   0,  0,      0, -100, -25,   0, null, Material.SOUL_LANTERN),
            new Part(true,  270,   0,  0,      0, -100,  60,   0, null, Material.LANTERN),
            new Part(true,  270,   0,  0,      0, -100,   0, -15, null, Material.SOUL_LANTERN),
            new Part(true,  270,   0,  0,      0, -100, -45, -15, null, Material.LANTERN),
            new Part(true,  180,   0,  0,      0, -100,   0, -15, null, Material.SOUL_LANTERN),
            new Part(true,   90,   0,  0,      0, -100,   0, -15, null, Material.LANTERN),
            new Part(true,    0,   0,  0,      0, -100,   0, -15, null, Material.SOUL_LANTERN),
            new Part(true,  270, -20, 0.001f, 15,    0,   0,   0, null, null), // 头部苹果特殊行，见下方处理
            new Part(true,    0,   0,  0,      0, -100,   0,  10, null, Material.APPLE),
            new Part(true,    0,   0,  0,      0, -100,   0, -10, null, Material.APPLE),
            new Part(true,    0,   0,  0.001f, 0,    0,   0,   0, "__TOTEM__", null),
            new Part(true,  180,   0,  0,      0, -100,   0,  10, null, Material.LANTERN),
            new Part(true,  180,   0,  0,      0, -100,   0,  -5, null, Material.SOUL_LANTERN),
            new Part(true,   90,   0,  0,      0, -100, -15,  -5, null, Material.SOUL_LANTERN),
            new Part(true,    0,   0,  0,      0, -100,   0, -10, null, Material.LANTERN)
    );
}