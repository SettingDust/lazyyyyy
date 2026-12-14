# Lazyyyyy 领域模型

游戏通过资源标识符定位包中的文件。

## 资源包与标识符

| 术语 | 含义与示例 |
| --- | --- |
| 资源标识符 | 游戏使用的命名空间和相对路径，例如 `example:textures/block/stone.png`。 |
| 资源类型 | 游戏查找资源的类别。客户端资源使用 `assets` 目录，因此同一个标识符要连同资源类型交给查询接口。 |
| 资源包 | 一组可以按名字读取的资源。例如，上述纹理在包中的位置是 `assets/example/textures/block/stone.png`。 |

## 配置与平台

平台适配器向配置层提供已加载模组的信息。例如，配置层会查询 Curios 是否存在，以评估玩家渲染的默认兼容条件。配置层把用户设置、功能默认值和禁用条件换算成布尔值，渲染代码再结合总开关读取对应的子选项。[功能定义](../src/minecraft/main/kotlin/settingdust/lazyyyyy/minecraft/LazyyyyyMixinConfig.kt)、[配置求值](../src/common/common/main/java/settingdust/lazyyyyy/bootstrap/util/config/FeatureEvaluator.java)、[渲染配置](../src/minecraft/main/kotlin/settingdust/lazyyyyy/minecraft/lazy_entity_renderers/LazyRendererFeatureConfig.kt)

## 渲染器的生命周期

渲染器负责把某种实体画到屏幕上。普通实体的映射允许先放入一个可延迟解析的对象。游戏按实体类型读取该对象时，映射会取得实际渲染器并保存结果。因此，登记一种实体类型时可以先为它保留位置，首次读取才会触发解析。[实体渲染器映射](../src/minecraft/main/kotlin/settingdust/lazyyyyy/minecraft/lazy_entity_renderers/LazyRendererMap.kt)

## 启动阶段的资源来源

Mixin 是模组修改游戏类的一种机制。加载器读取 Mixin 配置时会提供配置来源，读取器据此查找配置文件和引用映射。这个来源对应启动阶段的配置查找。前文纹理例子中的命名空间属于 Minecraft 资源包查询接口，两种调用使用各自的输入。[Mixin 配置读取](../src/faster-mixin/main/java/settingdust/lazyyyyy/bootstrap/faster_mixin/transformer/resource_provider/MixinConfigTransformer.java)

功能配置的默认值见[各功能规格](specs/)。
