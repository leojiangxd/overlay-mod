package triangled.overlaymod.gametest

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.concurrent.atomic.AtomicReference
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext
import net.minecraft.client.gui.screens.LevelLoadingScreen
import net.minecraft.client.gui.screens.ProgressScreen
import org.polyfrost.oneconfig.api.config.v1.ConfigManager
import org.polyfrost.oneconfig.api.hud.v1.Hud
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import triangled.overlaymod.client.OverlayModConfig
import triangled.overlaymod.client.hud.ArmorHud
import triangled.overlaymod.client.hud.ClockHud
import triangled.overlaymod.client.hud.CompassHud
import triangled.overlaymod.client.hud.CoordinatesHud
import triangled.overlaymod.client.hud.SprintingHud
import triangled.overlaymod.client.hud.StatusEffectsHud

class OverlayModClientGameTest : FabricClientGameTest {
    private companion object {
        val HUD_TYPES =
            listOf(
                CoordinatesHud::class.java,
                CompassHud::class.java,
                ClockHud::class.java,
                SprintingHud::class.java,
                StatusEffectsHud::class.java,
                ArmorHud::class.java,
            )
    }

    override fun runTest(context: ClientGameTestContext) {
        // A fresh config has no HUD on screen; add ours like a user would in the HUD editor
        context.runOnClient<RuntimeException> {
            for (type in HUD_TYPES) HudManager.addInstance(
                HudManager.getProvider(type)!!.make(null).apply { hidden = false }
            )
        }
        check(shownHuds(context).isEmpty()) {
            "no HUD before a world is loaded, got ${shownHuds(context)}"
        }

        val shownWhileLoading = AtomicReference<String?>()
        context.runOnClient<RuntimeException> {
            ClientTickEvents.END_CLIENT_TICK.register { minecraft ->
                val screen = minecraft.gui.screen()
                if (
                    (screen is LevelLoadingScreen || screen is ProgressScreen) &&
                        shownWhileLoading.get() == null
                ) {
                    overlayHuds().firstOrNull(::isShown)?.let {
                        shownWhileLoading.set("${it.title} over ${screen.javaClass.simpleName}")
                    }
                }
            }
        }

        context
            .worldBuilder()
            .adjustSettings { it.setAllowCommands(true) }
            .create()
            .use { world ->
                world.connection.waitForChunksRender()
                context.waitTicks(5)
                placeHuds(context)
                check(shownWhileLoading.get() == null) {
                    "no HUD over a loading screen, got ${shownWhileLoading.get()}"
                }

                check(shown<CoordinatesHud>(context)) {
                    "coordinates show in the world, HUD states: ${states(context)}"
                }
                check(shown<CompassHud>(context)) { "compass shows in the world" }
                check(shown<ClockHud>(context)) { "clock shows in the world" }
                check(!shown<SprintingHud>(context)) { "sprinting hidden while not sprinting" }
                check(!shown<StatusEffectsHud>(context)) { "status effects hidden without effects" }
                check(!shown<ArmorHud>(context)) { "armor hidden without armor" }
                context.takeScreenshot("overlay-1-world")

                context.input.holdKey { it.keySprint }
                context.waitTicks(5)
                check(shown<SprintingHud>(context)) { "sprinting shows while sprint is held" }
                context.input.releaseKey { it.keySprint }
                context.waitTicks(5)
                check(!shown<SprintingHud>(context)) { "sprinting hides once sprint is let go" }

                world.server.runCommand("effect give @a minecraft:speed 120 1")
                world.server.runCommand("effect give @a minecraft:poison 30 0")
                world.connection.waitForClientboundPackets()
                context.waitTicks(5)
                check(shown<StatusEffectsHud>(context)) {
                    "status effects show with active effects"
                }
                val widthBefore = effectsWidth(context)
                // Hiding particles also clears vanilla's showIcon flag, yet the effect is still
                // active
                world.server.runCommand("effect give @a minecraft:night_vision infinite 0 true")
                world.connection.waitForClientboundPackets()
                context.waitTicks(5)
                check(effectsWidth(context) > widthBefore) {
                    "an effect without particles still shows"
                }
                check(
                    context.computeOnClient<Boolean, RuntimeException> {
                        StatusEffectsHud.replacesVanilla()
                    }
                ) {
                    "vanilla effect icons are hidden while the status effects HUD shows"
                }

                for ((slot, item) in
                    listOf(
                        "head" to "diamond_helmet",
                        "chest" to "iron_chestplate",
                        "feet" to "golden_boots",
                    )) {
                    world.server.runCommand(
                        "item replace entity @a armor.$slot with minecraft:$item"
                    )
                }
                world.connection.waitForClientboundPackets()
                context.waitTicks(5)
                check(shown<ArmorHud>(context)) { "armor shows while wearing armor" }
                placeHuds(context) // again, now that armor and effects have a size
                context.waitTicks(220) // chat fades after 10 seconds, advancement toasts sooner
                context.takeScreenshot("overlay-2-effects-armor")

                context.runOnClient<RuntimeException> { setVertical(true) }
                context.waitTicks(2)
                placeHuds(context)
                context.waitTicks(2)
                context.takeScreenshot("overlay-2b-vertical")

                // A custom font family reaches every HUD, including those that draw their own text.
                // OneConfig only loads
                // fonts installed in its own fonts folder, loading in the background, so install
                // Windows' Arial there first
                context.runOnClient<RuntimeException> {
                    val fonts = ConfigManager.core().folder.resolve("OneConfig/fonts")
                    Files.createDirectories(fonts)
                    Files.copy(
                        Path.of("C:/Windows/Fonts/arial.ttf"),
                        fonts.resolve("arial.ttf"),
                        StandardCopyOption.REPLACE_EXISTING,
                    )
                    for (hud in overlayHuds()) hud.fontFamily = "Arial"
                }
                context.waitTicks(40)
                placeHuds(context)
                context.waitTicks(2)
                context.takeScreenshot("overlay-2c-custom-font")
                context.runOnClient<RuntimeException> {
                    for (hud in overlayHuds()) hud.fontFamily = ""
                    setVertical(false)
                }

                context.runOnClient<RuntimeException> { OverlayModConfig.enabled = false }
                context.waitTicks(5)
                check(shownHuds(context).isEmpty()) {
                    "no HUD while the mod is off, got ${shownHuds(context)}"
                }
                check(
                    !context.computeOnClient<Boolean, RuntimeException> {
                        StatusEffectsHud.replacesVanilla()
                    }
                ) {
                    "vanilla effect icons come back while the mod is off"
                }
                context.takeScreenshot("overlay-3-mod-off")
                context.runOnClient<RuntimeException> { OverlayModConfig.enabled = true }
            }
    }

