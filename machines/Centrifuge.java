package com.cellular.cellular.machines;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.annotation.Nullable;

import com.cellular.cellular.AllBlockEntities;
import com.cellular.cellular.AllMenus;
import com.cellular.cellular.Cellular;
import com.cellular.cellular.helpers.AutoSaveItemHandler;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.LevelHandler;
import com.cellular.cellular.helpers.MachineUtils;
import com.cellular.cellular.helpers.slots.ConstrictedSlot;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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

public class Centrifuge {
    public static class CentrifugeBlock extends BaseEntityBlock{

        public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

        public CentrifugeBlock(Properties args){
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
        @Nullable
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new CentrifugeEntity(pos, state);
        }

        @Override
        public RenderShape getRenderShape(BlockState state) {
            return RenderShape.MODEL; // Force it to render as a normal block model
        }

        @Override
        public void onRemove(BlockState oldBlockState, Level level, BlockPos pos, BlockState newState , boolean isMoving) {

            BlockEntity be = level.getBlockEntity(pos);
            if(be instanceof CentrifugeEntity centrifuge){
                centrifuge.dropItems();
            }

            super.onRemove(oldBlockState, level, pos, newState, isMoving);
        }

        @Override 
        @Nullable
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return type == AllBlockEntities.CENTRIFUGE.get() 
            ? (lvl, pos, st, be) -> CentrifugeEntity.tick(lvl, pos, st, (CentrifugeEntity)be)
            : null;
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if(!level.isClientSide){
                BlockEntity be = level.getBlockEntity(pos);
                if(be instanceof CentrifugeEntity centrifuge){
                    NetworkHooks.openScreen(
                        (ServerPlayer) player,
                        centrifuge,
                        pos
                    );
                }
            }

