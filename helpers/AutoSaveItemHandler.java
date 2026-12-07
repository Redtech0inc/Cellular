package com.cellular.cellular.helpers;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.ItemStackHandler;

public class AutoSaveItemHandler extends ItemStackHandler{

    private final BlockEntity be;

    public AutoSaveItemHandler(BlockEntity be){
        super();
        this.be = be;
    }

    public AutoSaveItemHandler(BlockEntity be, int size){
        super(size);
        this.be = be;
    }

    public AutoSaveItemHandler(BlockEntity be, NonNullList<ItemStack> items){
        super(items);
        this.be = be;
    }

    @Override
    protected void onContentsChanged(int slot) {
        be.setChanged();
    }
}