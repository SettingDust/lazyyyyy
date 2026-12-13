# 异步实体渲染器：全 Provider 构造压力测试

## 已实现的实验

Fabric 和 NeoForge 1.21.1 开启普通实体延迟加载时，lazy_entity_renderers.async 默认开启。已有 false 设置仍生效。EMF 和 ETF 环境也执行异步构造，不做线程兼容保护；若其与后台构造不兼容，异常直接暴露，可能中断当前绘制或资源加载。

普通延迟项默认在后台调用 create(context)。实现 AsyncRendererProvider 后可返回替代任务或以 null 退出异步。旧表任务仍可运行，捕获的资源可能已失效。涉及 GPU、主线程回调或资源释放的工厂仍有风险。

建表时只为延迟项准备任务。首次渲染请求触发入队，队列满时跳过本次绘制，后续请求重试。普通 Map 查询可同步构造、接管排队任务或等待已开始的构造。

任务成功进入容量 32 的 Channel 后，启动一个协程取出并执行队首任务。并行度由 Dispatchers.Default 决定，同一个 Slot 复用进行中的任务。EMF 的模型绑定和 ETF 的共享缓存存在并发风险。此前的[并行基准](../../benchmarks/entity-models/renderer-async-parallel-2026-12-13.md)使用固定数量的消费者。

渲染请求用 tryLock，不等任务，不在拒绝时内联。首次请求返回 false；下次请求或同步查询消费完成结果，沿用事件重入规则。同步查询仍在调用线程通知；不是全局主线程事件保证。任务异常由下次消费原样抛出，不默默隐藏实体。可见性检查早于视锥剔除，可能提前调度。

复现：在根目录使用 JBR 25，先离线 build，再换用唯一的 benchName。
```powershell
./gradlew.bat --offline --no-configuration-cache -I benchmarks/entity-models/client.gradle -PbenchName=lazy-base-allasync -PbenchProfile=base -PasyncAll runVersionFabric211Client
./gradlew.bat --offline --no-configuration-cache -I benchmarks/entity-models/client.gradle -PbenchName=lazy-mods-allasync -PbenchProfile=mods -PasyncAll runVersionFabric211Client
./gradlew.bat --offline --no-configuration-cache -I benchmarks/entity-models/client.gradle -PbenchName=lazy-fresh-allasync -PbenchProfile=fresh -PasyncAll runVersionFabric211Client
```

全表探针主动请求全部 129 个键，记录各 Provider 的耗时、线程和异常。任务共用原始 Context 和 ModelSet。

## 历史基线（单消费者，未测并行构造）

Fabric 1.21.1 三组真实客户端全表压力测试均完成：原版、EMF＋ETF、EMF＋ETF＋Fresh Animations 各 129/129 成功，失败数均为 0，执行线程均为 DefaultDispatcher-worker-1。总历时分别为 186.977 ms、214.100 ms、993.292 ms。EMF＋ETF 单 Provider 均值/P95/最大为 0.624/2.581/5.521 ms；加入 Fresh Animations 后为 7.289/25.605/40.667 ms。完整记录与测试边界见 [压力测试报告](../../benchmarks/entity-models/renderer-async-pressure-2026-12-13.md) 及报告链接的三份 CSV。客户端未进入存档或渲染世界；此结果不能证明游戏内实体渲染、资源重载竞争或全面模组兼容。

## 离线验证

Fabric 和 NeoForge 1.21.1 的生产调度器在 JVM 可用处理器数为 1、2、16 时分别验证了 1、2、4 个任务同时进入执行区。测试最多提交 4 个阻塞任务。

JBR 25 下分别加载 Fabric 和 NeoForge 1.21.1 的生产 Kotlin 类，使用同一份原版命名客户端依赖。[默认调度测试](../../tests/renderer-async/DefaultProviderTest.java) 各跑 100 轮，后台和调用线程同步起跑，分别构造 PigRenderer。模型集只提供本体和鞍具两层。每组验证 100 次默认异步、100 次显式退出和 200 次调用线程发布。[Slot 测试](../../tests/renderer-async/RendererAsyncTest.kt) 各通过 100 轮争用。

扫描原版 renderer.entity 包下 114 个顶层 Renderer 类的 121 个构造器，未发现直接调用 RenderSystem 或 GlStateManager。9 处取得方块调度器，6 处取得模型管理器，2 处取得资源管理器。VillagerProfessionLayer 构造器只保存资源管理器引用。扫描未覆盖完整调用链、模组注入及重载竞争。

## 旧实现与当前依赖：静态字节码审查

对象：Fabric EMF 3.3.16、ETF 7.2.9。下列偏移仅对被审查版本有效。

- [xplat EMF](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/lazy_entity_renderers/entity_model_features/EMFManagerMixin.java) 同步 amountOfLayerAttempts、改用 CopyOnWriteArrayList 储存 loadingExceptions。新版计数已在 EMFModelHandler，类型为 ConcurrentHashMap。旧 [ETF 补丁](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/entity_sound_features/async_sound_events/entity_texture_features/ETFManagerMixin.java) 位于异步音效路径，只处理目录缓存。不能照搬字段注入。
- MixinEntityModelLoader 返回路径调用 EMFModelHandler.injectIntoModelRootGetter（187/762 写 EMFManager.lastCreatedRootModelPart），MixinModel.emf$discoverEMFModel 在模型构造时读取、绑定、清空（8/11/15）。A 烘焙、B 烘焙、A 构造即可错绑。只锁 bakeLayer 不足。
- remapVanillaModelId 依赖 traderLlamaHappened、lastUndeadHorse 的顺序。currentSpecifiedModelLoading 已是 ThreadLocal，但仍需在 finally 恢复嵌套上下文。cache_JemDataByFileName 是 HashMap，缓存对象本身还需隔离。
- setupAnimationsFromJemToModel 写全局 isAnimationValidationPhase，VariableRegistry.lambda$new$3 读取。仅改变写端不能隔离验证态。
- EMFModelPartRoot.discoverAndInitVariants → ETFApi.getVariantSupplierOrNull → ETFVariantSuffixProvider.getVariantProviderOrNull → PropertiesRandomProvider.of。ETFDirectory.getDirectoryOf 可写 ETF_DIRECTORY_CACHE（HashMap），grabSpecialProperties 分支还会改配置与集合。单后台线程也会和主线程竞争。

## 可实施的拆分顺序（未实现）

1. 主线程选定模型 ID、目录、资源包优先级，复制 JEM 输入并关闭流。按资源代、实际资源和解析选项合并请求。先审查 Gson 适配器是否只操作局部对象；通过后只移出 getJemDataWithDirectory 的 fromJson（偏移 157），保留 prepare（199）、缓存提交（221）及 ETF 变体处理在主线程。未完成时世界请求跳过；普通查询取同步路径，不等主线程回调。
2. 把根模型交接改成每次构造的上下文栈，消费须匹配本次模型，异常和嵌套均恢复；顺序依赖先由主线程解析为显式 ID。传递独占的树和不可变纹理/变量描述，后台只做纯模型树烘焙、动画词法与语法解析。不要跨任务共享可变 JEM 或动画实例。
3. 校验状态的读写端同时改成作用域上下文。变量绑定、模型引用、ETF 配置写入、GPU 操作和事件留在主线程。资源代切换丢弃旧结果，无法隔离的适配器或模组保留原路径。
4. 验收需覆盖交错烘焙和构造、嵌套失败、同线程复用、重载中途切代、变体和逐模型动画绑定对照。129/301/104 与 Fresh 147 roots 只是计数检查，不足以排除串模型。通过后才考虑放开对应阶段。