            return InteractionResult.SUCCESS;
        }
    }

    public static class CentrifugeEntity extends BlockEntity implements MenuProvider{

        public static final int INV_SIZE = 8;
        public static final int MAX_PROGRESS = 600;

        public int progress = 0;

        public boolean isRunning = false;

        public static final Map<Item,Function<ItemStack,ItemStack>> CENTRIFUGE_ACTIONS = new HashMap<>();

        private ItemStackHandler inventory = new AutoSaveItemHandler(this, INV_SIZE);

        private LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(()-> inventory);

        public CentrifugeEntity(BlockPos pos, BlockState state){
            super(AllBlockEntities.CENTRIFUGE.get(), pos, state);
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

        @Override
        public Component getDisplayName() {
            return Component.translatable("block.cellular.centrifuge");
        }

        @Override
        @Nullable
        public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
            return new CentrifugeMenu(id, inv, this);
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            tag.put("Inventory", inventory.serializeNBT());
            tag.putInt("Progress", progress);
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            inventory.deserializeNBT(tag.getCompound("Inventory"));
            progress = tag.getInt("Progress");
        }

        public void dropItems(){
            for(int i=0; i<inventory.getSlots(); i++){
                LevelHandler.spawnItemStack(level, getBlockPos(), inventory.getStackInSlot(i).copy());
            }
        }

        public ItemStackHandler getInventory(){return inventory;}

        public static void registerItemCentrifugingAction(Item item, Function<ItemStack,ItemStack> action){
            if(!CENTRIFUGE_ACTIONS.containsKey(item)) CENTRIFUGE_ACTIONS.put(item, action);
            else throw new IllegalStateException("cannot add action for item "+item+" as it already is registered");
        }

        public static void tick(Level level, BlockPos pos, BlockState state, CentrifugeEntity be){
            if(level.isClientSide) return;

            SimpleContainer container = Helpers.getContainer(be.getInventory());

            be.isRunning = false;

            for(int i=0;i<container.getContainerSize();i++){
                ItemStack stack = container.getItem(i);
                Item item = stack.getItem();
                if(stack.isEmpty()) continue; //shouldn't transform an empty slot

                if(CENTRIFUGE_ACTIONS.containsKey(item)) be.isRunning = true;

                if(be.isRunning && be.progress >= MAX_PROGRESS && CENTRIFUGE_ACTIONS.containsKey(item)){ //include be.isRunning to make sure that CENTRIFUGE_ACTIONS.containsKey is true
                    ItemStack output = CENTRIFUGE_ACTIONS.getOrDefault(item,s->s).apply(stack.copy());

                    Helpers.copyDisplayTag(stack, output);

                    be.inventory.setStackInSlot(i, output);
                }
            }
            
            //count up as long as the machine runs and it ins't over max other wise reset
            if(be.isRunning && be.progress < MAX_PROGRESS) be.progress++;
            else if(be.progress > 0){
                if(be.progress % 60 == 0) be.setChanged();
                be.progress = 0;
            }

            //Cellular.LOGGER.info("progress {}",be.progress);
        }
    }

    public static class CentrifugeMenu extends AbstractContainerMenu{

        public static final int MAX_STACK_SIZE = 1;

        private final ContainerLevelAccess access;
        private final CentrifugeEntity be;

        //CLIENT SIDE CONSTRUCTOR
        public CentrifugeMenu(int id, Inventory inv, CentrifugeEntity be){
            super(AllMenus.CENTRIFUGE_MENU.get(), id);
            
            this.be = be;

            this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

            IItemHandler inventory = be.getInventory();

            addSlot(new ConstrictedSlot(inventory, 0, 87, 5, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 1, 64, 12, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 2, 110, 12, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 3, 57, 35, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 4, 117, 35, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 5, 64, 58, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 6, 110, 58, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 7, 87, 65, MAX_STACK_SIZE));

            Helpers.createPlayerInv(inv, this::addSlot);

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
        }

        public CentrifugeMenu(int id, Inventory inv, FriendlyByteBuf data){
            this(id, inv, (CentrifugeEntity)inv.player.level().getBlockEntity(data.readBlockPos()));
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            Inventory inv = player.getInventory();
            ItemStackHandler beInv = be.getInventory();

            if(index < CentrifugeEntity.INV_SIZE){
                return MachineUtils.MoveStackFromBEToPlayerInv(inv, beInv, index);
            }

            Slot slot = this.slots.get(index);
            if(!slot.hasItem()) return ItemStack.EMPTY;
            ItemStack stack = slot.getItem().copy(); //the item the player shift-clicked

            if(!CentrifugeEntity.CENTRIFUGE_ACTIONS.containsKey(stack.getItem())) return ItemStack.EMPTY;

            ItemStack original = stack.copy();
            boolean wereItemsMoved = false;

            for(int i=0;i<8;i++){
                ItemStack invStack = beInv.getStackInSlot(i);
                if(invStack.getCount() >= MAX_STACK_SIZE) continue; //these slots only accept 1(MAX_STACK_SIZE) item so this is fine

                int transferAmount = Math.min(stack.getCount(),MAX_STACK_SIZE-invStack.getCount());
                if(transferAmount <= 0) continue;

                beInv.insertItem(i, stack.copyWithCount(transferAmount), false);
                stack.shrink(transferAmount); //make sure the original stack gets shrunken down

                //exit if there's nothing left
                if(stack.isEmpty()) {
                    slot.set(ItemStack.EMPTY);
                    return original;
                }
                wereItemsMoved = true;
            }

            if(wereItemsMoved){
                slot.set(stack);
                return original;
            }
            return ItemStack.EMPTY;
        }

        public int getProgress(){
            return be.progress;
        }
    }

    public static class CentrifugeScreen extends AbstractContainerScreen<CentrifugeMenu>{
        public static final ResourceLocation CENTRIFUGE_BG = ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "textures/gui/container/centrifuge.png");

        public static final int PROGRESS_PHASES = 8;

        private int getPhase(){
            double threshold = CentrifugeEntity.MAX_PROGRESS / (float)PROGRESS_PHASES;
            threshold -= threshold*0.05; //just to make last phase != work complete to see the animation frame

            int progress = this.menu.getProgress();

            //Cellular.LOGGER.info("threshold: {}, progress: {}",threshold, progress);

            for(int i = PROGRESS_PHASES; i>0; i--){
                if((int)(threshold*i) <= progress) return i;
            }
            return 0;
        }

        public int getYForPhase(int phase){
            return (phase-1)*28;
        }

        public CentrifugeScreen(CentrifugeMenu menu, Inventory inv, Component title){
            super(menu,inv,title);
            this.imageWidth = 176;
            this.imageHeight = 166;
            /*this.titleLabelX = this.titleLabelX-4;
            this.inventoryLabelX = this.inventoryLabelX-3;*/
        }

        @Override
        protected void renderBg(GuiGraphics gfx, float partialTicks, int mouseX, int mouseY) {
            gfx.blit(CENTRIFUGE_BG, leftPos, topPos, 0, 0, imageWidth, imageHeight);

            int phase = getPhase();
            //Cellular.LOGGER.info("phase: {}",phase);
            if(phase > 0){
                gfx.blit(
                    CENTRIFUGE_BG,
                    leftPos+82, topPos+29,
                    177, getYForPhase(phase),
                    28, 28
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
