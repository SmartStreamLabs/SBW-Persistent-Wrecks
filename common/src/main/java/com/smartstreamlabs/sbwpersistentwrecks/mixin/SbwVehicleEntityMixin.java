package com.smartstreamlabs.sbwpersistentwrecks.mixin;

import com.smartstreamlabs.sbwpersistentwrecks.SbwpwVehicleHooks;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Group;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity")
public abstract class SbwVehicleEntityMixin {
    public boolean shouldBeSaved() {
        return true;
    }

    public boolean shouldBeSavedAsPassenger() {
        return true;
    }

    @Inject(method = {"baseTick", "m_6075_"}, at = @At("HEAD"), require = 1, remap = false)
    private void sbwpw$markOriginalWreck(CallbackInfo ci) {
        SbwpwVehicleHooks.onVehicleBaseTickHead((Entity) (Object) this);
    }

    @Inject(method = "lowHealthWarning", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void sbwpw$suppressSbwWreckSmoke(CallbackInfo ci) {
        if (SbwpwVehicleHooks.shouldSuppressSbwLowHealthSmoke((Entity) (Object) this)) {
            ci.cancel();
        }
    }

    @Group(name = "sbwpw$completedWreckDiscard", min = 1, max = 2)
    @Inject(
            method = "baseTick",
            at = @At(value = "INVOKE", target = "Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;discard()V"),
            cancellable = true,
            require = 0,
            remap = false)
    private void sbwpw$keepCompletedWreckNamedVehicleOwner(CallbackInfo ci) {
        sbwpw$cancelCompletedWreckRemoval(ci);
    }

    @Group(name = "sbwpw$completedWreckDiscard", min = 1, max = 2)
    @Inject(
            method = "baseTick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;discard()V"),
            cancellable = true,
            require = 0,
            remap = false)
    private void sbwpw$keepCompletedWreckNamedEntityOwner(CallbackInfo ci) {
        sbwpw$cancelCompletedWreckRemoval(ci);
    }

    @Group(name = "sbwpw$completedWreckDiscard", min = 1, max = 2)
    @Inject(
            method = "m_6075_",
            at = @At(value = "INVOKE", target = "Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;m_146870_()V"),
            cancellable = true,
            require = 0,
            remap = false)
    private void sbwpw$keepCompletedWreckSrgVehicleOwner(CallbackInfo ci) {
        sbwpw$cancelCompletedWreckRemoval(ci);
    }

    @Group(name = "sbwpw$completedWreckDiscard", min = 1, max = 2)
    @Inject(
            method = "m_6075_",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;m_146870_()V"),
            cancellable = true,
            require = 0,
            remap = false)
    private void sbwpw$keepCompletedWreckSrgEntityOwner(CallbackInfo ci) {
        sbwpw$cancelCompletedWreckRemoval(ci);
    }

    private void sbwpw$cancelCompletedWreckRemoval(CallbackInfo ci) {
        if (SbwpwVehicleHooks.onCompletedWreckRemoval((Entity) (Object) this)) {
            ci.cancel();
        }
    }
}
