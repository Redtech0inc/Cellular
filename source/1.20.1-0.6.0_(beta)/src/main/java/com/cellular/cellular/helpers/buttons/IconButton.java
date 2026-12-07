package com.cellular.cellular.helpers.buttons;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import org.joml.Vector2i;

import com.cellular.cellular.Cellular;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class IconButton extends AbstractButton{ //i know there is ImageButton but it's just not what i want

    //use strings for more open system
    public static final String STATE_ACTIVE = "active";
    public static final String STATE_INACTIVE = "inActive";
    public static final String STATE_HOVER = "hover";
    public static final String STATE_FOCUSED = "focused";

    private final ResourceLocation texture;
    private final Function<String, String> onPressAction;
    private final Map<String, Vector2i> stateTexCoords = new HashMap<>();
    private final String defaultState;

    private int relX;
    private int relY;
    private String currentState;
    private String lastWarnedState = "";

    public IconButton(
        int x,
        int y,
        int leftPos,
        int topPos,
        int width,
        int height,
        Component narrationTitle,
        ResourceLocation texture,
        Function<String ,String> onPressAction,
        Map<String, Vector2i> stateTexCoords
    ){
        this(x, y, leftPos, topPos, width, height, narrationTitle, texture, onPressAction, stateTexCoords, STATE_ACTIVE);
    }

    public IconButton(
        int x,
        int y,
        int leftPos,
        int topPos,
        int width,
        int height,
        Component narrationTitle,
        ResourceLocation texture,
        Function<String ,String> onPressAction,
        Map<String, Vector2i> stateTexCoords,
        String defaultState
    ){
        super(leftPos+x, topPos+y, width, height, narrationTitle);

        this.relX = x;
        this.relY = y;
        
        if(defaultState == null) throw new IllegalArgumentException("defaultState can not be null!");
        if(!stateTexCoords.containsKey(defaultState)) throw new IllegalStateException("default state ("+defaultState+") is not in the texCoords map!");

        this.texture = texture;
        this.onPressAction = onPressAction;

        //copy the vectors over cause Vector2i isn't secure from outside manipulation and Vec3i has one int too much (wasted space)
        stateTexCoords.forEach((state, coords)->{
            if(state == null) {
                Cellular.LOGGER.warn("skipped a texture coord due to state key being null");
                return;
            }
            if(coords == null){
                if(state.equals(defaultState)) throw new IllegalStateException("default state ("+defaultState+") has no texCoords assigned!");
                Cellular.LOGGER.warn("skipped texture coords for state '{}'' (coords were null)",state);
                return;
            }

            this.stateTexCoords.put(state, new Vector2i(coords));
        });

        this.defaultState = defaultState;
        this.currentState = defaultState;
    }

    @Override
    public void onPress() {
        String newState = onPressAction.apply(currentState);
        if(Objects.equals(newState, currentState)) return; //quick skip

        if(stateTexCoords.containsKey(newState)) currentState = newState;
        else {
            if(!lastWarnedState.equals(newState)){
                Cellular.LOGGER.warn("missing texCoords for output state '{}'' gotten from input state '{}'",newState,currentState);
                lastWarnedState = newState;
            }
        }
    }

    public void setState(String state){
        if(!stateTexCoords.containsKey(state) && !lastWarnedState.equals(state)){
            Cellular.LOGGER.warn("missing texCoords for state '{}'",state);
            lastWarnedState = state;
            return;
        }
        currentState = state;
    }

    public void resetState(){
        currentState = defaultState;
    }

    public String getState(){
        return currentState;
    }

    @Override
    public void setX(int x) {
        this.relX = x;
        super.setX(x);
    }

    @Override
    public void setY(int y) {
        this.relY = y;
        super.setY(y);
    }

    public void updatePos(int leftPos, int topPos){
        super.setX(leftPos+relX);
        super.setY(topPos+relY);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, this.getMessage());
    }

    @Override
    protected void renderWidget(GuiGraphics gfx, int mouseX, int mouseY, float partialTicks) {

        String renderState = this.currentState;

        if(!this.isActive()){
            renderState = STATE_INACTIVE;
        }else if(this.isHovered() && stateTexCoords.containsKey(STATE_HOVER)){
            renderState = STATE_HOVER;
        }else if(this.isFocused() && stateTexCoords.containsKey(STATE_FOCUSED)){
            renderState = STATE_FOCUSED;
        }

        Vector2i uv = getUVForState(renderState);
        gfx.blit(
            texture,
            this.getX(), this.getY(), 
            uv.x, uv.y,
            this.getWidth(), this.getHeight()
        );
    }

    private Vector2i getUVForState(String state){
        return stateTexCoords.getOrDefault(state, stateTexCoords.get(defaultState));
    }
}
