package com.technicman.ectolum.util;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ColorCollection;

import java.util.EnumMap;

public class ItemDyeMap {
    public static final EnumMap<DyeColor, Item> DYE = new EnumMap<>(DyeColor.class);

    static {
        ColorCollection.zipApply(ColorCollection.VALUES, Items.DYE, (color, item) -> DYE.put(color, item));
    }
}
