package triangled.overlaymod.client.utils

object Subscript {
    fun of(text: String) =
        text.map { if (it in '0'..'9') '₀' + (it - '0') else it }.joinToString("")
}
