package triangled.overlaymod.client.hud

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.screens.LevelLoadingScreen
import net.minecraft.client.gui.screens.ProgressScreen
import net.minecraft.client.player.LocalPlayer
import org.polyfrost.compose.composables.NodeBox
import org.polyfrost.compose.composables.NodeCanvas
import org.polyfrost.compose.composables.PolyModifier
import org.polyfrost.compose.composables.absoluteAt
import org.polyfrost.compose.composables.size
import org.polyfrost.compose.render.RenderContext
import org.polyfrost.oneconfig.api.hud.v1.Hud
import org.polyfrost.oneconfig.api.hud.v1.HudAnchor
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import triangled.overlaymod.client.OverlayModConfig
import triangled.overlaymod.client.utils.HudTextStyle

abstract class OverlayHud(id: String, title: String, category: Category) : Hud(id, title, category) {
    protected data class Size(val width: Float, val height: Float)

    protected data class Layout(val originX: Float, val originY: Float, val boxWidth: Float, val boxHeight: Float) {
        // Covers the whole HUD box, for canvases that draw relative to the origin.
        val fullArea get() = PolyModifier.size(boxWidth, boxHeight).absoluteAt(0f, 0f)
    }

    @Transient
    private var contentSize: MutableState<Size> = mutableStateOf(Size(1f, 1f))
    @Transient
    private var pushX = mutableStateOf(0f)
    @Transient
    private var pushY = mutableStateOf(0f)

    init {
        showBackground = false
        showShadow = true
    }

    // Rebuilt every update() so it follows the HUD's text options.
    @Transient
    protected var text = HudTextStyle(this)
        private set

    protected val isEditing get() = HudManager.isEditing
    protected val mcFont: Font get() = Minecraft.getInstance().font
    protected val player: LocalPlayer? get() = Minecraft.getInstance().player

    protected abstract fun refresh()

    // Draws the HUD. Each HUD overrides this or content() to draw itself.
    protected open fun paint(renderContext: RenderContext, x: Float, y: Float) {}

    protected fun setSize(width: Float, height: Float) {
        contentSize.value = Size(maxOf(1f, width), maxOf(1f, height))
    }

    // Moves the whole HUD, background included, without changing its saved position.
    protected fun setPush(x: Float, y: Float) {
        pushX.value = x
        pushY.value = y
    }

    override fun update(): Boolean {
        text = HudTextStyle(this)
        refresh()
        return true
    }

    // Whether the HUD has anything to draw right now.
    protected open fun hasContent() = true

    final override fun shouldShow(): Boolean {
        val screen = Minecraft.getInstance().gui.screen()
        return OverlayModConfig.enabled && screen !is LevelLoadingScreen && screen !is ProgressScreen && hasContent()
    }

    override val alwaysRedraw get() = true

    override fun minimumSize() = Pair(padLeft + padRight + 1f, padTop + padBottom + 1f)

    private fun layout(measuredSize: Size): Layout {
        val paddedWidth = measuredSize.width + padLeft + padRight
        val paddedHeight = measuredSize.height + padTop + padBottom
        if (!(staticWidth && staticW > 0f && staticH > 0f)) {
            return Layout(padLeft, padTop, paddedWidth, paddedHeight)
        }
        val anchor = HudAnchor.of(alignment)
        return Layout(
            padLeft + (staticW - paddedWidth) * fractionX(anchor),
            padTop + (staticH - paddedHeight) * fractionY(anchor),
            staticW,
            staticH,
        )
    }

    @Composable
    override fun Content() {
        val layout = layout(contentSize.value)
        val size = PolyModifier.size(layout.boxWidth, layout.boxHeight)
        // Outer box is not absolute because polycompose 3 ignores absolute children when sizing the HUD root.
        NodeBox(size) {
            NodeBox(hudBackground(size.absoluteAt(pushX.value, pushY.value))) {
                content(layout)
            }
        }
    }

    @Composable
    protected open fun content(layout: Layout) {
        NodeCanvas(layout.fullArea, true) { x, y, _, _ ->
            paint(this, x + layout.originX, y + layout.originY)
        }
    }

    override fun clone(): Hud {
        val copy = super.clone() as OverlayHud
        copy.contentSize = mutableStateOf(contentSize.value)
        copy.pushX = mutableStateOf(0f)
        copy.pushY = mutableStateOf(0f)
        return copy
    }

    private companion object {
        fun fractionX(anchor: HudAnchor) = when (anchor) {
            HudAnchor.TopLeft, HudAnchor.Left, HudAnchor.BottomLeft, HudAnchor.Auto -> 0f
            HudAnchor.Top, HudAnchor.Center, HudAnchor.Bottom -> 0.5f
            HudAnchor.TopRight, HudAnchor.Right, HudAnchor.BottomRight -> 1f
        }

        fun fractionY(anchor: HudAnchor) = when (anchor) {
            HudAnchor.TopLeft, HudAnchor.Top, HudAnchor.TopRight, HudAnchor.Auto -> 0f
            HudAnchor.Left, HudAnchor.Center, HudAnchor.Right -> 0.5f
            HudAnchor.BottomLeft, HudAnchor.Bottom, HudAnchor.BottomRight -> 1f
        }
    }
}
