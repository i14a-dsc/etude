package dev.i14a.etude;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

public final class EtudeGui {
    private static final int BG = 0xE60B0B10;
    private static final int PANEL = 0xFF16161E;
    private static final int PANEL_HOVER = 0xFF1E1E28;
    private static final int BORDER = 0xFF2A2A36;
    private static final int TEXT = 0xFFF2F2F5;
    private static final int MUTED = 0xFF9A9AA5;
    private static final int ACCENT = 0xFFF2F2F5;
    private static final int OFF = 0xFF3A3A46;

    private record ModuleCard(String name, String category, BooleanSupplier enabled,
                              Consumer<Boolean> setEnabled, List<Setting> settings) {
    }

    private static final String[] FILTERS =
            {"All", "Favorites", "Visual", "HUD", "Gameplay", "Other", "On", "Off"};

    private sealed interface Setting {
        record Toggle(String label, BooleanSupplier get, Consumer<Boolean> set) implements Setting {
        }

        record Slider(String label, int min, int max, IntSupplier get, java.util.function.IntConsumer set)
                implements Setting {
        }

        record Cycle(String label, java.util.function.Supplier<String> get, Runnable next) implements Setting {
        }

        record Color(String label, IntSupplier get, java.util.function.IntConsumer set) implements Setting {
        }

        record FloatSlider(String label, int minTenths, int maxTenths, IntSupplier getTenths,
                           java.util.function.IntConsumer setTenths) implements Setting {
        }
    }

    private String selectedName = EtudeConfig.get().lastModule;
    private int tab;
    private int filter;
    private int scroll;
    private String search = "";
    private boolean searchFocused;
    private Setting.Color picker;
    private float pickerHue;
    private float pickerSat;
    private float pickerVal;
    private String hexInput = "";
    private boolean hexFocused;
    private int pickerDrag;
    private Setting.Slider editingSlider;
    private Setting.FloatSlider editingFloat;
    private int settingsScroll;
    private int settingsMaxScroll;
    private String editText = "";
    private String editingLabel;
    private Setting.Slider dragging;
    private int dragX;
    private int dragWidth;
    private final Runnable openCloth;
    private final Runnable close;

    public EtudeGui(Runnable openCloth, Runnable close) {
        this.openCloth = openCloth;
        this.close = close;
    }

