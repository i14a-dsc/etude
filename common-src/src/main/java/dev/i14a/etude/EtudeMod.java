package dev.i14a.etude;

import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class EtudeMod {
    public static final String MOD_ID = "etude";
    public static final String VERSION = "1.0.1";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyMapping openConfigKey;
    private static KeyMapping toggleKey;
    private static boolean updateShown;

    private EtudeMod() {
    }

    public static void initClient() {
        EtudeConfig.get();
        openConfigKey = VersionShim.createKeyMapping("key.etude.open_config");
        toggleKey = VersionShim.createKeyMapping("key.etude.toggle");
        KeyMappingRegistry.register(openConfigKey);
        KeyMappingRegistry.register(toggleKey);
        VersionShim.registerHud(new EtudeHud());
        ClientTickEvent.CLIENT_POST.register(EtudeMod::tick);
        UpdateChecker.checkAsync();
    }

    private static void tick(Minecraft minecraft) {
        while (openConfigKey.consumeClick()) {
            VersionShim.setScreen(EtudeConfigScreen.create(VersionShim.currentScreen()));
        }
        while (toggleKey.consumeClick()) {
            EtudeConfig config = EtudeConfig.get();
            config.enabled = !config.enabled;
            config.save();
        }
        UpdateChecker.Update update = UpdateChecker.available();
        if (update != null && !updateShown && VersionShim.isTitleScreen()
                && !update.version().equals(EtudeConfig.get().ignoredVersion)) {
            updateShown = true;
            VersionShim.showUpdateScreen(update.version(), update.url());
        }
    }
}
