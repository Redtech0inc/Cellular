package com.cellular.cellular.fungi.black_mold;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import com.cellular.cellular.AllBlocks;
import com.cellular.cellular.AllMobEffects;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;
import com.cellular.cellular.helpers.LevelHandler;

import com.google.common.collect.Maps;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.MultifaceSpreader;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class BlackMold extends MultifaceBlock {

    //public static final int BLOCK_FRAME_RESOLUTION = 10;

    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty WEST = BooleanProperty.create("west");
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");

    //! reverse map so that direction from the mold blocks stand point = cover that face
    private static final Map<Direction,BooleanProperty> DIRECTION_MAP = Util.make(Maps.newEnumMap(Direction.class),(map)->{
        map.put(Direction.NORTH, SOUTH);
        map.put(Direction.SOUTH, NORTH);
        map.put(Direction.WEST, EAST);
        map.put(Direction.EAST, WEST);
        map.put(Direction.UP, DOWN);
        map.put(Direction.DOWN, UP);
    });

    private final List<Predicate<BlockState>> destroyableBlocksCheckList = new ArrayList<>();
    private final MultifaceSpreader SPREADER = new MultifaceSpreader(new MultifaceSpreader.DefaultSpreaderConfig(this));

    public BlackMold(Properties args){
        super(args);
        addDestroyableBlockCheck((state)->state.is(BlockTags.PLANKS));
        addDestroyableBlockCheck((state)->state.is(BlockTags.LOGS));
        addDestroyableBlockCheck((state)->state.is(BlockTags.LEAVES));
        addDestroyableBlockCheck((state)->state.is(BlockTags.WOOL));
        addDestroyableBlockCheck((state)->state.is(Blocks.MOSS_BLOCK));
        addDestroyableBlockCheck((state)->state.is(Blocks.BAMBOO_PLANKS) || state.is(Blocks.BAMBOO_MOSAIC) || state.is(Blocks.STRIPPED_BAMBOO_BLOCK));
        addDestroyableBlockCheck((state)->state.is(Blocks.BOOKSHELF) || state.is(Blocks.CHISELED_BOOKSHELF));
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(NORTH, SOUTH, EAST, WEST, UP, DOWN);
    }

    @Override
    public MultifaceSpreader getSpreader() {
        return SPREADER;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState previousState, boolean animation) {
        level.scheduleTick(pos, this, 10);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        SPREADER.spreadFromRandomFaceTowardRandomDirection(state, level, pos, random);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if(random.nextFloat() < 0.25){
            //Cellular.LOGGER.info("mold at {} attempting to spread",pos);
            spread(level, pos, state, random);
        }
        level.scheduleTick(pos, this, 10);
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return false;
    }

    @Override
    public boolean isCollisionShapeFullBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return false;
    }

    public void addDestroyableBlockCheck(Predicate<BlockState> check){
        if(destroyableBlocksCheckList.contains(check)) return;
        destroyableBlocksCheckList.add(check);
    }

    //TODO: add some way to remove predicates from the checklist and maybe analyze if equals function for predicates is general enough

    public List<Predicate<BlockState>> getDestroyableBlocksCheckList(){
        return List.copyOf(destroyableBlocksCheckList);
    }

    public boolean isDestroyable(BlockState state){
        return destroyableBlocksCheckList.stream().anyMatch(p -> p.test(state));
    }

    private void spread(ServerLevel level, BlockPos pos, BlockState state, RandomSource random){
        Set<BlockPos> positionsToCheck = LevelHandler.getAdjacentDFS(level, pos, 2);
        for(BlockPos checkPos : positionsToCheck){
            if(random.nextFloat() >= 0.25) continue; //make it a bit more chance driven to not be all to computer made

            BlockState checkState = level.getBlockState(checkPos);
            if (checkState.is(Blocks.AIR)) continue;

            if(isDestroyable(checkState)) { //spread onto as may faces as possible of that block (simulate the entire block being infested)
                for(Direction direction : Direction.values()){
                    BlockPos relPos = checkPos.relative(direction);
                    BlockState relState = level.getBlockState(relPos);

                    BlockState base = null;
                    if(relState.is(Blocks.AIR) || relState.is(Blocks.SNOW)) {
                        base = AllBlocks.BLACK_MOLD.get().defaultBlockState();
                    }else if(relState.is(AllBlocks.BLACK_MOLD.get())){
                        base = relState;
                    }

                    if(base != null) {
                        //Cellular.LOGGER.info("Spread from {} to {}",pos.toShortString(),relPos.toShortString());
                        level.setBlock(
                            relPos,
                            getWithDirectionModified(base, direction, false),
                            UPDATE_ALL
                        );
                    }
                }
            }
        }
        
        if(random.nextFloat() < 0.05) handleBlockDestroying(level, pos, state);
    }

    public BlockState getWithDirectionModified(BlockState base, Direction direction){
        if(!base.getBlock().equals(this)) return base;
        BooleanProperty toBeModified = DIRECTION_MAP.get(direction);
        return toBeModified == null ? base : base.cycle(toBeModified);
    }

    public BlockState getWithDirectionModified(BlockState base, Direction direction, boolean remove){
        if(!base.getBlock().equals(this)) return base;
        BooleanProperty toBeModified = DIRECTION_MAP.get(direction);
        return toBeModified == null ? base : base.setValue(toBeModified, !remove);
    }

    private boolean isEmpty(BlockState state){
        return !(
            state.getValue(NORTH) ||
            state.getValue(SOUTH) ||
            state.getValue(WEST) ||
            state.getValue(EAST) ||
            state.getValue(UP) ||
            state.getValue(DOWN)
        );
    }

    private void handleBlockDestroying(ServerLevel level, BlockPos pos, BlockState state){
        boolean hasDestroyableSurface = false;
        for(Direction direction : Direction.values()){
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighborPos);

            if(!isDestroyable(neighborState)) continue;

            hasDestroyableSurface = true;

            BooleanProperty property = DIRECTION_MAP.get(direction.getOpposite()); //reverse here as we're looking from the mold's perspective

            if(property != null && state.getValue(property)){
                state = state.setValue(property, false);
                level.setBlock(pos, state, UPDATE_ALL); //! has to be here other wise the Air Block destroys the mold block on it's face
                damageEntities(level, pos);
                level.setBlock(neighborPos,Blocks.AIR.defaultBlockState(),UPDATE_ALL);
                //Cellular.LOGGER.info("BlackMold: Destroyed block at {}",neighborPos.toShortString());
            }
        }
        if(isEmpty(state) || !hasDestroyableSurface){
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), UPDATE_ALL);
        }
    }

    private void damageEntities(Level level, BlockPos pos){
        if(level.isClientSide) return;

        if(level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), 25.0D, false) != null){ //don't show when to far away (saves rendering capacity)
            ((ServerLevel)level).sendParticles(
                ParticleTypes.SMOKE,
                pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5,
                32, //count
                2.5,2.5,2.5, //spread
                0.01 //speed
            );
        }

        List<Entity> entities = LevelHandler.getEntitiesInRadius(level, pos, 5.0D, null);

        for(Entity entity : entities){
            if(!(entity instanceof LivingEntity livingEntity)) continue;
            if(!DiseaseTracker.isEntityInfectable(livingEntity)) continue;
            MobEffect BlackMoldSpores = AllMobEffects.BLACK_MOLD_SPORES.get();
            MobEffectInstance mei = livingEntity.getEffect(BlackMoldSpores);
            if(mei == null){
                livingEntity.addEffect(new MobEffectInstance(BlackMoldSpores,240,0,false,false,true));
            }else{
                int amplifier = Math.min(mei.getAmplifier() + 1, 255);
                livingEntity.addEffect(new MobEffectInstance(BlackMoldSpores,240,amplifier,false,false,true));
            }
        }
    }
}