# Lazyyyyy 领域模型

整合包中有许多文件都被称作“资源”。定位一张纹理时，维护者需要区分游戏请求的名字、资源包内的位置，以及磁盘上可复用的索引。下面用同一张纹理说明这些术语。

## 资源包与索引

| 术语 | 含义与示例 |
| --- | --- |
| 资源标识符 | 游戏使用的命名空间和相对路径，例如 `example:textures/block/stone.png`。 |
| 资源类型 | 游戏查找资源的类别。客户端资源使用 `assets` 目录，因此同一个标识符要连同资源类型交给查询接口。 |
| 资源包 | 一组可以按名字读取的资源。包向索引提供一个或多个根路径，索引记录从哪里能打开文件。 |
| 包索引 | 随当前包实例使用的查询数据，包括文件位置、目录条目和命名空间。索引项可以处于等待完成的状态。 |
| 快照 | 写到磁盘的索引数据。单根路径的可哈希资源包可以在后续加载时用匹配的快照恢复查询数据。 |

客户端请求石头纹理时，索引中的路径指向 `assets/example/textures/block/stone.png`。查询接口返回稍后打开文件的方法，所以索引保存的是查找纹理所需的信息。快照能否复用，需要分别核对写入、恢复和资源包身份。[资源包规格](specs/pack-resources-cache.md)

## 配置与平台

平台适配器向配置层提供已加载模组的信息。例如，配置层会查询 Curios 是否存在，以评估玩家渲染的默认兼容条件。配置层把用户设置、功能默认值和禁用条件换算成布尔值，渲染代码再结合总开关读取对应的子选项。[功能定义](../src/minecraft/main/kotlin/settingdust/lazyyyyy/minecraft/LazyyyyyMixinConfig.kt)、[配置求值](../src/common/common/main/java/settingdust/lazyyyyy/util/config/FeatureEvaluator.java)、[渲染配置](../src/minecraft/main/kotlin/settingdust/lazyyyyy/minecraft/lazy_entity_renderers/LazyRendererFeatureConfig.kt)

## 渲染器的生命周期

渲染器负责把某种实体画到屏幕上。普通实体的映射允许先放入一个可延迟解析的对象。游戏按实体类型读取该对象时，映射会取得实际渲染器并保存结果。因此，登记一种实体类型时可以先为它保留位置，首次读取才会触发解析。[实体渲染器映射](../src/minecraft/main/java/settingdust/lazyyyyy/minecraft/lazy_entity_renderers/LazyEntityRendererMap.java)

## 启动阶段的资源来源

Mixin 是模组修改游戏类的一种机制。加载器读取 Mixin 配置时会提供配置来源，读取器据此查找配置文件和引用映射。这个来源对应启动阶段的配置查找。前文纹理例子中的命名空间属于 Minecraft 资源包查询接口，两种调用使用各自的输入。[Mixin 配置读取](../src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin/transformer/resource_provider/MixinConfigTransformer.java)

资源查询的等待时机和配置默认值见[行为规格](SPEC.md)。
