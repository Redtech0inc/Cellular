package com.cellular.cellular.machines;

import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import org.joml.Vector2i;

import com.cellular.cellular.AllBlockEntities;
import com.cellular.cellular.AllItems;
import com.cellular.cellular.AllMenus;
import com.cellular.cellular.Cellular;
import com.cellular.cellular.bacteria.CrisprCas;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.disease.effects.DiseaseEffects;
import com.cellular.cellular.disease.symptoms.Symptoms;
import com.cellular.cellular.essentials.GeneSequence;
import com.cellular.cellular.helpers.AutoSaveItemHandler;
import com.cellular.cellular.helpers.HeatUtils;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.LevelHandler;
import com.cellular.cellular.helpers.MachineUtils;
import com.cellular.cellular.helpers.SyringeItem;
import com.cellular.cellular.helpers.buttons.IconButton;
import com.cellular.cellular.helpers.slots.RestrictedSlot;
import com.cellular.cellular.helpers.slots.TakeOnlySlot;
import com.cellular.cellular.network.CellularNetwork;
import com.cellular.cellular.network.ChangeCrisprDishPacket;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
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
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.IForgeRegistry;

public class CrisprLab {

    public static final VoxelShape COLLISION_SHAPE = Block.box(0, 0, 0, 16, 3, 16);

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    
    public static class CrisprLabBlock extends BaseEntityBlock{

        public CrisprLabBlock(Properties args){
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
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return type == AllBlockEntities.CRISPR_LAB.get()
            ? (lvl, pos, st, t) -> CrisprLabEntity.tick(lvl, pos, st, (CrisprLabEntity)t)
            : null;
        }

        @Override
        public void onRemove(BlockState oldBlockState, Level level, BlockPos pos, BlockState newState, boolean isMoving) {

            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof CrisprLabEntity lab){
                lab.dropItems();
            }

