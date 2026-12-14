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

### Entity renderer loading

<details>
<summary>Frame time and first draw on Fabric 1.21.1</summary>

With Fresh Animations, switching from synchronous lazy loading to async loading cut the median first frame from 12.00 ms to 1.49 ms. The median time to first draw rose from 10.62 ms to 15.31 ms because the client can skip drawing an entity while its renderer is being built.

All times are in milliseconds. **First frame** measures the full frame after adding an entity. **First draw** measures the time from the start of that frame until the first render call for the entity returned. Each run sampled eight entity types in a fixed-seed flat world.

| Setup | Mode | First frame (median) | First frame (max) | First draw (median) | Dispatcher reload | Fetch all 129 renderers |
|---|---|---:|---:|---:|---:|---:|
| Base | Eager | 2.20 | 9.53 | 1.38 | 5.62 | 13.77 |
| Base | Lazy | 3.09 | 7.89 | 1.62 | 0.52 | 41.31 |
| Base | Async | 2.87 | 6.41 | 5.19 | 0.49 | 81.75 |
| EMF + ETF | Eager | 3.08 | 8.53 | 1.81 | 28.64 | 12.99 |
| EMF + ETF | Lazy | 3.92 | 9.72 | 2.78 | 0.40 | 96.48 |
| EMF + ETF | Async | 2.35 | 5.50 | 4.58 | 0.24 | 81.14 |
| EMF + ETF + Fresh Animations | Eager | 3.00 | 15.97 | 2.22 | 360.61 | 12.72 |
| EMF + ETF + Fresh Animations | Lazy | 12.00 | 29.31 | 10.62 | 0.42 | 726.92 |
| EMF + ETF + Fresh Animations | Async | 1.49 | 3.79 | 15.31 | 0.30 | 504.90 |

Eager loading builds renderers during dispatcher reload. The last column measures the subsequent time to retrieve every renderer, including waits between frames. With Fresh Animations, switching from lazy to async reduced render-thread CPU time during retrieval from 672 to 78 ms and render-thread allocations from 227 to 11 MB. These figures exclude background workers.

Each setup ran once per mode on Windows with an i5-13490F, JetBrains Runtime 25 and a 4 GB heap (commit `73250d98`). All runs used Lazyyyyy. The modded setups added EMF 3.3.16 and ETF 7.2.9. The test used the Fabric development build with Preloading Tricks disabled, the duplicate Kotlin adapter declaration removed and the default Fabric adapter for both static entrypoints. Renderer bytecode was unchanged. These samples cannot establish a startup speedup.

</details>

### Mixin reference-map lookup

<details>
<summary>Lookup times with 128 JARs on JetBrains Runtime 25</summary>

Median microseconds per lookup after warmup (five JVMs per mode). “Global search” controls what happens after a miss in the owning JAR. The benchmark calls Mixin’s refmap reader; it does not measure game startup.

| Refmap location      | Stock Mixin | Global search off (default) | Global search on |
|----------------------|------------:|----------------------------:|-----------------:|
| In the owning JAR    |       50.96 |                       42.89 |            51.22 |
| In another JAR       |       56.10 |    2.05 (no mapping loaded) |            79.60 |
| Absent from all JARs |        4.34 |                        2.14 |             8.29 |

For an absent refmap, disabling fallback eliminated the global lookup. For a refmap in another JAR, only stock Mixin and fallback-on returned the mapping. Both optimized modes took the same path on owner hits; their measured ranges overlap.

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


</details>

![YourKit](https://www.yourkit.com/images/yklogo.png)

YourKit supports open source projects with its [Java Profiler](https://www.yourkit.com/java/profiler/), [.NET Profiler](https://www.yourkit.com/dotnet-profiler/), and [YouMonitor](https://www.yourkit.com/youmonitor/).
