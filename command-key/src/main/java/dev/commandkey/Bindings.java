package dev.commandkey;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import java.util.UUID;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.LevelResource;

public final class Bindings {
    static final String NAME = "command_key";
    static final int LIMIT = 255;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("command-key.properties");
    private static final Pattern KEY_SUFFIX = Pattern.compile(" #[0-9a-f]{10}$");

    private static boolean isKey(String name) {
        return name.equals(NAME) || name.startsWith(NAME + ":");
    }

    public static String anvilName(ItemStack input, String typed) {
        if (input.getItem() != Items.STICK) return typed;
        // Inserting an existing key also fires the text field's change callback.
        if (input.getCustomName() != null && typed.equals(input.getCustomName().getString())) return typed;
        // Only the bare name requests a new ID. Preserve explicit IDs verbatim.
        if (!Option.AUTO_ID.enabled || !NAME.equals(typed.strip())) return typed;
        return freshName();
    }

    static String freshName() {
        return NAME + " #" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    static String id(Minecraft client, ItemStack stack) {
        if (stack.getItem() != Items.STICK || stack.getCustomName() == null) return null;
        String name = stack.getCustomName().getString().strip();
        if (!isKey(KEY_SUFFIX.matcher(name).replaceFirst(""))) return null;
        // Keep existing saved commands under their original storage keys.
        name = "Command Key" + name.substring(NAME.length());
        String scope = scope(client);
        return scope == null ? null : scope + name;
    }

    static String scope(Minecraft client) {
        var local = client.getSingleplayerServer();
        var remote = client.getCurrentServer();
        if (local == null && remote == null) return null;
        String scope = local != null ? "world:" + local.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize()
                : "server:" + remote.ip;
        return client.getUser().getProfileId() + "|" + scope.length() + ":" + scope + "|";
    }

    static Properties load() throws IOException {
        Properties bindings = new Properties();
        if (Files.exists(FILE)) {
            try (var input = Files.newInputStream(FILE)) {
                bindings.load(input);
            }
        }
        return bindings;
    }

    static boolean save(String scope, String id, String command, int shortcut) throws IOException {
        Properties bindings = load();
        return save(bindings, scope, id, command, shortcut);
    }

    static boolean rebind(String scope, String id, int shortcut) throws IOException {
        Properties bindings = load();
        String command = bindings.getProperty(id);
        if (!id.startsWith(scope) || command == null || command.isBlank()) throw new IOException("Missing command");
        return save(bindings, scope, id, command, shortcut);
    }

    private static boolean save(Properties bindings, String scope, String id, String command, int shortcut) throws IOException {
        if (!Shortcuts.update(bindings, scope, id, command, shortcut)) return false;
        Path temp = Files.createTempFile(FILE.getParent(), "command-key", ".tmp");
        try {
            try (var output = Files.newOutputStream(temp)) {
                bindings.store(output, NAME + " local bindings");
            }
            Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
