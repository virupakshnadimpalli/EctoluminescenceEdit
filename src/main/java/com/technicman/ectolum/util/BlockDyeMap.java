package com.technicman.ectolum.util;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColorCollection;

import java.util.EnumMap;

public class BlockDyeMap {
    public static final EnumMap<DyeColor, Block> WOOL = new EnumMap<>(DyeColor.class);
    public static final EnumMap<DyeColor, Block> CARPET = new EnumMap<>(DyeColor.class);
    public static final EnumMap<DyeColor, Block> BED = new EnumMap<>(DyeColor.class);
    public static final EnumMap<DyeColor, Block> BANNER = new EnumMap<>(DyeColor.class);

    public static final EnumMap<DyeColor, Block> GLOWING_WOOL = new EnumMap<>(DyeColor.class);
    public static final EnumMap<DyeColor, Block> GLOWING_CARPET = new EnumMap<>(DyeColor.class);
    public static final EnumMap<DyeColor, Block> GLOWING_BED = new EnumMap<>(DyeColor.class);
    public static final EnumMap<DyeColor, Block> GLOWING_BANNER = new EnumMap<>(DyeColor.class);
    public static final EnumMap<DyeColor, Block> GLOWING_WALL_BANNER = new EnumMap<>(DyeColor.class);

    static {
        ColorCollection.zipApply(ColorCollection.VALUES, Blocks.WOOL, (color, block) -> WOOL.put(color, block));
        ColorCollection.zipApply(ColorCollection.VALUES, Blocks.CARPET, (color, block) -> CARPET.put(color, block));
        ColorCollection.zipApply(ColorCollection.VALUES, Blocks.BED, (color, block) -> BED.put(color, block));
        ColorCollection.zipApply(ColorCollection.VALUES, Blocks.BANNER, (color, block) -> BANNER.put(color, block));
    }
}
