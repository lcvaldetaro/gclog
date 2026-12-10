package club.gepetto

/**
 * Formats a string template with the provided arguments.
 *
 * @param pattern The format string pattern.
 * @param args The arguments to substitute into the pattern.
 * @return The formatted string.
 */
internal actual fun formatString(pattern: String, args: Array<out Any?>): String {
    return java.lang.String.format(pattern, *args)
}

/**
 * Resolves the tag for the calling class from the call stack.
 *
 * @return The resolved tag, or null if it cannot be determined.
 */
internal actual fun getStackTag(): String? {
    val stackTrace = Throwable().stackTrace
    return stackTrace.firstOrNull {
        val className = it.className
        !className.startsWith("club.gepetto.GcLog")
    }?.className?.substringAfterLast('.')?.substringBefore('$')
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
        2 -> "V"
        3 -> "D"
        4 -> "I"
        5 -> "W"
        6 -> "E"
        else -> "D"
    }
    val logTag = tag ?: "GcLog"
    val msg = if (t != null) message + "\n" + t.stackTraceToString() else message
    println("[$level/$logTag] $msg")
}
