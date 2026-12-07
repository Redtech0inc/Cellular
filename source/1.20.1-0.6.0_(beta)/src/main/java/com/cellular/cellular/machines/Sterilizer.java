package com.cellular.cellular.machines;

import javax.annotation.Nullable;

import org.joml.Vector2i;

import com.cellular.cellular.AllBlockEntities;
import com.cellular.cellular.AllBlocks;
import com.cellular.cellular.AllMenus;
import com.cellular.cellular.Cellular;
import com.cellular.cellular.helpers.AutoSaveItemHandler;
import com.cellular.cellular.helpers.HeatUtils;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.RecipeType;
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
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.network.NetworkHooks;

public class Sterilizer{
    public static class SterilizerBlock extends BaseEntityBlock {

        public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
        public static final BooleanProperty LIT = BlockStateProperties.LIT;
        
        public SterilizerBlock(Properties args){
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
            return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        }

        @Override
        public RenderShape getRenderShape(BlockState state) {
            return RenderShape.MODEL; // Force it to render as a normal block model
        }

        @Override
        @Nullable
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new SterilizerEntity(pos, state);
        }

        @Override
        public void onRemove(BlockState oldBlockState, Level level, BlockPos pos, BlockState newState , boolean isMoving) {
            if(newState.is(AllBlocks.STERILIZER.get())) return;

            BlockEntity be = level.getBlockEntity(pos);
            if(be instanceof SterilizerEntity sterilizer) {
                sterilizer.dropItems();
            }

            super.onRemove(oldBlockState, level, pos, newState, isMoving);
        }

        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return type == AllBlockEntities.STERILIZER.get()
            ? (lvl, pos, st, t)->SterilizerEntity.tick(lvl, pos, st, (SterilizerEntity)t)
            : null;
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if(!level.isClientSide){
                BlockEntity be = level.getBlockEntity(pos);
                if(be instanceof SterilizerEntity sterilizer){
                    NetworkHooks.openScreen(
                        (ServerPlayer) player,
                        sterilizer,
                        pos
                    );
                }
            }

