package triangled.overlaymod.client.utils

// Formats seconds using a pattern like m:ss, where d/h/m/s are time units and \ escapes the next
// character.
object DurationFormatUtil {
  const val SECONDS_PER_MINUTE = 60L
  const val SECONDS_PER_HOUR = 3600L
  const val SECONDS_PER_DAY = 86400L
  private const val MINUTES_PER_HOUR = 60L
  private const val HOURS_PER_DAY = 24L

  fun format(seconds: Long, pattern: String) = buildString {
    var i = 0
    while (i < pattern.length) {
      val c = pattern[i]
      val value = unitValue(seconds, c)
      when {
        c == '\\' && i + 1 < pattern.length -> {
          append(pattern[i + 1])
          i += 2
        }
        value == null -> {
          append(c)
          i++
        }
        else -> {
          var run = 1
          while (i + run < pattern.length && pattern[i + run] == c) run++
          append(value.toString().padStart(run, '0'))
          i += run
        }
      }
    }
  }

  private fun unitValue(seconds: Long, unit: Char): Long? =
    when (unit) {
      'd' -> seconds / SECONDS_PER_DAY
      'h' -> seconds / SECONDS_PER_HOUR % HOURS_PER_DAY
      'm' -> seconds / SECONDS_PER_MINUTE % MINUTES_PER_HOUR
      's' -> seconds % SECONDS_PER_MINUTE
      else -> null
    }
}
