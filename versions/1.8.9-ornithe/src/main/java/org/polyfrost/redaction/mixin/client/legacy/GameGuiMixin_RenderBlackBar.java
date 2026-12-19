package org.polyfrost.redaction.mixin.client.legacy;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.render.Window;
import net.minecraft.world.entity.player.Player;
import org.polyfrost.redaction.client.RedactionConfig;
import org.polyfrost.redaction.client.features.BlackBar;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GameGuiMixin_RenderBlackBar {
    @Shadow protected abstract void renderItemSlot(int slot, int x, int z, float tickDelta, Player player);

    @Shadow @Final private Minecraft minecraft;

    @WrapMethod(method = "renderHotbar")
    private void redaction$inline$renderBlackBar(Window window, float tickDelta, Operation<Void> original) {
        if (!BlackBar.isActive() || !(this.minecraft.getCameraEntity() instanceof Player player)) {
            original.call(window, tickDelta);
            return;
        }

        BlackBar.INSTANCE.render(player);
        GlStateManager.pushMatrix();
        GlStateManager.translatef(0f, BlackBar.contentOffset(), 0f);
        if (BlackBar.slotNumbersShown(true)) redaction$drawSlotNumbers(window, false);

        GlStateManager.enableDepthTest();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        Lighting.turnOnGui();

        int screenCenter = window.getWidth() / 2;
        int y = BlackBar.slotY(window.getHeight());
        for (int j = 0; j < 9; ++j) {
            renderItemSlot(j, BlackBar.slotX(screenCenter, j), y, tickDelta, player);
        }

        Lighting.turnOff();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();

        if (BlackBar.slotNumbersShown(false)) redaction$drawSlotNumbers(window, false);
        GlStateManager.popMatrix();
    }

    @Inject(method = "renderHotbar", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Lighting;turnOnGui()V"))
    private void redaction$renderSlotNumbersBehind(Window window, float tickDelta, CallbackInfo ci) {
        if (BlackBar.slotNumbersShown(true)) redaction$drawSlotNumbers(window, true);
    }

    @Inject(method = "renderHotbar", at = @At("TAIL"))
    private void redaction$renderSlotNumbersInFront(Window window, float tickDelta, CallbackInfo ci) {
        if (BlackBar.slotNumbersShown(false)) redaction$drawSlotNumbers(window, false);
    }

    @Unique
    private void redaction$drawSlotNumbers(Window window, boolean blendWasOn) {
        int screenCenter = window.getWidth() / 2;
        int y = BlackBar.slotY(window.getHeight());
        boolean invert = RedactionConfig.INSTANCE.getBlackbarInvertSlotNumbers();
        float scale = RedactionConfig.INSTANCE.getSlotNumberScale();
        float depth = RedactionConfig.INSTANCE.getSlotNumbersBehindItems() ? 0f : 300f;

        GlStateManager.disableDepthTest();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(invert ? 775 : 770, invert ? 769 : 771, 1, 0);
        for (int j = 0; j < 9; ++j) {
            String number = BlackBar.slotLabel(j);
            float[] placement = BlackBar.slotNumberPlacement(BlackBar.slotX(screenCenter, j), y, this.minecraft.font.width(number));
            GlStateManager.pushMatrix();
            GlStateManager.translatef(placement[0], placement[1], depth);
            GlStateManager.scalef(scale, scale, 1f);
            GlStateManager.translatef(placement[2], placement[3], 0f);
            this.minecraft.font.draw(number, 0, 0, RedactionConfig.INSTANCE.getBlackbarSlotNumberColor().getArgb(), RedactionConfig.INSTANCE.getSlotNumberShadow());
            GlStateManager.popMatrix();
        }
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        if (!blendWasOn) GlStateManager.disableBlend();
        GlStateManager.enableDepthTest();
    }
}
