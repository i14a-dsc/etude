package dev.i14a.etude;

import java.util.function.Consumer;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class EtudeConfigScreen {
    private EtudeConfigScreen() {
    }

    public static Screen create(Screen parent) {
        EtudeConfig config = EtudeConfig.get();
        EtudeConfig defaults = new EtudeConfig();
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("etude.config.title"));
        ConfigEntryBuilder entries = builder.entryBuilder();

        ConfigCategory general = builder.getOrCreateCategory(Component.translatable("etude.config.category.general"));
        general.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.enabled"), config.enabled)
                .setDefaultValue(defaults.enabled)
                .setSaveConsumer(value -> config.enabled = value)
                .build());
        general.addEntry(entries.startSelector(Component.translatable("etude.config.profile"),
                        EtudeConfig.profileNames().toArray(new String[0]), EtudeConfig.activeProfile())
                .setDefaultValue("Default")
                .setSaveConsumer(EtudeConfig::switchProfile)
                .build());
        general.addEntry(entries.startStrField(Component.translatable("etude.config.new_profile"), "")
                .setDefaultValue("")
                .setSaveConsumer(value -> {
                    if (!value.isBlank()) {
                        EtudeConfig.createProfile(value.trim());
                    }
                })
                .build());
        general.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.scroll_lock"), config.scrollLock)
                .setDefaultValue(defaults.scrollLock)
                .setSaveConsumer(value -> config.scrollLock = value)
                .build());
        general.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.block_outline"), config.blockOutline)
                .setDefaultValue(defaults.blockOutline)
                .setSaveConsumer(value -> config.blockOutline = value)
                .build());
        general.addEntry(entries.startEnumSelector(Component.translatable("etude.config.outline_mode"),
                        EtudeConfig.OutlineMode.class, config.outlineMode)
                .setDefaultValue(defaults.outlineMode)
                .setSaveConsumer(value -> config.outlineMode = value)
                .build());
        general.addEntry(entries.startColorField(Component.translatable("etude.config.outline_color"), config.outlineColor)
                .setDefaultValue(defaults.outlineColor)
                .setSaveConsumer(value -> config.outlineColor = value)
                .build());
        general.addEntry(entries.startIntSlider(Component.translatable("etude.config.outline_opacity"),
                        config.outlineOpacity, 0, 100)
                .setDefaultValue(defaults.outlineOpacity)
                .setSaveConsumer(value -> config.outlineOpacity = value)
                .build());
        general.addEntry(entries.startColorField(Component.translatable("etude.config.overlay_color"), config.overlayColor)
                .setDefaultValue(defaults.overlayColor)
                .setSaveConsumer(value -> config.overlayColor = value)
                .build());
        general.addEntry(entries.startIntSlider(Component.translatable("etude.config.overlay_opacity"),
                        config.overlayOpacity, 0, 100)
                .setDefaultValue(defaults.overlayOpacity)
                .setSaveConsumer(value -> config.overlayOpacity = value)
                .build());
        general.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.outline_rgb"), config.outlineRgb)
                .setDefaultValue(defaults.outlineRgb)
                .setSaveConsumer(value -> config.outlineRgb = value)
                .build());
        general.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.discord_rpc"), config.discordRpc)
                .setDefaultValue(defaults.discordRpc)
                .setSaveConsumer(value -> config.discordRpc = value)
                .build());
        general.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.show_server"), config.showServer)
                .setDefaultValue(defaults.showServer)
                .setSaveConsumer(value -> config.showServer = value)
                .build());
        general.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.show_username"), config.showUsername)
                .setDefaultValue(defaults.showUsername)
                .setSaveConsumer(value -> config.showUsername = value)
                .build());
        general.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.show_version"), config.showVersion)
                .setDefaultValue(defaults.showVersion)
                .setSaveConsumer(value -> config.showVersion = value)
                .build());
        general.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.show_loader"), config.showLoader)
                .setDefaultValue(defaults.showLoader)
                .setSaveConsumer(value -> config.showLoader = value)
                .build());
        general.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.fullbright"), config.fullbright)
                .setDefaultValue(defaults.fullbright)
                .setSaveConsumer(value -> config.fullbright = value)
                .build());
        general.addEntry(entries.startEnumSelector(Component.translatable("etude.config.fullbright_mode"),
                        EtudeConfig.FullbrightMode.class, config.fullbrightMode)
                .setDefaultValue(defaults.fullbrightMode)
                .setSaveConsumer(value -> config.fullbrightMode = value)
                .build());
        general.addEntry(entries.startEnumSelector(Component.translatable("etude.config.logo_style"),
                        EtudeConfig.LogoStyle.class, config.logoStyle)
                .setDefaultValue(defaults.logoStyle)
                .setSaveConsumer(value -> config.logoStyle = value)
                .build());
        general.addEntry(entries.startEnumSelector(Component.translatable("etude.config.gui_style"),
                        EtudeConfig.GuiStyle.class, config.guiStyle)
                .setDefaultValue(defaults.guiStyle)
                .setSaveConsumer(value -> config.guiStyle = value)
                .build());
        general.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.check_updates"), config.checkUpdates)
                .setDefaultValue(defaults.checkUpdates)
                .setSaveConsumer(value -> config.checkUpdates = value)
                .build());
        general.addEntry(entries.startEnumSelector(Component.translatable("etude.config.update_channel"),
                        EtudeConfig.UpdateChannel.class, config.updateChannel)
                .setDefaultValue(defaults.updateChannel)
                .setSaveConsumer(value -> config.updateChannel = value)
                .build());
        general.addEntry(entries.startStrField(Component.translatable("etude.config.update_url"), config.updateUrl)
                .setDefaultValue(defaults.updateUrl)
                .setSaveConsumer(value -> config.updateUrl = value)
                .build());

        ConfigCategory crosshair = builder.getOrCreateCategory(
                Component.translatable("etude.config.category.crosshair"));
        crosshair.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.crosshair"), config.crosshair)
                .setDefaultValue(defaults.crosshair)
                .setSaveConsumer(value -> config.crosshair = value)
                .build());
        crosshair.addEntry(entries.startIntSlider(Component.translatable("etude.config.crosshair_size"),
                        config.crosshairSize, 1, 15)
                .setDefaultValue(defaults.crosshairSize)
                .setSaveConsumer(value -> config.crosshairSize = value)
                .build());
        crosshair.addEntry(entries.startIntSlider(Component.translatable("etude.config.crosshair_gap"),
                        config.crosshairGap, 0, 10)
                .setDefaultValue(defaults.crosshairGap)
                .setSaveConsumer(value -> config.crosshairGap = value)
                .build());
        crosshair.addEntry(entries.startIntSlider(Component.translatable("etude.config.crosshair_thickness"),
                        config.crosshairThickness, 1, 5)
                .setDefaultValue(defaults.crosshairThickness)
                .setSaveConsumer(value -> config.crosshairThickness = value)
                .build());
        crosshair.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.crosshair_focus_color"),
                        config.crosshairFocusColor)
                .setDefaultValue(defaults.crosshairFocusColor)
                .setSaveConsumer(value -> config.crosshairFocusColor = value)
                .build());
        crosshair.addEntry(entries.startEnumSelector(Component.translatable("etude.config.crosshair_mode"),
                        EtudeConfig.CrosshairMode.class, config.crosshairMode)
                .setDefaultValue(defaults.crosshairMode)
                .setSaveConsumer(value -> config.crosshairMode = value)
                .build());
        crosshair.addEntry(entries.startColorField(Component.translatable("etude.config.crosshair_color"),
                        config.crosshairColor)
                .setDefaultValue(defaults.crosshairColor)
                .setSaveConsumer(value -> config.crosshairColor = value)
                .build());
        crosshair.addEntry(entries.startColorField(Component.translatable("etude.config.crosshair_enemy_color"),
                        config.crosshairEnemyColor)
                .setDefaultValue(defaults.crosshairEnemyColor)
                .setSaveConsumer(value -> config.crosshairEnemyColor = value)
                .build());
        crosshair.addEntry(entries.startColorField(Component.translatable("etude.config.crosshair_neutral_color"),
                        config.crosshairNeutralColor)
                .setDefaultValue(defaults.crosshairNeutralColor)
                .setSaveConsumer(value -> config.crosshairNeutralColor = value)
                .build());
        addModule(builder, entries, "keystrokes", config.keystrokes, defaults.keystrokes, category -> {
            category.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.show_cps"), config.showCps)
                    .setDefaultValue(defaults.showCps)
                    .setSaveConsumer(value -> config.showCps = value)
                    .build());
            category.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.show_mouse_buttons"), config.showMouseButtons)
                    .setDefaultValue(defaults.showMouseButtons)
                    .setSaveConsumer(value -> config.showMouseButtons = value)
                    .build());
            category.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.show_jump"), config.showJump)
                    .setDefaultValue(defaults.showJump)
                    .setSaveConsumer(value -> config.showJump = value)
                    .build());
        });
        addModule(builder, entries, "fps", config.fps, defaults.fps, null);
        addModule(builder, entries, "ping", config.ping, defaults.ping, null);
        addModule(builder, entries, "server_stats", config.serverStats, defaults.serverStats, null);
        addModule(builder, entries, "coords", config.coords, defaults.coords, null);
        addModule(builder, entries, "armor", config.armor, defaults.armor, null);
        addModule(builder, entries, "effects", config.effects, defaults.effects, null);

        ConfigCategory style = builder.getOrCreateCategory(Component.translatable("etude.config.category.style"));
        style.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.background"), config.background)
                .setDefaultValue(defaults.background)
                .setSaveConsumer(value -> config.background = value)
                .build());
        style.addEntry(entries.startIntSlider(Component.translatable("etude.config.background_opacity"), config.backgroundOpacity, 0, 100)
                .setDefaultValue(defaults.backgroundOpacity)
                .setSaveConsumer(value -> config.backgroundOpacity = value)
                .build());
        style.addEntry(entries.startColorField(Component.translatable("etude.config.text_color"), config.textColor)
                .setDefaultValue(defaults.textColor)
                .setSaveConsumer(value -> config.textColor = value & 0xFFFFFF)
                .build());
        style.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.text_shadow"), config.textShadow)
                .setDefaultValue(defaults.textShadow)
                .setSaveConsumer(value -> config.textShadow = value)
                .build());

        builder.setSavingRunnable(config::save);
        return builder.build();
    }

    private static void addModule(ConfigBuilder builder, ConfigEntryBuilder entries, String name,
            EtudeConfig.Module module, EtudeConfig.Module defaults, Consumer<ConfigCategory> extra) {
        ConfigCategory category = builder.getOrCreateCategory(
                Component.translatable("etude.config.category." + name));
        category.addEntry(entries.startBooleanToggle(Component.translatable("etude.config.enabled"), module.enabled)
                .setDefaultValue(defaults.enabled)
                .setSaveConsumer(value -> module.enabled = value)
                .build());
        category.addEntry(entries.startEnumSelector(Component.translatable("etude.config.anchor"), Anchor.class, module.anchor)
                .setDefaultValue(defaults.anchor)
                .setEnumNameProvider(value -> Component.translatable("etude.anchor." + value.name().toLowerCase()))
                .setSaveConsumer(value -> module.anchor = value)
                .build());
        category.addEntry(entries.startIntSlider(Component.translatable("etude.config.offset_x"), module.offsetX, -500, 500)
                .setDefaultValue(defaults.offsetX)
                .setSaveConsumer(value -> module.offsetX = value)
                .build());
        category.addEntry(entries.startIntSlider(Component.translatable("etude.config.offset_y"), module.offsetY, -500, 500)
                .setDefaultValue(defaults.offsetY)
                .setSaveConsumer(value -> module.offsetY = value)
                .build());
        category.addEntry(entries.startIntSlider(Component.translatable("etude.config.scale"), module.scale, 50, 200)
                .setDefaultValue(defaults.scale)
                .setSaveConsumer(value -> module.scale = value)
                .build());
        if (extra != null) {
            extra.accept(category);
        }
    }
}
