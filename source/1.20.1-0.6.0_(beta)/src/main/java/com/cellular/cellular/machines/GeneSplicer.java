package com.cellular.cellular.machines;


import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import org.joml.Vector2i;

import com.cellular.cellular.AllBlockEntities;
import com.cellular.cellular.AllMenus;
import com.cellular.cellular.Cellular;
import com.cellular.cellular.helpers.HeatUtils;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.MachineUtils;
import com.cellular.cellular.helpers.slots.ConstrictedSlot;
import com.cellular.cellular.helpers.slots.RestrictedSlot;
import com.cellular.cellular.helpers.slots.TakeOnlySlot;
import com.cellular.cellular.machines.GeneSplicerRecipe.GeneSplicerSlot;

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
import net.minecraft.world.inventory.DataSlot;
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

public class GeneSplicer {
    public static class GeneSplicerBlock extends BaseEntityBlock{

        public static final VoxelShape COLLISION_SHAPE = Block.box(0, 0, 0, 16, 2, 16);
        
        public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

        public GeneSplicerBlock(Properties args){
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
            return type == AllBlockEntities.GENE_SPLICER.get()
            ? (lvl, pos, st, t) -> GeneSplicerEntity.tick(level, pos, state, (GeneSplicerEntity)t)
            : null;
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (!level.isClientSide) {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof GeneSplicerEntity splicer){
                NetworkHooks.openScreen(
                        (ServerPlayer) player,
                        splicer,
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
            return new GeneSplicerEntity(pos, state);
        }

        @Override
        public RenderShape getRenderShape(BlockState state) {
            return RenderShape.MODEL; //Force it to render as a normal block model
        }
    }

    public static class GeneSplicerEntity extends BlockEntity implements MenuProvider{

        public static final int INV_SIZE = 5;

        public static final int MAX_FUEL_TICKS = 1200;

        private static final List<GeneSplicerRecipe> recipes = new ArrayList<>();

        public int maxProgress = 0;
        public int progress = 0;
        public int fuelTicks = 0;

        private GeneSplicerRecipe recipe = null;
        private ItemStack cachedOutput = null;

        private ItemStackHandler inventory = new ItemStackHandler(INV_SIZE){
            @Override
            protected void onContentsChanged(int slot) {
                if(slot > 0 && slot < 4){
                    progress = 0;
                    recipe = null;
                    cachedOutput = null;
                }
                setChanged();
            };
        };
        private LazyOptional<IItemHandler> inventoryCap = LazyOptional.of(() -> inventory);

        public GeneSplicerEntity(BlockPos pos, BlockState state){
            super(AllBlockEntities.GENE_SPLICER.get(), pos, state);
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

        public static void registerRecipe(GeneSplicerRecipe recipe){
            recipes.add(recipe);
        }

        static void resetRecipes(){ //use for reload listener (if you add one) (needs to clear it's recipes upon reloading to re-add them)
            recipes.clear();
        }

        //output: 0; heating: 4; inputs: 1,2,3
        public static void tick(Level level, BlockPos pos, BlockState state, GeneSplicerEntity be){
            if(level.isClientSide) return;

            SimpleContainer container = Helpers.getContainer(be.inventory);

            //TODO: fix the heating issue (currently more like furnace less like incubator) (maybe add like a heat method to recipe or a int[] heatableSlots(...) and a int getWorkingTemp(...) to make work)
            ItemStack outSlot  = container.getItem(0);
            ItemStack input    = container.getItem(1);
            ItemStack nutrient = container.getItem(2);
            ItemStack modifier = container.getItem(3);

            if(be.fuelTicks > 0) {
                be.fuelTicks--;
                if(be.fuelTicks % 40 == 0) be.setChanged();
            }

            if(outSlot.getMaxStackSize() <= outSlot.getCount() ||
                (input.isEmpty() && nutrient.isEmpty() && modifier.isEmpty())
            ) {
                if (be.progress > 0) be.progress= 0;
                return;
            }

            if(be.recipe == null){
                for(GeneSplicerRecipe r : recipes){
                    if(
                        input.getCount() < Helpers.getClampedStackAmount(r.getConsumptionAmount(GeneSplicerSlot.INPUT)) ||
                        nutrient.getCount() < Helpers.getClampedStackAmount(r.getConsumptionAmount(GeneSplicerSlot.NUTRIENT)) ||
                        modifier.getCount() < Helpers.getClampedStackAmount(r.getConsumptionAmount(GeneSplicerSlot.MODIFIER))
                    ) continue;
                    
                    if(r.matches(input, nutrient, modifier)){
                        be.recipe = r;
                        break;
                    }
                }

                if(be.recipe == null) {
                    if (be.progress > 0) be.progress = 0;
                    return;
                }
            }

            boolean needsTemp = false;
            if(be.recipe.requiredTemp(GeneSplicerSlot.INPUT)) needsTemp = true;
            if(be.recipe.requiredTemp(GeneSplicerSlot.NUTRIENT)) needsTemp = true;
            if(be.recipe.requiredTemp(GeneSplicerSlot.MODIFIER)) needsTemp = true;

            if(needsTemp){
                if(be.fuelTicks <= 0 && MachineUtils.isHeatingItem(container.getItem(4))){
                    be.fuelTicks = MAX_FUEL_TICKS;
                    be.inventory.extractItem(4, 1, false);
                }

                if(be.fuelTicks > 0){
                    //TODO: change the limit to be variable
                    HeatUtils.heat(input, 1, 400);
                    HeatUtils.heat(nutrient, 1, 400);
                    HeatUtils.heat(modifier, 1, 400);
                }else{
                    if(HeatUtils.simulateTemp(outSlot, level, null)) be.setChanged();
                    if(HeatUtils.simulateTemp(input, level, null)) be.setChanged();
                    if(HeatUtils.simulateTemp(nutrient, level, null)) be.setChanged();
                    if(HeatUtils.simulateTemp(modifier, level, null)) be.setChanged();
                }

                //Cellular.LOGGER.info("passed heating code");

                //TODO: make work | edit: prob. now working?!??
                if(
                    (be.recipe.requiredTemp(GeneSplicerSlot.INPUT) && HeatUtils.comfortTemp() > HeatUtils.getTemp(input)) ||
                    (be.recipe.requiredTemp(GeneSplicerSlot.NUTRIENT) && HeatUtils.comfortTemp() > HeatUtils.getTemp(nutrient)) ||
                    (be.recipe.requiredTemp(GeneSplicerSlot.MODIFIER) && HeatUtils.comfortTemp() > HeatUtils.getTemp(modifier))
                ) {
                    if(be.progress > 0) be.progress = 0;
                    return;
                }
            }
            
            if(be.maxProgress < 1){
                //Cellular.LOGGER.info("asked for maxProgress");
                be.maxProgress = Math.max(be.recipe.getMaxProgress(input, nutrient, modifier),0);
                be.setChanged();
                if(be.maxProgress == 0) {
                    Cellular.LOGGER.warn(
                        "could not retrieve valid max progress for input:{} nutrient:{} modifier:{}",
                        input.getItem().getClass().getSimpleName(),
                        nutrient.getItem().getClass().getSimpleName(),
                        modifier.getItem().getClass().getSimpleName()
                    );
                    return; //something prob. went wrong whilst matching recipes
                }
            }

            if (be.cachedOutput == null) be.cachedOutput = be.recipe.assemble(input.copy(), nutrient.copy(), modifier.copy()).copy();

            if((!outSlot.isEmpty() && !ItemStack.isSameItemSameTags(outSlot, be.cachedOutput)) || outSlot.getCount() >= outSlot.getMaxStackSize()){
                if (be.progress > 0) {
                    be.progress = 0;
                    be.setChanged();
                }
                return;
            }

            if(be.progress < be.maxProgress){
                be.progress++;
                return;
            }

            be.progress = 0;
            be.maxProgress = 0;
            GeneSplicerRecipe recipe = be.recipe; //!copy reference cause cache will be wiped

            be.inventory.insertItem(0, be.cachedOutput, false);

            //we can hand over a exact copy here since it is not used after this anymore and the original stacks are replaced
            be.inventory.setStackInSlot(1, recipe.getResidueStack(GeneSplicerSlot.INPUT, input).copy());
            be.inventory.setStackInSlot(2, recipe.getResidueStack(GeneSplicerSlot.NUTRIENT, nutrient).copy());
            be.inventory.setStackInSlot(3 ,recipe.getResidueStack(GeneSplicerSlot.MODIFIER, modifier).copy());

            be.setChanged();
        }

        @Override
        public Component getDisplayName() {
            return Component.translatable("block.cellular.gene_splicer");
        }

        @Override
        @Nullable
        public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
            return new GeneSplicerMenu(id, inv, this);
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            tag.put("Inventory", inventory.serializeNBT());
            tag.putInt("FuelTicks", fuelTicks);
            tag.putInt("Progress", progress);
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            inventory.deserializeNBT(tag.getCompound("Inventory"));
            fuelTicks = tag.getInt("FuelTicks");
            progress = tag.getInt("Progress");
        }

        public IItemHandler getInv(){
            return inventory;
        }
    }

    public static class GeneSplicerMenu extends AbstractContainerMenu{

        public static final int MAX_STACK_SIZE = 1;

        private final GeneSplicerEntity be;

        //CLIENT SIDE CONSTRUCTOR
        public GeneSplicerMenu(int id, Inventory inv, GeneSplicerEntity be){
            super(AllMenus.GENE_SPLICER_MENU.get(),id);
            this.be = be;

            IItemHandler inventory = be.getInv();

            addSlot(new TakeOnlySlot(inventory, 0, 79, 14));
            addSlot(new ConstrictedSlot(inventory, 1, 12, 32, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 2, 146, 5, MAX_STACK_SIZE));
            addSlot(new ConstrictedSlot(inventory, 3, 146, 32, MAX_STACK_SIZE));

            addSlot(new RestrictedSlot(inventory, 4, 79, 66, MachineUtils.HEATING_ITEMS));

            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    //Cellular.LOGGER.info("maxProgress: {}",be.maxProgress);
                    return be.maxProgress;
                }

                @Override
                public void set(int value) {
                    //Cellular.LOGGER.info("set maxProgress: {}->{}",be.maxProgress, value);
                    be.maxProgress = value;
                }
            });

            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    //Cellular.LOGGER.info("progress: {}",be.progress);
                    return be.progress;
                }

