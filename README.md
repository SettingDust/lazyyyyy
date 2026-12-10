# lazyyyyy

Lazyyyyy is a Minecraft mod that reduces the work the game does at startup. For example, the client can register an entity renderer at startup and wait until the first time it needs that renderer to create it.

## Features

### Game startup

- **Mixin configuration loading.** Lazyyyyy looks for each configuration and its reference map (refmap) in the mod that registered it. If that mod has no refmap, Lazyyyyy skips the classpath search by default. If a mod stores its refmap in a separate JAR, list the declaring Mixin configuration names (not refmap names) in `faster_mixin.refmap_global_search_allowlist=example.mixins.json,compat/client.mixins.json` in `config/lazyyyyy/early.properties`. The allowlist only applies when `faster_mixin.refmap_global_search` is false (the default); true allows every configuration to fall back. The Forge and NeoForge service sources are not wired into the current release build; see the [startup specification](docs/specs/startup.md).
- **Entity renderers.** The client can create renderers for entities, block entities, and players on first use. Each renderer category has its own setting.
- **Java module resolution.** JDK 22 includes [OpenJDK #16818](https://github.com/openjdk/jdk/pull/16818), which skips a redundant dependency check for automatic modules. Lazyyyyy backports this change to Java 17 and 21 on JVMs that support runtime agents. It is enabled by default on Forge and NeoForge and disabled by default on Fabric. To turn it off, set `faster_module_resolver=false` in `config/lazyyyyy/early.properties`.

### Mod integrations

The separate [xplat and LexForge projects](docs/specs/legacy-integrations.md) include the following changes:

- **[YACL](https://github.com/isXander/YetAnotherConfigLib/issues/218)** loads animated images asynchronously when the UI first needs to draw them.
- **Kiwi** looks for its annotation manifest in the mod JAR that owns it. **Ice and Fire** reads its Tabula models directly from its own JAR.
- **Entity Sound Features** defers sound loading until playback is requested.
- **MoreMcmeta** avoids queuing the same sprite more than once while preparing a texture atlas.
- **WeaponMaster** uses a dedicated count when calculating weapon combinations. **Puzzles Lib** changes how it registers model baking events.

### World loading

- **Simply Swords** caches configuration lookups.
- **Every Compat: Wood Good** skips further configuration lookups when the type map is empty and treats the type as enabled.

## Benchmarks

### Mixin reference-map lookup

<details>
<summary>Lookup times with 128 JARs on JetBrains Runtime 25</summary>

Median microseconds per lookup after warmup (five JVMs per mode). “Global search” controls what happens after a miss in the owning JAR. The benchmark calls Mixin’s refmap reader; it does not measure game startup.

| Refmap location      | Stock Mixin | Global search off (default) | Global search on |
|----------------------|------------:|----------------------------:|-----------------:|
| In the owning JAR    |       50.96 |                       42.89 |            51.22 |
| In another JAR       |       56.10 |    2.05 (no mapping loaded) |            79.60 |
| Absent from all JARs |        4.34 |                        2.14 |             8.29 |

For an absent refmap, disabling fallback eliminated the global lookup. For a refmap in another JAR, only stock Mixin and fallback-on returned the mapping. Both optimized modes took the same path on owner hits; their measured ranges overlap. [Method and reproduction](tests/faster-mixin/README.md) · [Raw timings and lookup counts](tests/faster-mixin/results/jbr25/raw.csv).

</details>

### Java module resolution

For a rough Forge or NeoForge pack estimate, count **about one automatic module per mod** if each mod ships as one JAR without an explicit module descriptor and the loader places each JAR on the module path separately. Count a JAR containing several mod IDs only once. A bundled library adds another automatic module only if the loader resolves it separately as one. JARs with an explicit module descriptor contribute no automatic modules.

<details>
<summary>Resolution times on JetBrains Runtime 17 and 21</summary>

The benchmark times one call to `Configuration.resolve` with all automatic modules selected as roots. It uses the workload from [JDK-8314986](https://bugs.openjdk.org/browse/JDK-8314986), referenced in [OpenJDK #15926](https://github.com/openjdk/jdk/pull/15926). The timings cover module resolution only; they exclude Minecraft startup.

Times are medians in milliseconds. **First** is the first resolution in a fresh JVM. **Warm** measures repeated resolutions after three warmup calls. Each configuration ran in three separate JVMs.

| JetBrains Runtime | Automatic modules | First: stock | First: optimized | Warm: stock | Warm: optimized |
| --- | ---: | ---: | ---: | ---: | ---: |
| 17 | 32 | 28.01 | 12.07 | 4.18 | 2.32 |
| 17 | 100 | 70.52 | 19.29 | 32.62 | 4.17 |
| 17 | 200 | 322.79 | 41.10 | 242.22 | 11.12 |
| 21 | 32 | 35.55 | 15.93 | 4.68 | 2.45 |
| 21 | 100 | 81.60 | 22.02 | 27.50 | 4.96 |
| 21 | 200 | 315.48 | 38.44 | 235.72 | 7.21 |

[Reproduce the benchmark](tests/faster-module-resolver/README.md) or inspect the raw timings for [JBR 17](tests/faster-module-resolver/results/jbr17/raw.csv) and [JBR 21](tests/faster-module-resolver/results/jbr21/raw.csv).

</details>

![YourKit](https://www.yourkit.com/images/yklogo.png)

YourKit supports open source projects with its [Java Profiler](https://www.yourkit.com/java/profiler/), [.NET Profiler](https://www.yourkit.com/dotnet-profiler/), and [YouMonitor](https://www.yourkit.com/youmonitor/).
