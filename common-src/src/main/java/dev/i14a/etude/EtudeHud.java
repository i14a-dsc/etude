package dev.i14a.etude;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

public final class EtudeHud {
    private static final long SESSION_START = System.currentTimeMillis();
    private static final int KEY = 22;
    private static final int GAP = 2;
    private static final int SPACE_HEIGHT = 12;
    private static final int MARGIN = 2;
    private static final int HELD_BACKGROUND = 0xB4FFFFFF;
    private static final int HELD_TEXT = 0xFF000000;
    private static final int LINE_HEIGHT = 10;
    private static final int PAD = 3;

    private final Deque<Long> attackClicks = new ArrayDeque<>();
    private final Deque<Long> useClicks = new ArrayDeque<>();
    private boolean attackWasDown;
    private boolean useWasDown;

    private record Box(KeyMapping mapping, String label, int x, int y, int w, int h, Deque<Long> clicks) {
    }


    public static void drawCrosshair(Canvas canvas) {
        EtudeConfig config = EtudeConfig.get();
        int camera = VersionShim.cameraType();
        if ((camera == 1 && !config.crosshairThirdPersonBack)
                || (camera == 2 && !config.crosshairThirdPersonFront)) {
            return;
        }
        int centerX = canvas.width() / 2;
        int centerY = canvas.height() / 2;
        float size = config.crosshairSize;
        float gap = config.crosshairGap;
        float thickness = Math.max(0.1f, config.crosshairThickness);
        float offset = thickness / 2;
        int color = 0xFF000000 | (config.crosshairColor & 0xFFFFFF);
        if (config.crosshairFocusColor) {
            int focus = VersionShim.focusedEntityKind(config.crosshairMode);
            if (focus == 2) {
                color = 0xFF000000 | (config.crosshairEnemyColor & 0xFFFFFF);
            } else if (focus == 3) {
                color = 0xFF000000 | (config.crosshairAllyColor & 0xFFFFFF);
            } else if (focus == 4) {
                color = 0xFF000000 | (config.crosshairPlayerColor & 0xFFFFFF);
            } else if (focus == 1) {
                color = 0xFF000000 | (config.crosshairNeutralColor & 0xFFFFFF);
            }
        }
        int outline = 0xFF000000;
        float ow = Math.max(0, config.crosshairOutline);
        if (ow > 0) {
            canvas.fillF(centerX - gap - size - ow, centerY - offset - ow, size + ow * 2, thickness + ow * 2, outline);
            canvas.fillF(centerX + gap - ow, centerY - offset - ow, size + ow * 2, thickness + ow * 2, outline);
            canvas.fillF(centerX - offset - ow, centerY - gap - size - ow, thickness + ow * 2, size + ow * 2, outline);
            canvas.fillF(centerX - offset - ow, centerY + gap - ow, thickness + ow * 2, size + ow * 2, outline);
        }
        if (config.crosshairCenterDot) {
            float dot = Math.max(0.1f, config.crosshairCenterDotSize);
            if (ow > 0) {
                canvas.fillF(centerX - dot / 2 - ow, centerY - dot / 2 - ow, dot + ow * 2, dot + ow * 2, outline);
            }
            canvas.fillF(centerX - dot / 2, centerY - dot / 2, dot, dot, color);
        }
        canvas.fillF(centerX - gap - size, centerY - offset, size, thickness, color);
        canvas.fillF(centerX + gap, centerY - offset, size, thickness, color);
        canvas.fillF(centerX - offset, centerY - gap - size, thickness, size, color);
        canvas.fillF(centerX - offset, centerY + gap, thickness, size, color);
        float strength = VersionShim.attackStrength();
        if (strength < 1.0f) {
            int barWidth = 16;
            int barX = centerX - barWidth / 2;
            int barY = Math.round(centerY + gap + size + 4);
            canvas.fill(barX - 1, barY - 1, barWidth + 2, 4, outline);
            canvas.fill(barX, barY, barWidth, 2, 0xFF55555F);
            canvas.fill(barX, barY, Math.round(barWidth * strength), 2, color);
        }
    }

