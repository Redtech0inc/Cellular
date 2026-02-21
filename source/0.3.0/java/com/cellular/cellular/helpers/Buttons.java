package com.cellular.cellular.helpers;

import org.joml.Vector2i;

import com.cellular.cellular.Cellular;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class Buttons {

    public static class TurnKnob extends AbstractButton {

        public final ResourceLocation SPRITE_SHEET;
        private int value;
        private int step;

        public TurnKnob(int x, int y, Component title, int step) {
            super(x,y,34,34,title);
            this.SPRITE_SHEET = ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "textures/gui/utils/turn_knobs.png");
            this.step = step;
        }

        public TurnKnob(int x, int y, Component title, int step, ResourceLocation texture) {
            super(x,y,34,34,title);
            this.SPRITE_SHEET = texture;
            this.step = step;
        }

        public void updatePosition(int left, int top){
            setPosition(left+getX(), top+getY());
        }

        public void setPosition(int x, int y){
            setX(x);
            setY(y);
        }

        private Vector2i getUV(int value){
            value = Math.min(value, 21);
            int u = (int)value / 7;
            int v = value - (u*7);

            return new Vector2i(v*34,u*34);
        }

        @Override
        public void onPress() {
            value += step;
            if(value > 21){
                value = 0;
            }
        }

        @Override
        protected void renderWidget(GuiGraphics gfx, int mouseX, int mouseY, float partialTicks) {
            Vector2i UV = getUV(value);

            gfx.blit(
                SPRITE_SHEET,
                this.getX(), this.getY(),
                UV.x, UV.y,
                34, 34
            );
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            output.add(NarratedElementType.TITLE, this.getMessage());
        }

        public int getValue(){
            //Cellular.LOGGER.info("got value: "+this.value);
            return this.value;
        }

        public void setValue(int value){
            Cellular.LOGGER.info("triggered with: "+value);
            this.value = Math.min(value, 21);
        }
    }
}
