package org.polyfrost.redaction.client.features

//? if >1.8.9 {
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.ChatScreen
import net.minecraft.client.renderer.Rect2i
import org.polyfrost.redaction.client.features.particles.Particle
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.HumanoidArm
import net.minecraft.world.entity.player.Player
import org.polyfrost.redaction.client.RedactionConfig
import org.polyfrost.redaction.mixin.client.accessor.SpectatorGuiAccessor
import net.minecraft.client.gui.spectator.categories.SpectatorPage
//?} else {
/*
import net.minecraft.client.render.platform.GlStateManager
import net.minecraft.client.render.vertex.DefaultVertexFormat
import net.minecraft.client.render.vertex.Tesselator
import net.minecraft.client.options.GameOptions
import net.minecraft.client.gui.screen.game.ChatScreen
import net.minecraft.entity.living.player.PlayerEntity
import org.lwjgl.opengl.Display
import org.polyfrost.redaction.client.RedactionConfig
import org.polyfrost.redaction.client.features.particles.ParticleRenderer.argb
*///?}
//? if >=1.21.8 {
import java.lang.reflect.Method
import java.util.Optional
import net.minecraft.network.chat.Style
import net.minecraft.util.FormattedCharSequence
//~ if <26.1 'renderer.state.gui' -> 'gui.render.state'
import net.minecraft.client.renderer.state.gui.GuiTextRenderState
import org.joml.Matrix3x2f
//?}
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.utils.v1.dsl.mc
import kotlin.math.abs
import kotlin.math.max

object BlackBar {
    private const val SLOT_SIZE = 16
    private const val DIGIT_HEIGHT = 7

    const val HOTBAR_WIDTH = 182
    const val HALF_HOTBAR_WIDTH = HOTBAR_WIDTH / 2
    const val HOTBAR_HEIGHT = 22
    const val SLOT_PITCH = 20
    const val SELECTION_SIZE = HOTBAR_HEIGHT

    private val selectionWidth get() = if (RedactionConfig.blackbarNarrowSelection) SLOT_PITCH else SELECTION_SIZE
    private val selectionInset get() = (SELECTION_SIZE - selectionWidth) / 2

    private var currentX = -1f
    private var currentY = -1f
    private var slideOffset = 0f
    private val frameEase = FrameEase()

    @JvmStatic
    fun isActive() = RedactionConfig.modEnabled && RedactionConfig.blackbar

    @JvmStatic
    fun slotX(screenCenter: Int, slot: Int) = screenCenter - HALF_HOTBAR_WIDTH + slot * SLOT_PITCH + 3

    @JvmStatic
    fun slotY(screenHeight: Int) = screenHeight - HOTBAR_HEIGHT + 3

    private fun animate(targetX: Float, screenHeight: Int, chatOpen: Boolean) {
        val hidden = chatOpen && RedactionConfig.blackbarHideInChat
        val targetY = if (hidden) screenHeight + 2f else (screenHeight - HOTBAR_HEIGHT).toFloat()
        if (currentX == -1f) currentX = targetX
        if (currentY == -1f) currentY = targetY

        val ease = frameEase.factor(RedactionConfig.blackbarAnimationSpeed)
        currentX = if (RedactionConfig.blackbarAnimate) currentX + (targetX - currentX) * ease else targetX
        currentY += (targetY - currentY) * ease
        slideOffset = currentY - (screenHeight - HOTBAR_HEIGHT)
    }

    @JvmStatic
    fun contentOffset() = if (isActive() && RedactionConfig.blackbarHideAllInChat) slideOffset else 0f

    //? if >1.8.9 {
    private val REPLACED_SPRITES = setOf("hud/hotbar", "hud/hotbar_selection", "hud/hotbar_offhand_left", "hud/hotbar_offhand_right")
    private val FRAME_SPRITES = setOf("hud/hotbar", "hud/hotbar_offhand_left", "hud/hotbar_offhand_right")

