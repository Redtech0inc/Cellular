package com.cellular.cellular.helpers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import javax.annotation.Nullable;

import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public class SyringeItem extends Item {

    public static final String DISEASE_LIST_TAG = "Diseases";

    private final Function<UseContext,ItemStack> useFunction;

    /**
     * 
     * @param args the properties of this item (just like any other forge item)
     * @param useFunction the lambda that executes whenever this item is used
     */
    public SyringeItem(Properties args, Function<UseContext,ItemStack> useFunction){
        super(args);
        this.useFunction = useFunction;
    }

    /** @hidden */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack result = useFunction.apply(new UseContext(level, player, stack, false));
        if(stack.equals(result)) return InteractionResultHolder.pass(stack);
        if(player.isCreative()){
            if(!player.getInventory().add(result)) player.drop(result, false);
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.consume(result);
    }

    /**
     * This method allows you to get the useFunction attached to this item
     * @return the lambda that is executed inside the {@link net.minecraft.world.item.Item#use(Level, Player, InteractionHand) use(Level, Player, InteractionHand)} method
     */
    public Function<UseContext, ItemStack> getUseFunction() {
        return useFunction;
    }

    /**
     * This method allows you to get the entity that should be targeted by the syringe in the given context
     * @param ctx the context of the usage 
     * @return the entity or {@code null} if there was no target entity found
     */
    @Nullable
    public static LivingEntity getTargetEntity(UseContext ctx, boolean canTargetVillager){
        if(ctx.isClientSide()) return null;
        if(!(ctx.user() instanceof Player player)) return null; //only players can use syringes

        EntityHitResult result = ctx.getEntityUserIsLookingAt(player.getBlockReach());
        if(player.isCrouching()){
            if(canTargetVillager && result != null && result.getEntity().getType().equals(EntityType.VILLAGER)) return (LivingEntity)result.getEntity();
            else return player;
        }

        if(result == null) return null;

        Entity entity = result.getEntity();
        if(!(entity instanceof LivingEntity livingEntity)) return null;
        if(!livingEntity.isAlive()) return null; //can't poke a dead mob

        /*I know that this has nothing to do with the DiseaseTracker but this automatically excludes all entities
        who are considered LivingEntities but do not have biology or blood*/
        if(!DiseaseTracker.isEntityInfectable(livingEntity)) return null;
        
        return livingEntity;
    }

    public static void addDisease(ItemStack stack, Disease disease){
        CompoundTag diseaseTag = disease.save(new CompoundTag());

        CompoundTag tag = stack.getOrCreateTag();
        ListTag diseases = getDiseaseListTagOrNull(tag);

        if(diseases == null){
            ListTag input = new ListTag();
            input.add(diseaseTag);
            tag.put(DISEASE_LIST_TAG, input);
            stack.setTag(tag);
            return;
        }

        if(diseases.contains(diseaseTag)) return;
        diseases.add(diseaseTag);

        tag.put(DISEASE_LIST_TAG, diseases);
        stack.setTag(tag);
    }

    public static void addAllDiseases(ItemStack stack, List<Disease> diseases){
        diseases = new ArrayList<>(diseases); //just to make sure no concurrentModificationException

        CompoundTag tag = stack.getOrCreateTag();
        ListTag diseasesTag = getDiseaseListTagOrNull(tag);

        if(diseasesTag == null){
            ListTag input = new ListTag();
            
            for(Disease disease : diseases){
                CompoundTag diseaseTag = disease.save(new CompoundTag());
                if(input.contains(diseaseTag)) continue;
                input.add(diseaseTag);
            }

            tag.put(DISEASE_LIST_TAG, input);
            stack.setTag(tag);
            return;
        }

        for(Disease disease : diseases){
            CompoundTag diseaseTag = disease.save(new CompoundTag());
            if(diseasesTag.contains(diseaseTag)) continue;
            diseasesTag.add(diseaseTag);
        }

        tag.put(DISEASE_LIST_TAG, diseasesTag);
        stack.setTag(tag);
    }

    public static void addAllDiseases(ItemStack stack, ListTag diseases){
        diseases = diseases.copy();

        CompoundTag tag = stack.getOrCreateTag();
        ListTag diseasesTag = getDiseaseListTagOrNull(tag);

        if(diseasesTag == null){
            ListTag input = new ListTag();
            
            diseases.stream().distinct().forEach(rawTag->{
                if(!(rawTag instanceof CompoundTag diseaseTag)) return;
                //if(input.contains(diseaseTag)) return; can't be duplicate cause of .distinct()

                input.add(diseaseTag);
            });

            tag.put(DISEASE_LIST_TAG, input);
            stack.setTag(tag);
            return;
        }

        diseases.stream().distinct().forEach(rawTag->{
            if(!(rawTag instanceof CompoundTag diseaseTag)) return;

            diseasesTag.add(diseaseTag);
        });

        tag.put(DISEASE_LIST_TAG, diseasesTag);
        stack.setTag(tag);
    }

    public static void removeDisease(ItemStack stack, int index){
        ListTag diseases = getDiseaseListTagOrNull(stack);

        if(diseases == null) return;

        diseases.remove(index);

        setDiseasesListTag(stack, diseases);
    }

    public static void removeDisease(ItemStack stack, Disease disease){
        ListTag diseases = getDiseaseListTagOrNull(stack);

        if(diseases == null) return;

        diseases.remove(disease.save(new CompoundTag()));

        setDiseasesListTag(stack, diseases);
    }

    public static void setDisease(ItemStack stack, int index, Disease disease){
        ListTag diseases = getDiseaseListTagOrNull(stack);

        if(diseases == null) return;
        if(index >= diseases.size()) return;

        diseases.set(index, disease.save(new CompoundTag()));

        setDiseasesListTag(stack, diseases);
    }

    public static void modifyDisease(ItemStack stack, int index, DiseaseBehaviour template, boolean preferHighest, boolean changeAttributes){
        ListTag diseases = getDiseaseListTagOrNull(stack);

        if(diseases == null) return;
        if(index >= diseases.size()) return;

        Tag rawTag = diseases.get(index);
        if(!(rawTag instanceof CompoundTag diseaseTag)) return;
        Disease disease = Disease.fromTag(diseaseTag);
        if(disease == null) return;

        disease.getBehaviour().merge(template, preferHighest, changeAttributes);

        diseases.set(index, disease.save(new CompoundTag()));

        setDiseasesListTag(stack, diseases);
    }

    public Stream<Disease> getDiseaseListStream(ItemStack stack){
        return getDiseaseListStream(stack.getTag());
    }

    public Stream<Disease> getDiseaseListStream(CompoundTag tag){
        return getDiseaseList(tag).stream();
    }
    
    public Stream<CompoundTag> getDiseaseListTagStream(ItemStack stack){
        return getDiseaseListTagStream(stack.getTag());
    }

    public Stream<CompoundTag> getDiseaseListTagStream(CompoundTag tag){
        ListTag diseases = getDiseaseListTagOrNull(tag);
        
        if(diseases == null) return Stream.empty();
        
        return diseases.stream()
            .map(
                rawTag->(rawTag instanceof CompoundTag compoundTag) ? compoundTag : null
            )
            .filter(ct->ct != null)
        ;
    }
    

    public static List<Disease> getDiseaseList(ItemStack stack){
        return getDiseaseList(stack.getTag());
    }

    public static List<Disease> getDiseaseList(CompoundTag tag){
        ListTag diseases = getDiseaseListTagOrNull(tag);
        if(diseases == null) return List.of();
        return diseases.stream()
            .map(rawTag->{
                if(rawTag instanceof CompoundTag diseaseTag) return Disease.fromTag(diseaseTag);
                return null; //null cause wrong tag type
            })
            .filter(d->d != null) //filter for all diseases that were translatable
            .toList()
        ;
    }

    public static ListTag getDiseaseListTag(ItemStack stack){
        return getDiseaseListTag(stack.getTag());
    }

    public static ListTag getDiseaseListTag(CompoundTag tag){
        ListTag diseases = getDiseaseListTagOrNull(tag);
        return diseases == null ? new ListTag() : diseases;
    }

    @Nullable
    public static ListTag getDiseaseListTagOrNull(ItemStack stack){
        return getDiseaseListTagOrNull(stack.getTag());
    }

    @Nullable
    public static ListTag getDiseaseListTagOrNull(CompoundTag tag){
        if(tag == null) return null;

        if(!tag.contains(DISEASE_LIST_TAG, Tag.TAG_LIST)) return null;
        ListTag diseases = tag.getList(DISEASE_LIST_TAG, Tag.TAG_COMPOUND);
        if(diseases.isEmpty()) return null;

        return diseases;
    }

    public static void setDiseasesListTag(ItemStack stack, ListTag diseases){
        CompoundTag tag = stack.getOrCreateTag();
        tag.put(DISEASE_LIST_TAG, diseases);
        stack.setTag(tag);
    }
}