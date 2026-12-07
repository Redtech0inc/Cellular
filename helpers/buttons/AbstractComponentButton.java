package com.cellular.cellular.helpers.buttons;

import com.cellular.cellular.helpers.RenderUtils;
import com.cellular.cellular.helpers.RenderUtils.RenderableComponent;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public abstract class AbstractComponentButton extends AbstractButton{

    private final OutlineType outlineType;
    private final float[] outlineHue;

    private final RenderableComponent renderableText;

    public AbstractComponentButton(int x, int y, int textWidth, Component narrationTitle, OutlineType outlineType, int outlineHue){
        super(x, y, 6, 14, narrationTitle);

        this.outlineType = outlineType;
        this.outlineHue = new float[]{ //get the hue already split into RGBA channels (as floats)
            RenderUtils.getRed(outlineHue),
            RenderUtils.getGreen(outlineHue),
            RenderUtils.getBlue(outlineHue),
            RenderUtils.getAlpha(outlineHue)
        };

        //add 4 for x here to account for the outline edge and extra outline tile and 3 for y to clear the outline and have 1 pixel of free space betweene text and outline
        this.renderableText = new RenderableComponent(x+4, y+3, Component.literal(""), textWidth);
        this.renderableText.drawShadow(false);
    }

    public AbstractComponentButton(int x, int y, int textWidth, Component narrationTitle, OutlineType outlineType, int outlineHue, Component text){
        this(x,y,textWidth,narrationTitle,outlineType,outlineHue);
        setText(text);
    }

    public void setText(Component text){
        renderableText.setText(text);
        if(renderableText.isBlank()){
            this.setWidth(6);
            return;
        }
        this.setWidth(renderableText.getDisplayPixelLength()+8); //add 8 to account for the spacing betweene outline and text
    }

    public MutableComponent getText(){
        return renderableText.getText();
    }

    @Override
    public void setX(int x) {
        super.setX(x);
        //add 4 for x here to account for the outline edge and extra outline tile
        renderableText.setX(x+4);
    }

    @Override
    public void setY(int y) {
        super.setY(y);
        //add 3 for y here to clear the outline and have 1 pixel of free space betweene text and outline
        renderableText.setY(y+3);
    }

    public void setColor(int color){
        renderableText.setColor(color);
    }

    public int getColor(){
        return renderableText.getColor();
    }

    @Override
    public abstract void onPress();

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, this.getMessage());
    }

    public void setVisible(boolean visible){
        this.visible = visible;
        this.active = visible;
        if(!visible) this.setFocused(false);
    }

    @Override
    public void renderWidget(GuiGraphics gfx, int mouseX, int mouseY, float partialTicks) {
        makeOutline(gfx);
        renderableText.render(gfx, mouseX, mouseY, partialTicks);
    }

    private void makeOutline(GuiGraphics gfx){
        try{
            RenderSystem.setShaderColor(
                outlineHue[0],
                outlineHue[1],
                outlineHue[2],
                outlineHue[3]
            );

            boolean highLighted = this.isHoveredOrFocused();

            outlineType.renderStart(gfx, this.getX(), this.getY(), highLighted);

            if(renderableText.isBlank()) {
                outlineType.renderMiddle(gfx, this.getX()+2, this.getY(), highLighted);
                outlineType.renderEnd(gfx, this.getX()+4, this.getY(), highLighted);

                RenderSystem.setShaderColor(
                    1f,
                    1f,
                    1f,
                    1f
                );

                return;
            }

            int length = renderableText.getDisplayPixelLength();
            int tilesNeeded = (int)Math.ceil((double)length/2) + 2; //get the amount of tiles needed to surround the text + 2 extra tiles for spacing at beginning and end
            for(int i = 0;i<tilesNeeded;i++){
                outlineType.renderMiddle(gfx, this.getX()+i*2+2, this.getY(), highLighted);
            }

            outlineType.renderEnd(gfx, this.getX()+tilesNeeded*2+2, this.getY(), highLighted);
        }finally{
            RenderSystem.setShaderColor(
                1f,
                1f,
                1f,
                1f
            );
        }
    }
}
