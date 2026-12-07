package com.cellular.cellular.machines;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

import javax.annotation.Nullable;

import org.joml.Vector2i;

import com.cellular.cellular.AllBlockEntities;
import com.cellular.cellular.AllItems;
import com.cellular.cellular.AllMenus;
import com.cellular.cellular.Cellular;
import com.cellular.cellular.bacteria.BacteriaPetriDish;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseType;
import com.cellular.cellular.disease.DiseaseUtils;
import com.cellular.cellular.essentials.PetriDish;
import com.cellular.cellular.helpers.AutoSaveItemHandler;
import com.cellular.cellular.helpers.DiseaseGenerationContext;
import com.cellular.cellular.helpers.HeatUtils;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.LevelHandler;
import com.cellular.cellular.helpers.MachineUtils;
import com.cellular.cellular.helpers.SyringeItem;
import com.cellular.cellular.helpers.slots.ConstrictedSlot;
import com.cellular.cellular.helpers.slots.RestrictedSlot;
import com.cellular.cellular.helpers.slots.TakeOnlySlot;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.network.NetworkHooks;

public class Incubator {
    public static class IncubatorBlock extends BaseEntityBlock {
        
        public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

        public IncubatorBlock(Properties args){
            super(args);
            registerDefaultState(
                stateDefinition.any().setValue(FACING, Direction.NORTH)
            );
        }

        @Override
        protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        }

        @Override
        public RenderShape getRenderShape(BlockState state) {
            return RenderShape.MODEL; // Force it to render as a normal block model
        }

