package com.cellular.cellular.machines;

import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.cellular.cellular.AllBlockEntities;
import com.cellular.cellular.AllBlocks;
import com.cellular.cellular.AllItems;
import com.cellular.cellular.AllMenus;
import com.cellular.cellular.AllRecipeSerializers;
import com.cellular.cellular.AllRecipeTypes;
import com.cellular.cellular.Cellular;
import com.cellular.cellular.brewing.BrewedItem;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.network.NetworkHooks;

public class DistillationSetup {
    
    public static class DistillationSetupBlock extends BaseEntityBlock{

        public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
        public static final BooleanProperty LIT = BlockStateProperties.LIT;

        public DistillationSetupBlock(Properties args){
            super(args);
            registerDefaultState(
                stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false)
            );
        }

        @Override
        protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
            builder.add(FACING, LIT);            
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
            return Block.box(0, 0.001, 0, 16, 14, 16);
        }

        @Override
        public RenderShape getRenderShape(BlockState state) {
            return RenderShape.MODEL; // Force it to render as a normal block model
        }

        @Override
        public boolean isOcclusionShapeFullBlock(BlockState state, BlockGetter blockGetter, BlockPos pos) {
            return false;
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new DistillationSetupEntity(pos, state);
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if(!level.isClientSide){
                BlockEntity be = level.getBlockEntity(pos);
                if(be instanceof DistillationSetupEntity setup){
                    NetworkHooks.openScreen(
                        (ServerPlayer) player,
                        setup,
                        pos
                    );
                }
            }

            return InteractionResult.SUCCESS;
        }

        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return type == AllBlockEntities.DISTILLATION_SETUP.get()
                ? (lvl, pos, st, t) -> DistillationSetupEntity.tick(lvl, pos, st, (DistillationSetupEntity)t)
                : null;
        }

        @Override
        public void onRemove(BlockState oldBlockState, Level level, BlockPos pos, BlockState newState , boolean isMoving) {
            if(newState.is(AllBlocks.DISTILLATION_SETUP.get())) return;

            BlockEntity be = level.getBlockEntity(pos);
            if(be instanceof DistillationSetupEntity setup){
                setup.dropItems();
            }

            super.onRemove(oldBlockState, level, pos, newState, isMoving);
        }
    }

    public static class DistillationSetupEntity extends BlockEntity implements MenuProvider {

        public static final int XP_POINTS_PER_ITEM = 20;
        public static final int INV_SIZE = 4;

        private ItemStackHandler inventory = new ItemStackHandler(INV_SIZE){
            @Override
            protected void onContentsChanged(int slot) {
                if(slot == 0 || slot == 2) currentRecipeID = null; //was the input slot
                setChanged();
            };
        };
        private LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(()-> inventory);

        public ItemStack lastFuelItem = ItemStack.EMPTY;

        public int progress = 0;
        public int maxProgress = 0;
        public double pixelsPerBurnTick = 0;
        public int burningTime = 0;
        public DistillationSetupRecipe currentRecipe;
        private ResourceLocation currentRecipeID;

        public final TakeOnlySlot outputSlot = new TakeOnlySlot(inventory, 3, 139, 17);

        public DistillationSetupEntity(BlockPos pos, BlockState state){
            super(AllBlockEntities.DISTILLATION_SETUP.get(),pos,state);
        }

        @Override
        public Component getDisplayName() {
            return Component.translatable("block.cellular.distillation_setup");
        }

        @Override
        public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
            return new DistillationSetupMenu(id, inv, this);
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            tag.put("Inventory",inventory.serializeNBT());
            tag.putInt("MaxProgress", maxProgress);
            tag.putInt("Progress", progress);
            tag.putInt("BurnTime", burningTime);
            tag.putDouble("PixelPerBurnTick",pixelsPerBurnTick);
            tag.putInt("XPGranted", outputSlot.getGrantedXP());

            if(currentRecipe != null) tag.putString("CurrentRecipeID", currentRecipe.toString());
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            inventory.deserializeNBT(tag.getCompound("Inventory"));
            maxProgress = tag.getInt("MaxProgress");
            progress = tag.getInt("Progress");
            burningTime = tag.getInt("BurnTime");
            pixelsPerBurnTick = tag.getDouble("PixelPerBurnTick");
            outputSlot.setGrantedXP(tag.getInt("XPGranted"));

            if(tag.contains("CurrentRecipeID")){
                currentRecipeID = ResourceLocation.tryParse(tag.getString("CurrentRecipeID"));
                currentRecipe = null;
            }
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

        public void resetRecipeValues(){
            progress = 0;
            maxProgress = 0;
            currentRecipe = null;
            currentRecipeID = null;
            setChanged();
            //level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }

        public void dropItems(){
            for(int i=0; i<inventory.getSlots(); i++){
                LevelHandler.spawnItemStack(level, getBlockPos(), inventory.getStackInSlot(i).copy());
            }
        }

        public ItemStackHandler getInventory(){return inventory;}
        public int getXpPerItem() {return XP_POINTS_PER_ITEM;}
        public ResourceLocation getRecipeID(){return currentRecipeID;}
        public DistillationSetupRecipe getRecipe(){return currentRecipe;}
        public DistillationSetupRecipe getRecipeOrThrow(){
            if(currentRecipe == null) throw new NullPointerException("No recipe selected for this distillation setup block entity");
            return currentRecipe;
        }

        public static void tick(Level level, BlockPos pos, BlockState state, DistillationSetupEntity be){
            if(level.isClientSide) return;
            boolean isEthanolMaking = false;

            if(!ItemStack.isSameItemSameTags(be.lastFuelItem, be.inventory.getStackInSlot(1)) || be.inventory.getStackInSlot(1).getCount() != be.lastFuelItem.getCount()){
                be.lastFuelItem = be.inventory.getStackInSlot(1).copy();
                be.setChanged();
                //level.sendBlockUpdated(be.getBlockPos(), state, state, 3);
            }

            SimpleContainer container = new SimpleContainer(3);
            container.setItem(0, be.inventory.getStackInSlot(0));
            container.setItem(1, be.inventory.getStackInSlot(1));
            container.setItem(2, be.inventory.getStackInSlot(2));

            Optional<DistillationSetupRecipe> maybeRecipe = Optional.empty();

            //see if were making ethanol and not a general recipe and check if there is a cooling item (since that is normally done by recipe)
            if(be.inventory.getStackInSlot(0).getItem() instanceof BrewedItem && (!container.getItem(2).isEmpty() && !container.getItem(2).is(Items.BUCKET))){
                isEthanolMaking = true;
                //Cellular.LOGGER.info("making ethanol!");
                if (be.maxProgress != 300) be.maxProgress = 300;
            }else{
                maybeRecipe= level.getRecipeManager()
                    .getRecipeFor(AllRecipeTypes.DISTILLATION_SETUP_RECIPE.get(), container, level)
                    .map(r -> (DistillationSetupRecipe) r)
                ;
            }

            if(be.burningTime > 0) be.burningTime --; //take one tick of of the burn time even if there is no recipe
            if(!isEthanolMaking && maybeRecipe.isEmpty() && be.getRecipeID() == null) {
                if(be.progress != 0 || be.maxProgress != 0 || be.currentRecipe != null) be.resetRecipeValues();
                return;
            }
            if(!isEthanolMaking && maybeRecipe.isEmpty()) return; //* protective measure

            DistillationSetupRecipe recipe = null;
            if(!isEthanolMaking) {
                recipe = maybeRecipe.get();
                be.currentRecipeID = recipe.getId();
                be.maxProgress = recipe.getTime();
            }
            

            //now check if an other item can even fit to not unnecessarily waste fuel
            ItemStack output = be.inventory.getStackInSlot(3);

            ItemStack result;
            //if we're making ethanol we get the amount of ethanol from the item instance and not a recipe obj as there is no recipe
            if(isEthanolMaking) {
                result = new ItemStack(AllItems.ETHANOL.get());
                result.setCount(((BrewedItem)be.inventory.getStackInSlot(0).getItem()).getPurity());
            }
            else result = recipe.getResultItem(level.registryAccess());
            if(!output.isEmpty() && (!ItemStack.isSameItemSameTags(output, result) || output.getCount()+result.getCount() > output.getMaxStackSize())) return;

            //put here so that it ony attempts to take a fuel item if a recipe exits
            if(be.burningTime < 1 && ForgeHooks.getBurnTime(container.getItem(1), RecipeType.SMELTING) > 0) {
                be.inventory.extractItem(1, 1, false);
                if(container.getItem(1).is(Items.LAVA_BUCKET)) be.inventory.insertItem(1, new ItemStack(Items.BUCKET), false);//we know that the slot must be empty cause buckets of liquid do not stack
                
                be.burningTime = ForgeHooks.getBurnTime(container.getItem(1), RecipeType.SMELTING);
                be.pixelsPerBurnTick = DistillationSetupScreen.FLAME_SIZE / (double)be.burningTime; //get the amount of pixels per tick to move (prob. around like 0.something)
                
                be.setChanged();
                //level.sendBlockUpdated(be.getBlockPos(), state, state, 3);
                //Cellular.LOGGER.info("values set to: {}, {}",be.burningTime,be.pixelsPerBurnTick);
            }else if(be.burningTime < 1) { //no heat -> return
                if(be.progress != 0) be.progress--;
                else be.currentRecipeID = null;
                return;
            }

            //restore recipe when saved or unloaded
            if(!isEthanolMaking) {
                if(be.currentRecipe == null || !be.currentRecipe.getId().equals(recipe.getId())){
                    if(be.getRecipeID() != null) {
                        level.getRecipeManager().byKey(be.getRecipeID())
                        .filter(r -> r instanceof DistillationSetupRecipe)
                        .map(r -> (DistillationSetupRecipe)r )
                        .ifPresent(r -> be.currentRecipe = r);
                    }else {
                        be.currentRecipe = recipe;
                        be.maxProgress = recipe.getTime();
                        be.progress = 0;
                        be.setChanged();
                        //level.sendBlockUpdated(be.getBlockPos(), state, state, 3);
                    }
                }
            }
            
            be.progress ++;
            if(be.progress >= be.maxProgress){
                be.inventory.extractItem(0, 1, false);
                Item itemInCoolingSlot = be.inventory.getStackInSlot(2).getItem();
                //check if the cooling slot has one of the excepted items that are in buckets
                if(itemInCoolingSlot.equals(Items.WATER_BUCKET) || itemInCoolingSlot.equals(Items.POWDER_SNOW_BUCKET)){
                    //replace with bucket to give the player their iron back
                    be.inventory.setStackInSlot(2, new ItemStack(Items.BUCKET));
                }else{
                    be.inventory.extractItem(2, 1, false);
                }

                ItemStack outputSlot = be.inventory.getStackInSlot(3);

                if(output.isEmpty()){
                    //sets the output to have the stack if previously empty
                    be.inventory.setStackInSlot(3, result);
                }else{
                    //adds another item if there is already a item
                    outputSlot.grow(result.getCount());
                    be.inventory.setStackInSlot(3, outputSlot);
                }
                be.progress = 0; //resets the progress so that the items don't just pass right trough after 1 time processing

                be.outputSlot.setGrantedXP(be.outputSlot.getGrantedXP()+XP_POINTS_PER_ITEM); //tell the output slot to give more xp to the player that picks up the items
                
                be.setChanged();
                //level.sendBlockUpdated(be.getBlockPos(), state, state, 3);
            }else if(be.progress > 0 && be.progress % 10 == 0){
                be.setChanged();
                //level.sendBlockUpdated(be.getBlockPos(), state, state, 3);
            }

            if(state.getValue(DistillationSetupBlock.LIT) != (be.burningTime > 0)) {
                level.setBlock(pos, state.setValue(DistillationSetupBlock.LIT, be.burningTime > 0), 3);
                be.setChanged();
                //level.sendBlockUpdated(be.getBlockPos(), state, state, 3);
            }
        }
    }

    public static class DistillationSetupMenu extends AbstractContainerMenu{

        private final ContainerLevelAccess access;
        private DistillationSetupEntity be;

        //CLIENT SIDE
        public DistillationSetupMenu(int id, Inventory inv, DistillationSetupEntity be){
            super(AllMenus.DISTILLATION_SETUP_MENU.get(),id);

            this.be = be;

            this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

            IItemHandler inventory = be.getInventory();

            addSlot(new SlotItemHandler(inventory, 0, 23, 17));
            addSlot(new SlotItemHandler(inventory, 1, 23, 54));//fuel slot
            addSlot(new RestrictedSlot(inventory, 2, 72, 54,
                Items.SNOW_BLOCK,
                Items.ICE,
                Items.PACKED_ICE,
                Items.BLUE_ICE,
                Items.WATER_BUCKET, //! these last two need special logic implemented to retain the bucket
                Items.POWDER_SNOW_BUCKET
            ));
            addSlot(be.outputSlot);

            Helpers.createPlayerInv(inv, this::addSlot);

            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return be.maxProgress;
                }

                @Override
                public void set(int value) {
                    be.maxProgress = value;
                }
            });
            
            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return be.progress;
                }

                @Override
                public void set(int value) {
                    be.progress = value;
                }
            });
            
            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return be.burningTime;
                }

                @Override
                public void set(int value) {
                    be.burningTime = value;
                }
            });

            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return (int)(be.pixelsPerBurnTick * 1000000);
                }

                @Override
                public void set(int value) {
                    be.pixelsPerBurnTick = (double)value/1000000;
                }
            });
        }

        //SERVER SIDE
        public DistillationSetupMenu(int id, Inventory inv, FriendlyByteBuf data){
            this(id, inv, (DistillationSetupEntity)inv.player.level().getBlockEntity(data.readBlockPos()));
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {

            Inventory inv = player.getInventory();
            IItemHandler beInv = be.getInventory();

            if(index < DistillationSetupEntity.INV_SIZE){
                return MachineUtils.MoveStackFromBEToPlayerInv(inv, beInv, index);
            }

            Slot slot = this.slots.get(index);
            if(!slot.hasItem()) return ItemStack.EMPTY;
            ItemStack stack = slot.getItem().copy(); //the item the player shift-clicked

            ItemStack original = stack.copy();
            boolean wereItemsMoved = false;

            ItemStack iceSlot = beInv.getStackInSlot(2);
            ItemStack input = beInv.getStackInSlot(0);
            ItemStack fuelSlot = beInv.getStackInSlot(1);
            if(iceSlot.isEmpty() && (stack.is(Items.WATER_BUCKET) || stack.is(Items.POWDER_SNOW_BUCKET))){
                stack = beInv.insertItem(2, stack, false);
                wereItemsMoved = true;

            }else if((stack.is(Items.SNOW_BLOCK) || stack.is(Items.ICE) || stack.is(Items.PACKED_ICE) || stack.is(Items.BLUE_ICE)) && iceSlot.getCount() < iceSlot.getMaxStackSize() && (iceSlot.isEmpty() || ItemStack.isSameItemSameTags(iceSlot, stack))){
                stack = beInv.insertItem(2, stack, false);
                wereItemsMoved = true;
            
            }else if(fuelSlot.getCount() < fuelSlot.getMaxStackSize() && ForgeHooks.getBurnTime(stack, RecipeType.SMELTING) > 0 && (fuelSlot.isEmpty() || ItemStack.isSameItemSameTags(fuelSlot, stack))){ //stack clearly meant as fuel
                stack = beInv.insertItem(1, stack, false);
                wereItemsMoved = true;

            }else if(input.getCount() < input.getMaxStackSize() && (input.isEmpty() || ItemStack.isSameItemSameTags(input, stack))){
                stack = beInv.insertItem(0, stack, false);
                wereItemsMoved = true;

            }else if(fuelSlot.getCount() < fuelSlot.getMaxStackSize() && (fuelSlot.isEmpty() || ItemStack.isSameItemSameTags(fuelSlot, stack))){ //could be meant as fuel item (even though it will prob. not work)
                stack = beInv.insertItem(1, stack, false);
                wereItemsMoved = true;
            }

            if(wereItemsMoved){
                slot.set(stack);
                return original;
            }
            return ItemStack.EMPTY;
        }

        /*public int getHeatLevel(){
            return be.heatLevel;
        }

        public void setHeatLevel(int value){
            be.heatLevel = value;
            be.setChanged();
        }

        public BlockPos getBlockPos(){
            return be.getBlockPos();
        }*/

        public int getBurnTime(){return be.burningTime;}
        public double getPixelsPerBurnTick(){return be.pixelsPerBurnTick;}
        public int getProgress(){return be.progress;}
        public int getMaxProgress(){return be.maxProgress;}
    }

    public static class DistillationSetupScreen extends AbstractContainerScreen<DistillationSetupMenu>{
        public static final ResourceLocation DISTILLATION_SETUP_BG = ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "textures/gui/container/distillation_setup.png");
        public static final int FLAME_SIZE = 13;
        public static final int ARROW_WIDTH = 95;
        //private final TurnKnob heatLevelKnob = new TurnKnob(0, 0, Component.literal("Heat Knob"), 3);
        ///private int lastHeatLevel;

        public DistillationSetupScreen(DistillationSetupMenu menu, Inventory inv, Component title){
            super(menu,inv,title);
            this.imageWidth = 176;
            this.imageHeight = 166;
        }

        /*@Override
        protected void init() {
            super.init();

            eatLevelKnob.setPosition(leftPos+130, topPos+41);
            
            heatLevelKnob.setValue(menu.getHeatLevel());
            lastHeatLevel = heatLevelKnob.getValue();

            this.addRenderableWidget(heatLevelKnob);
        }*/

        public int getFlameSize(){
            //Cellular.LOGGER.info("values: "+menu.getBurnTime()+", "+menu.getPixelsPerBurnTick());
            int returnValue = (int)(menu.getBurnTime() * menu.getPixelsPerBurnTick());
            return (menu.getBurnTime() > 0 && returnValue < 1) ? 1 : returnValue; //still shows a pixel if here is some burn time left
        }

        public int getProgressScaled(){
            //Cellular.LOGGER.info("values: {}, {}",menu.getProgress(), menu.getMaxProgress());
            return menu.getMaxProgress() == 0 ? 0 : (int)(menu.getProgress()*(DistillationSetupScreen.ARROW_WIDTH/(double)menu.getMaxProgress()));
        }

        @Override
        protected void renderBg(GuiGraphics gfx, float partialTicks, int mouseX, int mouseY) {
            gfx.blit(DISTILLATION_SETUP_BG, leftPos, topPos, 0, 0, imageWidth, imageHeight);

            int flameScale = getFlameSize();
            int arrowScale = getProgressScaled();

            //Cellular.LOGGER.info("scales: "+flameScale+", "+arrowScale);

            //flame
            if(flameScale > 0) {
                gfx.blit(
                    DISTILLATION_SETUP_BG,
                    leftPos+24, topPos+37 + (FLAME_SIZE - flameScale),
                    176, FLAME_SIZE - flameScale,
                    14, flameScale
                );
            }

            if(arrowScale > 0){
                gfx.blit(
                    DISTILLATION_SETUP_BG,
                    leftPos+41, topPos+15,
                    0, 166,
                    arrowScale, 18
                );
            }
            /*int currentHeatLevel = heatLevelKnob.getValue();
            gfx.blit(
                DISTILLATION_SETUP_BG,
                leftPos+153, topPos+34,
                191+(currentHeatLevel*2), 0,
                5, 7
            );

            if(lastHeatLevel != currentHeatLevel){
                CellularNetwork.CHANNEL.sendToServer(
                    new HeatLevelPacket(menu.getBlockPos(), currentHeatLevel)
                );
                lastHeatLevel = currentHeatLevel;
            }*/
            
        }

        @Override
        public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTicks) {
            this.renderBackground(gfx);
            super.render(gfx, mouseX, mouseY, partialTicks);
            this.renderTooltip(gfx, mouseX, mouseY);
        }

        /*@Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if(button == 0){
                int x = (int) mouseX - leftPos;
                int y = (int) mouseY - rightPos;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }*/
    }

    public static class DistillationSetupRecipe implements Recipe<SimpleContainer> {

        public static final Item[] coolingItems = new Item[] {
                Items.SNOW_BLOCK,
                Items.ICE,
                Items.PACKED_ICE,
                Items.BLUE_ICE,
                Items.WATER_BUCKET, //! these last two need special logic implemented to retain the bucket
                Items.POWDER_SNOW_BUCKET
            };

        private final ResourceLocation id;
        private final Ingredient input;
        private final ItemStack output;
        private final int time;

        public DistillationSetupRecipe(ResourceLocation id, Ingredient input, ItemStack output, int time){
            this.id = id;
            this.input = input;
            this.output = output;
            this.time = time;
        }

        @Override
        public boolean canCraftInDimensions(int width, int height) {
            return width * height >= 4;
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public RecipeType<?> getType() {
            return AllRecipeTypes.DISTILLATION_SETUP_RECIPE.get();
        }

        @Override
        public boolean matches(SimpleContainer inv, Level level) {
            return input.test(inv.getItem(0)) && (inv.getItem(2) != ItemStack.EMPTY && inv.getItem(2).getItem() != Items.BUCKET);
        }
        
        @Override
        public ItemStack assemble(SimpleContainer inv, RegistryAccess access) {
            return output.copy();
        }

        @Override
        public ItemStack getResultItem(RegistryAccess access) {
            return output.copy();
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return AllRecipeSerializers.DISTILLATION_SETUP_RECIPE_SERIALIZER.get();
        }

        public Ingredient getInput(){return input;}
        public ItemStack getOutput(){return output.copy();}
        public int  getTime(){return time;}

        /*private boolean isCoolingItem(Item item){ isn't needed as the cooling slot can only accept certain items making this true by default
            for(Item expected : coolingItems){
                if(expected.equals(item)) return true;
            }
            return false;
        }*/
    }

    public static class DistillationSetupSerializer implements RecipeSerializer<DistillationSetupRecipe> {
        public static final DistillationSetupSerializer INSTANCE = new DistillationSetupSerializer();

        @Override
        public DistillationSetupRecipe fromJson(ResourceLocation id, JsonObject json) {
            Ingredient input = Ingredient.fromJson(json.getAsJsonObject("input"));
            ItemStack result = ShapedRecipe.itemStackFromJson(json.getAsJsonObject("result"));
            int time = json.get("time").getAsInt();

            return new DistillationSetupRecipe(id, input, result, time);
        }

        @Override
        public @Nullable DistillationSetupRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf data) {
            Ingredient input = Ingredient.fromNetwork(data);
            ItemStack result = data.readItem();
            int time = data.readInt();

            return new DistillationSetupRecipe(id, input, result, time);
        }

        @Override
        public void toNetwork(FriendlyByteBuf data, DistillationSetupRecipe recipe) {
            recipe.getInput().toNetwork(data);
            data.writeItem(recipe.getOutput());
            data.writeInt(recipe.getTime());
        }
    }
}