package org.polyfrost.redaction.mixin.client;

//? if >=1.21.11 {
import com.mojang.blaze3d.buffers.Std140Builder;
//?}
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
//? if >=1.21.11 {
//~ if <26.3 'renderpearl.api' -> 'blaze3d' {
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
//~}
//?} else
//import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Vector3f;
//? if >=1.21.11
import org.lwjgl.system.MemoryStack;
import org.polyfrost.redaction.client.RedactionConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin_DisableHandShading {
    // Vanilla shaders light a face with min(1, 0.4 + 0.6 * (max(0, light0 . normal) + max(0, light1 . normal))).
    // Two opposite, very long directions reach that cap for every unit normal, so no face is shaded.
    // The uneven components keep byte-packed normals from being perpendicular to them.
    @Unique private static final Vector3f UNSHADED_LIGHT_0 = new Vector3f(318470F, 531290F, 785070F);
    @Unique private static final Vector3f UNSHADED_LIGHT_1 = UNSHADED_LIGHT_0.negate(new Vector3f());

    //? if >=1.21.11 {
    @Unique private GpuBuffer unshadedLights;
    @Unique private GpuBufferSlice previousLights;
    //?} else
    //@Unique private boolean handUnshaded;

    // The model view stack is fetched before the hand is drawn, and on 1.21.11 and 26.1 after leftover world geometry is flushed
    @Inject(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;getModelViewStack()Lorg/joml/Matrix4fStack;"))
    private void removeHandShading(CallbackInfo ci) {
        if (!RedactionConfig.INSTANCE.getModEnabled() || !RedactionConfig.INSTANCE.getDisableHandLighting()) return;

        //? if >=1.21.11 {
        if (unshadedLights == null) {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                unshadedLights = RenderSystem.getDevice().createBuffer(
                    () -> "REDACTION unshaded hand lights",
                    GpuBuffer.USAGE_UNIFORM,
                    Std140Builder.onStack(stack, Lighting.UBO_SIZE).putVec3(UNSHADED_LIGHT_0).putVec3(UNSHADED_LIGHT_1).get()
                );
            }
        }

        previousLights = RenderSystem.getShaderLights();
        RenderSystem.setShaderLights(unshadedLights.slice());
        //?} else {
        /*handUnshaded = true;
        RenderSystem.setShaderLights(UNSHADED_LIGHT_0, UNSHADED_LIGHT_1);
        *///?}
    }

    @Inject(method = "renderItemInHand", at = @At("RETURN"))
    private void restoreShading(CallbackInfo ci) {
        //? if >=1.21.11 {
        if (previousLights == null) return;

        RenderSystem.setShaderLights(previousLights);
        previousLights = null;
        //?} else {
        /*if (!handUnshaded) return;

        handUnshaded = false;
        if (Minecraft.getInstance().level.effects().constantAmbientLight()) {
            Lighting.setupNetherLevel();
        } else {
            Lighting.setupLevel();
        }
        *///?}
    }

    //? if >=1.21.11 {
    @Inject(method = "close", at = @At("HEAD"))
    private void closeUnshadedLights(CallbackInfo ci) {
        if (unshadedLights != null) unshadedLights.close();
    }
    //?}
}
