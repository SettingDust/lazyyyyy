# Faster Mixin 离线回归

## Forge 缺失目标与构造器注入（#66、#93）

从仓库根目录运行，使用 Python 3.9+ 和 JDK 25。`JAVA_HOME` 指向 JDK，依赖沿用 [双版本测试](verify_mixin_config.py) 的 Gradle 缓存查找方式。测试还需要缓存中的 Guava 31.1-jre 和 Gson 2.11.0。

```powershell
.\gradlew.bat build finalDevJar --offline --console=plain
python -B tests/faster-mixin/verify_forge_joint.py <发行包路径> <开发包路径>
```

[测试入口](verify_forge_joint.py) 接受一个或多个通用 JAR。脚本在临时目录编译夹具，从各包读取 Forge 转换清单和内嵌 Mixin，并分别生成两个转换后的类。每个用例都在独立 JVM 中开启 `-Xverify:all`。

| 生效的转换 | 仅构造器 | 同时缺少目标类 |
| --- | --- | --- |
| `stock` 内嵌 Mixin 原始行为 | 拒绝注入 | PREPARE 失败 |
| `low` 默认兼容等级 0.14.0 | 拒绝注入 | 跳过缺失目标后拒绝注入 |
| `ctor` 构造器返回处允许可取消注入 | 回调一次 | PREPARE 失败 |
| `both` 两项均启用 | 回调一次 | 回调一次 |

[构造器边界测试](joint/ConstructorBoundary.java) 还会检查两个 `RETURN`、最后一个 `TAIL`、三处非返回指令与错误日志次数。预期的拒绝必须匹配对应异常。

默认使用[缺失目标夹具](joint/Missing.java)。加上 `--horseman <Horseman-1.3.17-Forge-JAR路径>` 可改用其真实的 `creative_taming.AbstractHorseGeneticMixin`。两种模式都用精简的 required 配置和[离线服务](joint/OfflineService.java)，不运行 Horseman 插件、Forge 或游戏。#93 使用[可取消回调夹具](joint/Hooks.java)，不依赖 Epic Fight 或 Wither Reincarnated。