            return InteractionResult.SUCCESS;
        }

        
    }

    public static class SterilizerEntity extends BlockEntity implements MenuProvider{

        public static final int INV_SIZE = 13;

        private ItemStackHandler inventory = new AutoSaveItemHandler(this, INV_SIZE);
        private LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(()-> inventory);

        public int maxFuelTicks = 0;
        public int fuelTicks = 0;

        public int targetTemp = 0;
        
        public SterilizerEntity(BlockPos pos, BlockState state){
            super(AllBlockEntities.STERILIZER.get(),pos,state);
        }

        @Override
        public Component getDisplayName() {
            return Component.translatable("block.cellular.sterilizer");
        }

        @Override
        @Nullable
        public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
            return new SterilizerMenu(id, inv, this);
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            tag.put("Inventory", inventory.serializeNBT());
            tag.putInt("MaxFuelTicks", maxFuelTicks);
            tag.putInt("FuelTicks", fuelTicks);
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            inventory.deserializeNBT(tag.getCompound("Inventory"));
            maxFuelTicks = tag.getInt("MaxFuelTicks");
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

        public static void tick(Level level, BlockPos pos, BlockState state, SterilizerEntity be){
            if(level.isClientSide) return;

            SimpleContainer container = Helpers.getContainer(be.inventory);

            boolean useFuel = false;

            for(int i = 1; i<13; i++){
                ItemStack stack = container.getItem(i);
                if(stack.isEmpty()) continue;
                if(!HeatUtils.supportsTemp(stack)) continue;

                if(!HeatUtils.isDead(stack)) useFuel = true;
                if(be.fuelTicks < 1){
                    HeatUtils.simulateTemp(stack, level, null);
                    continue;
                }

                if(be.targetTemp == 0){
                    be.targetTemp = 1000+level.getRandom().nextInt(1,21)*10; //100°C + random amount betweene 0.1 and 2°C
                }

                //heat every 30 ticks by a random number betweene 2.5 and 5°C until it hits the target temperature defined above
                HeatUtils.heatInIntervals(stack, level, level.getRandom().nextInt(25, 51), be.targetTemp, 20);
                HeatUtils.checkDeath(stack);
            }

            if(be.fuelTicks < 1 && useFuel && !container.getItem(0).isEmpty()){
                ItemStack fuelStack = container.getItem(0);

                be.fuelTicks = ForgeHooks.getBurnTime(fuelStack, RecipeType.SMELTING);
                be.maxFuelTicks = be.fuelTicks;

                if(be.fuelTicks > 0) be.inventory.extractItem(0, 1, false);
                if(container.getItem(0).is(Items.LAVA_BUCKET)) be.inventory.insertItem(0, new ItemStack(Items.BUCKET), false);
            }
            if(state.getValue(SterilizerBlock.LIT) != (be.fuelTicks > 0)) level.setBlock(pos, state.setValue(SterilizerBlock.LIT, be.fuelTicks > 0), 3);
            if(be.fuelTicks > 0) be.fuelTicks--;
        }
    }

    public static class SterilizerMenu extends AbstractContainerMenu {

        public static final int MAX_STACK_SIZE = 1;

        private final ContainerLevelAccess access;
        private final SterilizerEntity be;

        //CLIENT SIDE
        public SterilizerMenu(int id, Inventory inv, SterilizerEntity be){
            super(AllMenus.STERILIZER_MENU.get(),id);

            this.be = be;

            this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

            IItemHandler inventory = be.getInventory();

            addSlot(new SlotItemHandler(inventory, 0, 20, 42)); //fuel slot

            //rack 1
            addSlot(new ConstrictedSlot(inventory, 1, 97, 18, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 2, 115, 18, MAX_STACK_SIZE));
            
            //rack 2
            addSlot(new ConstrictedSlot(inventory, 3, 79, 39, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 4, 97, 39, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 5, 115, 39, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 6, 133, 39, MAX_STACK_SIZE));

            //rack 3
            addSlot(new ConstrictedSlot(inventory, 7, 61, 60, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 8, 79, 60, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 9, 97, 60, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 10, 115, 60, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 11, 133, 60, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 12, 151, 60, MAX_STACK_SIZE));

            Helpers.createPlayerInv(inv, this::addSlot);

            //FUEL TICKS
            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return be.fuelTicks;
                }

                @Override
                public void set(int value) {
                    be.fuelTicks = value;
                }
            });

            //MAX FUEL TICKS
            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return be.maxFuelTicks;
                }

                @Override
                public void set(int value) {
                    be.maxFuelTicks = value;
                }
            });
        }

        //SERVER SIDE
        public SterilizerMenu(int id, Inventory inv, FriendlyByteBuf data){
            this(id, inv, (SterilizerEntity)inv.player.level().getBlockEntity(data.readBlockPos()));
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        //TODO: Make it work
        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            Inventory inv = player.getInventory();
            IItemHandler beInv = be.getInventory();
            
            if(index < SterilizerEntity.INV_SIZE){
                return MachineUtils.MoveStackFromBEToPlayerInv(inv, beInv, index);
            }

            Slot slot = this.slots.get(index);
            if(!slot.hasItem()) return ItemStack.EMPTY;
            ItemStack stack = slot.getItem().copy(); //the item the player shift-clicked

            ItemStack original = stack.copy();
            boolean wereItemsMoved = false;

            ItemStack fuelSlot = beInv.getStackInSlot(0);
            if(fuelSlot.getCount() < fuelSlot.getMaxStackSize() && ForgeHooks.getBurnTime(stack, RecipeType.SMELTING) > 0 && (fuelSlot.isEmpty() || ItemStack.isSameItemSameTags(fuelSlot, stack))){ //stack clearly meant as fuel
                stack = beInv.insertItem(0, stack, false);
                wereItemsMoved = true;
            }else{
                for(int i=SterilizerEntity.INV_SIZE-1;i>=0;i--){
                    if(beInv.getStackInSlot(i).getCount() >= MAX_STACK_SIZE) continue;

                    int transferAmount = Math.min(stack.getCount(),MAX_STACK_SIZE);

                    beInv.insertItem(i, stack.copyWithCount(transferAmount), false);
                    stack.shrink(transferAmount); //make sure the original stack gets shrunken down

                    //exit if there's nothing left
                    if(stack.isEmpty()) {
                        slot.set(ItemStack.EMPTY);
                        return original;
                    }
                    wereItemsMoved = true;
                }
            }

            if(wereItemsMoved){
                slot.set(stack);
                return original;
            }
            return ItemStack.EMPTY;
        }

        public int getMaxFuelTicks(){return be.maxFuelTicks;}
        public int getFuelTicks(){return be.fuelTicks;}
    }

    public static class SterilizerScreen extends AbstractContainerScreen<SterilizerMenu>{
        public static final ResourceLocation STERILIZER_BG = ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "textures/gui/container/sterilizer.png");
        
        public static final Vector2i FLAME_SIZE = new Vector2i(14,14);

        private int getFlameScaled(){
            int amount = (int)(menu.getFuelTicks() * (FLAME_SIZE.y/(float)menu.getMaxFuelTicks()));
            return menu.getFuelTicks() == 0 ? 0 : amount == 0 ? 1 : amount;
        }
        
        public SterilizerScreen(SterilizerMenu menu, Inventory inv, Component title){
            super(menu, inv, title);
            this.imageWidth = 176;
            this.imageHeight = 166;
        }

        @Override
        protected void renderBg(GuiGraphics gfx, float partialTicks, int mouseX, int mouseY) {
            gfx.blit(STERILIZER_BG, leftPos, topPos, 0, 0, imageWidth, imageHeight);

            int flameSize = getFlameScaled();

            if(flameSize > 0){
                gfx.blit(
                    STERILIZER_BG,
                    leftPos+21, topPos+27+(FLAME_SIZE.y-flameSize),
                    176, FLAME_SIZE.y-flameSize,
                    FLAME_SIZE.x, flameSize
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