    private List<ModuleCard> cards(EtudeConfig config) {
        List<ModuleCard> cards = new ArrayList<>();
        cards.add(moduleCard("Keystrokes", "HUD", config.keystrokes, List.of(
                new Setting.Toggle("CPS", () -> config.showCps, v -> config.showCps = v),
                new Setting.Toggle("Mouse Buttons", () -> config.showMouseButtons, v -> config.showMouseButtons = v),
                new Setting.Toggle("Jump", () -> config.showJump, v -> config.showJump = v))));
        cards.add(moduleCard("FPS", "HUD", config.fps, List.of()));
        cards.add(moduleCard("Ping", "HUD", config.ping, List.of()));
        cards.add(moduleCard("Server Stats", "HUD", config.serverStats, List.of()));
        cards.add(moduleCard("Coordinates", "HUD", config.coords, List.of()));
        cards.add(moduleCard("Armor", "HUD", config.armor, List.of()));
        cards.add(moduleCard("Effects", "HUD", config.effects, List.of()));
        cards.add(new ModuleCard("Fullbright", "Visual", () -> config.fullbright, v -> config.fullbright = v, List.of(
                new Setting.Cycle("Mode", () -> config.fullbrightMode.name(), () -> {
                    EtudeConfig.FullbrightMode[] values = EtudeConfig.FullbrightMode.values();
                    config.fullbrightMode = values[(config.fullbrightMode.ordinal() + 1) % values.length];
                }))));
        cards.add(new ModuleCard("Scroll Lock", "Gameplay", () -> config.scrollLock, v -> config.scrollLock = v,
                List.of(new Setting.Toggle("Disable Spectator Fly Speed",
                        () -> config.disableSpectatorFlySpeed, v -> config.disableSpectatorFlySpeed = v))));
        cards.add(new ModuleCard("Block Outline", "Visual", () -> config.blockOutline, v -> config.blockOutline = v, List.of(
                new Setting.Cycle("Mode", () -> config.outlineMode.name(), () -> {
                    EtudeConfig.OutlineMode[] values = EtudeConfig.OutlineMode.values();
                    config.outlineMode = values[(config.outlineMode.ordinal() + 1) % values.length];
                }),
                new Setting.Color("Outline Color", () -> config.outlineColor, v -> config.outlineColor = v),
                new Setting.Slider("Outline Opacity %", 0, 100,
                        () -> config.outlineOpacity, v -> config.outlineOpacity = v),
                new Setting.Color("Overlay Color", () -> config.overlayColor, v -> config.overlayColor = v),
                new Setting.Slider("Overlay Opacity %", 0, 100,
                        () -> config.overlayOpacity, v -> config.overlayOpacity = v),
                new Setting.Toggle("RGB", () -> config.outlineRgb, v -> config.outlineRgb = v))));
        cards.add(new ModuleCard("Client Environment", "Visual",
                () -> config.clientEnvironment, v -> config.clientEnvironment = v, List.of(
                new Setting.Cycle("Time", () -> config.timeLock.name(), () -> {
                    EtudeConfig.TimeLock[] values = EtudeConfig.TimeLock.values();
                    config.timeLock = values[(config.timeLock.ordinal() + 1) % values.length];
                }),
                new Setting.Cycle("Weather", () -> config.weatherLock.name(), () -> {
                    EtudeConfig.WeatherLock[] values = EtudeConfig.WeatherLock.values();
                    config.weatherLock = values[(config.weatherLock.ordinal() + 1) % values.length];
                }),
                new Setting.Toggle("Custom Sky", () -> config.customSky, v -> config.customSky = v),
                new Setting.Color("Sky Color", () -> config.skyColor, v -> config.skyColor = v))));
        cards.add(new ModuleCard("Fog", "Visual", () -> config.fog, v -> config.fog = v, List.of(
                new Setting.Toggle("No Fog", () -> config.noFog, v -> config.noFog = v),
                new Setting.Toggle("No Lava/Water Fog", () -> config.noFluidFog, v -> config.noFluidFog = v))));
        cards.add(new ModuleCard("No Overlay", "Visual", () -> config.noOverlay, v -> config.noOverlay = v, List.of(
                new Setting.Toggle("No Pumpkin", () -> config.noPumpkin, v -> config.noPumpkin = v),
                new Setting.Toggle("No Portal Overlay", () -> config.noPortal, v -> config.noPortal = v),
                new Setting.Toggle("No Vignette", () -> config.noVignette, v -> config.noVignette = v),
                new Setting.Toggle("No Spyglass", () -> config.noSpyglass, v -> config.noSpyglass = v))));
        cards.add(new ModuleCard("Classic Hurtcam", "Visual",
                () -> config.classicHurtcam, v -> config.classicHurtcam = v, List.of()));
        cards.add(new ModuleCard("Motion Blur", "Visual", () -> config.motionBlur, v -> config.motionBlur = v,
                List.of(new Setting.Slider("Strength %", 10, 90,
                        () -> config.motionBlurStrength, v -> config.motionBlurStrength = v))));
        cards.add(new ModuleCard("Saturation", "Visual", () -> config.saturation, v -> config.saturation = v,
                List.of(new Setting.Slider("Amount %", 0, 200,
                        () -> config.saturationAmount, v -> config.saturationAmount = v))));
        cards.add(new ModuleCard("Fire Overlay", "Visual", () -> config.fireOverlay, v -> config.fireOverlay = v,
                List.of(new Setting.Toggle("Low Fire", () -> config.lowFire, v -> config.lowFire = v),
                        new Setting.Slider("Low Fire Offset %", 0, 100,
                                () -> config.lowFireOffset, v -> config.lowFireOffset = v),
                        new Setting.Toggle("No Fire", () -> config.noFire, v -> config.noFire = v))));
        cards.add(new ModuleCard("Particles", "Visual", () -> config.particles, v -> config.particles = v,
                List.of(new Setting.Toggle("Crystal PvP", () -> config.particlesCrystal,
                                v -> config.particlesCrystal = v),
                        new Setting.Toggle("Sword", () -> config.particlesSword, v -> config.particlesSword = v),
                        new Setting.Toggle("Fall / Splash", () -> config.particlesFall,
                                v -> config.particlesFall = v),
                        new Setting.Toggle("SMP", () -> config.particlesSmp, v -> config.particlesSmp = v),
                        new Setting.Toggle("Biome", () -> config.particlesBiome, v -> config.particlesBiome = v),
                        new Setting.Toggle("Mob Death", () -> config.particlesMobDeath,
                                v -> config.particlesMobDeath = v),
                        new Setting.Toggle("Critical", () -> config.particlesCritical,
                                v -> config.particlesCritical = v),
                        new Setting.Toggle("Mace", () -> config.particlesMace, v -> config.particlesMace = v))));
        cards.add(new ModuleCard("Custom Hit", "Gameplay", () -> config.hitParticle,
                v -> config.hitParticle = v, List.of(
                        
                        new Setting.Cycle("Hit Texture", () -> config.hitParticleType.name(), () -> {
                            EtudeConfig.HitParticleType[] values = EtudeConfig.HitParticleType.values();
                            config.hitParticleType = values[(config.hitParticleType.ordinal() + 1) % values.length];
                        }),
                        new Setting.Slider("Hit Count", 1, 30,
                                () -> config.hitParticleCount, v -> config.hitParticleCount = v),
                        new Setting.Color("Hit Color", () -> config.hitColor, v -> config.hitColor = v),
                        new Setting.Cycle("Hit Sound", () -> config.hitSound.name(), () -> {
                            EtudeConfig.HitSound[] values = EtudeConfig.HitSound.values();
                            config.hitSound = values[(config.hitSound.ordinal() + 1) % values.length];
                        }))));
        cards.add(moduleCard("Reach / Combo", "HUD", config.reachCombo, List.of()));
        cards.add(moduleCard("Item Counter", "HUD", config.itemCounter, List.of(
                new Setting.Toggle("Hand Item", () -> config.countHand, v -> config.countHand = v),
                new Setting.Toggle("Totem", () -> config.countTotem, v -> config.countTotem = v),
                new Setting.Toggle("Stew", () -> config.countStew, v -> config.countStew = v),
                new Setting.Toggle("NoDebuff", () -> config.countNoDebuff, v -> config.countNoDebuff = v),
                new Setting.Toggle("Ender Pearl", () -> config.countPearl, v -> config.countPearl = v),
                new Setting.Toggle("Golden Apple", () -> config.countGapple, v -> config.countGapple = v),
                new Setting.Toggle("End Crystal", () -> config.countCrystal, v -> config.countCrystal = v),
                new Setting.Toggle("Obsidian", () -> config.countObsidian, v -> config.countObsidian = v),
                new Setting.Toggle("Arrow", () -> config.countArrow, v -> config.countArrow = v),
                new Setting.Toggle("Glowstone", () -> config.countGlowstone, v -> config.countGlowstone = v),
                new Setting.Toggle("Respawn Anchor", () -> config.countAnchor, v -> config.countAnchor = v))));
        cards.add(moduleCard("Play Time", "HUD", config.playTime, List.of()));
        cards.add(new ModuleCard("Elytra HUD", "HUD", () -> config.elytraHud, v -> config.elytraHud = v, List.of()));
        cards.add(new ModuleCard("Model Gap Fix", "Visual", () -> config.modelGapFix, v -> config.modelGapFix = v, List.of()));
        cards.add(new ModuleCard("Self Nametag", "Visual",
                () -> config.selfNametag, v -> config.selfNametag = v, List.of()));
        cards.add(new ModuleCard("Custom Hitbox", "Visual",
                () -> config.customHitbox, v -> config.customHitbox = v, List.of(
                new Setting.Color("Box Color", () -> config.hitboxColor, v -> config.hitboxColor = v),
                new Setting.Toggle("Eye Line", () -> config.hitboxEyeLine, v -> config.hitboxEyeLine = v),
                new Setting.Color("Eye Color", () -> config.hitboxEyeColor, v -> config.hitboxEyeColor = v),
                new Setting.Cycle("Look Line", () -> config.hitboxLook.name(), () -> {
                    EtudeConfig.HitboxLook[] values = EtudeConfig.HitboxLook.values();
                    config.hitboxLook = values[(config.hitboxLook.ordinal() + 1) % values.length];
                }),
                new Setting.Color("Look Color", () -> config.hitboxLookColor, v -> config.hitboxLookColor = v),
                new Setting.Toggle("Team Colors", () -> config.hitboxTeamColors, v -> config.hitboxTeamColors = v),
                new Setting.Color("Enemy Color", () -> config.hitboxEnemyColor, v -> config.hitboxEnemyColor = v),
                new Setting.Color("Ally Color", () -> config.hitboxAllyColor, v -> config.hitboxAllyColor = v),
                new Setting.Color("Player Color", () -> config.hitboxPlayerColor, v -> config.hitboxPlayerColor = v))));
        cards.add(new ModuleCard("No Pause", "Gameplay", () -> config.noPause, v -> { config.noPause = v; VersionShim.setPauseOnLostFocus(!v); }, List.of()));
        cards.add(new ModuleCard("Swing Speed", "Visual", () -> config.swingSpeed, v -> config.swingSpeed = v, List.of(
                new Setting.Slider("Speed %", 10, 200, () -> config.swingSpeedPercent, v -> config.swingSpeedPercent = v))));
        cards.add(new ModuleCard("Viewmodel", "Visual", () -> config.viewmodel, v -> config.viewmodel = v,
                List.of(new Setting.Slider("Offset X", -100, 100, () -> config.viewmodelX, v -> config.viewmodelX = v),
                        new Setting.Slider("Offset Y", -100, 100, () -> config.viewmodelY, v -> config.viewmodelY = v),
                        new Setting.Slider("Offset Z", -100, 100, () -> config.viewmodelZ, v -> config.viewmodelZ = v),
                        new Setting.Slider("Scale %", 50, 150, () -> config.viewmodelScale,
                                v -> config.viewmodelScale = v))));
        cards.add(new ModuleCard("Old Animations", "Visual",
                () -> config.oldAnimations, v -> config.oldAnimations = v, List.of()));
        cards.add(new ModuleCard("FOV", "Visual", () -> config.fovModule, v -> config.fovModule = v,
                List.of(new Setting.Toggle("Sprint FOV", () -> config.sprintFov, v -> config.sprintFov = v),
                        new Setting.Slider("Speed FOV %", 0, 100,
                                () -> config.speedFovPercent, v -> config.speedFovPercent = v),
                        new Setting.Slider("Max FOV", 70, 130, () -> config.maxFov, v -> config.maxFov = v))));
        cards.add(new ModuleCard("Discord RPC", "Other", () -> config.discordRpc, v -> config.discordRpc = v, List.of(
                new Setting.Toggle("Show Server", () -> config.showServer, v -> config.showServer = v),
                new Setting.Toggle("Show Username", () -> config.showUsername, v -> config.showUsername = v),
                new Setting.Toggle("Show Version", () -> config.showVersion, v -> config.showVersion = v),
                new Setting.Toggle("Show Loader", () -> config.showLoader, v -> config.showLoader = v))));
        cards.add(new ModuleCard("Crosshair", "Visual", () -> config.crosshair, v -> config.crosshair = v, List.of(
                new Setting.FloatSlider("Size", 10, 150, () -> Math.round(config.crosshairSize * 10), v -> config.crosshairSize = v / 10.0f),
                new Setting.FloatSlider("Gap", 0, 100, () -> Math.round(config.crosshairGap * 10), v -> config.crosshairGap = v / 10.0f),
                new Setting.FloatSlider("Thickness", 1, 50, () -> Math.round(config.crosshairThickness * 10),
                        v -> config.crosshairThickness = v / 10.0f),
                new Setting.FloatSlider("Outline", 0, 30, () -> Math.round(config.crosshairOutline * 10),
                        v -> config.crosshairOutline = v / 10.0f),
                new Setting.Toggle("Center Dot", () -> config.crosshairCenterDot,
                        v -> config.crosshairCenterDot = v),
                new Setting.FloatSlider("Center Dot Size", 1, 50,
                        () -> Math.round(config.crosshairCenterDotSize * 10),
                        v -> config.crosshairCenterDotSize = v / 10.0f),
                new Setting.Toggle("Focus Color", () -> config.crosshairFocusColor,
                        v -> config.crosshairFocusColor = v),
                new Setting.Cycle("Mode", () -> config.crosshairMode.name(), () -> {
                    EtudeConfig.CrosshairMode[] values = EtudeConfig.CrosshairMode.values();
                    config.crosshairMode = values[(config.crosshairMode.ordinal() + 1) % values.length];
                }),
                new Setting.Color("Color", () -> config.crosshairColor, v -> config.crosshairColor = v),
                new Setting.Color("Enemy Color", () -> config.crosshairEnemyColor, v -> config.crosshairEnemyColor = v),
                new Setting.Color("Neutral Color", () -> config.crosshairNeutralColor,
                        v -> config.crosshairNeutralColor = v),
                new Setting.Color("Ally Color", () -> config.crosshairAllyColor,
                        v -> config.crosshairAllyColor = v),
                new Setting.Color("Player Color", () -> config.crosshairPlayerColor,
                        v -> config.crosshairPlayerColor = v),
                new Setting.Toggle("Show Third Person Back", () -> config.crosshairThirdPersonBack,
                        v -> config.crosshairThirdPersonBack = v),
                new Setting.Toggle("Show Third Person Front", () -> config.crosshairThirdPersonFront,
                        v -> config.crosshairThirdPersonFront = v))));
        cards.add(new ModuleCard("Logo", "Visual", () -> config.logoStyle != EtudeConfig.LogoStyle.DISABLED,
                v -> config.logoStyle = v ? EtudeConfig.LogoStyle.DEFAULT : EtudeConfig.LogoStyle.DISABLED,
                List.of(new Setting.Cycle("Style", () -> config.logoStyle.name(), () -> {
                    EtudeConfig.LogoStyle[] values = EtudeConfig.LogoStyle.values();
                    config.logoStyle = values[(config.logoStyle.ordinal() + 1) % values.length];
                }))));
        return cards;
    }

