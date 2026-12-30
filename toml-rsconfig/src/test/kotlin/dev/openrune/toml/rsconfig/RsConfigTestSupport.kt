package dev.openrune.toml.rsconfig

@RsTableHeaders("config")
internal data class Config(
    val settings: Int = 0,
    val params: Map<String, Long>? = null
)

@RsTableHeaders("config1", "config2")
internal data class MultiConfig(
    val settings: Int = 0,
    val params: Map<String, Long>? = null
)

@RsTableHeaders("config")
internal data class ConfigAny(
    val settings: Int = 0,
    val params: Map<String, Any>? = null
)

@RsTableHeaders("varbit")
internal data class VarbitRow(
    val id: Int = 0,
    val debugName: String? = null,
    val varp: Int = 0,
    val startBit: Int = 0,
    val endBit: Int = 0,
)

@RsTableHeaders("npcrow")
internal data class NpcRow(
    val id: Int = 0,
    val debugName: String? = null,
    val hp: Int = 0,
)

/** Mappings keyed table -> (whole `table.name` token -> id), the shape a real provider holds. */
internal class TestMappingProvider(
    private val mappings: Map<String, Map<String, Int>>
) : ConstantLookup {
    override val tables: Collection<String> get() = mappings.keys

    override fun resolve(token: String): Int? =
        mappings[token.substringBefore('.')]?.get(token)
}

/** Installs [provider] for the duration of a test. */
internal fun useConstants(provider: TestMappingProvider) {
    ConstantLookup.default = provider
}
