package com.cellular.cellular.essentials;

import java.util.Random;
import java.util.function.Supplier;

import com.cellular.cellular.AllItems;
import com.cellular.cellular.helpers.LevelHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.RedstoneWallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class HeinekenBox extends Block{

    private static final Random RANDOM = new Random();
    private static final VoxelShape collision = new Supplier<VoxelShape>() {
        public VoxelShape get() {
            int[] points = new int[6];

            points[0] = RANDOM.nextInt(9);
            points[1] = RANDOM.nextInt(9);
            points[2] = RANDOM.nextInt(9);

            points[3] = Math.max(Math.min(points[0]+RANDOM.nextInt(17),16),points[0]+1);
            points[4] = Math.max(Math.min(points[1]+RANDOM.nextInt(17),16),points[0]+1);
            points[5] = Math.max(Math.min(points[2]+RANDOM.nextInt(17),16),points[0]+1);

            return Block.box(points[0], points[1], points[2], points[3], points[4], points[5]);
        };
    }.get();
        

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public HeinekenBox(Properties args){
        super(args);
        registerDefaultState(
            stateDefinition.any().setValue(POWERED, false)
        );
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return collision;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (level.isClientSide) return;
        
        boolean powered = hasSignal(level, pos, state);
        
        if(state.getValue(POWERED) != powered){
            level.setBlock(pos, state.setValue(POWERED, powered), UPDATE_ALL);
        }

        if(powered){
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if(state.getValue(POWERED)) {
            if(random.nextDouble() < 0.000000167336011) LevelHandler.spawnItem(level, pos, AllItems.GOLDEN_HEINEKEN.get());
            else LevelHandler.spawnItem(level, pos, AllItems.HEINEKEN.get());
            level.scheduleTick(pos, this, 1);
        }
    }

    private boolean hasSignal(Level level, BlockPos pos, BlockState state){
        for(Direction dir : Direction.values()){
            //if(dir.equals(state.getValue(FACING))) continue;
            //TestMod.LOGGER.info("checking direction: "+dir.getName());
            BlockPos dirPos = pos.relative(dir);
            BlockState dirState = level.getBlockState(dirPos);
            if(dirState.getBlock() instanceof RedstoneTorchBlock || dirState.getBlock() instanceof RedstoneWallTorchBlock){
                //TestMod.LOGGER.info("checking");
                return dirState.getValue(RedstoneTorchBlock.LIT);
            }

            if(level.getSignal(dirPos,dir)>0 || (level.hasNeighborSignal(pos) && dirState.isRedstoneConductor(level, dirPos))) {
                return true;
            }
        }
        //TestMod.LOGGER.info("returned false");
        return false;
    }
}
