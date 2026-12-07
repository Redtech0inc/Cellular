/**
 * @hidden
 */
package com.cellular.cellular.brewing;

import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.cellular.cellular.AllBlockEntities;
import com.cellular.cellular.AllMenus;
import com.cellular.cellular.AllRecipeSerializers;
import com.cellular.cellular.AllRecipeTypes;
import com.cellular.cellular.Cellular;
import com.cellular.cellular.helpers.AutoSaveItemHandler;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.LevelHandler;
import com.cellular.cellular.helpers.MachineUtils;
import com.cellular.cellular.helpers.slots.RestrictedSlot;
import com.cellular.cellular.helpers.slots.TakeOnlySlot;

import com.google.gson.JsonObject;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.network.NetworkHooks;

public class BrewingBarrel {
    
    public static class BrewingBarrelBlock extends BaseEntityBlock{

        public BrewingBarrelBlock(Properties args){
            super(args);
        }

        @Override
        public RenderShape getRenderShape(BlockState state) {
            return RenderShape.MODEL;
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new BrewingBarrelEntity(pos, state);
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if(!level.isClientSide){
                BlockEntity be = level.getBlockEntity(pos);
                if(be instanceof BrewingBarrelEntity barrel){
                    NetworkHooks.openScreen(
                        (ServerPlayer) player,
                        barrel,
                        pos
                    );
                }
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return type == AllBlockEntities.BREWING_BARREL.get()
                ? (lvl, pos, st, t) -> BrewingBarrelEntity.tick(lvl, pos, st, (BrewingBarrelEntity)t)
                : null;
        }

        
        @Override
        public void onRemove(BlockState oldBlockState, Level level, BlockPos pos, BlockState newState , boolean isMoving) {

            BlockEntity be = level.getBlockEntity(pos);
            if(be instanceof BrewingBarrelEntity barrel){
                barrel.dropItems();
            }

            super.onRemove(oldBlockState, level, pos, newState, isMoving);
        }
    }

    public static class BrewingBarrelEntity extends BlockEntity implements MenuProvider{

        public static final int XpPointsPerItem = 15;
        public static final int INV_SIZE = 4;

        private ItemStackHandler inventory = new AutoSaveItemHandler(this,INV_SIZE);
        private LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(()-> inventory);

        public int progress = 0;
        public int maxProgress = 0;
        public BrewingBarrelRecipe currentRecipe;
        private ResourceLocation currentRecipeId;
        public final TakeOnlySlot outputSlot = new TakeOnlySlot(inventory, 3, 152, BrewingBarrelMenu.SLOT_Y);

        public BrewingBarrelEntity(BlockPos pos, BlockState state){
            super(AllBlockEntities.BREWING_BARREL.get(), pos, state);
        }

        public ItemStackHandler getInventory(){return inventory;}

        public int getProgress(){return progress;}

        public int getMaxProgress(){return maxProgress;}

        public ResourceLocation getRecipeId(){return currentRecipeId;}

        public BrewingBarrelRecipe getRecipe(){return currentRecipe != null ? currentRecipe.copy() : null;}

        @Override
        public Component getDisplayName() {
            return Component.translatable("block.cellular.brewing_barrel");
        }

        @Override
        public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
            return new BrewingBarrelMenu(id, playerInventory, this);
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            if (cap == ForgeCapabilities.ITEM_HANDLER) {
                return inventoryCap.cast();
            }
            return super.getCapability(cap,side);
        }

        @Override
        public void invalidateCaps() {
            super.invalidateCaps();
            inventoryCap.invalidate();
        }

        @Override
        public void reviveCaps() {
            super.reviveCaps();
            inventoryCap = LazyOptional.of(() -> inventory);
        }

        public void resetBEValues(){
            progress = 0;
            maxProgress = 0;
            currentRecipe = null;
            currentRecipeId = null;
            setChanged();
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }

