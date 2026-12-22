package dev.commandkey;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.IOException;
import java.util.List;
import java.util.Properties;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

final class ShortcutScreen extends Screen {
    private final String scope;
    private String listening;
    private String status = "";
    private int page;

    ShortcutScreen(String scope) {
        super(Component.literal("Command Key shortcuts"));
        this.scope = scope;
    }

    private Button button(String text, int x, int y, int w, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(text), b -> action.run())
                .bounds(x, y, w, 20).build());
    }

    private void turn(int delta) {
        listening = null;
        status = "";
        page += delta;
        rebuildWidgets();
    }

    @Override protected void init() {
        int center = width / 2;
        button("Done", center - 48, height - 30, 96, this::onClose);
        Properties bindings;
        try {
            bindings = Bindings.load();
        } catch (IOException | IllegalArgumentException error) {
            status = "Cannot read command-key.properties";
            return;
        }
        List<String> ids = bindings.stringPropertyNames().stream()
                .filter(id -> id.startsWith(scope) && !bindings.getProperty(id).isBlank())
                .sorted().toList();
        if (ids.isEmpty()) {
            status = "No commands yet. Sneak + use a command stick to save one.";
            return;
        }
        int rows = Math.max(1, (height - 84) / 24);
        int pages = (ids.size() + rows - 1) / rows;
        page = Math.clamp(page, 0, pages - 1);
        if (pages > 1) {
            button("Previous", center - 138, height - 30, 84, () -> turn(-1)).active = page > 0;
            button("Next", center + 54, height - 30, 84, () -> turn(1)).active = page + 1 < pages;
        }
        int w = Math.min(440, width - 24);
        for (int i = page * rows; i < Math.min(ids.size(), (page + 1) * rows); i++) {
            String id = ids.get(i);
            String name = id.substring(scope.length()).replaceFirst("^Command Key:?", "");
            String command = "/" + bindings.getProperty(id);
            String label = name.isBlank() ? command : name.strip() + "  " + command;
            int key = Shortcuts.key(bindings, id);
            String keyName = key == 0 ? "Unbound" :
                    InputConstants.Type.KEYBOARD.getOrCreate(key).getDisplayName().getString();
            if (id.equals(listening)) keyName = "Press a key...";
            String prefix = "[" + keyName + "]  ";
            String line = prefix + font.plainSubstrByWidth(label, Math.max(0, w - font.width(prefix) - 14));
            button(line, center - w / 2, 44 + (i % rows) * 24, w, () -> {
                listening = id.equals(listening) ? null : id;
                status = "";
                rebuildWidgets();
            }).setTooltip(Tooltip.create(Component.literal(label)));
        }
    }

    @Override public boolean keyPressed(KeyEvent event) {
        if (listening == null) return super.keyPressed(event);
        int key = event.key();
        if (key == InputConstants.KEY_ESCAPE) {
            listening = null;
            status = "";
        } else if (key > 0) {
            if (key == InputConstants.KEY_DELETE || key == InputConstants.KEY_BACKSPACE) key = 0;
            if (minecraft.player == null || !scope.equals(Bindings.scope(minecraft))) {
                onClose();
                return true;
            }
            try {
                if (Bindings.rebind(scope, listening, key)) {
                    KeyClient.reloadShortcuts();
                    listening = null;
                    status = key == 0 ? "Shortcut removed." : "Shortcut saved.";
                } else {
                    status = "Already assigned. Try another key or Esc.";
                }
            } catch (IOException | IllegalArgumentException error) {
                status = "Cannot save shortcut.";
                listening = null;
            }
        }
        rebuildWidgets();
        return true;
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics) {
        graphics.centeredText(font, title, width / 2, 10, 0xFF65E5CD);
        String hint = listening != null ? "Press a key to save / Delete unbinds / Esc cancels"
                : "Select a command to change its shortcut.";
        if (!status.isEmpty()) hint = status;
        graphics.centeredText(font, hint, width / 2, 26, 0xFFFFFFFF);
        super.extractRenderState(graphics);
    }
}
