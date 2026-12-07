package com.cellular.cellular.helpers;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.Nullable;

import org.joml.Vector3f;

import com.cellular.cellular.Config;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * This Class keeps all helper methods that interact with the level or read data from it
 * 
 * @see net.minecraft.world.level.Level Level
 */
public class LevelHandler {
    /** @hidden */
    public static final ParticleOptions BLOCK_FRAME_PARTICLES = new DustParticleOptions(
        new Vector3f(1.0F,0.0F,0.0F),
        1.0F
    );

    private LevelHandler(){}

    //<==========================ITEM ENTITY HANDLING==========================>
    
    /**
     * This is method allows you to spawn a item stack in the world at a certain {@code BlockPos}
     * @param level level where the {@code ItemEntity} should spawn
     * @param pos the position to spawn it at
     * @param stack the ItemsStack to spawn
     * 
     * @see net.minecraft.core.BlockPos BlockPos
     * @see net.minecraft.world.item.ItemStack ItemStack
     */
    public static void spawnItemStack(Level level, BlockPos pos, ItemStack stack) {
        if (level.isClientSide) return;
        if(stack.isEmpty()) return;

        spawnItemStack(level, new Vec3(pos.getX(), pos.getY(), pos.getZ()), stack, 0.5);
    }

    /**
     * This method allows for the spawning of a singular item given the item Object
     * @param level the level to spawn the ItemEntity in
     * @param pos the BlockPosition to spawn it on
     * @param item the Item you want to spawn (count: 1)
     * 
     * @see net.minecraft.core.BlockPos BlockPos
     * @see net.minecraft.world.item.Item Item
     * @see net.minecraft.world.item.Items Items
     */
    public static void spawnItem(Level level, BlockPos pos, Item item) {
        if (level.isClientSide) return;
        ItemStack stack = new ItemStack(item);

        spawnItemStack(level, new Vec3(pos.getX(), pos.getY(), pos.getZ()), stack, 0.5);
    }

    /**
     * This method is the same as the other SpawnItem method except it allows top define a item count
     * @param level the level to spawn the ItemEntity in
     * @param pos the BlockPosition to spawn it on
     * @param item the Item you want to spawn
     * @param count the amount of items that should be spawned
     * 
     * @see net.minecraft.core.BlockPos BlockPos
     * @see net.minecraft.world.item.Item Item
     * @see net.minecraft.world.item.Items Items
     */
    public static void spawnItem(Level level, BlockPos pos, Item item, int count) {
        if (level.isClientSide) return;
        ItemStack stack = new ItemStack(item);
        stack.setCount(count);

        spawnItemStack(level, new Vec3(pos.getX(), pos.getY(), pos.getZ()), stack, 0.5);
    }

    /**
     * This is method allows you to spawn a item stack in the world at a certain position. This can be useful to spawn itemStacks at entities location (in that case give it a offset of about 0.5)
     * @param level level where the {@code ItemEntity} should spawn
     * @param pos the position to spawn it at
     * @param stack the ItemsStack to spawn
     * @param offset a double by how much the vector should be offset
     *
     * @see net.minecraft.world.phys.Vec3 Vec3
     * @see net.minecraft.world.item.ItemStack ItemStack
    */
    public static void spawnItemStack(Level level, Vec3 pos, ItemStack stack, double offset){
        if(level.isClientSide) return;
        if(stack.isEmpty()) return;

        ItemEntity itemStack = new ItemEntity(
            level,
            pos.x + offset,
            pos.y + offset,
            pos.z + offset,
            stack.copy()
        );

        itemStack.setDefaultPickUpDelay();
        level.addFreshEntity(itemStack);
    }

    /**
     * This method is almost exactly the same as the other spawnItemStack methods but it takes exactly the position given with no offset applied
     * @param level level where the {@code ItemEntity} should spawn
     * @param pos the position to spawn it at
     * @param stack the ItemsStack to spawn
     * 
     * @see net.minecraft.world.phys.Vec3 Vec3
     * @see net.minecraft.world.item.ItemStack ItemStack
     */
    public static void spawnItemStack(Level level, Vec3 pos, ItemStack stack){
        if(level.isClientSide) return;
        if(stack.isEmpty()) return;

        ItemEntity itemStack = new ItemEntity(
            level,
            pos.x,
            pos.y,
            pos.z,
            stack.copy()
        );

        itemStack.setDefaultPickUpDelay();
        level.addFreshEntity(itemStack);
    }

    public static List<Entity> getEntitiesInRadius(Level level ,BlockPos pos, double radius, @Nullable Entity excludedEntity){
        return getEntitiesInRadius(level, new Vec3(pos.getX(), pos.getY(), pos.getZ()), radius, excludedEntity);
    }

    public static List<Entity> getEntitiesInRadius(Level level ,Vec3 pos, double radius, @Nullable Entity excludedEntity){
        AABB box = new AABB(
            pos.subtract(radius, radius, radius),
            pos.add(radius, radius, radius)
        );

        return level.getEntities(excludedEntity, box);
    }

