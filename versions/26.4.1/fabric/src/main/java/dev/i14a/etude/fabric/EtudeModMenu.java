package dev.i14a.etude.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.i14a.etude.EtudeConfigScreen;

public class EtudeModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return EtudeConfigScreen::create;
    }
}
