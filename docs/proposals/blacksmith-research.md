# Blacksmith 调研

调研日期：2026-12-12。上游源码固定在提交 [`bf24e10974eb1686c5d29f014d03e4420c28f43c`](https://github.com/TauMC/Blacksmith/tree/bf24e10974eb1686c5d29f014d03e4420c28f43c)。这是源码分析，不代表实测兼容性、性能收益或已决定移植。

## 定位与版本

Blacksmith 是 ModernFix/VintageFix 的实验性 Java agent，通过 `premain`、隔离类加载器和 ASM 在目标类加载时转换早期加载器代码，并非普通 mod。上游 [README](https://github.com/TauMC/Blacksmith/blob/bf24e10974eb1686c5d29f014d03e4420c28f43c/README.md) 建议 Forge 1.12+ 使用 `-javaagent`；这不是逐项兼容保证。仓库提供的运行配置覆盖 [Forge 1.20.1/47.4.0、Java 17](https://github.com/TauMC/Blacksmith/blob/bf24e10974eb1686c5d29f014d03e4420c28f43c/tests/forge201/build.gradle) 和 [NeoForge 21.1.174、Java 21](https://github.com/TauMC/Blacksmith/blob/bf24e10974eb1686c5d29f014d03e4420c28f43c/tests/neo211/build.gradle)，但配置存在不等于测试通过。Fabric 未见明确支持。26.1、其他 Forge/NeoForge 版本、特定整合包均未验证。

以下以 [注册清单](https://github.com/TauMC/Blacksmith/blob/bf24e10974eb1686c5d29f014d03e4420c28f43c/main/src/main/java/org/embeddedt/blacksmith/impl/TransformerCore.java) 和 [转换器源码目录](https://github.com/TauMC/Blacksmith/tree/bf24e10974eb1686c5d29f014d03e4420c28f43c/main/src/main/java/org/embeddedt/blacksmith/impl/transformers) 为覆盖范围。表中版本指目标类所在技术栈，并非确认支持的版本范围；方法名、字节码或加载顺序不匹配时补丁可能不生效或出错。风险是源码分析推断，非已复现故障。

## 已注册补丁

| 补丁 | 适用目标及机制 | 风险与 Lazyyyyy 关联 |
| --- | --- | --- |
| FML Scanner | Forge `moddiscovery.Scanner`：ASM 读取跳过方法代码、调试信息和栈帧，并抑制扫描日志。 | 如下游扫描器依赖被跳过的信息会改变结果；日志减少不利诊断。Lazyyyyy 未发现同一扫描器补丁。 |
| 并行扫描 | Forge `BackgroundScanHandler` 将单线程扫描池改为固定线程池；线程数为 `max(CPU-1,1)`，并调整完成文件处理。 | 并发暴露扫描器和 mod 数据竞态，CPU/内存争用；需比较扫描结果而非只量时间。Lazyyyyy 的异步/延迟加载是不同阶段。 |
| 模块发现与包扫描 | SecureJarHandler 的 `JarModuleFinder` 并行构造模块引用；`Jar.getPackages` 跳过 assets/data 并改写过滤/映射。 | 非标准 JAR 布局、遗漏包或并发顺序可能改变模块解析；需对比完整包集合。与 Lazyyyyy 模块解析优化发生在相邻但不同阶段。 |
| 签名校验 | `SecureJarVerifier.getJarVerifier` 禁用验证；`Jar` 的 `verifyPath`/`getFileStatus` 也被改写。 | **安全及兼容性风险高**：影响签名和来源状态语义；不可视为等价的常规优化。Lazyyyyy 未发现相同设计，不建议直接移植。 |
| Mod provider 路径过滤 | Forge `AbstractModProvider`/`AbstractModLocator.createMod` 改写 `SecureJar.from` 的路径过滤参数。 | 过滤范围改变可能暴露不应发现的文件或导致冲突；需实际比较候选路径。Lazyyyyy 无已确认等价项。 |
| 模块解析 | ModLauncher `ModuleLayerHandler.buildLayer` 的 `resolveAndBind` 转到自定义 `ConfigurationUtil`；[Hooks17](https://github.com/TauMC/Blacksmith/blob/bf24e10974eb1686c5d29f014d03e4420c28f43c/java17/src/main/java/org/embeddedt/blacksmith/impl/Hooks17.java) 中原版对照默认关闭。 | 强依赖模块和服务绑定语义，自定义实现在调用中不使用传入的 `after` finder，需重点检查。Lazyyyyy 已有 JDK 自动模块解析优化，机制不同，不应叠加而不做语义和性能测试；见 [现有规范](../specs/faster-module-resolver.md)。 |
| ZIP 文件系统复用 | ModLauncher `UnionFileSystem` 与 Forge JarJar `PathFileSystem` 将新建 ZIP FS 重定向到 interner，调整关闭行为；Union FS 的 channel/exists 走安全 hook。 | 生命周期、文件锁、关闭后复用与并发读写风险，尤其 Windows；需要验证资源释放和热替换。与 Lazyyyyy 的资源定位优化相邻，但不等价。 |
| LaunchWrapper manifest 缓存 | 旧版 LaunchWrapper 的 `LaunchClassLoader` 对 `JarFile.getManifest` 转到缓存 hook。 | 缓存生命周期和关闭/更换 JAR 后的陈旧值、内存占用需验证；主要涉及 Forge 1.12 等旧架构，非本项目当前版本矩阵。 |
| LaunchWrapper Java 9+ | 替换 `Launch` 构造器中获取类加载器的调用，兼容新 JVM 类路径行为。 | 依赖 JVM/启动器细节；不是性能收益证明。当前 Lazyyyyy 不支持 1.12。 |
| ObjectHolder final 字段 | Java 9+ 的 Forge `ObjectHolderRef.FinalFieldHelper` 使用反射重写赋值相关方法；Java 8 及更低不应用。 | 新 JVM 的 final 字段限制、反射权限及注册语义可能失败；属于兼容性补丁，不应假定提升性能。 |
| NightConfig 文件监听 | 将 `WatcherThread` 中匹配到的 1000 纳秒等待改为 1 秒，降低空转。 | 文件变化响应延迟增加；只对匹配到的实现有效。与 Lazyyyyy 现有启动优化无已确认重合。 |
| Transformer 发现资源关闭 | Forge `ModDirTransformerDiscoverer.visitFile` 和 NeoForge `TransformerDiscovererConstants.shouldLoadInServiceLayer` 补充资源关闭；源代码关联 [FML issue 289](https://github.com/neoforged/FancyModLoader/issues/289)。 | 提前关闭或异常路径资源所有权需要验证；倾向句柄泄漏修复，非吞吐量保证。Lazyyyyy 未发现同一补丁。 |
| BootstrapLauncher | 改写 `BootstrapLauncher.main` 中与 SecureJar 名称及列表插入有关的指令。 | 字节码形状和模块发现顺序敏感；具体收益及所有加载器版本仍待验证，不能仅凭名称推断。 |
| Mixin LaunchWrapper service | Java 24+ 且 classpath 包含 ModLauncher 时，替换 `MixinServiceLaunchWrapper` 以绕过 [JDK-8350481](https://bugs.openjdk.org/browse/JDK-8350481)。 | 依赖启动环境检测和 ServiceLoader 行为；非通用 Mixin 优化。Lazyyyyy 的 Faster Mixin 主要优化资源/refmap 查找，见 [规范](../specs/faster-mixin.md)。 |
| EventBus ListenerList | 延迟创建监听器列表实例；空列表回退到父级或共享空数组，并改写注册/注销等路径。 | 继承链、并发注册、注销和事件投递语义需回归；可能与其他 EventBus transformer 冲突。Lazyyyyy 未发现同一实现。 |

## 不启用的实验及建议

[FMLScannerTransformer](https://github.com/TauMC/Blacksmith/blob/bf24e10974eb1686c5d29f014d03e4420c28f43c/main/src/main/java/org/embeddedt/blacksmith/impl/transformers/FMLScannerTransformer.java) 的 `USE_SCAN_CACHING = false`：虽然仓库有扫描结果序列化代码，当前提交不会默认启用该缓存，不能把它列为已生效优化。上游注册转换器也不保证运行时都匹配；没有逐项开关或冲突兼容性承诺的证据。

Lazyyyyy 当前构建目标见 [构建脚本](../../build.gradle.kts)，主要为 Fabric/Forge 1.20.1、Fabric/NeoForge 1.21.1 和 26.1 系列。候选研究应优先衡量扫描跳过和句柄释放等可验证点，先分别建立加载器及版本矩阵、字节码命中和扫描结果一致性测试；并行扫描再做竞态及资源占用测试。模块解析与现有实现先做对照，不建议同时启用两个改写；签名验证绕过应单独作安全决策。任何收益、相互兼容性和 26.1 可用性目前均未知。

本次仅静态阅读源码及运行配置，未构建、未启动游戏、未运行基准；未找到可据此确认发布覆盖范围或测试通过的证据。
