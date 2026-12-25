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
    }

    private String selectedName = EtudeConfig.get().lastModule;
    private int tab;
    private int filter;
    private int scroll;
    private String search = "";
    private boolean searchFocused;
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
        cards.add(new ModuleCard("Scroll Lock", "Gameplay", () -> config.scrollLock, v -> config.scrollLock = v, List.of()));
        cards.add(new ModuleCard("Block Outline", "Visual", () -> config.blockOutline, v -> config.blockOutline = v, List.of(
                new Setting.Cycle("Mode", () -> config.outlineMode.name(), () -> {
                    EtudeConfig.OutlineMode[] values = EtudeConfig.OutlineMode.values();
                    config.outlineMode = values[(config.outlineMode.ordinal() + 1) % values.length];
                }),
                colorCycle("Outline Color", () -> config.outlineColor, v -> config.outlineColor = v),
                new Setting.Slider("Outline Opacity %", 0, 100,
                        () -> config.outlineOpacity, v -> config.outlineOpacity = v),
                colorCycle("Overlay Color", () -> config.overlayColor, v -> config.overlayColor = v),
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
                }))));
        cards.add(new ModuleCard("Fog", "Visual", () -> config.fog, v -> config.fog = v, List.of(
                new Setting.Toggle("No Fog", () -> config.noFog, v -> config.noFog = v),
                new Setting.Toggle("No Lava/Water Fog", () -> config.noFluidFog, v -> config.noFluidFog = v))));
        cards.add(new ModuleCard("No Overlay", "Visual", () -> config.noOverlay, v -> config.noOverlay = v, List.of(
                new Setting.Toggle("No Pumpkin", () -> config.noPumpkin, v -> config.noPumpkin = v),
                new Setting.Toggle("No Portal Overlay", () -> config.noPortal, v -> config.noPortal = v),
                new Setting.Toggle("No Vignette", () -> config.noVignette, v -> config.noVignette = v))));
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
                        new Setting.Toggle("No Fire", () -> config.noFire, v -> config.noFire = v))));
        cards.add(new ModuleCard("Discord RPC", "Other", () -> config.discordRpc, v -> config.discordRpc = v, List.of(
                new Setting.Toggle("Show Server", () -> config.showServer, v -> config.showServer = v),
                new Setting.Toggle("Show Username", () -> config.showUsername, v -> config.showUsername = v),
                new Setting.Toggle("Show Version", () -> config.showVersion, v -> config.showVersion = v),
                new Setting.Toggle("Show Loader", () -> config.showLoader, v -> config.showLoader = v))));
        cards.add(new ModuleCard("Crosshair", "Visual", () -> config.crosshair, v -> config.crosshair = v, List.of(
                new Setting.Slider("Size", 1, 15, () -> config.crosshairSize, v -> config.crosshairSize = v),
                new Setting.Slider("Gap", 0, 10, () -> config.crosshairGap, v -> config.crosshairGap = v),
                new Setting.Slider("Thickness", 1, 5, () -> config.crosshairThickness,
                        v -> config.crosshairThickness = v),
                new Setting.Toggle("Focus Color", () -> config.crosshairFocusColor,
                        v -> config.crosshairFocusColor = v),
                new Setting.Cycle("Mode", () -> config.crosshairMode.name(), () -> {
                    EtudeConfig.CrosshairMode[] values = EtudeConfig.CrosshairMode.values();
                    config.crosshairMode = values[(config.crosshairMode.ordinal() + 1) % values.length];
                }),
                colorCycle("Color", () -> config.crosshairColor, v -> config.crosshairColor = v),
                colorCycle("Enemy Color", () -> config.crosshairEnemyColor, v -> config.crosshairEnemyColor = v),
                colorCycle("Neutral Color", () -> config.crosshairNeutralColor,
                        v -> config.crosshairNeutralColor = v))));
        cards.add(new ModuleCard("Logo", "Visual", () -> config.logoStyle != EtudeConfig.LogoStyle.DISABLED,
                v -> config.logoStyle = v ? EtudeConfig.LogoStyle.DEFAULT : EtudeConfig.LogoStyle.DISABLED,
                List.of(new Setting.Cycle("Style", () -> config.logoStyle.name(), () -> {
                    EtudeConfig.LogoStyle[] values = EtudeConfig.LogoStyle.values();
                    config.logoStyle = values[(config.logoStyle.ordinal() + 1) % values.length];
                }))));
        return cards;
    }

    private static final int[] COLOR_PRESETS = {
            0xFFFFFF, 0xFF4040, 0xFFD040, 0x40FF60, 0x40C8FF, 0xFF40D0, 0x000000};

    private Setting.Cycle colorCycle(String label, IntSupplier get, java.util.function.IntConsumer set) {
        return new Setting.Cycle(label, () -> String.format("#%06X", get.getAsInt() & 0xFFFFFF), () -> {
            int current = get.getAsInt() & 0xFFFFFF;
            int index = 0;
            for (int i = 0; i < COLOR_PRESETS.length; i++) {
                if (COLOR_PRESETS[i] == current) {
                    index = i;
                    break;
                }
            }
            set.accept(COLOR_PRESETS[(index + 1) % COLOR_PRESETS.length]);
        });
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
                colorCycle("Text Color", () -> config.textColor, v -> config.textColor = v),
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

    public void scroll(double amount) {
        scroll = Math.max(0, scroll + (amount < 0 ? 1 : -1));
    }

    public boolean type(char c) {
        if (!searchFocused || c < 32) {
            return false;
        }
        search += c;
        scroll = 0;
        return true;
    }

    public boolean backspace() {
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
            renderSettings(canvas, generalSettings(config), sx, layout.gridY + 28, sw);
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
        renderSettings(canvas, current.settings, sx, sy + 28, layout.settingsW);
        String hint = "Right-click: toggle  *: favorite  Scroll: list";
        canvas.text(hint, layout.panelX + 12, layout.panelY + layout.panelH - 16, MUTED, false);
    }

    private void renderSettings(Canvas canvas, List<Setting> settings, int sx, int startY, int settingsW) {
        int rowY = startY;
        for (Setting setting : settings) {
            if (setting instanceof Setting.Toggle toggle) {
                canvas.text(toggle.label, sx + 10, rowY + 2, MUTED, false);
                int toggleX = sx + settingsW - 32;
                canvas.fill(toggleX, rowY, 22, 12, toggle.get.getAsBoolean() ? ACCENT : OFF);
                int knobX = toggle.get.getAsBoolean() ? toggleX + 12 : toggleX + 2;
                canvas.fill(knobX, rowY + 2, 8, 8, toggle.get.getAsBoolean() ? BG : TEXT);
                rowY += 20;
            } else if (setting instanceof Setting.Slider slider) {
                canvas.text(slider.label + ": " + slider.get.getAsInt(), sx + 10, rowY, MUTED, false);
                int barX = sx + 10;
                int barW = settingsW - 20;
                canvas.fill(barX, rowY + 12, barW, 3, OFF);
                float fraction = (slider.get.getAsInt() - slider.min) / (float) (slider.max - slider.min);
                canvas.fill(barX, rowY + 12, Math.round(barW * fraction), 3, ACCENT);
                canvas.fill(barX + Math.round(barW * fraction) - 2, rowY + 10, 5, 7, TEXT);
                rowY += 26;
            } else if (setting instanceof Setting.Cycle cycle) {
                canvas.text(cycle.label, sx + 10, rowY + 2, MUTED, false);
                String value = cycle.get.get();
                canvas.text(value, sx + settingsW - 10 - canvas.textWidth(value), rowY + 2, TEXT, false);
                rowY += 20;
            }
        }
    }

    public boolean click(Canvas canvas, double mouseX, double mouseY, int button) {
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
            return clickSettings(config, generalSettings(config), layout.gridX,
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
        return clickSettings(config, current.settings, layout.settingsX,
                layout.gridY + 28, layout.settingsW, mouseX, mouseY);
    }

    private boolean clickSettings(EtudeConfig config, List<Setting> settings, int sx, int startY,
                                  int settingsW, double mouseX, double mouseY) {
        int rowY = startY;
        for (Setting setting : settings) {
            if (setting instanceof Setting.Toggle toggle) {
                if (hover((int) mouseX, (int) mouseY, sx, rowY - 2, settingsW, 16)) {
                    toggle.set.accept(!toggle.get.getAsBoolean());
                    config.save();
                    return true;
                }
                rowY += 20;
            } else if (setting instanceof Setting.Slider slider) {
                int barX = sx + 10;
                int barW = settingsW - 20;
                if (hover((int) mouseX, (int) mouseY, barX, rowY + 6, barW, 14)) {
                    dragging = slider;
                    dragX = barX;
                    dragWidth = barW;
                    dragTo(mouseX);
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
            }
        }
        return false;
    }

    public boolean drag(double mouseX) {
        if (dragging == null) {
            return false;
        }
        dragTo(mouseX);
        return true;
    }

    public void release() {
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
