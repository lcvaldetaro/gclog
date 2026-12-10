package club.gepetto

import platform.Foundation.NSLog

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

internal actual fun getStackTag(): String? = "GcLogIos"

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
    val fullMessage = if (t != null) "[$level/$logTag] $message\n${t.message}" else "[$level/$logTag] $message"
    NSLog("%s", fullMessage)
}
