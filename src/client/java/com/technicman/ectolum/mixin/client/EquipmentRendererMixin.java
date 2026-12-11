package com.technicman.ectolum.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Pair;
import com.technicman.ectolum.EctoluminescenceClient;
import com.technicman.ectolum.component.EchoingEffects;
import com.technicman.ectolum.component.ModComponents;
import com.technicman.ectolum.util.EchoingKeyframe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.palette.PalettedTextureManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.function.Function;

@Mixin(EquipmentLayerRenderer.class)
@SuppressWarnings("null")
public class EquipmentRendererMixin {
    @Unique
    private static final Map<Identifier, RenderType> ECTOLUM$TRANSLUCENT_TRIM_TYPES = new ConcurrentHashMap<>();

    @Final
    @Shadow
    private Function<EquipmentLayerRenderer.TrimTextureKey, PalettedTextureManager.Handle> trimTextureLookup;

    @Final
    @Shadow
    private EquipmentAssetManager equipmentAssets;

    @Inject(
            method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)I",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/layers/EquipmentLayerRenderer;trimTextureLookup:Ljava/util/function/Function;", opcode = Opcodes.GETFIELD),
            cancellable = true
    )
    private <S> void render(EquipmentClientInfo.LayerType layerType, ResourceKey<EquipmentAsset> equipmentAssetId, Model<? super S> model, S state, ItemStack itemStack, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, @Nullable Identifier playerTextureOverride, int outlineColor, int order, CallbackInfoReturnable<Integer> cir, @Local(name = "nextOrder") int nextOrder) {
        ArmorTrim armorTrim = itemStack.get(DataComponents.TRIM);
        if (armorTrim != null) {
            EchoingEffects echoingEffects = itemStack.get(ModComponents.ECHOING_EFFECTS);
            boolean animate = echoingEffects != null && !echoingEffects.layers().isEmpty();

            // Trim rendering function
            Function3<EchoingKeyframe, Float, Integer, Void> renderTrim = (keyframe, alphaBlend, o) -> {
                if (keyframe.hidden()) return null;
                ArmorTrim renderedTrim = keyframe.toTrim(armorTrim);
                PalettedTextureManager.Handle texture = trimTextureLookup.apply(
                        new EquipmentLayerRenderer.TrimTextureKey(
                                renderedTrim,
                                layerType,
                                equipmentAssets.get(equipmentAssetId)));
                submitNodeCollector.order(o).submitModel(
                        model,
                        state,
                        poseStack,
                        animate
                                ? ectolum$translucentArmorTrim(texture.textureLocation())
                                : RenderTypes.armorTrim(texture.textureLocation(), renderedTrim.pattern().value().decal()),
                        keyframe.glowing() ? EctoluminescenceClient.GLOW_STRENGTH : lightCoords,
                        OverlayTexture.NO_OVERLAY,
                        ARGB.multiplyAlpha(0xFFFFFFFF, alphaBlend),
                        texture,
                        outlineColor
                );
                return null;
            };

            // Find the keyframes, and smooth transition between them
            Level world = Minecraft.getInstance().level;
            if (world != null && animate) {
                long time = world.getGameTime();
                float t = Math.floorMod(time, 10L) * 0.1f;
                float w = (Mth.cos(Mth.PI * t) + 1) * 0.5f;

                Pair<EchoingKeyframe, EchoingKeyframe> pair = EchoingKeyframe.buildKeyFrames(itemStack, Math.floorDiv(time, 10L));
                if (pair.getSecond().hidden()) {
                    renderTrim.apply(pair.getFirst(), w, nextOrder++);
                } else {
                    renderTrim.apply(pair.getFirst(), 1.0f, nextOrder++);
                    renderTrim.apply(pair.getSecond(), 1.0f - w, nextOrder++);
                }
                cir.setReturnValue(nextOrder);
                cir.cancel();
                return;
            }
            renderTrim.apply(EchoingKeyframe.of(armorTrim), 1.0f, nextOrder++);
        }
        cir.setReturnValue(nextOrder);
        cir.cancel();
    }

    @Unique
    private static RenderType ectolum$translucentArmorTrim(Identifier texture) {
        return ECTOLUM$TRANSLUCENT_TRIM_TYPES.computeIfAbsent(texture, id -> {
            RenderSetup setup = RenderSetup.builder(
                            stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(
                                    EntityRenderPipelineVariant.TRANSLUCENT,
                                    stage)))
                    .withTexture("Sampler0", id)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup();
            return RenderType.create("ectolum_armor_trim_translucent", setup);
        });
    }
}
