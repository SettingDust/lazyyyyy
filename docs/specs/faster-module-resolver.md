# Faster Module Resolver

## 开关与运行时

`config/lazyyyyy/early.properties` 中的 `faster_module_resolver` 在 Forge 和 NeoForge 上默认开启，在 Fabric 上默认关闭。显式设为 `false` 会跳过转换。显式设为 `true` 可以覆盖 Fabric 的默认值，但入口只在 Java 17 或 21 上注册转换。[配置定义](../../src/common/common/main/java/settingdust/lazyyyyy/config/LazyyyyyEarlyConfig.java) · [转换入口](../../src/faster-module-resolver/main/java/settingdust/lazyyyyy/faster_module_resolver/FasterModuleResolverEntrypoint.java)

## 模块读取关系

JDK 建好模块图时，自动模块已经可以读取当前配置和父配置中的相关模块。传播传递依赖时，解析器跳过对自动模块自身读取集合的更新。普通模块继续参与传播，包括它通过自动模块获得的读取关系。例如，若 `app` 依赖自动模块 `auto.a`，它仍可通过 `auto.a` 读取同一配置中的自动模块 `auto.b`。[转换实现](../../src/faster-module-resolver/main/java/settingdust/lazyyyyy/faster_module_resolver/transformer/ResolverTransformer.java)

这项行为回移自 JDK 22。性能基准分别记录首次调用和预热后调用 `Configuration.resolve` 的时间。[OpenJDK #16818](https://github.com/openjdk/jdk/pull/16818) · [基准方法和结果](../../tests/faster-module-resolver/README.md)
