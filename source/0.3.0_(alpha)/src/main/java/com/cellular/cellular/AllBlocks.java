package com.cellular.cellular;

import com.cellular.cellular.brewing.BrewingBarrel.BrewingBarrelBlock;
import com.cellular.cellular.distilling.DistillationSetup.DistillationSetupBlock;
import com.cellular.cellular.fungiFarming.FungiFarm.FungiFarmBlock;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class AllBlocks{
    
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Cellular.MODID);

    public static final RegistryObject<Block> BREWING_BARREL = BLOCKS.register("brewing_barrel", ()->new BrewingBarrelBlock(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_BROWN)
        .strength(2.5f,2.5f)
        .sound(SoundType.WOOD)
    ));

    public static final RegistryObject<Block> DISTILLATION_SETUP = BLOCKS.register("distillation_setup", ()->new DistillationSetupBlock(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_GRAY)
        .strength(3f,3f)
        .sound(SoundType.GLASS)
        .isRedstoneConductor((pos,getter,state)->false)
    ));

    public static final RegistryObject<Block>  FUNGI_FARM = BLOCKS.register("fungi_farm", ()->new FungiFarmBlock(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_BROWN)
        .strength(1.5f,1.5f)
        .sound(SoundType.WOOD)
    ));

    public static void register(IEventBus modBus){
        BLOCKS.register(modBus);
    }
}