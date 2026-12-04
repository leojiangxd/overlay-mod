package triangled.overlaymod.client.hud

import org.polyfrost.oneconfig.api.hud.v1.HudManager
import org.polyfrost.oneconfig.api.hud.v1.TextHud

// A single line of text drawn by OneConfig's TextHud, hidden while there's nothing to show.
abstract class OverlayTextHud(id: String, title: String, category: Category) : TextHud(id, title, category, "") {
    @Transient
    private var shownText = ""

    init {
        padLeft = 0f
        padTop = 0f
        padRight = 0f
        padBottom = 0f
        showBackground = false
        showShadow = true
    }

    // Returns the text to show, or blank to hide the HUD.
    protected abstract fun liveText(): String

    // Returns sample text for the HUD editor when liveText is blank.
    protected abstract fun previewText(): String

    final override fun getText(): String {
        shownText = liveText().ifEmpty { if (HudManager.isPreviewing(this)) previewText() else "" }
        return shownText
    }

    protected open fun hasContent() = shownText.isNotEmpty()

    final override fun shouldShow() = overlayHudsVisible() && hasContent()
}
