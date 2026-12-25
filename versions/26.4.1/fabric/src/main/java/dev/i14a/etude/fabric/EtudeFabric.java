package dev.i14a.etude.fabric;

import dev.i14a.etude.EtudeMod;
import net.fabricmc.api.ClientModInitializer;

public class EtudeFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EtudeMod.initClient();
    }
}
