package com.technicman.ectolum.datagen;

import com.technicman.ectolum.util.BlockDyeMap;
import com.technicman.ectolum.util.ModTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

@SuppressWarnings("null")
public class ModBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {

    public ModBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider registries) {
        builder(ModTags.GLOWING_WOOL).addAll(BlockDyeMap.GLOWING_WOOL.values().stream().map(block -> BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow()));
        builder(ModTags.GLOWING_WOOL_CARPETS).addAll(BlockDyeMap.GLOWING_CARPET.values().stream().map(block -> BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow()));
        builder(ModTags.GLOWING_BEDS).addAll(BlockDyeMap.GLOWING_BED.values().stream().map(block -> BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow()));
        builder(ModTags.GLOWING_BANNERS)
                .addAll(BlockDyeMap.GLOWING_BANNER.values().stream().map(block -> BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow()))
                .addAll(BlockDyeMap.GLOWING_WALL_BANNER.values().stream().map(block -> BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow()));
        builder(ModTags.GLOWING_WALL_BANNERS)
                .addAll(BlockDyeMap.GLOWING_WALL_BANNER.values().stream().map(block -> BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow()));
    }
}
