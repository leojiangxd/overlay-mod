package triangled.overlaymod.client

import net.fabricmc.api.ClientModInitializer
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import triangled.overlaymod.client.feature.BarrierVisibility
import triangled.overlaymod.client.feature.ChatPeek
import triangled.overlaymod.client.hud.ArmorHud
import triangled.overlaymod.client.hud.ClockHud
import triangled.overlaymod.client.hud.CompassHud
import triangled.overlaymod.client.hud.CoordinatesHud
import triangled.overlaymod.client.hud.SprintingHud
import triangled.overlaymod.client.hud.StatusEffectsHud

object OverlayModClient : ClientModInitializer {
	override fun onInitializeClient() {
		OverlayModConfig.preload()
		HudManager.register(CoordinatesHud())
		HudManager.register(CompassHud())
		HudManager.register(ClockHud())
		HudManager.register(SprintingHud())
		HudManager.register(StatusEffectsHud())
		HudManager.register(ArmorHud())
		StatusEffectsHud.init()
		ChatPeek.init()
		BarrierVisibility.init()
	}
}
