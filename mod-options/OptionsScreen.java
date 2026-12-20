package dev.settings;

import java.io.IOException;
import java.util.EnumMap;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class OptionsScreen extends Screen {
    private final Screen parent;
    private final EnumMap<Option,Boolean> draft = new EnumMap<>(Option.class);
    private final EnumMap<Option,Button> buttons = new EnumMap<>(Option.class);
    private int top;
    private boolean error;

    OptionsScreen(Screen parent) {
        super(Component.literal(Option.TITLE));
        this.parent = parent;
        for (Option o : Option.values()) draft.put(o,o.enabled);
    }

    private Component label(Option o) {
        return Component.literal(o.label + ": " + (draft.get(o) ? "ON" : "OFF"));
    }

    private void change(Option o, boolean value) {
        draft.put(o,value);
        buttons.get(o).setMessage(label(o));
        updateAvailability();
    }

    private void updateAvailability() {
        buttons.forEach((o,b) -> b.active = o.parent == null || draft.get(o.parent));
    }

    @Override protected void init() {
        int w = Math.min(306, width - 18);
        int left = (width-w)/2;
        top = (height - draft.size()*24 - 72)/2;
        int y = top + 31;
        for (Option o : Option.values()) {
            buttons.put(o,addRenderableWidget(Button.builder(label(o), b -> change(o,!draft.get(o)))
                    .tooltip(Tooltip.create(Component.literal(o.help))).bounds(left,y,w,20).build()));
            y += 24;
        }
        updateAvailability();
        int size = (w-12)/3;
        addRenderableWidget(Button.builder(Component.literal("Defaults"), b -> {
            for (Option o : Option.values()) change(o,o.initial);
        }).bounds(left,y+10,size,20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose())
                .bounds(left+size+6,y+10,size,20).build());
        addRenderableWidget(Button.builder(Component.literal("Save"), b -> {
            try { Preferences.save(draft); onClose(); }
            catch (IOException e) { error = true; }
        }).bounds(left+2*size+12,y+10,size,20).build());
    }

    @Override public void onClose() { minecraft.gui.setScreen(parent); }

    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        g.centeredText(font,title,width/2,top,0xFFFFFFFF);
        g.centeredText(font,error ? "Could not save " + Option.FILE : "Hover over an option for details",
                width/2,top+14,error ? 0xFFFF8888 : 0xFFB9C6D6);
    }
}
