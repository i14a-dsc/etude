package dev.i14a.etude;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.architectury.platform.Platform;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class EtudeConfig {
    public enum LogoStyle {
        DEFAULT, MINIMUM, DISABLED
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static EtudeConfig instance;

    public static class Module {
        public boolean enabled;
        public Anchor anchor;
        public int offsetX;
        public int offsetY;
        public int scale = 100;

        public Module() {
        }

        public Module(boolean enabled, Anchor anchor, int offsetX, int offsetY) {
            this.enabled = enabled;
            this.anchor = anchor;
            this.offsetX = offsetX;
            this.offsetY = offsetY;
        }
    }

    public boolean enabled = true;
    public Module keystrokes = new Module(true, Anchor.BOTTOM_LEFT, 0, 0);
    public Module fps = new Module(true, Anchor.TOP_LEFT, 0, 0);
    public Module ping = new Module(true, Anchor.TOP_LEFT, 0, 14);
    public Module coords = new Module(true, Anchor.TOP_LEFT, 0, 28);
    public Module armor = new Module(true, Anchor.BOTTOM_RIGHT, 0, 0);
    public Module effects = new Module(true, Anchor.TOP_RIGHT, 0, 0);
    public boolean showCps = true;
    public boolean showMouseButtons = true;
    public boolean showJump = true;
    public boolean background = true;
    public int backgroundOpacity = 47;
    public int textColor = 0xFFFFFF;
    public boolean textShadow = true;
    public boolean fullbright = false;
    public LogoStyle logoStyle = LogoStyle.DEFAULT;
    public boolean checkUpdates = true;
    public String updateUrl = "https://etude.i14a.workers.dev/version.json";
    public String ignoredVersion = "";

    public static EtudeConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    private static Path path() {
        return Platform.getConfigFolder().resolve("etude.json");
    }

    private static EtudeConfig load() {
        Path path = path();
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                EtudeConfig loaded = GSON.fromJson(reader, EtudeConfig.class);
                if (loaded != null) {
                    EtudeConfig defaults = new EtudeConfig();
                    if (loaded.keystrokes == null) loaded.keystrokes = defaults.keystrokes;
                    if (loaded.fps == null) loaded.fps = defaults.fps;
                    if (loaded.ping == null) loaded.ping = defaults.ping;
                    if (loaded.coords == null) loaded.coords = defaults.coords;
                    if (loaded.armor == null) loaded.armor = defaults.armor;
                    if (loaded.effects == null) loaded.effects = defaults.effects;
                    if (loaded.updateUrl == null) loaded.updateUrl = defaults.updateUrl;
                    for (Module module : new Module[]{loaded.keystrokes, loaded.fps, loaded.ping,
                            loaded.coords, loaded.armor, loaded.effects}) {
                        if (module.anchor == null) module.anchor = Anchor.TOP_LEFT;
                        if (module.scale <= 0) module.scale = 100;
                    }
                    return loaded;
                }
            } catch (IOException | RuntimeException e) {
                EtudeMod.LOGGER.warn("Failed to load Etude config, using defaults", e);
            }
        }
        return new EtudeConfig();
    }

    public void save() {
        try {
            Files.createDirectories(path().getParent());
            try (Writer writer = Files.newBufferedWriter(path())) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            EtudeMod.LOGGER.warn("Failed to save Etude config", e);
        }
    }
}
