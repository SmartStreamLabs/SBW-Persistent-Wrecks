package com.smartstreamlabs.sbwpersistentwrecks.mixin;

import com.smartstreamlabs.sbwpersistentwrecks.SbwpwVehicleHooks;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Group;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity")
public abstract class SbwTurretWreckEntityMixin {
    public boolean shouldBeSaved() {
        return true;
    }

    public boolean shouldBeSavedAsPassenger() {
        return true;
    }

    @Inject(method = {"baseTick", "m_6075_"}, at = @At("HEAD"), cancellable = true, require = 1, remap = false)
    private void sbwpw$keepDetachedPartManaged(CallbackInfo ci) {
        if (SbwpwVehicleHooks.onDetachedPartBaseTickHead((Entity) (Object) this)) {
            ci.cancel();
        }
    }

    @Group(name = "sbwpw$detachedPartDiscard", min = 1, max = 4)
    @Inject(
            method = "baseTick",
            at = @At(value = "INVOKE", target = "Lcom/atsuishio/superbwarfare/entity/vehicle/TurretWreckEntity;discard()V"),
            cancellable = true,
            require = 0,
            remap = false)
    private void sbwpw$keepDetachedPartNamedOwner(CallbackInfo ci) {
        sbwpw$cancelDetachedPartRemoval(ci);
    }

    @Group(name = "sbwpw$detachedPartDiscard", min = 1, max = 4)
    @Inject(
            method = "baseTick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;discard()V"),
            cancellable = true,
            require = 0,
            remap = false)
    private void sbwpw$keepDetachedPartNamedEntityOwner(CallbackInfo ci) {
        sbwpw$cancelDetachedPartRemoval(ci);
    }

    @Group(name = "sbwpw$detachedPartDiscard", min = 1, max = 4)
    @Inject(
            method = "m_6075_",
            at = @At(value = "INVOKE", target = "Lcom/atsuishio/superbwarfare/entity/vehicle/TurretWreckEntity;m_146870_()V"),
            cancellable = true,
            require = 0,
            remap = false)
    private void sbwpw$keepDetachedPartSrgOwner(CallbackInfo ci) {
        sbwpw$cancelDetachedPartRemoval(ci);
    }

    @Group(name = "sbwpw$detachedPartDiscard", min = 1, max = 4)
    @Inject(
            method = "m_6075_",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;m_146870_()V"),
            cancellable = true,
            require = 0,
            remap = false)
    private void sbwpw$keepDetachedPartSrgEntityOwner(CallbackInfo ci) {
        sbwpw$cancelDetachedPartRemoval(ci);
    }

    private void sbwpw$cancelDetachedPartRemoval(CallbackInfo ci) {
        if (SbwpwVehicleHooks.onDetachedPartRemoval((Entity) (Object) this)) {
            ci.cancel();
        }
    }
}
