package com.cellular.cellular.helpers;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import org.joml.Math;

import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemStackHandler;

public class Helpers {
    private Helpers(){}

    public static void createPlayerInv(Inventory inv, Consumer<Slot> slotAdder) {
        createPlayerInv(inv, slotAdder, 0, 0);
    }

    public static void createPlayerInv(Inventory inv, Consumer<Slot> slotAdder, int xOffset, int yOffset) {
        if(inv == null) return;

        for (int row = 0; row < 3; row ++){
            for (int col = 0; col < 9; col++){
                int slotIndex = col + row * 9 + 9;
                int x = xOffset + 8 + col * 18;
                int y = yOffset + 84 + row * 18;
                slotAdder.accept(new Slot(inv, slotIndex, x, y));
            }
        }

        for (int col = 0; col < 9; col++) {
            int x = xOffset + 8 + col * 18;
            int y = yOffset + 142;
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
        List<ItemStack> hands = new ArrayList<>();
        entity.getHandSlots().forEach(hands::add);
        return hands;
    }

    public static SimpleContainer getContainer(ItemStackHandler inv){
        SimpleContainer container = new SimpleContainer(inv.getSlots());

        for(int i=0;i<inv.getSlots();i++){
            container.setItem(i, inv.getStackInSlot(i));
        }

        return container;
    }

    public static SimpleContainer getContainer(ItemStackHandler inv, int[] include){
        SimpleContainer container = new SimpleContainer(include.length);

        for(int i=0; i<include.length; i++){
            if(i >= inv.getSlots()) throw new IndexOutOfBoundsException("cannot add container "+i+" from inventory "+inv);

            container.setItem(i, inv.getStackInSlot(i));
        }

        return container;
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
    public static Advancement getAdvancement(MinecraftServer server, ResourceLocation id){
        return server.getAdvancements().getAllAdvancements().stream()
        .filter(advancement->advancement.getId().equals(id))
        .findFirst().orElse(null);
    }

    @Nullable
    public static Advancement getRandomAdvancement(ServerPlayer player, boolean allowHidden){
        List<Advancement> unlocked = getUnlockedAdvancements(player,allowHidden);

        if(unlocked.isEmpty()) return null;

        return unlocked.get(player.getRandom().nextInt(unlocked.size()));
    }

    public static boolean grantAdvancement(ServerPlayer player, ResourceLocation id, String criteria){
        Advancement advancement = getAdvancement(player.server, id);
        if(advancement == null) return false;
        return player.getAdvancements().award(advancement, criteria); 
    }

    public static boolean revokeAdvancement(ServerPlayer player, ResourceLocation id, String criteria){
        Advancement advancement = getAdvancement(player.server, id);
        if(advancement == null) return false;
        return player.getAdvancements().revoke(advancement, criteria);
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

    public static ItemStack damageManually(ItemStack stack, int damage, @Nullable ItemStack remainder, @Nullable Entity soundOrigin){
        if(soundOrigin == null) return damageManually(stack, damage, remainder, null, null, null);
        return damageManually(stack, damage, remainder, soundOrigin.blockPosition(), soundOrigin.level(), getAppropriateSoundSource(soundOrigin));
    }

    public static ItemStack damageManually(ItemStack stack, int damage, @Nullable ItemStack remainder, @Nullable BlockPos soundPos, @Nullable Level level, @Nullable SoundSource soundSource){
        if(!stack.isDamageableItem()) return stack;
        stack.setDamageValue(stack.getDamageValue()+damage);
        if(stack.getDamageValue() < stack.getMaxDamage()) return stack;
        stack.shrink(1);
        if(soundPos != null && level != null){
            level.playSound(
                null,
                soundPos,
                SoundEvents.ITEM_BREAK,
                soundSource == null ? SoundSource.NEUTRAL : soundSource
            );
        }
        if(stack.getCount() > 0) return stack;
        return remainder == null ? ItemStack.EMPTY : remainder;
    }

    private static SoundSource getAppropriateSoundSource(Entity entity){
        if(entity instanceof Player) return SoundSource.PLAYERS;
        if(entity instanceof Enemy) return SoundSource.HOSTILE;
        return SoundSource.NEUTRAL;
    }

    public static InteractionResultHolder<ItemStack> unpackPetriDish(Level level, Player player, InteractionHand hand, ItemStack unpackedItem){
        ItemStack stack = player.getItemInHand(hand);

        if(level.isClientSide) return InteractionResultHolder.pass(stack);

        ItemStack item = unpackedItem.copy(); //modification prevention
        if(!player.getInventory().add(item)) player.drop(item, false);

        if(player.isCreative()) return InteractionResultHolder.success(stack);

        ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);

        return InteractionResultHolder.success(bottle);
    }

    public static String getGrammaticallyCorrectPropertyFormat(String name){ //note to me: again mate with the terrible names
        return name.charAt(name.length()-1) == 's' ? name+"'" : name+"'s";
    }

    public static String getGrammaticallyCorrectNumberSuffix(int num){
        if(Math.abs(num) == 1) return  num+"st";
        else if(Math.abs(num) == 2) return num+"nd";
        return num+"th";
    }

    public static int getRandomColor(RandomSource random){
        return (random.nextInt(256) << 16) | (random.nextInt(256) << 8) | random.nextInt(256);
    }

    public static MutableComponent getNBTStyleComponent(String name, String value, String valueType, boolean includeComma){
        MutableComponent output = Component.literal(name).withStyle(ChatFormatting.AQUA).append(
            Component.literal(": ").withStyle(ChatFormatting.WHITE)
        ).append(
            Component.literal(value).withStyle(ChatFormatting.GOLD)
        ).append(
            Component.literal(valueType).withStyle(ChatFormatting.RED)
        );

        if(includeComma) output.append(Component.literal(", ").withStyle(ChatFormatting.WHITE));

        return output;
    }

    public static void copyDisplayTag(ItemStack a, ItemStack b){
        CompoundTag aTag = a.getTag();
        CompoundTag bTag = b.getOrCreateTag();

        copyDisplayTag(aTag, bTag, b);
    }

    public static void copyDisplayTag(CompoundTag aTag, CompoundTag bTag, ItemStack b){        
        if(aTag == null) return;

        if(aTag.contains("display", Tag.TAG_COMPOUND)){
            bTag.put("display",aTag.getCompound("display"));
            b.setTag(bTag);
        }
    }

    public static int getClampedStackAmount(int amount){
        return Math.min(64,Math.max(amount, 0));
    }

    public static MutableComponent getTicksFormatted(long ticks){
        //get times (has to be longs to not have a overflow)
        long seconds = ticks/20;
        long minutes = seconds > 60 ? seconds/60 : 0;
        long hours = minutes > 60 ? minutes/60 : 0;

        //normalize so that it's no greater than 60
        seconds -= minutes*60;
        minutes -= hours*60;

        //turn into formatted time strings
        String secondString = (seconds < 10 ? "0"+seconds : ""+seconds);
        String minuteString = (minutes<10 ? "0"+minutes : ""+minutes);

        //format final output Component
        if(hours > 0) return Component.literal(hours+":"+minuteString+":"+secondString);
        return Component.literal(minuteString+":"+secondString);
    }
}