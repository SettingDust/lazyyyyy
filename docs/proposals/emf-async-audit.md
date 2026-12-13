# 异步实体渲染器：全 Provider 构造压力测试

## 已实现的实验

1.20.1、1.21.1 和 26.1 的普通实体延迟加载默认开启 lazy_entity_renderers.async，已有 false 设置仍生效。EMF 和 ETF 不自动回退。构造异常在消费时抛出，但模型元数据错绑可能没有异常。

1.20.1 和 1.21.1 默认启用 `entity_model_features.root_binding`。在 Mixin 合并后，补丁把 EMFModelHandler 与 Model 中对 `EMFManager.lastCreatedRootModelPart` 的读写改为线程局部访问。原先写 null 的位置调用 remove()。同一线程仍只有一个槽位，嵌套写入仍会覆盖前值，异常跳过清空时也不会额外清理。26.1 在插件中跳过这两个 Mixin。

普通延迟项默认在后台调用 create(context)。实现 AsyncRendererProvider 后可返回替代任务或以 null 退出异步。旧表任务仍可运行，捕获的资源可能已失效。涉及 GPU、主线程回调或资源释放的工厂仍有风险。

建表时只为延迟项准备任务。首次渲染请求触发入队，队列满时跳过本次绘制，后续请求重试。普通 Map 查询可同步构造、接管排队任务或等待已开始的构造。

任务成功进入容量 32 的 Channel 后，启动一个协程取出并执行队首任务。并行度由 Dispatchers.Default 决定，同一个 Slot 复用进行中的任务。EMF 的模型绑定和 ETF 的共享缓存存在并发风险。此前的并行基准使用固定数量的消费者。

渲染请求用 tryLock，不等任务，不在拒绝时内联。首次请求返回 false；下次请求或同步查询消费完成结果，沿用事件重入规则。同步查询仍在调用线程通知；不是全局主线程事件保证。任务异常由下次消费原样抛出，不默默隐藏实体。可见性检查早于视锥剔除，可能提前调度。


全表探针主动请求全部 129 个键，记录各 Provider 的耗时、线程和异常。任务共用原始 Context 和 ModelSet。

## 历史基线（单消费者，未测并行构造）

Fabric 1.21.1 三组真实客户端全表压力测试均完成：原版、EMF＋ETF、EMF＋ETF＋Fresh Animations 各 129/129 成功，失败数均为 0，执行线程均为 DefaultDispatcher-worker-1。总历时分别为 186.977 ms、214.100 ms、993.292 ms。EMF＋ETF 单 Provider 均值/P95/最大为 0.624/2.581/5.521 ms；加入 Fresh Animations 后为 7.289/25.605/40.667 ms。客户端未进入存档或渲染世界；此结果不能证明游戏内实体渲染、资源重载竞争或全面模组兼容。

## 离线验证

[根模型隔离测试](../../tests/renderer-async/ModelRootBindingTest.java) 对四份旧版 EMF 3.3.16 的原始处理器和回调字节码执行改写，每份替换一次读取、三次写入。双线程交错读写及清空通过 1,000 轮。未验证客户端实际合并顺序或画面。

Fabric 和 NeoForge 1.21.1 的生产调度器在 JVM 可用处理器数为 1、2、16 时分别验证了 1、2、4 个任务同时进入执行区。测试最多提交 4 个阻塞任务。

JBR 25 下分别加载 Fabric 和 NeoForge 1.21.1 的生产 Kotlin 类，使用同一份原版命名客户端依赖。[默认调度测试](../../tests/renderer-async/DefaultProviderTest.java) 各跑 100 轮，后台和调用线程同步起跑，分别构造 PigRenderer。模型集只提供本体和鞍具两层。每组验证 100 次默认异步、100 次显式退出和 200 次调用线程发布。[Slot 测试](../../tests/renderer-async/RendererAsyncTest.kt) 各通过 100 轮争用。

扫描原版 renderer.entity 包下 114 个顶层 Renderer 类的 121 个构造器，未发现直接调用 RenderSystem 或 GlStateManager。9 处取得方块调度器，6 处取得模型管理器，2 处取得资源管理器。VillagerProfessionLayer 构造器只保存资源管理器引用。扫描未覆盖完整调用链、模组注入及重载竞争。

