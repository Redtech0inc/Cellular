package com.cellular.cellular.fungi.color_mushroom;

import com.cellular.cellular.AllItems;
import com.cellular.cellular.AllRecipeSerializers;

import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

public class ColorMushroomCrafting extends CustomRecipe {

    public ColorMushroomCrafting(ResourceLocation id, CraftingBookCategory category){
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer inv, Level level) {

        boolean hasDish = false;
        boolean hasDye = false;

        for (int i = 0; i < inv.getContainerSize(); i++) {

            ItemStack stack = inv.getItem(i);

            if (stack.isEmpty()) continue;

            if (stack.is(AllItems.COLOR_MUSHROOM_PETRI_DISH.get())) {
                if (hasDish) return false; // multiple dishes not allowed
                hasDish = true;
            } else if (stack.getItem() instanceof DyeItem) {
                if(hasDye) return false; //multiple dyes not allowed
                hasDye = true;
            } else {
                return false; // any other item = invalid recipe
            }
        }
        return hasDish && hasDye;
    }

    @Override
    public ItemStack assemble(CraftingContainer inv, RegistryAccess access) {
        
        ItemStack dish = ItemStack.EMPTY;

        //List<Integer> dyeColor = new ArrayList<>();

        Integer color = null;
        String name = null;
        Item usedDye = null;

        for(int i = 0; i < inv.getContainerSize(); i++){
            ItemStack stack = inv.getItem(i);

            if(stack.is(AllItems.COLOR_MUSHROOM_PETRI_DISH.get())){
                dish = stack.copy();
            }

            if(stack.getItem() instanceof DyeItem dye){
                DyeColor dyeColor = dye.getDyeColor();
                color = dyeColor.getTextColor();
                name = dyeColor.getName();
                usedDye = dye;
            }
        }

        if(dish.isEmpty() || color == null) return ItemStack.EMPTY;

        CompoundTag tag = dish.getOrCreateTag();
        tag.putInt("Color", color);
        tag.putString("ColorName", name);
        tag.putString("GrowItem", ForgeRegistries.ITEMS.getKey(usedDye).toString());
        tag.putLong("CreationTime", System.currentTimeMillis());
        dish.setTag(tag);

        return dish;
    }


    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return AllRecipeSerializers.COLOR_MUSHROOM_CRAFTING.get();
    }

    /*public static int blendColors(Collection<Integer> colors) {

        int r = 0;
        int g = 0;
        int b = 0;

        int count = colors.size();

        for (int color : colors) {
            r += (color >> 16) & 255;
            g += (color >> 8) & 255;
            b += color & 255;
        }

        r /= count;
        g /= count;
        b /= count;

        return (r << 16) | (g << 8) | b;
    }*/
}