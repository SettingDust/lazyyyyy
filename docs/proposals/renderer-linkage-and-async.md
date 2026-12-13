# Renderer 类延迟链接与异步请求（实验提案）

1.20.1、1.21.1 和 26.1 的普通实体默认启用异步构造，依赖延迟实体表。延迟链接仍处于提案阶段。

## 证据与边界

对本地 Minecraft 客户端用 javap -v -p 检查 EntityRenderers，按 register 前的 invokedynamic 关联 BootstrapMethods。每版各取一个开发制品，不代表所有加载器变换后的结果。

|版本|注册|构造器引用（不同实现类）|本类静态方法|
|---|---:|---:|---:|
|1.20.1|123|99（92）|24|
|1.21.1|129|105（97）|24|
|26.1.2|155|114（105）|41|

此前基准的 Fresh 冷工厂 JFR 中，97 个 owner 里有 94 个出现在 ProviderAccess 下的类加载记录。这只是候选覆盖，不是可避免的加载量。相同 owner 可对应不同常量池句柄。

JBR 25 独立探针（javac --release 17，默认和 -Xverify:all）：接口 Provider.make(Object): Base；用不同 JVM 分别读取静态 Provider 字段，再调用 make。直接 Target::new 以及静态桥内 return new Target(c) 都在读取字段结束前加载 Target；静态桥内 Provider original = Target::new; return original.make(c) 推迟到 make。用 -Xlog:class+load=info 观察类加载而非构造或静态初始化。此结论仍需在游戏变换链验证。

## 实验 A：保留原调用点，延迟执行

1. 当前 createEntityRenderers 包装已晚于类初始化，register 入参也已链接。先在隔离探针的 Mixin 插件对目标 ClassNode 做一次改写，核对变换顺序和导出结果，再选生产接入位置。无需按字符串反射查找实现类。
   本地 MixinExtras 0.5.3 的 ConstructorReferenceExpression 能匹配构造引用，但 SimpleExpression 只标记表达式类型，LMFPostProcessor 未提供 WrapOperation 的 SimpleOperation 所需的参数和返回值标记。NEW 也不是该 indy。包装表达式结果不能阻止原始链接。
2. 仅匹配原版 <clinit> 内已核对的实体键、无捕获 LambdaMetafactory.metafactory、构造句柄 (Context)V、紧邻对应 register 的指令。按运行时命名空间校验 owner、SAM、描述符和注册形状；拒绝未知覆盖、额外捕获、altMetafactory、玩家及第三方目标。先生成完整变更计划，结构不符保留原类。
3. 外层 indy 只引用当前类的 private static synthetic bridge(Context): EntityRenderer，所有外层类型均不含具体实现。桥内复制原 indy，加载 Context，再按原 SAM 调用 create 并返回。保留原引导参数与访问上下文；按完整调用点去重而非按实体键缓存实例。不可把具体构造句柄作为外层 bootstrap 参数。
4. 不改注册顺序、键、Map 或 provider 覆盖规则。检查类验证、其他 lambda、模型注册以及其他模组是否仍提前加载这些类。链接错误可能推迟到首次使用，不能在类定义后撤销；保留原异常，不二次创建。
5. 关闭异步，比较未改和改写两组，新 JVM 正反序；独立记录类初始化前、注册后、标题页、首次八类、全遍历的已加载类集合和墙钟。诊断录制与计时分开。对比键集、最终类型、事件、129/301/104 及 Fresh 147 roots。若只移动计时边界或标题页前已被迫加载，不推广。

## 实验 B：仅世界绘制允许跳过

六个目标共用进程级 CoroutineScope 和容量 32 的 Channel。普通延迟项默认在后台执行 provider.create(context)，包括 EMF 和 ETF 环境。参见 [EMF 绑定风险](emf-async-audit.md)。

- 1.20.1 和 1.21.1 在 renderLevel 调用 shouldRender 前判断，在 renderEntity 获取光照前兜底。26.1 在 extractVisibleEntities 中检查 shouldRender 和载具旁路 hasIndirectPassenger，避免提取未就绪实体的渲染状态。普通 Map 查询、GUI 和未知键仍走原路径。
每个 Slot 同时只允许一次构造尝试。绘制请求非阻塞投递；满队时不占用 Slot，下次绘制可重试。每次成功投递启动一个协程消费一项，由 Dispatchers.Default 控制并行度。结果留在 Slot，由渲染线程或同步查询发布。
普通查询保持同步语义：可接管尚未开始的任务，或在不持 Slot 锁时等待同一结果。能力实现必须不依赖渲染线程回调，且工厂不得访问 GPU 或当前资源代的可变状态。
工厂失败后，下一次读取结果的绘制请求或同步查询会收到原异常。该次调用不会重试，后续请求可重新构造。
客户端主资源管理器进入 `createReload` 或 `close` 时，旧表停止后台调度，等待已开始的构造和通知结束。后台线程在领取任务前检查资源代，使普通查询可以同步接管被跳过的任务。旧表继续返回真实实例，失效后不再发送创建事件。详见[客户端资源重载](../specs/renderer-loading.md#客户端资源重载)。
先独测协程 Slot 状态与取消协议，再测异步；之后再做链接 × 异步四格对照。确认协程核心库在所有目标的编译和运行时均可用，且不靠调试依赖传递提供 API。核对 Provider 任务的资源独立性，再测重载、替换 Provider、异常、队列饱和与同步抢占。额外获准进入测试世界后测首个可见帧、跳过帧数、P95/P99 帧时间、卸载和重载竞态。未验证前不能把标题页 tick 当作实际跳帧。

可选接口 AsyncRendererProvider 的 prepareRenderer 在建表时调用，返回 null 表示同步构造，返回闭包可替换后台任务。未实现接口的 Provider 也会入队，线程安全取决于实际构造路径。

`invokedynamic` 嵌套桥仍是另一项字节码链接实验：它尝试把具体 Renderer 类的链接推迟到 Provider 首次调用。协程调度不会推迟类链接；反过来，延迟链接也不会提供异步、安全或取消语义。两者必须分开测量与验收。