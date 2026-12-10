# Refmap 查找基准

比较同一资源类路径上的三种读取：原版 `org.spongepowered:mixin:0.8.7` 的 `ReferenceMapper.read(String)`，以及当前项目 `ReferenceMapperCreator.read(String, IMixinConfigSource, boolean)` 的全局回退关闭 / 开启模式。基准直接编译生产源码，不重写选择策略，不启动游戏或 Gradle。传入布尔值使两种配置可独立测量；不覆盖早期配置装配、类转换注入或游戏启动耗时。

## 复现

需要 Python 3、JDK 17+ 和已包含脚本中锁定版本的 Gradle 模块缓存。在仓库根目录运行，例如：

```powershell
python tests/faster-mixin/run.py --jdk $env:JAVA_HOME `
  --cache "$env:GRADLE_USER_HOME/caches/modules-2/files-2.1" `
  --output tests/faster-mixin/results/reproduction
```

输出目录必须是新目录。`--jars`、`--forks`、`--warmups`、`--samples` 可改；不同设置不应直接横比。

## 测的是什么

- 同一轮运行只生成一次 128 个有序、压缩的夹具 JAR。来源是第 65 个；另包资源在最后一个。三类各 64 个固定资源名。存在的 JSON 只有一条映射，特意减少大文件解析掩盖查找的影响。
- 测试用 Mixin 服务把全局请求委托给无父加载器的 `URLClassLoader`。定向提供者在相同来源 JAR 的 ZIP 文件系统中调用 `Files.newInputStream(root.resolve(name))`。三组的类路径、资源名、JSON 内容均相同；两种入口都做实际读取和原版 JSON 解析。计数是提供者 / 服务的入口调用，不是底层检查的 JAR 个数。
- 每种模式 5 个新 JVM，模式顺序轮转，每个 JVM 先预热 12 轮，再测量 12 轮。每轮按轮转顺序各计时 64 次同包、另包、缺失查询。建夹具、安装服务、结果断言不计时；不清理操作系统或类加载器缓存，测量的是热路径。
- 每批读取均验证：命中必须是非默认 mapper，资源名和实际 remap 值正确；未命中必须是 `DEFAULT_MAPPER` 单例。定向和全局调用次数也必须与预期完全相符。另在计时外验证未知来源、定向提供者未找到资源（provider 返回 `null`），以及非缺失 `IOException`。未知来源和非缺失异常两态均走全局；返回 `null` 只在开启时回退。计时中的 ZIP 缺失抛 `NoSuchFileException`，不能用它的耗时估算 Fabric 的 `findPath` 返回空值。

## 已测结果

见 [汇总 CSV](results/jbr25/summary.csv)、[原始批次 CSV](results/jbr25/raw.csv) 和 [环境、fixture 与源码哈希](results/jbr25/environment.json)。汇总先取各 JVM 内测量批次的 ns/read 中位数，再取 5 个 JVM 中位数，同时列出它们的最小和最大值。结果只代表该查找模型，不代表整包启动速度。

| 场景 | 原版：定向/全局 | 关闭：定向/全局 | 开启：定向/全局 |
|---|---:|---:|---:|
| 同包命中 | 0/1，解析 | 1/0，解析 | 1/0，解析 |
| 仅另包存在 | 0/1，解析 | 1/0，默认 mapper | 1/1，解析 |
| 全局缺失 | 0/1，默认 mapper | 1/0，默认 mapper | 1/1，默认 mapper |

关闭回退在另包场景改变语义，不能把跳过解析的时间差称为等价加速。开启模式在定向未命中时保留跨包兼容性，代价是多一次查找。

本次在 Windows 10 19045、Intel Core i5-13490F、JBR 25.0.2 上运行。每次读取耗时如下（μs，中位数）：

| 场景 | 原版 | 关闭 | 开启 |
|---|---:|---:|---:|
| 同包命中 | 50.96 | 42.89 | 51.22 |
| 仅另包存在 | 56.10 | 2.05 | 79.60 |
| 全局缺失 | 4.34 | 2.14 | 8.29 |

全局缺失时，关闭模式和原版都返回默认 mapper，关闭模式的中位耗时约减半。开启模式先尝试来源 JAR，再走原版查找，这组中位耗时高于原版。同包命中时，关闭和开启没有分支差异；各 JVM 的中位耗时范围重叠，不据此宣称某个开关值更快。
