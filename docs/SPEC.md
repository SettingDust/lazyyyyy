# Lazyyyyy 行为规格

根构建为 Fabric 配置 Minecraft 1.20.1、1.21.1、26.1.2，为 Forge 配置 1.20.1，为 NeoForge 配置 1.21.1、26.1.2。最终 JAR 组合三个加载器容器。版本号表示构建目标，各项优化的注册范围见对应规格。[根构建](../build.gradle.kts)

| 查阅主题 | 适用范围 |
| --- | --- |
| [资源包索引与磁盘快照](specs/pack-resources-cache.md) | 启动时的并行索引、查询的等待范围、快照复用与包关闭。 |

根构建只显式注册 NeoForge 共享清单，其 `mixins` 和 `client` 均为空。核对本地 `0.14.19-53-g4e0ccc9.dirty` 制品，三个 Fabric 版本成员的 `fabric.mod.json` 均无 `mixins` 字段，Forge 游戏成员的 `MixinConfigs` 为空，NeoForge 合并成员的 `[[mixins]]` 仅引用该空清单。游戏注入规格以相应版本清单被加载为前提。[构建注册](../build.gradle.kts) · [NeoForge 清单](../src/neoforge/minecraft/common/main/resources/lazyyyyy.neoforge.mixins.json)
| [渲染器创建与首次访问](specs/renderer-loading.md) | 1.20.1、1.21.1 的客户端版本清单，以及当前兼容策略对普通实体、方块实体和玩家的限制。 |
| [启动配置、模块解析与 Mixin](specs/startup.md) | 早期入口、来源定向读取、实验性字节码缓存以及各加载器的服务装配。 |
| [独立工程与第三方模组适配](specs/legacy-integrations.md) | xplat、lexforge 的注册项和保留实现，按所属工程核对。 |
