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

    public enum GuiStyle {
        ETUDE, CLOTH
    }

    public enum CrosshairMode {
        NORMAL, BOW, GUN
    }

    public enum FullbrightMode {
        BRIGHTNESS, NIGHT_VISION
    }

    public enum OutlineMode {
        BEDROCK, CUSTOM
    }

    public enum TimeLock {
        OFF, DAY, NOON, SUNSET, NIGHT, MIDNIGHT
    }

    public enum HitParticleType {
        DUST, HEART, CRIT, ENCHANTED_HIT, FLAME, NOTE, TOTEM, CUSTOM
    }

    public enum HitSound {
        NONE, ORB, HIT, ANVIL, BELL, PLING, CUSTOM
    }

    public enum WeatherLock {
        OFF, CLEAR, RAIN, THUNDER
    }

    public enum UpdateChannel {
        AUTO, INDEV, BETA, RELEASE
    }

    public static final int CURRENT_CONFIG_VERSION = 3;
    public static final String DEFAULT_UPDATE_URL = "https://etude.i14a.dev/version.json";
    public static final String LEGACY_UPDATE_URL = "https://etude.i14a.workers.dev/version.json";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static EtudeConfig instance;
    private static String activeProfile = "Default";
    private static final java.util.Map<String, EtudeConfig> profiles = new java.util.LinkedHashMap<>();

    private static class ProfilesFile {
        public String active = "Default";
        public java.util.Map<String, EtudeConfig> profiles = new java.util.LinkedHashMap<>();
    }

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
    public Module serverStats = new Module(false, Anchor.TOP_LEFT, 0, 28);
    public Module coords = new Module(true, Anchor.TOP_LEFT, 0, 42);
    public Module armor = new Module(true, Anchor.BOTTOM_RIGHT, 0, 0);
    public Module effects = new Module(true, Anchor.TOP_RIGHT, 0, 0);
    public Module reachCombo = new Module(false, Anchor.TOP_LEFT, 0, 56);
    public Module itemCounter = new Module(false, Anchor.BOTTOM_LEFT, 0, -110);
    public Module playTime = new Module(false, Anchor.TOP_LEFT, 0, 70);
    public boolean elytraHud = false;
    public boolean modelGapFix = true;
    public boolean countHand = true;
    public boolean countTotem = true;
    public boolean countStew = false;
    public boolean countNoDebuff = false;
    public boolean countPearl = false;
    public boolean countGapple = false;
    public boolean countCrystal = false;
    public boolean countObsidian = false;
    public boolean countArrow = false;
    public boolean countGlowstone = false;
    public boolean countAnchor = false;
    public enum HitboxLook { ARROW, OLD, NONE }

    public boolean selfNametag = false;
    public boolean customHitbox = false;
    public int hitboxColor = 0xFFFFFF;
    public boolean hitboxEyeLine = true;
    public int hitboxEyeColor = 0xFF0000;
    public HitboxLook hitboxLook = HitboxLook.ARROW;
    public int hitboxLookColor = 0x0000FF;
    public boolean hitboxHeadBox = true;
    public boolean hitboxTeamColors = false;
    public int hitboxEnemyColor = 0xFF4040;
    public int hitboxAllyColor = 0x40FF60;
    public int hitboxPlayerColor = 0x40C0FF;
    public boolean noPause = false;
    public boolean noEscPause = false;
    public int escHoldMs = 600;
    public boolean keyToggle = false;
    public String keyToggleA = "key.jump";
    public String keyToggleB = "key.attack";
    public boolean swingSpeed = false;
    public int swingSpeedPercent = 50;
    public boolean showCps = true;
    public boolean showMouseButtons = true;
    public boolean showJump = true;
    public boolean background = true;
    public int backgroundOpacity = 47;
    public int textColor = 0xFFFFFF;
    public boolean textShadow = true;
    public boolean fullbright = false;
    public FullbrightMode fullbrightMode = FullbrightMode.BRIGHTNESS;
    public boolean scrollLock = false;
    public boolean disableSpectatorFlySpeed = false;
    public boolean blockOutline = false;
    public OutlineMode outlineMode = OutlineMode.BEDROCK;
    public int outlineColor = 0xFFFFFF;
    public int outlineOpacity = 100;
    public int overlayColor = 0xFFFFFF;
    public int overlayOpacity = 35;
    public boolean outlineRgb = false;
    public java.util.List<String> favorites = new java.util.ArrayList<>();
    public String lastModule = "";
    public boolean clientEnvironment = false;
    public TimeLock timeLock = TimeLock.DAY;
    public WeatherLock weatherLock = WeatherLock.CLEAR;
    public boolean customSky = false;
    public int skyColor = 0x78A7FF;
    public boolean fog = false;
    public boolean noFog = true;
    public boolean noFluidFog = false;
    public boolean noOverlay = false;
    public boolean noPumpkin = true;
    public boolean noPortal = false;
    public boolean noVignette = false;
    public boolean noSpyglass = false;
    public boolean classicHurtcam = false;
    public boolean motionBlur = false;
    public int motionBlurStrength = 70;
    public boolean saturation = false;
    public int saturationAmount = 150;
    public boolean fireOverlay = false;
    public boolean lowFire = true;
    public int lowFireOffset = 35;
    public boolean noFire = false;
    public boolean particles = false;
    public boolean particlesCrystal = true;
    public boolean particlesSword = true;
    public boolean particlesFall = true;
    public boolean particlesSmp = true;
    public boolean particlesBiome = true;
    public boolean particlesMobDeath = true;
    public boolean particlesCritical = true;
    public boolean particlesMace = true;
    public boolean hitParticle = false;
    public HitParticleType hitParticleType = HitParticleType.DUST;
    public int hitParticleCount = 8;
    public int hitColor = 0xFF4040;
    public HitSound hitSound = HitSound.NONE;
    public boolean viewmodel = false;
    public int viewmodelX = 0;
    public int viewmodelY = 0;
    public int viewmodelZ = 0;
    public int viewmodelScale = 100;
    public boolean oldAnimations = false;
    public boolean fovModule = false;
    public boolean sprintFov = true;
    public int speedFovPercent = 100;
    public int maxFov = 110;
    public boolean discordRpc = true;
    public boolean showServer = false;
    public boolean showUsername = true;
    public boolean showVersion = true;
    public boolean showLoader = true;
    public boolean crosshair = false;
    public float crosshairSize = 5;
    public float crosshairGap = 3;
    public float crosshairThickness = 1;
    public float crosshairOutline = 1;
    public boolean crosshairCenterDot = false;
    public float crosshairCenterDotSize = 1;
    public boolean crosshairFocusColor = true;
    public CrosshairMode crosshairMode = CrosshairMode.NORMAL;
    public int crosshairColor = 0xFFFFFF;
    public int crosshairEnemyColor = 0xFF4040;
    public int crosshairNeutralColor = 0xFFD040;
    public int crosshairAllyColor = 0x40FF60;
    public int crosshairPlayerColor = 0x40C0FF;
    public boolean crosshairThirdPersonBack = false;
    public boolean crosshairThirdPersonFront = false;
    public GuiStyle guiStyle = GuiStyle.ETUDE;
    public LogoStyle logoStyle = LogoStyle.DEFAULT;
    public boolean checkUpdates = true;
    public int configVersion = CURRENT_CONFIG_VERSION;
    public String updateUrl = DEFAULT_UPDATE_URL;
    public UpdateChannel updateChannel = UpdateChannel.AUTO;
    public String ignoredVersion = "";

    public long lockedTimeTicks() {
        if (!enabled || !clientEnvironment) {
            return -1L;
        }
        return switch (timeLock) {
            case DAY -> 1000L;
            case NOON -> 6000L;
            case SUNSET -> 12000L;
            case NIGHT -> 14000L;
            case MIDNIGHT -> 18000L;
            case OFF -> -1L;
        };
    }

    public static EtudeConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    private static Path path() {
        return Platform.getConfigFolder().resolve("etude.json");
    }

    private static Path profilesPath() {
        return Platform.getConfigFolder().resolve("etude-profiles.json");
    }

    public static String activeProfile() {
        get();
        return activeProfile;
    }

    public static java.util.List<String> profileNames() {
        get();
        return new java.util.ArrayList<>(profiles.keySet());
    }

    public static void switchProfile(String name) {
        get();
        EtudeConfig target = profiles.get(name);
        if (target == null || name.equals(activeProfile)) {
            return;
        }
        profiles.put(activeProfile, instance);
        activeProfile = name;
        instance = target;
        instance.save();
    }

    public static String cycleProfile() {
        java.util.List<String> names = profileNames();
        if (names.size() < 2) {
            return activeProfile;
        }
        switchProfile(names.get((names.indexOf(activeProfile) + 1) % names.size()));
        return activeProfile;
    }

    public static void createProfile(String name) {
        get();
        if (name == null || name.isBlank() || profiles.containsKey(name)) {
            return;
        }
        profiles.put(activeProfile, instance);
        EtudeConfig copy = GSON.fromJson(GSON.toJson(instance), EtudeConfig.class);
        profiles.put(name, copy);
        activeProfile = name;
        instance = copy;
        instance.save();
    }

    public static void deleteProfile(String name) {
        get();
        if (name == null || name.equals(activeProfile) || profiles.size() < 2) {
            return;
        }
        if (profiles.remove(name) != null) {
            instance.save();
        }
    }

    private static EtudeConfig load() {
        Path profilesFile = profilesPath();
        if (Files.exists(profilesFile)) {
            try (Reader reader = Files.newBufferedReader(profilesFile)) {
                ProfilesFile loaded = GSON.fromJson(reader, ProfilesFile.class);
                if (loaded != null && loaded.profiles != null && !loaded.profiles.isEmpty()) {
                    profiles.clear();
                    loaded.profiles.forEach((name, config) ->
                            profiles.put(name, config == null ? new EtudeConfig() : sanitize(config)));
                    activeProfile = profiles.containsKey(loaded.active) ? loaded.active
                            : profiles.keySet().iterator().next();
                    return profiles.get(activeProfile);
                }
            } catch (IOException | RuntimeException e) {
                EtudeMod.LOGGER.warn("Failed to load Etude profiles, using defaults", e);
            }
        }
        EtudeConfig legacy = loadLegacy();
        profiles.clear();
        profiles.put("Default", legacy);
        activeProfile = "Default";
        return legacy;
    }

    private static EtudeConfig sanitize(EtudeConfig loaded) {
        EtudeConfig defaults = new EtudeConfig();
        if (loaded.keystrokes == null) loaded.keystrokes = defaults.keystrokes;
        if (loaded.fps == null) loaded.fps = defaults.fps;
        if (loaded.ping == null) loaded.ping = defaults.ping;
        if (loaded.coords == null) loaded.coords = defaults.coords;
        if (loaded.armor == null) loaded.armor = defaults.armor;
        if (loaded.effects == null) loaded.effects = defaults.effects;
        if (loaded.updateUrl == null) loaded.updateUrl = defaults.updateUrl;
        migrate(loaded);
        if (loaded.logoStyle == null) loaded.logoStyle = defaults.logoStyle;
        if (loaded.guiStyle == null) loaded.guiStyle = defaults.guiStyle;
        if (loaded.crosshairMode == null) loaded.crosshairMode = defaults.crosshairMode;
        if (loaded.fullbrightMode == null) loaded.fullbrightMode = defaults.fullbrightMode;
        if (loaded.updateChannel == null) loaded.updateChannel = defaults.updateChannel;
        for (Module module : new Module[]{loaded.keystrokes, loaded.fps, loaded.ping,
                loaded.coords, loaded.armor, loaded.effects}) {
            if (module.anchor == null) module.anchor = Anchor.TOP_LEFT;
            if (module.scale <= 0) module.scale = 100;
        }
        return loaded;
    }

    private static void migrate(EtudeConfig loaded) {
        if (loaded.configVersion < 2) {
            // v2: the update server moved to etude.i14a.dev. Only configs
            // still pointing at the old default are migrated; a URL the
            // user set explicitly is respected.
            if (LEGACY_UPDATE_URL.equals(loaded.updateUrl)) {
                loaded.updateUrl = DEFAULT_UPDATE_URL;
            }
            loaded.configVersion = 2;
        }
        if (loaded.configVersion < 3) {
            // v3: Discord RPC no longer shows the server by default, and
            // existing configs are migrated to off once. Re-enabling it
            // afterwards is respected (configVersion is then 3).
            loaded.showServer = false;
            loaded.configVersion = 3;
        }
    }

    private static EtudeConfig loadLegacy() {
        Path path = path();
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                EtudeConfig loaded = GSON.fromJson(reader, EtudeConfig.class);
                if (loaded != null) {
                    return sanitize(loaded);
                }
            } catch (IOException | RuntimeException e) {
                EtudeMod.LOGGER.warn("Failed to load Etude config, using defaults", e);
            }
        }
        return new EtudeConfig();
    }

    public void save() {
        profiles.put(activeProfile, this);
        ProfilesFile file = new ProfilesFile();
        file.active = activeProfile;
        file.profiles = profiles;
        try {
            Files.createDirectories(profilesPath().getParent());
            try (Writer writer = Files.newBufferedWriter(profilesPath())) {
                GSON.toJson(file, writer);
            }
        } catch (IOException e) {
            EtudeMod.LOGGER.warn("Failed to save Etude config", e);
        }
    }
}
