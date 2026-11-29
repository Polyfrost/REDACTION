package org.polyfrost.redaction.mixin.client.legacy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import org.polyfrost.redaction.client.RedactionConfig;
import org.polyfrost.redaction.client.features.BlackBar;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameGui.class)
public abstract class GameGuiMixin_RenderBlackBar {
    @Shadow protected abstract void renderItemSlot(int slot, int x, int z, float tickDelta, PlayerEntity player);

    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void renderBlackBar(Window window, float tickDelta, CallbackInfo ci) {
        if (BlackBar.isActive()) {
            Entity camera = this.minecraft.getCamera();
            if (!(camera instanceof PlayerEntity)) return;
            PlayerEntity player = (PlayerEntity) camera;
            ci.cancel();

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
    }

    @Inject(method = "renderHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/Lighting;turnOnGui()V"))
    private void renderSlotNumbersBehind(Window window, float tickDelta, CallbackInfo ci) {
        if (BlackBar.slotNumbersShown(true)) redaction$drawSlotNumbers(window, true);
    }

    @Inject(method = "renderHotbar", at = @At("TAIL"))
    private void renderSlotNumbersInFront(Window window, float tickDelta, CallbackInfo ci) {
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
            float[] placement = BlackBar.slotNumberPlacement(BlackBar.slotX(screenCenter, j), y, this.minecraft.textRenderer.getWidth(number));
            GlStateManager.pushMatrix();
            GlStateManager.translatef(placement[0], placement[1], depth);
            GlStateManager.scalef(scale, scale, 1f);
            GlStateManager.translatef(placement[2], placement[3], 0f);
            this.minecraft.textRenderer.draw(number, 0, 0, RedactionConfig.INSTANCE.getBlackbarSlotNumberColor().getArgb(), RedactionConfig.INSTANCE.getSlotNumberShadow());
            GlStateManager.popMatrix();
        }
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        if (!blendWasOn) GlStateManager.disableBlend();
        GlStateManager.enableDepthTest();
    }
}