    @JvmStatic
    fun replacesSprite(sprite: Identifier) = isActive() && sprite.namespace == "minecraft" && sprite.path in REPLACED_SPRITES

    @JvmStatic
    fun drawBlackBar(graphics: GuiGraphicsExtractor, player: Player) {
        val screenCenter = graphics.guiWidth() / 2

        //~ if <=1.21.4 'selectedSlot' -> 'selected'
        val targetX = (screenCenter - HALF_HOTBAR_WIDTH + player.inventory.selectedSlot * SLOT_PITCH + selectionInset).toFloat()
        //~ if <26.2 'gui.screen()' -> 'screen'
        animate(targetX, graphics.guiHeight(), mc.gui.screen() is ChatScreen)

        if (currentY < graphics.guiHeight()) {
            drawBackground(graphics, currentX, currentY)

            if (RedactionConfig.blackbarCutOff && !player.offhandItem.isEmpty) {
                val x = if (player.mainArm == HumanoidArm.LEFT) screenCenter + HALF_HOTBAR_WIDTH + 7
                else screenCenter - HALF_HOTBAR_WIDTH - 7 - SELECTION_SIZE
                val bar = RedactionConfig.blackbarColor
                fillAt(graphics, x.toFloat(), currentY, SELECTION_SIZE.toFloat(), HOTBAR_HEIGHT.toFloat(), bar.argb, bar.bottomArgb)
            }
        }
    }

    @JvmStatic
    fun beginContentOffset(graphics: GuiGraphicsExtractor) {
        val pose = graphics.pose()
        //? if >=1.21.8 {
        pose.pushMatrix()
        pose.translate(0f, contentOffset())
        //?} else {
        /*pose.pushPose()
        pose.translate(0f, contentOffset(), 0f)
        *///?}
    }

    @JvmStatic
    fun endContentOffset(graphics: GuiGraphicsExtractor) {
        //? if >=1.21.8 {
        graphics.pose().popMatrix()
        //?} else
        //graphics.pose().popPose()
    }

    @JvmStatic
    fun restylesFrame(sprite: Identifier) =
        isActive() && RedactionConfig.blackbarRestyleOtherMods && sprite.namespace == "minecraft" && sprite.path in FRAME_SPRITES

    //? if >=1.21.8 {
    private val armorHudWidgetRect: Method? by lazy {
        runCatching {
            Class.forName("ru.berdinskiybear.armorhud.ArmorHudMod")
                .getMethod("getWidgetRect", GuiGraphicsExtractor::class.java, Player::class.java)
        }.getOrNull()
    }

    private fun armorHudWidget(graphics: GuiGraphicsExtractor): Rect2i? {
        val player = mc.player ?: return null
        val rect = runCatching { armorHudWidgetRect?.invoke(null, graphics, player) as? Optional<*> }.getOrNull()
        return rect?.orElse(null) as? Rect2i
    }

    @JvmStatic
    fun drawFrame(graphics: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, alpha: Float) {
        val widget = armorHudWidget(graphics) ?: Rect2i(x, y, width, height)
        val barTop = graphics.guiHeight() - HOTBAR_HEIGHT
        if (!RedactionConfig.blackbarCutOff && widget.y >= barTop - 1 && widget.y + widget.height <= graphics.guiHeight() + 1) return

        val bar = RedactionConfig.blackbarColor
        val pose = graphics.pose()
        val horizontal = abs(pose.m11()) >= abs(pose.m10())
        val thickness = if (horizontal) widget.height else widget.width
        val towardEnd = if (horizontal) {
            widget.y + widget.height / 2 >= graphics.guiHeight() / 2
        } else {
            widget.x + widget.width / 2 < graphics.guiWidth() / 2
        }
        fun colorAt(localY: Int): Int {
            val progress = (localY.toFloat() / thickness).coerceIn(0f, 1f)
            val t = if (towardEnd) progress else 1f - progress
            return applyAlpha(Particle.lerpArgb(bar.argb, bar.bottomArgb, t), alpha)
        }
        graphics.fillGradient(x, y, x + width, y + height, colorAt(y), colorAt(y + height))
    }
    //?}

