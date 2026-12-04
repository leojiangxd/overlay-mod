package triangled.overlaymod.client.feature

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.chunk.status.ChunkStatus
import triangled.overlaymod.client.OverlayModConfig

object BarrierVisibility {
    @JvmStatic
    var isVisible = false
        private set

    fun toggle() {
        if (!OverlayModConfig.enabled) return
        isVisible = !isVisible
        val minecraft = Minecraft.getInstance()
        reloadWorld(minecraft)
        if (OverlayModConfig.barrierShowMessage) {
            minecraft.player?.sendOverlayMessage(
                Component.literal("[Barrier Visibility: ${if (isVisible) "Enabled" else "Disabled"}]")
                    .withStyle(if (isVisible) ChatFormatting.GREEN else ChatFormatting.RED))
        }
    }

    fun init() {
        ClientTickEvents.END_CLIENT_TICK.register { minecraft ->
            if (isVisible && !OverlayModConfig.enabled) {
                isVisible = false
                reloadWorld(minecraft)
            }
        }
    }

    private fun reloadWorld(minecraft: Minecraft) {
        val level = minecraft.level ?: return
        val center = minecraft.player?.chunkPosition() ?: return
        val radius = minecraft.options.effectiveRenderDistance
        for (cx in center.x - radius..center.x + radius) for (cz in center.z - radius..center.z + radius) {
            val chunk = level.chunkSource.getChunk(cx, cz, ChunkStatus.FULL, false) ?: continue
            chunk.sections.forEachIndexed { i, section ->
                if (!section.hasOnlyAir() && section.maybeHas { it.`is`(Blocks.BARRIER) })
                    minecraft.levelExtractor.setSectionDirty(cx, level.getSectionYFromSectionIndex(i), cz)
            }
        }
    }
}
