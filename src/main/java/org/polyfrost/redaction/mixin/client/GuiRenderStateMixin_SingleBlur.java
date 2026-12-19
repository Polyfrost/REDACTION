package org.polyfrost.redaction.mixin.client;

//? if >=1.21.8 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//~ if <26.1 'renderer.state.gui' -> 'gui.render.state'
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GuiRenderState.class)
abstract class GuiRenderStateMixin_SingleBlur {
    @Shadow
    private int firstStratumAfterBlur;

    @WrapMethod(method = "blurBeforeThisStratum")
    private void redaction$inline$skipSecondBlur(Operation<Void> original) {
        if (this.firstStratumAfterBlur == Integer.MAX_VALUE) original.call();
    }
}
//?}
