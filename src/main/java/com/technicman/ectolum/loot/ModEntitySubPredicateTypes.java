package com.technicman.ectolum.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import com.technicman.ectolum.Ectoluminescence;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.advancements.predicates.entity.EntitySubPredicate;

public class ModEntitySubPredicateTypes {
    public static final Codec<SheepPredicate> SHEEP = Registry.register(
            BuiltInRegistries.ENTITY_SUB_PREDICATE_TYPE,
            Ectoluminescence.id("sheep"),
            SheepPredicate.CODEC.codec());

    public static void onInitialize() {

    }
}
