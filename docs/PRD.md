# Lazyyyyy 产品需求

整合包启动时，游戏会发现模组、读取资源包并准备客户端渲染器。玩家进入世界时可能只会看到少数几种实体。Lazyyyyy 希望把尚未用到的渲染工作推迟到首次访问，并让游戏复用已经建立的资源目录。

## 玩家与整合包维护者

**重复打开同一整合包。** 玩家希望游戏能复用上次整理的资源目录。例如，资源包中有一张石头纹理，再次启动后，通过名字直接打开和按目录枚举都应找到同一张图。复用磁盘目录属于这条需求的验收条件。当前产物的注册状态及快照写入问题见[资源包规格](specs/pack-resources-cache.md)。

**首次遇到实体。** 客户端可以先登记普通实体的渲染器，等游戏首次查询该实体时再取得实际渲染器。随后查询同一类型时应能复用这个结果。整合包维护者可以保留玩家模型原有的加载时机，因为其他模组也可能参与玩家渲染。[实体渲染器映射](../src/minecraft/main/java/settingdust/lazyyyyy/minecraft/lazy_entity_renderers/LazyEntityRendererMap.java)、[功能定义](../src/minecraft/main/kotlin/settingdust/lazyyyyy/minecraft/LazyyyyyMixinConfig.kt)

**排查整合包中的兼容问题。** 维护者需要分别控制普通实体、方块实体和玩家的延迟渲染。例如，维护者可以只关闭普通实体的延迟渲染，再检查出现问题的生物。资源包索引也有独立的持久化开关，便于单独检查磁盘复用路径。[功能定义](../src/minecraft/main/kotlin/settingdust/lazyyyyy/minecraft/LazyyyyyMixinConfig.kt)

## 适用范围

根项目构建 Fabric 1.20.1、1.21.1、26.1.2，Forge 1.20.1，以及 NeoForge 1.21.1、26.1.2。启动阶段也有针对 Mixin 配置读取和 Java 模块解析的优化。第三方模组的专用功能可从项目功能清单查阅。[平台矩阵](../build.gradle.kts) · [项目功能清单](../README.md)

具体的默认值、等待条件和恢复条件见[行为规格](SPEC.md)。