    private ModuleCard moduleCard(String name, String category, EtudeConfig.Module module, List<Setting> extra) {
        List<Setting> settings = new ArrayList<>();
        settings.add(new Setting.Cycle("Anchor", () -> module.anchor.name(), () -> {
            Anchor[] values = Anchor.values();
            module.anchor = values[(module.anchor.ordinal() + 1) % values.length];
        }));
        settings.add(new Setting.Slider("Offset X", -500, 500, () -> module.offsetX, v -> module.offsetX = v));
        settings.add(new Setting.Slider("Offset Y", -500, 500, () -> module.offsetY, v -> module.offsetY = v));
        settings.add(new Setting.Slider("Scale %", 50, 200, () -> module.scale, v -> module.scale = v));
        settings.addAll(extra);
        return new ModuleCard(name, category, () -> module.enabled, v -> module.enabled = v, settings);
    }

    private List<Setting> generalSettings(EtudeConfig config) {
        return List.of(
                new Setting.Toggle("Enabled", () -> config.enabled, v -> config.enabled = v),
                new Setting.Toggle("Background", () -> config.background, v -> config.background = v),
                new Setting.Slider("Background Opacity %", 0, 100,
                        () -> config.backgroundOpacity, v -> config.backgroundOpacity = v),
                new Setting.Color("Text Color", () -> config.textColor, v -> config.textColor = v),
                new Setting.Toggle("Text Shadow", () -> config.textShadow, v -> config.textShadow = v),
                new Setting.Toggle("Check Updates", () -> config.checkUpdates, v -> config.checkUpdates = v),
                new Setting.Cycle("Update Channel", () -> config.updateChannel.name(), () -> {
                    EtudeConfig.UpdateChannel[] values = EtudeConfig.UpdateChannel.values();
                    config.updateChannel = values[(config.updateChannel.ordinal() + 1) % values.length];
                }),
                new Setting.Cycle("Profile", EtudeConfig::activeProfile, EtudeConfig::cycleProfile));
    }

