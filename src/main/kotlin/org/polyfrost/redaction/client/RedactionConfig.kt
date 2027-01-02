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
        title = "Global Mod Toggle",
    )
    var modEnabled = true

    @Switch(
        title = "Disable Hand Item Lighting",
        description = "Render the held item and hand at full brightness.",
        subcategory = "Hand"
    )
    var disableHandLighting = false

    @Switch(
        title = "Custom Hand FOV",
        description = "Uses an alternate field of view value for your hand and held item.",
        subcategory = "Hand"
    )
    var customHandFOV = false

    @Slider(
        title = "Hand FOV",
        subcategory = "Hand",
        min = 10f,
        max = 170f
    )
    var handFOV = 125

    val clampedHandFOV get() = handFOV.coerceIn(10, 170)

    @Switch(
        title = "Rejoin Last Server Button",
        description = "Adds a title screen button that rejoins the last server you played on.",
        subcategory = "Title Screen"
    )
    var lastServerJoined = false

    @Include var lastServerIP = ""

    @Switch(
        title = "Blackbar",
        description = "Replaces the hotbar texture with a flat bar.",
        category = "Blackbar",
        subcategory = "Bar"
    )
    var blackbar = false

    @Color(
        title = "Bar Color",
        description = "Supports gradient colors!",
        category = "Blackbar",
        subcategory = "Bar",
        gradient = true
    )
    var blackbarColor = PolyColor.rgba(0, 0, 0, 64).withGradient(true, PolyColor.rgba(0, 0, 0, 128).argb)

    @Switch(
        title = "Fit to Hotbar",
        description = "Makes the bar hotbar-width instead of full width.",
        category = "Blackbar",
        subcategory = "Bar"
    )
    var blackbarCutOff = false

    @Switch(
        title = "Hide in Chat",
        description = "Slides the bar down when chat is opened.",
        category = "Blackbar",
        subcategory = "Bar"
    )
    var blackbarHideInChat = true

    @Switch(
        title = "Hide Fully",
        description = "Slides everything, instead of just the background",
        category = "Blackbar",
        subcategory = "Bar"
    )
    var blackbarHideAllInChat = true

    @Switch(
        title = "Compatibility mode",
        description = "Draws slot frames from other mods in the bar's style.",
        category = "Blackbar",
        subcategory = "Bar"
    )
    var blackbarRestyleOtherMods = true

    @Color(
        title = "Selection Color",
        description = "Supports gradient colors!",
        category = "Blackbar",
        subcategory = "Selection",
        gradient = true
    )
    var blackbarItemColor = PolyColor.rgba(255, 255, 255, 128).withGradient(true, PolyColor.WHITE.argb)

    @Switch(
        title = "Slot Sized Selection",
        description = "Makes the selection exactly one slot wide.",
        category = "Blackbar",
        subcategory = "Selection"
    )
    var blackbarNarrowSelection = false

    @Switch(
        title = "Smooth Selection",
        description = "Slides the selection between slots instead of jumping.",
        category = "Blackbar",
        subcategory = "Selection"
    )
    var blackbarAnimate = true

    @Slider(
        title = "Animation Speed",
        description = "Speed of the selection box and hiding animations.",
        category = "Blackbar",
        subcategory = "Selection",
        min = 5f,
        max = 100f
    )
    var blackbarAnimationSpeed = 20f

    @Switch(
        title = "Slot Dividers",
        category = "Blackbar",
        subcategory = "Dividers"
    )
    var blackbarDividers = false

    @Color(
        title = "Divider Color",
        description = "Supports gradient colors!",
        category = "Blackbar",
        subcategory = "Dividers",
        gradient = true
    )
    var blackbarDividerColor = PolyColor.rgba(255, 255, 255, 128)

    @Slider(
        title = "Divider Thickness",
        category = "Blackbar",
        subcategory = "Dividers",
        min = 0.25f,
        max = 4f,
        step = 0.25f
    )
    var blackbarDividerThickness = 0.5f

    @Slider(
        title = "Divider Height",
        category = "Blackbar",
        subcategory = "Dividers",
        min = 1f,
        max = 22f,
        step = 1f
    )
    var blackbarDividerHeight = 11f

    @Switch(
        title = "Dividers Behind Bar",
        description = "Draws the dividers under the bar, so the bar's color tints them.",
        category = "Blackbar",
        subcategory = "Dividers"
    )
    var blackbarDividersBehind = false

    @Switch(
        title = "Always Show Dividers",
        description = "Draws all dividers on top of the selection instead of hiding covered ones.",
        category = "Blackbar",
        subcategory = "Dividers"
    )
    var blackbarDividersOverSelection = false

    @Switch(
        title = "Slot Numbers",
        category = "Slot Numbers",
        subcategory = "Labels"
    )
    var blackbarSlotNumbers = false

    @Switch(
        title = "Show Keybinds",
        description = "Shows the key bound to each slot instead of its number.",
        category = "Slot Numbers",
        subcategory = "Labels"
    )
    var blackbarSlotKeybinds = true

    @Switch(
        title = "Short Key Names",
        description = "Left Shift becomes LS, Mouse 4 -> M4",
        category = "Slot Numbers",
        subcategory = "Labels"
    )
    var blackbarShortKeyNames = true

    @Dropdown(
        title = "Position",
        description = "Where the label is placed.",
        category = "Slot Numbers",
        subcategory = "Appearance",
        options = ["Top Left", "Top Right", "Bottom Left", "Bottom Right", "Center", "Top Center", "Bottom Center", "Center Left", "Center Right"]
    )
    var slotNumberPosition = 0

    @Slider(
        title = "Scale",
        category = "Slot Numbers",
        subcategory = "Appearance",
        min = 0.5f,
        max = 2f,
        step = 0.05f
    )
    var slotNumberScale = 1f

    @Color(
        title = "Color",
        category = "Slot Numbers",
        subcategory = "Appearance"
    )
    var blackbarSlotNumberColor = PolyColor.rgb(255, 255, 255)

    @Switch(
        title = "Text Shadow",
        category = "Slot Numbers",
        subcategory = "Appearance"
    )
    var slotNumberShadow = false

    @Switch(
        title = "Behind Items",
        description = "Draws the labels under the items instead of over them.",
        category = "Slot Numbers",
        subcategory = "Appearance"
    )
    var slotNumbersBehindItems = false

    @Switch(
        title = "Invert Colors",
        description = "Inverts whatever is behind the label.",
        category = "Slot Numbers",
        subcategory = "Appearance"
    )
    var blackbarInvertSlotNumbers = true

    @Switch(
        title = "Inventory Snow",
        description = "Adds moving particles in inventory screens.",
        category = "Snow",
        subcategory = "Snow"
    )
    var addSnow = false

    @Slider(
        title = "Snow Amount",
        description = "How many flakes can be on screen.",
        category = "Snow",
        subcategory = "Snow",
        min = 50f,
        max = 1000f
    )
    var particles = 100

    @Color(
        title = "Snow Color",
        description = "Use a gradient for multiple flake colors.",
        category = "Snow",
        subcategory = "Snow",
        gradient = true
    )
    var snowColor = PolyColor.rgb(255, 255, 255)

    @Slider(
        title = "Size Variation",
        category = "Snow",
        subcategory = "Snow",
        min = 0f,
        max = 1f,
        step = 0.05f
    )
    var snowSizeVariation = 0.8f

    @Slider(
        title = "Drift Speed",
        description = "How quickly the snow moves around.",
        category = "Snow",
        subcategory = "Snow",
        min = 0f,
        max = 5f,
        step = 0.05f
    )
    var snowSpeed = 1f

    @Slider(
        title = "Gravity Strength",
        category = "Snow",
        subcategory = "Snow",
        min = -2f,
        max = 2f,
        step = 0.05f
    )
    var snowGravity = 0f

    @Switch(
        title = "Draw Above Dimming",
        description = "Draws the snow over the darkening",
        category = "Snow",
        subcategory = "Snow"
    )
    var snowAboveDim = true

    @Switch(
        title = "Snow Glow",
        description = "Adds a soft glow around the snow. Menu blur must be on!",
        category = "Snow",
        subcategory = "Snow"
    )
    var snowGlow = false

    @Switch(
        title = "Draw Lines",
        description = "Connects particles with lines.",
        category = "Snow",
        subcategory = "Lines"
    )
    var connectSnow = true

    @Dropdown(
        title = "Line Connection Mode",
        category = "Snow",
        subcategory = "Lines",
        options = ["All Flakes", "Around Cursor", "To Cursor"]
    )
    var lineMode = LINES_ALL

    @Slider(
        title = "Line Distance",
        description = "How close two particles must be to connect.",
        category = "Snow",
        subcategory = "Lines",
        min = 10f,
        max = 150f
    )
    var lineDistance = 50f

    @Slider(
        title = "Cursor Range",
        description = "How close to the cursor a particle must be to draw a line.",
        category = "Snow",
        subcategory = "Lines",
        min = 10f,
        max = 300f
    )
    var mouseRange = 70f

    @Dropdown(
        title = "Range Shape",
        description = "Whether Line Distance and Cursor Range is calculated using a circle or a square.",
        category = "Snow",
        subcategory = "Lines",
        options = ["Circle", "Square"]
    )
    var rangeShape = SHAPE_CIRCLE

    @Color(
        title = "Line Color",
        category = "Snow",
        subcategory = "Lines"
    )
    var lineColor = PolyColor.rgb(255, 255, 255)

    @Switch(
        title = "Use Flake Colors",
        description = "Colors each line with the particle colors instead of Line Color.",
        category = "Snow",
        subcategory = "Lines"
    )
    var lineFlakeColors = false

    @Slider(
        title = "Line Width",
        category = "Snow",
        subcategory = "Lines",
        min = 0.1f,
        max = 5f,
        step = 0.1f
    )
    var lineWidth = 1f

    @Switch(
        title = "Thin With Distance",
        description = "Lines get thinner if they are starting to go out of range.",
        category = "Snow",
        subcategory = "Lines"
    )
    var lineWidthByDistance = true

    @Switch(
        title = "Fade With Distance",
        description = "Lines get less bright if they are starting to go out of range.",
        category = "Snow",
        subcategory = "Lines"
    )
    var lineFade = true

    @Switch(
        title = "Line Glow",
        description = "Gives the lines a glow. Needs menu blur!",
        category = "Snow",
        subcategory = "Lines"
    )
    var lineGlow = false

    @Switch(
        title = "Parallax",
        description = "Move particles around based on cursor position.",
        category = "Snow",
        subcategory = "Parallax"
    )
    var snowParallax = true

    @Slider(
        title = "Parallax Strength",
        description = "How far the particles shift.",
        category = "Snow",
        subcategory = "Parallax",
        min = 1f,
        max = 50f
    )
    var parallaxStrength = 25f

    @Slider(
        title = "Parallax Smoothing",
        description = "How fast the parallax eases.",
        category = "Snow",
        subcategory = "Parallax",
        min = 1f,
        max = 50f
    )
    var parallaxSpeed = 25f

    @Switch(
        title = "Stronger Near Cursor",
        description = "Flakes near the cursor shift more, rather than evenly.",
        category = "Snow",
        subcategory = "Parallax"
    )
    var parallaxFalloff = true

    @Slider(
        title = "Parallax Falloff Radius",
        category = "Snow",
        subcategory = "Parallax",
        min = 20f,
        max = 400f
    )
    var parallaxFalloffRadius = 250f

    @Switch(
        title = "Cursor Repel",
        description = "Push particles around. Hold right click to pull them in instead.",
        category = "Snow",
        subcategory = "Repel"
    )
    var snowRepel = true

    @Switch(
        title = "Only While Clicking",
        description = "Only pushes while left click is held. Right click still pulls.",
        category = "Snow",
        subcategory = "Repel"
    )
    var repelOnClick = true

    @Slider(
        title = "Repel Radius",
        category = "Snow",
        subcategory = "Repel",
        min = 10f,
        max = 200f
    )
    var repelRadius = 60f

    @Slider(
        title = "Repel Strength",
        category = "Snow",
        subcategory = "Repel",
        min = 0.1f,
        max = 3f,
        step = 0.05f
    )
    var repelStrength = 0.6f

    @Switch(
        title = "Fade In",
        description = "Fades everything in when a screen opens.",
        category = "Snow",
        subcategory = "Opening"
    )
    var snowFadeIn = true

    @Switch(
        title = "Grow In",
        description = "scales everything in when a screen opens.",
        category = "Snow",
        subcategory = "Opening"
    )
    var snowGrowIn = false

    @Slider(
        title = "Opening Speed",
        category = "Snow",
        subcategory = "Opening",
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
        addDependency("blackbarAnimationSpeed", "Smooth Selection or Hide in Chat") {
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
        addDependency("lineColor", "Use Flake Colors or Line Connection Mode") {
            if (lineFlakeColors && lineMode != LINES_TO_CURSOR) Property.Display.DISABLED else Property.Display.SHOWN
        }
        hideIf("lineDistance") { lineMode == LINES_TO_CURSOR }
        hideIf("mouseRange") { lineMode == LINES_ALL }
        listOf("parallaxStrength", "parallaxSpeed", "parallaxFalloff", "parallaxFalloffRadius").forEach { addDependency(it, "snowParallax") }
        addDependency("parallaxFalloffRadius", "parallaxFalloff")
        listOf("repelOnClick", "repelRadius", "repelStrength").forEach { addDependency(it, "snowRepel") }
        addDependency("openAnimationSpeed", "Fade In or Grow In") {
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
