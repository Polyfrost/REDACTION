package org.polyfrost.redaction.client.features.particles

//? if >=26.2 {
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
//?} else if >1.8.9
//import com.mojang.blaze3d.vertex.VertexFormat

//? if >=26.3 {
import org.lwjgl.sdl.SDLMouse
import java.nio.FloatBuffer
//?} else if >1.8.9
//import org.lwjgl.glfw.GLFW

//? if >=1.21.8 {
import org.joml.Matrix3x2f
import org.polyfrost.redaction.client.features.particles.render.ParticleRenderState
import org.polyfrost.redaction.mixin.client.accessor.GuiRenderStateAccessor
//?} else if >1.8.9
//import net.minecraft.client.renderer.rendertype.RenderType

//? if >=26.4 {
import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.renderer.BindGroupLayouts
//?}

//? if >=1.21.5 {
import com.mojang.blaze3d.pipeline.RenderPipeline
//~ if >=26.4 'renderer.RenderPipelines' -> 'renderer.pipeline.RenderPipelines'
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.resources.Identifier
import org.polyfrost.redaction.RedactionConstants
//?} else if >1.8.9
//import net.minecraft.client.renderer.RenderStateShard

//? if >1.8.9 {
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import java.lang.ref.WeakReference
//?} else {
/*import net.minecraft.client.render.platform.GlStateManager
import net.minecraft.client.render.vertex.DefaultVertexFormat
import net.minecraft.client.render.vertex.Tesselator
import net.minecraft.client.gui.GuiElement
import net.minecraft.client.gui.screen.game.inventory.InventoryMenuScreen
import org.lwjgl.input.Mouse
import org.lwjgl.opengl.Display
*///?}
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.platform.ConfigPreview
import org.polyfrost.oneconfig.utils.v1.dsl.mc
import org.polyfrost.redaction.client.RedactionConfig
import org.polyfrost.redaction.client.features.FrameEase
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.random.Random

object ParticleManager {
    private val currentParticles = mutableListOf<Particle>()
    private var lastWidth = -1
    private var lastHeight = -1

    private val frameTimer = FrameEase()
    private var smoothMouseX = Double.NaN
    private var smoothMouseY = Double.NaN
    private var parallaxAmount = 0f

    private const val REOPEN_GAP = 0.25f
    private var openProgress = 0f

    val appearScale: Float get() = if (RedactionConfig.snowGrowIn) openProgress else 1f
    val appearAlpha: Float get() = if (RedactionConfig.snowFadeIn) openProgress else 1f

    //? if >=26.4 {
    // 26.4 removed vanilla's GUI snippet, so this mirrors the shared part of RenderPipelines.gui
    private val GUI_SNIPPET by lazy {
        RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
            .buildSnippet()
    }

    private fun guiPipeline(pipeline: RenderPipeline) = GuiPipeline.of { pipeline }
    //?}

    //? if >=1.21.5 {
    private val PARTICLE_PIPELINE by lazy {
        //~ if >=26.4 'RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)' -> 'guiPipeline(RenderPipeline.builder(GUI_SNIPPET)'
        guiPipeline(RenderPipeline.builder(GUI_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(RedactionConstants.ID, "particles"))
            //? if >=26.2 {
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            //?} else
            //.withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLES)
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .build())
    }

    private val PARTICLE_CONNECTION_PIPELINE by lazy {
        //~ if >=26.4 'RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)' -> 'guiPipeline(RenderPipeline.builder(GUI_SNIPPET)'
        guiPipeline(RenderPipeline.builder(GUI_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(RedactionConstants.ID, "particle_connections"))
            //? if >=26.2 {
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            //?} else
            //.withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS)
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .withCull(false)
            .build())
    }
    //?}

    //? if >1.8.9 && <1.21.8 {
    /*private val PARTICLE by lazy {
        RenderType.create(
            "redaction_particles",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.TRIANGLES,
            1536,
            RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_GUI_SHADER)
                .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                .createCompositeState(false)
        )
    }

    private val PARTICLE_CONNECTIONS by lazy {
        RenderType.create(
            "redaction_particle_connections",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            1536,
            RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_GUI_SHADER)
                .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                .setCullState(RenderStateShard.NO_CULL)
                .createCompositeState(false)
        )
    }
    *///?}

