package org.polyfrost.redaction.mixin.client;

//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} elif >=1.21.8 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
*///?}
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
//? if <26.4
//import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//~ if <26.2 'Hud' -> 'Gui'
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;
import org.polyfrost.redaction.client.features.BlackBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//~ if <26.2 'Hud' -> 'Gui'
@Mixin(Hud.class)
abstract class HudMixin_RenderBlackBar {
    @Shadow
    protected abstract @Nullable Player getCameraPlayer();

    @Unique
    private boolean redaction$slotNumbersDrawn;

    //~ if <26.1 'extract' -> 'render' {
    @Inject(method = "extractItemHotbar", at = @At("HEAD"))
    private void redaction$drawBlackBar(GuiGraphicsExtractor graphics/*? if <26.4 {*//*, DeltaTracker deltaTracker*//*?}*/, CallbackInfo ci) {
        redaction$slotNumbersDrawn = false;
        Player player = this.getCameraPlayer();
        if (player != null && BlackBar.isActive()) BlackBar.drawBlackBar(graphics, player);
        BlackBar.beginContentOffset(graphics);
    }

    @Inject(method = "extractItemHotbar", at = @At(
            value = "INVOKE",
            //? if >=26.4 {
            target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V",
            //?} else {
            /*//~ if <26.2 'Hud;' -> 'Gui;'
            target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V",
            *///?}
            ordinal = 0
    ))
    private void redaction$drawSlotNumbersBehind(GuiGraphicsExtractor graphics/*? if <26.4 {*//*, DeltaTracker deltaTracker*//*?}*/, CallbackInfo ci) {
        if (redaction$slotNumbersDrawn || !BlackBar.slotNumbersShown(true)) return;
        redaction$slotNumbersDrawn = true;
        BlackBar.drawSlotNumbers(graphics);
    }

    @Inject(method = "extractItemHotbar", at = @At("RETURN"))
    private void redaction$drawSlotNumbersInFront(GuiGraphicsExtractor graphics/*? if <26.4 {*//*, DeltaTracker deltaTracker*//*?}*/, CallbackInfo ci) {
        if (this.getCameraPlayer() != null && BlackBar.slotNumbersShown(false)) BlackBar.drawSlotNumbers(graphics);
        BlackBar.endContentOffset(graphics);
    }
    //~}

    // outside the block above, whose reverse would turn renderpearl into extractpearl
    //? if >=1.21.8 {
    //~ if <26.1 'extract' -> 'render'
    @WrapWithCondition(method = "extractItemHotbar", at = @At(
            value = "INVOKE",
            //? if >=26.4 {
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
            //?} else {
            /*//~ if <26.3 'renderpearl/api/pipeline' -> 'blaze3d/pipeline'
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
            *///?}
    ))
    //~ if >=26.4 'RenderPipeline' -> 'GuiPipeline'
    private boolean redaction$skipReplacedSprite(GuiGraphicsExtractor graphics, GuiPipeline pipeline, Identifier sprite, int x, int y, int width, int height) {
        return !BlackBar.replacesSprite(sprite);
    }
    //?} else {
    /*//~ if <26.1 'extract' -> 'render'
    @WrapWithCondition(method = "extractItemHotbar", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/resources/Identifier;IIII)V"
    ))
    private boolean redaction$skipReplacedSprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        return !BlackBar.replacesSprite(sprite);
    }
    *///?}
}
