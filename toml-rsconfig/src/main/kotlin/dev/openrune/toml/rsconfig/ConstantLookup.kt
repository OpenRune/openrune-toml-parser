package dev.openrune.toml.rsconfig

import java.util.ServiceLoader

/**
 * Resolves the quoted `table.name` tokens that [ConstantReplacement] rewrites to numbers.
 *
 * This is the only thing rsconfig needs to know about whatever owns those names, and it is an
 * interface so that the library does not depend on it. Supply one per mapper with
 * `rsconfig { enableConstantProvider(lookup) }`, or install one in [default] for callers that treat
 * constants as ambient.
 */
interface ConstantLookup {

    /**
     * Table names that may appear before the dot. A quoted token whose prefix is not one of these is
     * left alone rather than reported, so prose and values like `"x1.0"` pass through untouched.
     */
    val tables: Collection<String>

    /** The number for a whole `table.name` token, or null when nothing defines it. */
    fun resolve(token: String): Int?

    companion object {
        private var explicit: ConstantLookup? = null

        /**
         * Found on the classpath through [java.util.ServiceLoader], so a consumer declares its
         * implementation in `META-INF/services/dev.openrune.toml.rsconfig.ConstantLookup` and never
         * has to install anything. Installing by hand means getting the ordering right against every
         * decode in the program, which is not a thing a library should ask for.
         */
        private val discovered: ConstantLookup? by lazy {
            runCatching {
                ServiceLoader.load(ConstantLookup::class.java, ConstantLookup::class.java.classLoader)
                    .firstOrNull()
            }.getOrNull()
        }

        /**
         * Used by `enableConstantProvider()` when called without one: whatever was set here, else
         * whatever the classpath provides. Null when neither, and decoding a file with
         * constant-like tokens then reports that rather than guessing.
         */
        var default: ConstantLookup?
            get() = explicit ?: discovered
            set(value) {
                explicit = value
            }

        /** A lookup over a fixed map of `table.name` to id, which is all a test usually needs. */
        fun of(mappings: Map<String, Int>): ConstantLookup = MapConstantLookup(mappings)
    }
}

private class MapConstantLookup(private val mappings: Map<String, Int>) : ConstantLookup {
    override val tables: Collection<String> =
        mappings.keys.mapNotNullTo(LinkedHashSet()) { key ->
            key.substringBefore('.', missingDelimiterValue = "").takeIf { it.isNotEmpty() }
        }

    override fun resolve(token: String): Int? = mappings[token]
}
