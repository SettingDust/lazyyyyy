# 独立工程的模组适配

根构建发布 Fabric、Forge、NeoForge 容器。下表的 `xplat` 有自己的 Fabric 元数据和 Mixin 清单，`lexforge-mod` 在独立构建中引用 `:xplat` 并声明 Forge 清单。表中“列入清单”指这些独立工程声明的注入点；启用还受插件判断、模组版本和可选依赖影响。[根构建](../../build.gradle.kts) · [xplat 元数据](../../xplat/src/main/resources/fabric.mod.json) · [xplat 清单](../../xplat/src/main/resources/lazyyyyy.mixins.json) · [LexForge 构建](../../lexforge/lexforge-mod/build.gradle.kts) · [LexForge 清单](../../lexforge/lexforge-mod/src/main/resources/lazyyyyy.forge.mixins.json)

## xplat 清单

| 触发点 | 行为及实现 |
| --- | --- |
| Entity Model Features | 旧版 EMF 共享集合保护同步访问层尝试计数，并使用写时复制列表记录加载异常。[实现](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/lazy_entity_renderers/entity_model_features/EMFManagerMixin.java) |
| YACL 动图与 Structurify | GIF、WebP 的纹理或文件输入延后准备，绘制入口处理准备结果；Structurify 的按钮适配延迟图像。[动图实现](../../xplat/src/main/kotlin/settingdust/lazyyyyy/yacl/YaclLazyAnimatedImage.kt) · [按钮](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/yacl/lazy_animated_image/structurify/ImageButtonWidgetMixin.java) |
| Entity Sound Features 与 Entity Texture Features | 初始化时异步建立声音变体供应器并暂回空值；声音修改回调在使用前等待任务。ETF 的共享映射有对应同步适配。[声音回调](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/entity_sound_features/async_sound_events/WeighedSoundEventsMixin.java) · [ETF 映射](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/entity_sound_features/async_sound_events/entity_texture_features/ETFManagerMixin.java) |
| MoreMcmeta 图集 | 用集合支持的队列接收精灵标识，重复加入同一标识不会堆积多个待处理项。[图集构造](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/moremcmeta/avoid_duplicate_sprites/TextureAtlasMixin.java) |
| Simply Swords、Every Compat | Simply Swords 的 `safeValueFetch` 通过缓存读取配置。Every Compat 查询类型配置时遇到空映射值直接返回启用。[配置读取](../../xplat/src/main/kotlin/settingdust/lazyyyyy/simply_swords/FasterConfig.kt) · [类型查询](../../xplat/src/main/java/settingdust/lazyyyyy/mixin/every_compat/faster_config/ModEntriesConfigsMixin.java) |

## LexForge 清单

| 触发点 | 行为及实现 |
| --- | --- |
| 资源查找 | Kiwi 从模组本身寻找注解清单，Ice and Fire 直接从自身模组读取 Tabula 模型，NuclearCraft 和 Prism 从各自文件读取平均色纹理或颜色表。[Kiwi](../../lexforge/lexforge-mod/src/main/kotlin/settingdust/lazyyyyy/forge/FasterKiwiAnnotatedTypeLoader.kt) · [模型](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/ice_and_fire/faster_model_loader/TabulaModelHandlerHelperMixin.java) · [纹理](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/nuclear_craft/faster_texture_util/TextureUtilMixin.java) · [颜色表](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/prismlib/faster_colors_loader/WebColorsMixin.java) |
| 模型事件与初始化 | Puzzles Lib 更改模型加载事件注册；Refined Storage、Cable Tiers 调整模型烘焙回调，WeaponMaster 用专用计数计算武器组合。[事件](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/puzzlelib/lazy_model_baking_events/ForgeClientEventInvokersMixin.java) · [模型替换](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/lazy_model_bake/refined_storage/ClientSetupMixin.java) · [组合计数](../../lexforge/lexforge-mod/src/main/java/settingdust/lazyyyyy/mixin/forge/weaponmaster/faster_initilize/PartsMixin.java) |
