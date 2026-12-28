# 离线回归

使用 JDK 25。在 Windows 上将 `./gradlew` 换成 `.\gradlew.bat`。

- `./gradlew regressionTest` 在同一个测试 JVM 中检查资源、版本、配置、渲染器、KubeJS 高亮帧状态和 Stellar View 视锥剔除。单组可用 `./gradlew regressionTest --tests RegressionTest.async`。报告位于 `build/reports/tests/regressionTest/index.html`。
- `./gradlew -PcheckPython=python3 build :buildSrc:test` 额外运行启动辅助类测试，并检查本次 `finalJar` 的渲染器注册、平台隔离和 Stellar View 注解（下文的 `--offline` 检查）。Python 需要 3.11 或更新版本，可将 `python3` 换成本机命令。GitHub Actions 默认使用 `python3`。
- `python tests/verify_bootstrap.py` 单独运行 SPI 和 Mixin 资源回退测试。两项测试共用一次编译和最小接口桩，分别在独立 JVM 中运行。真实 Mixin 版本的字节码验证见 [Faster Mixin](faster-mixin/README.md)。

依赖断言的 Python 检查会拒绝 `-O` 或启用优化的 `PYTHONOPTIMIZE`。上述检查均不启动 Minecraft 客户端。

## Stellar View

使用 JDK 21+ 和 Python 3 运行 `python tests/stellar-view/verify.py --artifact <发行版.jar>`。默认下载 Stellar View 0.5.3 的四个官方 JAR 到临时目录，核对 `renderOnSphere` 签名、绘制调用和调用处有效的矩阵、顶点槽位及类型，忽略局部变量名。

- 追加 `--jars <Fabric-1.20.1.jar> <Forge-1.20.1.jar> <Fabric-1.21.1.jar> <NeoForge-1.21.1.jar>` 按此顺序使用本地官方包。
- 追加 `--offline` 只检查发行包或开发包中的 `@Mixin`、`@Inject.method`、`@At`、`@Local`、`@RequiresMod` 和 JSON 指定插件的 `@RequiresMinecraft`。Mixin 自带的版本注解也须匹配。

裁剪数学测试可用 `./gradlew regressionTest --tests '*SkyClipTest'` 单独运行。

## Forge Warium

用 `python tests/warium/verify.py <Warium.jar>` 检查原版 Warium 的实体遍历、曳光标签及炮弹和子弹入水分支。需要 JDK 17+ 的 `javap`。

要确认实际注入，可在 Forge 1.20.1 测试实例中安装 Warium 和本次构建，添加 JVM 参数 `-Dmixin.debug.export=true -Dmixin.debug.export.filter=net.mcreator.crustychunks.procedures.ProjectilesTracersProcedure`。启动后，给上面的命令追加 `--export <游戏目录>/.mixin.out/class/net/mcreator/crustychunks/procedures/ProjectilesTracersProcedure.class`。检查会确认过滤调用位于获取实体和创建迭代器之间。
