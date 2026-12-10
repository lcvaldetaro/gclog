package club.gepetto

import kotlin.jvm.JvmStatic

public object GcLog {
    public open class Tree {
        /**
         * Logs a message with the specified priority, tag, message, and throwable.
         *
         * @param priority The log level/priority.
         * @param tag The tag associated with the log message.
         * @param message The message to log.
         * @param t An optional exception/throwable to log.
         */
        public open fun log(priority: Int, tag: String?, message: String, t: Throwable?) {}

        /**
         * Logs a verbose message.
         *
         * @param message The message to log.
         * @param args Optional arguments for formatting the message.
         */
        public open fun v(message: String, vararg args: Any?) = log(2, null, message, null)

        /**
         * Logs a verbose message with an associated Throwable.
         *
         * @param t The throwable to log.
         * @param message The message to log.
         * @param args Optional arguments for formatting the message.
         */
        public open fun v(t: Throwable, message: String, vararg args: Any?) = log(2, null, message, t)

        /**
         * Logs a verbose Throwable.
         *
         * @param t The throwable to log.
         */
        public open fun v(t: Throwable) = log(2, null, "", t)

        /**
         * Logs a debug message.
         *
         * @param message The message to log.
         * @param args Optional arguments for formatting the message.
         */
        public open fun d(message: String, vararg args: Any?) = log(3, null, message, null)

        /**
         * Logs a debug message with an associated Throwable.
         *
         * @param t The throwable to log.
         * @param message The message to log.
         * @param args Optional arguments for formatting the message.
         */
        public open fun d(t: Throwable, message: String, vararg args: Any?) = log(3, null, message, t)

        /**
         * Logs a debug Throwable.
         *
         * @param t The throwable to log.
         */
        public open fun d(t: Throwable) = log(3, null, "", t)

        /**
         * Logs an info message.
         *
         * @param message The message to log.
         * @param args Optional arguments for formatting the message.
         */
        public open fun i(message: String, vararg args: Any?) = log(4, null, message, null)

        /**
         * Logs an info message with an associated Throwable.
         *
         * @param t The throwable to log.
         * @param message The message to log.
         * @param args Optional arguments for formatting the message.
         */
        public open fun i(t: Throwable, message: String, vararg args: Any?) = log(4, null, message, t)

        /**
         * Logs an info Throwable.
         *
         * @param t The throwable to log.
         */
        public open fun i(t: Throwable) = log(4, null, "", t)

        /**
         * Logs a warning message.
         *
         * @param message The message to log.
         * @param args Optional arguments for formatting the message.
         */
        public open fun w(message: String, vararg args: Any?) = log(5, null, message, null)

        /**
         * Logs a warning message with an associated Throwable.
         *
         * @param t The throwable to log.
         * @param message The message to log.
         * @param args Optional arguments for formatting the message.
         */
        public open fun w(t: Throwable, message: String, vararg args: Any?) = log(5, null, message, t)

        /**
         * Logs a warning Throwable.
         *
         * @param t The throwable to log.
         */
        public open fun w(t: Throwable) = log(5, null, "", t)

        /**
         * Logs an error message.
         *
         * @param message The message to log.
         * @param args Optional arguments for formatting the message.
         */
        public open fun e(message: String, vararg args: Any?) = log(6, null, message, null)

        /**
         * Logs an error message with an associated Throwable.
         *
         * @param t The throwable to log.
         * @param message The message to log.
         * @param args Optional arguments for formatting the message.
         */
        public open fun e(t: Throwable, message: String, vararg args: Any?) = log(6, null, message, t)

        /**
         * Logs an error Throwable.
         *
         * @param t The throwable to log.
         */
        public open fun e(t: Throwable) = log(6, null, "", t)
    }

