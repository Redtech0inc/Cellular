package com.cellular.cellular.machines;

import javax.annotation.Nullable;

import org.joml.Vector2i;

import com.cellular.cellular.AllBlockEntities;
import com.cellular.cellular.AllItems;
import com.cellular.cellular.AllMenus;
import com.cellular.cellular.Cellular;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseBehaviourComponent;
import com.cellular.cellular.essentials.GeneSequence;
import com.cellular.cellular.helpers.AutoSaveItemHandler;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.LevelHandler;
import com.cellular.cellular.helpers.MachineUtils;
import com.cellular.cellular.helpers.SyringeItem;
import com.cellular.cellular.helpers.ValueTab;
import com.cellular.cellular.helpers.RenderUtils.RenderableComponent;
import com.cellular.cellular.helpers.slots.GhostSlot;
import com.cellular.cellular.helpers.slots.RestrictedSlot;
import com.cellular.cellular.helpers.slots.TakeOnlySlot;
import com.cellular.cellular.network.CellularNetwork;
import com.cellular.cellular.network.ConvertGeneSequencePacket;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.cellular.cellular.helpers.buttons.AbstractComponentButton;
import com.cellular.cellular.helpers.buttons.IconButton;
import com.cellular.cellular.helpers.buttons.OutlineType;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public class GeneSequencer {
    public static class GeneSequencerBlock extends BaseEntityBlock {

        public static final VoxelShape COLLISION_SHAPE = Block.box(0, 0, 0, 16, 5, 16);

        public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

        public GeneSequencerBlock(Properties args) {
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
        public void onRemove(BlockState oldBlockState, Level level, BlockPos pos, BlockState newState, boolean isMoving) {

            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof GeneSequencerEntity geneSequencer) {
                geneSequencer.dropItems();
            }

            super.onRemove(oldBlockState, level, pos, newState, isMoving);
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (!level.isClientSide) {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof GeneSequencerEntity geneSequencer) {
                    NetworkHooks.openScreen(
                        (ServerPlayer) player,
                        geneSequencer,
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
            return new GeneSequencerEntity(pos, state);
        }

        @Override
        public RenderShape getRenderShape(BlockState state) {
            return RenderShape.MODEL; // Force it to render as a normal block model
        }
    }

    public static class GeneSequencerEntity extends BlockEntity implements MenuProvider {

        public static final int INV_SIZE = 3;

        private ItemStackHandler inventory = new AutoSaveItemHandler(this, INV_SIZE);

        private LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(() -> inventory);

        public GeneSequencerEntity(BlockPos pos, BlockState state) {
            super(AllBlockEntities.GENE_SEQUENCER.get(), pos, state);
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

        @Override
        public Component getDisplayName() {
            return Component.translatable("block.cellular.gene_sequencer");
        }

        @Override
        @Nullable
        public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
            return new GeneSequencerMenu(id, inv, this);
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            tag.put("Inventory", inventory.serializeNBT());
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            inventory.deserializeNBT(tag.getCompound("Inventory"));
        }

        public void dropItems() {
            for (int i = 0; i < inventory.getSlots(); i++) {
                LevelHandler.spawnItemStack(level, getBlockPos(), inventory.getStackInSlot(i).copy());
            }
        }

        public void convert(ResourceLocation componentID) {
            inventory.extractItem(1, 1, false);

            ItemStack output = new ItemStack(AllItems.GENE_SEQUENCE.get());
            GeneSequence.setSequence(output, componentID);
            inventory.insertItem(2, output, false);
        }

        public ItemStackHandler getInv() {
            return inventory;
        }
    }

    public static class GeneSequencerMenu extends AbstractContainerMenu {

        private final GeneSequencerEntity be;

        //CLIENT SIDE CONSTRUCTOR
        public GeneSequencerMenu(int id, Inventory inv, GeneSequencerEntity be) {
            super(AllMenus.GENE_SEQUENCER_MENU.get(), id);
            this.be = be;

            IItemHandler inventory = be.getInv();

            addSlot(new GhostSlot(inventory, 0, 172, 99));

            addSlot(new RestrictedSlot(inventory, 1, 198, 13, AllItems.GENE_SEQUENCE.get(), AllItems.MEMORY_CARD.get()));
            addSlot(new TakeOnlySlot(inventory, 2, 198, 59));

            Helpers.createPlayerInv(inv, this::addSlot, 23, 41);
        }

        //SERVER SIDE CONSTRUCTOR
        public GeneSequencerMenu(int id, Inventory inv, FriendlyByteBuf data) {
            this(id, inv, (GeneSequencerEntity) inv.player.level().getBlockEntity(data.readBlockPos()));
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            Inventory inv = player.getInventory();
            ItemStackHandler beInv = be.getInv();

            if(index < GeneSequencerEntity.INV_SIZE){
                if(index == 0){
                    beInv.setStackInSlot(0, ItemStack.EMPTY);
                    return ItemStack.EMPTY;
                }else{
                    return MachineUtils.MoveStackFromBEToPlayerInv(inv, beInv, index);
                }
            }

            Slot slot = this.slots.get(index);
            if(!slot.hasItem()) return ItemStack.EMPTY;
            ItemStack stack = slot.getItem().copy(); //the item the player shift-clicked

            ItemStack original = stack.copy();
            boolean wereItemsMoved = false;

            ItemStack cardSlot = beInv.getStackInSlot(1);
            if(stack.is(AllItems.BLOOD_SAMPLE.get()) || stack.is(AllItems.BACTERIA_PETRI_DISH.get())){
                beInv.setStackInSlot(0, stack.copy());
                return ItemStack.EMPTY;
            }else if((stack.is(AllItems.MEMORY_CARD.get()) || stack.is(AllItems.GENE_SEQUENCE.get())) && cardSlot.getCount() < cardSlot.getMaxStackSize() && (cardSlot.isEmpty() || ItemStack.isSameItemSameTags(stack, cardSlot))){
                stack = beInv.insertItem(1, stack, false);
                wereItemsMoved = true;
            }

            if(wereItemsMoved){
                slot.set(stack);
                return original;
            }
            return ItemStack.EMPTY;
        }

        private boolean hasMemoryCard() {
            ItemStack stack = be.getInv().getStackInSlot(1);
            return stack.is(AllItems.MEMORY_CARD.get()) || stack.is(AllItems.GENE_SEQUENCE.get());
        }

        public boolean canConvert(){
            return be.getInv().getStackInSlot(2).isEmpty() && hasMemoryCard();
        }

        public BlockPos getBEPos() {
            return be.getBlockPos();
        }

        public ItemStack getSample() {
            ItemStack stack = be.getInv().getStackInSlot(0);
            if (!stack.is(AllItems.BLOOD_SAMPLE.get()) && !stack.is(AllItems.BACTERIA_PETRI_DISH.get())) return ItemStack.EMPTY;
            return stack;
        }

        public boolean hasSample() {
            return !getSample().isEmpty();
        }

        public int getDiseaseCount() {
            ItemStack sample = getSample();
            if (sample.isEmpty()) return 0;

            ListTag diseasesTag = SyringeItem.getDiseaseListTagOrNull(sample);
            if (diseasesTag == null) return 0;
            if (diseasesTag.isEmpty()) return 0;

            return diseasesTag.size();
        }

        @Nullable
        public Disease getDiseaseFromSampleOrNull(int index) {
            ItemStack sample = getSample();
            if (sample.isEmpty()) return null;

            ListTag diseasesTag = SyringeItem.getDiseaseListTagOrNull(sample);
            if (diseasesTag == null) return null;
            if (diseasesTag.isEmpty()) return null;

            int line = Math.min(diseasesTag.size() - 1, Math.max(index, 0));
            if (!(diseasesTag.get(line) instanceof CompoundTag diseaseTag)) return null;

            return Disease.fromTag(diseaseTag);
        }

        public GeneSequencerTab getSymptomsTab(int diseaseIndex){
            GeneSequencerTab tab = new GeneSequencerTab(GeneSequencerScreen.LINE_COUNT);

            ItemStack sample = getSample();
            if(sample.isEmpty()) return null;

            ListTag diseasesListTag = SyringeItem.getDiseaseListTagOrNull(sample);
            if(diseasesListTag == null) return null;
            if(diseasesListTag.isEmpty()) return null;

            Tag tag = diseasesListTag.get(diseaseIndex);

            if(!(tag instanceof CompoundTag diseaseTag)) return null;
            Disease disease = Disease.fromTag(diseaseTag);
            if(disease == null) return null;

            disease.getBehaviour().getSymptoms().forEach((symptom,severity)->tab.addText(symptom));

            return tab;
        }

        public GeneSequencerTab getEffectsTab(int diseaseIndex){
            GeneSequencerTab tab = new GeneSequencerTab(GeneSequencerScreen.LINE_COUNT);

            ItemStack sample = getSample();
            if(sample.isEmpty()) return null;

            ListTag diseasesListTag = SyringeItem.getDiseaseListTagOrNull(sample);
            if(diseasesListTag == null) return null;
            if(diseasesListTag.isEmpty()) return null;

            Tag tag = diseasesListTag.get(diseaseIndex);

            if(!(tag instanceof CompoundTag diseaseTag)) return null;
            Disease disease = Disease.fromTag(diseaseTag);
            if(disease == null) return null;

            disease.getBehaviour().getEffects().forEach((effect,severity)->tab.addText(effect));

            return tab;
        }

        /*public IItemHandler getInv(){return be.getInv();}*/

        //public GeneSequencerEntity getBe(){return be;}
    }

    public static class GeneSequencerTab extends ValueTab<DiseaseBehaviourComponent>{

        public GeneSequencerTab(int lineCount, List<List<DiseaseBehaviourComponent>> pages){
            super(lineCount, pages);
        }

        public GeneSequencerTab(int lineCount){
            super(lineCount);
        }
    }

    public static class GeneSequencerScreen extends AbstractContainerScreen<GeneSequencerMenu> {
        private static final UnaryOperator<Style> ADVANCED_COLOR_OP = s -> s.withColor(0x00FFFF);

        public static final ResourceLocation GENE_SEQUENCER_BG = ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "textures/gui/container/gene_sequencer.png");
        public static final ResourceLocation BUTTON_ICONS = ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "textures/gui/utils/button_icons.png");

        public static final int LINE_COUNT = 5;

        private final List<GeneSequenceButton> lines = new ArrayList<>();
        private final ResourceLocation[] IDs = new ResourceLocation[LINE_COUNT];

        private ItemStack sample = ItemStack.EMPTY;
        private ResourceLocation selectedID = null;
        private int diseaseIndex = 0;
        private int diseaseCount = 0;
        private int page = 0;
        private boolean screenChanged = false;
        private Tab selectedTab = Tab.NONE;
        private GeneSequencerTab currentTab;

        private IconButton symptomsButton;
        private IconButton effectsButton;
        private IconButton checkButton;

        private IconButton previousPageButton;
        private IconButton nextPageButton;
        private IconButton previousDiseaseButton;
        private IconButton nextDiseaseButton;

        private ImmutableList<IconButton> tabButtons;

        private ImmutableList<IconButton> arrowButtons;

        private final RenderableComponent emptyTabText;
        private final RenderableComponent diseaseIndexDisplay;

        public static enum Tab{
            NONE,
            SYMPTOMS,
            EFFECTS
        }

        private final ImmutableMap<Tab, Function<Integer, GeneSequencerTab>> tabSups = ImmutableMap.of(
            Tab.SYMPTOMS, menu::getSymptomsTab,
            Tab.EFFECTS, menu::getEffectsTab
        );
        
        private final Consumer<IconButton> RESET_BUTTONS_TASK = sb -> {
            for (IconButton button : tabButtons) {
                if (button == sb) continue;
                button.resetState();
            }
        };

        private final BiFunction<IconButton, Tab, String> BUTTON_TASK = (b, t) -> {
            RESET_BUTTONS_TASK.accept(b);

            if (menu.hasSample()) {
                currentTab = tabSups.getOrDefault(t, i->null).apply(diseaseIndex);
                selectedTab = t;

                page = 0;
                if(currentTab == null) {
                    //Cellular.LOGGER.info("checked null check");
                    nextPageButton.setState(IconButton.STATE_INACTIVE);
                    screenChanged = true;
                    return IconButton.STATE_INACTIVE;
                }
                if(currentTab.getPageCount() == 0){
                    currentTab = null;
                    screenChanged = true;
                    return IconButton.STATE_INACTIVE;
                }
                if (currentTab.getPageCount() > 1) nextPageButton.setState(IconButton.STATE_ACTIVE);

                screenChanged = true;
            }

            return IconButton.STATE_INACTIVE;
        };
        //put in the buttons and get the tabs working |edit: done

        public class GeneSequenceButton extends AbstractComponentButton{

            private final int line;

            public GeneSequenceButton(int x, int y, int textWidth, Component narrationTitle, OutlineType outlineType, int outlineHue, int line){
                super(x, y, textWidth, narrationTitle, outlineType, outlineHue);

                this.line = line;
            }

            public GeneSequenceButton(int x, int y, int textWidth, Component narrationTitle, OutlineType outlineType, int outlineHue, int line, Component text){
                super(x, y, textWidth, narrationTitle, outlineType, outlineHue, text);

                this.line = line;
            }

            @Override
            public void onPress() {
                if(IDs.length <= line) throw new IllegalStateException("button does not have a corresponding place in array 'IDs' arrayLength:"+IDs.length+" buttonLine:"+line);
                if(currentTab == null) return;
                ResourceLocation id = IDs[line];
                if(id == null) return;
                selectedID = id;
            }
        }

        public GeneSequencerScreen(GeneSequencerMenu menu, Inventory inv, Component title) {
            super(menu, inv, title);
            this.imageWidth = 226;
            this.imageHeight = 207;

            this.titleLabelY -= 2;

            this.inventoryLabelY += 44;
            this.inventoryLabelX += 24;

            diseaseIndexDisplay = new RenderableComponent(40, 102, leftPos, topPos, Component.literal(""), ChatFormatting.WHITE, Component.literal(""), 3);

            symptomsButton = new IconButton(135, 91, leftPos, topPos, 30, 22, Component.literal("symptoms"), BUTTON_ICONS,
                s -> BUTTON_TASK.apply(symptomsButton, Tab.SYMPTOMS),
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(0, 56),
                    IconButton.STATE_HOVER, new Vector2i(30, 56),
                    IconButton.STATE_INACTIVE, new Vector2i(60, 56)
                )
            );
            effectsButton = new IconButton(103, 91, leftPos, topPos, 30, 22, Component.literal("effects"), BUTTON_ICONS,
                s -> BUTTON_TASK.apply(effectsButton, Tab.EFFECTS),
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(0, 79),
                    IconButton.STATE_HOVER, new Vector2i(30, 79),
                    IconButton.STATE_INACTIVE, new Vector2i(60, 79)
                )
            );
            checkButton = new IconButton(195, 86, leftPos, topPos, 23, 23, Component.literal("convert sequence"), BUTTON_ICONS,
                s->{
                    if(selectedID == null || !menu.canConvert()) return IconButton.STATE_INACTIVE;
                    CellularNetwork.CHANNEL.sendToServer(new ConvertGeneSequencePacket(menu.getBEPos(), selectedID));
                    return IconButton.STATE_ACTIVE;
                },
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(159, 0),
                    IconButton.STATE_HOVER, new Vector2i(182, 0),
                    IconButton.STATE_INACTIVE, new Vector2i(205, 0)
                )
            );

            previousPageButton = new IconButton(171, 60, leftPos, topPos, 16, 16, Component.literal("previous page"), BUTTON_ICONS,
                s -> {
                    if (currentTab == null) return IconButton.STATE_INACTIVE;
                    if (page > 0) {
                        page--;
                        screenChanged = true;
                    }
                    if (page < currentTab.getPageCount() - 1) nextPageButton.setState(IconButton.STATE_ACTIVE);
                    return page <= 0 ? IconButton.STATE_INACTIVE : IconButton.STATE_ACTIVE;
                },
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(0, 0),
                    IconButton.STATE_HOVER, new Vector2i(16, 0),
                    IconButton.STATE_INACTIVE, new Vector2i(32, 0)
                ),
                IconButton.STATE_INACTIVE
            );
            nextPageButton = new IconButton(171, 77, leftPos, topPos, 16, 16, Component.literal("next page"), BUTTON_ICONS,
                s -> {
                    if (currentTab == null) return IconButton.STATE_INACTIVE;
                    if (page < currentTab.getPageCount() - 1) {
                        page++;
                        screenChanged = true;
                    }
                    if (currentTab.getPageCount() > 1) previousPageButton.setState(IconButton.STATE_ACTIVE);
                    return page >= currentTab.getPageCount() - 1 ? IconButton.STATE_INACTIVE : IconButton.STATE_ACTIVE;
                },
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(0, 16),
                    IconButton.STATE_HOVER, new Vector2i(16, 16),
                    IconButton.STATE_INACTIVE, new Vector2i(32, 16)
                ),
                IconButton.STATE_INACTIVE
            );
            nextDiseaseButton = new IconButton(85, 97, leftPos, topPos, 16, 16, Component.literal("next disease"), BUTTON_ICONS,
                s -> {
                    if (currentTab == null) return IconButton.STATE_INACTIVE;
                    if (diseaseIndex < diseaseCount - 1) {
                        diseaseIndex++;
                        diseaseIndexDisplay.setText(Component.literal((diseaseIndex + 1) + "/" + diseaseCount).withStyle(ADVANCED_COLOR_OP));

                        currentTab = tabSups.getOrDefault(selectedTab, i->null).apply(diseaseIndex);
                        screenChanged = true;
                    }
                    if (diseaseCount > 1) previousDiseaseButton.setState(IconButton.STATE_ACTIVE);
                    return diseaseIndex >= diseaseCount - 1 ? IconButton.STATE_INACTIVE : IconButton.STATE_ACTIVE;
                },
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(49, 16),
                    IconButton.STATE_HOVER, new Vector2i(65, 16),
                    IconButton.STATE_INACTIVE, new Vector2i(81, 16)
                ),
                IconButton.STATE_INACTIVE
            );
            previousDiseaseButton = new IconButton(67, 97, leftPos, topPos, 16, 16, Component.literal("previous disease"), BUTTON_ICONS,
                s -> {
                    if (currentTab == null) return IconButton.STATE_INACTIVE;
                    if (diseaseIndex > 0) {
                        diseaseIndex--;
                        diseaseIndexDisplay.setText(Component.literal((diseaseIndex + 1) + "/" + diseaseCount).withStyle(ADVANCED_COLOR_OP));

                        currentTab = tabSups.getOrDefault(selectedTab, i->null).apply(diseaseIndex);
                        screenChanged = true;
                    }
                    if (diseaseIndex < diseaseCount - 1) nextDiseaseButton.setState(IconButton.STATE_ACTIVE);
                    return diseaseIndex <= 0 ? IconButton.STATE_INACTIVE : IconButton.STATE_ACTIVE;
                },
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(49, 0),
                    IconButton.STATE_HOVER, new Vector2i(65, 0),
                    IconButton.STATE_INACTIVE, new Vector2i(81, 0)
                ),
                IconButton.STATE_INACTIVE
            );

            tabButtons = ImmutableList.of(
                symptomsButton,
                effectsButton
            );

            arrowButtons = ImmutableList.of(
                previousPageButton,
                nextPageButton,
                previousDiseaseButton,
                nextDiseaseButton
            );

            for (int i = 0; i < LINE_COUNT; i++) {
                GeneSequenceButton button = new GeneSequenceButton(
                    0, 0,
                    25,
                    Component.literal("selectable text"),
                    OutlineType.DEFAULT, 0xFF00FFFF,
                    i
                );
                button.setVisible(false);
                lines.add(button);
            }

            emptyTabText = new RenderableComponent(11,14,leftPos,topPos,Component.translatable("screen.cellular.analyzer.insert_sample").withStyle(ADVANCED_COLOR_OP),ChatFormatting.WHITE,Component.literal(""),25);
        }

        private void repositionLines() {
            for(int i = 0; i < lines.size(); i++) {
                GeneSequenceButton button = lines.get(i);
                button.setX(leftPos+8);
                button.setY(topPos+14+(14*i+i));
                addRenderableWidget(button);
            }
        }

        private void resetScreen(){
            for(int i=0;i<LINE_COUNT;i++){
                GeneSequenceButton button = lines.get(i);
                button.setText(null);
                button.setVisible(false);
                IDs[i] = null;
            }
            selectedID = null;
            screenChanged = false;

            if (!sample.isEmpty()) emptyTabText.setText(Component.translatable("screen.cellular.analyzer.data_not_found").withStyle(ADVANCED_COLOR_OP));
            else emptyTabText.setText(Component.translatable("screen.cellular.analyzer.insert_sample").withStyle(ADVANCED_COLOR_OP));
        }

        private void updateScreen(){
            if(!screenChanged) return;

            if(currentTab.getPageCount() == 0) {
                screenChanged = true;
                currentTab = null;
                page = 0;
                return;
            }

            if (page >= currentTab.getPageCount()) page = currentTab.getPageCount() - 1;

            Disease disease = menu.getDiseaseFromSampleOrNull(diseaseIndex);
            if(disease == null) {
                screenChanged = true;
                currentTab = null;
                return;
            }

            emptyTabText.setText((Component)null);
            selectedID = null;
            //Cellular.LOGGER.info("current page:{}, index:{}",page,diseaseIndex);
            List<DiseaseBehaviourComponent> components = currentTab.getLines(page);
            //Cellular.LOGGER.info("components: {} size({})",components.toArray(),components.size());
            for(int i=0;i<LINE_COUNT;i++){
                if(components.size() <= i) break;
                //Cellular.LOGGER.info("iteration: {}",i);

                GeneSequenceButton button = lines.get(i);
                button.setVisible(false); //initial pose: invisible so unused buttons disappear

                DiseaseBehaviourComponent component = components.get(i);
                if(component == null) break;

                IDs[i] = component.getId();

                button.setText(
                    Component.literal("").withStyle(ChatFormatting.RESET).append(
                        component.getName().copy().withStyle(ChatFormatting.BOLD)
                    ).append(Component.literal(" : ")).append(
                        Component.literal(""+disease.getBehaviour().getBehaviourComponentSeverity(component))
                    )
                );
                button.setVisible(true); //now set visible cause confirmed used
            }
            screenChanged = false;
        }

        @Override
        protected void init() {
            super.init();

            checkButton.updatePos(leftPos, topPos);
            addRenderableWidget(checkButton);

            for (IconButton button : tabButtons) {
                button.updatePos(leftPos, topPos);
                addRenderableWidget(button);
            }

            for(IconButton button : arrowButtons){
                button.updatePos(leftPos, topPos);
                addRenderableWidget(button);
            }

            diseaseIndexDisplay.updatePos(leftPos, topPos);
            addRenderableOnly(diseaseIndexDisplay);

            emptyTabText.updatePos(leftPos, topPos);
            addRenderableOnly(emptyTabText);

            repositionLines();
        }

        @Override
        protected void renderBg(GuiGraphics gfx, float partialTicks, int mouseX, int mouseY) {
            gfx.blit(GENE_SEQUENCER_BG, leftPos, topPos, 0, 0, imageWidth, imageHeight);

            if(currentTab != null) updateScreen(); //when screenChanged is true will use currentTab to set the lines
            else if(screenChanged) {
                resetScreen();
            }

            String checkButtonState = checkButton.getState();
            if(selectedID == null && checkButtonState.equals(IconButton.STATE_ACTIVE)) checkButton.setState(IconButton.STATE_INACTIVE);
            else if(selectedID != null && !checkButtonState.equals(IconButton.STATE_ACTIVE)) checkButton.setState(IconButton.STATE_ACTIVE);
            
            if(sample != menu.getSample()){
                currentTab = null;
                screenChanged = true;
                sample = menu.getSample();
                diseaseCount = menu.getDiseaseCount();
                diseaseIndex = 0;

                previousDiseaseButton.setState(IconButton.STATE_INACTIVE);
                if (diseaseCount > 1) nextDiseaseButton.setState(IconButton.STATE_ACTIVE);
                else nextDiseaseButton.setState(IconButton.STATE_INACTIVE);
                if (sample != ItemStack.EMPTY){
                    symptomsButton.onPress();
                    diseaseIndexDisplay.setText(Component.literal((diseaseIndex + 1) + "/" + diseaseCount).withStyle(ADVANCED_COLOR_OP));
                }else diseaseIndexDisplay.setText((Component)null);
            }else if (menu.hasSample() && currentTab == null) {
                currentTab = menu.getSymptomsTab(0);
                screenChanged = true;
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