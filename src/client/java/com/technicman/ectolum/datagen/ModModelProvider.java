package com.technicman.ectolum.datagen;

import com.mojang.math.Transformation;
import com.mojang.math.Quadrant;
import com.technicman.ectolum.util.BlockDyeMap;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.special.BannerSpecialRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.random.WeightedList;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BedPart;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

@SuppressWarnings("null")
public class ModModelProvider extends FabricModelProvider {

    public ModModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(@NotNull BlockModelGenerators blockStateModelGenerator) {
        BlockDyeMap.GLOWING_WOOL.forEach((color, block) ->
                registerParentedWithItem(blockStateModelGenerator, BlockDyeMap.WOOL.get(color), block));
        BlockDyeMap.GLOWING_CARPET.forEach((color, block) ->
                registerParentedWithItem(blockStateModelGenerator, BlockDyeMap.CARPET.get(color), block));
        BlockDyeMap.GLOWING_BANNER.forEach((color, block) -> {
            registerParented(blockStateModelGenerator, Identifier.withDefaultNamespace("block/banner"), block);
            Item item = block.asItem();
            Identifier itemModel = ModelLocationUtils.decorateItemModelLocation("template_banner");
            blockStateModelGenerator.itemModelOutput.accept(item, ItemModelUtils.specialModel(itemModel, BannerRenderer.TRANSFORMATIONS.freeTransformations(0), new BannerSpecialRenderer.Unbaked(color, BannerBlock.AttachmentType.GROUND)));
        });
        BlockDyeMap.GLOWING_WALL_BANNER.forEach((color, block) -> {
            registerParented(blockStateModelGenerator, Identifier.withDefaultNamespace("block/banner"), block);
        });

        BlockDyeMap.GLOWING_BED.forEach((color, block) -> {
            Item parent = BlockDyeMap.BED.get(color).asItem();
            String bedName = BuiltInRegistries.ITEM.getResourceKey(parent).orElseThrow().identifier().getPath();
            registerBedBlockStateModels(blockStateModelGenerator, block, bedName);
            Item item = block.asItem();
            ItemModel.Unbaked headPart = ItemModelUtils.plainModel(
                    Identifier.withDefaultNamespace("block/" + bedName + "_head"));
            Transformation footTransformation = new Transformation(new Vector3f(0.0F, 0.0F, 1.0F), null, null, null);
            ItemModel.Unbaked footPart = ItemModelUtils.plainModel(
                    Identifier.withDefaultNamespace("block/" + bedName + "_foot"), footTransformation);
            blockStateModelGenerator.itemModelOutput.accept(item, ItemModelUtils.composite(headPart, footPart));
        });
    }

    private static void registerBedBlockStateModels(BlockModelGenerators generator, Block block, String bedName) {
        MultiVariant footNorth = bedVariant(bedName + "_foot", Quadrant.R0);
        MultiVariant headNorth = bedVariant(bedName + "_head", Quadrant.R0);
        MultiVariant footEast = bedVariant(bedName + "_foot", Quadrant.R90);
        MultiVariant headEast = bedVariant(bedName + "_head", Quadrant.R90);
        MultiVariant footSouth = bedVariant(bedName + "_foot", Quadrant.R180);
        MultiVariant headSouth = bedVariant(bedName + "_head", Quadrant.R180);
        MultiVariant footWest = bedVariant(bedName + "_foot", Quadrant.R270);
        MultiVariant headWest = bedVariant(bedName + "_head", Quadrant.R270);

        generator.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(block).with(
                        PropertyDispatch.initial(BedBlock.FACING, BedBlock.PART)
                                .select(Direction.NORTH, BedPart.FOOT, footNorth)
                                .select(Direction.NORTH, BedPart.HEAD, headNorth)
                                .select(Direction.EAST, BedPart.FOOT, footEast)
                                .select(Direction.EAST, BedPart.HEAD, headEast)
                                .select(Direction.SOUTH, BedPart.FOOT, footSouth)
                                .select(Direction.SOUTH, BedPart.HEAD, headSouth)
                                .select(Direction.WEST, BedPart.FOOT, footWest)
                                .select(Direction.WEST, BedPart.HEAD, headWest)
                )
        );
    }

    private static MultiVariant bedVariant(String modelName, Quadrant rotation) {
        Variant variant = new Variant(Identifier.withDefaultNamespace("block/" + modelName)).withYRot(rotation);
        return new MultiVariant(WeightedList.of(variant));
    }

    public void registerParentedWithItem(@NotNull BlockModelGenerators blockStateModelGenerator, Block parent, Block block) {
        registerParented(blockStateModelGenerator, ModelLocationUtils.getModelLocation(parent), block);
        blockStateModelGenerator.registerSimpleItemModel(block, ModelLocationUtils.getModelLocation(parent));
    }

    /**
     * Registers block_state same as provided parent block
     */
    public void registerParented(@NotNull BlockModelGenerators blockStateModelGenerator, Identifier parent, Block block) {
        blockStateModelGenerator.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(
                        block,
                        new MultiVariant(WeightedList.of(new Variant(parent)))
                )
        );
    }

    @Override
    public void generateItemModels(@NotNull ItemModelGenerators itemModelGenerator) {

    }
}
