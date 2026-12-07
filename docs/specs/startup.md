# 启动阶段的配置和转换

## 入口及有效范围

Fabric 的预加载 SPI 指向 `LazyyyyyFabricEntrypoint`。预加载器调用它时，入口读取配置，从容器的 `boot` 目录向系统类加载器注入 JAR，再调用模块与 Mixin 初始化，最后登记 Fabric 转换清单。找不到容器或 `boot` 路径会在 `orElseThrow()` 处终止该入口。[Fabric SPI](../../src/fabric/common/main/resources/META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint) · [入口](../../src/fabric/common/main/kotlin/settingdust/lazyyyyy/fabric/LazyyyyyFabricEntrypoint.kt)

Forge、NeoForge 的 `service` 源目录各保存预加载 SPI、加载器桥接和 SecureJar 资源转换。根构建嵌入的是 `bootstrap` target，未声明这两个 `service` 源目录为输入。服务目录里的注册只描述该目录被装载时的行为。[Forge SPI](../../src/forge/service/main/resources/META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint) · [NeoForge SPI](../../src/neoforge/service/main/resources/META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint) · [根构建](../../build.gradle.kts)

## 早期配置

`config/lazyyyyy/early.properties` 定义 `faster_mixin`（默认开）、`faster_mixin.cache`（默认关）与 `faster_module_resolver`（默认开）。显式 `true` 或 `false` 优先，默认状态才检查禁用条件。Java 主版本大于 21 时默认跳过模块优化，Fabric 为该功能登记始终成立的禁用条件。启用时入口登记 `java.lang.module.Resolver` 的转换，集中收集当前配置及父配置的模块，为自动模块补齐可读关系和自动模块之间的传递关系。[配置定义](../../src/common/common/main/java/settingdust/lazyyyyy/config/LazyyyyyEarlyConfig.java) · [求值顺序](../../src/common/common/main/java/settingdust/lazyyyyy/util/config/FeatureEvaluator.java) · [图构造](../../src/faster-module-resolver/main/java/settingdust/lazyyyyy/faster_module_resolver/transformer/ResolverTransformer.java)

Fabric 在 `config/lazyyyyy/fabric-early.properties` 中读取 `better_log4j_config.earlier_init`，默认在检测到对应模组时提前调用 `onPreLaunch()`，并登记取消后续调用的转换。Fabric 转换清单本身也列出此转换，入口在末尾无条件登记整张清单，因此关闭提前调用并不保证第三方原回调会执行。[Fabric 早期配置](../../src/fabric/common/main/kotlin/settingdust/lazyyyyy/fabric/config/FabricEarlyConfig.kt) · [取消回调](../../src/fabric/common/main/java/settingdust/lazyyyyy/fabric/transformer/better_log4j_config/earlier_init/BetterLog4jConfigTransformer.java) · [Fabric 转换清单](../../src/fabric/common/main/resources/lazyyyyy.fabric.classtransform.json)

## Mixin 配置、引用映射与实验缓存


本地 `0.14.19-53-g4e0ccc9.dirty` 的 Fabric 容器没有 `boot/` 条目。以该容器运行上述预加载入口会遇到缺项，后续共享优化没有已验证的启动路径。Fabric 转换清单还将配置名和提供它的模组容器一起传给 Mixin。共享清单适配 `MixinInfo` 和 `ClassInfo` 的字节码读取接口。[容器来源](../../src/fabric/common/main/java/settingdust/lazyyyyy/fabric/transformer/faster_mixin/FabricMixinBootstrapTransformer.java) · [共享清单](../../src/faster-mixin/main/resources/lazyyyyy.faster_mixin.classtransform.json)
关闭 `faster_mixin` 会从共享入口直接返回，包括跳过缓存转换。开启后，配置和 refmap 优先向配置来源读取资源。来源未实现资源接口或抛出 `IOException` 时，改用 Mixin 服务查找；来源直接返回空值时，读取器将其传回。refmap 未读到时使用默认映射。[共享入口](../../src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin/FasterMixinEntrypoint.java) · [资源读取](../../src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin/resource_provider/IResourceProvider.java) · [引用映射](../../src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin/resource_provider/ReferenceMapperCreator.java)

显式开启缓存后，入口额外登记目标类与生成类转换。缓存管理器用目标类字节以及可取得的 Mixin 来源哈希计算键，按键和类名读取 `.cache/lazyyyyy/mixin/targets`。命中时恢复类节点；未命中时执行原转换，转换成功才保存。来源缺少哈希接口时记录警告并继续计算。缓存清单还处理会话标识及 Args、内部类、LocalRef 生成器状态。单独存在的 `MixinExtrasBootstrapTransformer` 未列入该清单。[缓存管理器](../../src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin/cache/MixinCacheManager.java) · [转换清单](../../src/faster-mixin/main/resources/lazyyyyy.faster_mixin.cache.classtransform.json)
