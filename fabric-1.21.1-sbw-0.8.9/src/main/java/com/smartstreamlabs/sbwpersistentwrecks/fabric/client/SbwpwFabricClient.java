package com.smartstreamlabs.sbwpersistentwrecks.fabric.client;

import net.fabricmc.api.ClientModInitializer;

public final class SbwpwFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricSbwpwClientExtensions.registerParticleProviders();
    }
}