    @JvmStatic
    fun drawSlotNumbers(graphics: GuiGraphicsExtractor) {
        val screenCenter = graphics.guiWidth() / 2
        val slotY = slotY(graphics.guiHeight())
        for (i in 0..8) {
            val number = slotLabel(i)
            val placement = slotNumberPlacement(slotX(screenCenter, i), slotY, mc.font.width(number))
            val pose = graphics.pose()
            //? if >=1.21.8 {
            pose.pushMatrix()
            pose.translate(placement[0], placement[1])
            pose.scale(RedactionConfig.slotNumberScale, RedactionConfig.slotNumberScale)
            pose.translate(placement[2], placement[3])
            //?} else {
            /*pose.pushPose()
            pose.translate(placement[0], placement[1], if (RedactionConfig.slotNumbersBehindItems) 0f else 300f)
            pose.scale(RedactionConfig.slotNumberScale, RedactionConfig.slotNumberScale, 1f)
            pose.translate(placement[2], placement[3], 0f)
            *///?}
            val color = RedactionConfig.blackbarSlotNumberColor.argb
            val shadow = RedactionConfig.slotNumberShadow
            //? if >=1.21.8 {
            //stop vanillaHUD from forcing shadow
            //~ if <26.1 'addText' -> 'submitText'
            graphics.guiRenderState.addText(GuiTextRenderState(mc.font, FormattedCharSequence.forward(number, Style.EMPTY), Matrix3x2f(pose), 0, 0, color, 0, shadow, /*? if >=1.21.11 {*/false, /*?}*/ null))
            //?} else
            //graphics.drawString(mc.font, number, 0, 0, color, shadow)
            //? if >=1.21.8 {
            pose.popMatrix()
            //?} else
            //pose.popPose()
        }
    }

    @JvmStatic
    fun extractSpectatorBlackBar(
        graphics: GuiGraphicsExtractor,
        alpha: Float,
        screenCenter: Int,
        y: Int,
        page: SpectatorPage,
        spectatorGui: SpectatorGuiAccessor
    ) {
        val x = screenCenter - HALF_HOTBAR_WIDTH + page.selectedSlot * SLOT_PITCH + selectionInset
        drawBackground(graphics, x.toFloat(), y.toFloat(), alpha, page.selectedSlot >= 0)

        for (slot in 0..8) {
            //~ if <26.1 'invokeExtractSlot' -> 'invokeRenderSlot'
            spectatorGui.invokeExtractSlot(
                graphics,
                slot,
                slotX(screenCenter, slot),
                y + 3f,
                alpha,
                page.getItem(slot)
            )
        }
    }

    private fun drawBackground(graphics: GuiGraphicsExtractor, x: Float, y: Float, alpha: Float = 1.0f, drawSelection: Boolean = true) =
        drawBarLayers(graphics.guiWidth(), x, y, 1f / mc.window.guiScale.toFloat(), alpha, drawSelection) { fx, fy, width, height, top, bottom ->
            fillAt(graphics, fx, fy, width, height, top, bottom)
        }

    private fun fillAt(graphics: GuiGraphicsExtractor, x: Float, y: Float, width: Float, height: Float, top: Int, bottom: Int) {
        val pose = graphics.pose()
        //? if >=1.21.8 {
        pose.pushMatrix()
        pose.translate(x, y)
        pose.scale(width, height)
        //?} else {
        /*pose.pushPose()
        pose.translate(x, y, 0f)
        pose.scale(width, height, 1f)
        *///?}
        graphics.fillGradient(0, 0, 1, 1, top, bottom)
        //? if >=1.21.8 {
        pose.popMatrix()
        //?} else
        //pose.popPose()
    }
    //?}

