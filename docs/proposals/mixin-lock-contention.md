# 提案：减少 Mixin 全局锁内工作

状态：待评估，暂不实施。当前只记录源码调查结果、候选方向和重启评估时的验收条件。

## 动机与证据

多个类加载线程共用 Mixin 转换器时，会串行通过转换入口。减少每次转换的持锁工作，可能同时降低计算耗时和后续线程的等待。当前仓库没有保存本次调查可用的 JFR 记录，实际等待占比尚未测量。

此前的独立转换基准使用合成目标类，比较关闭、首建和热读缓存的耗时，未记录每次转换的获锁时间。该基准已移除。

## 已确认的同步与共享状态

本次核对版本为 `net.fabricmc:sponge-mixin:0.17.5+mixin.0.8.7`。以下路径相对该版本 sources JAR 的 `org/spongepowered/asm/` 目录；行号用于定位这次调查的版本。

| 位置 | 已确认行为 | 对优化边界的影响 |
| --- | --- | --- |
| `mixin/transformer/MixinTransformer.java:232,252` | byte[] 和 ClassNode 两个 transformClass 重载均 synchronized | 多个调用共享转换器实例监视器 |
| `mixin/transformer/MixinProcessor.java:271,388` | applyMixins 与 couldTransformClass 同步执行 | 只改外层同步仍有内部串行与共享状态 |
| `transformers/TreeTransformer.java:37–62` | 保存实例 reader/node 状态，readClass 写入 reader | 解析移出锁前须先局部化这些状态 |
| `transformers/TreeTransformer.java:69–83` 与 `transformers/MixinClassWriter.java:50–51` | 输出计算栈帧并调用 ClassInfo.getCommonSuperClass | 局部 writer 仍可能访问共享元数据和触发加载 |
| `mixin/transformer/ClassInfo.java:685,2092–2112` | 静态映射、延迟加载、空值负缓存；类层级和方法关联也有延迟更新 | 不同目标 ClassNode 仍共享类元数据 |

Processor 的配置选择、pendingConfigs、重入计数和错误状态会跨调用变化。插件 preApply/postApply、配置的未处理目标集合，以及 Args/内部类生成器的名称分配和注册表也共享状态。直接删除同步或按目标类拆锁，会让不同线程同时访问这些对象。

## 候选方向与优先级

### 1. 保留同步，消除锁内重复工作

先定位 CPU 与 I/O 热点，再选择改动范围。一个最小候选是 `ClassInfo.forName` 在 get 命中后仍调用 containsKey；可将缺失判断改为 `info == null && !cache.containsKey(name)`。成功命中可少做一次查找，原有空值负缓存继续生效。该候选收益未知。

资源读取已采用来源定向查找，见[资源提供者](../../src/faster-mixin/main/java/settingdust/lazyyyyy/bootstrap/faster_mixin/resource_provider/IResourceProvider.java)。[ClassNodeReader](../../src/faster-mixin/main/java/settingdust/lazyyyyy/bootstrap/faster_mixin/util/ClassNodeReader.java)也已透传 readerFlags。后续优化应从实际重复工作入手；随意增加 SKIP_CODE 或 SKIP_DEBUG 可能丢失元数据消费者使用的信息。

调试导出已有 debug/force 门控。只有导出开启且记录显示它占用显著时间时，再评估序列化或文件写入；异步写入须接收已生成的不可变字节，并保持文件完成和错误处理约定。整个 ClassNode 或 extensions.export 仍可能访问共享状态。

### 2. 局部解析输入字节码

先以短临界区筛选候选类，再用局部 reader 和 node 解析，随后进入原有同步应用路径。直接调用会写实例字段的 readClass 并移到锁外不安全。

原入口先调用 couldTransformClass，未匹配类可直接返回。全量提前解析会增加无目标类的工作，并可能改变无目标非法字节码的行为。筛选与应用之间允许其他调用插入后，配置选择、环境切换、生成类命名及重入顺序也可能变化，原型必须覆盖这些情况。

### 3. 在稳定类层级快照上输出字节码

COMPUTE_FRAMES 会读取 ClassInfo，共同父类查询还可能通过字节码 provider 加载或变换其他类。输出移出锁前，需要完整且不可变的类型层级视图，并规定快照缺少类型时的处理。该方案成本较高，排在输入解析之后。

### 4. 隔离完整处理器状态

进一步并行应用 Mixin 需要一起处理配置、插件、生成器、ClassInfo 和重入行为。该方向涉及上游架构，不作为当前最小改动候选。

## 重启评估时的验证

首先用无缓存负载区分锁等待、持锁工作和转换之外的 I/O。诊断探针分别记录进入转换入口、实际获得监视器和退出的时刻；探针本身须有未插桩对照。JFR 以 monitorClass、调用栈及 previousOwner 核对转换器和处理器监视器，等待总和按线程时间报告。

计时与 JFR 分开运行。JFR 使用 JavaMonitorEnter 与文件 I/O 1 ms 阈值、ExecutionSample 10 ms；没有事件时，可另做低阈值敏感性诊断并记录额外开销。

每次只比较一个候选。原版和候选使用独立 JVM，交替顺序、固定 JDK/堆/依赖哈希/夹具，按 1、2、4、8 线程分别完成至少 12 个配对区组。报告总完成时间、类可用时间、等待与持锁分布，以及配对差和置信区间。新负载须能选择原版或候选实现，并用探针确认两组实际执行了各自的实现。

正确性负载应覆盖：

- 分支合流、接口、继承及共同父类，核对栈帧并实际加载输出类。
- ModifyArgs、内部类、Accessor、生成类名称与注册，核对返回值及重复调用。
- 插件 preApply/postApply、重入、追加配置与环境切换，核对副作用和异常行为。
- 无目标类、无目标非法字节码、debug export，核对快速返回和文件输出。

只有语义与副作用一致、收益在重复测量中稳定，才讨论接入生产。当前维持现有同步，不启动上述实验。
