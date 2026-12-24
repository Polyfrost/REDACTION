package org.polyfrost.redaction.mixin.client.legacy;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.render.ItemInHandRenderer;
import org.polyfrost.redaction.client.RedactionConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin_DisableHandLighting {
    @WrapWithCondition(method = "rotate", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/Lighting;turnOn()V"))
    private boolean skipItemLighting() {
        return !redaction$isEnabled();
    }

    @Unique
    private static boolean redaction$isEnabled() {
        return RedactionConfig.INSTANCE.getModEnabled() && RedactionConfig.INSTANCE.getDisableHandLighting();
    }
}
