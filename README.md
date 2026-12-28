# lazyyyyy

Lazyyyyy is a Minecraft mod that reduces the work the game does at startup. For example, the client can register an entity renderer at startup and wait until the first time it needs that renderer to create it.

## Features

### Game startup

- **Mixin configuration loading.** Lazyyyyy looks for each configuration and its reference map (refmap) in the mod that registered it. If that mod has no refmap, Lazyyyyy skips the classpath search by default. If a mod stores its refmap in a separate JAR, list the declaring Mixin configuration names (not refmap names) in `faster_mixin.refmap_global_search_allowlist=example.mixins.json,compat/client.mixins.json` in `config/lazyyyyy/early.properties`. The allowlist only applies when `faster_mixin.refmap_global_search` is false (the default); true allows every configuration to fall back. The Forge and NeoForge service sources are not wired into the current release build; see the [startup specification](docs/specs/startup.md).
- **GeckoLib animations (Forge 1.20.1, GeckoLib 4.8.6).** Resource reload reads each animation file but defers parsing and baking until something asks for that file's animations. Unused files keep their JSON text rather than baked keyframes. The first lookup pays the parsing cost; reload starts a fresh cache. Models are unchanged. To restore eager animation loading, set `geckolib.animations=false` in `config/lazyyyyy.mixins.properties` and restart.
- **Entity renderers.** The client creates renderers for entities, block entities, and players on first use by default. Each category has its own setting. Ordinary entity renderers are built in the background by default. If a renderer waits for the client thread during construction, a resource reload can hang. To use synchronous lazy loading, set `lazy_entity_renderers.async=false` in `config/lazyyyyy.mixins.properties` and restart.
- **Java module resolution.** JDK 22 includes [OpenJDK #16818](https://github.com/openjdk/jdk/pull/16818), which skips a redundant dependency check for automatic modules. Lazyyyyy backports this change to Java 17 and 21 on JVMs that support runtime agents. It is enabled by default on Forge and NeoForge and disabled by default on Fabric. To turn it off, set `faster_module_resolver=false` in `config/lazyyyyy/early.properties`.

## Benchmarks

### NeoForge 1.21.1 client rendering

**Measured in the running modpack:** median and P95 elapsed time per frame for the named methods, in microseconds. Off/on toggles only the optimization under comparison; both states of the other optimization are represented.

| Timed method(s) | Off median | On median | Off P95 | On P95 | Frames off / on |
| --- | ---: | ---: | ---: | ---: | ---: |
| Warium CE 1.0.4: `ProjectilesTracersProcedure.execute` | 109.4 µs | 26.7 µs | 155.5 µs | 45.3 µs | 3,799 / 3,921 |
| KubeJS 2101.7.2-build.381: `clearBuffers` + `updateDepth` | 242.2 µs | 1.8 µs | 383.8 µs | 4.7 µs | 3,476 / 4,244 |

RTX 4060, 854×480, fixed midnight, 74–75 loaded entities including 66 stationary villagers. No shooting or active highlight. `System.nanoTime()` around each method included early returns. Each method ran once per frame; the KubeJS durations were added **within each frame** before calculating percentiles. These are render-thread method times, not GPU times or FPS gains.

After 75 seconds of warm-up, the test cycled through all four switch combinations for six rounds, discarding the first second of each six-second block. The first round's both-off block had just six frames, so the table uses the remaining five complete rounds (7,720 frames). Each optimization had a lower median in all 10 same-round comparisons with the other switch held fixed. Including the first round (8,349 frames), the medians were 110.6 → 27.6 µs for Warium and 245.8 → 2.0 µs for KubeJS. Window focus changed during the run. [Recalculate the table](benchmarks/render-compat/client-timing/README.md).

**Stellar View 0.5.3 synchronous per-layer culling.** On NeoForge 1.21.1 this runs by default. To disable it, set `render.stellarview=false` in `config/lazyyyyy.mixins.properties` and restart. Existing explicit overrides take precedence. In a separate fixed-camera run, the same night sky went from 88 submitted layers per frame with culling disabled (`OFF`) to 4 with culling enabled (`CULL`).

| Render-thread method | OFF median | CULL median | OFF P95 | CULL P95 |
| --- | ---: | ---: | ---: | ---: |
| `ViewCenter.renderSkyObjectsFrom` | 997.35 µs | 580.30 µs | 1,606.20 µs | 911.40 µs |
| `ViewCenter.renderSky` (includes the row above) | 1,095.80 µs | 667.55 µs | 1,770.80 µs | 1,043.50 µs |

After warm-up, eight rounds sampled 240 frames per mode per round (1,920 per mode, 7,680 total). Both method medians were lower with `CULL` in **8/8 rounds**. The median within-round reduction was 39.74% for sky objects and 36.93% for the whole sky pass. The two timings overlap and measure render-thread time. GPU time and FPS gains cannot be inferred from them. Another Minecraft client was running during capture.

The benchmark also includes two retired experiments (`BODY` and `SOLO`). [Recalculate the results](benchmarks/render-compat/stellar-view/report.py) from the repository root with `python benchmarks/render-compat/stellar-view/report.py`.

<details>
<summary>Warium CE 1.0.4: tracer filtering</summary>

The [benchmark](benchmarks/render-compat/warium/bench.py) replays the tracer procedure's branches from the release JAR with and without the candidate filter. Counts are per traversal of the same synthetic entities, with dry blocks and `Tracking=0`. Tag tests include both the filter and the original procedure.

| Population | Block reads (stock → filtered) | `TagKey.create` calls | Tag tests |
| --- | ---: | ---: | ---: |
| 1,000 ordinary entities | 1,000 → 0 | 4,000 → 0 | 4,000 → 6,000 |
| 990 ordinary, 10 candidates | 1,000 → 10 | 3,990 → 30 | 3,990 → 5,995 |
| 63 candidates, one per nonempty tag combination | 63 → 63 | 176 → 176 | 176 → 296 |

The filter trades tag tests for fewer world reads. When every entity qualifies, it adds work without eliminating any reads. All 64 combinations of the six tags produced the same modeled persistent-data write sequence. These are bytecode work counts, not allocations, client frame times, or a test of water effects.

</details>

<details>
<summary>KubeJS 2101.7.2-build.381: idle highlight buffers</summary>

The [benchmark](benchmarks/render-compat/kubejs/run.py) feeds synthetic traces to the production `HighlightFrames` state machine. Each trace offers one `clearBuffers` and one `updateDepth` call per frame for 10,000 frames. Each cell counts method bodies executed (clear / depth), not GL commands. The actual KubeJS methods also check which shader chains are present.

| Input | Stock | With idle skipping |
| --- | ---: | ---: |
| Always idle | 10,000 / 10,000 | 1 / 1 |
| Always active | 10,000 / 10,000 | 10,000 / 10,000 |
| First 10 of every 100 frames active | 10,000 / 10,000 | 1,100 / 1,100 |
| Selection appears after clear for one frame every 100 | 10,000 / 10,000 | 101 / 201 |
| Idle, with 100 resizes | 10,000 / 10,000 | 101 / 101 |

The first idle frame still clears. A late selection restores depth work immediately, and resizing invalidates the idle state. These counts do not measure GPU cost or FPS.

</details>

Reproduce both from the repository root with Python 3 and a JDK 21+ on `PATH` (substitute your Warium JAR path):

```sh
python benchmarks/render-compat/warium/bench.py /path/to/wariumce-1.0.4.jar
python benchmarks/render-compat/kubejs/run.py
```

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