    private long toastShownAt;
    private boolean toastDismissed;
    private boolean toastMouseWasDown;

    public void renderScreenOverlay(Canvas canvas) {
        EtudeConfig config = EtudeConfig.get();
        if (config.enabled) {
            renderLogo(canvas, config);
        }
        renderUpdateToast(canvas);
    }

    private void renderUpdateToast(Canvas canvas) {
        UpdateChecker.Update update = UpdateChecker.available();
        if (update == null || toastDismissed
                || update.version().equals(EtudeConfig.get().ignoredVersion)) {
            return;
        }
        long now = System.currentTimeMillis();
        if (toastShownAt == 0) {
            toastShownAt = now;
        }
        float progress = Math.min(1.0f, (now - toastShownAt) / 450.0f);
        float eased = 1.0f - (float) Math.pow(1.0f - progress, 3);
        int alpha = Math.round(255 * Math.min(1.0f, progress * 1.6f));
        int w = 344;
        int h = 84;
        int x = (canvas.width() - w) / 2;
        int y = Math.round(-h - 6 + (h + 16) * eased);
        int mouseX = VersionShim.mouseX();
        int mouseY = VersionShim.mouseY();
        boolean down = VersionShim.leftMouseDown();
        boolean clicked = down && !toastMouseWasDown;
        toastMouseWasDown = down;

        canvas.toastBg(x, y, w, h);
        // app icon circle
        int iconX = x + 14;
        int iconY = y + 14;
        canvas.icon(iconX, iconY, 28);
        int textX = x + 54;
        canvas.text("Etude \u2022 " + relativeDate(update.date()), textX, y + 12, withAlpha(0xCFC4BE, alpha), false);
        canvas.text("Etude is outdated!", textX, y + 25, withAlpha(0xFFFFFF, alpha), false);
        canvas.text("v" + update.version() + " is available (current v" + EtudeMod.VERSION + ")",
                textX, y + 37, withAlpha(0xE8DED9, alpha), false);

        int closeX = x + w - 26;
        int closeY = y + 10;
        boolean closeHover = hover(mouseX, mouseY, closeX, closeY, 16, 16);
        roundedRect(canvas, closeX, closeY, 16, 16, 8,
                withAlpha(closeHover ? 0x5A4A44 : 0x3D322E, alpha));
        canvas.text("x", closeX + (16 - canvas.textWidth("x")) / 2, closeY + 4,
                withAlpha(0xE8DED9, alpha), false);

        int actionY = y + h - 24;
        int updateX = textX;
        int updateW = canvas.textWidth("UPDATE") + 16;
        int ignoreX = updateX + updateW + 6;
        int ignoreW = canvas.textWidth("IGNORE") + 16;
        boolean updateHover = hover(mouseX, mouseY, updateX, actionY, updateW, 18);
        boolean ignoreHover = hover(mouseX, mouseY, ignoreX, actionY, ignoreW, 18);
        if (updateHover) {
            roundedRect(canvas, updateX, actionY, updateW, 18, 9, withAlpha(0x453630, alpha));
        }
        if (ignoreHover) {
            roundedRect(canvas, ignoreX, actionY, ignoreW, 18, 9, withAlpha(0x453630, alpha));
        }
        canvas.text("UPDATE", updateX + 8, actionY + 5, withAlpha(0xFFB59D, alpha), false);
        canvas.text("IGNORE", ignoreX + 8, actionY + 5, withAlpha(0xFFB59D, alpha), false);

        if (clicked && progress >= 1.0f) {
            if (closeHover) {
                toastDismissed = true;
            } else if (updateHover) {
                VersionShim.openUrl(update.url());
                toastDismissed = true;
            } else if (ignoreHover) {
                EtudeConfig config = EtudeConfig.get();
                config.ignoredVersion = update.version();
                config.save();
                toastDismissed = true;
            }
        }
    }

