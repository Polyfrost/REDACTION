package org.polyfrost.redaction.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.polyfrost.redaction.client.features.particles.ParticleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class ScreenMixin_DrawSnow {
    //~ if <26.1 'extract' -> 'render' {
    @Inject(method = "extractTransparentBackground", at = @At("HEAD"))
    private void redaction$drawSnowBelowDim(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ParticleManager.drawAtDim(graphics, (Screen) (Object) this, false);
    }

    @Inject(method = "extractTransparentBackground", at = @At("TAIL"))
    private void redaction$drawSnowAboveDim(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ParticleManager.drawAtDim(graphics, (Screen) (Object) this, true);
    }

    @Inject(method = "extractMenuBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At("HEAD"))
    private void redaction$drawSnowBelowMenuDim(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ParticleManager.drawAtDim(graphics, (Screen) (Object) this, false);
    }

    @Inject(method = "extractMenuBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At("TAIL"))
    private void redaction$drawSnowAboveMenuDim(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ParticleManager.drawAtDim(graphics, (Screen) (Object) this, true);
    }
    //~}
}
