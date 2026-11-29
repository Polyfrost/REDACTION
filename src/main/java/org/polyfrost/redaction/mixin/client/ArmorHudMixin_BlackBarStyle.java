package org.polyfrost.redaction.mixin.client;

//? if >=1.21.8 {
import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.polyfrost.redaction.client.features.BlackBar;
import org.spongepowered.asm.mixin.injection.At;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "ru.berdinskiybear.armorhud.ArmorHudRenderer")
abstract class ArmorHudMixin_BlackBarStyle {
    //? if >=1.21.8 {
    @WrapWithCondition(method = "*", remap = false, require = 0, at = @At(
            value = "INVOKE",
            //~ if <26.3 'renderpearl/api/pipeline' -> 'blaze3d/pipeline'
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIIII)V",
            remap = true
    ))
    private static boolean redaction$restyleFrame(
            GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite,
            int spriteWidth, int spriteHeight, int textureX, int textureY, int x, int y, int width, int height, int color
    ) {
        if (!BlackBar.restylesFrame(sprite)) return true;
        BlackBar.drawFrame(graphics, x, y, width, height, (color >>> 24) / 255f);
        return false;
    }
    //?}
}
