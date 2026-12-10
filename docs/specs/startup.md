# 启动阶段的配置和转换

## 入口及有效范围

Fabric 的预加载 SPI 指向 `LazyyyyyFabricEntrypoint`。预加载器调用它时，入口读取配置，从容器的 `boot` 目录向系统类加载器注入 JAR，再调用模块与 Mixin 初始化，最后登记 Fabric 转换清单。找不到容器或 `boot` 路径会在 `orElseThrow()` 处终止该入口。[Fabric SPI](../../src/fabric/common/main/resources/META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint) · [入口](../../src/fabric/common/main/kotlin/settingdust/lazyyyyy/fabric/LazyyyyyFabricEntrypoint.kt)

Forge、NeoForge 的 `service` 源目录各保存预加载 SPI、加载器桥接和 SecureJar 资源转换。根构建嵌入的是 `bootstrap` target，未声明这两个 `service` 源目录为输入。服务目录里的注册只描述该目录被装载时的行为。[Forge SPI](../../src/forge/service/main/resources/META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint) · [NeoForge SPI](../../src/neoforge/service/main/resources/META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint) · [根构建](../../build.gradle.kts)

## 早期配置

`config/lazyyyyy/early.properties` 管理共享启动功能。显式 `true` 或 `false` 优先，采用默认值时才检查禁用条件。各功能的默认值与适用范围见 [Faster Module Resolver](faster-module-resolver.md) 和 [Faster Mixin](faster-mixin.md)。[配置定义](../../src/common/common/main/java/settingdust/lazyyyyy/config/LazyyyyyEarlyConfig.java) · [求值顺序](../../src/common/common/main/java/settingdust/lazyyyyy/util/config/FeatureEvaluator.java)

Fabric 在 `config/lazyyyyy/fabric-early.properties` 中读取 `better_log4j_config.earlier_init`，默认在检测到对应模组时提前调用 `onPreLaunch()`，并登记取消后续调用的转换。Fabric 转换清单本身也列出此转换，入口在末尾无条件登记整张清单，因此关闭提前调用并不保证第三方原回调会执行。[Fabric 早期配置](../../src/fabric/common/main/kotlin/settingdust/lazyyyyy/fabric/config/FabricEarlyConfig.kt) · [取消回调](../../src/fabric/common/main/java/settingdust/lazyyyyy/fabric/transformer/better_log4j_config/earlier_init/BetterLog4jConfigTransformer.java) · [Fabric 转换清单](../../src/fabric/common/main/resources/lazyyyyy.fabric.classtransform.json)

## Fabric 容器验证记录

本地 `0.14.19-53-g4e0ccc9.dirty` 的 Fabric 容器没有 `boot/` 条目。以该容器运行上述预加载入口会遇到缺项，后续共享优化没有已验证的启动路径。
