package org.polyfrost.redaction.mixin.client;

//? if >=1.21.8 {
//~ if <26.1 'renderer.state.gui' -> 'gui.render.state'
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?} else
//import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;

//? if >=1.21.8 {
@Mixin(GuiRenderState.class)
//?} else
//@Mixin(Minecraft.class)
abstract class GuiRenderStateMixin_SingleBlur {
    //? if >=1.21.8 {
    @Shadow private int firstStratumAfterBlur;

    @Inject(method = "blurBeforeThisStratum", at = @At("HEAD"), cancellable = true)
    private void skipSecondBlur(CallbackInfo ci) {
        if (this.firstStratumAfterBlur != Integer.MAX_VALUE) ci.cancel();
    }
    //?}
}
