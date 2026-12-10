# Faster Mixin

## 配置和资源读取

`config/lazyyyyy/early.properties` 中的 `faster_mixin` 默认开启。关闭时，共享入口会直接返回，即使设置了 `faster_mixin.cache=true` 也会跳过缓存转换。

Fabric 转换清单还将配置名和提供它的模组容器一起传给 Mixin。共享清单适配 `MixinInfo` 和 `ClassInfo` 的字节码读取接口。[容器来源](../../src/fabric/common/main/java/settingdust/lazyyyyy/fabric/transformer/faster_mixin/FabricMixinBootstrapTransformer.java) · [共享清单](../../src/faster-mixin/main/resources/lazyyyyy.faster_mixin.classtransform.json)

Mixin 配置和 refmap 优先向配置来源读取资源。来源未实现资源接口或抛出 `IOException` 时，改用 Mixin 服务查找；来源直接返回空值时，读取器将其传回。refmap 未读到时使用默认映射。[共享入口](../../src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin/FasterMixinEntrypoint.java) · [资源读取](../../src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin/resource_provider/IResourceProvider.java) · [引用映射](../../src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin/resource_provider/ReferenceMapperCreator.java)

## 实验性字节码缓存

`faster_mixin.cache` 默认关闭。显式开启缓存后，入口额外登记目标类与生成类转换。缓存管理器用目标类字节以及可取得的 Mixin 来源哈希计算键，按键和类名读取 `.cache/lazyyyyy/mixin/targets`。命中时恢复类节点；未命中时执行原转换，转换成功才保存。来源缺少哈希接口时记录警告并继续计算。缓存清单还处理会话标识及 Args、内部类、LocalRef 生成器状态。单独存在的 `MixinExtrasBootstrapTransformer` 未列入该清单。[缓存管理器](../../src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin/cache/MixinCacheManager.java) · [转换清单](../../src/faster-mixin/main/resources/lazyyyyy.faster_mixin.cache.classtransform.json)

加载器的入口和装配条件见[启动规范](startup.md)。
