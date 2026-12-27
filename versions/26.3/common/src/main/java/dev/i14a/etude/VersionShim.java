package dev.i14a.etude;

import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.events.client.ClientGuiEvent;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

public final class VersionShim {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(EtudeMod.MOD_ID, "etude"));

    private VersionShim() {
    }

    public static void registerHud(EtudeHud hud) {
        ClientGuiEvent.RENDER_HUD.register((graphics, delta) -> hud.render(new GraphicsCanvas(graphics)));
    }

    public static void registerScreenOverlay(EtudeHud hud) {
        ClientGuiEvent.RENDER_POST.register((screen, graphics, mouseX, mouseY, delta) ->
                hud.renderScreenOverlay(new GraphicsCanvas(graphics)));
        dev.architectury.event.events.client.ClientRawInputEvent.MOUSE_CLICKED_PRE.register(
                (minecraft, button, action) -> {
                    if (button.button() == 1 && action == 1) {
                        leftClicked = true;
                    }
                    return dev.architectury.event.EventResult.pass();
                });
    }

    public static KeyMapping createKeyMapping(String name) {
        return new KeyMapping(name, InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(),
                CATEGORY);
    }

    public static Screen currentScreen() {
        return Minecraft.getInstance().gui.screen();
    }

    public static void setScreen(Screen screen) {
        Minecraft.getInstance().setScreenAndShow(screen);
    }

    public static boolean hideGui() {
        return Minecraft.getInstance().gui.hud.isHidden();
    }

    public static boolean isMouseButton(KeyMapping mapping, int button) {
        int sdlButton = button == 0 ? 1 : button == 1 ? 3 : button;
        return mapping.matchesMouse(new MouseButtonEvent(0, 0, new MouseButtonInfo(sdlButton, 0)));
    }


    public static int fps() {
        return Minecraft.getInstance().getFps();
    }

    public static int ping() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.getConnection() == null) {
            return -1;
        }
        var info = minecraft.getConnection().getPlayerInfo(minecraft.player.getUUID());
        return info == null ? -1 : info.getLatency();
    }

    public static String coordsLine() {
        var player = Minecraft.getInstance().player;
        return String.format("XYZ: %d / %d / %d (%s)",
                (int) Math.floor(player.getX()), (int) Math.floor(player.getY()),
                (int) Math.floor(player.getZ()), player.getDirection().getName());
    }

    public static java.util.List<String> armorLines() {
        var player = Minecraft.getInstance().player;
        java.util.List<String> lines = new java.util.ArrayList<>();
        for (net.minecraft.world.entity.EquipmentSlot slot : new net.minecraft.world.entity.EquipmentSlot[]{
                net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET}) {
            var stack = player.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                String line = stack.getHoverName().getString();
                if (stack.getMaxDamage() > 0) {
                    line += " " + (stack.getMaxDamage() - stack.getDamageValue()) + "/" + stack.getMaxDamage();
                }
                lines.add(line);
            }
        }
        return lines;
    }

    public static java.util.List<String> effectLines() {
        var player = Minecraft.getInstance().player;
        java.util.List<String> lines = new java.util.ArrayList<>();
        for (var effect : player.getActiveEffects()) {
            int seconds = effect.getDuration() / 20;
            String line = effect.getEffect().value().getDisplayName().getString();
            if (effect.getAmplifier() > 0) {
                line += " " + (effect.getAmplifier() + 1);
            }
            line += String.format(" %d:%02d", seconds / 60, seconds % 60);
            lines.add(line);
        }
        return lines;
    }




    public static Screen openConfig(Screen parent) {
        return EtudeConfig.get().guiStyle == EtudeConfig.GuiStyle.CLOTH
                ? EtudeConfigScreen.create(parent) : new EtudeGuiScreen(parent);
    }

    public static int entityKind(net.minecraft.world.entity.Entity entity) {
        var player = Minecraft.getInstance().player;
        if (entity instanceof net.minecraft.world.entity.player.Player other) {
            if (player != null && other != player && player.getTeam() != null
                    && player.getTeam() == other.getTeam()) {
                return 3;
            }
            return 4;
        }
        return entity instanceof net.minecraft.world.entity.monster.Enemy ? 2 : 1;
    }

    public static int focusedEntityKind(EtudeConfig.CrosshairMode mode) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null) {
            return 0;
        }
        net.minecraft.world.entity.Entity entity = null;
        if (mode == EtudeConfig.CrosshairMode.NORMAL) {
            if (minecraft.hitResult instanceof net.minecraft.world.phys.EntityHitResult hit) {
                entity = hit.getEntity();
            }
        } else {
            double range = mode == EtudeConfig.CrosshairMode.BOW ? 100.0 : 256.0;
            var from = player.getEyePosition();
            var to = from.add(player.getViewVector(1.0f).scale(range));
            var box = player.getBoundingBox().expandTowards(player.getViewVector(1.0f).scale(range)).inflate(1.0);
            var hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(
                    player, from, to, box, e -> !e.isSpectator() && e.isPickable(), range * range);
            if (hit != null) {
                entity = hit.getEntity();
            }
        }
        if (entity == null) {
            return 0;
        }
        return entityKind(entity);
    }

    public static float attackStrength() {
        var player = Minecraft.getInstance().player;
        return player == null ? 1.0f : player.getAttackStrengthScale(0.0f);
    }

    public static void actionBar(String text) {
        Minecraft.getInstance().gui.hud.setOverlayMessage(
                net.minecraft.network.chat.Component.literal(text), false);
    }

    public static boolean isTitleScreen() {
        return currentScreen() instanceof net.minecraft.client.gui.screens.TitleScreen;
    }

    private static boolean nightVisionApplied;

    public static void applyNightVision(Minecraft minecraft, boolean enabled) {
        var player = minecraft.player;
        if (player == null) {
            nightVisionApplied = false;
            return;
        }
        if (enabled) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.NIGHT_VISION,
                    net.minecraft.world.effect.MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
            nightVisionApplied = true;
        } else if (nightVisionApplied) {
            player.removeEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);
            nightVisionApplied = false;
        }
    }

    public static void openUrl(String url) {
        net.minecraft.client.gui.screens.ConfirmLinkScreen.confirmLinkNow(
                currentScreen(), java.net.URI.create(url));
    }

    public static int mouseX() {
        var minecraft = Minecraft.getInstance();
        return (int) minecraft.mouseHandler.getScaledXPos(minecraft.getWindow());
    }

    public static int mouseY() {
        var minecraft = Minecraft.getInstance();
        return (int) minecraft.mouseHandler.getScaledYPos(minecraft.getWindow());
    }

    private static volatile boolean leftClicked;

    public static void noteLeftClick() {
        leftClicked = true;
    }

    public static boolean leftMouseDown() {
        boolean clicked = leftClicked;
        leftClicked = false;
        return clicked || Minecraft.getInstance().mouseHandler.isLeftPressed();
    }

    public static void showUpdateScreen(String version, String url) {
        setScreen(new UpdateScreen(version, url, currentScreen()));
    }

    private static final class UpdateScreen extends Screen {
        private final String version;
        private final String url;
        private final Screen parent;

        UpdateScreen(String version, String url, Screen parent) {
            super(net.minecraft.network.chat.Component.literal("Etude"));
            this.version = version;
            this.url = url;
            this.parent = parent;
        }

        @Override
        protected void init() {
            int centerX = this.width / 2;
            int y = this.height / 2;
            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                    net.minecraft.network.chat.Component.literal("Download"), button -> {
                        try {
            new ProcessBuilder("xdg-open", url).start();
        } catch (Exception e) {
            try { java.awt.Desktop.getDesktop().browse(java.net.URI.create(url)); }
            catch (Exception e2) { EtudeMod.LOGGER.warn("Etude failed to open {}", url, e2); }
        }
                        onClose();
                    }).bounds(centerX - 155, y, 100, 20).build());
            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                    net.minecraft.network.chat.Component.literal("Ignore this version"), button -> {
                        EtudeConfig config = EtudeConfig.get();
                        config.ignoredVersion = version;
                        config.save();
                        onClose();
                    }).bounds(centerX - 50, y, 100, 20).build());
            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                    net.minecraft.network.chat.Component.literal("Close"), button -> onClose())
                    .bounds(centerX + 55, y, 100, 20).build());
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            graphics.fill(0, 0, width, height, 0xC00B0B10);
            graphics.centeredText(this.font, "Etude " + version + " is available",
                    this.width / 2, this.height / 2 - 40, 0xFFFFFFFF);
            graphics.centeredText(this.font, "Current version: " + EtudeMod.VERSION,
                    this.width / 2, this.height / 2 - 26, 0xFFAAAAAA);
            super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        }

        @Override
        public void onClose() {
            VersionShim.setScreen(parent);
        }
    }


    public static void copyVisualComponents(net.minecraft.world.item.ItemStack from,
            net.minecraft.world.item.ItemStack to) {
        copyIfPresent(from, to, net.minecraft.core.component.DataComponents.ENCHANTMENTS);
        copyIfPresent(from, to, net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS);
        copyIfPresent(from, to, net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
        copyIfPresent(from, to, net.minecraft.core.component.DataComponents.TRIM);
        copyIfPresent(from, to, net.minecraft.core.component.DataComponents.DYED_COLOR);
        copyIfPresent(from, to, net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA);
        copyIfPresent(from, to, net.minecraft.core.component.DataComponents.DAMAGE);
        copyIfPresent(from, to, net.minecraft.core.component.DataComponents.MAX_DAMAGE);
        copyIfPresent(from, to, net.minecraft.core.component.DataComponents.PROFILE);
        copyIfPresent(from, to, net.minecraft.core.component.DataComponents.BANNER_PATTERNS);
        copyIfPresent(from, to, net.minecraft.core.component.DataComponents.BASE_COLOR);
        copyIfPresent(from, to, net.minecraft.core.component.DataComponents.POTION_CONTENTS);
        copyIfPresent(from, to, net.minecraft.core.component.DataComponents.ITEM_MODEL);
    }

    private static <T> void copyIfPresent(net.minecraft.world.item.ItemStack from,
            net.minecraft.world.item.ItemStack to, net.minecraft.core.component.DataComponentType<T> type) {
        T value = from.get(type);
        if (value != null) {
            to.set(type, value);
        }
    }

    public static dev.i14a.etude.Canvas canvas(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        return new GraphicsCanvas(graphics);
    }

    private record GraphicsCanvas(GuiGraphicsExtractor graphics) implements Canvas {
        public int width() { return graphics != null ? graphics.guiWidth() : Minecraft.getInstance().getWindow().getGuiScaledWidth(); }
        public int height() { return graphics != null ? graphics.guiHeight() : Minecraft.getInstance().getWindow().getGuiScaledHeight(); }
        public void fill(int x, int y, int w, int h, int argb) { graphics.fill(x, y, x + w, y + h, argb); }
        public void text(String text, int x, int y, int argb, boolean shadow) {
            graphics.text(Minecraft.getInstance().font, text, x, y, argb, shadow);
        }
        public int textWidth(String text) { return Minecraft.getInstance().font.width(text); }
        public void effectIcon(String effectPath, int x, int y, int size) {
            String ns = "minecraft";
            int colon = effectPath.indexOf(':');
            if (colon > 0) {
                ns = effectPath.substring(0, colon);
                effectPath = effectPath.substring(colon + 1);
            }
            graphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    net.minecraft.resources.Identifier.fromNamespaceAndPath(ns, "mob_effect/" + effectPath),
                    x, y, size, size);
        }
        public void logo(int x, int y, int width, int height) {
            graphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("etude", "logo"),
                    x, y, width, height);
        }
        public void icon(int x, int y, int size) {
            graphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("etude", "icon"),
                    x, y, size, size);
        }
        public void toastBg(int x, int y, int width, int height) {
            graphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("etude", "toast_bg"),
                    x, y, width, height);
        }
        public void item(net.minecraft.world.item.ItemStack stack, int x, int y) {
            graphics.item(stack, x, y);
            graphics.itemDecorations(Minecraft.getInstance().font, stack, x, y);
        }
        public void push() { graphics.pose().pushMatrix(); }
        public void translate(float x, float y) { graphics.pose().translate(x, y); }
        public void scale(float scale) { graphics.pose().scale(scale, scale); }
        public void pop() { graphics.pose().popMatrix(); }
    }

    public static String serverName() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return null;
        }
        var server = minecraft.getCurrentServer();
        return server == null ? "Singleplayer" : server.ip;
    }

    public static String username() {
        return Minecraft.getInstance().getUser().getName();
    }

    public static String dimensionAsset() {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return "unknown";
        }
        String path = player.level().dimension().identifier().getPath();
        return switch (path) {
            case "overworld" -> "overworld";
            case "the_nether" -> "the_nether";
            case "the_end" -> "the_end";
            default -> "unknown";
        };
    }

    public static String dimensionName() {
        return switch (dimensionAsset()) {
            case "overworld" -> "Overworld";
            case "the_nether" -> "The Nether";
            case "the_end" -> "The End";
            default -> "Unknown Dimension";
        };
    }

    public static void renderBlockOutline() {
        EtudeConfig config = EtudeConfig.get();
        Minecraft minecraft = Minecraft.getInstance();
        if (!config.enabled || !config.blockOutline || minecraft.player == null
                || !(minecraft.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit)
                || hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) {
            return;
        }
        int stroke;
        int fill;
        if (config.outlineMode == EtudeConfig.OutlineMode.BEDROCK) {
            stroke = 0;
            fill = 0x59FFFFFF;
        } else {
            int outline = config.outlineRgb ? rgbColor() : config.outlineColor;
            int overlay = config.outlineRgb ? rgbColor() : config.overlayColor;
            stroke = (config.outlineOpacity * 255 / 100 << 24) | (outline & 0xFFFFFF);
            fill = (config.overlayOpacity * 255 / 100 << 24) | (overlay & 0xFFFFFF);
        }
        var style = stroke == 0
                ? net.minecraft.gizmos.GizmoStyle.fill(fill)
                : net.minecraft.gizmos.GizmoStyle.strokeAndFill(stroke, 2.0f, fill);
        var pos = hit.getBlockPos();
        var shape = minecraft.level.getBlockState(pos).getShape(minecraft.level, pos);
        if (shape.isEmpty()) {
            net.minecraft.gizmos.Gizmos.cuboid(new net.minecraft.world.phys.AABB(pos).inflate(0.002), style);
        } else {
            for (var box : shape.toAabbs()) {
                net.minecraft.gizmos.Gizmos.cuboid(box.move(pos).inflate(0.002), style);
            }
        }
    }

    private static int rgbColor() {
        float hue = (System.currentTimeMillis() % 4000) / 4000.0f;
        return java.awt.Color.HSBtoRGB(hue, 0.85f, 1.0f) & 0xFFFFFF;
    }

    public static void applyEnvironment() {
        EtudeConfig config = EtudeConfig.get();
        Minecraft minecraft = Minecraft.getInstance();
        if (!config.enabled || !config.clientEnvironment || minecraft.level == null) {
            return;
        }
        long time = switch (config.timeLock) {
            case DAY -> 1000L;
            case NOON -> 6000L;
            case SUNSET -> 12000L;
            case NIGHT -> 14000L;
            case MIDNIGHT -> 18000L;
            case OFF -> -1L;
        };
        if (time >= 0) {
        }
        switch (config.weatherLock) {
            case CLEAR -> {
                minecraft.level.setRainLevel(0.0f);
                minecraft.level.setThunderLevel(0.0f);
            }
            case RAIN -> {
                minecraft.level.setRainLevel(1.0f);
                minecraft.level.setThunderLevel(0.0f);
            }
            case THUNDER -> {
                minecraft.level.setRainLevel(1.0f);
                minecraft.level.setThunderLevel(1.0f);
            }
            case OFF -> {
            }
        }
    }

    public static boolean isSpectator() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null && minecraft.player.isSpectator();
    }

    public static void hitEffects(net.minecraft.world.entity.Entity target) {
        EtudeConfig config = EtudeConfig.get();
        Minecraft minecraft = Minecraft.getInstance();
        if (!config.enabled || minecraft.level == null) {
            return;
        }
        if (config.hitParticle) {
            net.minecraft.core.particles.ParticleOptions particle = switch (config.hitParticleType) {
                case DUST -> new net.minecraft.core.particles.DustParticleOptions(config.hitColor, 1.0f);
                case HEART -> net.minecraft.core.particles.ParticleTypes.HEART;
                case CRIT -> net.minecraft.core.particles.ParticleTypes.CRIT;
                case ENCHANTED_HIT -> net.minecraft.core.particles.ParticleTypes.ENCHANTED_HIT;
                case FLAME -> net.minecraft.core.particles.ParticleTypes.FLAME;
                case NOTE -> net.minecraft.core.particles.ParticleTypes.NOTE;
                case TOTEM -> net.minecraft.core.particles.ParticleTypes.TOTEM_OF_UNDYING;
                case CUSTOM -> customHitParticle();
            };
            java.util.Random random = new java.util.Random();
            for (int i = 0; i < config.hitParticleCount; i++) {
                minecraft.level.addParticle(particle,
                        target.getX() + (random.nextDouble() - 0.5) * target.getBbWidth(),
                        target.getY() + random.nextDouble() * target.getBbHeight(),
                        target.getZ() + (random.nextDouble() - 0.5) * target.getBbWidth(),
                        (random.nextDouble() - 0.5) * 0.2, random.nextDouble() * 0.2,
                        (random.nextDouble() - 0.5) * 0.2);
            }
        }
        if (target instanceof net.minecraft.world.entity.LivingEntity living) {
            pendingHit = living;
            pendingHealth = living.getHealth();
            pendingTicks = 10;
            var eye = minecraft.player == null ? target.position()
                    : minecraft.player.getEyePosition();
            var box = target.getBoundingBox();
            double dx = Math.max(box.minX - eye.x, Math.max(0, eye.x - box.maxX));
            double dy = Math.max(box.minY - eye.y, Math.max(0, eye.y - box.maxY));
            double dz = Math.max(box.minZ - eye.z, Math.max(0, eye.z - box.maxZ));
            pendingReach = Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
    }

    private static net.minecraft.world.entity.LivingEntity pendingHit;
    private static float pendingHealth;
    private static int pendingTicks;
    private static double pendingReach;

    public static void tickHitWatch() {
        dev.i14a.etude.CustomHitSound.tick();
        if (pendingHit == null) {
            return;
        }
        EtudeConfig config = EtudeConfig.get();
        Minecraft minecraft = Minecraft.getInstance();
        if (pendingHit.getHealth() < pendingHealth || pendingHit.isDeadOrDying()) {
            dev.i14a.etude.CombatStats.onHit(pendingReach);
            playHitSound(config, minecraft);
            pendingHit = null;
            return;
        }
        if (--pendingTicks <= 0) {
            pendingHit = null;
        }
    }

    private static void playHitSound(EtudeConfig config, Minecraft minecraft) {
        if (!config.enabled || !config.hitParticle) {
            return;
        }
        if (config.hitSound == EtudeConfig.HitSound.CUSTOM) {
            dev.i14a.etude.CustomHitSound.play();
            return;
        }
        String soundId = switch (config.hitSound) {
            case ORB -> "entity.experience_orb.pickup";
            case HIT -> "entity.player.attack.strong";
            case ANVIL -> "block.anvil.land";
            case BELL -> "block.bell.use";
            case PLING -> "block.note_block.pling";
            case NONE, CUSTOM -> null;
        };
        if (soundId != null) {
            var sound = net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT
                    .getOptional(net.minecraft.resources.Identifier.fromNamespaceAndPath("minecraft", soundId));
            sound.ifPresent(event -> minecraft.getSoundManager().play(
                    net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(event, 1.0f)));
        }
    }

    public static java.util.List<dev.i14a.etude.ItemCount> itemCounts() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return java.util.List.of();
        }
        var config = dev.i14a.etude.EtudeConfig.get();
        var inventory = minecraft.player.getInventory();
        java.util.List<dev.i14a.etude.ItemCount> lines = new java.util.ArrayList<>();
        java.util.function.Predicate<net.minecraft.world.item.ItemStack> stew = stack ->
                stack.is(net.minecraft.world.item.Items.MUSHROOM_STEW)
                        || stack.is(net.minecraft.world.item.Items.BEETROOT_SOUP)
                        || stack.is(net.minecraft.world.item.Items.RABBIT_STEW)
                        || stack.is(net.minecraft.world.item.Items.SUSPICIOUS_STEW);
        java.util.function.Predicate<net.minecraft.world.item.ItemStack> noDebuff = stack -> {
            if (!stack.is(net.minecraft.world.item.Items.SPLASH_POTION)) {
                return false;
            }
            var contents = stack.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
            if (contents == null) {
                return false;
            }
            for (var effect : contents.getAllEffects()) {
                if (effect.getEffect().equals(net.minecraft.world.effect.MobEffects.INSTANT_HEALTH)) {
                    return true;
                }
            }
            return false;
        };
        record Target(boolean enabled, String label,
                      java.util.function.Predicate<net.minecraft.world.item.ItemStack> test) {
        }
        var held = minecraft.player.getMainHandItem();
        java.util.List<Target> targets = new java.util.ArrayList<>();
        targets.add(new Target(config.countTotem, "Totem",
                stack -> stack.is(net.minecraft.world.item.Items.TOTEM_OF_UNDYING)));
        targets.add(new Target(config.countStew, "Stew", stew));
        targets.add(new Target(config.countNoDebuff, "NoDebuff", noDebuff));
        targets.add(new Target(config.countPearl, "Pearl",
                stack -> stack.is(net.minecraft.world.item.Items.ENDER_PEARL)));
        targets.add(new Target(config.countGapple, "Gapple",
                stack -> stack.is(net.minecraft.world.item.Items.GOLDEN_APPLE)
                        || stack.is(net.minecraft.world.item.Items.ENCHANTED_GOLDEN_APPLE)));
        targets.add(new Target(config.countCrystal, "Crystal",
                stack -> stack.is(net.minecraft.world.item.Items.END_CRYSTAL)));
        targets.add(new Target(config.countObsidian, "Obsidian",
                stack -> stack.is(net.minecraft.world.item.Items.OBSIDIAN)
                        || stack.is(net.minecraft.world.item.Items.CRYING_OBSIDIAN)));
        targets.add(new Target(config.countArrow, "Arrow",
                stack -> stack.is(net.minecraft.world.item.Items.ARROW)
                        || stack.is(net.minecraft.world.item.Items.SPECTRAL_ARROW)
                        || stack.is(net.minecraft.world.item.Items.TIPPED_ARROW)));
        targets.add(new Target(config.countGlowstone, "Glowstone",
                stack -> stack.is(net.minecraft.world.item.Items.GLOWSTONE)));
        targets.add(new Target(config.countAnchor, "Anchor",
                stack -> stack.is(net.minecraft.world.item.Items.RESPAWN_ANCHOR)));
        boolean handCovered = targets.stream()
                .anyMatch(target -> target.enabled() && !held.isEmpty() && target.test().test(held));
        if (config.countHand && !held.isEmpty() && !handCovered) {
            targets.add(0, new Target(true, held.getHoverName().getString(),
                    stack -> net.minecraft.world.item.ItemStack.isSameItemSameComponents(stack, held)));
        }
        for (Target target : targets) {
            if (!target.enabled()) {
                continue;
            }
            int count = 0;
            net.minecraft.world.item.ItemStack representative = null;
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                var stack = inventory.getItem(i);
                if (target.test().test(stack)) {
                    count += stack.getCount();
                    if (representative == null) {
                        representative = stack;
                    }
                }
            }
            if (count > 0 && representative != null) {
                var icon = new net.minecraft.world.item.ItemStack(representative.getItem(), 1);
                copyVisualComponents(representative, icon);
                lines.add(new dev.i14a.etude.ItemCount(icon, count));
            }
        }
        return lines;
    }

    private static java.util.function.Supplier<? extends net.minecraft.core.particles.SimpleParticleType> hitParticleSupplier;

    public static void registerHitParticle() {
        if (hitParticleSupplier != null) {
            return;
        }
        var register = dev.architectury.registry.registries.DeferredRegister.create(
                "etude", net.minecraft.core.registries.Registries.PARTICLE_TYPE);
        var supplier = register.register("hit",
                HitParticle.Type::new);
        register.register();
        dev.architectury.registry.client.particle.ParticleProviderRegistry.register(
                supplier, HitParticle.Provider::new);
        hitParticleSupplier = supplier;
    }

    public static net.minecraft.core.particles.ParticleOptions customHitParticle() {
        try {
            var type = hitParticleSupplier == null ? null : hitParticleSupplier.get();
            return type == null ? net.minecraft.core.particles.ParticleTypes.CRIT : type;
        } catch (RuntimeException e) {
            return net.minecraft.core.particles.ParticleTypes.CRIT;
        }
    }

    public static boolean pauseOnLostFocus() {
        return Minecraft.getInstance().options.pauseOnLostFocus;
    }

    public static void setPauseOnLostFocus(boolean value) {
        Minecraft.getInstance().options.pauseOnLostFocus = value;
    }

    public static boolean escDown() {
        return com.mojang.blaze3d.platform.InputConstants.isKeyDown(com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE);
    }

    public static void swapKeys(String nameA, String nameB) {
        var options = Minecraft.getInstance().options;
        net.minecraft.client.KeyMapping a = null;
        net.minecraft.client.KeyMapping b = null;
        for (var mapping : options.keyMappings) {
            if (mapping.getName().equals(nameA)) {
                a = mapping;
            }
            if (mapping.getName().equals(nameB)) {
                b = mapping;
            }
        }
        if (a == null || b == null || a == b) {
            return;
        }
        var keyA = com.mojang.blaze3d.platform.InputConstants.getKey(a.saveString());
        a.setKey(com.mojang.blaze3d.platform.InputConstants.getKey(b.saveString()));
        b.setKey(keyA);
        net.minecraft.client.KeyMapping.resetMapping();
        options.save();
    }

    public static int cameraType() {
        var type = Minecraft.getInstance().options.getCameraType();
        return type == net.minecraft.client.CameraType.THIRD_PERSON_BACK ? 1
                : type == net.minecraft.client.CameraType.THIRD_PERSON_FRONT ? 2 : 0;
    }

    public static long singleplayerGameTime() {
        var minecraft = Minecraft.getInstance();
        return minecraft.hasSingleplayerServer() && minecraft.level != null
                ? minecraft.level.getGameTime() : -1L;
    }
}
