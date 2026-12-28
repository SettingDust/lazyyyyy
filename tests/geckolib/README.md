# GeckoLib client integration probe

For a quick compatibility check, run `python tests/geckolib/verify_target.py <jar> [<jar> ...]` with a JDK on PATH. It checks the animation loading and publication sites using `javap`. The client probe below also verifies the timing of the bake across reloads.

The test mod contributes one valid, otherwise unused animation. Its required client mixin counts calls to GeckoLib's typed `BakedAnimationsAdapter.deserialize` only when the adapter receives that animation's unique name. This observes baking directly in both stock and optimized paths, independent of their resource-reading methods. It does not measure file I/O or startup time.

On a client tick after the initial loading overlay closes, the probe checks that `containsKey` recognizes the fixture, measures the count, looks up the animation twice, and verifies its name and object identity. It requests a full client resource reload, waits for its future, and repeats the checks, requiring a new baked object. Counts are cumulative.

## Run (PowerShell)

Use Python 3, a graphical session, and `java` and `javac` on PATH (tested with JBR 21). The input is a **disposable offline Forge profile**, not your normal launcher instance. The `check32.py` profile format is: `fixed32/args` is a working Java argument file with one token per line, an absolute forward-slash `--gameDir`, `-cp`, `--assetsDir`, and the Forge 47.4.32 launch arguments. `fixed32/offline.jar` is its licensed Minecraft 1.20.1 client jar. The sibling `libraries/` must include the Forge installer outputs (including Minecraft `*-srg.jar`) and all runtime jars on the profile's classpath. For artifact runs place Kotlin Lang Forge and Preloading Tricks in `fixed32/mods/`. No game or dependency jars are distributed with this test.

```powershell
$base = "$env:TEMP/ly66-test"
$profile = "$base/fixed32"
$gecko = "$base/geckolib-forge-1.20.1-4.8.6.jar" # official Modrinth Forge release, SHA-256 checked
$jar = 'build/libs/<built-distribution>.jar'
python tests/geckolib/client.py $profile $gecko
python tests/geckolib/client.py $profile $gecko --artifact $jar
python tests/geckolib/client.py $profile $gecko --artifact $jar --eager --setting geckolib.animations=false
```

Each invocation creates a new `%TEMP%/geckoprobe-*` game directory, compiles and packages the tiny test mod, runs the client there, and stops it after the result or timeout. The directory printed at startup retains `console.log`, the generated probe jar, launch args and `probe.result`. Nothing is installed in the source profile.

Expected before/after bake counts at startup and reload: eager `1→1`, `2→2`; deferred `0→1`, `1→2`.

## Verified result

On 2026-12-28, Minecraft 1.20.1 / Forge 47.4.32 / GeckoLib 4.8.6, the probe passed in all three configurations. The tested distribution was `lazyyyyy-0.16.5-1-gdf7ab77.dirty.jar` (SHA-256 `a1f24c916a4a858043998ca307869410916b2bb78c52141d1dd97431d5d08944`).

| Configuration | Startup: before / after reads | Explicit reload: before / after reads |
| --- | --- | --- |
| Stock GeckoLib | 1 / 1 | 2 / 2 |
| Distribution, defaults | 0 / 1 | 1 / 2 |
| Distribution, `geckolib.animations=false` | 1 / 1 | 2 / 2 |
