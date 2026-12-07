package triangled.overlaymod.client.utils

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.LevelLoadingScreen
import net.minecraft.client.gui.screens.ProgressScreen

// OneConfig draws HUDs over every screen, loading screens included.
fun hudsVisible(modEnabled: Boolean): Boolean {
    val screen = Minecraft.getInstance().gui.screen()
    return modEnabled && screen !is LevelLoadingScreen && screen !is ProgressScreen
}
