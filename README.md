# RSConfig Usage

This module adds RuneScape-focused preprocessing before TOML decoding.

## Entry Points

Use the mapper extensions in `dev.openrune.toml.rsconfig`:

- `decodeRuneScape<T>(...)`
- `decodeRuneScapeList<T>(...)`
- `decodeRuneScapeValue<T>(...)`

## Mapper Configuration

```kotlin
val mapper = tomlMapper {
    rsconfig {
        allowedTableHeaders("config", "config2")
        enableConstantProvider()
        enabledTokenizedReplacement(
            mapOf("param_key_one" to "hey3")
        )
    }
}
```

## Tokenized Replacement

### Local tokens (inside TOML file)

```toml
[[tokenizedReplacement]]
first_settings = 90
param_key_one = "dffd"

[[config]]
settings = "%first_settings%"
[config.params]
"%param_key_one%" = 34
```

### Global tokens (from mapper DSL)

Global keys must use `%global.<name>%`.

```toml
[[config]]
settings = 90
[config.params]
"obj.shark" = "%global.param_key_one%"
```

```kotlin
enabledTokenizedReplacement(mapOf("param_key_one" to "hey3"))
```

### Rules

- `%token%` resolves from local `[[tokenizedReplacement]]`
- `%global.token%` resolves from mapper global replacements
- local blocks cannot define `global.*` keys
- token placeholders must be quoted (`"%token%"`)

## Constant Replacement

Constant replacement resolves quoted `table.name` keys like `"obj.shark"` to numbers before parsing.

Where those names come from is yours to say: rsconfig asks for a `ConstantLookup` and has no other
knowledge of them.

```kotlin
interface ConstantLookup {
    val tables: Collection<String>     // prefixes that may appear before the dot
    fun resolve(token: String): Int?   // the whole "table.name" token -> its number
}
```

Supply one per mapper:

```kotlin
val mapper = tomlMapper {
    rsconfig {
        enableConstantProvider(ConstantLookup.of(mapOf("obj.shark" to 385)))
    }
}
```

Or declare it on the classpath and let `enableConstantProvider()` find it, which is what a project
with one source of names wants — no install call, so nothing depends on which decode runs first:

```
src/main/resources/META-INF/services/dev.openrune.toml.rsconfig.ConstantLookup
```

```
com.example.MyConstantLookup
```

The implementation needs a public no-arg constructor, so a class rather than a Kotlin `object`.
`ConstantLookup.default` can also be set directly, which takes precedence and is handy in tests.

```toml
[[config]]
settings = 90
[config.params]
"obj.shark" = 34
```

A quoted token whose prefix is not one of the lookup's `tables` is left alone, so prose and values
like `"x1.0"` pass through untouched.

## Combined Example

```toml
[[tokenizedReplacement]]
param_key_two = "obj.shark"

[[config]]
settings = 345
[config.params]
"%param_key_two%" = "%global.param_key_one%"
```

```kotlin
enabledTokenizedReplacement(mapOf("param_key_one" to "hey3"))
enableConstantProvider()
```

Result after preprocessing:

```toml
[config.params]
"385" = "hey3"
```
