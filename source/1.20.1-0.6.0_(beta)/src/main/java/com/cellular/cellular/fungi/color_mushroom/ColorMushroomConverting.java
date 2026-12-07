package com.cellular.cellular.fungi.color_mushroom;

import com.cellular.cellular.AllItems;
import com.cellular.cellular.AllRecipeSerializers;
import com.cellular.cellular.Config;

import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

public class ColorMushroomConverting extends CustomRecipe {
    public static final int PRODUCTION_RATE = Config.COLOR_MUSHROOM_PRODUCTION_RATE.get();
    public static final int MAX_PRODUCTION = Config.COLOR_MUSHROOM_MAX_PRODUCTION_AMOUNT.get();
    
    public ColorMushroomConverting(ResourceLocation id, CraftingBookCategory category){
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer inv, Level level) {
        
        boolean hasDish = false;

        for(int i=0; i < inv.getContainerSize(); i++){
            ItemStack itemStack = inv.getItem(i);
            if(itemStack.isEmpty()) continue;

            if(itemStack.is(AllItems.COLOR_MUSHROOM_PETRI_DISH.get())){
                if(hasDish) return false;
                CompoundTag tag = itemStack.getTag();
                if(tag == null) return false;

                if(!(tag.contains("GrowItem") && tag.contains("CreationTime"))) return false;

                hasDish = true;
            }else return false;
        }
        return hasDish;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width != 0 && height != 0;
    }

    @Override
    public ItemStack assemble(CraftingContainer inv, RegistryAccess access) {

        ItemStack dish = ItemStack.EMPTY;
        ItemStack output = ItemStack.EMPTY;

        for(int i=0; i < inv.getContainerSize(); i++){
            ItemStack itemStack = inv.getItem(i);

            if(itemStack.is(AllItems.COLOR_MUSHROOM_PETRI_DISH.get())){
                dish = itemStack.copy();
                break; //you can break here as the matches method only passes if 1 dish is in te crating table (not more not less)
            }
        }

        CompoundTag tag = dish.getTag(); //tag can't be null otherwise matches function returns false
        Long creationTime = tag.getLong("CreationTime");

        ResourceLocation location = ResourceLocation.tryParse(tag.getString("GrowItem"));
        if(location == null) return resetDish(dish).copy();
        Item item = ForgeRegistries.ITEMS.getValue(location);
        if(item == null) return resetDish(dish).copy();
        
        int amount = calculateProducedItems(creationTime);

        return new ItemStack(item,amount);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return AllRecipeSerializers.COLOR_MUSHROOM_CONVERTING.get();
    }

    private ItemStack resetDish(ItemStack dish){
        CompoundTag tag = dish.getTag();
        if(tag == null) return dish;

        tag.remove("GrowItem");
        tag.remove("CreationTime");
        tag.remove("Color");
        tag.remove("ColorName");

        dish.setTag(tag);

        return dish;
    }

    public static int calculateProducedItems(Long creationTime){
        int amount = Math.max(0,(int)((System.currentTimeMillis()-creationTime)/PRODUCTION_RATE));
        return Math.min(amount, MAX_PRODUCTION);
    }
}
