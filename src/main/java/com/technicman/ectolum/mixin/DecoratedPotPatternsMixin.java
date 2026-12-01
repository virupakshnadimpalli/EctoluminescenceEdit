package com.technicman.ectolum.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import net.minecraft.world.level.block.entity.DecoratedPotPatterns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DecoratedPotPatterns.class)
public class DecoratedPotPatternsMixin {
    @WrapOperation(
            method = "bootstrap",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/DecoratedPotPatterns;registerWithDefaultAsset(Lnet/minecraft/data/worldgen/BootstrapContext;Lnet/minecraft/resources/ResourceKey;)V")
    )
    private static void registerGlowingPatterns(
            BootstrapContext<DecoratedPotPattern> context,
            ResourceKey<DecoratedPotPattern> id,
            Operation<Void> original
    ) {
        ResourceKey<DecoratedPotPattern> glowingKey = ResourceKey.create(
                Registries.DECORATED_POT_PATTERN, id.identifier().withSuffix("_glowing"));
        context.register(glowingKey, new DecoratedPotPattern(
                id.identifier().withSuffix("_pottery_pattern_glowing")));
        original.call(context, id);
    }
}
