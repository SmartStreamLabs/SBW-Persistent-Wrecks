package com.smartstreamlabs.sbwpersistentwrecks.fabric;

import com.smartstreamlabs.sbwpersistentwrecks.SbwpwCommands;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwConstants;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwPlatform;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwVehicleHooks;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.neoforged.fml.config.ModConfig;

public final class SbwpwFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        SbwpwPlatform.setConfig(FabricSbwpwConfig.INSTANCE);
        FabricSbwpwItems.register();
        FabricSbwpwParticles.register();
        NeoForgeConfigRegistry.INSTANCE.register(
                SbwpwConstants.MOD_ID,
                ModConfig.Type.SERVER,
                FabricSbwpwConfig.SPEC,
                "sbwpersistentwrecks-server.toml");

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> SbwpwCommands.register(dispatcher));
        ServerTickEvents.END_WORLD_TICK.register(SbwpwVehicleHooks::onServerLevelTick);
    }
}