        @Override
        @Nullable
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new IncubatorEntity(pos, state);
        }

        @Override
        public void onRemove(BlockState oldBlockState, Level level, BlockPos pos, BlockState newState , boolean isMoving) {

            BlockEntity be = level.getBlockEntity(pos);
            if(be instanceof IncubatorEntity incubator){
                incubator.dropItems();
            }

            super.onRemove(oldBlockState, level, pos, newState, isMoving);
        }

        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return type == AllBlockEntities.INCUBATOR.get()
            ? (lvl, pos, st, t) -> IncubatorEntity.tick(lvl, pos, st, (IncubatorEntity)t)
            : null;
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if(!level.isClientSide){
                BlockEntity be = level.getBlockEntity(pos);
                if(be instanceof IncubatorEntity incubator){
                    NetworkHooks.openScreen(
                        (ServerPlayer) player,
                        incubator,
                        pos
                    );
                }
            }

            return InteractionResult.SUCCESS;
        }
    }

    public static class IncubatorEntity extends BlockEntity implements MenuProvider{

        private static final Map<Item, DiseaseGenerationContext> generatedDiseaseTypes = new HashMap<>();
        
        public static final int INV_SIZE = 14;
        public static final int XP_POINTS_PER_ITEM = 75;
        public static final int MAX_FUEL = 1200; //1 minute of fuel
        public int fuelTicks = 0;
        
        public int maxProgress1 = 0;
        public int progress1 = 0;
        
        public int maxProgress2 = 0;
        public int progress2 = 0;

        private ItemStackHandler inventory = new AutoSaveItemHandler(this, INV_SIZE);

        private LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(()-> inventory);

        public final TakeOnlySlot outputSlot1 = new TakeOnlySlot(inventory, 10, 154, 6);
        public final TakeOnlySlot outputSlot2 = new TakeOnlySlot(inventory, 12, 154, 29);

        public int tempOffset = 0;

        public IncubatorEntity(BlockPos pos, BlockState state){
            super(AllBlockEntities.INCUBATOR.get(),pos,state);
        }

        @Override
        public Component getDisplayName() {
            return Component.translatable("block.cellular.incubator");
        }

        @Override
        @Nullable
        public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
            return new IncubatorMenu(id, inv, this);
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            tag.put("Inventory", inventory.serializeNBT());
            tag.putInt("FuelTicks", fuelTicks);
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            inventory.deserializeNBT(tag.getCompound("Inventory"));
            fuelTicks = tag.getInt("FuelTicks");
        }

        public void dropItems(){
            for(int i=0; i<inventory.getSlots(); i++){
                LevelHandler.spawnItemStack(level, getBlockPos(), inventory.getStackInSlot(i).copy());
            }
        }

        public ItemStackHandler getInventory(){return inventory;}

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

        public static void addDiseaseGenerationContext(Item item ,DiseaseGenerationContext ctx){
            if(generatedDiseaseTypes.containsKey(item)) {
                Cellular.LOGGER.warn("attempted to add generation context twice to the generatedDiseaseTypes of item {}",item.getClass().getName());
                return;
            }
            generatedDiseaseTypes.put(item, ctx);
        }

        public static void addGeneratedDiseaseType(Item item, DiseaseType type){
            if(!generatedDiseaseTypes.containsKey(item)){
                Cellular.LOGGER.warn("attempted to add a type for item {} which has no registered generation context",item.getClass().getName());
                return;
            }
            generatedDiseaseTypes.get(item).addType(type);
        }

        public static void tick(Level level, BlockPos pos, BlockState state, IncubatorEntity be){
            if(level.isClientSide) return;

            RandomSource random = level.getRandom();
            SimpleContainer container = Helpers.getContainer(be.inventory);

            //incubator part
            for(int i=0;i<9;i++){
                ItemStack stack = container.getItem(i);

                if(stack.isEmpty()) continue;
                if(!generatedDiseaseTypes.containsKey(stack.getItem())) continue;
                if(SyringeItem.getDiseaseListTagOrNull(stack) != null) continue;

                CompoundTag tag = stack.getOrCreateTag();
                if(!tag.contains("TicksIncubated")){
                    tag.putInt("TicksIncubated", 0);
                }
                if(!tag.contains("IncubationPeriod")){
                    tag.putInt("IncubationPeriod", random.nextInt(1, 6)*1200);
                }
                PetriDish.incubate(stack, 1);

                int incubationPeriod = tag.getInt("IncubationPeriod");
                int ticksIncubated = tag.getInt("TicksIncubated");

                //Cellular.LOGGER.info("Item: {}",stack);
                if(ticksIncubated >= incubationPeriod) {
                    ItemStack output = null;
                    if(random.nextDouble() < 0.95){//5% chance that it's a fluke

                        DiseaseGenerationContext diseaseGenContext = generatedDiseaseTypes.get(stack.getItem());
                        
                        output = new ItemStack(diseaseGenContext.outputItem);
                        ListTag diseases = new ListTag();

                        //distribution to where higher numbers are less likely to appear
                        int diseasesToGenerated = 1+(int)(Math.pow(random.nextDouble(),  2.0) * 5); //5 cause: 1-5 = 5 numbers

                        for(int j=0;j<diseasesToGenerated;j++){
                            Disease generatedDisease = DiseaseUtils.generateDisease(
                                random,
                                diseaseGenContext.getRandomType(random), //can't be empty cause of cellular it self
                                random.nextInt(5),
                                diseaseGenContext.getRandomSeverity(random)
                            );

                            diseases.add(generatedDisease.save(new CompoundTag()));
                        }

                        SyringeItem.setDiseasesListTag(output, diseases);

                        diseaseGenContext.finalize(output, random);
                    }
                    be.inventory.setStackInSlot(i, output);
                }
            }

            //bacteria synthesis part
            //find out if it should burn fuel
            boolean useFuel = canBioSynthesis(container, 9, 10, ()->{
                if(be.maxProgress1 == 1 && be.progress1 == 0) return;
                be.maxProgress1=1;
                be.progress1=0;
            });
            //Do it like this so it has to run this method too resets the values
            useFuel = canBioSynthesis(container, 11, 12,()->{
                if(be.maxProgress2 == 1 && be.progress2 == 0) return;
                be.maxProgress2=1;
                be.progress2=0;
            }) ? true : useFuel;

            if(useFuel && be.fuelTicks < 1){
                ItemStack fuel = container.getItem(13);
                if(!fuel.isEmpty()){
                    be.inventory.extractItem(13, 1, false);
                    be.fuelTicks = MAX_FUEL;
                }
            }else if(be.fuelTicks > 0){
                be.fuelTicks--;
                if(be.fuelTicks % 10 == 0) be.setChanged();
            }
            
            ItemStack petriDish1 = container.getItem(9);
            ItemStack petriDish2 = container.getItem(11);

            if(be.fuelTicks < 1 && (!petriDish1.isEmpty() || !petriDish2.isEmpty())){
                if(HeatUtils.simulateTemp(petriDish1, level, null)) be.setChanged();
                if(HeatUtils.simulateTemp(petriDish2, level, null)) be.setChanged();
            }

            if(be.fuelTicks > 0){
                if(be.tempOffset == 0) be.tempOffset = random.nextInt(5, 51);
                HeatUtils.heat(petriDish1, 1,HeatUtils.comfortTemp()+be.tempOffset);
                HeatUtils.heat(petriDish2, 1,HeatUtils.comfortTemp()+be.tempOffset);
            }

            if(BacteriaPetriDish.canBiosynthesis(petriDish1)){
                BioSynthesis(be, container, 9, 10, (max,current)->{
                    be.maxProgress1=max;
                    be.progress1=current;
                });
            }

            if(BacteriaPetriDish.canBiosynthesis(petriDish2)){
                BioSynthesis(be, container, 11, 12,(max,current)->{
                    be.maxProgress2=max;
                    be.progress2=current;
                });
            }
        }

        private static boolean canBioSynthesis(SimpleContainer container, int inputIndex, int outputIndex, Runnable resetAction){
            boolean output = canBioSynthesis(container, inputIndex, outputIndex);
            if(!output) resetAction.run();
            return output;
        }

        private static boolean canBioSynthesis(SimpleContainer container, int inputIndex, int outputIndex){
            ItemStack inputStack = container.getItem(inputIndex);
            if(!inputStack.is(AllItems.BACTERIA_PETRI_DISH.get())) return false;

            CompoundTag tag = inputStack.getTag();
            if(tag == null) return false;
            if(!tag.contains("BioSynthesis")) return false;

            CompoundTag synthesisTag = tag.getCompound("BioSynthesis");
            if(!Helpers.TagContains(synthesisTag, new String[] {"Item","MaxTicksSynthesized"})) return false;

            int maxTicksSynthesized = synthesisTag.getInt("MaxTicksSynthesized");
            if(maxTicksSynthesized < 1) { //corrupt Biosynthesis tag
                tag.remove("BioSynthesis");
                inputStack.setTag(tag);
                return false;
            }

            ItemStack encodedStack = ItemStack.of(synthesisTag.getCompound("Item"));
            if(encodedStack.isEmpty()) {
                tag.remove("BioSynthesis");
                inputStack.setTag(tag);
                return false;
            }

            ItemStack outputStack = container.getItem(outputIndex);
            if(outputStack.isEmpty()) return true; //quick skip
            if(!ItemStack.isSameItemSameTags(encodedStack, outputStack)) return false; //can't since encoded and output don't match
            if(outputStack.getMaxStackSize()<(outputStack.getCount()+encodedStack.getCount())) return false; //can't since output is full
            
            return true;
        }

        private static void BioSynthesis(IncubatorEntity be, SimpleContainer container, int inputSlotIndex, int outputSlotIndex, BiConsumer<Integer,Integer> progressSetting){
            if(!canBioSynthesis(container, inputSlotIndex, outputSlotIndex)) return; //check again since the first check just finds out if it should consume a fuel item

            ItemStack inputStack = container.getItem(inputSlotIndex);
            CompoundTag tag = inputStack.getTag(); //has to exist and work other wise canBioSynthesis returns false

            CompoundTag synthesisTag = tag.getCompound("BioSynthesis");

            int maxTicksSynthesized = synthesisTag.getInt("MaxTicksSynthesized");
            int ticksSynthesized = synthesisTag.getInt("TicksSynthesized");

            progressSetting.accept(maxTicksSynthesized, ticksSynthesized+1);

            //Cellular.LOGGER.info("fuel:{}, synthesized:{}, maxSynthesized:{}",be.fuelTicks,ticksSynthesized,maxTicksSynthesized);

            if(maxTicksSynthesized > ticksSynthesized){
                synthesisTag.putInt("TicksSynthesized", ticksSynthesized+1);
                //tag.put("BioSynthesis", synthesisTag);
                inputStack.setTag(tag);
                return;
            }

            ItemStack encodedStack = ItemStack.of(synthesisTag.getCompound("Item"));

            be.inventory.insertItem(outputSlotIndex, encodedStack, false);

            synthesisTag.putInt("TicksSynthesized", 0);
            inputStack.setTag(tag);
        }
    }

    public static class IncubatorMenu extends AbstractContainerMenu{

        public static final int MAX_STACK_SIZE = 1;

        private final ContainerLevelAccess access;
        private final IncubatorEntity be;

        //CLIENT SIDE
        public IncubatorMenu(int id, Inventory inv, IncubatorEntity be){
            super(AllMenus.INCUBATOR_MENU.get(),id);

            this.be = be;

            this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

            IItemHandler inventory = be.getInventory();

            //INCUBATOR PART
            //row 1
            addSlot(new ConstrictedSlot(inventory, 0, 8, 15, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 1, 44, 15, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 2, 80, 15, MAX_STACK_SIZE));
            //row 2
            addSlot(new ConstrictedSlot(inventory, 3, 8, 35, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 4, 44, 35, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 5, 80, 35, MAX_STACK_SIZE));
            //row 3
            addSlot(new ConstrictedSlot(inventory, 6, 8, 55, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 7, 44, 55, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 8, 80, 55, MAX_STACK_SIZE));

            //BACTERIA_SYNTHESIS
            //row 1
            addSlot(new RestrictedSlot(inventory, 9, 108, 6, new Item[]{AllItems.BACTERIA_PETRI_DISH.get()}));
            addSlot(be.outputSlot1); //index 10
            addSlot(new RestrictedSlot(inventory, 11, 108, 29, new Item[]{AllItems.BACTERIA_PETRI_DISH.get()}));
            addSlot(be.outputSlot2); //index 12

            //heating
            addSlot(new RestrictedSlot(inventory, 13, 108, 64, MachineUtils.HEATING_ITEMS));

            Helpers.createPlayerInv(inv, this::addSlot);

            //fuel data slot
            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return be.fuelTicks;
                }

                @Override
                public void set(int fuel) {
                    be.fuelTicks = fuel;
                }
            });

            //progress bar 1 (progress)
            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return be.progress1;
                }

                @Override
                public void set(int value) {
                    be.progress1 = value;
                }
            });

            //progress bar 1 (max progress)
            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return be.maxProgress1;
                }

                @Override
                public void set(int value) {
                    be.maxProgress1 = value;
                }
            });

            //progress bar 2 (progress)
            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return be.progress2;
                }

                @Override
                public void set(int value) {
                    be.progress2 = value;
                }
            });

            //progress bar 2 (max progress)
            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return be.maxProgress2;
                }

                @Override
                public void set(int value) {
                    be.maxProgress2 = value;
                }
            });
        }

        //SERVER SIDE
        public IncubatorMenu(int id, Inventory inv, FriendlyByteBuf data){
            this(id, inv, (IncubatorEntity)inv.player.level().getBlockEntity(data.readBlockPos()));
        }


        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            Inventory inv = player.getInventory();
            IItemHandler beInv = be.getInventory();

            if(index < IncubatorEntity.INV_SIZE){
                return MachineUtils.MoveStackFromBEToPlayerInv(inv, beInv, index);
            }

            Slot slot = this.slots.get(index);
            if(!slot.hasItem()) return ItemStack.EMPTY;
            ItemStack stack = slot.getItem().copy(); //the item the player shift-clicked

            ItemStack original = stack.copy();
            boolean wereItemsMoved = false;

            if(stack.is(AllItems.PREPARED_PETRI_DISH.get()) || stack.is(AllItems.BLOOD_TEST_TUBE.get())){
                for(int i=0;i<9;i++){
                    if(beInv.getStackInSlot(i).getCount() >= MAX_STACK_SIZE) continue; //these slots only accept 1(MAX_STACK_SIZE) item so this is fine

                    int transferAmount = Math.min(stack.getCount(),MAX_STACK_SIZE);

                    beInv.insertItem(i, stack.copyWithCount(transferAmount), false); //insert 1 item (since the method disregards the slots max stack size)
                    stack.shrink(transferAmount); //make sure the original stack gets shrunken down

                    //exit if there's nothing left
                    if(stack.isEmpty()) {
                        slot.set(ItemStack.EMPTY);
                        return original;
                    }
                    wereItemsMoved = true;
                }
            }else if(stack.is(AllItems.BACTERIA_PETRI_DISH.get())){
                if(beInv.getStackInSlot(9).isEmpty()){
                    stack = beInv.insertItem(9, stack, false);
                    wereItemsMoved = true;
                }else if(beInv.getStackInSlot(11).isEmpty()){
                    stack = beInv.insertItem(11, stack, false);
                    wereItemsMoved = true;
                }
            }else if(MachineUtils.isHeatingItem(stack)){
                ItemStack fuelStack = beInv.getStackInSlot(13);

                if((fuelStack.isEmpty() || ItemStack.isSameItemSameTags(fuelStack, stack)) && fuelStack.getCount() < fuelStack.getMaxStackSize()){
                    stack = beInv.insertItem(13, stack, false);
                    wereItemsMoved = true;
                }
            }

            if(wereItemsMoved){
                slot.set(stack);
                return original;
            }
            return ItemStack.EMPTY;
        }

        public int getFuel(){return be.fuelTicks;}
        public int getProgress1(){return be.progress1;}
        public int getMaxProgress1(){return be.maxProgress1;}
        public int getProgress2(){return be.progress2;}
        public int getMaxProgress2(){return be.maxProgress2;}
    }

    public static class IncubatorScreen extends AbstractContainerScreen<IncubatorMenu>{
        public static final ResourceLocation INCUBATOR_BG = ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "textures/gui/container/incubator.png");

        public static final Vector2i HEAT_SYMBOL_SIZE = new Vector2i(15, 16);
        public static final Vector2i PROGRESS_BAR_SIZE = new Vector2i(23, 16);

        public IncubatorScreen(IncubatorMenu menu, Inventory inv, Component title){
            super(menu,inv,title);
            this.imageWidth = 176;
            this.imageHeight = 166;
        }

        private int getHeatSymbolScaled(){
            int amount = (int)(menu.getFuel() * (HEAT_SYMBOL_SIZE.y/(float)IncubatorEntity.MAX_FUEL));
            return menu.getFuel() == 0 ? 0 : amount == 0 ? 1 : amount;
        }

        private int getProgress1Scaled(){
            return menu.getMaxProgress1() == 0 ? 0 : (int)(menu.getProgress1()*(PROGRESS_BAR_SIZE.x/(float)menu.getMaxProgress1()));
        }

        private int getProgress2Scaled(){
            return menu.getMaxProgress2() == 0 ? 0 : (int)(menu.getProgress2()*(PROGRESS_BAR_SIZE.x/(float)menu.getMaxProgress2()));
        }

        @Override
        protected void renderBg(GuiGraphics gfx, float partialTicks, int mouseX, int mouseY) {
            gfx.blit(INCUBATOR_BG, leftPos, topPos, 0, 0, imageWidth, imageHeight);

            int heatSymbolScale = getHeatSymbolScaled();
            int progress1Scale = getProgress1Scaled();
            int progress2Scale = getProgress2Scaled();

            if(heatSymbolScale > 0){
                gfx.blit(
                    INCUBATOR_BG,
                    leftPos+109, topPos+47+(HEAT_SYMBOL_SIZE.y-heatSymbolScale),
                    176, 17+HEAT_SYMBOL_SIZE.y-heatSymbolScale,
                    HEAT_SYMBOL_SIZE.x, heatSymbolScale
                );
            }

            if(progress1Scale > 0){
                gfx.blit(
                    INCUBATOR_BG,
                    leftPos+128,topPos+7,
                    176,0,
                    progress1Scale, PROGRESS_BAR_SIZE.y
                );
            }

            if(progress2Scale > 0){
                gfx.blit(
                    INCUBATOR_BG,
                    leftPos+128,topPos+30,
                    176,0,
                    progress2Scale, PROGRESS_BAR_SIZE.y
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
}
