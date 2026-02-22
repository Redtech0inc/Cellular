package com.cellular.cellular.helpers;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class Helpers {
    public static void createPlayerInv(Inventory inv, Consumer<Slot> slotAdder) {
        if(inv == null) return;

        for (int row = 0; row < 3; row ++){
            for (int col = 0; col < 9; col++){
                int slotIndex = col + row * 9 + 9;
                int x = 8 + col * 18;
                int y = 84 + row * 18;
                slotAdder.accept(new Slot(inv, slotIndex, x, y));
            }
        }

        for (int col = 0; col < 9; col++) {
            int x = 8 + col * 18;
            int y = 142;
            slotAdder.accept(new Slot(inv, col, x, y));
        }
    }

    public static List<ItemStack> getHotbarSlots(Entity entity, boolean includeOffhand){
        List<ItemStack> hotbar = new ArrayList<>(9);

        int count = 0;
        for(ItemStack stack : entity.getAllSlots()){
            if(count >= 9) break;
            hotbar.add(stack);
            count++;
        }

        if(includeOffhand){
            entity.getHandSlots().forEach(h -> hotbar.add(h));
        }

        return hotbar;
    }

    public static List<ItemStack> getHandSlots(Entity entity){
        List<ItemStack> hands = new ArrayList<>(2);
        entity.getHandSlots().forEach(hands::add);
        return hands;
    }

    public static List<Entity> getEntitiesInRadius(Level level ,BlockPos pos, double radius, @Nullable Entity entity){
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        AABB box = new AABB(
            x-radius,y-radius,z-radius,
            x+radius,y+radius,z+radius
        );

        return level.getEntities(entity, box);
    }

    public static List<Recipe<?>> getUnlockedRecipes(ServerPlayer player){
        return player.server.getRecipeManager().getRecipes().stream()
            .filter(recipe -> player.getRecipeBook().contains(recipe))
            .toList();
    }

    @Nullable
    public static Recipe<?> getRandomRecipe(ServerPlayer player){
        List<Recipe<?>> unlocked = getUnlockedRecipes(player);

        if(unlocked.isEmpty()) return null;

        return unlocked.get(player.getRandom().nextInt(unlocked.size()));
    }

    public static List<Advancement> getUnlockedAdvancements(ServerPlayer player, boolean allowHidden){
        return player.server.getAdvancements().getAllAdvancements().stream()
            .filter(advancement ->{
                if(advancement == null) return false;
                boolean isDone = player.getAdvancements().getOrStartProgress(advancement).isDone();
                if(allowHidden) return isDone;
                else {
                    if(advancement.getDisplay() == null) return false;
                    return isDone && !advancement.getDisplay().isHidden();
                }
            })
            .toList();
    }

    @Nullable
    public static Advancement getRandomAdvancement(ServerPlayer player, boolean allowHidden){
        List<Advancement> unlocked = getUnlockedAdvancements(player,allowHidden);

        if(unlocked.isEmpty()) return null;

        return unlocked.get(player.getRandom().nextInt(unlocked.size()));
    }

    public static void sendActionBarTitle(ServerPlayer player, Component text){
        player.connection.send(
            new ClientboundSetActionBarTextPacket(text)
        );
    }

    public static String formatEntityLongString(Entity entity){
        return entity.getType().toShortString()+"("+entity.getUUID()+") named: "+entity.getName().getString();
    }

    public static String formatEntityString(Entity entity){
        return entity.getName().getString()+"("+entity.getType().toShortString()+")";
    }

    @Nullable
    public static Entity getEntityByUUID(MinecraftServer server, UUID uuid) {
        for (ServerLevel world : server.getAllLevels()) {
            Entity entity = world.getEntity(uuid);
            if (entity != null) return entity;
        }
        return null;
    }

    public static boolean TagContains(CompoundTag tag, String[] strings){
        for(String string : strings){
            if(string==null) return false;
            if(!tag.contains(string)) return false;
        }
        return true;
    }

    @Nullable
    public static <E> E getRandomInCollection(Collection<E> collection, RandomSource random){
        if(collection.size() == 0) return null;
        int index = random.nextInt(collection.size());
        return List.copyOf(collection).get(index);
    }

    //!turns out, i'am stu*id as the reference to the object gets copied over
    /*public static <E> E getRandomInList(List<E> list, Level level){ //made this as it returns a direct reference and not a copy
        int index = level.getRandom().nextInt(list.size());
        return list.get(index);
    }*/
}