package triangled.overlaymod.client.hud

import org.polyfrost.oneconfig.api.hud.v1.HudManager
import org.polyfrost.oneconfig.api.hud.v1.TextHud
import triangled.overlaymod.client.OverlayModConfig
import triangled.overlaymod.client.utils.hudsVisible

abstract class OverlayTextHud(id: String, title: String, category: Category) :
    TextHud(id, title, category, "") {
    @Transient private var shownText = ""

    init {
        padLeft = 0f
        padTop = 0f
        padRight = 0f
        padBottom = 0f
        showBackground = false
        showShadow = true
    }

    // Blank hides the HUD.
    protected abstract fun liveText(): String

    // Shown in the HUD editor while liveText is blank.
    protected abstract fun previewText(): String

    final override fun getText(): String {
        shownText = liveText().ifEmpty { if (HudManager.isPreviewing(this)) previewText() else "" }
        return shownText
    }

    protected open fun hasContent() = shownText.isNotEmpty()

    final override fun shouldShow() = hudsVisible(OverlayModConfig.enabled) && hasContent()
}
