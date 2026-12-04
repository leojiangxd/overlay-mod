package triangled.overlaymod.client.utils

// Formats seconds using a pattern like m:ss, where d/h/m/s are time units and \ escapes the next character.
object DurationFormatUtil {
    fun format(seconds: Long, pattern: String?): String {
        if (pattern == null) return ""
        return buildString {
            var i = 0
            while (i < pattern.length) {
                val c = pattern[i]
                if (c == '\\' && i + 1 < pattern.length) {
                    append(pattern[i + 1])
                    i += 2
                    continue
                }
                val value = when (c) {
                    'd' -> seconds / 86400
                    'h' -> seconds / 3600 % 24
                    'm' -> seconds / 60 % 60
                    's' -> seconds % 60
                    else -> {
                        append(c)
                        i++
                        continue
                    }
                }
                var run = 1
                while (i + run < pattern.length && pattern[i + run] == c) run++
                append(value.toString().padStart(run, '0'))
                i += run
            }
        }
    }
}
