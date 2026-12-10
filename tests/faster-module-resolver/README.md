# Module resolver benchmark

Uses the in-memory, all-automatic `BigLayerBenchmark` workload published in [JDK-8314986](https://bugs.openjdk.org/browse/JDK-8314986), the issue linked from [OpenJDK PR 15926](https://github.com/openjdk/jdk/pull/15926). All modules are roots; parent is the boot configuration, after-finder is `ModuleFinder.ofSystem()`. We time only `Configuration.resolve`, then consume the resulting reads. This does not measure class transformation, JVM startup, jar discovery, service binding, or Minecraft launch.

## Reproduce

Requires Python 3, the two target JDKs, compiled Forge bootstrap classes from this checkout, and the dependency jars from the project build in the Gradle cache. The runner never invokes Gradle or modifies either JDK. From the repository root in PowerShell (set the paths to match your installation):

```powershell
$cache = "$env:GRADLE_USER_HOME/caches/modules-2/files-2.1"
foreach ($version in 17,21) {
    $jdk = "D:/Applications/Scoop/apps/intellij-jbr$version-sdk-jcef/current"
    python tests/faster-module-resolver/run.py --jdk $jdk --cache $cache --output "out/resolver/jbr$version"
    if ($LASTEXITCODE) { throw "benchmark failed" }
}
```

Use a fresh output directory for each run. Override `--sizes 32 100 200`, `--forks 3`, `--warmups 3`, and `--samples 3` as needed. A patch is generated from each JDK’s own Resolver using the built transformer. Generation fails unless ASM finds exactly one original `Map.values()` in the propagation slice, its removal, and the added `Map.entrySet()` / `isAutomatic()` calls there. Each (size, variant, fork) starts a new JVM with `-Xshare:off -Xms256m -Xmx256m`; variant order alternates by fork. The first resolution is measured separately; three warmups then three measured resolves follow, reusing descriptors but not the resolved configuration. “Warm” means after those iterations, not proven steady state.

## Observed times (ms)

First = median across forks; warm = median of the three per-fork sample medians. Inspect the CSVs for dispersion, including warmup samples.

| JBR | Automatic modules | First stock | First patch | Warm stock | Warm patch |
| --- | ---: | ---: | ---: | ---: | ---: |
| 17 | 32 | 28.01 | 12.07 | 4.18 | 2.32 |
| 17 | 100 | 70.52 | 19.29 | 32.62 | 4.17 |
| 17 | 200 | 322.79 | 41.10 | 242.22 | 11.12 |
| 21 | 32 | 35.55 | 15.93 | 4.68 | 2.45 |
| 21 | 100 | 81.60 | 22.02 | 27.50 | 4.96 |
| 21 | 200 | 315.48 | 38.44 | 235.72 | 7.21 |

At each size the stock graph had one more read edge per automatic module than the patched graph; the upstream PR explicitly tests for removal of self-reads. Aggregate counts are a sanity check, not a graph-equivalence test. No end-to-end speedup is implied.

Raw samples and machine/runtime metadata: [JBR17 CSV](results/jbr17/raw.csv), [environment](results/jbr17/environment.json); [JBR21 CSV](results/jbr21/raw.csv), [environment](results/jbr21/environment.json).
