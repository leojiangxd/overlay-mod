package triangled.overlaymod.client

import com.mojang.blaze3d.platform.InputConstants
import java.util.function.Consumer
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.annotations.Color
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown
import org.polyfrost.oneconfig.api.config.v1.annotations.Keybind
import org.polyfrost.oneconfig.api.config.v1.annotations.MasterToggle
import org.polyfrost.oneconfig.api.config.v1.annotations.Number
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindHelper
import org.polyfrost.oneconfig.api.ui.v1.keybind.OneConfigKeybind
import triangled.overlaymod.client.feature.BarrierVisibility
import triangled.overlaymod.client.feature.ChatPeek
import triangled.overlaymod.client.utils.TextAlignment

// @JvmField keeps these as static fields: OneConfig reads them reflectively and the Java mixins read them directly.
object OverlayModConfig : Config("overlay-mod.json", "/assets/overlay-mod/icon.png", "Overlay Mod", Config.Category.HUD) {
    @JvmField
    @MasterToggle
    var enabled = true

    // ------------- Durability --------------
    // VISIBILITY

    @JvmField
    @Switch(title = "Durability Text", description = "Show the remaining durability over the item's durability bar", category = "Durability", subcategory = "Visibility")
    var durabilityShowText = true

    @JvmField
    @Switch(title = "Durability Bar", description = "Show the item's vanilla durability bar", category = "Durability", subcategory = "Visibility")
    var durabilityShowBar = true

    @JvmField
    @Switch(title = "Show At Full Durability", description = "Keep showing the durability on undamaged items", category = "Durability", subcategory = "Visibility")
    var durabilityShowAtFull = false

    // FORMAT

    @JvmField
    @Switch(title = "Show As Percentage", description = "Show remaining durability as a percentage instead of a count", category = "Durability", subcategory = "Format")
    var durabilityAsPercentage = false

    @JvmField
    @Switch(title = "Use Subscript", description = "Draw the durability using subscript digits", category = "Durability", subcategory = "Format")
    var durabilityUseSubscript = true

    @JvmField
    @Slider(title = "Normal Digit Limit", description = "Digits shown before switching to scientific notation", min = 1f, max = 10f, step = 1f, category = "Durability", subcategory = "Format")
    var durabilityNormalDigitLimit = 4

    @JvmField
    @Slider(title = "Subscript Digit Limit", description = "Digits shown before switching to scientific notation, in subscript", min = 1f, max = 10f, step = 1f, category = "Durability", subcategory = "Format")
    var durabilitySubscriptDigitLimit = 5

    // STYLE

    @JvmField
    @Switch(title = "Text Shadow", description = "Draw the durability text with the vanilla drop shadow", category = "Durability", subcategory = "Style")
    var durabilityShadow = true

    @JvmField
    @Switch(title = "Use Custom Color", description = "Use the colour below instead of the bar's own colour", category = "Durability", subcategory = "Style")
    var durabilityUseCustomColor = false

    @JvmField
    @Color(title = "Color", description = "Colour of the durability text when a custom colour is in use", category = "Durability", subcategory = "Style")
    var durabilityColor: PolyColor? = PolyColor(0xFFFFFFFF.toInt(), false, 1f)

    // POSITION

    @JvmField
    @Dropdown(title = "Alignment", description = "Where the durability text sits over the bar", category = "Durability", subcategory = "Position")
    var durabilityAlignment = TextAlignment.RIGHT

    @JvmField
    @Number(title = "X Offset", description = "Horizontal nudge, in scaled pixels", min = -32f, max = 32f, category = "Durability", subcategory = "Position")
    var durabilityXOffset = 0f

    @JvmField
    @Number(title = "Y Offset", description = "Vertical nudge, in scaled pixels", min = -32f, max = 32f, category = "Durability", subcategory = "Position")
    var durabilityYOffset = 0f

    @JvmField
    @Number(title = "Subscript Y Offset", description = "Extra vertical nudge applied only to subscript text", min = -32f, max = 32f, category = "Durability", subcategory = "Position")
    var durabilitySubscriptYOffset = 0f

    @JvmField
    @Number(title = "Exponent Y Offset", description = "Vertical nudge for the exponent marker in scientific notation", min = -32f, max = 32f, category = "Durability", subcategory = "Position")
    var durabilityExponentYOffset = 0f

    // -------------- CHAT PEEK --------------

    @JvmField
    @Switch(title = "Chat Peek", description = "Show chat without opening it", category = "Chat Peek", subcategory = "General")
    var chatPeekEnabled = true

    @JvmField
    @Switch(title = "Toggle Mode", description = "Press the peek key to toggle peeking instead of holding it", category = "Chat Peek", subcategory = "General")
    var chatPeekToggle = false

    @JvmField
    @Keybind(title = "Peek Chat", description = "Hold (or press, in toggle mode) to peek at chat", category = "Chat Peek", subcategory = "General")
    var chatPeekKey: OneConfigKeybind = KeybindHelper.builder()
        .key(InputConstants.KEY_Z)
        .action(Consumer<Boolean> { ChatPeek.setKeyHeld(it) })
        .register()

    @JvmField
    @Switch(title = "Scroll Chat", description = "Use the scroll wheel to scroll chat while peeking", category = "Chat Peek", subcategory = "General")
    var chatPeekScroll = true

    @JvmField
    @Slider(title = "Scroll Lines", description = "Lines scrolled while peeking", min = 1f, max = 20f, step = 1f, category = "Chat Peek", subcategory = "General")
    var chatPeekScrollLines = 7

    // --------- BARRIER VISIBILITY ---------

    @JvmField
    @Keybind(title = "Toggle Barrier Visibility", description = "Press to show or hide barrier blocks", category = "Barrier Visibility", subcategory = "General")
    var barrierToggleKey: OneConfigKeybind = KeybindHelper.builder()
        .key(InputConstants.KEY_GRAVE)
        .action(Runnable { BarrierVisibility.toggle() })
        .register()

    @JvmField
    @Switch(title = "Show Activation Message", description = "Show barrier visibility activation state in actionbar", category = "Barrier Visibility", subcategory = "General")
    var barrierShowMessage = true

    @JvmField
    @Switch(title = "Hide Barrier Particles", description = "Hide the barrier particles while barrier visibility is on", category = "Barrier Visibility", subcategory = "General")
    var barrierHideParticles = true
}
