package com.funmod.mixin.client;

import com.funmod.features.Freecam;
import com.funmod.features.HandPos;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void funmod$hand(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand,
                             float swingProgress, ItemStack stack, float equipProgress, PoseStack pose,
                             MultiBufferSource buffer, int light, CallbackInfo ci) {
        if (Freecam.active) {
            ci.cancel(); // во фрикаме руки не показываем
            return;
        }
        HandPos.apply(player, hand, pose);
    }
}