    fun initialize() {
        //? if >1.8.9 {
        ScreenEvents.BEFORE_INIT.register { _, screen, _, _ ->
            //~ if <26.1 'beforeExtract' -> 'beforeRender'
            ScreenEvents.beforeExtract(screen).register { _, graphics/*? if <26.4 {*//*, _, _, _*//*?}*/ ->
                renderParticles(graphics, screen)
            }
        }
        //?}
    }

    fun replayOpening() {
        openProgress = 0f
    }

    private fun updateParticles(width: Int, height: Int, margin: Float) {
        currentParticles.clear()
        repeat(targetCount(width, height, margin)) {
            currentParticles += Particle(
                initialX = Random.nextFloat() * (width + margin * 2) - margin,
                initialY = Random.nextFloat() * (height + margin * 2) - margin
            )
        }

        lastWidth = width
        lastHeight = height
    }

    private fun margin(): Float {
        var margin = 8f + lineReach()
        if (RedactionConfig.snowParallax) margin += RedactionConfig.parallaxStrength
        return margin
    }

    private fun lineReach(): Float = when {
        !RedactionConfig.connectSnow -> 0f
        RedactionConfig.lineMode == RedactionConfig.LINES_TO_CURSOR -> RedactionConfig.mouseRange
        else -> RedactionConfig.lineDistance
    }

    private fun targetCount(width: Int, height: Int, margin: Float): Int =
        (RedactionConfig.particles * (width + margin * 2) * (height + margin * 2) / (width * height)).roundToInt()

    private fun updateAll(mouseX: Double, mouseY: Double, width: Int, height: Int, screenChanged: Boolean?) {
        val margin = margin()
        if (currentParticles.size != targetCount(width, height, margin) || lastWidth != width || lastHeight != height) {
            updateParticles(width, height, margin)
        }

        val seconds = frameTimer.tick()
        if (screenChanged ?: (seconds > REOPEN_GAP)) {
            openProgress = 0f
        } else {
            openProgress += (1f - openProgress) * FrameEase.factor(seconds, RedactionConfig.openAnimationSpeed)
        }
        val frames = (seconds * 60f).coerceAtMost(5f)

        val ease = FrameEase.factor(seconds, RedactionConfig.parallaxSpeed)
        if (smoothMouseX.isNaN()) {
            smoothMouseX = mouseX
            smoothMouseY = mouseY
        }
        smoothMouseX += (mouseX - smoothMouseX) * ease
        smoothMouseY += (mouseY - smoothMouseY) * ease
        parallaxAmount += ((if (RedactionConfig.snowParallax) 1f else 0f) - parallaxAmount) * ease

        val strength = RedactionConfig.parallaxStrength * parallaxAmount
        val parallaxX = ((width / 2.0 - smoothMouseX) / (width / 2.0)).toFloat() * strength
        val parallaxY = ((height / 2.0 - smoothMouseY) / (height / 2.0)).toFloat() * strength
        val mx = smoothMouseX.toFloat()
        val my = smoothMouseY.toFloat()

        val repel = when {
            !RedactionConfig.snowRepel -> 0f
            mouseButtonDown(1) -> -1f
            !RedactionConfig.repelOnClick || mouseButtonDown(0) -> 1f
            else -> 0f
        }
        val realMouseX = mouseX.toFloat()
        val realMouseY = mouseY.toFloat()

        for (particle in currentParticles) {
            if (repel != 0f) {
                val dx = particle.x - realMouseX
                val dy = particle.y - realMouseY
                val distance = sqrt(dx * dx + dy * dy)
                if (distance > 0f && distance < RedactionConfig.repelRadius) {
                    val force = repel * RedactionConfig.repelStrength * (1f - distance / RedactionConfig.repelRadius) * frames / distance
                    particle.push(dx * force, dy * force)
                }
            }
            particle.move(frames, margin, width.toFloat(), height.toFloat())

            var weight = particle.depth
            if (RedactionConfig.parallaxFalloff) {
                val distance = Particle.distance(particle.baseX - mx, particle.baseY - my)
                weight *= (1f - distance / RedactionConfig.parallaxFalloffRadius).coerceAtLeast(0f)
            }
            particle.place(parallaxX * weight, parallaxY * weight)
        }

        if (RedactionConfig.connectSnow) ParticleRenderer.findLines(currentParticles, realMouseX, realMouseY, width, height, margin)
    }

