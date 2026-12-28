# Lazyyyyy 0.16.7 仓库审查

基线 `2f7dd2a`。范围从构建、发布、启动转换、版本服务到资源缓存、异步渲染和性能证据。以下区分实测结果和静态风险。本次未重新启动全部加载器，也未重新测量帧率。

## 优先处理

|优先级 / 证据|位置与触发条件|影响与建议|
|---|---|---|
|高，静态核对|`.github/workflows/{build,publish}.yml` 都运行 `build :buildSrc:test`。在 Gradle 脚本与工作流中未找到对仓库顶层 `tests/` 独立驱动的调用。|发布成功不代表这些回归通过。先将无需游戏的行为测试接到同一 `check` 入口，Java main 测试务必用 `-ea`。涉及平台的检查使用本次构建的通用 JAR，而非取 `build/libs` 里第一个文件。无需在两个工作流里复制测试清单。|
|高，静态风险|`StellarQuadMixin.java:17–21` 允许零命中且读取槽位 18 至 21。`SkyClipTest` 测裁剪数学，不会发现目标更新后不再注入或取错四个角。`WariumTracerMixin` 同样允许零命中。|保留用户端可选兼容，在已声明支持的目标 JAR 上断言转换命中和参数来源。不能把构建成功或数学测试通过当成整合成功。|
|中，已复现|`benchmarks/render-compat/client-timing/paired.py:8`：输入只有 `mode,block,frame_ms` 表头，退出码仍是 0。|自动化会将没有观测值当成成功。检查块编号是否恰为 0 到 23、每个四块组的模式是否齐全，残缺时输出原因并非零退出。完整数据不应改变统计结果。|
|中，静态风险|`ServiceLoaderUtil.java:44,76` 在构造和枚举 provider 时捕获所有 `Throwable`。例如构造函数抛出 `OutOfMemoryError`，只要另一 provider 成功，方法仍可返回结果。|可选 provider 缺类或版本不匹配与 JVM 致命错误不是同一种失败。保留对预期加载失败的兼容，优先传播致命错误，并保留原始 cause。不要简单改成只捕获 `Exception`，SPI 本身也用 `ServiceConfigurationError` 报错。|
|中，静态风险|`FeatureConfigEdits.save` 的 `file.writeText(updated)` 与 `ConfigIO.save` 的 `newBufferedWriter(path)` 均直接截断目标。解析错误测试不能覆盖截断后写入失败。|UI 编辑尤其应保护用户原文件：同目录临时文件写完再替换；测试失败后原始字节保持不变。无需重写现有 properties 合并器。|

## 可以减掉什么

- `benchmarks/render-compat/warium/run.py` 即使传入目标 JAR，仍依赖仓库以外的 `Runner.java` 和另一项目生成的 classpath。它适合作者本地剖析，不适合作为发布证据。若无人维护这两项输入，可撤掉离线计时，保留候选筛选语义比对以及可复算的客户端 `frames.csv.gz`。固定视角计时不是战斗和转镜头的画面验收。
- Faster Mixin 的多个 Python 入口不能按数量认定重复。`verify_missing_target.py` 测准备阶段的失败语义，`verify_mixin_config.py` 测版本间指令变化，`verify_reader_compatibility.py` 测 provider 真实调用，`verify_reader.py` 测打包。可以合并启动和定位依赖的公共部分，不宜删除上述任一类独有断言。
- `buildSrc` 的矩阵与元数据测试、发行 JAR 的 SPI 检查、游戏内启动是不同层。前者验证如何组装，后两者验证实际装入了什么以及能否使用。不要用三套手写支持版本清单重复证明同一件事。

## 不建议简化的设计

- **渲染器生命周期：** `RendererSlot` 的 owner 和等待图处理同线程递归与跨线程互等；`RendererGeneration` 阻止旧任务在重载后通知监听器；`enqueue` 的内联防护防止 caller-runs 调度器把构建塞回绘制线程。它们针对不同故障。不要用一个同步 `lazy` 或一把大锁替换。
- **资源缓存：** 用 `javac` 单独编译生产 `LazyResourceMap` 和 `VerifyLazyResourceMap`，用 `java -ea` 运行通过。该测试验证未访问键不加载、并发读取只构建一次、不相关键不互相阻塞以及异常记忆。这比用多组重复输入测一次 `get` 有价值。
- **启动与平台：** `FasterModuleResolverEntrypoint` 限制 Java 17/21 是对 JDK 内部转换的边界，不能因 CI 使用 Java 25 就去掉。验证应比较实际转换前后的模块可读关系，不仅比较耗时。`MinecraftVersion.select` 对重叠服务按基线选择、同优先级报错，也不应退化为取注册顺序第一项。
- **Forge 事件监听器：** `ListenerListGate` 的重复转换检查与字段 `volatile` 处理，分别解决重复应用和跨线程可见性。删除前需要证明实际加载器只转换一次且能提供等价的安全发布，仅凭代码看似防御性不足以删除。

建议顺序：先修可复现的假成功并接入便宜的现有回归，再验证真实转换命中，最后精简不能独立复现的计时设施。没有证据支持先重写异步架构或批量删测试。