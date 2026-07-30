package com.smartstreamlabs.sbwpersistentwrecks.forge;

import com.smartstreamlabs.sbwpersistentwrecks.SbwpwCommands;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwConstants;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwPlatform;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwVehicleHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(SbwpwConstants.MOD_ID)
public final class SbwpwForge {
    public SbwpwForge() {
        SbwpwPlatform.setConfig(ForgeSbwpwConfig.INSTANCE);
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeSbwpwItems.register(modBus);
        ForgeSbwpwParticles.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ForgeSbwpwConfig.SPEC, "sbwpersistentwrecks-server.toml");
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ForgeSbwpwClientExtensions.registerConfigScreen();
        }
        MinecraftForge.EVENT_BUS.addListener(SbwpwForge::registerCommands);
        MinecraftForge.EVENT_BUS.addListener(SbwpwForge::onLevelTick);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, ForgeSbwpwItems::onEntityInteract);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, ForgeSbwpwItems::onAttackEntity);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, ForgeSbwpwItems::onRightClickItem);
    }

    private static void registerCommands(RegisterCommandsEvent event) {
        SbwpwCommands.register(event.getDispatcher());
    }

    private static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level) {
            SbwpwVehicleHooks.onServerLevelTick(level);
        }
    }
}