    private const val PREVIEW_BACKGROUND = 0xC8101010.toInt()

    val previewGlow: Int
        get() {
            //? if >=1.21.8 {
            if (RedactionConfig.snowGlow || (RedactionConfig.connectSnow && RedactionConfig.lineGlow)) return mc.options.menuBackgroundBlurriness
            //?}
            return 0
        }

    @OptIn(ExperimentalOneConfigUiApi::class)
    //~ if 1.8.9 '{ graphics, ' -> '{ '
    val preview = ConfigPreview { graphics, width, height, mouseX, mouseY, _ ->
        val screenWidth = mc.window.guiScaledWidth
        val screenHeight = mc.window.guiScaledHeight
        val left = (screenWidth - width) / 2
        val top = (screenHeight - height) / 2
        val cursorX = (mouseX + left).coerceIn(0, screenWidth).toDouble()
        val cursorY = (mouseY + top).coerceIn(0, screenHeight).toDouble()
        updateAll(cursorX, cursorY, screenWidth, screenHeight, null)
        //? if >1.8.9 {
        //? if >=1.21.8 {
        graphics.pose().translate(-left.toFloat(), -top.toFloat())
        //?} else
        //graphics.pose().translate(-left.toFloat(), -top.toFloat(), 0f)
        val dim = { if (previewGlow == 0) graphics.fill(left, top, left + width, top + height, PREVIEW_BACKGROUND) }
        if (RedactionConfig.snowAboveDim) dim()
        drawSnow(graphics)
        if (!RedactionConfig.snowAboveDim) dim()
        //?} else {
        /*GlStateManager.pushMatrix()
        GlStateManager.translatef(-left.toFloat(), -top.toFloat(), 0f)
        val dim = { GuiElement.fill(left, top, left + width, top + height, PREVIEW_BACKGROUND) }
        if (RedactionConfig.snowAboveDim) dim()
        drawSnowLegacy()
        if (!RedactionConfig.snowAboveDim) dim()
        GlStateManager.popMatrix()
        *///?}
    }

    private fun mouseButtonDown(button: Int): Boolean {
        //? if >=26.3 {
        val buttons = SDLMouse.SDL_GetMouseState(null as FloatBuffer?, null as FloatBuffer?)
        val mask = if (button == 0) SDLMouse.SDL_BUTTON_LMASK else SDLMouse.SDL_BUTTON_RMASK
        return buttons and mask != 0
        //?} elif >1.8.9 {
        /*//? if >=1.21.10 {
        val window = mc.window.handle()
        //?} else
        //val window = mc.window.window
        return GLFW.glfwGetMouseButton(window, button) == GLFW.GLFW_PRESS
        *///?} else
        //return Mouse.isButtonDown(button)
    }

    //? if >1.8.9 {
    private fun shouldRender(screen: Screen) =
        RedactionConfig.modEnabled && RedactionConfig.addSnow && screen is AbstractContainerScreen<*>

    //~ if >=26.4 'xpos() * (graphics.guiWidth().toDouble() / mc.window.screenWidth)' -> 'getScaledXPos(mc.window)'
    private fun mouseX(graphics: GuiGraphicsExtractor) = mc.mouseHandler.getScaledXPos(mc.window)
    //~ if >=26.4 'ypos() * (graphics.guiHeight().toDouble() / mc.window.screenHeight)' -> 'getScaledYPos(mc.window)'
    private fun mouseY(graphics: GuiGraphicsExtractor) = mc.mouseHandler.getScaledYPos(mc.window)

    private var lastScreen = WeakReference<Screen>(null)

    private var drawPending = false

    //? if >=1.21.8 {
    private fun snowState(graphics: GuiGraphicsExtractor): ParticleRenderState {
        val pose = Matrix3x2f(graphics.pose())
        return ParticleRenderState(PARTICLE_PIPELINE) { ParticleRenderer.drawParticles(it, pose, currentParticles) }
    }