    private const val DIVIDERS_BEHIND_BAR = 0
    private const val DIVIDERS_OVER_BAR = 1
    private const val DIVIDERS_OVER_SELECTION = 2

    private fun dividersShown(point: Int) = RedactionConfig.blackbarDividers && point == when {
        RedactionConfig.blackbarDividersBehind -> DIVIDERS_BEHIND_BAR
        RedactionConfig.blackbarDividersOverSelection -> DIVIDERS_OVER_SELECTION
        else -> DIVIDERS_OVER_BAR
    }

    private fun hidingSelectionX(selectionX: Float) =
        if (RedactionConfig.blackbarDividersOverSelection) Float.NEGATIVE_INFINITY else selectionX

    private fun dividerWidth(realPixelInGuiPixels: Float) = max(RedactionConfig.blackbarDividerThickness, realPixelInGuiPixels)

    private fun drawBarLayers(
        screenWidth: Int, selectionX: Float, y: Float, realPixelInGuiPixels: Float, alpha: Float, drawSelection: Boolean,
        fill: (x: Float, y: Float, width: Float, height: Float, top: Int, bottom: Int) -> Unit
    ) {
        val left = screenWidth / 2 - HALF_HOTBAR_WIDTH
        fun fillColor(x: Float, y: Float, width: Float, height: Float, color: PolyColor) =
            fill(x, y, width, height, applyAlpha(color.argb, alpha), applyAlpha(color.bottomArgb, alpha))
        fun dividers(point: Int) {
            if (!dividersShown(point)) return
            val width = dividerWidth(realPixelInGuiPixels)
            val height = RedactionConfig.blackbarDividerHeight
            forEachDivider(left, hidingSelectionX(selectionX), width, selectionWidth) {
                fillColor(it, y + (HOTBAR_HEIGHT - height) / 2f, width, height, RedactionConfig.blackbarDividerColor)
            }
        }

        dividers(DIVIDERS_BEHIND_BAR)
        val cut = RedactionConfig.blackbarCutOff
        fillColor(
            if (cut) (left + selectionInset).toFloat() else 0f, y,
            (if (cut) HOTBAR_WIDTH - selectionInset * 2 else screenWidth).toFloat(), HOTBAR_HEIGHT.toFloat(),
            RedactionConfig.blackbarColor
        )
        dividers(DIVIDERS_OVER_BAR)
        if (drawSelection) fillColor(selectionX, y, selectionWidth.toFloat(), SELECTION_SIZE.toFloat(), RedactionConfig.blackbarItemColor)
        dividers(DIVIDERS_OVER_SELECTION)
    }

    inline fun forEachDivider(left: Int, selectionX: Float, width: Float, selectionWidth: Int = SELECTION_SIZE, draw: (x: Float) -> Unit) {
        for (slot in 1..8) {
            val x = left + slot * SLOT_PITCH + 1f - width / 2f
            if (x + width <= selectionX || x >= selectionX + selectionWidth) draw(x)
        }
    }

    @JvmStatic
    fun slotNumbersShown(behindItems: Boolean) =
        RedactionConfig.modEnabled && RedactionConfig.blackbarSlotNumbers && RedactionConfig.slotNumbersBehindItems == behindItems

    @JvmStatic
    fun slotLabel(slot: Int): String {
        if (!RedactionConfig.blackbarSlotKeybinds) return (slot + 1).toString()
        //? if >1.8.9 {
        val key = mc.options.keyHotbarSlots[slot]
        val name = if (key.isUnbound) "" else key.translatedKeyMessage.string
        //?} else {
        /*val code = mc.options.hotbarKeyBindings[slot].keyCode
        val name = if (code == 0) "" else GameOptions.getKeyName(code)
        *///?}
        return if (RedactionConfig.blackbarShortKeyNames) shortKeyName(name) else name
    }

    private val SHORT_KEYS = mapOf(
        "space" to "Spc", "backspace" to "Bsp", "back" to "Bsp", "escape" to "Esc", "enter" to "Ent", "return" to "Ent",
        "left button" to "LMB", "right button" to "RMB", "middle button" to "M3", "Button 4" to "M4", "Button 5" to "M5"
    )

