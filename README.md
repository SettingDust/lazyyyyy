# lazyyyyy

Lazyyyyy reduces work during Minecraft startup, resource reloads and rendering.

## Features

- **Startup** — Looks up Mixin configs and refmaps in the mod that registered them. Backports a [Java module resolution fix](https://github.com/openjdk/jdk/pull/16818) to Java 17 and 21.
- **Entity renderers** — Creates entity, block entity and player renderers on first use. Ordinary entity renderers load in the background by default.
- **Entity Model Features (EMF)** — Reuses patterns and simplifies animation parsing during resource reloads.
- **Forge 1.20.1** — Allocates event listener lists on demand, defers GeckoLib animation parsing and filters Warium tracer candidates.
- **NeoForge 1.21.1** — Filters Warium CE tracer candidates and skips idle KubeJS highlight updates.
- **Stellar View** — Skips off-screen sky layers on Fabric and Forge 1.20.1, and on Fabric and NeoForge 1.21.1. Culling pauses while an Iris or Oculus shader pack is active.

## Configuration

<details>
<summary>Startup and client settings</summary>

Restart Minecraft after changing these settings.

| In `config/lazyyyyy.mixins.properties` | Effect |
| --- | --- |
| `lazy_entity_renderers.async=false` | Keep lazy loading but build renderers on the client thread. Try this if resource reloads hang. |
| `geckolib.animations=false` | Parse and bake animations during reload. |
| `render.warium=false` | Disable tracer filtering for Warium on Forge. |
| `render.wariumce=false` | Disable tracer filtering for Warium CE on NeoForge. |
| `render.stellarview=false` | Disable sky layer culling. |

| In `config/lazyyyyy/early.properties` | Effect |
| --- | --- |
| `faster_mixin.refmap_global_search_allowlist=example.mixins.json` | Search other JARs for a refmap. List Mixin config names separated by commas. |
| `faster_mixin.refmap_global_search=true` | Allow that search for all configs. |
| `faster_module_resolver=false` | Disable the module fix. Enabled by default on Forge and NeoForge, disabled on Fabric. |
| `lazy_event_listener_lists=false` | Restore Forge's default listener allocation. |

See [startup settings](docs/specs/startup.md) and [renderer loading](docs/specs/renderer-loading.md) for details.

</details>

## Benchmarks

### Warium CE tracer filtering

<details>
<summary>Warium CE 1.0.4 · NeoForge 1.21.1 · No shots fired</summary>

The filter skips block lookups for ordinary entities. These timings cover Warium CE only.

| Tracer time per frame | Off | On |
| --- | ---: | ---: |
| Median | 109.4 µs | 26.7 µs |
| P95 | 155.5 µs | 45.3 µs |

[Render-thread timings and tracer tests](benchmarks/render-compat/README.md)

</details>

### KubeJS highlight buffers

<details>
<summary>KubeJS 2101.7.2-build.381 · NeoForge 1.21.1 · No active highlights</summary>

After the first idle frame, Lazyyyyy skips both buffer clearing and depth updates.

| Clear and depth update per frame | Off | On |
| --- | ---: | ---: |
| Median | 242.2 µs | 1.8 µs |
| P95 | 383.8 µs | 4.7 µs |

[Render-thread timings and highlight tests](benchmarks/render-compat/README.md)

</details>

### Stellar View sky culling

<details>
<summary>Stellar View 0.5.3 · NeoForge 1.21.1 · Fixed night sky</summary>

Culling reduced the number of layers submitted per frame from 88 to 4.

| Full sky pass per frame | Off | On |
| --- | ---: | ---: |
| Median | 1,095.80 µs | 667.55 µs |
| P95 | 1,770.80 µs | 1,043.50 µs |

[Render-thread timings and test setup](benchmarks/render-compat/README.md#stellar-view-053)

</details>

### Forge event listener lists

<details>
<summary>Forge 1.20.1 · Estimated heap use with 1% of listener slots occupied</summary>

In a synthetic test with 552 lists and 688 buses, allocating entries on demand reduced estimated retained heap from 50.9 MB to 2.4 MB. Fully occupied lists used slightly more memory, and parallel registration took longer.

[Memory, registration and dispatch results](benchmarks/lazy-event-listener-lists/README.md)

</details>

### Entity renderer loading

<details>
<summary>Frame time and first draw on Fabric 1.21.1</summary>

Fabric 1.21.1 without EMF or ETF. Each mode ran once with eight entity types. Times are in milliseconds. First frame covers the whole frame after adding an entity. First draw measures the time from the start of that frame until the first render call for the entity returns.

| Setup | Mode | First frame (median) | First frame (max) | First draw (median) | Dispatcher reload | Fetch all 129 renderers |
|---|---|---:|---:|---:|---:|---:|
| Base | Eager | 2.20 | 9.53 | 1.38 | 5.62 | 13.77 |
| Base | Lazy | 3.09 | 7.89 | 1.62 | 0.52 | 41.31 |
| Base | Async | 2.87 | 6.41 | 5.19 | 0.49 | 81.75 |

Windows, i5-13490F, JetBrains Runtime 25, 4 GB heap. The development build used a modified Fabric startup setup with Preloading Tricks disabled (`73250d98`). Fetching all renderers includes waits between frames.

</details>

### Entity Model Features (EMF) resource reload

<details>
<summary>Four EMF optimizations with Fresh Animations 1.11.2 and eager renderer loading</summary>

EMF 3.3.16 and ETF 7.2.9 on Fabric 1.21.1. The test switched pattern reuse, token checks, argument parsing and whitespace removal together.

| Median per reload | All four off | All four on | Reduction |
|---|---:|---:|---:|
| Full reload (ms) | 3696.72 | 3471.03 | 6.1% |
| Entity dispatcher rebuild (ms) | 589.00 | 411.85 | 30.1% |
| Full reload, all JVM threads (MB) | 1161.37 | 1014.00 | 12.7% |
| Full reload, render thread (MB) | 410.24 | 264.39 | 35.6% |
| Dispatcher rebuild, render thread (MB) | 359.60 | 213.85 | 40.5% |

Each setting had 12 measured reloads across three clients. Full reload includes the dispatcher rebuild and ends when the loading overlay disappears. MB measures allocations. Both settings produced the same renderer classes and model roots.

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

Same Fabric setup and units as the base renderer test, with EMF 3.3.16 and ETF 7.2.9. With Fresh Animations, async loading shortened the first frame but delayed the first draw while the renderer was being built.

| Setup | Mode | First frame (median) | First frame (max) | First draw (median) | Dispatcher reload | Fetch all 129 renderers |
|---|---|---:|---:|---:|---:|---:|
| EMF + ETF | Eager | 3.08 | 8.53 | 1.81 | 28.64 | 12.99 |
| EMF + ETF | Lazy | 3.92 | 9.72 | 2.78 | 0.40 | 96.48 |
| EMF + ETF | Async | 2.35 | 5.50 | 4.58 | 0.24 | 81.14 |
| EMF + ETF + Fresh Animations | Eager | 3.00 | 15.97 | 2.22 | 360.61 | 12.72 |
| EMF + ETF + Fresh Animations | Lazy | 12.00 | 29.31 | 10.62 | 0.42 | 726.92 |
| EMF + ETF + Fresh Animations | Async | 1.49 | 3.79 | 15.31 | 0.30 | 504.90 |

With Fresh Animations, switching from lazy to async reduced render-thread CPU time during retrieval from 672 to 78 ms and allocations from 227 to 11 MB. These totals exclude background workers.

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

If another JAR contains the refmap, enable global search for the declaring config to load it.

</details>

### Java module resolution

<details>
<summary>Resolution times on JetBrains Runtime 17 and 21</summary>

Median time in milliseconds for [module resolution](https://bugs.openjdk.org/browse/JDK-8314986) across three JVMs. First measures a fresh JVM. Warm follows three warmup calls. A mod JAR on the module path without a module descriptor typically counts as one automatic module.

| JetBrains Runtime | Automatic modules | First: stock | First: optimized | Warm: stock | Warm: optimized |
| --- | ---: | ---: | ---: | ---: | ---: |
| 17 | 32 | 28.01 | 12.07 | 4.18 | 2.32 |
| 17 | 100 | 70.52 | 19.29 | 32.62 | 4.17 |
| 17 | 200 | 322.79 | 41.10 | 242.22 | 11.12 |
| 21 | 32 | 35.55 | 15.93 | 4.68 | 2.45 |
| 21 | 100 | 81.60 | 22.02 | 27.50 | 4.96 |
| 21 | 200 | 315.48 | 38.44 | 235.72 | 7.21 |

</details>

## Acknowledgements

![YourKit](https://www.yourkit.com/images/yklogo.png)

YourKit supports open source projects with its [Java Profiler](https://www.yourkit.com/java/profiler/), [.NET Profiler](https://www.yourkit.com/dotnet-profiler/), and [YouMonitor](https://www.yourkit.com/youmonitor/).
