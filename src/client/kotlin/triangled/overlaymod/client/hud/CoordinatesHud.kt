package triangled.overlaymod.client.hud

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import java.util.Locale
import kotlin.math.roundToLong
import net.minecraft.client.Minecraft
import org.polyfrost.compose.composables.NodeBox
import org.polyfrost.compose.composables.NodeCanvas
import org.polyfrost.compose.composables.PolyModifier
import org.polyfrost.compose.composables.align
import org.polyfrost.compose.composables.padding
import org.polyfrost.compose.composables.size
import org.polyfrost.compose.layout.PolyInsets
import org.polyfrost.oneconfig.api.config.v1.annotations.Number
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.config.v1.annotations.Text
import org.polyfrost.oneconfig.api.hud.v1.Hud
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import triangled.overlaymod.client.utils.CompassDirection
import triangled.overlaymod.client.utils.HudTextStyle

class CoordinatesHud : OverlayTextHud("overlaymod_coordinates.yml", "Coordinates", Category.INFO) {
    @Slider(
        title = "Precision",
        description = "Decimal places shown for each coordinate",
        min = 0f,
        max = 10f,
        step = 1f,
        subcategory = "Coordinates",
    )
    var precision = 0

    @Text(
        title = "Separator",
        description = "Text placed between each coordinate (horizontal layout only)",
        subcategory = "Coordinates",
    )
    var separator = ", "

    @Switch(
        title = "Vertical",
        description =
            "Stack X, Y and Z on their own lines with the axis signs in a right-aligned column",
        subcategory = "Layout",
    )
    var vertical = false

    @Number(
        title = "Sign Gap",
        description =
            "Space between the longest coordinate and the axis signs in the vertical layout",
        min = -16f,
        max = 64f,
        subcategory = "Layout",
    )
    var signGap = 0f

    @Number(
        title = "Row Gap",
        description = "Extra space between rows in the vertical layout",
        min = -8f,
        max = 32f,
        subcategory = "Layout",
    )
    var rowGap = 0f

    @Text(title = "X Prefix", description = "Text shown before the X coordinate", subcategory = "X")
    var prefixX = ""

    @Text(title = "X Suffix", description = "Text shown after the X coordinate", subcategory = "X")
    var suffixX = ""

    @Text(title = "Y Prefix", description = "Text shown before the Y coordinate", subcategory = "Y")
    var prefixY = ""

    @Text(title = "Y Suffix", description = "Text shown after the Y coordinate", subcategory = "Y")
    var suffixY = ""

    @Text(title = "Z Prefix", description = "Text shown before the Z coordinate", subcategory = "Z")
    var prefixZ = ""

    @Text(title = "Z Suffix", description = "Text shown after the Z coordinate", subcategory = "Z")
    var suffixZ = ""

    @Switch(
        title = "Axis Signs",
        description = "Show the axis sign after X and Z to indicate which way you are facing",
        subcategory = "Axis Signs",
    )
    var axisSigns = true

    @Text(
        title = "Sign Prefix",
        description = "Text shown before each axis sign",
        subcategory = "Axis Signs",
    )
    var signPrefix = ""

    @Text(
        title = "Sign Suffix",
        description = "Text shown after each axis sign",
        subcategory = "Axis Signs",
    )
    var signSuffix = ""

    @Text(
        title = "Positive Sign",
        description = "Text shown when the axis value is increasing",
        subcategory = "Axis Signs",
    )
    var signPos = "⁽⁺⁾"

    @Text(
        title = "Negative Sign",
        description = "Text shown when the axis value is decreasing",
        subcategory = "Axis Signs",
    )
    var signNeg = "⁽⁻⁾"

    @Text(
        title = "Neutral Sign",
        description = "Text shown when the axis is not changing. Leave empty to hide the sign",
        subcategory = "Axis Signs",
    )
    var signNone = ""

    private data class Row(val coordinate: String, val sign: String)

    private data class VerticalLayout(
        val rows: List<Row>,
        val signColumnRight: Float,
        val rowStride: Float,
        val width: Float,
        val height: Float,
    )

