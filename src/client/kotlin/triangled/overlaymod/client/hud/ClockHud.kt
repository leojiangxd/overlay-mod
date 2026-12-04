package triangled.overlaymod.client.hud

import java.time.DateTimeException
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import org.polyfrost.oneconfig.api.config.v1.annotations.Text
import org.polyfrost.oneconfig.api.hud.v1.HudManager

class ClockHud : MinecraftTextHud("overlaymod_clock.yml", "Clock", Category.INFO) {
    // --------------- CONFIGS ---------------
    @JvmField
    @Text(title = "Format", description = "Date/time pattern, for example h:mm a. Wrap literal text in single quotes")
    var format = "h:mm"
    // ---------------------------------------

    @Transient
    private var cachedPattern: String? = null
    @Transient
    private var cachedFormatter: DateTimeFormatter? = null

    override fun getText(): String {
        val formatter = formatter() ?: return ""
        return try {
            ZonedDateTime.now().format(formatter)
        } catch (_: DateTimeException) {
            cachedFormatter = null
            ""
        }
    }

    private fun formatter(): DateTimeFormatter? {
        if (format != cachedPattern) {
            cachedPattern = format
            cachedFormatter = try {
                DateTimeFormatter.ofPattern(format)
            } catch (_: IllegalArgumentException) {
                null
            }
        }
        return cachedFormatter
    }

    override fun previewText() = "12:00"

    override fun defaultPosition() = Pair(HudManager.guiScreenWidth - scaledWidth - 2f, 2f)
}
