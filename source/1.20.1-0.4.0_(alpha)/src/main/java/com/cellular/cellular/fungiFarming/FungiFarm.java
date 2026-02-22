package com.cellular.cellular.fungiFarming;

import com.cellular.cellular.AllBlockEntities;
import com.cellular.cellular.AllItems;
import com.cellular.cellular.AllMenus;
import com.cellular.cellular.Cellular;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.LevelHandler;
import com.cellular.cellular.helpers.Slots;
import com.cellular.cellular.helpers.Slots.TakeOnlySlot;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;

public class FungiFarm {
    public static class FungiFarmBlock extends BaseEntityBlock{

        public static final BooleanProperty FILLED = BooleanProperty.create("filled");

        public FungiFarmBlock(Properties args){
            super(args);
            registerDefaultState(
                stateDefinition.any().setValue(FILLED, false)
            );
        }

        @Override
        protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
            builder.add(FILLED);
        }

        @Override
        public RenderShape getRenderShape(BlockState state) {
            return RenderShape.MODEL;
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
            return Block.box(0, 0.001, 0, 16, 16, 16);
        }
        
        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new FungiFarmEntity(pos, state);
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            
            if(!level.isClientSide){
                BlockEntity be = level.getBlockEntity(pos);
                if(be instanceof FungiFarmEntity farm){
                    NetworkHooks.openScreen(
                        (ServerPlayer) player, 
                        farm,
                        pos
                    );
                }
            }
            
            return InteractionResult.SUCCESS;
        }

        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return type == AllBlockEntities.DISTILLATION_SETUP_BE.get()
                ? (lvl, pos, st, t) -> FungiFarmEntity.tick(lvl, pos, st, (FungiFarmEntity)t)
                : null;
        }
    }

    public static class FungiFarmEntity extends BlockEntity implements MenuProvider{

        public static final int XpPointsPerItem = 25;

        private ItemStackHandler inventory = new ItemStackHandler(2);
        private final LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(()-> inventory);

        public final TakeOnlySlot outputSlot = new TakeOnlySlot(inventory, 1, FungiFarmMenu.SLOT_X, 16);

        public FungiFarmEntity(BlockPos pos, BlockState state){
            super(AllBlockEntities.FUNGI_FARM_BE.get(), pos, state);
        }

        @Override
        public Component getDisplayName() {
            return Component.literal("Fungi Farm");
        }

        @Override
        public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
            return new FungiFarmMenu(id, inv, this);
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            if (cap == ForgeCapabilities.ITEM_HANDLER) {
                return inventoryCap.cast();
            }
            return super.getCapability(cap,side);
        }

        public void dropItems(){
            for(int i=0; i<inventory.getSlots(); i++){
                LevelHandler.spawnItemStack(level, getBlockPos(), inventory.getStackInSlot(i).copy());
            }
        }
        public static void tick(Level level , BlockPos pos, BlockState state, FungiFarmEntity be){

        }

        public IItemHandler getInventory(){return inventory;}
    }

    public static class FungiFarmMenu extends AbstractContainerMenu {
        public static final int SLOT_X = 49;

        private final ContainerLevelAccess access;
        private FungiFarmEntity be;

        //CLIENT SIDE
        public FungiFarmMenu(int id, Inventory inv, FungiFarmEntity be){
            super(AllMenus.FUNGI_FARM_MENU.get(), id);
            
            this.be = be;
            
            this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

            IItemHandler inventory = be.getInventory();

            addSlot(new Slots.RestrictedSlot(be.inventory, 0, SLOT_X, 55, new Item[]{AllItems.PREPARED_PETRI_DISH.get()}));
            addSlot(be.outputSlot);

            Helpers.createPlayerInv(inv, this::addSlot);
        }

        //SERVER SIDE
        public FungiFarmMenu(int id, Inventory inv, FriendlyByteBuf buf){
            this(id,inv,(FungiFarmEntity)inv.player.level().getBlockEntity(buf.readBlockPos()));
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            return ItemStack.EMPTY;
        }
    }

    public static class FungiFarmScreen extends AbstractContainerScreen<FungiFarmMenu>{
        public static final ResourceLocation FUNGI_FARM_BG = ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "textures/gui/container/fungi_farm.png");

        public FungiFarmScreen(FungiFarmMenu menu, Inventory inv, Component title){
            super(menu,inv,title);
            this.imageWidth = 176;
            this.imageHeight = 166;
        }

        @Override
        protected void renderBg(GuiGraphics gfx, float partialTicks, int mouseX, int mouseY) {
            gfx.blit(FUNGI_FARM_BG, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        }

        @Override
        public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTicks) {
            this.renderBackground(gfx);
            super.render(gfx, mouseX, mouseY, partialTicks);
            this.renderTooltip(gfx, mouseX, mouseY);
        }
    }
}

