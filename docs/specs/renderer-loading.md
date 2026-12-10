# 客户端渲染器的创建与首次访问

Minecraft 1.20.1 和 1.21.1 的版本清单各列出实体和方块实体两组工厂与分派器。26.1 的 `client` 为空，该版本虽提供配置服务，版本清单没有安装这些工厂包装。[1.20.1 清单](../../src/minecraft/20.1/main/resources/lazyyyyy.minecraft.20.1.mixins.json) · [1.21.1 清单](../../src/minecraft/21.1/main/resources/lazyyyyy.minecraft.1.21.1.mixins.json) · [26.1 清单](../../src/minecraft/26.1/main/resources/lazyyyyy.minecraft.26.1.mixins.json)

| 调用条件 | 工厂与查询行为 |
| --- | --- |
| 普通实体或方块实体建立渲染器表 | 当前两个按类型判断的函数均在取得注册表键的位置直接返回 `false`。即使开启子选项，工厂也立即调用原提供器。后面的排除名单与命名空间判断未执行。 |
| 玩家渲染器 | 总开关、玩家子选项均开启，严格兼容关闭，且未检测到 Botania、Curios、Entity Model Features（`entity_model_features` 或 `emf`）、Iris、Oculus、TenshiLib 时，工厂才返回按需代理。其余情况直接调用原工厂。 |

Fabric 客户端入口调用 `bootstrap`，读取排除配置并记录策略。版本 Mixin 清单的加载另见[根构建配置](../../build.gradle.kts)。[客户端入口](../../src/fabric/common/main/kotlin/settingdust/lazyyyyy/fabric/LazyyyyyFabric.kt) · [初始化](../../src/minecraft/main/kotlin/settingdust/lazyyyyy/minecraft/lazy_entity_renderers/LazyEntityRenderers.kt)
| 重载后按键读取按需项 | 分派器包装新表。读取遇到代理会同步调用 `resolveNow()`，成功后把真实渲染器写回该键，重复查询复用它。首次求值抛错会传给调用方，未成功赋值的代理仍可重试。 |

`config/lazyyyyy.mixins.properties` 中，总开关、普通实体、方块实体、严格兼容默认开启，玩家默认关闭。显式开启玩家选项仍须通过运行时的严格兼容和冲突模组检查。[配置定义](../../src/minecraft/main/kotlin/settingdust/lazyyyyy/minecraft/LazyyyyyMixinConfig.kt) · [兼容策略](../../src/minecraft/main/kotlin/settingdust/lazyyyyy/minecraft/lazy_entity_renderers/RendererCompatPolicy.kt) · [工厂](../../src/minecraft/20.1/main/java/settingdust/lazyyyyy/mixin/minecraft/v20/lazy_entity_renderers/EntityRenderersMixin.java) · [代理求值](../../src/minecraft/20.1/main/kotlin/settingdust/lazyyyyy/minecraft/v20_1/lazy_entity_renderers/OnDemandRenderers.kt) · [玩家映射](../../src/minecraft/main/java/settingdust/lazyyyyy/minecraft/lazy_entity_renderers/LazyPlayerRendererMap.java)
