# 启动阶段的配置和转换

## 入口及有效范围

Forge 和 NeoForge 的外层 `GAMELIBRARY` 持有共享启动类和平台服务。内嵌 Minecraft 模组只引用这些类。开发包和发行包遵守同一规则，避免两个模块导出同一个包。

Fabric 的预加载 SPI 指向 `LazyyyyyFabricEntrypoint`。入口读取早期配置后，只有 `faster_mixin` 开启时才从容器的 `boot/` 注入启动 JAR，显式用系统类加载器初始化共享 Faster Mixin，并登记 Fabric 专属的配置来源转换器。关闭主开关时不访问 `boot/`，仍执行与 Faster Mixin 无关的入口逻辑。[Fabric SPI](../../src/fabric/common/main/resources/META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint) · [入口](../../src/fabric/common/main/kotlin/settingdust/lazyyyyy/fabric/LazyyyyyFabricEntrypoint.kt) · [Fabric 来源转换清单](../../src/fabric/common/main/resources/lazyyyyy.fabric.faster_mixin.classtransform.json)

[根构建](../../build.gradle.kts) 将平台 `service` 源目录接入对应的 bootstrap 目标。Forge 和 NeoForge 需要 Preloading Tricks。通用包的标准 JarJar 索引包含两个平台的内嵌模组，Preloading Tricks 根据 `ForgeVariant` 过滤不兼容的变体。

Forge 和 NeoForge 21.1 通过 [ModLauncherBoot](../../src/forgelike/service/main/java/settingdust/lazyyyyy/bootstrap/service/ModLauncherBoot.java) 向 `ModLauncherPreloadingCallbacks.COLLECT_ADDITIONAL_DEPENDENCY_SOURCES` 注册外层服务包，让加载器发现内嵌模组。关闭早期优化时仍注册该来源。NeoForge 26 系列由 FML 直接发现，不调用 ModLauncher 回调。

[Forge 入口](../../src/forge/service/main/java/settingdust/lazyyyyy/forge/service/LazyyyyyForgeEntrypoint.java) 和 [NeoForge 入口](../../src/neoforge/service/main/java/settingdust/lazyyyyy/neoforge/service/LazyyyyyNeoForgeEntrypoint.java) 先判断加载器。Forge 和 NeoForge 21.1 在 Java 17 或 21 上按配置注册 Faster Module Resolver。Forge 单独按 `lazy_event_listener_lists` 注册监听器转换，关闭 `faster_mixin` 不会关闭监听器转换。

开启 `faster_mixin` 时，Forge 与 NeoForge 21.1 将各自 `boot/forge/` 或 `boot/neoforge/` 下的 `lazyyyyy-mixin-boot.jar` 注入 BOOT。仅 Forge 在成功注册后替换原有 Mixin 和启动插件。[NeoForge 26 入口](../../src/neoforge/bootstrap/26/main/java/settingdust/lazyyyyy/bootstrap/neoforge/service/FancyEntrypoint.java) 将辅助类注入 FML 所用的类加载器。所有 NeoForge 版本保留加载器自带的 Mixin。关闭该功能时不注入辅助类，也不替换 Mixin。

Forge 1.20.1 上，Connector 在服务构造时替换 Mixin，Lazyyyyy 在 `onLoad` 接管。若服务列表含 `mixin-booster-` 前缀，MixinBooster 也可能在 `onLoad` 替换 Mixin。此时 Lazyyyyy 等到 ModLauncher 10 的 `argumentValues` 再替换 BOOT 模块与启动插件，确保所有服务的 `onLoad` 已结束且 `initialize` 尚未开始。该顺序不保证第三方注入符合 Mixin 0.8.7 的校验规则。

## 早期配置

`config/lazyyyyy/early.properties` 管理共享启动功能。显式 `true` 或 `false` 优先，采用默认值时才检查禁用条件。各功能的默认值与适用范围见 [Faster Module Resolver](faster-module-resolver.md) 和 [Faster Mixin](faster-mixin.md)。[配置定义](../../src/common/common/main/java/settingdust/lazyyyyy/bootstrap/config/LazyyyyyEarlyConfig.java) · [求值顺序](../../src/common/common/main/java/settingdust/lazyyyyy/bootstrap/util/config/FeatureEvaluator.java)

Fabric 在 `config/lazyyyyy/fabric-early.properties` 中读取 `better_log4j_config.earlier_init`，默认在检测到对应模组时提前调用 `onPreLaunch()`，并登记取消后续调用的转换。Fabric 转换清单本身也列出此转换，入口在末尾无条件登记整张清单，因此关闭提前调用并不保证第三方原回调会执行。[Fabric 早期配置](../../src/fabric/common/main/kotlin/settingdust/lazyyyyy/fabric/config/FabricEarlyConfig.kt) · [取消回调](../../src/fabric/common/main/java/settingdust/lazyyyyy/fabric/transformer/better_log4j_config/earlier_init/BetterLog4jConfigTransformer.java) · [Fabric 转换清单](../../src/fabric/common/main/resources/lazyyyyy.fabric.classtransform.json)

## Fabric 的类加载边界

Fabric Loader 与 Mixin 的转换目标由系统类加载器加载。注册入口能从模组类加载器看到 Faster Mixin，并不意味着转换后的目标类也能解析它调用的资源读取器和 Fabric 容器句柄。发布包须让这些类对系统类加载器可见；共享入口使用的早期配置仍应来自当前模组类加载器。
