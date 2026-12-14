# 启动阶段的配置和转换

## 入口及有效范围

启动层的类统一放在 `settingdust.lazyyyyy.bootstrap` 及其子包。Forge 和 NeoForge 的外层 `GAMELIBRARY` 持有共享启动类，内嵌 Minecraft 模组只引用这些类，不再打包第二份。开发包和发行包遵守同一规则，避免两个模块导出同一个包。

Fabric 的预加载 SPI 指向 `LazyyyyyFabricEntrypoint`。入口读取早期配置后，只有 `faster_mixin` 开启时才从容器的 `boot/` 注入启动 JAR，显式用系统类加载器初始化共享 Faster Mixin，并登记 Fabric 专属的配置来源转换器。关闭主开关时不访问 `boot/`，仍执行与 Faster Mixin 无关的入口逻辑。[Fabric SPI](../../src/fabric/common/main/resources/META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint) · [入口](../../src/fabric/common/main/kotlin/settingdust/lazyyyyy/fabric/LazyyyyyFabricEntrypoint.kt) · [Fabric 来源转换清单](../../src/fabric/common/main/resources/lazyyyyy.fabric.faster_mixin.classtransform.json)

Forge、NeoForge 的 `service` 源目录各保存预加载 SPI、加载器桥接和 SecureJar 资源转换。根构建嵌入的是 `bootstrap` target，未声明这两个 `service` 源目录为输入。服务目录里的注册只描述该目录被装载时的行为。[Forge SPI](../../src/forge/service/main/resources/META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint) · [NeoForge SPI](../../src/neoforge/service/main/resources/META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint) · [根构建](../../build.gradle.kts)

## 早期配置

`config/lazyyyyy/early.properties` 管理共享启动功能。显式 `true` 或 `false` 优先，采用默认值时才检查禁用条件。各功能的默认值与适用范围见 [Faster Module Resolver](faster-module-resolver.md) 和 [Faster Mixin](faster-mixin.md)。[配置定义](../../src/common/common/main/java/settingdust/lazyyyyy/bootstrap/config/LazyyyyyEarlyConfig.java) · [求值顺序](../../src/common/common/main/java/settingdust/lazyyyyy/bootstrap/util/config/FeatureEvaluator.java)

Fabric 在 `config/lazyyyyy/fabric-early.properties` 中读取 `better_log4j_config.earlier_init`，默认在检测到对应模组时提前调用 `onPreLaunch()`，并登记取消后续调用的转换。Fabric 转换清单本身也列出此转换，入口在末尾无条件登记整张清单，因此关闭提前调用并不保证第三方原回调会执行。[Fabric 早期配置](../../src/fabric/common/main/kotlin/settingdust/lazyyyyy/fabric/config/FabricEarlyConfig.kt) · [取消回调](../../src/fabric/common/main/java/settingdust/lazyyyyy/fabric/transformer/better_log4j_config/earlier_init/BetterLog4jConfigTransformer.java) · [Fabric 转换清单](../../src/fabric/common/main/resources/lazyyyyy.fabric.classtransform.json)

## Fabric 的类加载边界

Fabric Loader 与 Mixin 的转换目标由系统类加载器加载。注册入口能从模组类加载器看到 Faster Mixin，并不意味着转换后的目标类也能解析它调用的资源读取器和 Fabric 容器句柄。发布包须让这些类对系统类加载器可见；共享入口使用的早期配置仍应来自当前模组类加载器。
