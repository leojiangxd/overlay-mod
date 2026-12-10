package triangled.overlaymod.client.hud

import net.minecraft.client.Minecraft
import org.polyfrost.oneconfig.api.config.v1.annotations.Text
import org.polyfrost.oneconfig.api.hud.v1.HudManager

class SprintingHud : OverlayTextHud("overlaymod_sprinting.yml", "Sprinting", Category.PLAYER) {
  @Text(title = "Sprinting Text", description = "Text shown while sprint is toggled on")
  var sprintingText = "ꜱᴘʀɪɴᴛɪɴɢ"

  @Transient private var sprintToggled = false

  // The sprint key reads as released while a screen is open, so keep the last state there.
  override fun liveText(): String {
    val minecraft = Minecraft.getInstance()
    if (minecraft.player == null) return ""
    if (minecraft.gui.screen() == null) {
      sprintToggled = minecraft.options.keySprint.isDown
    }
    return if (sprintToggled) sprintingText else ""
  }

  override fun previewText() = sprintingText

  override fun defaultPosition() = Pair(HudManager.guiScreenWidth - scaledWidth - 2f, DEFAULT_Y)

  private companion object {
    const val DEFAULT_Y = 14f
  }
}
