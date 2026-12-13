# Fabric 1.21.1 全表异步构造：1 与 16 个消费者

Windows，JBR 25。沿用 [单消费者基线](renderer-async-pressure-2026-12-13.md)，每档每版各一次独立客户端。旧版 Dispatchers.IO 单消费者，新版 Dispatchers.Default 按可用处理器数启动 16 个消费者；队列容量均为 32。每档均观察到 16 个不同后台线程。

| 逐项明细 | 单消费者 ms | 并行 ms | 加速比 | 耗时下降 | 单项 P95 ms（旧 → 新） | 失败（旧 → 新） |
|---|---:|---:|---:|---:|---:|---:|
| [原版](renderer-async-parallel-2026-12-13-base.csv) | 186.9770 | 89.5717 | 2.09× | 52.1% | 0.7252 → 0.8218 | 0 → 0 |
| [EMF＋ETF](renderer-async-parallel-2026-12-13-mods.csv) | 214.0999 | 79.6040 | 2.69× | 62.8% | 2.5809 → 2.6303 | 0 → 0 |
| [EMF＋ETF＋Fresh Animations](renderer-async-parallel-2026-12-13-fresh.csv) | 993.2923 | 399.2748 | 2.49× | 59.8% | 25.6053 → 75.3126 | 0 → 0 |

三档的实体集合与各自基线一致，各 129 个不同键，全部成功，客户端均正常退出。模组档有与基线相同的可选类缺失警告。Fresh 并行档出现 Mojang 公钥与用户资料请求超时，未记录 Provider 失败。

全表耗时从标题界面首次请求开始，到收齐结果并写完 CSV，包含逐帧检查与文件写入。单项 P95 是 Provider 调用耗时的第 123 小值，不含排队。Fresh 全表缩短约 594 ms，单项 P95 却接近原来的 3 倍。未测游戏启动、世界绘制或首帧，也未校验模型绑定；不能据此断言并行线程安全或每个实体更快可见。

复现：使用[审计文档](../../docs/proposals/emf-async-audit.md)中的三条 -PasyncAll 命令，本轮 benchName 分别为 lazy-base-parallel358、lazy-mods-parallel358、lazy-fresh-parallel358。
