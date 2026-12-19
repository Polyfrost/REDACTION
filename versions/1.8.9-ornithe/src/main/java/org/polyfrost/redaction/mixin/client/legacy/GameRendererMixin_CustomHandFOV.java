package org.polyfrost.redaction.mixin.client.legacy;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.lwjgl.util.glu.Project;
import org.objectweb.asm.Opcodes;
import org.polyfrost.redaction.client.RedactionConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin_CustomHandFOV {
    @Shadow protected abstract float getFov(float partialTicks, boolean useFOVSetting);

    @Shadow private float renderDistance;
    @Shadow private Minecraft minecraft;
    @Unique private boolean redaction$overrideHandFov = false;

    @Inject(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;loadIdentity()V", shift = At.Shift.AFTER, ordinal = 0))
    private void redaction$modifyFov(float partialTicks, int xOffset, CallbackInfo ci) {
        redaction$overrideHandFov = true;
    }

    @Inject(method = "renderItemInHand", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;perspective:I", opcode = Opcodes.GETFIELD, ordinal = 1))
    private void redaction$resetFOV(float partialTicks, int xOffset, CallbackInfo ci) {
        if (!redaction$customFov()) return;
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        if (this.minecraft.options.anaglyph) {
            GlStateManager.translatef((float) -(xOffset * 2 - 1) * 0.07F, 0.0F, 0.0F);
        }
        Project.gluPerspective(getFov(partialTicks, false), (float)this.minecraft.width / (float)this.minecraft.height, 0.05F, this.renderDistance * 2.0F);
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        if (this.minecraft.options.anaglyph) {
            GlStateManager.translatef((float)(xOffset * 2 - 1) * 0.1F, 0.0F, 0.0F);
        }
    }

    @ModifyExpressionValue(method = "getFov", at = @At(value = "CONSTANT", args = "floatValue=70.0F", ordinal = 0))
    private float redaction$modifyFOV(float constant) {
        if (redaction$overrideHandFov) {
            redaction$overrideHandFov = false;
            if (redaction$customFov()) return RedactionConfig.INSTANCE.getClampedHandFOV();
        }
        return constant;
    }

    @Unique
    private static boolean redaction$customFov() {
        return RedactionConfig.INSTANCE.getModEnabled() && RedactionConfig.INSTANCE.getCustomHandFOV();
    }
}