    private record Layout(int panelX, int panelY, int panelW, int panelH, int gridX, int gridY,
                          int cardW, int cardH, int settingsX, int settingsW) {
    }

    private Layout layout(Canvas canvas) {
        int panelW = Math.min(460, canvas.width() - 20);
        int panelH = Math.min(300, canvas.height() - 20);
        int panelX = (canvas.width() - panelW) / 2;
        int panelY = (canvas.height() - panelH) / 2;
        int settingsW = 170;
        int gridW = panelW - settingsW - 44;
        int cardW = (gridW - 8) / 2;
        return new Layout(panelX, panelY, panelW, panelH, panelX + 12, panelY + 84,
                cardW, 34, panelX + panelW - settingsW - 12, settingsW);
    }

    private List<ModuleCard> visibleCards(EtudeConfig config) {
        List<ModuleCard> result = new ArrayList<>();
        for (ModuleCard card : cards(config)) {
            boolean match = switch (FILTERS[filter]) {
                case "Favorites" -> config.favorites.contains(card.name);
                case "On" -> card.enabled.getAsBoolean();
                case "Off" -> !card.enabled.getAsBoolean();
                case "All" -> true;
                default -> card.category.equals(FILTERS[filter]);
            };
            if (match && card.name.toLowerCase().contains(search.toLowerCase())) {
                result.add(card);
            }
        }
        return result;
    }

    public void scroll(Canvas canvas, double mouseX, double mouseY, double amount) {
        Layout layout = layout(canvas);
        boolean overSettings = tab == 1
                || (tab == 0 && mouseX >= layout.settingsX && mouseY >= layout.gridY);
        if (overSettings) {
            settingsScroll = Math.max(0, Math.min(settingsMaxScroll,
                    settingsScroll + (amount < 0 ? 24 : -24)));
        } else {
            scroll = Math.max(0, scroll + (amount < 0 ? 1 : -1));
        }
    }

    public boolean type(char c) {
        if (picker != null && hexFocused) {
            if (Character.digit(c, 16) >= 0 && hexInput.length() < 6) {
                hexInput += Character.toUpperCase(c);
                if (hexInput.length() == 6) {
                    applyHex();
                }
            }
            return true;
        }
        if (editingSlider != null || editingFloat != null) {
            if (Character.isDigit(c) || (c == '-' && editText.isEmpty())
                    || (c == '.' && editingFloat != null && !editText.contains("."))) {
                editText += c;
            }
            return true;
        }
        if (!searchFocused || c < 32) {
            return false;
        }
        search += c;
        scroll = 0;
        return true;
    }

    public boolean backspace() {
        if (picker != null && hexFocused) {
            if (!hexInput.isEmpty()) {
                hexInput = hexInput.substring(0, hexInput.length() - 1);
            }
            return true;
        }
        if (editingSlider != null || editingFloat != null) {
            if (!editText.isEmpty()) {
                editText = editText.substring(0, editText.length() - 1);
            }
            return true;
        }
        if (!searchFocused || search.isEmpty()) {
            return searchFocused;
        }
        search = search.substring(0, search.length() - 1);
        scroll = 0;
        return true;
    }

