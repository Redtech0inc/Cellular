package com.cellular.cellular;

import com.cellular.cellular.fungi.black_mold.BlackMoldItem;
import com.cellular.cellular.fungi.cordyceps_fungus.CordycepsFungusItem;
import com.cellular.cellular.fungi.psychedelic_mushroom.PsychedelicMushroomItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class AllDispenserBehaviors {
    public static void bootStrap(){
        DispenserBlock.registerBehavior(
            AllItems.BLACK_MOLD_PETRI_DISH.get(),
            new OptionalDispenseItemBehavior() {
                @Override
                protected ItemStack execute(BlockSource source, ItemStack stack) {
                    Level level = source.getLevel();
                    Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
                    BlockPos targetPos = source.getPos().relative(direction,2);

                    Vec3 hitVec = Vec3.atCenterOf(targetPos);

                    BlockHitResult hit = new BlockHitResult(
                        hitVec,
                        direction.getOpposite(), // face being clicked
                        targetPos,
                        false
                    );

                    AllItems.BLACK_MOLD_PETRI_DISH.get()
                    .useOn(new UseOnContext(level, null, null, stack, hit));

                    return stack;
                }
            }
        );

        DispenserBlock.registerBehavior(
            AllItems.PSYCHEDELIC_MUSHROOM_PETRI_DISH.get(),
            new OptionalDispenseItemBehavior() {
                protected ItemStack execute(BlockSource source, ItemStack stack) {
                    PsychedelicMushroomItem dish = (PsychedelicMushroomItem)AllItems.PSYCHEDELIC_MUSHROOM_PETRI_DISH.get();

                    Level level = source.getLevel();
                    Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
                    BlockPos targetPos = dish.canBeReplaced(level.getBlockState(source.getPos().relative(direction))) ? source.getPos().relative(direction) : source.getPos().relative(direction).below();

                    Vec3 hitVec = Vec3.atCenterOf(targetPos);

                    BlockHitResult hit = new BlockHitResult(
                        hitVec,
                        Direction.UP, // has to be down due to the way psychedelic mushrooms work
                        targetPos,
                        false
                    );

                    dish.useOn(new UseOnContext(level, null, null, stack, hit));

                    return stack;
                }
            }
        );

        DispenserBlock.registerBehavior(
            AllItems.CORDYCEPS_FUNGUS_PETRI_DISH.get(),
            new OptionalDispenseItemBehavior() {
                protected ItemStack execute(BlockSource source, ItemStack stack) {
                    CordycepsFungusItem dish = (CordycepsFungusItem)AllItems.CORDYCEPS_FUNGUS_PETRI_DISH.get();

                    Level level = source.getLevel();
                    Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
                    BlockPos targetPos = dish.canBeReplaced(level.getBlockState(source.getPos().relative(direction))) ? source.getPos().relative(direction) : source.getPos().relative(direction).below();

                    Vec3 hitVec = Vec3.atCenterOf(targetPos);

                    BlockHitResult hit = new BlockHitResult(
                        hitVec,
                        Direction.UP, // has to be down due to the way psychedelic mushrooms work (i just copied both behaviors)
                        targetPos,
                        false
                    );

                    dish.useOn(new UseOnContext(level, null, null, stack, hit));

                    return stack;  
                }
            }
        );
    }
}
