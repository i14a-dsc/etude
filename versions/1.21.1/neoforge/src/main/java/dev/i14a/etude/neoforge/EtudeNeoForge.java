package dev.i14a.etude.neoforge;

import dev.i14a.etude.EtudeConfigScreen;
import dev.i14a.etude.EtudeMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = EtudeMod.MOD_ID, dist = Dist.CLIENT)
public class EtudeNeoForge {
    public EtudeNeoForge(ModContainer container) {
        EtudeMod.initClient();
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (minecraft, parent) -> dev.i14a.etude.VersionShim.openConfig(parent));
    }
}
