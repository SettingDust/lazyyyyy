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

The base setup used Lazyyyyy without EMF or ETF. Eager loading builds renderers during dispatcher reload. The last column measures the subsequent time to retrieve every renderer, including waits between frames.

All times are in milliseconds. **First frame** measures the full frame after adding an entity. **First draw** measures the time from the start of that frame until the first render call for the entity returned. Each run sampled eight entity types in a fixed-seed flat world.

| Setup | Mode | First frame (median) | First frame (max) | First draw (median) | Dispatcher reload | Fetch all 129 renderers |
|---|---|---:|---:|---:|---:|---:|
| Base | Eager | 2.20 | 9.53 | 1.38 | 5.62 | 13.77 |
| Base | Lazy | 3.09 | 7.89 | 1.62 | 0.52 | 41.31 |
| Base | Async | 2.87 | 6.41 | 5.19 | 0.49 | 81.75 |

Each setup ran once per mode on Windows with an i5-13490F, JetBrains Runtime 25 and a 4 GB heap (commit `73250d98`). All runs used Lazyyyyy. The test used the Fabric development build with Preloading Tricks disabled, the duplicate Kotlin adapter declaration removed and the default Fabric adapter for both static entrypoints. Renderer bytecode was unchanged. These samples cannot establish a startup speedup.

</details>

### Entity Model Features (EMF) resource reload

<details>
<summary>Four EMF optimizations with Fresh Animations 1.11.2 and eager renderer loading</summary>

Enabling all four optimizations together reduced the median reload time by 226 ms. The test toggled variable pattern reuse, animation token checks, argument parsing and whitespace removal together. Both groups used EMF 3.3.16 and ETF 7.2.9.

| Median per reload | All four off | All four on | Reduction |
|---|---:|---:|---:|
| Full reload (ms) | 3696.72 | 3471.03 | 6.1% |
| Entity dispatcher rebuild (ms) | 589.00 | 411.85 | 30.1% |
| Full reload, all JVM threads (MB) | 1161.37 | 1014.00 | 12.7% |
| Full reload, render thread (MB) | 410.24 | 264.39 | 35.6% |
| Dispatcher rebuild, render thread (MB) | 359.60 | 213.85 | 40.5% |

Full reload runs from the reload request until the loading overlay disappears. It includes the dispatcher rebuild, which constructs entity renderers and their models. The allocation figures count bytes allocated during each interval (1 MB = 1,000,000 bytes). The render thread is included in the JVM total.

Three Fabric 1.21.1 clients per setting ran serially on JetBrains Runtime 25 with a 4 GB heap and Preloading Tricks disabled. Each client performed one warmup reload and four measured reloads, giving 12 samples per setting. Mixin logs confirmed the switches. All 30 reloads produced the same renderer classes for 129 keys and the same 75 named EMF model roots.

</details>

### EMF animation parsing

<details>
<summary>CPU time and allocation per input from Fresh Animations 1.11.2</summary>

The benchmark compared the EMF 3.3.16 algorithms with Lazyyyyy’s parsing helpers. Both produced identical output for every input tested.

| Operation | Inputs | EMF (ns) | Optimized (ns) | EMF (bytes) | Optimized (bytes) |
|---|---:|---:|---:|---:|---:|
| Split nested function arguments | 29,572 | 587.1 | 139.2 | 689.4 | 154.8 |
| Strip whitespace from animation keys and expressions | 14,686 | 631.7 | 257.5 | 401.3 | 314.7 |

Each cell shows the median of 18 per-round averages across three JetBrains Runtime 25 processes. Each process ran four warmup rounds and six measured rounds, alternating the order of the implementations. Timing covers only the two parsing operations.

</details>

### Renderer loading with EMF and Entity Texture Features (ETF)

<details>
<summary>First frame and first draw with and without Fresh Animations</summary>

All six runs used EMF 3.3.16 and ETF 7.2.9 together. Only the resource pack and renderer loading mode varied. These results measure the effect of loading mode with both mods installed. They cannot isolate an ETF speedup.

With Fresh Animations, switching from synchronous lazy loading to async loading cut the median first frame from 12.00 ms to 1.49 ms. The median time to first draw rose from 10.62 ms to 15.31 ms because the client can skip drawing an entity while its renderer is being built.

All times are in milliseconds. **First frame** measures the full frame after adding an entity. **First draw** measures the time from the start of that frame until the first render call for the entity returned. Each run sampled eight entity types in a fixed-seed flat world.

| Setup | Mode | First frame (median) | First frame (max) | First draw (median) | Dispatcher reload | Fetch all 129 renderers |
|---|---|---:|---:|---:|---:|---:|
| EMF + ETF | Eager | 3.08 | 8.53 | 1.81 | 28.64 | 12.99 |
| EMF + ETF | Lazy | 3.92 | 9.72 | 2.78 | 0.40 | 96.48 |
| EMF + ETF | Async | 2.35 | 5.50 | 4.58 | 0.24 | 81.14 |
| EMF + ETF + Fresh Animations | Eager | 3.00 | 15.97 | 2.22 | 360.61 | 12.72 |
| EMF + ETF + Fresh Animations | Lazy | 12.00 | 29.31 | 10.62 | 0.42 | 726.92 |
| EMF + ETF + Fresh Animations | Async | 1.49 | 3.79 | 15.31 | 0.30 | 504.90 |

With Fresh Animations, switching from lazy to async reduced render-thread CPU time during retrieval from 672 to 78 ms and render-thread allocations from 227 to 11 MB. These figures exclude background workers. The runs used the same Fabric 1.21.1 setup and timing method as the base benchmark above.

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
