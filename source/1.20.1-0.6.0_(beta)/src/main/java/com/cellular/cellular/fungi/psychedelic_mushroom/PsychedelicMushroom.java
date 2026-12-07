package com.cellular.cellular.fungi.psychedelic_mushroom;

import java.util.List;

import org.joml.Vector3f;

import com.cellular.cellular.AllMobEffects;
import com.cellular.cellular.helpers.LevelHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PsychedelicMushroom extends Block {
    
    public PsychedelicMushroom(Properties args){
        super(args);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext ctx) {
        return Block.box(5, 0, 5, 11, 8, 11);
    }

    @Override
    public void onPlace(BlockState previousState, Level level, BlockPos pos, BlockState state, boolean idk) {
        level.scheduleTick(pos, this, 5);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if(!PsychedelicMushroomItem.isSupported(level.getBlockState(pos.relative(Direction.DOWN)))) level.destroyBlock(pos, false);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.sendParticles(
            new DustParticleOptions(
                new Vector3f(
                    random.nextFloat(),
                    random.nextFloat(),
                    random.nextFloat()
                ),
                1
            ),
            pos.getX(), pos.getY(), pos.getZ(),
            1, //count
            2,2,2, //spread
            0.2 //speed
        );

        if(random.nextFloat() < 0.1){
            List<Entity> entities = LevelHandler.getEntitiesInRadius(level, pos, 4, null);
            
            MobEffect effect = AllMobEffects.PSYCHIC_PERCEPTION.get();
            for(Entity entity : entities){
                if(!(entity instanceof Player player)) continue;
                MobEffectInstance instance = player.getEffect(effect);
                if(instance == null){
                    player.addEffect(new MobEffectInstance(effect, 300, 2,false,false,true));
                }else{
                    player.addEffect(new MobEffectInstance(effect, 150*(instance.getAmplifier()+1), Math.min(instance.getAmplifier()+1,9),false,false,true));
                }
            }
        }

        level.scheduleTick(pos, this, 5);
    }
}
