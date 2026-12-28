# Faster Mixin

## 配置和资源读取

模组注册 Mixin 配置时已经知道配置来自哪个容器。传递这个来源后，读取器可以直接打开该容器里的配置和引用映射（refmap）。如果映射与配置放在一起，读取器只需访问一个容器；如果模组没有提供映射，默认也不必逐个查找其他容器。

`config/lazyyyyy/early.properties` 中的 `faster_mixin` 默认开启。关闭时，共享入口直接返回，不注册 Faster Mixin 转换。

Forge 1.20.1 替换 Mixin 时，[构造器兼容转换](../../src/forge/service/main/java/settingdust/lazyyyyy/forge/service/transformer/ConstructorCallbackTransformer.java) 允许可取消的 `@Inject` 命中构造器的 `RETURN` 指令（包括 `TAIL`），记录 ERROR 后继续原有的注入点检查。其他指令仍会触发原异常。Fabric 和 NeoForge 不注册此转换。

Forge 1.20.1 使用替换后的 Mixin 时，[兼容等级转换](../../src/forge/service/main/java/settingdust/lazyyyyy/forge/service/transformer/FabricUtilTransformer.java) 将未设置 `fabric-compat` 的配置按 Fabric Mixin 0.14.0 处理。显式等级和严格目标检查仍然生效。默认情况下，缺少目标类只会产生警告，即使配置声明了 `required: true`。该等级也会使用旧版初始化和注入顺序。

Fabric 转换清单还将配置名和提供它的模组容器一起传给 Mixin。这避免对配置资源做无来源的全局查找，不会跳过 Mixin 对目标类的字节码分析。[容器来源](../../src/fabric/common/main/java/settingdust/lazyyyyy/fabric/transformer/faster_mixin/FabricMixinBootstrapTransformer.java) · [共享清单](../../src/faster-mixin/main/resources/lazyyyyy.faster_mixin.classtransform.json)

普通 Mixin 配置仍沿用原查找规则：向来源读取；来源不支持定向读取或抛出 `IOException` 时交给 Mixin 服务；来源直接返回空值时，不做第二次查找。

[资源查找转换](../../src/faster-mixin/main/java/settingdust/lazyyyyy/bootstrap/faster_mixin/transformer/resource_provider/MixinConfigGate.java) 检查实际加载的 `MixinConfig`。Forge 旧版副本只有双参数 `create` 且没有 `source` 字段，保持原有资源查找行为。新版的 `source` 字段与三参数 `create` 必须同时存在，结构不匹配时报告转换失败。

同包命中时直接使用该 refmap。来源返回空值或报告文件不存在时，默认使用 Mixin 的默认映射，不再搜索其他模组。少数配置引用另一个 JAR 中的 refmap，可在 `config/lazyyyyy/early.properties` 填入声明方的配置名（不是 refmap 名或 mod ID）：

```properties
faster_mixin.refmap_global_search_allowlist=example.mixins.json,compat/client.mixins.json
```

白名单仅在 `faster_mixin.refmap_global_search` 为 `false`（默认）时生效，默认空，按完整配置名精确匹配。`faster_mixin.refmap_global_search=true` 则允许所有配置在同包缺失时全局查找，无需逐项列入。没有可定向读取的来源，或定向读取遇到其他 I/O 错误时，仍回退到 Mixin 服务。已找到但不能解析的映射不会触发跨包重试。

[共享入口](../../src/faster-mixin/main/java/settingdust/lazyyyyy/bootstrap/faster_mixin/FasterMixinEntrypoint.java) · [资源读取](../../src/faster-mixin/main/java/settingdust/lazyyyyy/bootstrap/faster_mixin/resource_provider/IResourceProvider.java) · [引用映射](../../src/faster-mixin/main/java/settingdust/lazyyyyy/bootstrap/faster_mixin/resource_provider/ReferenceMapperCreator.java)

## 字节码读取兼容

Fabric 和 NeoForge 由 Mixin 直接调用 `getClassNode`，保留原始 `readerFlags`。Lazyyyyy 不反射检查这些平台的 provider，避免解析第三方包装类中依赖其他 Mixin 版本的无关方法签名。

Forge 1.20.1 的 ModLauncher 在替换 BOOT 模块前已加载启动插件。只有 [Forge 转换配置](../../src/forge/service/main/resources/lazyyyyy.forge.classtransform.json) 重定向 `MixinInfo.loadMixinClass` 和 `ClassInfo.forName`。[读取适配器](../../src/faster-mixin/main/java/settingdust/lazyyyyy/bootstrap/faster_mixin/util/ClassNodeReader.java) 在初始化时检查运行时 `IClassBytecodeProvider` 是否声明三参数 `getClassNode`。旧接口下，即使 AsyncParticles 等包装类提供三参数方法，JVM 也无法解析对应的接口调用，因此直接在原 provider 上调用双参数方法，保留包装类生成的字节码。新接口下再按实现类缓存检查结果，仅在存在具体三参数实现时透传 `readerFlags`，否则同样使用双参数方法。

此前的三组 refmap 基准只测资源查找、解析和关闭，不测字节码转换或整包启动。

## 字节码生成与缓存

生产入口不注册字节码缓存转换，`Args.of` 由 Mixin 原生生成；不缓存生成方法、整个生成类或目标类的 `applyMixins` 结果。`faster_mixin.cache` 已从配置定义和入口读取中移除，旧配置文件即使保留此键，也不会启用缓存。

`Args.of` 缓存实验因六组配对结果均慢于关闭缓存而撤回。这些结果仅代表当时的独立生成负载，不代表整包启动。缓存辅助代码、缓存专用访问器、Mixin 内部索引与跨加载器容器哈希转换均已删除；容器资源读取功能保留。

加载器的入口和装配条件见[启动规范](startup.md)。
