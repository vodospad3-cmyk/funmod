package com.funmod.mixin.client;

import com.funmod.module.Features;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    /** Блеск (как у зачарованных) на любом предмете. */
    @Inject(method = "hasFoil", at = @At("HEAD"), cancellable = true, require = 0)
    private void funmod$foil(CallbackInfoReturnable<Boolean> cir) {
        if (Features.GLINT.isEnabled()) cir.setReturnValue(true);
    }
}
