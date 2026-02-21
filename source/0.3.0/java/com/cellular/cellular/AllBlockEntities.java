package com.cellular.cellular;

import com.cellular.cellular.brewing.BrewingBarrel.BrewingBarrelEntity;
import com.cellular.cellular.distilling.DistillationSetup.DistillationSetupEntity;
import com.cellular.cellular.fungiFarming.FungiFarm.FungiFarmEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class AllBlockEntities {
    
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Cellular.MODID);

    public static final RegistryObject<BlockEntityType<BrewingBarrelEntity>> BREWING_BARREL_BE = BLOCK_ENTITIES.register("brewing_barrel", ()->
        BlockEntityType.Builder.of(
            BrewingBarrelEntity::new,
            AllBlocks.BREWING_BARREL.get()
        ).build(null)
    );

    public static final RegistryObject<BlockEntityType<DistillationSetupEntity>> DISTILLATION_SETUP_BE = BLOCK_ENTITIES.register("distillation_setup", ()->
        BlockEntityType.Builder.of(
            DistillationSetupEntity::new,
            AllBlocks.DISTILLATION_SETUP.get()
        ).build(null)
    );

    public static final RegistryObject<BlockEntityType<FungiFarmEntity>>  FUNGI_FARM_BE = BLOCK_ENTITIES.register("fungi_farm", ()->
        BlockEntityType.Builder.of(
            FungiFarmEntity::new,
            AllBlocks.FUNGI_FARM.get()
        ).build(null)
    );

    public static void register(IEventBus modBus){
        BLOCK_ENTITIES.register(modBus);
    }
}