## 旧实现与当前依赖：静态字节码审查

对象：Fabric EMF 3.3.16、ETF 7.2.9。下列偏移仅对被审查版本有效。

- [xplat EMF](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/lazy_entity_renderers/entity_model_features/EMFManagerMixin.java) 同步 amountOfLayerAttempts、改用 CopyOnWriteArrayList 储存 loadingExceptions。新版计数已在 EMFModelHandler，类型为 ConcurrentHashMap。旧 [ETF 补丁](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/entity_sound_features/async_sound_events/entity_texture_features/ETFManagerMixin.java) 位于异步音效路径，只处理目录缓存。不能照搬字段注入。
- EMF 3.3.16（1.20.1 Fabric/Forge、1.21.1 Fabric/NeoForge）：EntityModelSet.bakeLayer 返回时，MixinEntityModelLoader.emf$injectModelLoad 在字节码位置 19 调用 EMFModelHandler.injectIntoModelRootGetter。它在 187 清空静态 EMFManager.lastCreatedRootModelPart，747 创建根，754 检查 containsCustomModel，成立时在 762 写入根。之后 Model 构造尾部的 MixinModel.emf$discoverEMFModel 在 8 读取、11 存入实例 emf$thisEMFModelRoot、15 清空静态字段。没有检查根的归属。
- 可达交错：A 写入根 A，B 写入根 B，A 构造尾取走 B 并清空，B 构造尾读到 null。B 仅清空也可能让 A 漏绑。错误的是 EMF 元数据，不是 bakeLayer 返回值。1.21.1 Fabric 的 MixinLivingEntityRenderer.emf$getTextureRedirect 据此取顶层 JEM 纹理，emf$grabEntity 据此设置 isMainModel。只锁 bakeLayer 或添加 volatile 不能覆盖消费窗口。这里是静态分析，未在游戏中复现。
- 26.1 Fabric/NeoForge 的同版 EMF 仍写该字段，但构造尾直接从 ModelPart 实参或 EMFModelPart.getRoot() 绑定（23/48），52 仅清空。检查这两份 JAR 未发现该字段读取；不代表其他共享状态安全。
- remapVanillaModelId 依赖 traderLlamaHappened、lastUndeadHorse 的顺序。currentSpecifiedModelLoading 已是 ThreadLocal，但仍需在 finally 恢复嵌套上下文。cache_JemDataByFileName 是 HashMap，缓存对象本身还需隔离。
- setupAnimationsFromJemToModel 写全局 isAnimationValidationPhase，VariableRegistry.lambda$new$3 读取。仅改变写端不能隔离验证态。
- EMFModelPartRoot.discoverAndInitVariants → ETFApi.getVariantSupplierOrNull → ETFVariantSuffixProvider.getVariantProviderOrNull → PropertiesRandomProvider.of。ETFDirectory.getDirectoryOf 可写 ETF_DIRECTORY_CACHE（HashMap），grabSpecialProperties 分支还会改配置与集合。单后台线程也会和主线程竞争。

## 可实施的拆分顺序（未实现）

1. 主线程选定模型 ID、目录、资源包优先级，复制 JEM 输入并关闭流。按资源代、实际资源和解析选项合并请求。先审查 Gson 适配器是否只操作局部对象；通过后只移出 getJemDataWithDirectory 的 fromJson（偏移 157），保留 prepare（199）、缓存提交（221）及 ETF 变体处理在主线程。未完成时世界请求跳过；普通查询取同步路径，不等主线程回调。
2. 把根模型交接改成每次构造的上下文栈，消费须匹配本次模型，异常和嵌套均恢复；顺序依赖先由主线程解析为显式 ID。传递独占的树和不可变纹理/变量描述，后台只做纯模型树烘焙、动画词法与语法解析。不要跨任务共享可变 JEM 或动画实例。
3. 校验状态的读写端同时改成作用域上下文。变量绑定、模型引用、ETF 配置写入、GPU 操作和事件留在主线程。资源代切换丢弃旧结果，无法隔离的适配器或模组保留原路径。
4. 验收需覆盖交错烘焙和构造、嵌套失败、同线程复用、重载中途切代、变体和逐模型动画绑定对照。129/301/104 与 Fresh 147 roots 只是计数检查，不足以排除串模型。通过后才考虑放开对应阶段。
