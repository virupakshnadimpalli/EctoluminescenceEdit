package com.technicman.ectolum.compat;

import org.jetbrains.annotations.Range;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.util.Pair;

import dev.lambdaurora.lambdynlights.api.entity.luminance.EntityLuminance;
import dev.lambdaurora.lambdynlights.api.item.ItemLightSourceManager;

import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.trim.ArmorTrim;

import com.technicman.ectolum.component.EchoingEffects;
import com.technicman.ectolum.component.ModComponents;
import com.technicman.ectolum.util.EchoingKeyframe;

public record GlowingTrimLuminance(boolean invert) implements EntityLuminance {

    private static final boolean ADDITIVE_CLAMP = false;

    // Describes how to parse the JSON file.
    public static final MapCodec<GlowingTrimLuminance> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
            Codec.BOOL.optionalFieldOf("invert",false).forGetter(GlowingTrimLuminance::invert)
        ).apply(instance, GlowingTrimLuminance::new)
    );

    @Override
    public Type type() {
        // Registered Type of this entity luminance provider.
        return EctolumDynamicLightsInitializer.GLOWING_TRIM_LUMINANCE_TYPE;
    }

    @Override
    public @Range(from = 0, to = 15) int getLuminance (
        ItemLightSourceManager itemLightSourceManager, 
        Entity entity
    ) {

        // Computes luminance based on the whether armor has a glowing armor trim effect.
        int cumulativeLightLevel = 0;

        int headWeight;
        int chestWeight;
        int legWeight;
        int footWeight;

        if (!ADDITIVE_CLAMP) 
            { headWeight = 3; chestWeight = 5; legWeight = 4; footWeight = 3; } 
        else 
            { headWeight = 5; chestWeight = 7; legWeight = 5; footWeight = 4; }

        EquipmentSlot[] armorslots = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
        };
        for (EquipmentSlot slot : armorslots) {
            ItemStack itemStack = getTrimmedArmorStack(entity, slot);
            ArmorTrim armorTrim = getArmorTrim(itemStack);
            if (checkGlowingTrim(armorTrim, itemStack, entity)) {
                switch(slot) {
                    
                    case EquipmentSlot.HEAD:
                        cumulativeLightLevel += headWeight;
                        break;

                    case EquipmentSlot.CHEST:
                        cumulativeLightLevel += chestWeight;
                        break;

                    case EquipmentSlot.LEGS:
                        cumulativeLightLevel += legWeight;
                        break;

                    case EquipmentSlot.FEET:
                        cumulativeLightLevel += footWeight;
                        break;

                }
            }
        }
        
        System.out.println("This is debug message 1.");
        return Math.min(15, cumulativeLightLevel);
        
    }

    // Returns itemStack object for each Equipment Slot
    private static ItemStack getTrimmedArmorStack(Entity entity, EquipmentSlot armorSlot) {

        // Checks if entity object is a Living entity, and if so declares it a LivingEntity object
        if (!(entity instanceof LivingEntity livingEntity)) {
            return ItemStack.EMPTY;
        }
        
        ItemStack itemStack = livingEntity.getItemBySlot(armorSlot);
        if (itemStack.has(DataComponents.TRIM)) {
                return itemStack;
        }

        return ItemStack.EMPTY;
    }

    private static ArmorTrim getArmorTrim(ItemStack itemStack) {
        if (!itemStack.has(DataComponents.TRIM)) {
            return null;
        }
        return itemStack.get(DataComponents.TRIM);
    }

    private static boolean checkGlowingTrim(ArmorTrim armorTrim, ItemStack itemStack, Entity entity) {

        // If there is no armor trim, or no armor.
        if (armorTrim == null) {
            return false;
        }

        // Gets effects from the ItemStack, returns false if theres no effects
        EchoingEffects fx = itemStack.get(ModComponents.ECHOING_EFFECTS);
        if (fx == null || fx.layers().isEmpty() || !itemStack.has(DataComponents.TRIM)) {
            return false;
        }

        // Returns product of 2 frames to match echoing layers.
        Pair<EchoingKeyframe, EchoingKeyframe> frames = EchoingKeyframe.buildKeyFrames(itemStack, Math.floorDiv(entity.level().getGameTime(), 10L));

        return frames.getFirst().glowing() || frames.getSecond().glowing(); 
    }


}
