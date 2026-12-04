package triangled.overlaymod.client.hud

import org.polyfrost.compose.render.RenderContext

abstract class MinecraftTextHud(id: String, title: String, category: Category) : OverlayHud(id, title, category) {
    @Transient
    private var displayedText = ""

    // Returns the text to show, or blank to hide the HUD.
    protected abstract fun getText(): String

    // Returns sample text for the HUD editor when getText is blank.
    protected abstract fun previewText(): String

    override fun refresh() {
        val currentText = getText()
        displayedText = if (currentText.isEmpty() && isEditing) previewText() else currentText
        setSize(text.width(displayedText), text.height())
    }

    override fun hasContent() = displayedText.isNotEmpty()

    override fun paint(renderContext: RenderContext, x: Float, y: Float) {
        text.draw(renderContext, displayedText, x, y)
    }
}
