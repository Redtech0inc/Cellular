package com.cellular.cellular;

import com.cellular.cellular.brewing.BrewingBarrel.BrewingBarrelBlock;
import com.cellular.cellular.essentials.HeinekenBox;
import com.cellular.cellular.fungi.FungiFarm;
import com.cellular.cellular.fungi.FungiFarm.FungiFarmBlock;
import com.cellular.cellular.fungi.black_mold.BlackMold;
import com.cellular.cellular.fungi.cordyceps_fungus.CordycepsFungus;
import com.cellular.cellular.fungi.psychedelic_mushroom.PsychedelicMushroom;
import com.cellular.cellular.machines.AdvancedAnalyzer;
import com.cellular.cellular.machines.BasicAnalyzer;
import com.cellular.cellular.machines.Centrifuge.CentrifugeBlock;
import com.cellular.cellular.machines.CrisprLab.CrisprLabBlock;
import com.cellular.cellular.machines.DistillationSetup.DistillationSetupBlock;
import com.cellular.cellular.machines.GeneSequencer.GeneSequencerBlock;
import com.cellular.cellular.machines.GeneSplicer.GeneSplicerBlock;
import com.cellular.cellular.machines.Incubator.IncubatorBlock;
import com.cellular.cellular.machines.Sterilizer.SterilizerBlock;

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

    //MACHINES

    public static final RegistryObject<Block> BREWING_BARREL = BLOCKS.register("brewing_barrel", ()->new BrewingBarrelBlock(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_BROWN)
        .strength(1.5f,1.5f)
        .sound(SoundType.WOOD)
    ));

    public static final RegistryObject<Block> DISTILLATION_SETUP = BLOCKS.register("distillation_setup", ()->new DistillationSetupBlock(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_GRAY)
        .strength(3f,3f)
        .requiresCorrectToolForDrops()
        .sound(SoundType.GLASS)
        .isRedstoneConductor((pos,getter,state)->false)
        .noOcclusion()
        .lightLevel(state->state.getValue(DistillationSetupBlock.LIT) ? 7 : 0)
    ));

    public static final RegistryObject<Block>  FUNGI_FARM = BLOCKS.register("fungi_farm", ()->new FungiFarmBlock(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_BROWN)
        .strength(1.5f,1.5f)
        .sound(SoundType.WOOD)
        .isRedstoneConductor((pos,getter,state)->false)
        .noOcclusion()
        .lightLevel(state->state.getValue(FungiFarm.FungiFarmBlock.FILLED) ? 1 : 0)
    ));

    public static final RegistryObject<Block> INCUBATOR = BLOCKS.register("incubator", ()->new IncubatorBlock(BlockBehaviour.Properties.of()
        .mapColor(MapColor.METAL)
        .strength(1.5f,1f)
        .sound(SoundType.GLASS)
        .isRedstoneConductor((pos,getter,state)->false)
        .noOcclusion() 
    ));

    public static final RegistryObject<Block> STERILIZER = BLOCKS.register("sterilizer", ()->new SterilizerBlock(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_GRAY)
        .strength(1.5f,1f)
        .sound(SoundType.METAL)
        .isRedstoneConductor((pos,getter,state)->false)
        .noOcclusion()
        .lightLevel(state->state.getValue(SterilizerBlock.LIT) ? 15 : 0)
    ));

    public static final RegistryObject<Block> CENTRIFUGE = BLOCKS.register("centrifuge", ()->new CentrifugeBlock(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_GRAY)
        .strength(1.5f, 1f)
        .requiresCorrectToolForDrops()
        .sound(SoundType.GLASS)
        .isRedstoneConductor((pos,getter,state)->false)
        .noOcclusion()
    ));

    public static final RegistryObject<Block> BASIC_ANALYZER = BLOCKS.register("basic_analyzer", ()->new BasicAnalyzer(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_GRAY)
        .strength(1.5f, 1f)
        .requiresCorrectToolForDrops()
        .sound(SoundType.STONE)
        .isRedstoneConductor((pos,getter,state)->false)
        .noOcclusion()
    ));

    public static final RegistryObject<Block> ADVANCED_ANALYZER = BLOCKS.register("advanced_analyzer", ()->new AdvancedAnalyzer(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_GRAY)
        .strength(1.5f, 1.5f)
        .requiresCorrectToolForDrops()
        .sound(SoundType.METAL)
        .isRedstoneConductor((pos,getter,state)->false)
    ));

    public static final RegistryObject<Block> GENE_SEQUENCER = BLOCKS.register("gene_sequencer", ()->new GeneSequencerBlock(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_GRAY)
        .strength(1.5f, 1.5f)
        .requiresCorrectToolForDrops()
        .sound(SoundType.METAL)
        .isRedstoneConductor((pos,getter,state)->false)
    ));

    public static final RegistryObject<Block> CRISPR_LAB = BLOCKS.register("crispr_lab", ()->new CrisprLabBlock(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_BROWN)
        .strength(1.5f,1.5f)
        .sound(SoundType.WOOD)
        .isRedstoneConductor((pos,getter,state)->false)
    ));

    public static final RegistryObject<Block> GENE_SPLICER = BLOCKS.register("gene_splicer", ()->new GeneSplicerBlock(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_BROWN)
        .strength(1.5f,1.5f)
        .sound(SoundType.WOOD)
        .isRedstoneConductor((pos,getter,state)->false)
    ));

    //BIO BLOCKS

    public static final RegistryObject<Block> BLACK_MOLD = BLOCKS.register("black_mold", ()->new BlackMold(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_BLACK)
        .strength(0,0)
        .sound(SoundType.MOSS_CARPET)
        .isRedstoneConductor((pos,getter,state)->false)
        .noOcclusion()
        .noCollission()
    ));

    public static final RegistryObject<Block> PSYCHEDELIC_MUSHROOM = BLOCKS.register("psychedelic_mushroom", ()->new PsychedelicMushroom(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_PINK)
        .strength(0,0)
        .sound(SoundType.CROP)
        .isRedstoneConductor((pos,getter,state)->false)
        .noCollission()
    ));

    public static final RegistryObject<Block> CORDYCEPS_FUNGUS = BLOCKS.register("cordyceps_fungus", ()->new CordycepsFungus(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_ORANGE)
        .strength(0,0)
        .sound(SoundType.CROP)
        .isRedstoneConductor((pos,getter,state)->false)
        .noOcclusion()
        .noCollission()
    ));

    //BUILDING BLOCKS START

    public static final RegistryObject<Block> LAB_BLOCK = BLOCKS.register("lab_block", ()->new Block(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_LIGHT_GRAY)
        .strength(3f,3f)
        .sound(SoundType.STONE)
        .requiresCorrectToolForDrops()
    ));

    public static final RegistryObject<Block> LAB_BLOCK_COLUMN = BLOCKS.register("lab_block_column", ()->new Block(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_LIGHT_GRAY)
        .strength(3f,3f)
        .sound(SoundType.STONE)
        .requiresCorrectToolForDrops()
    ));

    public static final RegistryObject<Block> CHISELED_LAB_BLOCK = BLOCKS.register("chiseled_lab_block", ()->new Block(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_LIGHT_GRAY)
        .strength(3f,3f)
        .sound(SoundType.STONE)
        .requiresCorrectToolForDrops()  
    ));

    public static final RegistryObject<Block> HEINEKEN_BOX = BLOCKS.register("heineken_box", ()->new HeinekenBox(BlockBehaviour.Properties.of()
        .mapColor(MapColor.COLOR_GREEN)
        .strength(3f,3f)
        .requiresCorrectToolForDrops()
        .sound(SoundType.MUD_BRICKS)
        .noOcclusion()
    ));

    //BUILDING BLOCKS END

    public static void register(IEventBus modBus){
        BLOCKS.register(modBus);
    }
}