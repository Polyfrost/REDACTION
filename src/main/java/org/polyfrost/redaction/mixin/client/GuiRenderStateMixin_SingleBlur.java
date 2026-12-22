package org.polyfrost.redaction.mixin.client;

//? if >=1.21.8 {
//~ if <26.1 'renderer.state.gui' -> 'gui.render.state'
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// PolyCompose adds its blur merging through a mixin plugin, which at the same priority would run after this
@Mixin(value = GuiRenderState.class, priority = 1100)
abstract class GuiRenderStateMixin_SingleBlur {
    @Shadow
    private int firstStratumAfterBlur;

    @Inject(method = "blurBeforeThisStratum", at = @At("HEAD"), cancellable = true)
    private void redaction$skipSecondBlur(CallbackInfo ci) {
        if (this.firstStratumAfterBlur != Integer.MAX_VALUE) ci.cancel();
    }
}
//?}