        public void dropItems(){
            for(int i=0; i<inventory.getSlots(); i++){
                LevelHandler.spawnItemStack(level, getBlockPos(), inventory.getStackInSlot(i).copy());
            }
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            tag.put("Inventory", inventory.serializeNBT());
            tag.putInt("Progress", progress);
            tag.putInt("MaxProgress", maxProgress);
            tag.putInt("StoredXp", outputSlot.getGrantedXP());
            if(currentRecipe != null) tag.putString("CurrentRecipe", currentRecipe.getId().toString());
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            inventory.deserializeNBT(tag.getCompound("Inventory"));
            progress = tag.getInt("Progress");
            maxProgress = tag.getInt("MaxProgress");
            outputSlot.setGrantedXP(tag.getInt("StoredXp"));
            if(tag.contains("CurrentRecipe")){
                currentRecipeId = ResourceLocation.parse(tag.getString("CurrentRecipe"));
                currentRecipe = null;
            }
        }

        public static void tick(Level level, BlockPos pos, BlockState state, BrewingBarrelEntity be){
            if(level == null || level.isClientSide) return;

            SimpleContainer container = new SimpleContainer(3);
            container.setItem(0, be.inventory.getStackInSlot(0));
            container.setItem(1, be.inventory.getStackInSlot(1));
            container.setItem(2, be.inventory.getStackInSlot(2));

            /*if(be.inventory.getStackInSlot(0).isEmpty() || be.inventory.getStackInSlot(1).isEmpty() || be.inventory.getStackInSlot(2).isEmpty()) { //don#t need to match recipes as this automatically mean no recipe will match
                if (be.currentRecipe != null || be.currentRecipe != null || be.progress != 0 || be.maxProgress != 0) {
                    be.resetBEValues();
                }
                return;
            }*/

            //Cellular.LOGGER.info("container: "+container);

            Optional<BrewingBarrelRecipe> maybeRecipe = level.getRecipeManager()
                .getRecipeFor(AllRecipeTypes.BREWING_BARREL_RECIPE.get(), container, level)
                .map(r -> (BrewingBarrelRecipe) r)
            ;

            //Cellular.LOGGER.info("values: "+maybeRecipe+", "+be.progress+", "+be.maxProgress);

            if(maybeRecipe.isEmpty()){
                if(be.progress != 0 || be.maxProgress != 0 || be.currentRecipe != null || be.currentRecipeId != null){
                    be.resetBEValues();
                }
                return;
            }

            
            BrewingBarrelRecipe recipe = maybeRecipe.get();
            //Cellular.LOGGER.info("recipe: "+recipe.getId().toString());

            if(be.getRecipe() == null || !be.getRecipe().getId().equals(recipe.getId())){
                if(be.getRecipeId() != null){
                    level.getRecipeManager().byKey(be.getRecipeId())
                    .filter(r -> r instanceof BrewingBarrelRecipe)
                    .map(r -> (BrewingBarrelRecipe) r)
                    .ifPresent(r -> be.currentRecipe = r);
                    //be.currentRecipeId = null;
                } else {
                    be.currentRecipe = recipe;
                    be.maxProgress = recipe.getTime();
                    be.progress = 0;
                    be.setChanged();
                    level.sendBlockUpdated(be.getBlockPos(),state,state,3);
                }
            }

            ItemStack output = be.inventory.getStackInSlot(3);
            ItemStack result  = recipe.getResultItem(level.registryAccess());
            if(!output.isEmpty() && (!ItemStack.isSameItemSameTags(output, result) || output.getCount()+result.getCount() > output.getMaxStackSize())){
                return;
            }

            be.progress++;
            //Cellular.LOGGER.info("progress now: "+be.progress);
            if(be.progress >= be.maxProgress){
                be.inventory.extractItem(0, 1, false);
                be.inventory.extractItem(1, 1, false);
                be.inventory.extractItem(2, 1, false);

                ItemStack outputSlot = be.inventory.getStackInSlot(3);

                ItemStack resultItemStack = be.getRecipe().result.copy();

                if(outputSlot.isEmpty()){
                    be.inventory.setStackInSlot(3, resultItemStack);
                }else{
                    outputSlot.grow(resultItemStack.getCount());
                    be.inventory.setStackInSlot(3, outputSlot);
                }

                be.outputSlot.setGrantedXP(be.outputSlot.getGrantedXP()+XpPointsPerItem); //tell the output slot to give more xp to the player that picks up the items
            }else if(be.getProgress() % 10 == 0){
                be.setChanged();
                level.sendBlockUpdated(be.getBlockPos(), state, state, 3);
            }
        }
    }

