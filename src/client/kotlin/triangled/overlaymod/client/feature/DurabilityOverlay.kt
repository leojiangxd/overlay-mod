package triangled.overlaymod.client.feature

import kotlin.math.pow
import kotlin.math.roundToInt
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.core.component.DataComponents
import net.minecraft.util.ARGB
import net.minecraft.world.item.ItemStack
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.compose.render.RenderContext
import triangled.overlaymod.client.OverlayModConfig
import triangled.overlaymod.client.utils.Subscript
import triangled.overlaymod.client.utils.TextAlignment

object DurabilityOverlay {
    private const val BAR_X_OFFSET = 2
    private const val BAR_Y_OFFSET = 13
    private const val BAR_WIDTH = 13
    private const val BAR_HEIGHT = 2
    private const val BAR_BACKGROUND_COLOR = 0xFF000000.toInt()
    private const val TEXT_SCALE = 0.5f
    private const val EXPONENT_SYMBOL = "ᴇ"

    private interface Target {
        fun fill(left: Float, top: Float, width: Float, height: Float, color: Int)

        fun text(text: String, x: Float, y: Float, scale: Float, color: Int, shadow: Boolean)
    }

    private class GuiTarget(val graphics: GuiGraphicsExtractor, val font: Font) : Target {
        override fun fill(left: Float, top: Float, width: Float, height: Float, color: Int) {
            graphics.fill(
                RenderPipelines.GUI,
                left.toInt(),
                top.toInt(),
                (left + width).toInt(),
                (top + height).toInt(),
                color,
            )
        }

        override fun text(
            text: String,
            x: Float,
            y: Float,
            scale: Float,
            color: Int,
            shadow: Boolean,
        ) {
            val pose = graphics.pose()
            pose.pushMatrix()
            pose.translate(x, y)
            pose.scale(scale, scale)
            graphics.text(font, text, 0, 0, color, shadow)
            pose.popMatrix()
        }
    }

    private class CanvasTarget(val renderContext: RenderContext) : Target {
        override fun fill(left: Float, top: Float, width: Float, height: Float, color: Int) {
            renderContext.rect(left, top, width, height, PolyColor(color, false, 1f), 0f)
        }

        override fun text(
            text: String,
            x: Float,
            y: Float,
            scale: Float,
            color: Int,
            shadow: Boolean,
        ) {
            renderContext.mcText(text, x, y, color, shadow, scale)
        }
    }

    private data class DurabilityText(val text: String, val subscript: Boolean)

    @JvmStatic
    fun render(graphics: GuiGraphicsExtractor, font: Font, stack: ItemStack, x: Int, y: Int) =
        draw(GuiTarget(graphics, font), font, stack, x.toFloat(), y.toFloat())

    fun render(renderContext: RenderContext, font: Font, stack: ItemStack, x: Float, y: Float) =
        draw(CanvasTarget(renderContext), font, stack, x, y)

    private fun draw(target: Target, font: Font, stack: ItemStack, x: Float, y: Float) {
        val barLeft = x + BAR_X_OFFSET
        val barTop = y + BAR_Y_OFFSET
        val barVisible = stack.isBarVisible

        if (OverlayModConfig.durabilityShowBar && barVisible) {
            drawBar(target, stack, barLeft, barTop)
        }
        if (
            !OverlayModConfig.durabilityShowText ||
                (!barVisible && !OverlayModConfig.durabilityShowAtFull)
        )
            return

        val label = durabilityText(stack) ?: return

        val textWidth = font.width(label.text) * TEXT_SCALE
        val textHeight = font.lineHeight * TEXT_SCALE

        val alignment = OverlayModConfig.durabilityAlignment
        val textX =
            barLeft +
                alignment.align(BAR_WIDTH - textWidth) +
                (if (alignment == TextAlignment.MIDDLE) 0.25f else 0f)
        var textY = barTop - textHeight + 0.5f
        if (label.subscript) {
            textY -= 0.5f + OverlayModConfig.durabilitySubscriptYOffset
        }
        if (!OverlayModConfig.durabilityShowBar || !barVisible) {
            textY += 2f
        }

        drawText(
            target,
            font,
            label,
            textColor(stack),
            textX + OverlayModConfig.durabilityXOffset,
            textY - OverlayModConfig.durabilityYOffset,
        )
    }

    private fun drawBar(target: Target, stack: ItemStack, left: Float, top: Float) {
        target.fill(left, top, BAR_WIDTH.toFloat(), BAR_HEIGHT.toFloat(), BAR_BACKGROUND_COLOR)
        target.fill(left, top, stack.barWidth.toFloat(), 1f, ARGB.opaque(stack.barColor))
    }

    private fun textColor(stack: ItemStack): Int {
        val customColor = OverlayModConfig.durabilityColor?.argb ?: 0xFFFFFFFF.toInt()
        val rgb =
            if (OverlayModConfig.durabilityUseCustomColor) customColor and 0xFFFFFF
            else stack.barColor
        return ARGB.color(ARGB.alpha(customColor), rgb)
    }

    private fun drawText(
        target: Target,
        font: Font,
        label: DurabilityText,
        color: Int,
        originX: Float,
        originY: Float,
    ) {
        val shadow = OverlayModConfig.durabilityShadow
        val text = label.text
        val exponentIndex = if (label.subscript) text.indexOf(EXPONENT_SYMBOL) else -1
        if (exponentIndex < 0) {
            target.text(text, originX, originY, TEXT_SCALE, color, shadow)
            return
        }

        val baseDigits = text.substring(0, exponentIndex)
        val exponentDigits = text.substring(exponentIndex + EXPONENT_SYMBOL.length)
        val exponentYShift =
            (1f - OverlayModConfig.durabilityExponentYOffset).roundToInt() * TEXT_SCALE
        var cursorX = originX
        target.text(baseDigits, cursorX, originY, TEXT_SCALE, color, shadow)
        cursorX += font.width(baseDigits) * TEXT_SCALE
        target.text(EXPONENT_SYMBOL, cursorX, originY + exponentYShift, TEXT_SCALE, color, shadow)
        cursorX += font.width(EXPONENT_SYMBOL) * TEXT_SCALE
        target.text(exponentDigits, cursorX, originY, TEXT_SCALE, color, shadow)
    }

    private fun durabilityText(stack: ItemStack): DurabilityText? {
        if (stack.maxDamage == 0 || stack.components.has(DataComponents.UNBREAKABLE)) return null
        val remainingDurability = stack.maxDamage - stack.damageValue

        if (OverlayModConfig.durabilityAsPercentage) {
            val percentage = (remainingDurability / stack.maxDamage.toDouble() * 100).toInt()
            if (percentage >= 100 && !OverlayModConfig.durabilityShowAtFull) return null
            return DurabilityText("$percentage%", false)
        }

        val subscript = OverlayModConfig.durabilityUseSubscript
        val digitLimit =
            if (subscript) OverlayModConfig.durabilitySubscriptDigitLimit
            else OverlayModConfig.durabilityNormalDigitLimit
        val maxPlainValue = 10.0.pow(digitLimit).toLong()

        val formatted =
            if (remainingDurability < maxPlainValue) remainingDurability.toString()
            else "%.0e".format(remainingDurability.toDouble()).replace("e+0", EXPONENT_SYMBOL)

        return DurabilityText(if (subscript) Subscript.of(formatted) else formatted, subscript)
    }
}
