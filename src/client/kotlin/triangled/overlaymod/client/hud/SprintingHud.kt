package triangled.overlaymod.client.hud

import net.minecraft.client.Minecraft
import org.polyfrost.oneconfig.api.config.v1.annotations.Text
import org.polyfrost.oneconfig.api.hud.v1.HudManager

class SprintingHud : OverlayTextHud("overlaymod_sprinting.yml", "Sprinting", Category.PLAYER) {
    // --------------- CONFIGS ---------------
    @Text(title = "Sprinting Text", description = "Text shown while sprint is toggled on")
    var sprintingText = "ꜱᴘʀɪɴᴛɪɴɢ"
    // ---------------------------------------

    @Transient
    private var sprintToggled = false

    // Shows the sprint text while sprint is toggled on; keeps its state in menus.
    override fun liveText(): String {
        val minecraft = Minecraft.getInstance()
        if (minecraft.player == null) return ""
        if (minecraft.gui.screen() == null) {
            sprintToggled = minecraft.options.keySprint.isDown
        }
        return if (sprintToggled) sprintingText else ""
    }

    override fun previewText() = sprintingText

    override fun defaultPosition() = Pair(HudManager.guiScreenWidth - scaledWidth - 2f, 14f)
}
