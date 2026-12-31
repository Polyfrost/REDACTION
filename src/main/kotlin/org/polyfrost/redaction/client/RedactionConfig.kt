package org.polyfrost.redaction.client

import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.config.v1.annotations.Color
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown
import org.polyfrost.oneconfig.api.config.v1.annotations.Include
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.redaction.RedactionConstants
import org.polyfrost.redaction.client.features.particles.ParticleManager
import org.polyfrost.redaction.client.features.particles.PreviewMetadata

object RedactionConfig : Config(
    "${RedactionConstants.ID}.json",
    RedactionConstants.NAME,
    Category.QOL,
) {
    const val LINES_ALL = 0
    const val LINES_TO_CURSOR = 2

    const val SHAPE_CIRCLE = 0
    const val SHAPE_SQUARE = 1

    @Switch(
        title = "redaction.config.mod-enabled",
    )
    var modEnabled = true

    @Switch(
        title = "redaction.config.disable-hand-lighting",
        description = "redaction.config.disable-hand-lighting.description",
        subcategory = "redaction.config.category.hand"
    )
    var disableHandLighting = false

    @Switch(
        title = "redaction.config.custom-hand-fov",
        description = "redaction.config.custom-hand-fov.description",
        subcategory = "redaction.config.category.hand"
    )
    var customHandFOV = false

    @Slider(
        title = "redaction.config.hand-fov",
        subcategory = "redaction.config.category.hand",
        min = 10f,
        max = 170f
    )
    var handFOV = 125

    val clampedHandFOV get() = handFOV.coerceIn(10, 170)

    @Switch(
        title = "redaction.config.last-server-joined",
        description = "redaction.config.last-server-joined.description",
        subcategory = "redaction.config.category.title-screen"
    )
    var lastServerJoined = false

    @Include var lastServerIP = ""

    @Switch(
        title = "redaction.config.blackbar",
        description = "redaction.config.blackbar.description",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.bar"
    )
    var blackbar = false

    @Color(
        title = "redaction.config.blackbar-color",
        description = "redaction.config.blackbar-color.description",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.bar",
        gradient = true
    )
    var blackbarColor = PolyColor.rgba(0, 0, 0, 64).withGradient(true, PolyColor.rgba(0, 0, 0, 128).argb)

    @Switch(
        title = "redaction.config.blackbar-cut-off",
        description = "redaction.config.blackbar-cut-off.description",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.bar"
    )
    var blackbarCutOff = false

    @Switch(
        title = "redaction.config.blackbar-hide-in-chat",
        description = "redaction.config.blackbar-hide-in-chat.description",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.bar"
    )
    var blackbarHideInChat = true

    @Switch(
        title = "redaction.config.blackbar-hide-all-in-chat",
        description = "redaction.config.blackbar-hide-all-in-chat.description",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.bar"
    )
    var blackbarHideAllInChat = true

    @Switch(
        title = "redaction.config.blackbar-restyle-other-mods",
        description = "redaction.config.blackbar-restyle-other-mods.description",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.bar"
    )
    var blackbarRestyleOtherMods = true

    @Color(
        title = "redaction.config.blackbar-item-color",
        description = "redaction.config.blackbar-item-color.description",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.selection",
        gradient = true
    )
    var blackbarItemColor = PolyColor.rgba(255, 255, 255, 128).withGradient(true, PolyColor.WHITE.argb)

    @Switch(
        title = "redaction.config.blackbar-narrow-selection",
        description = "redaction.config.blackbar-narrow-selection.description",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.selection"
    )
    var blackbarNarrowSelection = false

    @Switch(
        title = "redaction.config.blackbar-animate",
        description = "redaction.config.blackbar-animate.description",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.selection"
    )
    var blackbarAnimate = true

    @Slider(
        title = "redaction.config.blackbar-animation-speed",
        description = "redaction.config.blackbar-animation-speed.description",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.selection",
        min = 5f,
        max = 100f
    )
    var blackbarAnimationSpeed = 20f

    @Switch(
        title = "redaction.config.blackbar-dividers",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.dividers"
    )
    var blackbarDividers = false

    @Color(
        title = "redaction.config.blackbar-divider-color",
        description = "redaction.config.blackbar-divider-color.description",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.dividers",
        gradient = true
    )
    var blackbarDividerColor = PolyColor.rgba(255, 255, 255, 128)

    @Slider(
        title = "redaction.config.blackbar-divider-thickness",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.dividers",
        min = 0.25f,
        max = 4f,
        step = 0.25f
    )
    var blackbarDividerThickness = 0.5f

    @Slider(
        title = "redaction.config.blackbar-divider-height",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.dividers",
        min = 1f,
        max = 22f,
        step = 1f
    )
    var blackbarDividerHeight = 11f

    @Switch(
        title = "redaction.config.blackbar-dividers-behind",
        description = "redaction.config.blackbar-dividers-behind.description",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.dividers"
    )
    var blackbarDividersBehind = false

    @Switch(
        title = "redaction.config.blackbar-dividers-over-selection",
        description = "redaction.config.blackbar-dividers-over-selection.description",
        category = "redaction.config.category.blackbar",
        subcategory = "redaction.config.category.dividers"
    )
    var blackbarDividersOverSelection = false

    @Switch(
        title = "redaction.config.blackbar-slot-numbers",
        category = "redaction.config.category.slot-numbers",
        subcategory = "redaction.config.category.labels"
    )
    var blackbarSlotNumbers = false

    @Switch(
        title = "redaction.config.blackbar-slot-keybinds",
        description = "redaction.config.blackbar-slot-keybinds.description",
        category = "redaction.config.category.slot-numbers",
        subcategory = "redaction.config.category.labels"
    )
    var blackbarSlotKeybinds = true

    @Switch(
        title = "redaction.config.blackbar-short-key-names",
        description = "redaction.config.blackbar-short-key-names.description",
        category = "redaction.config.category.slot-numbers",
        subcategory = "redaction.config.category.labels"
    )
    var blackbarShortKeyNames = true

    @Dropdown(
        title = "redaction.config.slot-number-position",
        description = "redaction.config.slot-number-position.description",
        category = "redaction.config.category.slot-numbers",
        subcategory = "redaction.config.category.appearance",
        options = ["redaction.config.slot-number-position.option.top-left", "redaction.config.slot-number-position.option.top-right", "redaction.config.slot-number-position.option.bottom-left", "redaction.config.slot-number-position.option.bottom-right", "redaction.config.slot-number-position.option.center", "redaction.config.slot-number-position.option.top-center", "redaction.config.slot-number-position.option.bottom-center", "redaction.config.slot-number-position.option.center-left", "redaction.config.slot-number-position.option.center-right"]
    )
    var slotNumberPosition = 0

    @Slider(
        title = "redaction.config.slot-number-scale",
        category = "redaction.config.category.slot-numbers",
        subcategory = "redaction.config.category.appearance",
        min = 0.5f,
        max = 2f,
        step = 0.05f
    )
    var slotNumberScale = 1f

    @Color(
        title = "redaction.config.blackbar-slot-number-color",
        category = "redaction.config.category.slot-numbers",
        subcategory = "redaction.config.category.appearance"
    )
    var blackbarSlotNumberColor = PolyColor.rgb(255, 255, 255)

    @Switch(
        title = "redaction.config.slot-number-shadow",
        category = "redaction.config.category.slot-numbers",
        subcategory = "redaction.config.category.appearance"
    )
    var slotNumberShadow = false

    @Switch(
        title = "redaction.config.slot-numbers-behind-items",
        description = "redaction.config.slot-numbers-behind-items.description",
        category = "redaction.config.category.slot-numbers",
        subcategory = "redaction.config.category.appearance"
    )
    var slotNumbersBehindItems = false

    @Switch(
        title = "redaction.config.blackbar-invert-slot-numbers",
        description = "redaction.config.blackbar-invert-slot-numbers.description",
        category = "redaction.config.category.slot-numbers",
        subcategory = "redaction.config.category.appearance"
    )
    var blackbarInvertSlotNumbers = true

    @Switch(
        title = "redaction.config.add-snow",
        description = "redaction.config.add-snow.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.snow"
    )
    var addSnow = false

    @Slider(
        title = "redaction.config.particles",
        description = "redaction.config.particles.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.snow",
        min = 50f,
        max = 1000f
    )
    var particles = 100

    @Color(
        title = "redaction.config.snow-color",
        description = "redaction.config.snow-color.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.snow",
        gradient = true
    )
    var snowColor = PolyColor.rgb(255, 255, 255)

    @Slider(
        title = "redaction.config.snow-size-variation",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.snow",
        min = 0f,
        max = 1f,
        step = 0.05f
    )
    var snowSizeVariation = 0.8f

    @Slider(
        title = "redaction.config.snow-speed",
        description = "redaction.config.snow-speed.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.snow",
        min = 0f,
        max = 5f,
        step = 0.05f
    )
    var snowSpeed = 1f

    @Slider(
        title = "redaction.config.snow-gravity",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.snow",
        min = -2f,
        max = 2f,
        step = 0.05f
    )
    var snowGravity = 0f

    @Switch(
        title = "redaction.config.snow-above-dim",
        description = "redaction.config.snow-above-dim.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.snow"
    )
    var snowAboveDim = true

    @Switch(
        title = "redaction.config.snow-glow",
        description = "redaction.config.snow-glow.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.snow"
    )
    var snowGlow = false

    @Switch(
        title = "redaction.config.connect-snow",
        description = "redaction.config.connect-snow.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.lines"
    )
    var connectSnow = true

    @Dropdown(
        title = "redaction.config.line-mode",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.lines",
        options = ["redaction.config.line-mode.option.all-flakes", "redaction.config.line-mode.option.around-cursor", "redaction.config.line-mode.option.to-cursor"]
    )
    var lineMode = LINES_ALL

    @Slider(
        title = "redaction.config.line-distance",
        description = "redaction.config.line-distance.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.lines",
        min = 10f,
        max = 150f
    )
    var lineDistance = 50f

    @Slider(
        title = "redaction.config.mouse-range",
        description = "redaction.config.mouse-range.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.lines",
        min = 10f,
        max = 300f
    )
    var mouseRange = 70f

    @Dropdown(
        title = "redaction.config.range-shape",
        description = "redaction.config.range-shape.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.lines",
        options = ["redaction.config.range-shape.option.circle", "redaction.config.range-shape.option.square"]
    )
    var rangeShape = SHAPE_CIRCLE

    @Color(
        title = "redaction.config.line-color",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.lines"
    )
    var lineColor = PolyColor.rgb(255, 255, 255)

    @Switch(
        title = "redaction.config.line-flake-colors",
        description = "redaction.config.line-flake-colors.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.lines"
    )
    var lineFlakeColors = false

    @Slider(
        title = "redaction.config.line-width",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.lines",
        min = 0.1f,
        max = 5f,
        step = 0.1f
    )
    var lineWidth = 1f

    @Switch(
        title = "redaction.config.line-width-by-distance",
        description = "redaction.config.line-width-by-distance.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.lines"
    )
    var lineWidthByDistance = true

    @Switch(
        title = "redaction.config.line-fade",
        description = "redaction.config.line-fade.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.lines"
    )
    var lineFade = true

    @Switch(
        title = "redaction.config.line-glow",
        description = "redaction.config.line-glow.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.lines"
    )
    var lineGlow = false

    @Switch(
        title = "redaction.config.snow-parallax",
        description = "redaction.config.snow-parallax.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.parallax"
    )
    var snowParallax = true

    @Slider(
        title = "redaction.config.parallax-strength",
        description = "redaction.config.parallax-strength.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.parallax",
        min = 1f,
        max = 50f
    )
    var parallaxStrength = 25f

    @Slider(
        title = "redaction.config.parallax-speed",
        description = "redaction.config.parallax-speed.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.parallax",
        min = 1f,
        max = 50f
    )
    var parallaxSpeed = 25f

    @Switch(
        title = "redaction.config.parallax-falloff",
        description = "redaction.config.parallax-falloff.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.parallax"
    )
    var parallaxFalloff = true

    @Slider(
        title = "redaction.config.parallax-falloff-radius",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.parallax",
        min = 20f,
        max = 400f
    )
    var parallaxFalloffRadius = 250f

    @Switch(
        title = "redaction.config.snow-repel",
        description = "redaction.config.snow-repel.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.repel"
    )
    var snowRepel = true

    @Switch(
        title = "redaction.config.repel-on-click",
        description = "redaction.config.repel-on-click.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.repel"
    )
    var repelOnClick = true

    @Slider(
        title = "redaction.config.repel-radius",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.repel",
        min = 10f,
        max = 200f
    )
    var repelRadius = 60f

    @Slider(
        title = "redaction.config.repel-strength",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.repel",
        min = 0.1f,
        max = 3f,
        step = 0.05f
    )
    var repelStrength = 0.6f

    @Switch(
        title = "redaction.config.snow-fade-in",
        description = "redaction.config.snow-fade-in.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.opening"
    )
    var snowFadeIn = true

    @Switch(
        title = "redaction.config.snow-grow-in",
        description = "redaction.config.snow-grow-in.description",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.opening"
    )
    var snowGrowIn = false

    @Slider(
        title = "redaction.config.open-animation-speed",
        category = "redaction.config.category.snow",
        subcategory = "redaction.config.category.opening",
        min = 1f,
        max = 30f
    )
    var openAnimationSpeed = 8f

    init {
        addDependency("handFOV", "customHandFOV")

        listOf(
            "blackbarColor", "blackbarCutOff", "blackbarHideInChat", "blackbarHideAllInChat", "blackbarRestyleOtherMods",
            "blackbarItemColor", "blackbarNarrowSelection", "blackbarAnimate", "blackbarAnimationSpeed",
            "blackbarDividers", "blackbarDividerColor", "blackbarDividerThickness", "blackbarDividerHeight",
            "blackbarDividersBehind", "blackbarDividersOverSelection"
        ).forEach { addDependency(it, "blackbar") }
        addDependency("blackbarHideAllInChat", "blackbarHideInChat")
        addDependency("blackbarAnimationSpeed", "redaction.config.dependency.smooth-selection-or-hide-in-chat") {
            if (blackbarAnimate || blackbarHideInChat) Property.Display.SHOWN else Property.Display.DISABLED
        }
        listOf(
            "blackbarDividerColor",
            "blackbarDividerThickness",
            "blackbarDividerHeight",
            "blackbarDividersBehind",
            "blackbarDividersOverSelection"
        ).forEach { addDependency(it, "blackbarDividers") }

        listOf(
            "blackbarSlotKeybinds",
            "blackbarShortKeyNames",
            "slotNumberPosition",
            "slotNumberScale",
            "blackbarSlotNumberColor",
            "slotNumberShadow",
            "slotNumbersBehindItems",
            "blackbarInvertSlotNumbers"
        ).forEach { addDependency(it, "blackbarSlotNumbers") }
        addDependency("blackbarShortKeyNames", "blackbarSlotKeybinds")

        listOf(
            "particles", "snowColor", "snowSizeVariation", "snowSpeed", "snowGravity", "snowAboveDim", "snowGlow",
            "connectSnow", "lineMode", "lineDistance", "mouseRange", "rangeShape", "lineColor", "lineFlakeColors", "lineWidth",
            "lineWidthByDistance", "lineFade", "lineGlow",
            "snowParallax", "parallaxStrength", "parallaxSpeed", "parallaxFalloff", "parallaxFalloffRadius",
            "snowRepel", "repelOnClick", "repelRadius", "repelStrength",
            "snowFadeIn", "snowGrowIn", "openAnimationSpeed"
        ).forEach { addDependency(it, "addSnow") }
        listOf(
            "lineMode", "lineDistance", "mouseRange", "rangeShape", "lineColor", "lineFlakeColors", "lineWidth",
            "lineWidthByDistance", "lineFade", "lineGlow"
        ).forEach { addDependency(it, "connectSnow") }
        hideIf("lineDistance") { lineMode == LINES_TO_CURSOR }
        hideIf("mouseRange") { lineMode == LINES_ALL }
        listOf("parallaxStrength", "parallaxSpeed", "parallaxFalloff", "parallaxFalloffRadius").forEach { addDependency(it, "snowParallax") }
        addDependency("parallaxFalloffRadius", "parallaxFalloff")
        listOf("repelOnClick", "repelRadius", "repelStrength").forEach { addDependency(it, "snowRepel") }
        addDependency("openAnimationSpeed", "redaction.config.dependency.fade-in-or-grow-in") {
            if (snowFadeIn || snowGrowIn) Property.Display.SHOWN else Property.Display.DISABLED
        }

        //? if >1.8.9
        hideIf("blackbarInvertSlotNumbers") { true }
        //? if <1.21.8
        //listOf("snowGlow", "lineGlow", "blackbarRestyleOtherMods").forEach { hideIf(it) { true } }

        disableAllUnless("modEnabled")

        listOf("modEnabled", "addSnow", "snowGlow", "connectSnow", "lineGlow").forEach {
            addCallback(it, Runnable { PreviewMetadata.optionChanged() })
        }
        listOf("snowFadeIn", "snowGrowIn", "openAnimationSpeed").forEach {
            addCallback(it, Runnable { ParticleManager.replayOpening() })
        }
    }

    // live config previews have no stable API yet
    @OptIn(ExperimentalOneConfigUiApi::class)
    override fun onInitialized(tree: Tree) {
        tree.addMetadata("preview", ParticleManager.preview)
        tree.addMetadata("previewWidth", 240)
        tree.addMetadata("previewHeight", 240)
        PreviewMetadata.install(tree)
    }
}
