package dev.settings;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumMap;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

final class Preferences {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve(Option.FILE);

    static void load() {
        if (!Files.isRegularFile(FILE)) return;
        Properties props = new Properties();
        try (var in = Files.newInputStream(FILE)) {
            props.load(in);
            for (Option o : Option.values()) {
                String value = props.getProperty(o.name());
                if ("true".equals(value) || "false".equals(value)) o.enabled = Boolean.parseBoolean(value);
            }
        } catch (IOException | IllegalArgumentException e) {
            System.getLogger(Option.TITLE).log(System.Logger.Level.WARNING, "Cannot read " + FILE, e);
        }
    }

    static void save(EnumMap<Option,Boolean> draft) throws IOException {
        Properties props = new Properties();
        draft.forEach((key,value) -> props.setProperty(key.name(),value.toString()));
        Files.createDirectories(FILE.getParent());
        Path tmp = Files.createTempFile(FILE.getParent(), Option.FILE, ".tmp");
        try {
            try (var out = Files.newOutputStream(tmp)) { props.store(out, Option.TITLE); }
            Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tmp);
        }
        draft.forEach((key,value) -> key.enabled = value);
        Option.apply();
    }
}
