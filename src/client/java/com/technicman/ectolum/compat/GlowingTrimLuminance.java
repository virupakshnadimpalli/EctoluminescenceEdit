package com.technicman.ectolum.compat;

import org.jetbrains.annotations.Range;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.lambdaurora.lambdynlights.api.entity.luminance.EntityLuminance;
import dev.lambdaurora.lambdynlights.api.item.ItemLightSourceManager;
import net.minecraft.world.entity.Entity;

public record GlowingTrimLuminance(boolean invert) implements EntityLuminance {

    // Describes how to parse the JSON file.
    public static final MapCodec<GlowingTrimLuminance> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
            Codec.BOOL.fieldOf("invert").forGetter(GlowingTrimLuminance::invert)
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
        // Computes luminance based on the time of day and the invert flag.
        boolean isNight = this.invert ? entity.level().isBrightOutside() : entity.level().isDarkOutside();
        return isNight ? 10 : 0;
    }
}
