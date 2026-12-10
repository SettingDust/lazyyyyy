# Faster Mixin

## 配置和资源读取

模组注册 Mixin 配置时已经知道配置来自哪个容器。传递这个来源后，读取器可以直接打开该容器里的配置和引用映射（refmap）。如果映射与配置放在一起，读取器只需访问一个容器；如果模组没有提供映射，默认也不必逐个查找其他容器。

`config/lazyyyyy/early.properties` 中的 `faster_mixin` 默认开启。关闭时，共享入口会直接返回，即使设置了 `faster_mixin.cache=true` 也会跳过缓存转换。

Fabric 转换清单还将配置名和提供它的模组容器一起传给 Mixin。这避免对配置资源做无来源的全局查找，不会跳过 Mixin 对目标类的字节码分析。[容器来源](../../src/fabric/common/main/java/settingdust/lazyyyyy/fabric/transformer/faster_mixin/FabricMixinBootstrapTransformer.java) · [共享清单](../../src/faster-mixin/main/resources/lazyyyyy.faster_mixin.classtransform.json)

普通 Mixin 配置仍沿用原查找规则：向来源读取；来源不支持定向读取或抛出 `IOException` 时交给 Mixin 服务；来源直接返回空值时，不做第二次查找。

同包命中时直接使用该 refmap。来源返回空值或报告文件不存在时，默认使用 Mixin 的默认映射，不再搜索其他模组。少数配置引用另一个 JAR 中的 refmap，可在 `config/lazyyyyy/early.properties` 填入声明方的配置名（不是 refmap 名或 mod ID）：

```properties
faster_mixin.refmap_global_search_allowlist=example.mixins.json,compat/client.mixins.json
```

白名单仅在 `faster_mixin.refmap_global_search` 为 `false`（默认）时生效，默认空，按完整配置名精确匹配。`faster_mixin.refmap_global_search=true` 则允许所有配置在同包缺失时全局查找，无需逐项列入。没有可定向读取的来源，或定向读取遇到其他 I/O 错误时，仍回退到 Mixin 服务。已找到但不能解析的映射不会触发跨包重试。

[共享入口](../../src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin/FasterMixinEntrypoint.java) · [资源读取](../../src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin/resource_provider/IResourceProvider.java) · [引用映射](../../src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin/resource_provider/ReferenceMapperCreator.java)

## 字节码读取兼容

`MixinInfo.loadMixinClass` 和 `ClassInfo.forName` 在现代 provider 上保留 Mixin 指定的 `readerFlags`，包括不展开帧的 `0` 和 `EXPAND_FRAMES`。只有 provider 没有具体的三参数 `getClassNode` 实现时才调用旧的两参数接口；能力判断按 provider 实现类复用。这是接口兼容修正，不是另一种资源搜索或缓存。[读取适配器](../../src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin/util/ClassNodeReader.java) · [0.8.5/0.8.7 二进制回归测试](../../tests/faster-mixin/reader-flags/verify.ps1)

三组 [refmap 基准](../../tests/faster-mixin/README.md) 只测资源查找、解析和关闭，不测字节码转换或整包启动。

## 实验性字节码缓存

`faster_mixin.cache` 默认关闭。显式开启缓存后，入口额外登记目标类与生成类转换。缓存管理器用目标类字节以及可取得的 Mixin 来源哈希计算键，按键和类名读取 `.cache/lazyyyyy/mixin/targets`。命中时恢复类节点；未命中时执行原转换，转换成功才保存。来源缺少哈希接口时记录警告并继续计算。缓存清单还处理会话标识及 Args、内部类、LocalRef 生成器状态。单独存在的 `MixinExtrasBootstrapTransformer` 未列入该清单。[缓存管理器](../../src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin/cache/MixinCacheManager.java) · [转换清单](../../src/faster-mixin/main/resources/lazyyyyy.faster_mixin.cache.classtransform.json)

加载器的入口和装配条件见[启动规范](startup.md)。
