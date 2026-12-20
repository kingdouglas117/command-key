package dev.commandkey;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.IOException;
import net.minecraft.client.multiplayer.ClientSuggestionContext;
import net.minecraft.server.permissions.PermissionSet;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;

public final class KeyClient implements ClientModInitializer {
    private static boolean pressed;

    public void onInitializeClient() {
        Preferences.load();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) ->
                dispatcher.register(ClientCommands.literal("key")
                        .executes(ctx -> giveKey(ctx.getSource(), Bindings.freshName()))
                        .then(ClientCommands.argument("id", StringArgumentType.greedyString())
                                .executes(ctx -> giveKey(ctx.getSource(), Bindings.NAME + ":"
                                        + StringArgumentType.getString(ctx, "id").strip())))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!client.options.keyUse.isDown()) pressed = false;
        });
    }

    private static int giveKey(FabricClientCommandSource source, String name) {
        if (name.length() > 50 || name.equals(Bindings.NAME + ":")) {
            source.getPlayer().sendOverlayMessage(Component.literal("Use an ID of 1–38 characters."));
            return 0;
        }
        source.getPlayer().connection.sendCommand("give @s minecraft:stick[minecraft:custom_name="
                + StringTag.quoteAndEscape(name) + "] 1");
        return 1;
    }

    public static boolean tryUse() {
        if (!Option.KEYS.enabled) return false;
        Minecraft client = Minecraft.getInstance();
        var player = client.player;
        var connection = client.getConnection();
        if (player == null || connection == null || player.isSpectator() || player.isUsingItem()) return false;
        for (InteractionHand hand : InteractionHand.values()) {
            if (hand == InteractionHand.OFF_HAND && !Option.OFFHAND.enabled) continue;
            String id = Bindings.id(client, player.getItemInHand(hand));
            if (id == null) continue;
            if (pressed || client.gui.screen() != null) return true;
            pressed = true;
            try {
                String command = Bindings.load().getProperty(id, "");
                if (player.isSecondaryUseActive() || command.isBlank() || command.length() > Bindings.LIMIT
                        || command.chars().anyMatch(Character::isISOControl)) {
                    client.gui.setScreen(new Editor(hand, id, command));
                } else {
                    connection.sendCommand(command);
                }
            } catch (IOException | IllegalArgumentException error) {
                client.gui.setScreen(new Editor(hand, id, ""));
                if (client.gui.screen() instanceof Editor editor) editor.status = "Cannot read command-key.properties";
            }
            return true;
        }
        return false;
    }

    private static final class Editor extends Screen {
        private final InteractionHand hand;
        private final String id;
        private String status = "Save locally, then right-click to run.";
        private final String previous;
        private EditBox field;
        private CommandSuggestions suggestions;
        private int actionsY;
        private static final int LIST_Y = 72;

        Editor(InteractionHand hand, String id, String previous) {
            super(Component.literal(Bindings.NAME));
            this.hand = hand;
            this.id = id;
            this.previous = previous;
        }

        private String command() {
            String value = field.getValue().strip();
            return value.startsWith("/") ? value.substring(1).strip() : value;
        }

        private void save(String value) {
            if (minecraft.player == null) return;
            var stack = minecraft.player.getItemInHand(hand);
            if (!id.equals(Bindings.id(minecraft, stack))) {
                status = "Hold the same key to save.";
                return;
            }
            try {
                Bindings.save(id, value);
                onClose();
            } catch (IOException | IllegalArgumentException error) {
                status = "Cannot save command-key.properties";
            }
        }

        private void share() {
            var player = minecraft.player;
            if (player == null || !id.equals(Bindings.id(minecraft, player.getItemInHand(hand)))) {
                status = "Hold the same key to share.";
                return;
            }
            player.connection.sendCommand(SharedBook.give(player.getGameProfile().name(), command(),
                    text -> font.plainSubstrByWidth(text, 108)));
            onClose();
        }

        protected void init() {
            int span = Math.min(330, width - 44);
            int left = (width - span) / 2;
            int rows = Math.clamp((height - LIST_Y - 60) / 12, 1, 10);
            actionsY = LIST_Y + rows * 12 + 26;
            String draft = field == null ? previous : field.getValue();
            field = new EditBox(font, left, LIST_Y - 22, span, 20, Component.literal("Command"));
            field.setMaxLength(Bindings.LIMIT + 1);
            field.setValue(draft);
            addRenderableWidget(field);
            setInitialFocus(field);
            suggestions = new CommandSuggestions(minecraft, this, field, font,
                    true, false, 0, rows, false, 0xF020293B);
            suggestions.setAllowSuggestions(true);
            suggestions.setAllowHiding(true);
            int size = (span - 18) / 4;
            Button save = addRenderableWidget(Button.builder(Component.literal("Save"), button -> save(command()))
                    .bounds(left, actionsY, size, 20).build());
            Button share = addRenderableWidget(Button.builder(Component.literal("Share"), button -> share())
                    .tooltip(net.minecraft.client.gui.components.Tooltip.create(
                            Component.literal("Create a vanilla book with /give. The preview uses your command list. Each reader's client checks the command again.")))
                    .bounds(left + size + 6, actionsY, size, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Clear"), button -> save(""))
                    .bounds(left + 2 * size + 12, actionsY, size, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> onClose())
                    .bounds(left + 3 * size + 18, actionsY, size, 20).build());
            field.setResponder(value -> refresh(save, share));
            refresh(save, share);
        }

        private void refresh(Button save, Button share) {
            save.active = !command().isBlank() && command().length() <= Bindings.LIMIT;
            share.active = save.active;
            var connection = minecraft.getConnection();
            status = "Save locally, then right-click to run.";
            if (Option.PREVIEW.enabled && share.active && connection != null) {
                var restricted = new ClientSuggestionContext(connection, minecraft, PermissionSet.NO_PERMISSIONS);
                status = switch (connection.commandSuggestions().verifyCommand(command(),
                        connection.getSuggestionsProvider(), restricted)) {
                    case NO_ISSUES -> "Book preview: one click";
                    case PARSE_ERRORS -> "Book preview: check command syntax";
                    case PERMISSIONS_REQUIRED -> "Book: confirm (permissions)";
                    case SIGNATURE_REQUIRED -> "Book: confirm (signature)";
                };
            }
            if (Option.SUGGEST.enabled) suggestions.updateCommandInfo();
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            return (Option.SUGGEST.enabled && field.isFocused() && suggestions.keyPressed(event)) || super.keyPressed(event);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            return (Option.SUGGEST.enabled && suggestions.mouseClicked(event)) || super.mouseClicked(event, doubleClick);
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
            return (Option.SUGGEST.enabled && suggestions.mouseScrolled(vertical)) || super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
        }

        public void extractRenderState(GuiGraphicsExtractor graphics) {
            int span = Math.min(330, width - 44);
            int left = (width - span) / 2;
            int top = LIST_Y;
            graphics.fill(left - 12, top - 65, left + span + 12, actionsY + 32, 0xF5141926);
            graphics.fill(left - 12, top - 65, left + span + 12, top - 63, 0xFF65E5CD);
            graphics.text(font, title, left, top - 52, 0xFF65E5CD);
            graphics.text(font, "Command", left, top - 35, 0xFFE7EAF0);
            String count = command().length() + " / 255";
            graphics.text(font, count, left + span - font.width(count), top - 35, 0xFFAEBBD1);
            if (Option.SUGGEST.enabled) graphics.text(font, "Tab to complete  /  Arrows to select", left, actionsY - 23, 0xFFE7EAF0);
            graphics.text(font, status, left, actionsY - 12, 0xFFAEBBD1);
            super.extractRenderState(graphics);
            graphics.nextStratum();
            if (Option.SUGGEST.enabled) suggestions.extractRenderState(graphics);
        }
    }
}
