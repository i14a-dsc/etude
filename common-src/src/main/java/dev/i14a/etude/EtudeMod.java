package dev.i14a.etude;

import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class EtudeMod {
    public static final String MOD_ID = "etude";
    // Read from the mod metadata (fabric.mod.json / neoforge.mods.toml,
    // expanded from mod_version at build time) so this can never drift
    // from the actual jar version again.
    public static final String VERSION = dev.architectury.platform.Platform
            .getOptionalMod(MOD_ID)
            .map(dev.architectury.platform.Mod::getVersion)
            .orElse("0.0.0");
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyMapping openConfigKey;
    private static KeyMapping toggleKey;
    private static KeyMapping fullbrightKey;
    private static KeyMapping profileKey;
    private static KeyMapping keyToggleKey;
    private static long escDownSince;
    private static Double savedGamma;

    private EtudeMod() {
    }

    public static void initClient() {
        EtudeConfig.get();
        openConfigKey = VersionShim.createKeyMapping("key.etude.open_config");
        toggleKey = VersionShim.createKeyMapping("key.etude.toggle");
        fullbrightKey = VersionShim.createKeyMapping("key.etude.fullbright");
        profileKey = VersionShim.createKeyMapping("key.etude.cycle_profile");
        keyToggleKey = VersionShim.createKeyMapping("key.etude.key_toggle");
        KeyMappingRegistry.register(openConfigKey);
        KeyMappingRegistry.register(toggleKey);
        KeyMappingRegistry.register(fullbrightKey);
        KeyMappingRegistry.register(profileKey);
        KeyMappingRegistry.register(keyToggleKey);
        healKeyMappings();
        VersionShim.registerHitParticle();
        EtudeHud hud = new EtudeHud();
        VersionShim.registerHud(hud);
        VersionShim.registerScreenOverlay(hud);
        ClientTickEvent.CLIENT_POST.register(EtudeMod::tick);
        dev.architectury.event.events.client.ClientRawInputEvent.MOUSE_SCROLLED.register((minecraft, amountX, amountY) -> {
            EtudeConfig config = EtudeConfig.get();
            if (config.enabled && config.scrollLock && VersionShim.currentScreen() == null
                    && (config.disableSpectatorFlySpeed || !VersionShim.isSpectator())) {
                return dev.architectury.event.EventResult.interruptFalse();
            }
            return dev.architectury.event.EventResult.pass();
        });
        UpdateChecker.checkAsync();
    }

    private static void applyFullbright(Minecraft minecraft) {
        var gamma = minecraft.options.gamma();
        boolean nightVision = EtudeConfig.get().fullbright
                && EtudeConfig.get().fullbrightMode == EtudeConfig.FullbrightMode.NIGHT_VISION;
        VersionShim.applyNightVision(minecraft, nightVision);
        if (EtudeConfig.get().fullbright && !nightVision) {
            if (savedGamma == null) {
                savedGamma = gamma.get();
            }
            if (gamma.get() < 15.0) {
                setGammaUnchecked(gamma, 15.0);
            }
        } else if (savedGamma != null) {
            setGammaUnchecked(gamma, savedGamma);
            savedGamma = null;
        }
    }

    private static void setGammaUnchecked(net.minecraft.client.OptionInstance<Double> gamma, double value) {
        try {
            java.lang.reflect.Field field = net.minecraft.client.OptionInstance.class.getDeclaredField("value");
            field.setAccessible(true);
            field.set(gamma, value);
        } catch (ReflectiveOperationException e) {
            gamma.set(Math.min(value, 1.0));
        }
    }

    private static void healKeyMappings() {
        boolean healed = false;
        for (KeyMapping mapping : new KeyMapping[]{openConfigKey, toggleKey, fullbrightKey, profileKey, keyToggleKey}) {
            if (mapping != null && mapping.saveString().endsWith(".-1")) {
                mapping.setKey(com.mojang.blaze3d.platform.InputConstants.UNKNOWN);
                healed = true;
            }
        }
        if (healed) {
            KeyMapping.resetMapping();
        }
    }

    private static void tick(Minecraft minecraft) {
        healKeyMappings();
        EtudeConfig tickConfig = EtudeConfig.get();
        boolean noPause = !VersionShim.pauseOnLostFocus();
        if (tickConfig.noPause != noPause) {
            tickConfig.noPause = noPause;
            tickConfig.save();
        }
        VersionShim.registerHitParticle();
        while (openConfigKey.consumeClick()) {
            VersionShim.setScreen(VersionShim.openConfig(VersionShim.currentScreen()));
        }
        while (toggleKey.consumeClick()) {
            EtudeConfig config = EtudeConfig.get();
            config.enabled = !config.enabled;
            config.save();
        }
        while (fullbrightKey.consumeClick()) {
            EtudeConfig config = EtudeConfig.get();
            config.fullbright = !config.fullbright;
            config.save();
        }
        while (profileKey.consumeClick()) {
            String name = EtudeConfig.cycleProfile();
            VersionShim.actionBar("Etude profile: " + name);
        }
        while (keyToggleKey.consumeClick()) {
            EtudeConfig config = EtudeConfig.get();
            if (config.enabled && config.keyToggle) {
                VersionShim.swapKeys(config.keyToggleA, config.keyToggleB);
                VersionShim.actionBar("Etude key toggle: " + config.keyToggleA + " <-> " + config.keyToggleB);
            }
        }
        tickEscHold(minecraft);
        applyFullbright(minecraft);
        VersionShim.tickHitWatch();
        if (++statsTicks >= 20) {
            statsTicks = 0;
            long gameTime = VersionShim.singleplayerGameTime();
            if (gameTime >= 0) {
                ServerStats.onTimePacket(gameTime);
            }
        }
        VersionShim.applyEnvironment();
        if (++rpcTicks >= 100) {
            rpcTicks = 0;
            Thread thread = new Thread(DiscordRpc::update, "etude-discord-rpc");
            thread.setDaemon(true);
            thread.start();
        }
    }

    private static void tickEscHold(Minecraft minecraft) {
        EtudeConfig config = EtudeConfig.get();
        if (!config.enabled || !config.noEscPause || VersionShim.currentScreen() != null
                || !VersionShim.escDown()) {
            escDownSince = 0;
            EscHold.progress = 0;
            return;
        }
        long now = System.currentTimeMillis();
        if (escDownSince == 0) {
            escDownSince = now;
        }
        EscHold.progress = Math.min(1.0f, (now - escDownSince) / (float) Math.max(1, config.escHoldMs));
        if (EscHold.progress >= 1.0f) {
            escDownSince = 0;
            EscHold.progress = 0;
            EscHold.bypass = true;
            minecraft.pauseGame(false);
            EscHold.bypass = false;
        }
    }

    private static int rpcTicks;
    private static int statsTicks;
}
