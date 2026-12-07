package com.cellular.cellular.bacteria;

import java.util.List;

import com.cellular.cellular.AllItems;
import com.cellular.cellular.AllRecipeSerializers;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.helpers.SyringeItem;

import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class BacteriaSyringeRecipe extends CustomRecipe {

    public BacteriaSyringeRecipe(ResourceLocation id, CraftingBookCategory category){
        super(id, category);
    }
    
    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width*height >= 2;
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        final Item BACTERIA_PETRI_DISH = AllItems.BACTERIA_PETRI_DISH.get();
        final Item BLOOD_SYRINGE = AllItems.BLOOD_SYRINGE.get();

        boolean hasBacteria = false;
        boolean hasSyringe = false;

        for(int i=0;i<container.getContainerSize();i++){
            ItemStack stack = container.getItem(i);
            Item item = stack.getItem();

            if(item.equals(BACTERIA_PETRI_DISH)){
                if(hasBacteria) return false;
                ListTag listTag = SyringeItem.getDiseaseListTagOrNull(stack);
                if(listTag == null || listTag.isEmpty()) return false; //no disease can't make a infected syringe with that
                hasBacteria = true;
            }else if(item.equals(BLOOD_SYRINGE)){
                if(hasSyringe) return false;
                hasSyringe = true;
            }
        }

        return hasBacteria && hasSyringe;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess access) {
        ItemStack output = null;

        List<Disease> diseases = List.of();

        final Item BACTERIA_PETRI_DISH = AllItems.BACTERIA_PETRI_DISH.get();
        final Item BLOOD_SYRINGE = AllItems.BLOOD_SYRINGE.get();

        boolean hasBacteria = false;
        boolean hasSyringe = false;

        for(int i=0;i<container.getContainerSize();i++){
            ItemStack stack = container.getItem(i);
            Item item = stack.getItem();

            if(item.equals(BACTERIA_PETRI_DISH)){
                diseases = SyringeItem.getDiseaseList(stack);
                if(diseases == null) return ItemStack.EMPTY;
                hasBacteria = true;
            }else if(item.equals(BLOOD_SYRINGE)){
                output = stack.copy();
                hasSyringe = true;
            }
            if(hasSyringe && hasBacteria) break;
        }
        if(output == null) return ItemStack.EMPTY; //how?

        SyringeItem.addAllDiseases(output, diseases);

        return output;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return AllRecipeSerializers.BACTERIA_SYRINGE_RECIPE.get();
    }
}