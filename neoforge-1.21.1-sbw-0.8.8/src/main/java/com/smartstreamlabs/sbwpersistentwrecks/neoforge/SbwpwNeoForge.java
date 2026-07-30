package com.smartstreamlabs.sbwpersistentwrecks.neoforge;

import com.smartstreamlabs.sbwpersistentwrecks.SbwpwCommands;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwConstants;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwPlatform;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwVehicleHooks;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@Mod(SbwpwConstants.MOD_ID)
public final class SbwpwNeoForge {
    public SbwpwNeoForge(IEventBus modBus, ModContainer modContainer) {
        SbwpwPlatform.setConfig(NeoForgeSbwpwConfig.INSTANCE);
        NeoForgeSbwpwItems.register(modBus);
        NeoForgeSbwpwParticles.register(modBus);
        modContainer.registerConfig(ModConfig.Type.SERVER, NeoForgeSbwpwConfig.SPEC, "sbwpersistentwrecks-server.toml");
        if (FMLEnvironment.dist == Dist.CLIENT) {
            NeoForgeSbwpwClientExtensions.registerConfigScreen(modContainer);
        }
        NeoForge.EVENT_BUS.addListener(SbwpwNeoForge::registerCommands);
        NeoForge.EVENT_BUS.addListener(SbwpwNeoForge::onLevelTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, NeoForgeSbwpwItems::onEntityInteract);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, NeoForgeSbwpwItems::onAttackEntity);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, NeoForgeSbwpwItems::onRightClickItem);
    }

    private static void registerCommands(RegisterCommandsEvent event) {
        SbwpwCommands.register(event.getDispatcher());
    }

    private static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            SbwpwVehicleHooks.onServerLevelTick(level);
        }
    }
}
