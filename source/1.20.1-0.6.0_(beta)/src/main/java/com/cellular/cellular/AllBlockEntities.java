package com.cellular.cellular;

import com.cellular.cellular.brewing.BrewingBarrel.BrewingBarrelEntity;
import com.cellular.cellular.fungi.FungiFarm.FungiFarmEntity;
import com.cellular.cellular.machines.Centrifuge.CentrifugeEntity;
import com.cellular.cellular.machines.CrisprLab.CrisprLabEntity;
import com.cellular.cellular.machines.DistillationSetup.DistillationSetupEntity;
import com.cellular.cellular.machines.GeneSequencer.GeneSequencerEntity;
import com.cellular.cellular.machines.GeneSplicer.GeneSplicerEntity;
import com.cellular.cellular.machines.Incubator.IncubatorEntity;
import com.cellular.cellular.machines.Sterilizer.SterilizerEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class AllBlockEntities {
    
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Cellular.MODID);

    public static final RegistryObject<BlockEntityType<BrewingBarrelEntity>> BREWING_BARREL = BLOCK_ENTITIES.register("brewing_barrel", ()->
        BlockEntityType.Builder.of(
            BrewingBarrelEntity::new,
            AllBlocks.BREWING_BARREL.get()
        ).build(null)
    );

    public static final RegistryObject<BlockEntityType<DistillationSetupEntity>> DISTILLATION_SETUP = BLOCK_ENTITIES.register("distillation_setup", ()->
        BlockEntityType.Builder.of(
            DistillationSetupEntity::new,
            AllBlocks.DISTILLATION_SETUP.get()
        ).build(null)
    );

    public static final RegistryObject<BlockEntityType<FungiFarmEntity>>  FUNGI_FARM = BLOCK_ENTITIES.register("fungi_farm", ()->
        BlockEntityType.Builder.of(
            FungiFarmEntity::new,
            AllBlocks.FUNGI_FARM.get()
        ).build(null)
    );

    public static final RegistryObject<BlockEntityType<IncubatorEntity>> INCUBATOR = BLOCK_ENTITIES.register("incubator", ()->
        BlockEntityType.Builder.of(
            IncubatorEntity::new,
            AllBlocks.INCUBATOR.get()
        ).build(null)
    );

    public static final RegistryObject<BlockEntityType<SterilizerEntity>> STERILIZER = BLOCK_ENTITIES.register("sterilizer", ()->
        BlockEntityType.Builder.of(
            SterilizerEntity::new,
            AllBlocks.STERILIZER.get()
        ).build(null)
    );

    public static final RegistryObject<BlockEntityType<CentrifugeEntity>> CENTRIFUGE = BLOCK_ENTITIES.register("centrifuge", ()->
        BlockEntityType.Builder.of(
            CentrifugeEntity::new,
            AllBlocks.CENTRIFUGE.get()
        ).build(null)
    );

    public static final RegistryObject<BlockEntityType<GeneSequencerEntity>> GENE_SEQUENCER = BLOCK_ENTITIES.register("gene_sequencer", ()->
        BlockEntityType.Builder.of(
            GeneSequencerEntity::new,
            AllBlocks.GENE_SEQUENCER.get()
        ).build(null)
    );

    public static final RegistryObject<BlockEntityType<CrisprLabEntity>> CRISPR_LAB = BLOCK_ENTITIES.register("crispr_lab", ()->
        BlockEntityType.Builder.of(
            CrisprLabEntity::new,
            AllBlocks.CRISPR_LAB.get()
        ).build(null)
    );

    public static final RegistryObject<BlockEntityType<GeneSplicerEntity>> GENE_SPLICER = BLOCK_ENTITIES.register("gene_splicer", ()->
        BlockEntityType.Builder.of(
            GeneSplicerEntity::new,
            AllBlocks.GENE_SPLICER.get()
        ).build(null)
    );

    public static void register(IEventBus modBus){
        BLOCK_ENTITIES.register(modBus);
    }
}
