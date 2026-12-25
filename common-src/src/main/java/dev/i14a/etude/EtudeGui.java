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

    private record ModuleCard(String name, BooleanSupplier enabled, Consumer<Boolean> setEnabled,
                              List<Setting> settings) {
    }

    private sealed interface Setting {
        record Toggle(String label, BooleanSupplier get, Consumer<Boolean> set) implements Setting {
        }

        record Slider(String label, int min, int max, IntSupplier get, java.util.function.IntConsumer set)
                implements Setting {
        }

        record Cycle(String label, java.util.function.Supplier<String> get, Runnable next) implements Setting {
        }
    }

    private int selected;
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
        cards.add(moduleCard("Keystrokes", config.keystrokes, List.of(
                new Setting.Toggle("CPS", () -> config.showCps, v -> config.showCps = v),
                new Setting.Toggle("Mouse Buttons", () -> config.showMouseButtons, v -> config.showMouseButtons = v),
                new Setting.Toggle("Jump", () -> config.showJump, v -> config.showJump = v))));
        cards.add(moduleCard("FPS", config.fps, List.of()));
        cards.add(moduleCard("Ping", config.ping, List.of()));
        cards.add(moduleCard("Coordinates", config.coords, List.of()));
        cards.add(moduleCard("Armor", config.armor, List.of()));
        cards.add(moduleCard("Effects", config.effects, List.of()));
        cards.add(new ModuleCard("Fullbright", () -> config.fullbright, v -> config.fullbright = v, List.of(
                new Setting.Cycle("Mode", () -> config.fullbrightMode.name(), () -> {
                    EtudeConfig.FullbrightMode[] values = EtudeConfig.FullbrightMode.values();
                    config.fullbrightMode = values[(config.fullbrightMode.ordinal() + 1) % values.length];
                }))));
        cards.add(new ModuleCard("Scroll Lock", () -> config.scrollLock, v -> config.scrollLock = v, List.of()));
        cards.add(new ModuleCard("Crosshair", () -> config.crosshair, v -> config.crosshair = v, List.of(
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
        cards.add(new ModuleCard("Logo", () -> config.logoStyle != EtudeConfig.LogoStyle.DISABLED,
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

    private ModuleCard moduleCard(String name, EtudeConfig.Module module, List<Setting> extra) {
        List<Setting> settings = new ArrayList<>();
        settings.add(new Setting.Cycle("Anchor", () -> module.anchor.name(), () -> {
            Anchor[] values = Anchor.values();
            module.anchor = values[(module.anchor.ordinal() + 1) % values.length];
        }));
        settings.add(new Setting.Slider("Offset X", -500, 500, () -> module.offsetX, v -> module.offsetX = v));
        settings.add(new Setting.Slider("Offset Y", -500, 500, () -> module.offsetY, v -> module.offsetY = v));
        settings.add(new Setting.Slider("Scale %", 50, 200, () -> module.scale, v -> module.scale = v));
        settings.addAll(extra);
        return new ModuleCard(name, () -> module.enabled, v -> module.enabled = v, settings);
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
        int gridW = panelW - settingsW - 24;
        int cardW = (gridW - 8) / 2;
        return new Layout(panelX, panelY, panelW, panelH, panelX + 12, panelY + 40,
                cardW, 34, panelX + panelW - settingsW - 12, settingsW);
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

        for (int i = 0; i < cards.size(); i++) {
            ModuleCard card = cards.get(i);
            int x = layout.gridX + (i % 2) * (layout.cardW + 8);
            int y = layout.gridY + (i / 2) * (layout.cardH + 8);
            boolean hovered = hover(mouseX, mouseY, x, y, layout.cardW, layout.cardH);
            canvas.fill(x, y, layout.cardW, layout.cardH, hovered || i == selected ? PANEL_HOVER : BG);
            canvas.fill(x, y, layout.cardW, 1, i == selected ? ACCENT : BORDER);
            canvas.text(card.name, x + 8, y + 8, TEXT, false);
            canvas.text(card.enabled.getAsBoolean() ? "ON" : "OFF", x + 8, y + 20,
                    card.enabled.getAsBoolean() ? TEXT : MUTED, false);
            int toggleX = x + layout.cardW - 30;
            canvas.fill(toggleX, y + 10, 22, 12, card.enabled.getAsBoolean() ? ACCENT : OFF);
            int knobX = card.enabled.getAsBoolean() ? toggleX + 12 : toggleX + 2;
            canvas.fill(knobX, y + 12, 8, 8, card.enabled.getAsBoolean() ? BG : TEXT);
        }

        ModuleCard current = cards.get(Math.min(selected, cards.size() - 1));
        int sx = layout.settingsX;
        int sy = layout.gridY;
        canvas.fill(sx, sy, layout.settingsW, layout.panelH - 52, BG);
        canvas.text(current.name, sx + 10, sy + 8, TEXT, false);
        int rowY = sy + 28;
        for (Setting setting : current.settings) {
            if (setting instanceof Setting.Toggle toggle) {
                canvas.text(toggle.label, sx + 10, rowY + 2, MUTED, false);
                int toggleX = sx + layout.settingsW - 32;
                canvas.fill(toggleX, rowY, 22, 12, toggle.get.getAsBoolean() ? ACCENT : OFF);
                int knobX = toggle.get.getAsBoolean() ? toggleX + 12 : toggleX + 2;
                canvas.fill(knobX, rowY + 2, 8, 8, toggle.get.getAsBoolean() ? BG : TEXT);
                rowY += 20;
            } else if (setting instanceof Setting.Slider slider) {
                canvas.text(slider.label + ": " + slider.get.getAsInt(), sx + 10, rowY, MUTED, false);
                int barX = sx + 10;
                int barW = layout.settingsW - 20;
                canvas.fill(barX, rowY + 12, barW, 3, OFF);
                float fraction = (slider.get.getAsInt() - slider.min) / (float) (slider.max - slider.min);
                canvas.fill(barX, rowY + 12, Math.round(barW * fraction), 3, ACCENT);
                canvas.fill(barX + Math.round(barW * fraction) - 2, rowY + 10, 5, 7, TEXT);
                rowY += 26;
            } else if (setting instanceof Setting.Cycle cycle) {
                canvas.text(cycle.label, sx + 10, rowY + 2, MUTED, false);
                String value = cycle.get.get();
                canvas.text(value, sx + layout.settingsW - 10 - canvas.textWidth(value), rowY + 2, TEXT, false);
                rowY += 20;
            }
        }
        String hint = "Right-click a card to toggle";
        canvas.text(hint, layout.panelX + 12, layout.panelY + layout.panelH - 16, MUTED, false);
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
        for (int i = 0; i < cards.size(); i++) {
            int x = layout.gridX + (i % 2) * (layout.cardW + 8);
            int y = layout.gridY + (i / 2) * (layout.cardH + 8);
            if (hover((int) mouseX, (int) mouseY, x, y, layout.cardW, layout.cardH)) {
                selected = i;
                if (button == 1) {
                    ModuleCard card = cards.get(i);
                    card.setEnabled.accept(!card.enabled.getAsBoolean());
                    config.save();
                }
                return true;
            }
        }
        ModuleCard current = cards.get(Math.min(selected, cards.size() - 1));
        int sx = layout.settingsX;
        int rowY = layout.gridY + 28;
        for (Setting setting : current.settings) {
            if (setting instanceof Setting.Toggle toggle) {
                if (hover((int) mouseX, (int) mouseY, sx, rowY - 2, layout.settingsW, 16)) {
                    toggle.set.accept(!toggle.get.getAsBoolean());
                    config.save();
                    return true;
                }
                rowY += 20;
            } else if (setting instanceof Setting.Slider slider) {
                int barX = sx + 10;
                int barW = layout.settingsW - 20;
                if (hover((int) mouseX, (int) mouseY, barX, rowY + 6, barW, 14)) {
                    dragging = slider;
                    dragX = barX;
                    dragWidth = barW;
                    dragTo(mouseX);
                    return true;
                }
                rowY += 26;
            } else if (setting instanceof Setting.Cycle cycle) {
                if (hover((int) mouseX, (int) mouseY, sx, rowY - 2, layout.settingsW, 16)) {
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
