package com.cellular.cellular;

import com.cellular.cellular.brewing.DrunkEffect;
import com.cellular.cellular.essentials.LethalPoison;
import com.cellular.cellular.essentials.PsychosisMobEffect;
import com.cellular.cellular.fungi.black_mold.BlackMoldSpores;
import com.cellular.cellular.fungi.cordyceps_fungus.CordycepsSpores;
import com.cellular.cellular.fungi.psychedelic_mushroom.PsychicPerception;

import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class AllMobEffects {
    
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Cellular.MODID);

    public static final RegistryObject<MobEffect> DRUNK = EFFECTS.register("drunk", DrunkEffect::new);

    public static final RegistryObject<MobEffect> BLACK_MOLD_SPORES = EFFECTS.register("black_mold_spores", BlackMoldSpores::new);

    public static final RegistryObject<MobEffect> PSYCHIC_PERCEPTION = EFFECTS.register("psychic_perception", PsychicPerception::new);

    public static final RegistryObject<MobEffect> CORDYCEPS_FUNGUS_SPORES = EFFECTS.register("cordyceps_spores", CordycepsSpores::new);

    public static final RegistryObject<MobEffect> LETHAL_POISON = EFFECTS.register("lethal_poison", LethalPoison::new);

    public static final RegistryObject<MobEffect> PSYCHOSIS = EFFECTS.register("psychosis", PsychosisMobEffect::new);

    public static void register(IEventBus modBus){
        EFFECTS.register(modBus);
    }
}
