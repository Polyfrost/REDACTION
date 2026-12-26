package org.polyfrost.redaction.mixin.client.legacy;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.polyfrost.redaction.client.features.particles.ParticleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class ScreenMixin_RenderParticles {
    @Inject(method = "render", at = @At("HEAD"))
    private void redaction$renderParticles(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        ParticleManager.renderParticlesLegacy((Screen) (Object) this);
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderBackground()V", shift = At.Shift.AFTER))
    private void redaction$renderParticlesAboveDim(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        ParticleManager.renderParticlesLegacyAboveDim();
    }
}
