package org.polyfrost.redaction.mixin.client.accessor;

//? if >=1.21.8 {
//~ if <26.1 'renderer.state.gui' -> 'gui.render.state'
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.gen.Accessor;
//?} else
//import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;

//? if >=1.21.8 {
@Mixin(GuiRenderState.class)
//?} else
//@Mixin(Minecraft.class)
public interface GuiRenderStateAccessor {
    //? if >=1.21.8 {
    @Accessor("firstStratumAfterBlur")
    int redaction$getFirstStratumAfterBlur();
    //?}
}
