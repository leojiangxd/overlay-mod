package triangled.overlaymod.client.utils

import java.io.IOException
import java.util.Optional
import java.util.concurrent.ConcurrentHashMap
import net.minecraft.client.Minecraft
import net.minecraft.resources.Identifier
import org.polyfrost.compose.render.PolyBitmap
import org.polyfrost.oneconfig.api.event.v1.EventManager
import org.polyfrost.oneconfig.api.event.v1.events.ResourceFinishedLoading

object SpriteCache {
    // Optional because ConcurrentHashMap can't hold null for missing textures.
    private val loadedBitmaps = ConcurrentHashMap<String, Optional<PolyBitmap>>()

    init {
        EventManager.register(ResourceFinishedLoading::class.java, Runnable { loadedBitmaps.clear() })
    }

    fun guiSprite(path: String) = texture(Identifier.withDefaultNamespace("textures/gui/sprites/$path.png"))

    fun sprite(sprite: Identifier) = texture(sprite.withPath { "textures/$it.png" })

    fun guiSpriteRotated(path: String): PolyBitmap? = loadedBitmaps
        .computeIfAbsent("rotated:$path") { Optional.ofNullable(guiSprite(path)?.let(::rotateClockwise)) }
        .orElse(null)

    private fun texture(texture: Identifier): PolyBitmap? = loadedBitmaps
        .computeIfAbsent(texture.toString()) { Optional.ofNullable(load(texture)) }
        .orElse(null)

    private fun load(texture: Identifier): PolyBitmap? {
        val resource = Minecraft.getInstance().resourceManager.getResource(texture).orElse(null) ?: return null
        return try {
            resource.open().use { PolyBitmap.decode(it.readAllBytes()) }
        } catch (_: IOException) {
            null
        }
    }

    private fun rotateClockwise(source: PolyBitmap): PolyBitmap {
        val width = source.width
        val height = source.height
        val sourcePixels = source.pixels
        val rotatedPixels = ByteArray(sourcePixels.size)
        for (y in 0 until height) {
            for (x in 0 until width) {
                sourcePixels.copyInto(rotatedPixels, (x * height + (height - 1 - y)) * 4, (y * width + x) * 4, (y * width + x) * 4 + 4)
            }
        }
        return PolyBitmap(height, width, rotatedPixels)
    }
}
