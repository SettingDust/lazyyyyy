# Faster Mixin 离线回归

在仓库根目录使用 JDK 25 和 Python 3.9+。将 `$jar` 设为通用发行包或开发包的路径。测试使用 Gradle 本地缓存，不启动游戏。

```powershell
python -B tests/faster-mixin/verify_missing_target.py $jar
python -B tests/faster-mixin/verify_mixin_config.py $jar
python -B tests/faster-mixin/verify_reader_compatibility.py $jar
```

- [缺失目标](verify_missing_target.py) 使用 `required: true` 的最小配置。内嵌 Mixin 默认在 PREPARE 阶段抛出异常，应用 Forge 兼容补丁后应记录相应警告并继续。
- [字节码读取](verify_reader_compatibility.py) 分别用 Mixin 0.8.5 和 0.8.7 编译两个 provider，再在两个独立 JVM 中各自交替调用两种实现。只有新版接口搭配新版实现时才传入 `readerFlags`。测试还检查返回的节点、参数和异常，确保包装类不会被绕过或重复调用。
- [双版本验证](verify_mixin_config.py) 检查 0.8.5 的 `MixinConfig` 指令保持不变，0.8.7 的配置与 refmap 读取各重定向一次。

[平台打包检查](verify_reader.py) 可用 `python -B tests/faster-mixin/verify_reader.py $jar` 单独运行。
