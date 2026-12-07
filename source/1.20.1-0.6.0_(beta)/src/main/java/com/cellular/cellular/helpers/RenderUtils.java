package com.cellular.cellular.helpers;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

import javax.annotation.Nullable;

import org.joml.Math;
import org.joml.Vector2i;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.essentials.Mask;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderUtils {

    /**
     * This method divides every color into its alpha, red, green and blue channels (only works for rgba colors)
     * @param color the color as a int
     * @return a array where index {@code 0} is alpha, {@code 1} is red, {@code 2} is green and {@code 3} is blue
     */
    public static int[] getRGBA(int color){
        int[] rgba = {0,0,0,0};
        rgba[0] = (color >>> 24) & 0xFF;
        rgba[1] = (color >>> 16) & 0xFF;
        rgba[2] = (color >>> 8) & 0xFF;
        rgba[3] = color & 0xFF;
        
        return rgba;
    }

    public static float getAlpha(int color) {
        return ((color >>> 24) & 0xFF) / 255f;
    }

    public static float getRed(int color){
        return ((color >>> 16) & 0xFF) / 255f;
    }

    public static float getGreen(int color){
        return ((color >>> 8) & 0xFF) / 255f;
    }

    public static float getBlue(int color){
        return (color & 0xFF) / 255f;
    }

    public static int lightenColor(int color, float factor) {
        int[] rgba = getRGBA(color);

        rgba[1] = (int)(rgba[1] + (255 - rgba[1]) * factor);
        rgba[2] = (int)(rgba[2] + (255 - rgba[2]) * factor);
        rgba[3] = (int)(rgba[3] + (255 - rgba[3]) * factor);

        return (rgba[0] << 24) | (rgba[1] << 16) | (rgba[2] << 8) | rgba[3];
    }

    public static int darkenColor(int color, float factor) {
        int[] rgba = getRGBA(color);

        rgba[1] = (int)(rgba[1] * (1.0f - factor));
        rgba[2] = (int)(rgba[2] * (1.0f - factor));
        rgba[3] = (int)(rgba[3] * (1.0f - factor));

        return (rgba[0] << 24) | (rgba[1] << 16) | (rgba[2] << 8) | rgba[3];
    }

    //don't need it but idk if i will use it in the future so kep it but deprecated
    @Deprecated
    public static class RenderableTask implements Renderable {

        public static interface RenderSubTask {
            public void render(GuiGraphics gfx, int leftPos, int topPos);
        }

        private final List<RenderSubTask> subTasks;

        private int leftPos = 0;
        private int topPos = 0;

        public RenderableTask(){
            this.subTasks = new ArrayList<>();
        }

        public RenderableTask(List<RenderSubTask> subTasks){
            this.subTasks = List.copyOf(subTasks);
        }

        public void addRenderTask(RenderSubTask subTask){
            subTasks.add(subTask);
        }

        public void insertTask(int index, RenderSubTask subTask){
            subTasks.add(index, subTask);
        }

        public RenderSubTask replaceTask(int index, RenderSubTask subTask){
            return subTasks.set(index, subTask);
        }

        public RenderSubTask removeTask(int index){
            return subTasks.remove(index);
        }

        public RenderSubTask popRenderTask(){
            return subTasks.remove(subTasks.size()-1);
        }

        public List<RenderSubTask> getTaskList(){
            return List.copyOf(subTasks);
        }

        public Iterator<RenderSubTask> iterator(){
            return subTasks.iterator();
        }

        public Stream<RenderSubTask> stream(){
            return subTasks.stream();
        }

        public void setRelPos(int leftPos, int topPos){
            this.leftPos = leftPos;
            this.topPos = topPos;
        }

        @Override
        public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTicks) {
            Iterator<RenderSubTask> itr = subTasks.iterator();

            while (itr.hasNext()) {
                itr.next().render(gfx, leftPos, topPos);
            }
            
        }
    }

    public static class RenderableComponent implements Renderable, NarratableEntry{

        private final ChatFormatting defaultStyle;
        private final Component narrationText;
        private final int length;
        private final int pixelLength;

        private int x;
        private int y;

        private Integer leftPos;
        private Integer topPos;
        //private int priority;
        private MutableComponent text;
        private boolean displayShadow = true;
        private boolean mustScroll = false;

        private float scroll = 0.0f;
        private float scrollSpeed = 0.5f;
        private int scrollDirectionMultiplier = 1;
        private long stopUntil = 0;

        private Font prefFont = null;

        public RenderableComponent(int x, int y, int leftPos, int rightPos, Component text, ChatFormatting defaultStyle, Component narrationText, int length){
            this.x = x;
            this.y = y;
            this.text = text.copy();

            this.defaultStyle = ChatFormatting.WHITE;
            this.narrationText = narrationText.copy();
            this.length = length;
            this.pixelLength = Minecraft.getInstance().font.width(
                "m".repeat(length) //use m since it's the longest character in the default mc font
            );

            setScrollingValues();
        }

        public RenderableComponent(int x, int y, @Nullable Component text, ChatFormatting defaultStyle, @Nullable Component narrationText, @Nullable Integer length){
            this.x = x;
            this.y = y;
            this.text = text == null ? null : text.copy();

            this.defaultStyle = ChatFormatting.WHITE;
            this.narrationText = narrationText == null ? null : text;
            this.length = length == null ? text == null ? Integer.MAX_VALUE : text.getString().length() : length;
            this.pixelLength = Minecraft.getInstance().font.width(
                "m".repeat(this.length) //use m since it's the longest character in the default mc font
            );

            if(text == null) return;
            setScrollingValues();
        }

        public RenderableComponent(int x, int y, Component text, ChatFormatting defaultStyle, Component narrationText){
            this(x, y, text, defaultStyle, narrationText, text.getString().length());
        }

        public RenderableComponent(int x, int y, Component text, ChatFormatting defaultStyle, int length){
            this(x, y, text, defaultStyle, text, length);
        }

        public RenderableComponent(int x, int y, Component text, ChatFormatting defaultStyle){
            this(x, y, text, defaultStyle, text);
        }

        public RenderableComponent(int x, int y, Component text, Component narrationText, int length){
            this(x, y, text, ChatFormatting.WHITE, narrationText, length);
        }

        public RenderableComponent(int x, int y, Component text, Component narrationText){
            this(x, y, text, ChatFormatting.WHITE, narrationText);
        }
        
        public RenderableComponent(int x, int y, Component text){
            this(x, y, text, ChatFormatting.WHITE, text);
        }

        public RenderableComponent(int x, int y, Component text, int length){
            this(x, y, text, ChatFormatting.WHITE, text, length);
        }

        public RenderableComponent(Vector2i pos, Component text, ChatFormatting defaultStyle, Component narrationText, int length){
            this(pos.x, pos.y, text, defaultStyle, narrationText, length);
        }

        public RenderableComponent(Vector2i pos, Component text, ChatFormatting defaultStyle, Component narrationText){
            this(pos, text, defaultStyle, narrationText, text.getString().length());
        }

        public RenderableComponent(Vector2i pos, Component text, ChatFormatting defaultStyle, int length){
            this(pos, text, defaultStyle, text, length);
        }

        public RenderableComponent(Vector2i pos, Component text, ChatFormatting defaultStyle){
            this(pos, text, defaultStyle, text);
        }

        public RenderableComponent(Vector2i pos, Component text, Component narrationText, int length){
            this(pos, text, ChatFormatting.WHITE, narrationText, length);
        }

        public RenderableComponent(Vector2i pos, Component text, Component narrationText){
            this(pos, text, ChatFormatting.WHITE, narrationText);
        }

        public RenderableComponent(Vector2i pos, Component text, int length){
            this(pos, text, ChatFormatting.WHITE, text, length);
        }

        public RenderableComponent(Vector2i pos, Component text){
            this(pos, text, ChatFormatting.WHITE, text);
        }

        private void setScrollingValues(){
            if(getLength() > length){
                if(getPixelLength() < pixelLength){
                    this.mustScroll = false;
                    return;
                }
                this.mustScroll = true;
                this.scroll = 0.0f;
                this.scrollDirectionMultiplier = 1;
                stopUntil = System.currentTimeMillis()+1500;  //wait ~1.5 seconds after changing it to give the player some time to think
            }
        }

        public void setText(@Nullable Component text){
            if(text == null) {
                this.text = null;
                return;
            }
            if(this.text != null && this.text.equals(text)) return;
            this.text = text.copy();

            //reset values if the length of the string is bigger than max
            setScrollingValues();
        }

        public void setText(String text){
            setText(Component.literal(text));
        }

        @Nullable
        public MutableComponent getText(){
            return text == null ? null : text.copy();
        }

        public boolean isNull(){
            return text == null;
        }

        public boolean isEmpty(){
            return text == null ? true : text.getString().isEmpty();
        }

        public boolean isBlank(){
            return text == null ? true : text.getString().isBlank();
        }

        public int getLength(){
            return text == null ? 0 : text.getString().length();
        }

        public int getPixelLength(){
            return text == null ? 0 : Minecraft.getInstance().font.width(text);
        }

        public int getDisplayLength(){
            int textLen = getLength();
            return textLen > length ? length : textLen;
        }

        public int getDisplayPixelLength(){
            int length = getPixelLength();
            return length > pixelLength ? pixelLength : length;
        }

        /*public void setPos(Vec3i pos){
            setPos(pos.getX(), pos.getY(), pos.getZ());
        }

        public void setPos(int x, int y, int priority){
            setX(x);
            setY(y);
            setPriority(priority);
        }*/

        public void setPos(Vector2i pos){
            setPos(pos.x, pos.y);
        }

        public void setPos(int x, int y){
            setX(x);
            setY(y);
        }

        public Vector2i getPos(){
            return new Vector2i(y, x);
        }

        public void setX(int x){
            this.x = x;
        }

        public int getX(){
            return x;
        }

        public void setY(int y){
            this.y = y;
        }

        public int getY(){
            return y;
        }

        public void updatePos(int leftPos, int topPos){
            this.leftPos = leftPos;
            this.topPos = topPos;
        }

        public int getColor(){
            if(text == null) return defaultStyle.isColor() ? defaultStyle.getColor() : 0xFFFFFF;
            TextColor color = text.getStyle().getColor();
            return color == null ? defaultStyle.isColor() ? defaultStyle.getColor() : 0xFFFFFF : color.getValue();
        }

        public void setColor(int color){
            if(text == null) return;
            text.withStyle(s->s.withColor(color));
        }

        /*public void setPriority(int priority){
            this.priority = priority;
        }

        public int getPriority(){
            return priority;
        }*/

        public void drawShadow(boolean bool){
            displayShadow = bool;
        }

        public boolean isDrawingShadow(){
            return displayShadow;
        }

        public void setScrollSpeed(float speed){
            scrollSpeed = Math.max(speed, 0.0f);
        }

        public void disableScrolling(){
            scrollSpeed = 0.0f;
        }

        public void resetScrollSpeed(){
            scrollSpeed = 0.5f;
        }

        public void setFont(Font font){
            prefFont = font;
        }

        public void resetFont(){
            prefFont = null;
        }

        @Override
        public NarrationPriority narrationPriority() {
            return NarrationPriority.NONE;
        }

        @Override
        public void updateNarration(NarrationElementOutput output) {
            if(narrationText == null && text == null) return;
            output.add(NarratedElementType.TITLE, narrationText == null ? text : narrationText);
        }

        @Override
        public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTicks) {
            if(text == null) return; //fail silently since this is a container that should be swappable

            //if(text.getStyle().isEmpty()) text.withStyle(ChatFormatting.WHITE);
            //Font font = Minecraft.getInstance().font;

            int x = this.leftPos == null ? this.x : this.leftPos + this.x;
            int y = this.topPos == null ? this.y : this.topPos + this.y;

            Font font = prefFont == null ? Minecraft.getInstance().font : prefFont; //use preferred font other wise default mc font

            //if bigger than max length scroll otherwise just print it
            if(mustScroll){
                int textWidth = font.width(text);

                /*if(textWidth < pixelWidth){ //now check again so that correct length text doesn't scroll!
                    gfx.drawString(
                        font,
                        text,
                        x, y,
                        getColor(),
                        displayShadow
                    );
                    return;
                }*/

                int textHeight = font.lineHeight;

                gfx.enableScissor(
                    x,
                    y,
                    x + pixelLength,
                    y + textHeight
                );

                gfx.drawString(
                    font,
                    text,
                    (int)(x - scroll), y,
                    getColor(),
                    displayShadow
                );

                gfx.disableScissor();

                //see if there is time to wait if yes do nothing if no scroll text
                if(System.currentTimeMillis() < stopUntil){
                    return;
                }
                
                if(scrollSpeed > 0.0f) scroll += partialTicks * scrollSpeed * scrollDirectionMultiplier;

                // wait about a second then scroll backwards
                if(scroll > textWidth-pixelLength){
                    scroll -= 0.01f;
                    scrollDirectionMultiplier = -1;
                    stopUntil = System.currentTimeMillis()+1000;
                }else if(scroll <= 0){
                    scroll += 0.01f;
                    scrollDirectionMultiplier = 1;
                    stopUntil = System.currentTimeMillis()+1000;
                }
            }else{
                gfx.drawString(
                    font,
                    text,
                    x, y,
                    getColor(),
                    displayShadow
                );
            }
        }
    }

    public static class MaskLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>{

        private final CellularArmorModel model;

        public MaskLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer){
            super(renderer);

            this.model = new CellularArmorModel(
                Minecraft.getInstance().getEntityModels().bakeLayer(CellularArmorModel.LAYER)
            );
        }

        @Override
        public void render(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int light,
            AbstractClientPlayer player,
            float limbSwing,
            float limbSwingAmount,
            float partialTicks,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
        ) {
            ItemStack headItem = player.getItemBySlot(EquipmentSlot.HEAD);
            if(!(headItem.getItem() instanceof Mask)) return;

            this.getParentModel().copyPropertiesTo(model);
            model.setupAnim(player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

            VertexConsumer vc = bufferSource.getBuffer(
                RenderType.entityCutout(
                    ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "textures/models/armor/sanitary_layer_1.png")
                )
            );

            model.renderToBuffer(poseStack, vc, light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}