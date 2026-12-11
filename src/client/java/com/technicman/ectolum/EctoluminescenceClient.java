package com.technicman.ectolum;

import com.technicman.ectolum.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.minecraft.core.Registry;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ItemFrame;

@SuppressWarnings("null")
public class EctoluminescenceClient implements ClientModInitializer {

	public static final int GLOW_STRENGTH = 15728880;

	@Override
	public void onInitializeClient() {
		try {
			EntityRendererProvider<ItemFrame> provider = ItemFrameRenderer::new;
			Registry<?> entityRendererRegistry = (Registry<?>) Class.forName(
					"net.minecraft.client.core.registries.BuiltInClientRegistries")
					.getField("ENTITY_RENDERER")
					.get(null);
			EntityRenderers.class.getMethod(
							"register",
							Registry.class,
							EntityType.class,
							EntityRendererProvider.class)
					.invoke(null, entityRendererRegistry, ModEntities.CLEAR_ITEM_FRAME, provider);
		} catch (ReflectiveOperationException exception) {
			throw new IllegalStateException("Failed to register the clear item frame renderer", exception);
		}
		ModelLoadingPlugin.register(context -> context.addModel(
				ExtraModelKey.create(() -> "clear_item_frame"),
				SimpleUnbakedExtraModel.blockStateModel(Ectoluminescence.id("block/clear_item_frame"))
		));
		ModelLoadingPlugin.register(context -> context.addModel(
				ExtraModelKey.create(() -> "clear_item_frame_map"),
				SimpleUnbakedExtraModel.blockStateModel(Ectoluminescence.id("block/clear_item_frame_map"))
		));
		ModelLoadingPlugin.register(new ModModelModifier());
	}
}