    public static class BrewingBarrelMenu extends AbstractContainerMenu{
        public static final int SLOT_Y = 48;

        private final ContainerLevelAccess access;
        private BrewingBarrelEntity be;

        //client side
        public BrewingBarrelMenu(int id, Inventory inv, BrewingBarrelEntity be){
            super(AllMenus.BREWING_BARREL_MENU.get() , id);

            this.be = be;

            this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

            IItemHandler inventory = be.getInventory();

            this.addSlot(new SlotItemHandler(inventory, 0, 8, SLOT_Y));
            this.addSlot(new SlotItemHandler(inventory, 1, 26, SLOT_Y) ); //Helpers.Slots.RestrictedSlot(inventory, 1, 26, SLOT_Y,  new Item[]{Items.SUGAR})
            this.addSlot(new RestrictedSlot(inventory, 2, 44, SLOT_Y, Items.POTION));
            this.addSlot(be.outputSlot);

            this.addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return be.progress;
                }

                @Override
                public void set(int value) {
                    be.progress = value;
                }
            });

            this.addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return be.maxProgress;
                }

                @Override
                public void set(int value) {
                    be.maxProgress = value;
                }
            });

            Helpers.createPlayerInv(inv, this::addSlot);
        }

        //server side
        public BrewingBarrelMenu(int id, Inventory inv, FriendlyByteBuf data){
            this(id, inv, (BrewingBarrelEntity)inv.player.level().getBlockEntity(data.readBlockPos()));
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {

            Inventory inv = player.getInventory();
            IItemHandler beInv = be.getInventory();

            if(index < BrewingBarrelEntity.INV_SIZE){
                return MachineUtils.MoveStackFromBEToPlayerInv(inv, beInv, index);
            }
            Slot slot = this.slots.get(index);
            if(!slot.hasItem()) return ItemStack.EMPTY;
            ItemStack stack = slot.getItem().copy(); //the item the player shift-clicked

            ItemStack original = stack.copy();
            boolean wereItemsMoved = false;
            boolean a, b = false;

            if(stack.is(Items.POTION) && beInv.getStackInSlot(2).isEmpty()){
                if(PotionUtils.getPotion(stack) == Potions.WATER){
                    stack = beInv.insertItem(2, stack, false);
                    wereItemsMoved = true;
                }
            }else if((a = beInv.getStackInSlot(0).isEmpty()) || (b = beInv.getStackInSlot(1).isEmpty())){
                if(a){
                    stack = beInv.insertItem(0, stack, false);
                    wereItemsMoved = true;
                }else if(b){
                    stack = beInv.insertItem(1, stack, false);
                    wereItemsMoved = true;
                }
            }

            if(wereItemsMoved){
                slot.set(stack);
                return original;
            }
            return ItemStack.EMPTY;
        }

        public int getProgress(){return be.getProgress();}
        public int getMaxProgress(){return be.getMaxProgress();}
    }

    public static class BrewingBarrelScreen extends AbstractContainerScreen<BrewingBarrelMenu>{

        public static final ResourceLocation BREWING_BARREL_BG = ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "textures/gui/container/brewing_barrel.png");
        public static final int ARROW_W = 76;

        public BrewingBarrelScreen(BrewingBarrelMenu menu, Inventory inv, Component title){
            super(menu, inv, title);
            this.imageWidth = 176;
            this.imageHeight = 166;
        }

        private int getScaledProgress(){
            int progress = menu.getProgress();
            int maxProgress = menu.getMaxProgress();
            return (maxProgress == 0 ? 0 : progress * ARROW_W / maxProgress);
        }

        @Override
        protected void renderBg(GuiGraphics gfx, float partialTicks, int mouseX, int mouseY) {
            gfx.blit(BREWING_BARREL_BG, leftPos, topPos, 0, 0, imageWidth, imageHeight);

            int scaled = getScaledProgress();

            if(scaled > 0){
                gfx.blit(
                    BREWING_BARREL_BG,
                    leftPos + 68 , topPos + 35,
                    177, 3,
                    scaled, 31
                );
            }
        }

        @Override
        public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTicks) {
            this.renderBackground(gfx);
            super.render(gfx, mouseX, mouseY, partialTicks);
            this.renderTooltip(gfx, mouseX, mouseY);
        }
    }

    public static class BrewingBarrelRecipe implements Recipe<SimpleContainer>{

        private final ResourceLocation id;
        private final Ingredient input;
        private final Ingredient modifier;
        private final ItemStack result;
        private final int time;

        public BrewingBarrelRecipe(ResourceLocation id, Ingredient input, Ingredient modifier, ItemStack result, int time){
            this.id = id;
            this.input = input;
            this.modifier = modifier;
            this.result = result;
            this.time = time;
        }

        @Override
        public boolean canCraftInDimensions(int width, int height) {
            return width * height >= 3;
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public RecipeType<?> getType() {
            return AllRecipeTypes.BREWING_BARREL_RECIPE.get();
        }

        @Override
        public boolean matches(SimpleContainer inv, Level level) {
            /*boolean check1 = input.test(inv.getItem(0));
            boolean check2 = Items.SUGAR.getDefaultInstance().is(inv.getItem(1).getItem());
            boolean check3 = isWaterBottle(inv.getItem(2));
            Cellular.LOGGER.info("checks: "+check1+", "+check2+", "+check3);check1 && check2 && check3;*/
            return  input.test(inv.getItem(0)) && 
            modifier.test(inv.getItem(1)) && 
            isWaterBottle(inv.getItem(2));
        }

        private boolean isWaterBottle(ItemStack stack){
            if(!stack.is(Items.POTION)) return false;

            return PotionUtils.getPotion(stack) == Potions.WATER;
        }

        @Override
        public ItemStack assemble(SimpleContainer inv, RegistryAccess access) {
            return result.copy();
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return AllRecipeSerializers.BREWING_BARREL_RECIPE_SERIALIZER.get();
        }

        @Override
        public ItemStack getResultItem(RegistryAccess access) {
            return result.copy();
        }

        public BrewingBarrelRecipe copy(){
            return new BrewingBarrelRecipe(id,input,modifier,result,time);
        }

        public Ingredient getInput(){return input;}
        public Ingredient getModifier(){return modifier;}
        public ItemStack getResult(){return result;}
        public int getTime(){return time;}

    }

    public static class BrewingBarrelRecipeSerializer implements RecipeSerializer<BrewingBarrelRecipe> {
        public static final BrewingBarrelRecipeSerializer INSTANCE = new BrewingBarrelRecipeSerializer();

        @Override
        public BrewingBarrelRecipe fromJson(ResourceLocation id, JsonObject json) {
            Ingredient input = Ingredient.fromJson(json.getAsJsonObject("input"));
            Ingredient modifier = Ingredient.fromJson(json.getAsJsonObject("modifier"));
            ItemStack result = ShapedRecipe.itemStackFromJson(json.getAsJsonObject("result"));
            int time = json.get("time").getAsInt();
            return new BrewingBarrelRecipe(id, input, modifier, result, time);
        }

        @Override
        public @Nullable BrewingBarrelRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf data) {
            Ingredient input = Ingredient.fromNetwork(data);
            Ingredient modifier = Ingredient.fromNetwork(data);
            ItemStack result = data.readItem();
            int time = data.readInt();
            return new BrewingBarrelRecipe(id, input, modifier, result, time);
        }

        @Override
        public void toNetwork(FriendlyByteBuf data, BrewingBarrelRecipe recipe) {
            recipe.getInput().toNetwork(data);
            recipe.getModifier().toNetwork(data);
            data.writeItem(recipe.getResult());
            data.writeInt(recipe.getTime());
        }
    }
}