    public void render(Canvas canvas, int mouseX, int mouseY) {
        EtudeConfig config = EtudeConfig.get();
        List<ModuleCard> cards = cards(config);
        Layout layout = layout(canvas);
        canvas.fill(0, 0, canvas.width(), canvas.height(), BG);
        canvas.fill(layout.panelX, layout.panelY, layout.panelW, layout.panelH, PANEL);
        canvas.fill(layout.panelX, layout.panelY, layout.panelW, 1, BORDER);
        canvas.fill(layout.panelX, layout.panelY + layout.panelH - 1, layout.panelW, 1, BORDER);
        canvas.fill(layout.panelX, layout.panelY, 1, layout.panelH, BORDER);
        canvas.fill(layout.panelX + layout.panelW - 1, layout.panelY, 1, layout.panelH, BORDER);
        canvas.logo(layout.panelX + 12, layout.panelY + 10, 62, 15);
        String profile = "Profile: " + EtudeConfig.activeProfile();
        canvas.text(profile, layout.panelX + 84, layout.panelY + 14, MUTED, false);
        if (UpdateChecker.available() != null) {
            String outdated = "outdated [!] v" + UpdateChecker.available().version() + " available";
            canvas.text(outdated, layout.panelX + 84 + canvas.textWidth(profile) + 12,
                    layout.panelY + 14, 0xFFFFD040, false);
        }
        String cloth = "Cloth Config";
        int clothX = layout.panelX + layout.panelW - 12 - canvas.textWidth(cloth);
        canvas.text(cloth, clothX, layout.panelY + 14,
                hover(mouseX, mouseY, clothX, layout.panelY + 10, canvas.textWidth(cloth), 14) ? TEXT : MUTED, false);

        String[] tabs = {"Modules", "General", "Profiles"};
        int tabX = layout.panelX + 12;
        for (int i = 0; i < tabs.length; i++) {
            int tabW = canvas.textWidth(tabs[i]) + 20;
            boolean active = tab == i;
            canvas.fill(tabX, layout.panelY + 34, tabW, 18, active ? PANEL_HOVER : BG);
            canvas.fill(tabX, layout.panelY + 34, tabW, 1, active ? ACCENT : BORDER);
            canvas.text(tabs[i], tabX + 10, layout.panelY + 39, active ? TEXT : MUTED, false);
            tabX += tabW + 8;
        }
        if (tab == 2) {
            int sx = layout.gridX;
            int sw = layout.panelW - 24;
            canvas.fill(sx, layout.gridY, sw, layout.panelH - 96, BG);
            canvas.text("Profiles", sx + 10, layout.gridY + 8, TEXT, false);
            int rowY = layout.gridY + 28;
            for (String name : EtudeConfig.profileNames()) {
                boolean active = name.equals(EtudeConfig.activeProfile());
                boolean hovered = hover(mouseX, mouseY, sx + 6, rowY - 3, sw - 12, 18);
                if (hovered || active) {
                    canvas.fill(sx + 6, rowY - 3, sw - 12, 18, PANEL_HOVER);
                }
                canvas.text(name, sx + 12, rowY + 1, active ? TEXT : MUTED, false);
                if (active) {
                    String label = "ACTIVE";
                    canvas.text(label, sx + sw - 12 - canvas.textWidth(label), rowY + 1, TEXT, false);
                } else {
                    String label = "Delete";
                    canvas.text(label, sx + sw - 12 - canvas.textWidth(label), rowY + 1,
                            hover(mouseX, mouseY, sx + sw - 60, rowY - 3, 54, 18) ? 0xFFFF6060 : MUTED, false);
                }
                rowY += 22;
            }
            canvas.text("+ New Profile", sx + 12, rowY + 4,
                    hover(mouseX, mouseY, sx + 6, rowY, 120, 16) ? TEXT : MUTED, false);
            return;
        }
        if (tab == 1) {
            int sx = layout.gridX;
            int sw = layout.panelW - 24;
            canvas.fill(sx, layout.gridY, sw, layout.panelH - 96, BG);
            canvas.text("General", sx + 10, layout.gridY + 8, TEXT, false);
            renderSettings(canvas, generalSettings(config), generalSettings(new EtudeConfig()), sx, layout.gridY + 28, sw, layout.panelH - 124);
            return;
        }
        int filterX = layout.panelX + 12;
        for (int i = 0; i < FILTERS.length; i++) {
            int w = canvas.textWidth(FILTERS[i]) + 10;
            canvas.fill(filterX, layout.panelY + 56, w, 16, i == filter ? PANEL_HOVER : BG);
            canvas.text(FILTERS[i], filterX + 5, layout.panelY + 60, i == filter ? TEXT : MUTED, false);
            filterX += w + 4;
        }
        int searchW = 104;
        int searchX = layout.panelX + layout.panelW - 12 - searchW;
        canvas.fill(searchX, layout.panelY + 34, searchW, 18, BG);
        canvas.fill(searchX, layout.panelY + 34, searchW, 1, searchFocused ? ACCENT : BORDER);
        String searchText = search.isEmpty() ? "Search..." : search + (searchFocused ? "_" : "");
        canvas.text(searchText, searchX + 6, layout.panelY + 39, search.isEmpty() ? MUTED : TEXT, false);

        List<ModuleCard> visible = visibleCards(config);
        int rows = Math.max(1, (layout.panelH - 96) / (layout.cardH + 8));
        int maxScroll = Math.max(0, (visible.size() + 1) / 2 - rows);
        scroll = Math.min(scroll, maxScroll);
        for (int i = 0; i < visible.size(); i++) {
            int row = i / 2 - scroll;
            if (row < 0 || row >= rows) {
                continue;
            }
            ModuleCard card = visible.get(i);
            int x = layout.gridX + (i % 2) * (layout.cardW + 8);
            int y = layout.gridY + row * (layout.cardH + 8);
            boolean isSelected = card.name.equals(selectedName);
            boolean hovered = hover(mouseX, mouseY, x, y, layout.cardW, layout.cardH);
            canvas.fill(x, y, layout.cardW, layout.cardH, hovered || isSelected ? PANEL_HOVER : BG);
            canvas.fill(x, y, layout.cardW, 1, isSelected ? ACCENT : BORDER);
            canvas.text(card.name, x + 8, y + 8, TEXT, false);
            canvas.text(card.enabled.getAsBoolean() ? "ON" : "OFF", x + 8, y + 20,
                    card.enabled.getAsBoolean() ? TEXT : MUTED, false);
            boolean favorite = config.favorites.contains(card.name);
            canvas.text("*", x + layout.cardW - 42, y + 8, favorite ? 0xFFFFD040 : MUTED, false);
            int toggleX = x + layout.cardW - 30;
            canvas.fill(toggleX, y + 10, 22, 12, card.enabled.getAsBoolean() ? ACCENT : OFF);
            int knobX = card.enabled.getAsBoolean() ? toggleX + 12 : toggleX + 2;
            canvas.fill(knobX, y + 12, 8, 8, card.enabled.getAsBoolean() ? BG : TEXT);
        }
        if (visible.isEmpty()) {
            canvas.text("No modules", layout.gridX + 8, layout.gridY + 8, MUTED, false);
        }

        ModuleCard current = cards.stream().filter(c -> c.name.equals(selectedName))
                .findFirst().orElse(cards.get(0));
        int sx = layout.settingsX;
        int sy = layout.gridY;
        canvas.fill(sx, sy, layout.settingsW, layout.panelH - 96, BG);
        canvas.text(current.name, sx + 10, sy + 8, TEXT, false);
        if (current.name.equals("FOV")) {
            canvas.text("May interfere with Zoom mods", sx + 10, sy + 18, 0xFFFFD040, false);
        }
        renderSettings(canvas, current.settings,
                cards(new EtudeConfig()).stream().filter(c -> c.name.equals(current.name))
                        .findFirst().map(c -> c.settings).orElse(List.of()),
                sx, sy + 28, layout.settingsW, layout.panelH - 124);
        String hint = "Right-click: toggle  *: favorite  Scroll: list";
        canvas.text(hint, layout.panelX + 12, layout.panelY + layout.panelH - 16, MUTED, false);
        if (picker != null) {
            renderPicker(canvas, mouseX, mouseY);
        }
    }


