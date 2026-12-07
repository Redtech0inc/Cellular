package com.cellular.cellular.helpers.buttons;

import com.cellular.cellular.Cellular;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public enum OutlineType{
    DEFAULT(0,0),
    DEFAULT_THIN(0,15),
    SOLID(0,30),
    SOLID_THIN(0,45),
    DOTTED(0, 60),
    DOTTED_THIN(0, 75);

    public static final ResourceLocation OUTLINE_TEXTURE = ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "textures/gui/utils/button_outlines.png");

    private final int x;
    private final int y;

    private OutlineType(int x, int y){
        this.x = x;
        this.y = y;
    }

    public void renderStart(GuiGraphics gfx, int coordX, int coordY, boolean highLighted){
        gfx.blit(
            OUTLINE_TEXTURE,
            coordX, coordY,
            x+(highLighted ? 7 : 0), y,
            2, 14
        );
    }

    public void renderMiddle(GuiGraphics gfx, int coordX, int coordY, boolean highLighted){
        gfx.blit(
            OUTLINE_TEXTURE,
            coordX, coordY,
            x+(highLighted ? 9 : 2), y,
            2, 14
        );
    }

    public void renderEnd(GuiGraphics gfx, int coordX, int coordY, boolean highLighted){
        gfx.blit(
            OUTLINE_TEXTURE,
            coordX, coordY,
            x+(highLighted ? 11 : 4), y,
            2, 14
        );
    }
}
