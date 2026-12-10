package club.gepetto

/**
 * Formats a string template with the provided arguments.
 *
 * @param pattern The format string pattern.
 * @param args The arguments to substitute into the pattern.
 * @return The formatted string.
 */
internal actual fun formatString(pattern: String, args: Array<out Any?>): String {
    var result = pattern
    for (arg in args) {
        val specifierRegex = "%[\\d\\.]*[a-zA-Z]".toRegex()
        val match = specifierRegex.find(result)
        if (match != null) {
            result = result.replaceFirst(match.value, arg.toString())
        } else {
            break
        }
    }
    return result
}

/**
 * Resolves the tag for the calling class from the call stack.
 *
 * @return The resolved tag, or null if it cannot be determined.
 */
internal actual fun getStackTag(): String? {
    return "GcLogWeb"
}

/**
 * Prints a log message to the platform-specific log destination.
 *
 * @param priority The log level/priority.
 * @param tag The tag associated with the log message.
 * @param message The message to log.
 * @param t An optional exception/throwable to log.
 */
internal actual fun platformLog(priority: Int, tag: String?, message: String, t: Throwable?) {
    val level = when (priority) {
        2 -> "VERBOSE"
        3 -> "DEBUG"
        4 -> "INFO"
        5 -> "WARN"
        6 -> "ERROR"
        else -> "DEBUG"
    }
    val logTag = tag ?: "GcLog"
    val msg = if (t != null) message + "\n" + t.toString() else message
    println("[$level/$logTag] $msg")
}