    private fun lineState(graphics: GuiGraphicsExtractor): ParticleRenderState {
        val pose = Matrix3x2f(graphics.pose())
        return ParticleRenderState(PARTICLE_CONNECTION_PIPELINE) { ParticleRenderer.drawLines(it, pose) }
    }
    //?}

    private fun renderParticles(graphics: GuiGraphicsExtractor, screen: Screen) {
        drawPending = false
        if (!shouldRender(screen)) return

        val screenChanged = screen !== lastScreen.get()
        if (screenChanged) lastScreen = WeakReference(screen)
        updateAll(mouseX(graphics), mouseY(graphics), graphics.guiWidth(), graphics.guiHeight(), screenChanged)
        drawPending = true
    }

    @JvmStatic
    fun drawAtDim(graphics: GuiGraphicsExtractor, screen: Screen, aboveDim: Boolean) {
        if (!drawPending || aboveDim != RedactionConfig.snowAboveDim || screen !== lastScreen.get()) return
        drawPending = false

        //? if >=1.21.8 {
        val glowSnow = RedactionConfig.snowGlow
        val glowLines = RedactionConfig.connectSnow && RedactionConfig.lineGlow
        // Only one blur runs per frame, so once another mod has scheduled it a glow copy would draw sharp
        val blurScheduled = (graphics.guiRenderState as GuiRenderStateAccessor).`redaction$getFirstStratumAfterBlur`() != Int.MAX_VALUE
        if ((glowSnow || glowLines) && !blurScheduled && mc.options.menuBackgroundBlurriness >= 1) {
            if (glowLines) {
                //~ if <26.1 'addGuiElement' -> 'submitGuiElement'
                graphics.guiRenderState.addGuiElement(lineState(graphics))
            }
            if (glowSnow) {
                //~ if <26.1 'addGuiElement' -> 'submitGuiElement'
                graphics.guiRenderState.addGuiElement(snowState(graphics))
            }
            graphics.nextStratum()
            graphics.blurBeforeThisStratum()
        }
        //?}

        drawSnow(graphics)
    }

    private fun drawSnow(graphics: GuiGraphicsExtractor) {
        if (RedactionConfig.connectSnow) {
            //? if >=1.21.8 {
            //~ if <26.1 'addGuiElement' -> 'submitGuiElement'
            graphics.guiRenderState.addGuiElement(lineState(graphics))
            //?} else
            //ParticleRenderer.drawLines(mc.renderBuffers().bufferSource().getBuffer(PARTICLE_CONNECTIONS), graphics.pose())
        }

        //? if >=1.21.8 {
        //~ if <26.1 'addGuiElement' -> 'submitGuiElement'
        graphics.guiRenderState.addGuiElement(snowState(graphics))
        //?} else {
        /*val buffer = mc.renderBuffers().bufferSource().getBuffer(PARTICLE)
        ParticleRenderer.drawParticles(
            buffer,
            graphics.pose(),
            currentParticles
        )
        *///?}
    }
    //?} else {
    /*@JvmStatic
    fun renderParticlesLegacy() {
        if (!RedactionConfig.modEnabled || !RedactionConfig.addSnow) return

        updateAll(legacyMouseX().toDouble(), legacyMouseY().toDouble(), mc.window.guiScaledWidth, mc.window.guiScaledHeight, null)

        if (!RedactionConfig.snowAboveDim) drawSnowLegacy()
    }

    @JvmStatic
    fun renderParticlesLegacyAboveDim() {
        if (RedactionConfig.modEnabled && RedactionConfig.addSnow && RedactionConfig.snowAboveDim) {
            drawSnowLegacy()
        }
    }

    private fun legacyMouseX(): Float =
        Mouse.getX() * mc.window.guiScaledWidth.toFloat() / Display.getWidth()

    private fun legacyMouseY(): Float =
        mc.window.guiScaledHeight - (Mouse.getY() + 1f) * mc.window.guiScaledHeight / Display.getHeight()

    private fun drawSnowLegacy() {
        if (RedactionConfig.connectSnow) ParticleRenderer.drawLines()

        ParticleRenderer.drawParticles(currentParticles)
    }
    *///?}
}
