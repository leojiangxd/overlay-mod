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
import org.polyfrost.compose.composables.align
import org.polyfrost.compose.composables.padding
import org.polyfrost.compose.composables.size
import org.polyfrost.compose.layout.PolyInsets
import org.polyfrost.compose.render.RenderContext
import org.polyfrost.oneconfig.api.hud.v1.Hud
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import triangled.overlaymod.client.OverlayModConfig
import triangled.overlaymod.client.utils.HudTextStyle

// Hidden while a world is still loading: OneConfig draws HUDs over screens, loading screens included.
internal fun overlayHudsVisible(): Boolean {
    val screen = Minecraft.getInstance().gui.screen()
    return OverlayModConfig.enabled && screen !is LevelLoadingScreen && screen !is ProgressScreen
}

abstract class OverlayHud(id: String, title: String, category: Category) : Hud(id, title, category) {
    protected data class Size(val width: Float, val height: Float)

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

    protected val isPreviewing get() = HudManager.isPreviewing(this)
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

    final override fun shouldShow() = overlayHudsVisible() && hasContent()

    override val alwaysRedraw get() = true

    override fun minimumSize() = Pair(padLeft + padRight + 1f, padTop + padBottom + 1f)

    @Composable
    override fun Content() {
        val size = contentSize.value
        val isStatic = staticWidth && staticW > 0f && staticH > 0f
        val box = if (isStatic) PolyModifier.size(staticW, staticH)
            else PolyModifier.size(size.width + padLeft + padRight, size.height + padTop + padBottom)
        val area = PolyModifier.size(size.width, size.height)
        // Outer box is not absolute because polycompose 3 ignores absolute children when sizing the HUD root.
        NodeBox(box) {
            NodeBox(hudBackground(box.absoluteAt(pushX.value, pushY.value)).padding(PolyInsets(padLeft, padTop, padRight, padBottom))) {
                content(if (isStatic) area.align(alignment) else area)
            }
        }
    }

    // Draws the HUD inside area, which is sized to the content and placed by OneConfig's padding and alignment.
    @Composable
    protected open fun content(area: PolyModifier) {
        NodeCanvas(area, true) { x, y, _, _ -> paint(this, x, y) }
    }

    override fun clone(): Hud {
        val copy = super.clone() as OverlayHud
        copy.contentSize = mutableStateOf(contentSize.value)
        copy.pushX = mutableStateOf(0f)
        copy.pushY = mutableStateOf(0f)
        return copy
    }
}
