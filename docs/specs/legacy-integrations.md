# 独立工程的模组适配

根构建发布 Fabric、Forge、NeoForge 容器。下表的 `xplat` 有自己的 Fabric 元数据和 Mixin 清单，`lexforge-mod` 在独立构建中引用 `:xplat` 并声明 Forge 清单。表中“列入清单”指这些独立工程声明的注入点；启用还受插件判断、模组版本和可选依赖影响。[根构建](../../build.gradle.kts) · [xplat 元数据](../../xplat/src/main/resources/fabric.mod.json) · [xplat 清单](../../xplat/src/main/resources/lazyyyyy.mixins.json) · [LexForge 构建](../../lexforge/lexforge-mod/build.gradle.kts) · [LexForge 清单](../../lexforge/lexforge-mod/src/main/resources/lazyyyyy.forge.mixins.json)

## xplat 清单

| 触发点 | 行为及实现 |
| --- | --- |
| 客户端模型与渲染 | 实体模型集的层烘焙交给异步实现。实体、玩家和方块实体渲染表使用旧工程自己的延迟创建逻辑。Botania、Spectrum、Entity Model Features 分别适配护甲模型、头骨渲染器和共享模型状态。[模型烘焙](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/async_model_baking/EntityModelSetMixin.java) · [旧渲染器](../../xplat/src/main/kotlin/settingdust/lazyyyyy/minecraft/lazy_entity_renderers/LazyEntityRenderers.kt) |
| YACL 动图与 Structurify | GIF、WebP 的纹理或文件输入延后准备，绘制入口处理准备结果；Structurify 的按钮适配延迟图像。[动图实现](../../xplat/src/main/kotlin/settingdust/lazyyyyy/yacl/YaclLazyAnimatedImage.kt) · [按钮](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/yacl/lazy_animated_image/structurify/ImageButtonWidgetMixin.java) |
| Entity Sound Features 与 Entity Texture Features | 初始化时异步建立声音变体供应器并暂回空值；声音修改回调在使用前等待任务。ETF 的共享映射有对应同步适配。[声音回调](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/entity_sound_features/async_sound_events/WeighedSoundEventsMixin.java) · [ETF 映射](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/entity_sound_features/async_sound_events/entity_texture_features/ETFManagerMixin.java) |
| MoreMcmeta 图集 | 用集合支持的队列接收精灵标识，重复加入同一标识不会堆积多个待处理项。[图集构造](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/moremcmeta/avoid_duplicate_sprites/TextureAtlasMixin.java) |
| Simply Swords、Every Compat | Simply Swords 的 `safeValueFetch` 通过缓存读取配置。Every Compat 查询类型配置时遇到空映射值直接返回启用。[配置读取](../../xplat/src/main/kotlin/settingdust/lazyyyyy/simply_swords/FasterConfig.kt) · [类型查询](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/every_compat/faster_config/ModEntriesConfigsMixin.java) |
| TooManyPlayers 初始化 | 白名单刷新移出初始化线程，本次调用立即得到 `false`。[白名单调用](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/toomanyplayers/async_networking/TooManyPlayersMixin.java) |
| 资源包 | 文件、目录、原版包分别接入该工程自己的缓存；兼容取消器另经 MixinSquared SPI 注册。[缓存管理](../../xplat/src/main/kotlin/settingdust/lazyyyyy/minecraft/pack_resources_cache/PackResourcesCacheManager.kt) · [取消器](../../xplat/src/main/kotlin/settingdust/lazyyyyy/LazyyyyyMixinCanceller.kt) |

## LexForge 清单

| 触发点 | 行为及实现 |
| --- | --- |
| 资源查找 | Kiwi 从模组本身寻找注解清单，Ice and Fire 直接从自身模组读取 Tabula 模型，NuclearCraft 和 Prism 从各自文件读取平均色纹理或颜色表。[Kiwi](../../lexforge/lexforge-mod/src/main/kotlin/settingdust/lazyyyyy/forge/FasterKiwiAnnotatedTypeLoader.kt) · [模型](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/ice_and_fire/faster_model_loader/TabulaModelHandlerHelperMixin.java) · [纹理](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/nuclear_craft/faster_texture_util/TextureUtilMixin.java) · [颜色表](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/prismlib/faster_colors_loader/WebColorsMixin.java) |
| 模型事件与初始化 | Puzzles Lib 更改模型加载事件注册；Refined Storage、Cable Tiers 调整模型烘焙回调，WeaponMaster 用专用计数计算武器组合。[事件](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/puzzlelib/lazy_model_baking_events/ForgeClientEventInvokersMixin.java) · [模型替换](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/lazy_model_bake/refined_storage/ClientSetupMixin.java) · [组合计数](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/weaponmaster/faster_initilize/PartsMixin.java) |
| 渲染兼容 | 清单包含 Big Brain、Bovines and Buttercups、Cloud Storage、Curios、Habitat、Joy of Painting、Quark、Supplementaries、Taniwha、What Are You Voting For 2023 的适配，处理相应模组访问或修改延迟渲染器的时机。[注册项](../../lexforge/lexforge-mod/src/main/resources/lazyyyyy.forge.mixins.json) |
| 包列举与登录 | 委托包按命名空间筛选子包；Forge 路径、Dynamic Trees、Sinytra Connector 包接入缓存。JITL 登录检查遇到异常时提供回退值。[委托包](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/avoid_redundant_list_resources/DelegatingPackResourcesMixin.java) · [登录检查](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/jitl/fix_login_crash/ClientLoginCheckerMixin.java) |

## 仅存源码的适配

xplat 清单未列入 Almost Unified 的并发配方转换及 Axiom 的异步授权。LexForge 清单未列入 Blood Magic、TenshiLib 的渲染适配和 `ResourcePackLoaderMixin`。核对这些实现时，应以各自工程的清单判定其是否有注册入口。[配方转换](../../xplat/src/invalid/java/settingdust/lazyyyyy/mixin/almost_unified/concurrent_recipe_transformer/RecipeTransformerMixin.java) · [异步授权](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/axiom/async_check_commercial/AuthorizationMixin.java) · [Blood Magic](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/lazy_entity_renderers/blood_magic/ClientEventsMixin.java) · [TenshiLib](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/lazy_entity_renderers/tenshilib/ClientPatreonImplMixin.java) · [资源加载器](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/pack_resources_cache/ResourcePackLoaderMixin.java)