            super.onRemove(oldBlockState, level, pos, newState, isMoving);
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (!level.isClientSide) {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof CrisprLabEntity lab) {
                    NetworkHooks.openScreen(
                        (ServerPlayer) player,
                        lab,
                        pos
                    );
                }
            }
            return InteractionResult.SUCCESS;
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
            return COLLISION_SHAPE;
        }

        @Override
        @Nullable
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new CrisprLabEntity(pos, state);
        }

        @Override
        public RenderShape getRenderShape(BlockState state) {
            return RenderShape.MODEL; //Force it to render as a normal block model
        }
    }

    public static class CrisprLabEntity extends BlockEntity implements MenuProvider{

        public static final int INV_SIZE = 7;

        private ItemStackHandler inventory = new AutoSaveItemHandler(this, INV_SIZE);
        private LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(() -> inventory);

        public static final int MAX_PROGRESS = 1800;
        public static final int MAX_FUEL = 1200; //1 minute of fuel
        private int tempOffset = 0;
        public int progress = 0;
        public int fuelTicks = 0;

        public CrisprLabEntity(BlockPos pos, BlockState state){
            super(AllBlockEntities.CRISPR_LAB.get(), pos, state);
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            if (cap == ForgeCapabilities.ITEM_HANDLER) {
                return inventoryCap.cast();
            }
            return super.getCapability(cap, side);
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

        public static void tick(Level level, BlockPos pos, BlockState state, CrisprLabEntity be){
            if(level.isClientSide) return;

            RandomSource random = level.getRandom();
            SimpleContainer container = Helpers.getContainer(be.inventory);
            
            ItemStack crisprDish = container.getItem(3);
            CompoundTag crisprNbt = crisprDish.getTag();

            ItemStack input = container.getItem(4);
            ItemStack output = container.getItem(5);

            boolean canWork = 
                crisprNbt != null && //constitutes that the stack is not empty (since ItemStack.EMPTY does not have a tag)
                !input.isEmpty() &&
                output.isEmpty() &&
                crisprNbt.contains(CrisprCas.SEQUENCE_A_TAG,Tag.TAG_STRING) &&
                crisprNbt.contains(CrisprCas.SEQUENCE_B_TAG,Tag.TAG_STRING) &&
                !HeatUtils.isDead(crisprNbt);
            boolean useFuel = canWork && be.fuelTicks < 1;

            ItemStack fuelItemStack = container.getItem(6);
            if(useFuel && !fuelItemStack.isEmpty()){
                be.inventory.extractItem(6, 1, false);
                be.fuelTicks = MAX_FUEL;
                be.setChanged();
            }
            be.fuelTicks--; //take 1 fuel tick

            if(be.fuelTicks > 0){
                if(be.tempOffset == 0) be.tempOffset = random.nextInt(5, 51);
                int limit = HeatUtils.comfortTemp()+be.tempOffset;
                HeatUtils.heat(crisprDish, 1, limit);
                HeatUtils.heat(input, 1, limit);
                if(!output.isEmpty()) HeatUtils.heat(output, 1, limit);
            }else if(be.fuelTicks < 1){
                boolean changed = false;

                if(HeatUtils.simulateTemp(crisprDish, level, null)) changed = true;
                if(HeatUtils.simulateTemp(input, level, null)) changed = true;
                if(HeatUtils.simulateTemp(output, level, null)) changed = true;

                if(changed) be.setChanged();
            }

            if(be.progress < CrisprLabEntity.MAX_PROGRESS && canWork && HeatUtils.getTemp(crisprNbt) >= HeatUtils.comfortTemp()){
                be.progress++; //add 1 progress
            }else if(be.progress >= CrisprLabEntity.MAX_PROGRESS && canWork && HeatUtils.getTemp(crisprNbt) >= HeatUtils.comfortTemp()){
                ItemStack outputItem = applyCrispr(random, input, crisprNbt, be);
                if (output != null) {
                    be.inventory.setStackInSlot(5, outputItem.copy());
                    be.inventory.extractItem(4, 1, false);
                }
                be.progress = 0;
                be.setChanged();
                return; //we can return here case the last if clause is always going to be false
            }else if(be.progress > 0){
                be.progress--; //revert progress if it can't do anything
            }

            if(be.progress > 0 && be.progress%10 == 0){
                be.setChanged();
            }
        }

        @Nullable
        private static ItemStack applyCrispr(RandomSource random, ItemStack input, CompoundTag crisprNbt, CrisprLabEntity be){
            if(random.nextDouble() < 0.05) return input; //5% chance to fail and do nothing
            
            List<Disease> diseases = SyringeItem.getDiseaseList(input);

            if(diseases.isEmpty()) return input; //still works since technically crispr did it's thing! (nothing case nothing to edit)

            ResourceLocation seqAID = ResourceLocation.tryParse(crisprNbt.getString(CrisprCas.SEQUENCE_A_TAG));
            ResourceLocation seqBID = ResourceLocation.tryParse(crisprNbt.getString(CrisprCas.SEQUENCE_B_TAG));

            if(seqAID == null || seqBID == null) return input; //crispr malfunctioned

            final IForgeRegistry<Symptom> symptomRegistry = Symptoms.DISEASE_SYMPTOMS_REGISTRY.getOrThrow();
            final IForgeRegistry<DiseaseEffect> effectRegistry = DiseaseEffects.DISEASE_EFFECTS_REGISTRY.getOrThrow();
            ListTag output = new ListTag();

            for (Disease disease : diseases){
                DiseaseBehaviour behaviour = disease.getBehaviour();

                int replacementSeverity = 0; //<=0 -> no indicator found | >0 -> indicator found
                
                //begin with sequence B (the indicator)
                if(symptomRegistry.containsKey(seqBID)){
                    Symptom symptom = symptomRegistry.getValue(seqBID);

                    replacementSeverity = behaviour.getSymptomSeverity(symptom);
                    behaviour.removeSymptom(symptom);

                }else if(effectRegistry.containsKey(seqBID)){
                    DiseaseEffect effect = effectRegistry.getValue(seqBID);

                    replacementSeverity = behaviour.getEffectSeverity(effect);
                    behaviour.removeEffect(effect);
                }

                //now do sequence A (the replacement component)
                if(replacementSeverity > 0){
                    if(symptomRegistry.containsKey(seqAID)){
                        Symptom symptom = symptomRegistry.getValue(seqAID);

                        behaviour.setSymptom(symptom, replacementSeverity);
                    }else if(effectRegistry.containsKey(seqAID)){
                        DiseaseEffect effect = effectRegistry.getValue(seqAID);

                        behaviour.setEffect(effect, replacementSeverity);
                    }
                }

                output.add(disease.save(new CompoundTag()));
            }

            SyringeItem.setDiseasesListTag(input, output);

            return input;
        }

        @Override
        public Component getDisplayName() {
            return Component.translatable("block.cellular.crispr_lab");
        }

        @Override
        @Nullable
        public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
            return new CrisprLabMenu(id, inv, this);
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            tag.putInt("FuelTicks", fuelTicks);
            tag.putInt("Progress", progress);
            tag.put("Inventory", inventory.serializeNBT());
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            fuelTicks = tag.getInt("FuelTicks");
            progress = tag.getInt("Progress");
            inventory.deserializeNBT(tag.getCompound("Inventory"));
        }

        public void dropItems() {
            for (int i = 0; i < inventory.getSlots(); i++) {
                LevelHandler.spawnItemStack(level, getBlockPos(), inventory.getStackInSlot(i).copy());
            }
        }

        public IItemHandler getInv() {
            return inventory;
        }

        public void changeCrisprDish(){
            ItemStack output = inventory.getStackInSlot(2);
            if(output.is(AllItems.BACTERIA_PETRI_DISH.get())){
                int color = output.getOrCreateTag().getInt("Color");

                output = new ItemStack(AllItems.CRISPR_PETRI_DISH.get());

                CompoundTag nbt = output.getOrCreateTag();
                nbt.putInt("Color", color);
                output.setTag(nbt);
            }

            CompoundTag nbt = output.getOrCreateTag();

            CompoundTag seqATag = inventory.getStackInSlot(0).getTag();
            if(seqATag != null && seqATag.contains(GeneSequence.SEQUENCE_TAG_NAME, GeneSequence.SEQUENCE_TAG_TYPE)){
                nbt.put(CrisprCas.SEQUENCE_A_TAG, seqATag.get(GeneSequence.SEQUENCE_TAG_NAME));
                //inventory.setStackInSlot(0, new ItemStack(AllItems.EMPTY_MEMORY_CARD.get()));
            }
            CompoundTag seqBTag = inventory.getStackInSlot(1).getTag();
            if(seqBTag != null && seqBTag.contains(GeneSequence.SEQUENCE_TAG_NAME, GeneSequence.SEQUENCE_TAG_TYPE)){
                nbt.put(CrisprCas.SEQUENCE_B_TAG, seqBTag.get(GeneSequence.SEQUENCE_TAG_NAME));
                //inventory.setStackInSlot(1, new ItemStack(AllItems.EMPTY_MEMORY_CARD.get()));
            }

            output.setTag(nbt);
            inventory.setStackInSlot(2, output);
        }
    }

    public static class CrisprLabMenu extends AbstractContainerMenu {

        private final CrisprLabEntity be;

        //CLIENT SIDE CONSTRUCTOR
        public CrisprLabMenu(int id, Inventory inv, CrisprLabEntity be){
            super(AllMenus.CRISPR_LAB_MENU.get(),id);
            this.be = be;

            IItemHandler inventory = be.getInv();

            addSlot(new RestrictedSlot(inventory, 0,10, 24, AllItems.GENE_SEQUENCE.get()));
            addSlot(new RestrictedSlot(inventory, 1,62, 24, AllItems.GENE_SEQUENCE.get()));

            addSlot(new RestrictedSlot(inventory, 2, 36, 52, AllItems.BACTERIA_PETRI_DISH.get(), AllItems.CRISPR_PETRI_DISH.get()));

            addSlot(new RestrictedSlot(inventory, 3,98, 36, AllItems.CRISPR_PETRI_DISH.get()));
            addSlot(new RestrictedSlot(inventory, 4, 150, 36, AllItems.BLOOD_TEST_TUBE.get(), AllItems.BLOOD_SAMPLE.get()));

            addSlot(new TakeOnlySlot(inventory, 5, 124, 7));

            addSlot(new RestrictedSlot(inventory, 6, 124, 63, MachineUtils.HEATING_ITEMS));

            addDataSlot(new DataSlot() {
                @Override
                public void set(int value) {
                    be.progress = value;
                }

                @Override
                public int get() {
                    return be.progress;
                }
            });

            addDataSlot(new DataSlot() {
                @Override
                public void set(int value) {
                    be.fuelTicks = value;
                }

                @Override
                public int get() {
                    return be.fuelTicks;
                }
            });

            Helpers.createPlayerInv(inv, this::addSlot);
        }

        //SERVER SIDE CONSTRUCTOR
        public CrisprLabMenu(int id, Inventory inv, FriendlyByteBuf data){
            this(id, inv, (CrisprLabEntity)inv.player.level().getBlockEntity(data.readBlockPos()));
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            //if(player.level().isClientSide) return ItemStack.EMPTY;

            Inventory inv = player.getInventory();
            IItemHandler beInv = be.getInv();

            if(index < CrisprLabEntity.INV_SIZE){
                return MachineUtils.MoveStackFromBEToPlayerInv(inv, beInv, index);
            }

            Slot slot = this.slots.get(index);
            if(!slot.hasItem()) return ItemStack.EMPTY;
            ItemStack stack = slot.getItem().copy(); //the item the player shift-clicked

            ItemStack original = stack.copy();
            boolean wereItemsMoved = false;

            if(stack.is(AllItems.GENE_SEQUENCE.get())){
                if(beInv.getStackInSlot(0).isEmpty()) {
                    stack = beInv.insertItem(0, stack, false);
                    wereItemsMoved = true;
                }else if(beInv.getStackInSlot(1).isEmpty()) {
                    stack = beInv.insertItem(1, stack, false);
                    wereItemsMoved = true;
                }

            }else if(stack.is(AllItems.BACTERIA_PETRI_DISH.get()) && beInv.getStackInSlot(2).isEmpty()){
                stack = beInv.insertItem(2, stack, false);
                wereItemsMoved = true;

            }else if(stack.is(AllItems.CRISPR_PETRI_DISH.get())){
                if(beInv.getStackInSlot(3).isEmpty()){
                    stack = beInv.insertItem(3, stack, false);
                    wereItemsMoved = true;
                }else if(beInv.getStackInSlot(2).isEmpty()){
                    stack = beInv.insertItem(2, stack, false);
                    wereItemsMoved = true;
                }

            }else if((stack.is(AllItems.BLOOD_TEST_TUBE.get()) || stack.is(AllItems.BLOOD_SAMPLE.get())) && beInv.getStackInSlot(4).isEmpty()){
                stack = beInv.insertItem(4, stack, false);
                wereItemsMoved = true;
            
            }else if(MachineUtils.isHeatingItem(stack)){
                ItemStack fuelStack = beInv.getStackInSlot(6);

                if((fuelStack.isEmpty() || ItemStack.isSameItemSameTags(fuelStack, stack)) && fuelStack.getCount() < fuelStack.getMaxStackSize()){
                    stack = beInv.insertItem(6, stack, false);
                    wereItemsMoved = true;
                }
            }

            if(wereItemsMoved){
                slot.set(stack);
                return original;
            }
            return ItemStack.EMPTY;
        }

        public boolean canConfirm(){
            IItemHandler inventory = be.getInv();
            
            Item sequence = AllItems.GENE_SEQUENCE.get();
            ItemStack output = inventory.getStackInSlot(2);

            return (inventory.getStackInSlot(0).is(sequence) || inventory.getStackInSlot(1).is(sequence)) && !output.isEmpty() && output.getCount() <= 1;
        }

        public BlockPos getPos(){
            return be.getBlockPos();
        }

        public int getHeatSymbolScaled(){
            int pixels = (int)(be.fuelTicks * (CrisprLabScreen.HEAT_SYMBOL_SIZE.y/(double)CrisprLabEntity.MAX_FUEL));
            return be.fuelTicks > 0 && pixels < 1 ? 1 : pixels; //make sure that there's at least 1 pixel as long as there are fuel ticks remaining
        }

        public int getProgressScaled(){
            return (int)(be.progress * (CrisprLabScreen.PROGRESS_BAR_SIZE.y/(double)(CrisprLabEntity.MAX_PROGRESS-10)));
        }
    }

    public static class CrisprLabScreen extends AbstractContainerScreen<CrisprLabMenu>{

        public static final ResourceLocation CRISPR_LAB_BG = ResourceLocation.fromNamespaceAndPath(Cellular.MODID,"textures/gui/container/crispr_lab.png");
        public static final ResourceLocation ICONS = ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "textures/gui/utils/button_icons.png");

        public static final Vector2i HEAT_SYMBOL_SIZE = new Vector2i(15, 16);
        public static final Vector2i PROGRESS_BAR_SIZE = new Vector2i(29, 19);

        private final IconButton confirmButton;

        public CrisprLabScreen(CrisprLabMenu menu, Inventory inv, Component title){
            super(menu, inv, title);
            this.imageWidth = 176;
            this.imageHeight = 166;

            confirmButton = new IconButton(60, 61, leftPos, topPos, 20, 20, Component.literal("confirm button"), ICONS,
                s->{
                    if(menu.canConfirm()){
                        CellularNetwork.CHANNEL.sendToServer(new ChangeCrisprDishPacket(menu.getPos()));
                        //return IconButton.STATE_INACTIVE; //items consumed -> inactive
                    }
                    return s;
                },
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(169,23),
                    IconButton.STATE_HOVER, new Vector2i(189, 23),
                    IconButton.STATE_INACTIVE, new Vector2i(209, 23)
                ),
                IconButton.STATE_INACTIVE
            );
        }

        @Override
        protected void init() {
            super.init();

            confirmButton.updatePos(leftPos, topPos);

            addRenderableWidget(confirmButton);
        }

        @Override
        protected void renderBg(GuiGraphics gfx, float partialTicks, int mouseX, int mouseY) {
            gfx.blit(CRISPR_LAB_BG, leftPos, topPos, 0, 0, imageWidth, imageHeight);

            if(confirmButton.getState().equals(IconButton.STATE_INACTIVE) && menu.canConfirm()){
                confirmButton.setState(IconButton.STATE_ACTIVE);
            }else if(confirmButton.getState().equals(IconButton.STATE_ACTIVE) && !menu.canConfirm()){
                confirmButton.setState(IconButton.STATE_INACTIVE);
            }

            int heatSymbolScale = menu.getHeatSymbolScaled();
            int progressScale = menu.getProgressScaled();

            if(heatSymbolScale > 0){
                gfx.blit(
                    CRISPR_LAB_BG,
                    leftPos+125, topPos+46+(HEAT_SYMBOL_SIZE.y-heatSymbolScale),
                    176, 20+HEAT_SYMBOL_SIZE.y-heatSymbolScale,
                    HEAT_SYMBOL_SIZE.x, heatSymbolScale
                );
            }

            if(progressScale > 0){
                gfx.blit(
                    CRISPR_LAB_BG,
                    leftPos+118, topPos+27+(PROGRESS_BAR_SIZE.y-progressScale),
                    176, PROGRESS_BAR_SIZE.y-progressScale,
                    PROGRESS_BAR_SIZE.x, progressScale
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
