package triangled.overlaymod.client.hud

import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.config.v1.annotations.Text
import triangled.overlaymod.client.utils.CompassDirection

class CompassHud : MinecraftTextHud("overlaymod_compass.yml", "Compass", Category.INFO) {
    // --------------- CONFIGS ---------------
    @JvmField
    @Switch(title = "Ordinal Directions", description = "Show NE/SE/SW/NW instead of N/E/S/W")
    var ordinalDirections = true

    @JvmField
    @Text(title = "North", description = "Text shown when facing north")
    var dirNorth = "ɴ"

    @JvmField
    @Text(title = "Northeast", description = "Text shown when facing northeast")
    var dirNorthEast = "ɴᴇ"

    @JvmField
    @Text(title = "East", description = "Text shown when facing east")
    var dirEast = "ᴇ"

    @JvmField
    @Text(title = "Southeast", description = "Text shown when facing southeast")
    var dirSouthEast = "sᴇ"

    @JvmField
    @Text(title = "South", description = "Text shown when facing south")
    var dirSouth = "s"

    @JvmField
    @Text(title = "Southwest", description = "Text shown when facing southwest")
    var dirSouthWest = "sᴡ"

    @JvmField
    @Text(title = "West", description = "Text shown when facing west")
    var dirWest = "ᴡ"

    @JvmField
    @Text(title = "Northwest", description = "Text shown when facing northwest")
    var dirNorthWest = "ɴᴡ"
    // ---------------------------------------

    override fun getText(): String {
        val player = player ?: return ""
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