    // Placed once the world shows, when OneConfig knows the screen and HUD sizes
    private fun placeHuds(context: ClientGameTestContext) =
        context.runOnClient<RuntimeException> {
            val width = HudManager.guiScreenWidth
            val height = HudManager.guiScreenHeight
            for (hud in overlayHuds()) {
                val (x, y) =
                    when (hud) {
                        is CoordinatesHud -> 4f to 4f
                        is CompassHud -> 4f to 40f
                        is ClockHud -> 4f to 52f
                        is SprintingHud -> 4f to 64f
                        is StatusEffectsHud -> width - hud.scaledWidth - 4f to 4f
                        else ->
                            width / 2f - 100f - hud.scaledWidth to
                                height - hud.scaledHeight - 2f // armor, left of the hotbar
                    }
                hud.setAbsolutePosition(x, y)
            }
        }

    private fun setVertical(vertical: Boolean) {
        for (hud in overlayHuds()) if (hud is CoordinatesHud || hud is ArmorHud)
            hud.tree.getProp("vertical")!!.setAs(vertical)
    }

    private fun effectsWidth(context: ClientGameTestContext) =
        context.computeOnClient<Float, RuntimeException> {
            overlayHuds().first { it is StatusEffectsHud }.scaledWidth
        }

    private fun overlayHuds(): List<Hud> =
        HudManager.activeInstances.filter { it.javaClass.name.startsWith("triangled.overlaymod.") }

    private fun isShown(hud: Hud) = !hud.hidden && hud.shouldShow()

    private fun states(context: ClientGameTestContext) =
        context.computeOnClient<String, RuntimeException> {
            overlayHuds().joinToString {
                "${it.title}(hidden=${it.hidden}, shouldShow=${it.shouldShow()})"
            }
        }

    private fun shownHuds(context: ClientGameTestContext) =
        context.computeOnClient<List<String>, RuntimeException> {
            overlayHuds().filter(::isShown).map { it.title }
        }

    private inline fun <reified T : Hud> shown(context: ClientGameTestContext) =
        context.computeOnClient<Boolean, RuntimeException> {
            HudManager.activeInstances.any { it is T && isShown(it) }
        }
}
