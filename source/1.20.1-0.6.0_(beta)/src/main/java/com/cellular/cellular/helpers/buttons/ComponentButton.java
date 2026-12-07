package com.cellular.cellular.helpers.buttons;

import net.minecraft.network.chat.Component;

public class ComponentButton extends AbstractComponentButton {

    private final Runnable onPressAction;
    
    public ComponentButton(int x, int y, int textWidth, Component narrationTitle, OutlineType outlineType, int outlineHue, Runnable onPressAction){
        super(x, y, textWidth, narrationTitle, outlineType, outlineHue);

        this.onPressAction = onPressAction;
    }

    @Override
    public void onPress() {
        onPressAction.run();
    }
}
