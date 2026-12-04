package triangled.overlaymod.client.hud

import net.minecraft.client.Minecraft
import org.polyfrost.oneconfig.api.hud.v1.Hud
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import triangled.overlaymod.client.mixin.BossHealthOverlayAccessor
import triangled.overlaymod.client.mixin.HudAccessor
import triangled.overlaymod.client.utils.Bounds

// Finds where boss bars sit on screen: VanillaHUD's boss bar HUD when that mod
// is installed, otherwise vanilla's own layout.
object BossBars {
    // Matched by name so VanillaHUD stays optional.
    private const val VANILLAHUD_BOSS_BAR = "org.polyfrost.vanillahud.hud.BossBarHud"
    private const val BAR_WIDTH = 182
    private const val BAR_HEIGHT = 5
    private const val NAME_HEIGHT = 9
    private const val BAR_SPACING = 19
    private const val FIRST_BAR_Y = 12
    private const val GAP = 1f

    fun pushBelow(hud: Hud, extraGap: Float): Float {
        val bars = screenBounds() ?: return 0f
        val hudBounds = Bounds.of(hud)
        if (!hudBounds.overlaps(bars)) return 0f
        val pushDown = maxOf(0f, bars.bottom + GAP + extraGap - hudBounds.top)
        return pushDown / maxOf(0.01f, hud.effectiveScale)
    }

    private fun screenBounds(): Bounds? {
        val vanillaHudBar = HudManager.activeInstances.firstOrNull { it.javaClass.name == VANILLAHUD_BOSS_BAR }
            ?: return vanillaBounds()
        return if (!vanillaHudBar.hidden && vanillaHudBar.shouldShow()) Bounds.of(vanillaHudBar) else null
    }

    private fun vanillaBounds(): Bounds? {
        val gui = Minecraft.getInstance().gui
        val overlay = (gui.hud as HudAccessor).bossOverlayField as BossHealthOverlayAccessor
        val barCount = overlay.events.size
        if (barCount == 0) return null
        // Vanilla stops adding bars once they reach a third of the screen height.
        var nextBarY = FIRST_BAR_Y.toFloat()
        var i = 0
        while (i < barCount && nextBarY < HudManager.guiScreenHeight / 3f) {
            nextBarY += BAR_SPACING
            i++
        }
        val screenCenterX = HudManager.guiScreenWidth / 2f
        return Bounds(screenCenterX - BAR_WIDTH / 2f, (FIRST_BAR_Y - NAME_HEIGHT).toFloat(),
            screenCenterX + BAR_WIDTH / 2f, nextBarY - BAR_SPACING + BAR_HEIGHT)
    }
}
