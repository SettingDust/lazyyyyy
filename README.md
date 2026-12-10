# lazyyyyy

Lazyyyyy is a Minecraft mod that reduces the work the game does at startup. For example, the client can register an entity renderer at startup and wait until the first time it needs that renderer to create it.

## Features

### Game startup

- **Mixin configuration loading.** Lazyyyyy looks up Mixin configurations and reference maps at their source. On Forge, this feature requires Sinytra Connector or Mixin Booster.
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