    @JvmStatic
    fun shortKeyName(name: String): String {
        SHORT_KEYS[name.lowercase()]?.let { return it }
        val words = name.split(' ').filter { it.isNotEmpty() }
        if (words.size > 1) {
            return words.joinToString("") { word -> if (word.all(Char::isDigit)) word else word.take(1).uppercase() }
        }
        val digits = name.takeLastWhile(Char::isDigit)
        return if (digits.isNotEmpty() && digits.length < name.length) name.take(1) + digits else name.take(3)
    }

    private val NUMBER_ACROSS = intArrayOf(0, 2, 0, 2, 1, 1, 1, 0, 2)
    private val NUMBER_DOWN = intArrayOf(0, 0, 2, 2, 1, 0, 2, 1, 1)

    @JvmStatic
    fun slotNumberPlacement(x: Int, y: Int, advance: Int): FloatArray {
        val textWidth = (advance - 1).coerceAtLeast(0)
        val across = NUMBER_ACROSS.getOrElse(RedactionConfig.slotNumberPosition) { 0 } / 2f
        val down = NUMBER_DOWN.getOrElse(RedactionConfig.slotNumberPosition) { 0 } / 2f
        return floatArrayOf(x + SLOT_SIZE * across, y + SLOT_SIZE * down, -textWidth * across, -DIGIT_HEIGHT * down)
    }

    private val PolyColor.bottomArgb get() = if (gradientEnabled) gradientArgb else argb

    private fun applyAlpha(argb: Int, alphaMultiplier: Float): Int {
        if (alphaMultiplier >= 1f) return argb
        val a = ((argb ushr 24) * alphaMultiplier).toInt()
        return (argb and 0x00FFFFFF) or (a shl 24)
    }
    //? if 1.8.9 {
    /*
    fun render(player: PlayerEntity) {
        val scaledWidth = mc.window.guiScaledWidth
        val scaledHeight = mc.window.guiScaledHeight
        val left = scaledWidth / 2 - HALF_HOTBAR_WIDTH
        animate((left + player.inventory.selectedSlot * SLOT_PITCH + selectionInset).toFloat(), scaledHeight, mc.screen is ChatScreen)
        if (currentY >= scaledHeight) return
        drawBarLayers(scaledWidth, currentX, currentY, scaledWidth.toFloat() / Display.getWidth(), 1f, true, ::drawRectEnhanced)
    }

    private fun drawRectEnhanced(x: Float, y: Float, width: Float, height: Float, top: Int, bottom: Int) {
        GlStateManager.pushMatrix()
        GlStateManager.translatef(x, y, 0f)
        fillGradient(width, height, top, bottom)
        GlStateManager.popMatrix()
    }

    private fun fillGradient(width: Float, height: Float, top: Int, bottom: Int) {
        GlStateManager.disableTexture()
        GlStateManager.enableBlend()
        GlStateManager.disableAlphaTest()
        GlStateManager.blendFuncSeparate(770, 771, 1, 0)
        GlStateManager.shadeModel(7425)

        val tess = Tesselator.getInstance()
        val buf = tess.buffer
        buf.begin(7, DefaultVertexFormat.POSITION_COLOR)
        buf.vertex(width.toDouble(), 0.0, 0.0).argb(top).nextVertex()
        buf.vertex(0.0, 0.0, 0.0).argb(top).nextVertex()
        buf.vertex(0.0, height.toDouble(), 0.0).argb(bottom).nextVertex()
        buf.vertex(width.toDouble(), height.toDouble(), 0.0).argb(bottom).nextVertex()
        tess.end()

        GlStateManager.shadeModel(7424)
        GlStateManager.disableBlend()
        GlStateManager.enableAlphaTest()
        GlStateManager.enableTexture()
    }
     *///?}
}