                @Override
                public void set(int value) {
                    //Cellular.LOGGER.info("set progress: {}->{}",be.progress, value);
                    be.progress = value;
                }
            });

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

            Helpers.createPlayerInv(inv, this::addSlot, 0, 2);
        }

        //SERVER SIDE CONSTRUCTOR
        public GeneSplicerMenu(int id, Inventory inv, FriendlyByteBuf data){
            this(id, inv, (GeneSplicerEntity)inv.player.level().getBlockEntity(data.readBlockPos()));
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
        
        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            
            Inventory inv = player.getInventory();
            IItemHandler beInv = be.getInv();

            if(index < GeneSplicerEntity.INV_SIZE){
                return MachineUtils.MoveStackFromBEToPlayerInv(inv, beInv, index);
            }

            return ItemStack.EMPTY;
        }

        public int getPetriDishScaled(){
            if(be.progress == 0) return 0;
            return be.maxProgress < 1 ? 0 : (int)(be.progress*(GeneSplicerScreen.PETRI_DISH_SIZE.y/(be.maxProgress*1.05F)));
        }

        public int getHeatSymbolScaled(){
            if (be.fuelTicks < 1) return 0;
            int pixels = (int)(be.fuelTicks*((GeneSplicerScreen.HEAT_SYMBOL_SIZE.y/(float)GeneSplicerEntity.MAX_FUEL_TICKS)));
            //Cellular.LOGGER.info("p:{}, mP:{}", be.progress, be.maxProgress);
            return pixels < 1 ? 1 : pixels; //you should still see 1 pixel if it's not empty
        }
    }

    public static class GeneSplicerScreen extends AbstractContainerScreen<GeneSplicerMenu>{

        public static final ResourceLocation GENE_SPLICER_BG = ResourceLocation.fromNamespaceAndPath(Cellular.MODID,"textures/gui/container/gene_splicer.png");
        public static final Vector2i PETRI_DISH_SIZE = new Vector2i(48, 44);
        public static final Vector2i HEAT_SYMBOL_SIZE = new Vector2i(15, 16);

        public GeneSplicerScreen(GeneSplicerMenu menu, Inventory inv, Component title){
            super(menu, inv, title);
            this.imageWidth = 176;
            this.imageHeight = 168;

            this.inventoryLabelY += 2;
        }

        @Override
        protected void renderBg(GuiGraphics gfx, float partialTicks, int mouseX, int mouseY) {
            gfx.blit(GENE_SPLICER_BG, leftPos, topPos, 0, 0, imageWidth, imageHeight);
            
            int progressScaled = menu.getPetriDishScaled();
            int heatSymbolScaled = menu.getHeatSymbolScaled();
            //Cellular.LOGGER.info("scale:{}", progressScaled);

            if(progressScaled > 0){
                gfx.blit(
                    GENE_SPLICER_BG,
                    leftPos+63, topPos+4+(PETRI_DISH_SIZE.y - progressScaled),
                    176, (PETRI_DISH_SIZE.y - progressScaled),
                    PETRI_DISH_SIZE.x, progressScaled
                );
            }
            if(heatSymbolScaled > 0){
                gfx.blit(
                    GENE_SPLICER_BG,
                    leftPos+80, topPos+49+(HEAT_SYMBOL_SIZE.y - heatSymbolScaled),
                    176, 45+(HEAT_SYMBOL_SIZE.y - heatSymbolScaled),
                    HEAT_SYMBOL_SIZE.x, heatSymbolScaled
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