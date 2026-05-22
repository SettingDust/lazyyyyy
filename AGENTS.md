# AGENTS.md

## Scope

| Field | Value |
| --- | --- |
| Applies to | Entire repository |
| Project | Lazyyyyy Minecraft optimization mod |
| Group | `settingdust.lazyyyyy` |
| Mod id | `lazyyyyy` |
| Primary languages | Kotlin/JVM, Java |
| Build | Gradle Kotlin DSL, wrapper scripts |
| Minecraft build system | Cloche |
| Loaders | Fabric, Forge, NeoForge |

## Evidence Sources

| Topic | Source |
| --- | --- |
| Build plugins, targets, packaging | `build.gradle.kts` |
| Version catalog, dependency aliases | `settings.gradle.kts` |
| Project metadata, Gradle flags | `gradle.properties` |
| User-facing feature overview | `README.md` |
| CI build command and Java version | `.github/workflows/build.yml` |
| Source layout | `src/`, `xplat/`, `lexforge/` |

## Project Overview

| Area | Verified fact |
| --- | --- |
| Purpose | Optimizations using lazy/asynchronous loading and caching; see `README.md` |
| Package root | `settingdust.lazyyyyy` |
| Kotlin version | `2.3.20` |
| Cloche version | `0.18.11-dust.22` |
| Mappings | Official mappings; Parchment added per target when available |
| CI Java | Temurin 25 |
| Gradle flags | Daemon disabled |

## Top-Level Layout

| Path | Use |
| --- | --- |
| `build.gradle.kts` | Root Cloche targets, dependencies, packaging tasks |
| `settings.gradle.kts` | Plugin repositories and `catalog` version catalog |
| `gradle.properties` | Mod metadata and Gradle runtime properties |
| `src/common/` | Shared common source sets: `common`, `20.1`, `21.1`, `26.1` |
| `src/minecraft/` | Shared Minecraft source sets: `main`, `20.1`, `21.1`, `26.1` |
| `src/fabric/` | Fabric common source set |
| `src/forge/` | Forge `bootstrap`, `minecraft`, and `service` source sets |
| `src/neoforge/` | NeoForge `bootstrap`, `minecraft`, and `service` source sets |
| `src/faster-mixin/` | Faster Mixin support code/resources |
| `src/faster-module-resolver/` | Faster module resolver support code |
| `xplat/` | Separate cross-platform Gradle project and sources |
| `lexforge/` | Separate LexForge Gradle project |
| `run/` | Local Minecraft run data; do not treat as source |
| `build/`, `bin/` | Generated output; do not edit by hand |

## Cloche Targets

| Target group | Names in build script | Minecraft versions |
| --- | --- | --- |
| Common | `common:common`, `common:20.1`, `common:21.1`, `common:26.1` | shared inputs |
| Minecraft | `minecraft`, `minecraft:20.1`, `minecraft:21.1`, `minecraft:26.1` | shared Minecraft inputs |
| Fabric | `fabric:20.1`, `fabric:21.1`, `fabric:26.1` | `1.20.1`, `1.21.1`, `26.1`/`26.1.2` |
| Forge | `forge:bootstrap`, `forge:minecraft`, `forge:service` | `1.20.1` |
| NeoForge | `neoforge:bootstrap:21.1`, `neoforge:bootstrap:26.1`, `neoforge:minecraft:common`, `neoforge:minecraft:21.1`, `neoforge:minecraft:26.1`, `neoforge:service` | `1.21.1`, `26.1.2` |
| Runtime version targets | `version:fabric:*`, `version:forge:20.1`, `version:neoforge:*` | local run/runtime targets |
| Containers | Fabric, Forge, NeoForge container jars | packaged by root build |

## Commands

| Goal | Command | Notes |
| --- | --- | --- |
| Full verification | `gradle build` | CI command after Gradle setup |
| Full verification on Windows | `.\gradlew.bat build` | Preferred local command in this workspace |
| Existing VS Code build task | `Verify Lazyyyyy build` | Non-destructive; runs `.\gradlew.bat build` |

## Validation Rules

| Change type | Minimum check |
| --- | --- |
| Build logic, source-set wiring, packaging | `.\gradlew.bat build` |
| Kotlin/Java source change | `.\gradlew.bat build` |
| Resource/mixin metadata change | `.\gradlew.bat build` |
| Documentation-only change | Read changed doc; verify referenced paths/commands exist |

## Source-Set Guardrails

| Rule | Rationale |
| --- | --- |
| Put shared logic in the narrowest existing shared source set | Cloche target graph is explicit in `build.gradle.kts` |
| Keep loader-specific code under its loader directory | Fabric, Forge, NeoForge source sets have separate dependencies and metadata |
| Keep version-specific code under matching `20.1`, `21.1`, or `26.1` directories | Version targets map to different Minecraft versions |
| Do not edit generated `build/` or `bin/` output | Generated artifacts are rebuilt by Gradle |
| Treat `xplat/` and `lexforge/` as separate Gradle projects | Each has its own `build.gradle.kts` |
| Prefer full `build` for validation over ad-hoc target guesses | Root build wires containers and target dependencies |

## Code Patterns

| Pattern | Location |
| --- | --- |
| Mixin configs | `src/**/resources/*.mixins.json`, `xplat/src/main/resources/*.mixins.json`, `lexforge/lexforge-mod/src/main/resources/*.mixins.json` |
| Class transform configs | `src/**/resources/*.classtransform.json` |
| Loader services | `src/**/resources/META-INF/services/` |
| Fabric entrypoints | Configured in `build.gradle.kts` metadata for Fabric targets |
| Forge-like manifests | Generated/configured by Cloche; Forge/NeoForge targets customize manifests in `build.gradle.kts` |

## Safe Workflow

| Do | Do not |
| --- | --- |
| Read `build.gradle.kts` before changing target wiring | Guess task or source-set names |
| Use the Gradle wrapper | Require a system Gradle install |
| Keep edits minimal and source-set scoped | Move code across loaders without checking target dependencies |
| Validate with `.\gradlew.bat build` when code/build/resources change | Run destructive delete tasks from VS Code task list |
| Leave generated outputs unmodified | Commit local `run/` data unless explicitly requested |
| Preserve user changes outside the requested scope | Reset, force-push, or delete files without approval |

## PR/Commit Notes

| Topic | Instruction |
| --- | --- |
| Commit style | Use Conventional Commits when asked to commit |
| Pre-PR check | Run `.\gradlew.bat build` for non-doc-only changes |
| Artifacts | Built jars are under `build/libs/` |
