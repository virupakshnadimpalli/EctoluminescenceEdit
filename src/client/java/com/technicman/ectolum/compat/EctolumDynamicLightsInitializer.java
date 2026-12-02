package com.technicman.ectolum.compat;

import javax.swing.text.html.parser.Entity;

import dev.lambdaurora.lambdynlights.api.DynamicLightsContext;
import dev.lambdaurora.lambdynlights.api.DynamicLightsInitializer;
import dev.lambdaurora.lambdynlights.api.entity.*;
import dev.lambdaurora.lambdynlights.api.entity.luminance.EntityLuminance;
import net.minecraft.resources.Identifier;;

public class EctolumDynamicLightsInitializer implements DynamicLightsInitializer {
	
	public static final EntityLuminance.Type GLOWING_TRIM_LUMINANCE_TYPE 
	= EntityLuminance.Type.register(
		Identifier.fromNamespaceAndPath("ectolum", "glowing_trim_luminance"),
		GlowingTrimLuminance.CODEC
	);
	
	@Override
	public void onInitializeDynamicLights(
		DynamicLightsContext context
	) {
		// Code related to dynamic lighting here.
        
	}
}