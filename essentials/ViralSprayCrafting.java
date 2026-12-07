package com.cellular.cellular.essentials;

import java.util.List;

import com.cellular.cellular.AllItems;
import com.cellular.cellular.AllRecipeSerializers;
import com.cellular.cellular.Cellular;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseType;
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

public class ViralSprayCrafting extends CustomRecipe {

    private static final List<DiseaseType> blockedTypes = List.of();
    
    public ViralSprayCrafting(ResourceLocation id, CraftingBookCategory category){
        super(id, category);
    }

    public static void addBlockedDiseaseType(DiseaseType type){
        if (blockedTypes.contains(type)){
            Cellular.LOGGER.warn("attempted to add a disease type twice to the blocked disease types of a viral spray");
            return;
        }
        blockedTypes.add(type);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width*height >= 2;
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        final Item EMPTY_SPRAY = AllItems.EMPTY_SPRAY.get();
        final Item VIRAL_SPRAY = AllItems.VIRAL_SPRAY.get();

        boolean hasSpray = false;
        boolean hasTestTube = false;

        //Cellular.LOGGER.info("1:{}, 2:{}",hasSpray,hasTestTube);

        for(int i=0;i<container.getContainerSize();i++){
            ItemStack stack = container.getItem(i);
            Item item = stack.getItem();

            if(item.equals(EMPTY_SPRAY) || item.equals(VIRAL_SPRAY)){
                if(hasSpray) return false;
                hasSpray = true;
            }else if(item instanceof BloodTestTube){
                if(hasTestTube) return false;
                ListTag diseaseList = SyringeItem.getDiseaseListTagOrNull(stack);
                if(diseaseList == null || diseaseList.isEmpty()) return false;
                hasTestTube = true;
            }
            //Cellular.LOGGER.info("1:{}, 2:{}",hasSpray,hasTestTube);
        }

        return hasSpray && hasTestTube;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        ItemStack output = null;

        List<Disease> diseases = List.of();

        final Item EMPTY_SPRAY = AllItems.EMPTY_SPRAY.get();
        final Item VIRAL_SPRAY = AllItems.VIRAL_SPRAY.get();

        boolean hasSpray = false;
        boolean hasTestTube = false;

        //Cellular.LOGGER.info("scanning");
        for(int i=0;i<container.getContainerSize();i++){
            ItemStack stack = container.getItem(i);
            Item item = stack.getItem();

            if(item.equals(EMPTY_SPRAY)){
                output = new ItemStack(VIRAL_SPRAY);
                hasSpray = true;
            }else if(item.equals(VIRAL_SPRAY)){
                output = stack.copy();
                hasSpray = true;
            }else if(item instanceof BloodTestTube){
                diseases = SyringeItem.getDiseaseList(stack);
                hasTestTube = true;
            }
            if(hasTestTube && hasSpray) break;
        }
        if(output == null) return ItemStack.EMPTY; //how?

        diseases = diseases.stream().filter(d->!blockedTypes.contains(d.getType())).toList();

        SyringeItem.addAllDiseases(output, diseases);

        return output;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return AllRecipeSerializers.VIRAL_SPRAY_RECIPE.get();
    }
}
