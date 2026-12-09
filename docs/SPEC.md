# Lazyyyyy 行为规格

根构建为 Fabric 配置 Minecraft 1.20.1、1.21.1、26.1.2，为 Forge 配置 1.20.1，为 NeoForge 配置 1.21.1、26.1.2。最终 JAR 组合三个加载器容器。版本号表示构建目标，各项优化的注册范围见对应规格。[根构建](../build.gradle.kts)

| 查阅主题 | 适用范围 |
| --- | --- |
| [渲染器创建与首次访问](specs/renderer-loading.md) | 1.20.1、1.21.1 的客户端版本清单，以及当前兼容策略对普通实体、方块实体和玩家的限制。 |
| [启动配置、模块解析与 Mixin](specs/startup.md) | 早期入口、来源定向读取、实验性字节码缓存以及各加载器的服务装配。 |
| [独立工程与第三方模组适配](specs/legacy-integrations.md) | xplat、lexforge 的注册项和保留实现，按所属工程核对。 |
