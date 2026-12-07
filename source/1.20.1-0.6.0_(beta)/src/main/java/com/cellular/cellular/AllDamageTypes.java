package com.cellular.cellular;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;

public class AllDamageTypes {
    public static final ResourceKey<DamageType> BLACK_MOLD_DAMAGE = ResourceKey.create(
        Registries.DAMAGE_TYPE,
        ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "black_mold")
    );

    public static final ResourceKey<DamageType> CORDYCEPS_FUNGUS_DAMAGE = ResourceKey.create(
        Registries.DAMAGE_TYPE,
        ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "cordyceps_fungus")
    );

    public static final ResourceKey<DamageType> LETHAL_POISON = ResourceKey.create(
        Registries.DAMAGE_TYPE,
        ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "lethal_poison")
    );

    public static final ResourceKey<DamageType> CARDIAC_ARREST = ResourceKey.create(
        Registries.DAMAGE_TYPE,
        ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "cardiac_arrest")
    );
}
