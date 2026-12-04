package triangled.overlaymod.client.hud

import net.minecraft.client.Minecraft
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.config.v1.annotations.Text
import triangled.overlaymod.client.utils.CompassDirection

class CompassHud : OverlayTextHud("overlaymod_compass.yml", "Compass", Category.INFO) {
    // --------------- CONFIGS ---------------
    @Switch(title = "Ordinal Directions", description = "Show NE/SE/SW/NW instead of N/E/S/W")
    var ordinalDirections = true

    @Text(title = "North", description = "Text shown when facing north")
    var dirNorth = "ɴ"

    @Text(title = "Northeast", description = "Text shown when facing northeast")
    var dirNorthEast = "ɴᴇ"

    @Text(title = "East", description = "Text shown when facing east")
    var dirEast = "ᴇ"

    @Text(title = "Southeast", description = "Text shown when facing southeast")
    var dirSouthEast = "sᴇ"

    @Text(title = "South", description = "Text shown when facing south")
    var dirSouth = "s"

    @Text(title = "Southwest", description = "Text shown when facing southwest")
    var dirSouthWest = "sᴡ"

    @Text(title = "West", description = "Text shown when facing west")
    var dirWest = "ᴡ"

    @Text(title = "Northwest", description = "Text shown when facing northwest")
    var dirNorthWest = "ɴᴡ"
    // ---------------------------------------

    override fun liveText(): String {
        val player = Minecraft.getInstance().player ?: return ""
        return directionText(CompassDirection.fromYaw(player.getYRot(1f), ordinalDirections))
    }

    override fun previewText() = directionText(CompassDirection.NORTH)

    private fun directionText(direction: CompassDirection) = when (direction) {
        CompassDirection.NORTH -> dirNorth
        CompassDirection.NORTH_EAST -> dirNorthEast
        CompassDirection.EAST -> dirEast
        CompassDirection.SOUTH_EAST -> dirSouthEast
        CompassDirection.SOUTH -> dirSouth
        CompassDirection.SOUTH_WEST -> dirSouthWest
        CompassDirection.WEST -> dirWest
        CompassDirection.NORTH_WEST -> dirNorthWest
    }

    override fun defaultPosition() = Pair(3f, 14f)
}
