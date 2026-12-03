package com.example.specialkeywords

internal enum class Example(val title: String, val description: String, val code: String) {
    Inline(
        "inline",
        "An unlabelled return inside this inline lambda exits the enclosing function.",
        """
        fun firstEven(values: List<Int>): Int? {
            values.forEach { value ->
                if (value % 2 == 0) return value
            }
            return null
        }

        firstEven(listOf(1, 3, 8, 10))
        """.trimIndent(),
    ),
    LambdaModifiers(
        "noinline and crossinline",
        "noinline lets a lambda be stored. crossinline lets a lambda run in a different execution context and rules out non-local returns.",
        """
        inline fun prepare(noinline save: () -> String,
                           crossinline later: () -> String)
                : Pair<() -> String, () -> String> {
            return save to { later() }
        }

        val (stored, deferred) = prepare(
            { "Stored callback ran" },
            { "Deferred callback ran" },
        )
        stored()
        deferred()
        """.trimIndent(),
    ),
    LoopJumps(
        "break and continue",
        "An inline lambda can skip an iteration or exit the enclosing loop.",
        """
        val kept = mutableListOf<Int>()
        for (value in listOf(1, 2, 3, 0, 4)) {
            run {
                if (value == 0) break
                if (value % 2 != 0) continue
                kept.add(value)
            }
        }
        """.trimIndent(),
    ),
    Reified(
        "reified",
        "The concrete type is available inside an inline function, so the function can check each value against T.",
        """
        inline fun <reified T> matching(values: List<Any>): List<T> =
            values.filterIsInstance<T>()

        matching<String>(listOf(42, "Kotlin", true, "Android"))
        """.trimIndent(),
    ),
    InlineProperty(
        "Inline property",
        "An accessor can be inline when the property has no backing field.",
        """
        inline val Int.isEven: Boolean
            get() = this % 2 == 0

        6.isEven
        7.isEven
        """.trimIndent(),
    ),
    InlineVisibility(
        "@PublishedApi",
        "Public inline functions can call an internal helper marked @PublishedApi. That helper becomes part of the binary API.",
        """
        @PublishedApi
        internal fun typeLabel(name: String?): String =
            name ?: "Unknown"

        inline fun <reified T> label(): String =
            typeLabel(T::class.simpleName)

        label<String>()
        """.trimIndent(),
    ),
    Alias(
        "typealias",
        "A type alias names an existing type. Here Predicate<Int> can be passed anywhere that expects (Int) -> Boolean.",
        """
        typealias Predicate<T> = (T) -> Boolean

        val positive: Predicate<Int> = { it > 0 }
        listOf(-2, 0, 3, 7).filter(positive)
        """.trimIndent(),
    ),
    AnyType(
        "Any and Any?",
        "Any is the root of non-null Kotlin types. Any? can also hold null. Kotlin data classes supply structural equality and matching hash codes.",
        """
        data class Topic(val name: String)

        val value: Any = Topic("Kotlin")
        val name = (value as? Topic)?.name
        val other = Topic("Kotlin")
        val same = value == other
        val sameHash = value.hashCode() == other.hashCode()
        val absent: Any? = null
        """.trimIndent(),
    ),
    NothingType(
        "Nothing",
        "Nothing has no values. Since fail always throws, the Elvis operator can infer a non-null String for name.",
        """
        fun fail(message: String): Nothing =
            throw IllegalArgumentException(message)

        fun requireTopic(input: String?): String {
            val name = input ?: fail("A topic is required")
            return name.uppercase()
        }

        requireTopic("Kotlin")
        requireTopic(null)
        """.trimIndent(),
    );

    fun run(): String = when (this) {
        Inline -> "First even value: ${firstEven(listOf(1, 3, 8, 10))}"
        LambdaModifiers -> {
            val (stored, deferred) = prepare({ "Stored callback ran" }, { "Deferred callback ran" })
            "${stored()}\n${deferred()}"
        }
        LoopJumps -> "Values kept before 0: ${keepEvenUntilZero()}"
        Reified -> "Only strings: ${matching<String>(listOf(42, "Kotlin", true, "Android"))}"
        InlineProperty -> "6.isEven = ${6.isEven}\n7.isEven = ${7.isEven}"
        InlineVisibility -> "Type label: ${label<String>()}"
        Alias -> {
            val positive: Predicate<Int> = { it > 0 }
            "Positive values: ${listOf(-2, 0, 3, 7).filter(positive)}"
        }
        AnyType -> {
            val value: Any = Topic("Kotlin")
            val name = (value as? Topic)?.name
            val other = Topic("Kotlin")
            val absent: Any? = null
            "Safe cast: $name\nEqual: ${value == other}\nEqual hashes: ${value.hashCode() == other.hashCode()}\nNullable value: $absent"
        }
        NothingType -> {
            val valid = requireTopic("Kotlin")
            val missing = try {
                requireTopic(null)
            } catch (error: IllegalArgumentException) {
                error.message
            }
            "Valid: $valid\nMissing: $missing"
        }
    }
}

private fun firstEven(values: List<Int>): Int? {
    values.forEach { value ->
        if (value % 2 == 0) return value
    }
    return null
}

private inline fun prepare(
    noinline save: () -> String,
    crossinline later: () -> String,
): Pair<() -> String, () -> String> = save to { later() }

private fun keepEvenUntilZero(): List<Int> {
    val kept = mutableListOf<Int>()
    for (value in listOf(1, 2, 3, 0, 4)) {
        run {
            if (value == 0) break
            if (value % 2 != 0) continue
            kept.add(value)
        }
    }
    return kept
}

private inline fun <reified T> matching(values: List<Any>): List<T> =
    values.filterIsInstance<T>()

private inline val Int.isEven: Boolean
    get() = this % 2 == 0

@PublishedApi
internal fun typeLabel(name: String?): String = name ?: "Unknown"

inline fun <reified T> label(): String = typeLabel(T::class.simpleName)

private typealias Predicate<T> = (T) -> Boolean

private data class Topic(val name: String)

private fun fail(message: String): Nothing = throw IllegalArgumentException(message)

private fun requireTopic(input: String?): String {
    val name = input ?: fail("A topic is required")
    return name.uppercase()
}