    public open class DebugTree : Tree() {
        /**
         * Logs a message by forwarding it to the platform-specific logging mechanism.
         *
         * @param priority The log level/priority.
         * @param tag The tag associated with the log message.
         * @param message The message to log.
         * @param t An optional exception/throwable to log.
         */
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            platformLog(priority, tag, message, t)
        }
    }

    private val FOREST = mutableListOf<Tree>()

    /**
     * Plants a logging tree.
     *
     * @param tree The tree to plant.
     */
    @JvmStatic
    public fun plant(tree: Tree) {
        FOREST.add(tree)
    }

    @JvmStatic
    public fun plant(vararg trees: Tree) {
        FOREST.addAll(trees)
    }

    @JvmStatic
    public fun v(message: String, vararg args: Any?) = log(2, message, args)

    @JvmStatic
    public fun v(t: Throwable, message: String, vararg args: Any?) = log(2, message, args, t = t)

    @JvmStatic
    public fun v(t: Throwable) = log(2, "", emptyArray(), t = t)

    @JvmStatic
    public fun d(message: String, vararg args: Any?) = log(3, message, args)

    @JvmStatic
    public fun d(t: Throwable, message: String, vararg args: Any?) = log(3, message, args, t = t)

    @JvmStatic
    public fun d(t: Throwable) = log(3, "", emptyArray(), t = t)

    @JvmStatic
    public fun i(message: String, vararg args: Any?) = log(4, message, args)

    @JvmStatic
    public fun i(t: Throwable, message: String, vararg args: Any?) = log(4, message, args, t = t)

    @JvmStatic
    public fun i(t: Throwable) = log(4, "", emptyArray(), t = t)

    @JvmStatic
    public fun w(message: String, vararg args: Any?) = log(5, message, args)

    @JvmStatic
    public fun w(t: Throwable, message: String, vararg args: Any?) = log(5, message, args, t = t)

    @JvmStatic
    public fun w(t: Throwable) = log(5, "", emptyArray(), t = t)

    @JvmStatic
    public fun e(message: String, vararg args: Any?) = log(6, message, args)

    @JvmStatic
    public fun e(t: Throwable, message: String, vararg args: Any?) = log(6, message, args, t = t)

    @JvmStatic
    public fun e(t: Throwable) = log(6, "", emptyArray(), t = t)

    @JvmStatic
    public fun trace(message: String, vararg args: Any?) = logJava(2, message, args)

    @JvmStatic
    public fun debug(message: String, vararg args: Any?) = logJava(3, message, args)

    @JvmStatic
    public fun info(message: String, vararg args: Any?) = logJava(4, message, args)

    @JvmStatic
    public fun warn(message: String, vararg args: Any?) = logJava(5, message, args)

    @JvmStatic
    public fun error(message: String, vararg args: Any?) = logJava(6, message, args)

    @JvmStatic
    public fun isTraceEnabled(): Boolean = true

    @JvmStatic
    public fun isDebugEnabled(): Boolean = true

    @JvmStatic
    public fun isInfoEnabled(): Boolean = true

    @JvmStatic
    public fun isWarnEnabled(): Boolean = true

    @JvmStatic
    public fun isErrorEnabled(): Boolean = true

    private fun logJava(priority: Int, message: String, args: Array<out Any?>) {
        if (FOREST.isEmpty()) return
        var t: Throwable? = null
        var actualArgs = args
        if (args.isNotEmpty()) {
            val lastArg = args.last()
            if (lastArg is Throwable) {
                t = lastArg
                actualArgs = args.sliceArray(0 until args.size - 1)
            }
        }
        val normalizedMessage = if (message.contains("{}")) {
            message.replace("{}", "%s")
        } else {
            message
        }
        val formatted = try {
            if (actualArgs.isNotEmpty()) formatString(normalizedMessage, actualArgs) else normalizedMessage
        } catch (e: Exception) {
            normalizedMessage
        }
        val tag = getStackTag()
        for (tree in FOREST) {
            tree.log(priority, tag, formatted, t)
        }
    }

    /**
     * Internal method to format and route the log message to all planted trees.
     *
     * @param priority The log level/priority.
     * @param message The message to log.
     * @param args Optional arguments for formatting the message.
     * @param t An optional exception/throwable to log.
     */
    private fun log(priority: Int, message: String, args: Array<out Any?>, t: Throwable? = null) {
        if (FOREST.isEmpty()) return
        val formatted = try {
            if (args.isNotEmpty()) formatString(message, args) else message
        } catch (e: Exception) {
            message
        }
        val tag = getStackTag()
        for (tree in FOREST) {
            tree.log(priority, tag, formatted, t)
        }
    }
}

/**
 * Formats a string template with the provided arguments.
 *
 * @param pattern The format string pattern.
 * @param args The arguments to substitute into the pattern.
 * @return The formatted string.
 */
internal expect fun formatString(pattern: String, args: Array<out Any?>): String

/**
 * Resolves the tag for the calling class from the call stack.
 *
 * @return The resolved tag, or null if it cannot be determined.
 */
internal expect fun getStackTag(): String?

/**
 * Prints a log message to the platform-specific log destination.
 *
 * @param priority The log level/priority.
 * @param tag The tag associated with the log message.
 * @param message The message to log.
 * @param t An optional exception/throwable to log.
 */
internal expect fun platformLog(priority: Int, tag: String?, message: String, t: Throwable?)
