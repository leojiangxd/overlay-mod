package triangled.overlaymod.client.hud

import kotlin.math.PI
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.util.ARGB
import net.minecraft.util.Mth
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import org.polyfrost.compose.minecraft.mc.McSprites
import org.polyfrost.compose.render.FilterQuality
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.compose.render.RenderContext
import org.polyfrost.oneconfig.api.config.v1.annotations.Color
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown
import org.polyfrost.oneconfig.api.config.v1.annotations.Number
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.config.v1.annotations.Text
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.platform.VanillaHud
import org.polyfrost.oneconfig.api.ui.v1.platform.VanillaHudElement
import triangled.overlaymod.client.OverlayModConfig
import triangled.overlaymod.client.utils.Bounds
import triangled.overlaymod.client.utils.DurationFormatUtil
import triangled.overlaymod.client.utils.HudTextStyle
import triangled.overlaymod.client.utils.Subscript
import triangled.overlaymod.client.utils.TextAlignment

class StatusEffectsHud :
    OverlayHud("overlaymod_status_effects.yml", "Status Effects", Category.PLAYER) {
    @Switch(
        title = "Hide Vanilla Effects",
        description =
            "Hide the vanilla effect icons in the top-right corner while this HUD is shown",
        subcategory = "Visibility",
    )
    var hideVanilla = true

    @Switch(
        title = "Move Below Boss Bars",
        description = "Move the HUD down while boss bars above it would overlap it",
        subcategory = "Visibility",
    )
    var belowBossBars = true

    @Number(
        title = "Boss Bar Y Offset",
        description = "Extra space below the boss bars when the HUD is moved down",
        min = -64f,
        max = 64f,
        subcategory = "Visibility",
    )
    var bossBarYOffset = 1.5f

    @Switch(
        title = "Render Effect Background",
        description = "Draw the effect background behind each icon",
        subcategory = "Visibility",
    )
    var renderBackground = true

    @Switch(
        title = "Separate Negative Effects",
        description = "Put harmful effects on their own row below beneficial ones",
        subcategory = "Visibility",
    )
    var separateNegative = true

    @Switch(
        title = "Show Amplifier",
        description = "Show the effect level on the icon",
        subcategory = "Visibility",
    )
    var renderAmplifier = true

    @Switch(
        title = "Subscript Amplifier",
        description = "Draw the effect level using subscript digits",
        subcategory = "Visibility",
    )
    var subscriptAmplifier = true

    @Switch(
        title = "Show Duration",
        description = "Show the time remaining under each icon",
        subcategory = "Visibility",
    )
    var renderDuration = true

    @Text(title = "Seconds Format", description = "Under a minute", subcategory = "Text")
    var secondsFormat = "0:ss"

    @Text(title = "Minutes Format", description = "Under ten minutes", subcategory = "Text")
    var minutesFormat = "m:ss"

    @Text(
        title = "Long Minutes Format",
        description = "Ten minutes up to an hour",
        subcategory = "Text",
    )
    var minutesFormatLong = "m\\m"

    @Text(title = "Hours Format", description = "An hour up to a day", subcategory = "Text")
    var hourFormat = "h\\h"

    @Text(title = "Days Format", description = "A day or longer", subcategory = "Text")
    var dayFormat = "d\\d"

    @Text(title = "Amplifier Prefix", description = "Text before the level", subcategory = "Text")
    var amplifierText = ""

    @Text(
        title = "Ambient Amplifier Prefix",
        description = "Text before the level of a beacon/conduit effect",
        subcategory = "Text",
    )
    var ambientAmplifierText = ""

    @Text(title = "Duration Prefix", description = "Text before the duration", subcategory = "Text")
    var durationText = ""

    @Text(
        title = "Ambient Duration Prefix",
        description = "Text before the duration of a beacon/conduit effect",
        subcategory = "Text",
    )
    var ambientDurationText = ""

    @Text(
        title = "Expiring Prefix",
        description = "Text before the duration once the effect is about to run out",
        subcategory = "Text",
    )
    var expirationText = ""

    @Slider(
        title = "Expiring Threshold",
        description = "Seconds left at which an effect counts as expiring and starts blinking",
        min = 0f,
        max = 59f,
        step = 1f,
        subcategory = "Text",
    )
    var expirationDuration = 10

    @Color(title = "Ambient Amplifier Color", subcategory = "Style")
    var ambientAmplifierColor = PolyColor(0xFFFFFF55.toInt(), false, 1f)

    @Color(title = "Ambient Duration Color", subcategory = "Style")
    var ambientDurationColor = PolyColor(0xFFFFFF55.toInt(), false, 1f)

    @Color(title = "Expiring Color", subcategory = "Style")
    var expirationColor = PolyColor(0xFFFF5555.toInt(), false, 1f)

    @Dropdown(
        title = "Row Alignment",
        description = "How a shorter row lines up against the longer one",
        subcategory = "Layout",
    )
    var rowAlignment = TextAlignment.MIDDLE

    @Slider(
        title = "Effect Gap",
        description = "Space between icons",
        min = -8f,
        max = 16f,
        step = 1f,
        subcategory = "Layout",
    )
    var effectGap = 2

    @Number(
        title = "Row Gap",
        description = "Space between the beneficial and harmful rows",
        min = -24f,
        max = 64f,
        subcategory = "Layout",
    )
    var rowGap = 6.5f

    @Number(title = "Amplifier Scale", min = 0.1f, max = 4f, subcategory = "Layout")
    var amplifierScale = 0.5f

    @Number(title = "Amplifier X Offset", min = -32f, max = 32f, subcategory = "Layout")
    var amplifierXOffset = 0.5f

    @Number(
        title = "Amplifier Y Offset",
        description = "Positive moves up",
        min = -32f,
        max = 32f,
        subcategory = "Layout",
    )
    var amplifierYOffset = 0.5f

    @Number(title = "Duration Scale", min = 0.1f, max = 4f, subcategory = "Layout")
    var durationScale = 1f

    @Number(title = "Duration X Offset", min = -32f, max = 32f, subcategory = "Layout")
    var durationXOffset = 0.5f

    @Number(
        title = "Duration Y Offset",
        description = "Positive moves up",
        min = -32f,
        max = 32f,
        subcategory = "Layout",
    )
    var durationYOffset = 3.5f

    private class Slot(val effect: MobEffectInstance, val x: Float, val y: Float)

    private class LabelStyle(
        val textStyle: HudTextStyle,
        val scale: Float,
        val xOffset: Float,
        val yOffset: Float,
    ) {
        fun at(
            slot: Slot,
            labelText: String,
            lineTop: Float,
            extraYOffset: Float,
            color: PolyColor,
        ): Label {
            val x = (SLOT_SIZE - textStyle.width(labelText, scale)) / 2f + scale * (0.5f + xOffset)
            val y =
                lineTop +
                    (LINE_HEIGHT - textStyle.height(scale)) / 2f +
                    scale * (extraYOffset - yOffset)
            return Label(labelText, slot.x + x, slot.y + y, this, color)
        }
    }

    private class Label(
        val text: String,
        val x: Float,
        val y: Float,
        val style: LabelStyle,
        val color: PolyColor,
    ) {
        val bounds
            get() = style.textStyle.bounds(text, x, y, style.scale)

        fun draw(renderContext: RenderContext) =
            style.textStyle.draw(renderContext, text, x, y, color, style.scale)
    }

    private class Frame(val slots: List<Slot>, val labels: List<Label>, val bounds: Bounds)

    @Transient private var displayedFrame = EMPTY_FRAME

    private fun rows(): List<List<MobEffectInstance>> {
        val effects = activeEffects().ifEmpty { if (isPreviewing) PREVIEW_EFFECTS else emptyList() }
        if (!separateNegative) return listOf(effects)
        val (beneficial, harmful) = effects.partition { it.effect.value().isBeneficial }
        return if (beneficial.isEmpty()) listOf(harmful) else listOf(beneficial, harmful)
    }

    private fun activeEffects() = player?.activeEffects?.sorted() ?: emptyList()

    private fun rowWidth(count: Int) =
        if (count == 0) 0f else (count - 1) * (SLOT_SIZE + effectGap) + SLOT_SIZE.toFloat()

    private fun slots(rows: List<List<MobEffectInstance>>): List<Slot> {
        val rowAreaWidth = maxOf(SLOT_SIZE.toFloat(), rows.maxOfOrNull { rowWidth(it.size) } ?: 0f)
        return rows.flatMapIndexed { rowIndex, effects ->
            val startX = rowAlignment.align(rowAreaWidth - rowWidth(effects.size))
            val y = rowIndex * (SLOT_SIZE + rowGap)
            effects.mapIndexed { i, effect ->
                Slot(effect, startX + i * (SLOT_SIZE + effectGap), y)
            }
        }
    }

    private fun labels(slots: List<Slot>): List<Label> {
        val amplifierStyle = LabelStyle(text, amplifierScale, amplifierXOffset, amplifierYOffset)
        val durationStyle = LabelStyle(text, durationScale, durationXOffset, durationYOffset)
        val amplifierYShift = if (subscriptAmplifier) -1.5f else 0f
        return buildList {
            for (slot in slots) {
                val effect = slot.effect
                if (renderAmplifier && effect.amplifier > 0) {
                    val color = if (effect.isAmbient) ambientAmplifierColor else text.textColor
                    add(
                        amplifierStyle.at(
                            slot,
                            amplifierLabel(effect),
                            AMPLIFIER_BASELINE,
                            amplifierYShift,
                            color,
                        )
                    )
                }
                if (renderDuration) {
                    add(
                        durationStyle.at(
                            slot,
                            durationLabel(effect),
                            DURATION_BASELINE,
                            1f,
                            durationColor(effect),
                        )
                    )
                }
            }
        }
    }

    private fun bounds(slots: List<Slot>, labels: List<Label>): Bounds {
        val padding = if (renderBackground) 0f else ICON_PADDING.toFloat()
        val slotAreas = slots.map {
            Bounds.ofSize(
                it.x + padding,
                it.y + padding,
                SLOT_SIZE - 2 * padding,
                SLOT_SIZE - 2 * padding,
            )
        }
        return (slotAreas + labels.map { it.bounds }).reduceOrNull(Bounds::union)
            ?: EMPTY_FRAME.bounds
    }

    override fun refresh() {
        val slots = slots(rows())
        displayedFrame =
            if (slots.isEmpty()) EMPTY_FRAME
            else labels(slots).let { Frame(slots, it, bounds(slots, it)) }
        setSize(displayedFrame.bounds.width, displayedFrame.bounds.height)
        setPush(
            0f,
            if (belowBossBars && !isPreviewing) BossBars.pushBelow(this, bossBarYOffset) else 0f,
        )
    }

    override fun hasContent() = displayedFrame.slots.isNotEmpty()

    override fun defaultPosition() = Pair((HudManager.guiScreenWidth - scaledWidth) / 2f, 2f)

    override fun paint(renderContext: RenderContext, x: Float, y: Float) {
        val frame = displayedFrame
        val offsetX = x - frame.bounds.left
        val offsetY = y - frame.bounds.top
        renderContext.translate(offsetX, offsetY)
        if (renderBackground) {
            frame.slots.forEach { drawBackground(renderContext, it) }
        }
        frame.slots.forEach { drawIcon(renderContext, it) }
        frame.labels.forEach { it.draw(renderContext) }
        renderContext.translate(-offsetX, -offsetY)
    }

    private fun drawBackground(renderContext: RenderContext, slot: Slot) {
        val sprite =
            McSprites.guiSprite(
                if (slot.effect.isAmbient) EFFECT_BACKGROUND_AMBIENT else EFFECT_BACKGROUND
            ) ?: return
        renderContext.image(
            sprite,
            slot.x,
            slot.y,
            SLOT_SIZE.toFloat(),
            SLOT_SIZE.toFloat(),
            FilterQuality.None,
        )
    }

    private fun drawIcon(renderContext: RenderContext, slot: Slot) {
        val sprite =
            McSprites.atlasSprite(
                net.minecraft.client.gui.Hud.getMobEffectSprite(slot.effect.effect).toString()
            ) ?: return
        val tint = PolyColor(ARGB.white(iconAlpha(slot.effect)), false, 1f)
        renderContext.image(
            sprite,
            slot.x + ICON_PADDING,
            slot.y + ICON_PADDING,
            ICON_SIZE.toFloat(),
            ICON_SIZE.toFloat(),
            0f,
            0f,
            1f,
            1f,
            tint,
            FilterQuality.None,
        )
    }

    // Vanilla's blink formula for expiring effects.
    private fun iconAlpha(effect: MobEffectInstance): Float {
        if (!effect.endsWithin((expirationDuration + 1) * TICKS_PER_SECOND)) return 1f
        val ticksLeft = effect.duration
        val blinkWeight = 10 - ticksLeft / TICKS_PER_SECOND
        return Mth.clamp(ticksLeft / 10f / 5f * 0.5f, 0f, 0.5f) +
            Mth.cos((ticksLeft * PI.toFloat() / 5f).toDouble()) *
                Mth.clamp(blinkWeight / 10f * 0.25f, 0f, 0.25f)
    }

    private fun isExpiringSoon(effect: MobEffectInstance) =
        !effect.isInfiniteDuration && effect.duration / TICKS_PER_SECOND <= expirationDuration

    private fun durationColor(effect: MobEffectInstance) =
        when {
            isExpiringSoon(effect) -> expirationColor
            effect.isAmbient -> ambientDurationColor
            else -> text.textColor
        }

    private fun amplifierLabel(effect: MobEffectInstance): String {
        val level = (effect.amplifier + 1).toString()
        return (if (effect.isAmbient) ambientAmplifierText else amplifierText) +
            if (subscriptAmplifier) Subscript.of(level) else level
    }

    private fun durationLabel(effect: MobEffectInstance): String {
        val prefix = durationText + if (effect.isAmbient) ambientDurationText else ""
        if (effect.isInfiniteDuration) return "$prefix∞"
        val seconds = (effect.duration / TICKS_PER_SECOND).toLong()
        if (seconds >= 86400L * 99) return durationText
        val expiringPrefix = if (seconds < 60 && isExpiringSoon(effect)) expirationText else ""
        return prefix + expiringPrefix + DurationFormatUtil.format(seconds, pattern(seconds))
    }

    private fun pattern(seconds: Long) =
        when {
            seconds >= 86400 -> dayFormat
            seconds >= 3600 -> hourFormat
            seconds >= 600 -> minutesFormatLong
            seconds >= 60 -> minutesFormat
            else -> secondsFormat
        }

    companion object {
        private const val SLOT_SIZE = 24
        private const val ICON_PADDING = 3
        private const val ICON_SIZE = 18
        private const val TICKS_PER_SECOND = 20
        private const val LINE_HEIGHT = 9f
        private const val AMPLIFIER_BASELINE = 8f
        private const val DURATION_BASELINE = 23f
        private const val EFFECT_BACKGROUND = "hud/effect_background"
        private const val EFFECT_BACKGROUND_AMBIENT = "hud/effect_background_ambient"
        private val EMPTY_FRAME =
            Frame(
                emptyList(),
                emptyList(),
                Bounds.ofSize(0f, 0f, SLOT_SIZE.toFloat(), SLOT_SIZE.toFloat()),
            )
        private val PREVIEW_EFFECTS =
            listOf(
                    MobEffectInstance(MobEffects.SPEED, TICKS_PER_SECOND * 185, 1),
                    MobEffectInstance(MobEffects.STRENGTH, TICKS_PER_SECOND * 45),
                    MobEffectInstance(MobEffects.REGENERATION, TICKS_PER_SECOND * 8, 0, true, true),
                    MobEffectInstance(MobEffects.POISON, TICKS_PER_SECOND * 12, 2),
                )
                .sorted()

        private var vanillaHidden: AutoCloseable? = null

        fun replacesVanilla() =
            OverlayModConfig.enabled &&
                HudManager.activeInstances.any {
                    it is StatusEffectsHud && it.hideVanilla && !it.hidden
                }

        @OptIn(ExperimentalOneConfigUiApi::class)
        fun init() =
            ClientTickEvents.END_CLIENT_TICK.register {
                val hide = replacesVanilla()
                if (hide && vanillaHidden == null) {
                    vanillaHidden = VanillaHud.hide(VanillaHudElement.STATUS_EFFECTS, this)
                } else if (!hide) {
                    vanillaHidden?.close()
                    vanillaHidden = null
                }
            }
    }
}
