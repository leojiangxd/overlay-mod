package triangled.overlaymod.client.hud

import kotlin.math.roundToLong
import org.polyfrost.compose.render.RenderContext
import org.polyfrost.oneconfig.api.config.v1.annotations.Number
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.config.v1.annotations.Text
import triangled.overlaymod.client.utils.CompassDirection

class CoordinatesHud : MinecraftTextHud("overlaymod_coordinates.yml", "Coordinates", Category.INFO) {
    // --------------- CONFIGS ---------------
    @JvmField
    @Slider(title = "Precision", description = "Decimal places shown for each coordinate", min = 0f, max = 10f, step = 1f, subcategory = "Coordinates")
    var precision = 0

    @JvmField
    @Text(title = "Separator", description = "Text placed between each coordinate (horizontal layout only)", subcategory = "Coordinates")
    var separator = ", "

    @JvmField
    @Switch(title = "Vertical", description = "Stack X, Y and Z on their own lines with the axis signs in a right-aligned column", subcategory = "Layout")
    var vertical = false

    @JvmField
    @Number(title = "Sign Gap", description = "Space between the longest coordinate and the axis signs in the vertical layout", min = -16f, max = 64f, subcategory = "Layout")
    var signGap = 0f

    @JvmField
    @Number(title = "Row Gap", description = "Extra space between rows in the vertical layout", min = -8f, max = 32f, subcategory = "Layout")
    var rowGap = 0f

    @JvmField
    @Text(title = "X Prefix", description = "Text shown before the X coordinate", subcategory = "X")
    var prefixX = ""

    @JvmField
    @Text(title = "X Suffix", description = "Text shown after the X coordinate", subcategory = "X")
    var suffixX = ""

    @JvmField
    @Text(title = "Y Prefix", description = "Text shown before the Y coordinate", subcategory = "Y")
    var prefixY = ""

    @JvmField
    @Text(title = "Y Suffix", description = "Text shown after the Y coordinate", subcategory = "Y")
    var suffixY = ""

    @JvmField
    @Text(title = "Z Prefix", description = "Text shown before the Z coordinate", subcategory = "Z")
    var prefixZ = ""

    @JvmField
    @Text(title = "Z Suffix", description = "Text shown after the Z coordinate", subcategory = "Z")
    var suffixZ = ""

    @JvmField
    @Switch(title = "Axis Signs", description = "Show the axis sign after X and Z to indicate which way you are facing", subcategory = "Axis Signs")
    var axisSigns = true

    @JvmField
    @Text(title = "Sign Prefix", description = "Text shown before each axis sign", subcategory = "Axis Signs")
    var signPrefix = ""

    @JvmField
    @Text(title = "Sign Suffix", description = "Text shown after each axis sign", subcategory = "Axis Signs")
    var signSuffix = ""

    @JvmField
    @Text(title = "Positive Sign", description = "Text shown when the axis value is increasing", subcategory = "Axis Signs")
    var signPos = "⁽⁺⁾"

    @JvmField
    @Text(title = "Negative Sign", description = "Text shown when the axis value is decreasing", subcategory = "Axis Signs")
    var signNeg = "⁽⁻⁾"

    @JvmField
    @Text(title = "Neutral Sign", description = "Text shown when the axis is not changing. Leave empty to hide the sign", subcategory = "Axis Signs")
    var signNone = ""
    // ---------------------------------------

    private data class Row(val coordinate: String, val sign: String)

    private class VerticalLayout(val rows: List<Row>, val coordinateWidth: Float, val signWidth: Float)

    @Transient
    private var verticalLayout = VerticalLayout(emptyList(), 0f, 0f)

    override fun getText() = joined(currentRows())

    override fun previewText() = joined(rows(0.0, 64.0, 0.0, null))

    private fun joined(rows: List<Row>) = rows.joinToString(separator) { it.coordinate + it.sign }

    private fun signLabel(sign: Int): String {
        val text = when {
            sign > 0 -> signPos
            sign < 0 -> signNeg
            else -> signNone
        }
        return if (text.isEmpty()) "" else signPrefix + text + signSuffix
    }

    private fun coordinate(value: Double) =
        if (precision <= 0) value.roundToLong().toString() else "%.${precision}f".format(java.util.Locale.ROOT, value)

    private fun rows(x: Double, y: Double, z: Double, facing: CompassDirection?) = listOf(
        Row(prefixX + coordinate(x) + suffixX, facing?.let { signLabel(it.dx) } ?: ""),
        Row(prefixY + coordinate(y) + suffixY, ""),
        Row(prefixZ + coordinate(z) + suffixZ, facing?.let { signLabel(it.dz) } ?: ""),
    )

    private fun currentRows(): List<Row> {
        val player = player ?: return if (isEditing) rows(0.0, 64.0, 0.0, null) else emptyList()
        val facing = if (axisSigns) CompassDirection.fromYaw(player.getYRot(1f), true) else null
        return rows(player.x, player.y, player.z, facing)
    }

    private val rowStride get() = text.height() + rowGap

    override fun refresh() {
        if (!vertical) {
            verticalLayout = VerticalLayout(emptyList(), 0f, 0f)
            super.refresh()
            return
        }
        val rows = currentRows()
        val coordinateWidth = rows.maxOfOrNull { text.width(it.coordinate) } ?: 0f
        val signWidth = rows.filter { it.sign.isNotEmpty() }.maxOfOrNull { text.width(it.sign) } ?: 0f
        verticalLayout = VerticalLayout(rows, coordinateWidth, signWidth)
        val width = coordinateWidth + if (signWidth > 0) BASE_SIGN_GAP + signGap + signWidth else 0f
        val height = if (rows.isEmpty()) 0f else (rows.size - 1) * rowStride + text.height()
        setSize(width, height)
    }

    override fun hasContent() = if (vertical) verticalLayout.rows.isNotEmpty() else super.hasContent()

    override fun paint(renderContext: RenderContext, x: Float, y: Float) {
        if (!vertical) {
            super.paint(renderContext, x, y)
            return
        }
        val layout = verticalLayout
        val signColumnRight = x + layout.coordinateWidth + BASE_SIGN_GAP + signGap + layout.signWidth
        layout.rows.forEachIndexed { i, row ->
            val rowY = y + i * rowStride
            text.draw(renderContext, row.coordinate, x, rowY)
            if (row.sign.isNotEmpty()) {
                text.draw(renderContext, row.sign, signColumnRight - text.width(row.sign), rowY)
            }
        }
    }

    override fun defaultPosition() = Pair(2f, 2f)

    private companion object {
        // Sign Gap 0 means -1, so the sign starts 1 pixel into the coordinate.
        const val BASE_SIGN_GAP = -1f
    }
}
