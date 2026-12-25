package org.polyfrost.redaction.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.polyfrost.redaction.client.features.particles.ParticleManager;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = Screen.class, priority = 900)
abstract class ScreenMixin_DrawSnow {
    //~ if <26.1 'extract' -> 'render' {
    @WrapMethod(method = "extractTransparentBackground")
    private void redaction$inline$drawSnowAroundDim(GuiGraphicsExtractor graphics, Operation<Void> original) {
        ParticleManager.drawAtDim(graphics, (Screen) (Object) this, false);
        original.call(graphics);
        ParticleManager.drawAtDim(graphics, (Screen) (Object) this, true);
    }

    @WrapMethod(method = "extractMenuBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V")
    private void redaction$inline$drawSnowAroundMenuDim(GuiGraphicsExtractor graphics, Operation<Void> original) {
        ParticleManager.drawAtDim(graphics, (Screen) (Object) this, false);
        original.call(graphics);
        ParticleManager.drawAtDim(graphics, (Screen) (Object) this, true);
    }
    //~}
}
