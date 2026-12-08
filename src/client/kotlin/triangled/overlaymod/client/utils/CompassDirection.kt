package triangled.overlaymod.client.utils

import kotlin.math.roundToInt

// dx/dz: which way facing this direction moves along X and Z (-1, 0 or 1).
enum class CompassDirection(val dx: Int, val dz: Int) {
    NORTH(0, -1),
    NORTH_EAST(1, -1),
    EAST(1, 0),
    SOUTH_EAST(1, 1),
    SOUTH(0, 1),
    SOUTH_WEST(-1, 1),
    WEST(-1, 0),
    NORTH_WEST(-1, -1);

    companion object {
        fun fromYaw(yaw: Float, includeOrdinals: Boolean): CompassDirection {
            val sectorCount = if (includeOrdinals) entries.size else entries.size / 2
            val sectorIndex = ((yaw + 180f) / (360f / sectorCount)).roundToInt().mod(sectorCount)
            return entries[sectorIndex * (entries.size / sectorCount)]
        }
    }
}