    // Set only in the vertical layout, which TextHud can't draw (right-aligned sign column).
    @Transient private var verticalLayout: MutableState<VerticalLayout?> = mutableStateOf(null)
    @Transient private var text = HudTextStyle(this)

    override fun liveText() = joined(currentRows())

    override fun previewText() = joined(rows(0.0, 64.0, 0.0, null))

    private fun joined(rows: List<Row>) = rows.joinToString(separator) { it.coordinate + it.sign }

    private fun signLabel(sign: Int): String {
        val text =
            when {
                sign > 0 -> signPos
                sign < 0 -> signNeg
                else -> signNone
            }
        return if (text.isEmpty()) "" else signPrefix + text + signSuffix
    }

    private fun coordinate(value: Double) =
        if (precision <= 0) value.roundToLong().toString()
        else "%.${precision}f".format(Locale.ROOT, value)

    private fun rows(x: Double, y: Double, z: Double, facing: CompassDirection?) =
        listOf(
            Row(prefixX + coordinate(x) + suffixX, facing?.let { signLabel(it.dx) } ?: ""),
            Row(prefixY + coordinate(y) + suffixY, ""),
            Row(prefixZ + coordinate(z) + suffixZ, facing?.let { signLabel(it.dz) } ?: ""),
        )

    private fun currentRows(): List<Row> {
        val player =
            Minecraft.getInstance().player
                ?: return if (HudManager.isPreviewing(this)) rows(0.0, 64.0, 0.0, null)
                else emptyList()
        val facing = if (axisSigns) CompassDirection.fromYaw(player.getYRot(1f), true) else null
        return rows(player.x, player.y, player.z, facing)
    }

    override fun update(): Boolean {
        if (!vertical) {
            verticalLayout.value = null
            return super.update()
        }
        text = HudTextStyle(this)
        val rows = currentRows()
        val coordinateWidth = rows.maxOfOrNull { text.width(it.coordinate) } ?: 0f
        val signWidth =
            rows.filter { it.sign.isNotEmpty() }.maxOfOrNull { text.width(it.sign) } ?: 0f
        val signColumnRight = coordinateWidth + BASE_SIGN_GAP + signGap + signWidth
        val rowStride = text.height() + rowGap
        val width = if (signWidth > 0) signColumnRight else coordinateWidth
        val height = if (rows.isEmpty()) 0f else (rows.size - 1) * rowStride + text.height()
        verticalLayout.value =
            VerticalLayout(rows, signColumnRight, rowStride, maxOf(1f, width), maxOf(1f, height))
        return true
    }

    override fun hasContent() = verticalLayout.value?.rows?.isNotEmpty() ?: super.hasContent()

    @Composable
    override fun Content() {
        val layout = verticalLayout.value ?: return super.Content()
        val padding = PolyInsets(padLeft, padTop, padRight, padBottom)
        val isStatic = staticWidth && staticW > 0f && staticH > 0f
        NodeBox(
            if (isStatic) hudBackground().size(staticW, staticH).padding(padding)
            else hudBackground().padding(padding)
        ) {
            val area = PolyModifier.size(layout.width, layout.height)
            NodeCanvas(if (isStatic) area.align(alignment) else area, true) { x, y, _, _ ->
                layout.rows.forEachIndexed { i, row ->
                    val rowY = y + i * layout.rowStride
                    text.draw(this, row.coordinate, x, rowY)
                    if (row.sign.isNotEmpty())
                        text.draw(
                            this,
                            row.sign,
                            x + layout.signColumnRight - text.width(row.sign),
                            rowY,
                        )
                }
            }
        }
    }

    override fun clone(): Hud =
        (super.clone() as CoordinatesHud).also { it.verticalLayout = mutableStateOf(null) }

    override fun defaultPosition() = Pair(2f, 2f)

    private companion object {
        // Sign Gap 0 means -1, so the sign starts 1 pixel into the coordinate.
        const val BASE_SIGN_GAP = -1f
    }
}