    private static String relativeDate(long epochSeconds) {
        if (epochSeconds <= 0) {
            return "now";
        }
        long diff = Math.max(0, System.currentTimeMillis() / 1000 - epochSeconds);
        if (diff < 60) {
            return diff + (diff == 1 ? " second ago" : " seconds ago");
        }
        if (diff < 3600) {
            long minutes = Math.max(1, diff / 60);
            return minutes + (minutes == 1 ? " minute ago" : " minutes ago");
        }
        if (diff < 86400) {
            long hours = diff / 3600;
            return hours + (hours == 1 ? " hour ago" : " hours ago");
        }
        if (diff < 3 * 86400) {
            long days = diff / 86400;
            return days + (days == 1 ? " day ago" : " days ago");
        }
        return java.time.Instant.ofEpochSecond(epochSeconds)
                .atZone(java.time.ZoneId.systemDefault())
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy/MM/dd"));
    }

    private static int withAlpha(int rgb, int alpha) {
        return (alpha << 24) | (rgb & 0xFFFFFF);
    }

    private static void roundedRect(Canvas canvas, int x, int y, int w, int h, int radius, int argb) {
        int r = Math.min(radius, Math.min(w, h) / 2);
        canvas.fill(x + r, y, w - 2 * r, h, argb);
        canvas.fill(x, y + r, w, h - 2 * r, argb);
        for (int i = 0; i < r; i++) {
            int inset = r - (int) Math.round(Math.sqrt((double) r * r - (double) (r - i - 1) * (r - i - 1)));
            canvas.fill(x + inset, y + i, w - 2 * inset, 1, argb);
            canvas.fill(x + inset, y + h - 1 - i, w - 2 * inset, 1, argb);
        }
    }

