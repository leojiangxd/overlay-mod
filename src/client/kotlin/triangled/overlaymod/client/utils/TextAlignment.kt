package triangled.overlaymod.client.utils

enum class TextAlignment {
    LEFT,
    MIDDLE,
    RIGHT;

    fun align(extraSpace: Float) =
        when (this) {
            LEFT -> 0f
            MIDDLE -> extraSpace / 2f
            RIGHT -> extraSpace
        }
}