    public static List<LivingEntity> getLivingEntitiesInRadius(Level level ,BlockPos pos, double radius, @Nullable Entity excludedEntity){
        return getLivingEntitiesInRadius(level, new Vec3(pos.getX(), pos.getY(), pos.getZ()), radius, excludedEntity);
    }

    public static List<LivingEntity> getLivingEntitiesInRadius(Level level ,Vec3 pos, double radius, @Nullable Entity excludedEntity){
        AABB box = new AABB(
            pos.subtract(radius, radius, radius),
            pos.add(radius, radius, radius)
        );

        return level.getEntities(excludedEntity, box).stream()
            .map(e->{
                if (e instanceof LivingEntity le) return le;
                return null; 
            })
            .filter(e->e != null)
            .toList()
        ;
    }

    //DFS -> Depth First Search
    /**
     * This is a Depth First Search algorithm to get all blocks around a position (the starting position excluded)
     * @param level the level in which to search
     * @param startPos the position from which to start searching
     * @return a set of all unique Block Position in the radius of 1
     * 
     * @see java.util.Set Set
     * @see net.minecraft.core.BlockPos BlockPos
     */
    public static Set<BlockPos> getAdjacentDFS(Level level, BlockPos startPos){
        return getAdjacentDFS(level, startPos, 1);
    }

    /**
     * This is the same as the other getAdjacentDFS method except you can tell it the radius in which to search
     * @param level the level in which to search
     * @param startPos the position from which to start searching
     * @param expand the radius in which to search
     * @return a set of all unique Block Position in the given radius
     * 
     * @see java.util.Set Set
     * @see net.minecraft.core.BlockPos BlockPos 
     */
    public static Set<BlockPos> getAdjacentDFS(Level level, BlockPos startPos, int expand){
        expand = Math.max(expand,1);
        Set<BlockPos> output = new HashSet<>();
        
        getAdjacentDFS(level, startPos, startPos, expand, output);

        if(!level.isClientSide() && Config.SHOW_DFS.get()){
            if(level.getNearestPlayer(startPos.getX(), startPos.getY(), startPos.getZ(), 15.0D, false) != null){
                new BlockVertexStorage(output).drawVertices(
                    (ServerLevel)level,
                    BLOCK_FRAME_PARTICLES,
                    1
                );
            }
        }

        return output;
    }

    //method reserved for recursive calling only
    private static void getAdjacentDFS(Level level, BlockPos startPos, BlockPos seedPos, int expand, Set<BlockPos> storage){
        if(expand == 0) return;
        for(Direction direction : Direction.values()){
            BlockPos pos = startPos.relative(direction);

            /*make sure that the blockPos ordering this search isn't on the list
            (since they prob. already know their block state(i use this as an example as this is my use case))*/
            if(pos.equals(seedPos)) continue;
            if(!level.isInWorldBounds(pos)) continue;

            if(storage.add(pos)) getAdjacentDFS(level, pos, seedPos, expand-1, storage);
        }
    }

    public static void drawParticleRay(ServerLevel level, Vec3 start, Vec3 end, ParticleOptions particles, int count, int resolution){
        if(resolution < 1) throw new IllegalArgumentException("resolution can not be lower than or equal to 0");

        double length = start.distanceTo(end);
        double stepSize = length/resolution;
        Vec3 direction = end.subtract(start).normalize();

        for (double d = 0; d <= length; d += stepSize) {
            Vec3 pos = start.add(direction.scale(d));

            level.sendParticles(
                particles, //particles
                pos.x, pos.y, pos.z, //position (x,y,z)
                count, //count
                0, 0, 0, //spread (x,y,z)
                0 //speed
            );
        }
    }

    public static void drawParticleRay(ServerLevel level, Vec3 start, Vec3 end, double stepSize, ParticleOptions particles, int count){
        if(stepSize <= 0) throw new IllegalArgumentException("stepSize can not be lower than or equal to 0");

        double length = start.distanceTo(end);
        Vec3 direction = end.subtract(start).normalize();

        for (double d = 0; d <= length; d += stepSize) {
            Vec3 pos = start.add(direction.scale(d));

            level.sendParticles(
                particles, //particles
                pos.x, pos.y, pos.z, //position (x,y,z)
                count, //count
                0, 0, 0, //spread (x,y,z)
                0 //speed
            );
        }
    }
    /*
    public static boolean multiRayCastGapFinder(Level level, Vec3 start, Vec3 end, int range, double stepSize, ClipContext.Block block, ClipContext.Fluid fluid, @Nullable Entity entity){
        BlockHitResult baseResult = level.clip(new ClipContext(
            start, 
            end, 
            block,
            fluid,
            entity
        ));

        if(baseResult.getType().equals(HitResult.Type.MISS)) return true;

        Vec3i baseResultNormals = baseResult.getDirection().getNormal();

        for(double i = stepSize; i <= range; i+=stepSize){
            if(baseResult.getDirection().equals(Direction))
            ClipContext ctx = new ClipContext(
                start.add(),
                end,
                block,
                fluid,
                entity
            );
        }

        return false;
    }*/
}