    private static boolean hover(int mouseX, int mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    private void renderLogo(Canvas canvas, EtudeConfig config) {
        switch (config.logoStyle) {
            case DEFAULT -> {
                int x = canvas.width() - 8 - 82;
                canvas.logo(x, 8, 82, 20);
                String version = "v" + EtudeMod.VERSION + (UpdateChecker.available() != null ? " [!]" : "");
                canvas.text(version, x + (82 - canvas.textWidth(version)) / 2, 30, 0xFF9A9AA5, true);
            }
            case MINIMUM -> {
                String text = "Etude v" + EtudeMod.VERSION + (UpdateChecker.available() != null ? " [!]" : "");
                canvas.text(text, canvas.width() - 4 - canvas.textWidth(text), 4, 0x88F2F2F5, true);
            }
            case DISABLED -> {
            }
        }
    }

    public void render(Canvas canvas) {
        EtudeConfig config = EtudeConfig.get();
        Minecraft minecraft = Minecraft.getInstance();
        if (!config.enabled || minecraft.level == null || minecraft.player == null || VersionShim.hideGui()) {
            return;
        }
        if (config.keystrokes.enabled) {
            renderKeystrokes(canvas, config, minecraft);
        }
        if (config.fps.enabled) {
            renderLines(canvas, config, config.fps, List.of(VersionShim.fps() + " FPS"));
        }
        if (config.ping.enabled) {
            int ping = VersionShim.ping();
            renderLines(canvas, config, config.ping, List.of(ping < 0 ? "- ms" : ping + " ms"));
        }
        if (config.serverStats.enabled) {
            double tps = ServerStats.tps();
            String line = tps == -2 ? "TPS: Paused  MSPT: -"
                    : tps < 0 ? "TPS: -  MSPT: -"
                    : String.format("TPS: %.1f  MSPT: %.1f", tps, ServerStats.mspt());
            renderLines(canvas, config, config.serverStats, List.of(line));
        }
        if (config.coords.enabled) {
            renderLines(canvas, config, config.coords, List.of(VersionShim.coordsLine()));
        }
        if (config.reachCombo.enabled) {
            renderLines(canvas, config, config.reachCombo, List.of(CombatStats.line()));
        }
        if (config.itemCounter.enabled) {
            renderItemCounter(canvas, config);
        }
        if (EscHold.progress > 0) {
            int w = 120;
            int x = (canvas.width() - w) / 2;
            int y = canvas.height() / 2 + 24;
            canvas.fill(x, y, w, 6, 0xAA000000);
            canvas.fill(x + 1, y + 1, Math.round((w - 2) * EscHold.progress), 4, 0xFFFFFFFF);
            String label = "Hold ESC";
            canvas.text(label, (canvas.width() - canvas.textWidth(label)) / 2, y - 12, 0xFFFFFFFF, true);
        }
        if (config.playTime.enabled) {
            long seconds = (System.currentTimeMillis() - SESSION_START) / 1000;
            String line = String.format("Play Time: %d:%02d:%02d",
                    seconds / 3600, seconds / 60 % 60, seconds % 60);
            renderLines(canvas, config, config.playTime, List.of(line));
        }
        if (config.elytraHud && minecraft.player.isFallFlying()) {
            renderElytra(canvas, minecraft);
        }
        if (config.armor.enabled) {
            renderArmor(canvas, config, minecraft);
        }
        if (config.effects.enabled) {
            renderEffects(canvas, config, minecraft);
        }
    }


    private final net.minecraft.world.item.ItemStack[] armorSource = new net.minecraft.world.item.ItemStack[4];
    private final net.minecraft.world.item.ItemStack[] armorStripped = new net.minecraft.world.item.ItemStack[4];

    private void renderArmor(Canvas canvas, EtudeConfig config, Minecraft minecraft) {
        var player = minecraft.player;
        net.minecraft.world.entity.EquipmentSlot[] slots = {
                net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
        java.util.List<net.minecraft.world.item.ItemStack> icons = new java.util.ArrayList<>();
        java.util.List<String> texts = new java.util.ArrayList<>();
        java.util.List<Integer> colors = new java.util.ArrayList<>();
        for (int i = 0; i < slots.length; i++) {
            var stack = player.getItemBySlot(slots[i]);
            if (stack.isEmpty()) {
                armorSource[i] = null;
                armorStripped[i] = null;
                continue;
            }
            if (armorSource[i] == null
                    || !net.minecraft.world.item.ItemStack.isSameItemSameComponents(stack, armorSource[i])) {
                armorSource[i] = stack.copy();
                armorStripped[i] = strippedCopy(stack);
            }
            icons.add(armorStripped[i]);
            int max = stack.getMaxDamage();
            if (max > 0) {
                int left = max - stack.getDamageValue();
                texts.add(Integer.toString(left));
                colors.add(durabilityColor(left, max));
            } else {
                texts.add("");
                colors.add(0xFFFFFFFF);
            }
        }
        if (icons.isEmpty()) {
            return;
        }
        int textWidth = 0;
        for (String text : texts) {
            textWidth = Math.max(textWidth, canvas.textWidth(text));
        }
        int width = 2 + 16 + (textWidth > 0 ? 2 + textWidth : 0) + 2;
        int height = icons.size() * 18 + 2;
        int[] origin = origin(canvas, config.armor, width, height);
        canvas.push();
        canvas.translate(origin[0], origin[1]);
        canvas.scale(config.armor.scale / 100.0f);
        if (config.background) {
            canvas.fill(0, 0, width, height, backgroundColor(config));
        }
        boolean right = config.armor.anchor == Anchor.TOP_RIGHT || config.armor.anchor == Anchor.BOTTOM_RIGHT;
        for (int i = 0; i < icons.size(); i++) {
            int y = 2 + i * 18;
            int iconX = right ? width - 2 - 16 : 2;
            canvas.item(icons.get(i), iconX, y);
            String text = texts.get(i);
            if (!text.isEmpty()) {
                int textX = right ? width - 2 - 16 - 2 - canvas.textWidth(text) : 2 + 16 + 2;
                canvas.text(text, textX, y + 4, colors.get(i), config.textShadow);
            }
        }
        canvas.pop();
    }

    private static int durabilityColor(int left, int max) {
        float fraction = left / (float) max;
        int r;
        int g;
        if (fraction >= 0.5f) {
            r = Math.round((2.0f - 2.0f * fraction) * 255.0f);
            g = 255;
        } else {
            r = 255;
            g = Math.round(2.0f * fraction * 255.0f);
        }
        return 0xFF000000 | (r << 16) | (g << 8);
    }

    private static net.minecraft.world.item.ItemStack strippedCopy(net.minecraft.world.item.ItemStack stack) {
        var copy = new net.minecraft.world.item.ItemStack(stack.getItem(), 1);
        VersionShim.copyVisualComponents(stack, copy);
        return copy;
    }




    private void renderEffects(Canvas canvas, EtudeConfig config, Minecraft minecraft) {
        var player = minecraft.player;
        java.util.List<String> icons = new java.util.ArrayList<>();
        java.util.List<String> strengths = new java.util.ArrayList<>();
        java.util.List<String> times = new java.util.ArrayList<>();
        for (var effect : player.getActiveEffects()) {
            var key = net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT
                    .getKey(effect.getEffect().value());
            icons.add(key == null ? "" : key.getNamespace() + ":" + key.getPath());
            strengths.add(Integer.toString(effect.getAmplifier() + 1));
            if (effect.getDuration() < 0 || effect.isInfiniteDuration()) {
                times.add("\u221e");
            } else {
                int seconds = effect.getDuration() / 20;
                if (seconds > 99 * 60) {
                    times.add("99+m");
                } else if (seconds >= 10 * 60) {
                    times.add((seconds / 60) + "m");
                } else {
                    times.add(String.format("%d:%02d", seconds / 60, seconds % 60));
                }
            }
        }
        if (icons.isEmpty()) {
            return;
        }
        int boxWidth = 38;
        int boxHeight = 34;
        int gap = 2;
        int width = icons.size() * boxWidth + (icons.size() - 1) * gap;
        int[] origin = origin(canvas, config.effects, width, boxHeight);
        canvas.push();
        canvas.translate(origin[0], origin[1]);
        canvas.scale(config.effects.scale / 100.0f);
        boolean right = config.effects.anchor == Anchor.TOP_RIGHT || config.effects.anchor == Anchor.BOTTOM_RIGHT;
        for (int i = 0; i < icons.size(); i++) {
            int index = right ? icons.size() - 1 - i : i;
            int x = i * (boxWidth + gap);
            if (config.background) {
                canvas.fill(x, 0, boxWidth, boxHeight, backgroundColor(config));
            }
            canvas.fill(x, 0, boxWidth, 1, 0xFF55555F);
            canvas.fill(x, boxHeight - 1, boxWidth, 1, 0xFF55555F);
            canvas.fill(x, 0, 1, boxHeight, 0xFF55555F);
            canvas.fill(x + boxWidth - 1, 0, 1, boxHeight, 0xFF55555F);
            if (!icons.get(index).isEmpty()) {
                canvas.effectIcon(icons.get(index), x + (boxWidth - 18) / 2, 2, 18);
            }
            canvas.text(strengths.get(index), x + 3, boxHeight - 11, (0xFF000000 | (config.textColor & 0xFFFFFF)), config.textShadow);
            String time = times.get(index);
            canvas.text(time, x + boxWidth - 3 - canvas.textWidth(time), boxHeight - 11,
                    (0xFF000000 | (config.textColor & 0xFFFFFF)), config.textShadow);
        }
        canvas.pop();
    }

    private void renderItemCounter(Canvas canvas, EtudeConfig config) {
        var counts = VersionShim.itemCounts();
        if (counts.isEmpty()) {
            return;
        }
        int textWidth = 0;
        for (var count : counts) {
            textWidth = Math.max(textWidth, canvas.textWidth(Integer.toString(count.count())));
        }
        int width = 2 + 16 + 2 + textWidth + 2;
        int height = counts.size() * 18 + 2;
        int[] origin = origin(canvas, config.itemCounter, width, height);
        canvas.push();
        canvas.translate(origin[0], origin[1]);
        canvas.scale(config.itemCounter.scale / 100.0f);
        if (config.background) {
            canvas.fill(0, 0, width, height, backgroundColor(config));
        }
        boolean right = config.itemCounter.anchor == Anchor.TOP_RIGHT
                || config.itemCounter.anchor == Anchor.BOTTOM_RIGHT;
        int textColor = 0xFF000000 | (config.textColor & 0xFFFFFF);
        for (int i = 0; i < counts.size(); i++) {
            int y = 2 + i * 18;
            int iconX = right ? width - 2 - 16 : 2;
            canvas.item(counts.get(i).stack(), iconX, y);
            String text = Integer.toString(counts.get(i).count());
            int textX = right ? width - 2 - 16 - 2 - canvas.textWidth(text) : 2 + 16 + 2;
            canvas.text(text, textX, y + 4, textColor, config.textShadow);
        }
        canvas.pop();
    }

    private void renderLines(Canvas canvas, EtudeConfig config, EtudeConfig.Module module, List<String> lines) {
        if (lines.isEmpty()) {
            return;
        }
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, canvas.textWidth(line));
        }
        width += PAD * 2;
        int height = lines.size() * LINE_HEIGHT + PAD * 2 - 2;
        int[] origin = origin(canvas, module, width, height);
        canvas.push();
        canvas.translate(origin[0], origin[1]);
        canvas.scale(module.scale / 100.0f);
        if (config.background) {
            canvas.fill(0, 0, width, height, backgroundColor(config));
        }
        int textColor = 0xFF000000 | (config.textColor & 0xFFFFFF);
        boolean right = module.anchor == Anchor.TOP_RIGHT || module.anchor == Anchor.BOTTOM_RIGHT;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int x = right ? width - PAD - canvas.textWidth(line) : PAD;
            canvas.text(line, x, PAD + i * LINE_HEIGHT, textColor, config.textShadow);
        }
        canvas.pop();
    }

    private static int backgroundColor(EtudeConfig config) {
        return Math.round(config.backgroundOpacity * 255.0f / 100.0f) << 24;
    }

    private static int[] origin(Canvas canvas, EtudeConfig.Module module, int width, int height) {
        float scale = module.scale / 100.0f;
        int scaledWidth = Math.round(width * scale);
        int scaledHeight = Math.round(height * scale);
        int x = switch (module.anchor) {
            case TOP_LEFT, BOTTOM_LEFT -> MARGIN + module.offsetX;
            case TOP_RIGHT, BOTTOM_RIGHT -> canvas.width() - MARGIN - scaledWidth + module.offsetX;
        };
        int y = switch (module.anchor) {
            case TOP_LEFT, TOP_RIGHT -> MARGIN + module.offsetY;
            case BOTTOM_LEFT, BOTTOM_RIGHT -> canvas.height() - MARGIN - scaledHeight + module.offsetY;
        };
        return new int[]{x, y};
    }

    private void renderElytra(Canvas canvas, Minecraft minecraft) {
        int centerX = canvas.width() / 2;
        int centerY = canvas.height() / 2;
        int x = centerX + 40;
        float pitch = minecraft.player.getXRot();
        for (int angle = -60; angle <= 60; angle += 15) {
            int y = centerY + Math.round((angle - pitch) * 1.5f);
            if (y < centerY - 60 || y > centerY + 60) {
                continue;
            }
            int w = angle == 0 ? 24 : 14;
            int color = angle == 0 ? 0xFF40FF60 : 0xAAFFFFFF;
            canvas.fill(x, y, w, 1, color);
            canvas.text(Integer.toString(-angle), x + w + 3, y - 4, color, false);
        }
        canvas.fill(x - 6, centerY - 1, 6, 2, 0xFFFFD040);
        String info = String.format("Y %.0f  %.1f m/s", minecraft.player.getY(),
                minecraft.player.getDeltaMovement().length() * 20);
        canvas.text(info, x, centerY + 68, 0xFFFFFFFF, false);
    }

    private void renderKeystrokes(Canvas canvas, EtudeConfig config, Minecraft minecraft) {
        Options options = minecraft.options;
        long now = System.currentTimeMillis();
        trackClicks(options.keyAttack, attackClicks, now, true);
        trackClicks(options.keyUse, useClicks, now, false);

        int rows = 2 + (config.showMouseButtons ? 1 : 0) + (config.showJump ? 1 : 0);
        int step = KEY + GAP;
        int width = 3 * KEY + 2 * GAP;
        int height = rows * step - GAP - (config.showJump ? KEY - SPACE_HEIGHT : 0);
        int[] origin = origin(canvas, config.keystrokes, width, height);

        int half = (width - GAP) / 2;
        Box[] boxes = new Box[7];
        boxes[0] = new Box(options.keyUp, label(options.keyUp), step, 0, KEY, KEY, null);
        boxes[1] = new Box(options.keyLeft, label(options.keyLeft), 0, step, KEY, KEY, null);
        boxes[2] = new Box(options.keyDown, label(options.keyDown), step, step, KEY, KEY, null);
        boxes[3] = new Box(options.keyRight, label(options.keyRight), 2 * step, step, KEY, KEY, null);
        int nextY = 2 * step;
        if (config.showMouseButtons) {
            boxes[4] = new Box(options.keyAttack, mouseLabel(options.keyAttack, "LMB"), 0, nextY, half, KEY,
                    config.showCps ? attackClicks : null);
            boxes[5] = new Box(options.keyUse, mouseLabel(options.keyUse, "RMB"), half + GAP, nextY, half, KEY,
                    config.showCps ? useClicks : null);
            nextY += step;
        }
        if (config.showJump) {
            boxes[6] = new Box(options.keyJump, label(options.keyJump), 0, nextY, width, SPACE_HEIGHT, null);
        }

        int background = backgroundColor(config);
        int textColor = 0xFF000000 | (config.textColor & 0xFFFFFF);
        canvas.push();
        canvas.translate(origin[0], origin[1]);
        canvas.scale(config.keystrokes.scale / 100.0f);
        for (Box box : boxes) {
            if (box == null) {
                continue;
            }
            boolean held = box.mapping().isDown();
            if (held) {
                canvas.fill(box.x(), box.y(), box.w(), box.h(), HELD_BACKGROUND);
            } else if (config.background) {
                canvas.fill(box.x(), box.y(), box.w(), box.h(), background);
            }
            int color = held ? HELD_TEXT : textColor;
            boolean shadow = config.textShadow && !held;
            int labelY = box.clicks() != null ? box.y() + 2 : box.y() + (box.h() - 8) / 2;
            int labelWidth = canvas.textWidth(box.label());
            if (labelWidth > box.w() - 4) {
                float fit = (box.w() - 4) / (float) labelWidth;
                canvas.push();
                canvas.translate(box.x() + box.w() / 2.0f, labelY + 4);
                canvas.scale(fit);
                canvas.text(box.label(), -labelWidth / 2, -4, color, shadow);
                canvas.pop();
            } else {
                canvas.text(box.label(), box.x() + (box.w() - labelWidth) / 2, labelY, color, shadow);
            }
            if (box.clicks() != null) {
                String cps = Integer.toString(box.clicks().size());
                canvas.push();
                canvas.translate(box.x() + box.w() / 2.0f, box.y() + box.h() - 6);
                canvas.scale(0.5f);
                canvas.text(cps, -canvas.textWidth(cps) / 2, 0, color, false);
                canvas.pop();
            }
        }
        canvas.pop();
    }

    private void trackClicks(KeyMapping mapping, Deque<Long> clicks, long now, boolean attack) {
        boolean down = mapping.isDown() && VersionShim.currentScreen() == null;
        boolean wasDown = attack ? attackWasDown : useWasDown;
        if (down && !wasDown) {
            clicks.addLast(now);
        }
        if (attack) {
            attackWasDown = down;
        } else {
            useWasDown = down;
        }
        while (!clicks.isEmpty() && now - clicks.peekFirst() >= 1000L) {
            clicks.removeFirst();
        }
    }

    private static String label(KeyMapping mapping) {
        return mapping.getTranslatedKeyMessage().getString();
    }

    private static String mouseLabel(KeyMapping mapping, String mouseName) {
        int button = mouseName.equals("LMB") ? 0 : 1;
        return VersionShim.isMouseButton(mapping, button) ? mouseName : label(mapping);
    }
}