    private void openPicker(Setting.Color color) {
        picker = color;
        int rgb = color.get.getAsInt() & 0xFFFFFF;
        float[] hsv = java.awt.Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, null);
        pickerHue = hsv[0];
        pickerSat = hsv[1];
        pickerVal = hsv[2];
        hexInput = String.format("%06X", rgb);
        hexFocused = false;
    }

    private int pickerColor() {
        return java.awt.Color.HSBtoRGB(pickerHue, pickerSat, pickerVal) & 0xFFFFFF;
    }

    private void applyPicker() {
        picker.set.accept(pickerColor());
        hexInput = String.format("%06X", pickerColor());
        EtudeConfig.get().save();
    }

    private int[] pickerBox(Canvas canvas) {
        int w = 230;
        int h = 196;
        return new int[]{(canvas.width() - w) / 2, (canvas.height() - h) / 2, w, h};
    }

    private void renderPicker(Canvas canvas, int mouseX, int mouseY) {
        int[] box = pickerBox(canvas);
        int x = box[0];
        int y = box[1];
        canvas.fill(0, 0, canvas.width(), canvas.height(), 0x99000000);
        canvas.fill(x, y, box[2], box[3], PANEL);
        canvas.fill(x, y, box[2], 1, BORDER);
        canvas.text(picker.label, x + 12, y + 10, TEXT, false);
        int svX = x + 12;
        int svY = y + 30;
        int svW = 150;
        int svH = 110;
        for (int i = 0; i < 30; i++) {
            for (int j = 0; j < 22; j++) {
                int rgb = java.awt.Color.HSBtoRGB(pickerHue, i / 29.0f, 1.0f - j / 21.0f) & 0xFFFFFF;
                canvas.fill(svX + i * 5, svY + j * 5, 5, 5, 0xFF000000 | rgb);
            }
        }
        int cursorX = svX + Math.round(pickerSat * (svW - 1));
        int cursorY = svY + Math.round((1.0f - pickerVal) * (svH - 1));
        canvas.fill(cursorX - 3, cursorY - 1, 7, 2, 0xFFFFFFFF);
        canvas.fill(cursorX - 1, cursorY - 3, 2, 7, 0xFFFFFFFF);
        int hueX = svX + svW + 10;
        for (int j = 0; j < 55; j++) {
            int rgb = java.awt.Color.HSBtoRGB(j / 54.0f, 1.0f, 1.0f) & 0xFFFFFF;
            canvas.fill(hueX, svY + j * 2, 14, 2, 0xFF000000 | rgb);
        }
        int hueY = svY + Math.round(pickerHue * (svH - 1));
        canvas.fill(hueX - 2, hueY - 1, 18, 2, 0xFFFFFFFF);
        int previewX = hueX + 24;
        canvas.fill(previewX, svY, 24, 24, 0xFF000000 | pickerColor());
        canvas.text("#" + hexInput + (hexFocused ? "_" : ""), x + 12, y + 152,
                hexFocused ? TEXT : MUTED, false);
        canvas.fill(x + 12, y + 148, 90, 1, hexFocused ? ACCENT : BORDER);
        String done = "Done";
        int doneX = x + box[2] - 12 - canvas.textWidth(done) - 16;
        canvas.fill(doneX, y + box[3] - 30, canvas.textWidth(done) + 16, 18, PANEL_HOVER);
        canvas.text(done, doneX + 8, y + box[3] - 25, TEXT, false);
    }

    private boolean clickPicker(Canvas canvas, double mouseX, double mouseY) {
        int[] box = pickerBox(canvas);
        int x = box[0];
        int y = box[1];
        int svX = x + 12;
        int svY = y + 30;
        if (hover((int) mouseX, (int) mouseY, svX, svY, 150, 110)) {
            pickerDrag = 1;
            dragPicker(canvas, mouseX, mouseY);
            return true;
        }
        if (hover((int) mouseX, (int) mouseY, svX + 160, svY, 14, 110)) {
            pickerDrag = 2;
            dragPicker(canvas, mouseX, mouseY);
            return true;
        }
        if (hover((int) mouseX, (int) mouseY, x + 12, y + 144, 90, 18)) {
            hexFocused = true;
            return true;
        }
        hexFocused = false;
        String done = "Done";
        int doneX = x + box[2] - 12 - canvas.textWidth(done) - 16;
        if (hover((int) mouseX, (int) mouseY, doneX, y + box[3] - 30, canvas.textWidth(done) + 16, 18)
                || !hover((int) mouseX, (int) mouseY, x, y, box[2], box[3])) {
            picker = null;
            EtudeConfig.get().save();
        }
        return true;
    }

    private void dragPicker(Canvas canvas, double mouseX, double mouseY) {
        int[] box = pickerBox(canvas);
        int svX = box[0] + 12;
        int svY = box[1] + 30;
        if (pickerDrag == 1) {
            pickerSat = clamp01((float) ((mouseX - svX) / 149.0));
            pickerVal = 1.0f - clamp01((float) ((mouseY - svY) / 109.0));
            applyPicker();
        } else if (pickerDrag == 2) {
            pickerHue = clamp01((float) ((mouseY - svY) / 109.0));
            applyPicker();
        }
    }

    private static float clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    public boolean enter() {
        if (picker != null && hexFocused) {
            applyHex();
            return true;
        }
        if (editingSlider != null || editingFloat != null) {
            commitEdit();
            return true;
        }
        return false;
    }

    private void applyHex() {
        try {
            int rgb = Integer.parseInt(hexInput.replace("#", ""), 16) & 0xFFFFFF;
            picker.set.accept(rgb);
            float[] hsv = java.awt.Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, null);
            pickerHue = hsv[0];
            pickerSat = hsv[1];
            pickerVal = hsv[2];
            hexInput = String.format("%06X", rgb);
            EtudeConfig.get().save();
        } catch (NumberFormatException ignored) {
        }
    }

    private void commitEdit() {
        if (editingFloat != null) {
            try {
                float value = Float.parseFloat(editText);
                int tenths = Math.round(value * 10);
                editingFloat.setTenths.accept(Math.max(editingFloat.minTenths,
                        Math.min(editingFloat.maxTenths, tenths)));
                EtudeConfig.get().save();
            } catch (NumberFormatException ignored) {
            }
            editingFloat = null;
            editingLabel = null;
            return;
        }
        try {
            int value = Integer.parseInt(editText);
            editingSlider.set.accept(Math.max(editingSlider.min, Math.min(editingSlider.max, value)));
            EtudeConfig.get().save();
        } catch (NumberFormatException ignored) {
        }
        editingSlider = null;
        editingLabel = null;
    }

    private static String settingLabel(Setting setting) {
        if (setting instanceof Setting.Toggle s) return s.label;
        if (setting instanceof Setting.Slider s) return s.label;
        if (setting instanceof Setting.Cycle s) return s.label;
        if (setting instanceof Setting.Color s) return s.label;
        if (setting instanceof Setting.FloatSlider s) return s.label;
        return "";
    }

    private static boolean settingChanged(Setting setting, Setting def) {
        if (settingLabel(setting).equals("Profile")) {
            return false;
        }
        if (setting instanceof Setting.Toggle s && def instanceof Setting.Toggle d) {
            return s.get.getAsBoolean() != d.get.getAsBoolean();
        }
        if (setting instanceof Setting.Slider s && def instanceof Setting.Slider d) {
            return s.get.getAsInt() != d.get.getAsInt();
        }
        if (setting instanceof Setting.Cycle s && def instanceof Setting.Cycle d) {
            return !s.get.get().equals(d.get.get());
        }
        if (setting instanceof Setting.Color s && def instanceof Setting.Color d) {
            return s.get.getAsInt() != d.get.getAsInt();
        }
        if (setting instanceof Setting.FloatSlider s && def instanceof Setting.FloatSlider d) {
            return s.getTenths.getAsInt() != d.getTenths.getAsInt();
        }
        return false;
    }

    private static void resetSetting(Setting setting, Setting def) {
        if (setting instanceof Setting.Toggle s && def instanceof Setting.Toggle d) {
            s.set.accept(d.get.getAsBoolean());
        } else if (setting instanceof Setting.Slider s && def instanceof Setting.Slider d) {
            s.set.accept(d.get.getAsInt());
        } else if (setting instanceof Setting.Cycle s && def instanceof Setting.Cycle d) {
            for (int i = 0; i < 20 && !s.get.get().equals(d.get.get()); i++) {
                s.next.run();
            }
        } else if (setting instanceof Setting.Color s && def instanceof Setting.Color d) {
            s.set.accept(d.get.getAsInt());
        } else if (setting instanceof Setting.FloatSlider s && def instanceof Setting.FloatSlider d) {
            s.setTenths.accept(d.getTenths.getAsInt());
        }
    }

    private void renderSettings(Canvas canvas, List<Setting> settings, List<Setting> defaults, int sx, int startY, int settingsW,
                                int visibleH) {
        int totalH = 0;
        for (Setting setting : settings) {
            totalH += setting instanceof Setting.Slider || setting instanceof Setting.FloatSlider ? 26 : 20;
        }
        settingsMaxScroll = Math.max(0, totalH - visibleH);
        settingsScroll = Math.min(settingsScroll, settingsMaxScroll);
        int rowY = startY - settingsScroll;
        for (int index = 0; index < settings.size(); index++) {
            Setting setting = settings.get(index);
            int rowH = setting instanceof Setting.Slider || setting instanceof Setting.FloatSlider ? 26 : 20;
            if (rowY + rowH < startY || rowY > startY + visibleH) {
                rowY += rowH;
                continue;
            }
            Setting def = index < defaults.size() ? defaults.get(index) : null;
            boolean changed = def != null && settingChanged(setting, def);
            int resetX = sx + settingsW - 16;
            canvas.fill(resetX, rowY, 12, 12, changed ? PANEL_HOVER : BG);
            canvas.text("R", resetX + 3, rowY + 2, changed ? TEXT : OFF, false);
            if (setting instanceof Setting.Toggle toggle) {
                canvas.text(toggle.label, sx + 10, rowY + 2, MUTED, false);
                int toggleX = sx + settingsW - 50;
                canvas.fill(toggleX, rowY, 22, 12, toggle.get.getAsBoolean() ? ACCENT : OFF);
                int knobX = toggle.get.getAsBoolean() ? toggleX + 12 : toggleX + 2;
                canvas.fill(knobX, rowY + 2, 8, 8, toggle.get.getAsBoolean() ? BG : TEXT);
                rowY += 20;
            } else if (setting instanceof Setting.Slider slider) {
                String valueText = slider.label.equals(editingLabel) ? editText + "_" : Integer.toString(slider.get.getAsInt());
                canvas.text(slider.label + ": " + valueText, sx + 10, rowY,
                        slider.label.equals(editingLabel) ? TEXT : MUTED, false);
                int barX = sx + 10;
                int barW = settingsW - 38;
                canvas.fill(barX, rowY + 12, barW, 3, OFF);
                float fraction = (slider.get.getAsInt() - slider.min) / (float) (slider.max - slider.min);
                canvas.fill(barX, rowY + 12, Math.round(barW * fraction), 3, ACCENT);
                canvas.fill(barX + Math.round(barW * fraction) - 2, rowY + 10, 5, 7, TEXT);
                rowY += 26;
            } else if (setting instanceof Setting.FloatSlider slider) {
                String valueText = slider.label.equals(editingLabel) ? editText + "_"
                        : String.format("%.1f", slider.getTenths.getAsInt() / 10.0);
                canvas.text(slider.label + ": " + valueText, sx + 10, rowY,
                        slider.label.equals(editingLabel) ? TEXT : MUTED, false);
                int barX = sx + 10;
                int barW = settingsW - 38;
                canvas.fill(barX, rowY + 12, barW, 3, OFF);
                float fraction = (slider.getTenths.getAsInt() - slider.minTenths)
                        / (float) (slider.maxTenths - slider.minTenths);
                canvas.fill(barX, rowY + 12, Math.round(barW * fraction), 3, ACCENT);
                canvas.fill(barX + Math.round(barW * fraction) - 2, rowY + 10, 5, 7, TEXT);
                rowY += 26;
            } else if (setting instanceof Setting.Cycle cycle) {
                canvas.text(cycle.label, sx + 10, rowY + 2, MUTED, false);
                String value = cycle.get.get();
                canvas.text(value, sx + settingsW - 28 - canvas.textWidth(value), rowY + 2, TEXT, false);
                rowY += 20;
            } else if (setting instanceof Setting.Color color) {
                canvas.text(color.label, sx + 10, rowY + 2, MUTED, false);
                String value = String.format("#%06X", color.get.getAsInt() & 0xFFFFFF);
                canvas.fill(sx + settingsW - 42, rowY + 1, 14, 10, 0xFF000000 | (color.get.getAsInt() & 0xFFFFFF));
                canvas.text(value, sx + settingsW - 46 - canvas.textWidth(value), rowY + 2, TEXT, false);
                rowY += 20;
            }
        }
    }

    public boolean click(Canvas canvas, double mouseX, double mouseY, int button) {
        if (picker != null) {
            return clickPicker(canvas, mouseX, mouseY);
        }
        if (editingSlider != null || editingFloat != null) {
            commitEdit();
        }
        EtudeConfig config = EtudeConfig.get();
        List<ModuleCard> cards = cards(config);
        Layout layout = layout(canvas);
        String cloth = "Cloth Config";
        int clothX = layout.panelX + layout.panelW - 12 - canvas.textWidth(cloth);
        if (hover((int) mouseX, (int) mouseY, clothX, layout.panelY + 10, canvas.textWidth(cloth), 14)) {
            config.guiStyle = EtudeConfig.GuiStyle.CLOTH;
            config.save();
            openCloth.run();
            return true;
        }
        String[] tabs = {"Modules", "General", "Profiles"};
        int tabX = layout.panelX + 12;
        for (int i = 0; i < tabs.length; i++) {
            int tabW = canvas.textWidth(tabs[i]) + 20;
            if (hover((int) mouseX, (int) mouseY, tabX, layout.panelY + 34, tabW, 18)) {
                tab = i;
                return true;
            }
            tabX += tabW + 8;
        }
        if (tab == 2) {
            int sx = layout.gridX;
            int sw = layout.panelW - 24;
            int rowY = layout.gridY + 28;
            for (String name : EtudeConfig.profileNames()) {
                if (hover((int) mouseX, (int) mouseY, sx + 6, rowY - 3, sw - 12, 18)) {
                    if (!name.equals(EtudeConfig.activeProfile())
                            && hover((int) mouseX, (int) mouseY, sx + sw - 60, rowY - 3, 54, 18)) {
                        EtudeConfig.deleteProfile(name);
                    } else {
                        EtudeConfig.switchProfile(name);
                    }
                    return true;
                }
                rowY += 22;
            }
            if (hover((int) mouseX, (int) mouseY, sx + 6, rowY, 120, 16)) {
                int n = 2;
                while (EtudeConfig.profileNames().contains("Profile " + n)) {
                    n++;
                }
                EtudeConfig.createProfile("Profile " + n);
                return true;
            }
            return false;
        }
        if (tab == 1) {
            return clickSettings(config, generalSettings(config), generalSettings(new EtudeConfig()), layout.gridX,
                    layout.gridY + 28, layout.panelW - 24, mouseX, mouseY);
        }
        int filterX = layout.panelX + 12;
        for (int i = 0; i < FILTERS.length; i++) {
            int w = canvas.textWidth(FILTERS[i]) + 10;
            if (hover((int) mouseX, (int) mouseY, filterX, layout.panelY + 56, w, 16)) {
                filter = i;
                scroll = 0;
                return true;
            }
            filterX += w + 4;
        }
        int searchW = 104;
        int searchX = layout.panelX + layout.panelW - 12 - searchW;
        if (hover((int) mouseX, (int) mouseY, searchX, layout.panelY + 34, searchW, 18)) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;
        List<ModuleCard> visible = visibleCards(config);
        int rows = Math.max(1, (layout.panelH - 96) / (layout.cardH + 8));
        for (int i = 0; i < visible.size(); i++) {
            int row = i / 2 - scroll;
            if (row < 0 || row >= rows) {
                continue;
            }
            int x = layout.gridX + (i % 2) * (layout.cardW + 8);
            int y = layout.gridY + row * (layout.cardH + 8);
            if (hover((int) mouseX, (int) mouseY, x, y, layout.cardW, layout.cardH)) {
                ModuleCard card = visible.get(i);
                if (hover((int) mouseX, (int) mouseY, x + layout.cardW - 46, y + 4, 14, 14)) {
                    if (!config.favorites.remove(card.name)) {
                        config.favorites.add(card.name);
                    }
                    config.save();
                    return true;
                }
                selectedName = card.name;
                settingsScroll = 0;
                config.lastModule = card.name;
                if (button == 1) {
                    card.setEnabled.accept(!card.enabled.getAsBoolean());
                }
                config.save();
                return true;
            }
        }
        ModuleCard current = cards.stream().filter(c -> c.name.equals(selectedName))
                .findFirst().orElse(cards.get(0));
        return clickSettings(config, current.settings,
                cards(new EtudeConfig()).stream().filter(c -> c.name.equals(current.name))
                        .findFirst().map(c -> c.settings).orElse(List.of()),
                layout.settingsX, layout.gridY + 28, layout.settingsW, mouseX, mouseY);
    }

    private boolean clickSettings(EtudeConfig config, List<Setting> settings, List<Setting> defaults, int sx, int startY,
                                  int settingsW, double mouseX, double mouseY) {
        int rowY = startY - settingsScroll;
        for (int index = 0; index < settings.size(); index++) {
            Setting setting = settings.get(index);
            int rowH = setting instanceof Setting.Slider || setting instanceof Setting.FloatSlider ? 26 : 20;
            Setting def = index < defaults.size() ? defaults.get(index) : null;
            if (def != null && settingChanged(setting, def)
                    && hover((int) mouseX, (int) mouseY, sx + settingsW - 16, rowY, 12, 12)) {
                resetSetting(setting, def);
                config.save();
                return true;
            }
            if (setting instanceof Setting.Toggle toggle) {
                if (hover((int) mouseX, (int) mouseY, sx, rowY - 2, settingsW, 16)) {
                    toggle.set.accept(!toggle.get.getAsBoolean());
                    config.save();
                    return true;
                }
                rowY += 20;
            } else if (setting instanceof Setting.Slider slider) {
                if (hover((int) mouseX, (int) mouseY, sx, rowY - 2, settingsW, 12)) {
                    editingSlider = slider;
                    editingLabel = slider.label;
                    editText = Integer.toString(slider.get.getAsInt());
                    return true;
                }
                int barX = sx + 10;
                int barW = settingsW - 38;
                if (hover((int) mouseX, (int) mouseY, barX, rowY + 6, barW, 14)) {
                    dragging = slider;
                    dragX = barX;
                    dragWidth = barW;
                    dragTo(mouseX);
                    return true;
                }
                rowY += 26;
            } else if (setting instanceof Setting.FloatSlider slider) {
                if (hover((int) mouseX, (int) mouseY, sx, rowY - 2, settingsW, 12)) {
                    editingFloat = slider;
                    editingLabel = slider.label;
                    editText = String.format("%.1f", slider.getTenths.getAsInt() / 10.0);
                    return true;
                }
                int barX = sx + 10;
                int barW = settingsW - 38;
                if (hover((int) mouseX, (int) mouseY, barX, rowY + 6, barW, 14)) {
                    float fraction = Math.max(0.0f, Math.min(1.0f, (float) (mouseX - barX) / barW));
                    slider.setTenths.accept(slider.minTenths
                            + Math.round(fraction * (slider.maxTenths - slider.minTenths)));
                    config.save();
                    return true;
                }
                rowY += 26;
            } else if (setting instanceof Setting.Cycle cycle) {
                if (hover((int) mouseX, (int) mouseY, sx, rowY - 2, settingsW, 16)) {
                    cycle.next.run();
                    config.save();
                    return true;
                }
                rowY += 20;
            } else if (setting instanceof Setting.Color color) {
                if (hover((int) mouseX, (int) mouseY, sx, rowY - 2, settingsW, 16)) {
                    openPicker(color);
                    return true;
                }
                rowY += 20;
            }
        }
        return false;
    }

    public boolean drag(Canvas canvas, double mouseX, double mouseY) {
        if (picker != null && pickerDrag != 0) {
            dragPicker(canvas, mouseX, mouseY);
            return true;
        }
        if (dragging == null) {
            return false;
        }
        dragTo(mouseX);
        return true;
    }

    public void release() {
        pickerDrag = 0;
        if (dragging != null) {
            dragging = null;
            EtudeConfig.get().save();
        }
    }

    private void dragTo(double mouseX) {
        float fraction = (float) ((mouseX - dragX) / dragWidth);
        fraction = Math.max(0.0f, Math.min(1.0f, fraction));
        dragging.set.accept(dragging.min + Math.round(fraction * (dragging.max - dragging.min)));
    }

    private static boolean hover(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
