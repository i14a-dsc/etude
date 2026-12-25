package dev.i14a.etude;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

public final class EtudeHud {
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
        if (config.coords.enabled) {
            renderLines(canvas, config, config.coords, List.of(VersionShim.coordsLine()));
        }
        if (config.armor.enabled) {
            renderLines(canvas, config, config.armor, VersionShim.armorLines());
        }
        if (config.effects.enabled) {
            renderLines(canvas, config, config.effects, VersionShim.effectLines());
        }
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
