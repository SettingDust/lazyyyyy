# Forge ListenerList standalone comparison

Run from the repository root with Python 3 and JDK 25. The runner prefers the local Scoop JBR 25 and otherwise uses `JAVA_HOME`. It needs EventBus 6.2.33, ASM core/tree/commons 9.7.1, typetools 0.6.3 and log4j-api 2.17.1 in the Gradle module cache. The `capacity` mode also needs ClassTransform core 1.15.1-SNAPSHOT. It never starts Gradle or the game. Leave builds and other benchmarks idle while measuring.

```powershell
python benchmarks/lazy-event-listener-lists/run.py --check
python benchmarks/lazy-event-listener-lists/run.py --forks 3
```

`--check` runs smaller cases without collecting timings or overwriting results. `--modes vanilla blacksmith` runs only the baselines. The first invocation downloads two SHA-256-pinned Java sources from [Blacksmith](https://github.com/TauMC/Blacksmith/tree/bf24e10974eb1686c5d29f014d03e4420c28f43c/main/src/main/java/org/embeddedt/blacksmith/impl/transformers) into the ignored `.work` directory. Later invocations reuse those verified files. The comparison uses only its ListenerList transformer, not the complete mod. `capacity` uses the built Forge container (run the build below first) with lazy allocation and demand-driven growth. The runner writes patched class files ahead of the unchanged EventBus JAR on the classpath. Transformation cost is excluded.

Each case runs in a fresh JVM (256 MiB initial heap, 2 GiB maximum, G1); mode order rotates across forks. `--out DIR` overrides `.work/results`. Each run replaces the raw and median CSVs there. Read the raw samples before interpreting small median differences.

- `matrix`: events × buses × registration percentage, then creation order (all lists first, all buses first, or alternating). Registration uses a deterministic percentage pattern, at most one listener per cell. `instances` counts occupied cells and `slots` counts backing array capacity before dispatch. `retained_B` is the process-wide heap delta after requested GC, **not** exact object size. `construct_B` and `register_B` are current-thread allocations. Cold construction and registration times include first-use costs; registration includes scanning the matrix.
- `post`: actual EventBus posts with phase tracking disabled, reusing one event, with zero or one listener on the measured bus. `deep` means eight levels below the root. `second` posts on bus 1 with an unrelated listener already on bus 0. `hole` posts on bus 0 after registering only on bus 1, forcing an internal gap in the root array. Each fork warms up for five batches and reports median time over seven more batches of ten million calls, plus average allocated bytes per post.
- `parallel`: four workers register disjoint bus IDs across the same 512 lists and 128 buses. Wall time includes barrier release and task completion, not setup or subsequent verification of every cell. This does not test concurrent writes to one cell.

These synthetic workloads do not measure Minecraft startup or prove compatibility with other transformers.

## Forge 1.20.1 integration

The Forge and combined containers declare `ClassTransformConfig: lazyyyyy.forge.classtransform.json`. Preloading Tricks discovers `ListenerListGate`. The `lazy_event_listener_lists` early Feature defaults to enabled. Set it to `false` in `config/lazyyyyy/early.properties` and restart to retain Forge behavior. No extra service JAR is required.

The gate checks the Feature before applying any members, maps the private slot type and marks `lists` and `maxSize` volatile. ClassTransform applies `@CShadow`, `@COverride` and `@CInject` from `ListenerListTransformer`. Both `register` overloads allocate the slot at entry and keep Forge’s original phase handling. The benchmark bypasses only the configuration check.

```powershell
.\gradlew.bat build --offline --console=plain
python tests/lazy-event-listener-lists/verify.py
```

The [packaged test](../../tests/lazy-event-listener-lists/Packaged.java) uses the built Forge JAR, SecureJar and Preloading Tricks 3.8.1 in standalone instrumented JVMs. It asserts that the upstream manifest scan alone registers the ListenerList transformer and checks absent, false, default and true values. It does not launch Minecraft.

### JBR 25 observations: per-tree locking

Each tree shares a lock for slot allocation, resizing and first child links. Its root holds a 64-bit occupancy filter, not a mutable shared Forge slot. Root and detached allocations mark the bus ID modulo 64 before publication. Linked slots already have a marked ancestor. A clear bit rules out inheritance; a set bit requires the usual parent walk. Collisions and disposed slots can cause unnecessary walks but cannot hide a listener.

Three forks, 552 lists × 688 buses at 1% density (lists first): capacity reduced live instances from 379,776 to 3,797 and estimated retained heap from 50,898,408 to 2,447,344 bytes. Backing slots reached 377,947 because registrations touch high IDs. Fully dense retained heap was 81,022,712 vs 82,092,560 bytes.

For a separate alternating comparison, select workloads without replacing the matrix CSVs:

```powershell
python benchmarks/lazy-event-listener-lists/run.py --groups post parallel --modes vanilla capacity --forks 12
```

Twelve-fork medians (ns/post, 0 B/op):

| Case | Vanilla | Capacity |
| --- | ---: | ---: |
| Empty | 1.255 | 1.034 |
| Active | 2.335 | 2.503 |
| Deep empty | 1.255 | 1.270 |
| Deep active | 2.679 | 2.810 |
| Second empty | 1.227 | 0.896 |
| Second active | 2.276 | 2.461 |
| Hole | 1.224 | 1.068 |
| Deep hole | 1.239 | 1.239 |

In separate runs the old highest-ID check took 9.818 ns/post on deep-hole, and checking the root array directly took 1.637 ns/post. The filter avoids walking all eight parents for this gap. All three active cases still miss the 3% regression target. Four-worker registration took 9.81 → 21.16 ms, excluding upfront construction.
