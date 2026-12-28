# NeoForge 1.21.1 client rendering

## Warium CE and KubeJS in-game timings

Median and P95 elapsed time per frame in the running modpack, in microseconds. Off/on toggles only the optimization under comparison; both states of the other optimization are represented.

| Timed method(s) | Off median | On median | Off P95 | On P95 | Frames off / on |
| --- | ---: | ---: | ---: | ---: | ---: |
| Warium CE 1.0.4: `ProjectilesTracersProcedure.execute` | 109.4 µs | 26.7 µs | 155.5 µs | 45.3 µs | 3,799 / 3,921 |
| KubeJS 2101.7.2-build.381: `clearBuffers` + `updateDepth` | 242.2 µs | 1.8 µs | 383.8 µs | 4.7 µs | 3,476 / 4,244 |

RTX 4060, 854×480, fixed midnight, 74–75 loaded entities including 66 stationary villagers. No shooting or active highlight. `System.nanoTime()` around each method included early returns. Each method ran once per frame; the KubeJS durations were added **within each frame** before calculating percentiles. These are render-thread method times, not GPU times or FPS gains.

After 75 seconds of warm-up, the test cycled through all four switch combinations for six rounds, discarding the first second of each six-second block. The first round's both-off block had just six frames, so the table uses the remaining five complete rounds (7,720 frames). Each optimization had a lower median in all 10 same-round comparisons with the other switch held fixed. Including the first round (8,349 frames), the medians were 110.6 → 27.6 µs for Warium and 245.8 → 2.0 µs for KubeJS. Window focus changed during the run. [Recalculate the table](client-timing/README.md).

## Stellar View 0.5.3

In a separate fixed-camera run, the same night sky went from 88 submitted layers per frame with culling disabled (`OFF`) to 4 with culling enabled (`CULL`).

| Render-thread method | OFF median | CULL median | OFF P95 | CULL P95 |
| --- | ---: | ---: | ---: | ---: |
| `ViewCenter.renderSkyObjectsFrom` | 997.35 µs | 580.30 µs | 1,606.20 µs | 911.40 µs |
| `ViewCenter.renderSky` (includes the row above) | 1,095.80 µs | 667.55 µs | 1,770.80 µs | 1,043.50 µs |

After warm-up, eight rounds sampled 240 frames per mode per round (1,920 per mode, 7,680 total). Both method medians were lower with `CULL` in **8/8 rounds**. The median within-round reduction was 39.74% for sky objects and 36.93% for the whole sky pass. The two timings overlap and measure render-thread time. GPU time and FPS gains cannot be inferred from them. Another Minecraft client was running during capture.

The benchmark also includes two retired experiments (`BODY` and `SOLO`). [Recalculate the results](stellar-view/report.py) from the repository root with `python benchmarks/render-compat/stellar-view/report.py`.

## Warium CE 1.0.4: tracer filtering

The [benchmark](warium/bench.py) replays the tracer procedure's branches from the release JAR with and without the candidate filter. Counts are per traversal of the same synthetic entities, with dry blocks and `Tracking=0`. Tag tests include both the filter and the original procedure.

| Population | Block reads (stock → filtered) | `TagKey.create` calls | Tag tests |
| --- | ---: | ---: | ---: |
| 1,000 ordinary entities | 1,000 → 0 | 4,000 → 0 | 4,000 → 6,000 |
| 990 ordinary, 10 candidates | 1,000 → 10 | 3,990 → 30 | 3,990 → 5,995 |
| 63 candidates, one per nonempty tag combination | 63 → 63 | 176 → 176 | 176 → 296 |

The filter trades tag tests for fewer world reads. When every entity qualifies, it adds work without eliminating any reads. All 64 combinations of the six tags produced the same modeled persistent-data write sequence. These are bytecode work counts, not allocations, client frame times, or a test of water effects.

## KubeJS 2101.7.2-build.381: idle highlight buffers

The [benchmark](kubejs/run.py) feeds synthetic traces to the production `HighlightFrames` state machine. Each trace offers one `clearBuffers` and one `updateDepth` call per frame for 10,000 frames. Each cell counts method bodies executed (clear / depth), not GL commands. The actual KubeJS methods also check which shader chains are present.

| Input | Stock | With idle skipping |
| --- | ---: | ---: |
| Always idle | 10,000 / 10,000 | 1 / 1 |
| Always active | 10,000 / 10,000 | 10,000 / 10,000 |
| First 10 of every 100 frames active | 10,000 / 10,000 | 1,100 / 1,100 |
| Selection appears after clear for one frame every 100 | 10,000 / 10,000 | 101 / 201 |
| Idle, with 100 resizes | 10,000 / 10,000 | 101 / 101 |

The first idle frame still clears. A late selection restores depth work immediately, and resizing invalidates the idle state. These counts do not measure GPU cost or FPS.

## Reproduce the synthetic tests

Run both from the repository root with Python 3 and a JDK 21+ on `PATH` (substitute your Warium JAR path):

```sh
python benchmarks/render-compat/warium/bench.py /path/to/wariumce-1.0.4.jar
python benchmarks/render-compat/kubejs/run.py
```
