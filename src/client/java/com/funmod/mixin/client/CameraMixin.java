package com.funmod.mixin.client;

import com.funmod.features.Freecam;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    /** Фрикам: после обычной настройки камеры подменяем её позицию и поворот. */
    @Inject(method = "setup", at = @At("RETURN"), require = 0)
    private void funmod$setup(CallbackInfo ci) {
        if (!Freecam.active) return;
        Freecam.update(Minecraft.getInstance());
        this.setRotation(Freecam.yaw, Freecam.pitch);
        this.setPosition(Freecam.x, Freecam.y, Freecam.z);
    }

    /** Чтобы во фрикаме был виден твой персонаж. */
    @Inject(method = "isDetached", at = @At("HEAD"), cancellable = true, require = 0)
    private void funmod$detached(CallbackInfoReturnable<Boolean> cir) {
        if (Freecam.active) cir.setReturnValue(true);
    }
}
