# Fabric 1.21.1 全 Renderer Provider 异步构造压测

日期：2026-12-13。Windows/JBR 25，使用 `benchmarks/entity-models/client.gradle` 启动真实 Fabric 客户端，每个配置独立启动一次，开启 `-PasyncAll`；全表探针读取实际 EntityRenderer 表并逐个请求异步执行原 Provider 的 `create(context)`。记录单次 Provider 耗时、线程、成功/失败状态及异常。所有配置各 129 个条目。

| 配置 | 成功/总数 | 失败 | 队列到完成总时长 | 单项均值 | P95 | 最大单项 | Worker |
|---|---:|---:|---:|---:|---:|---:|---|
| 原版 | 129/129 | 0 | 186.977 ms | 0.200 ms | 0.725 ms | 2.243 ms（warden） | `DefaultDispatcher-worker-1` |
| EMF＋ETF | 129/129 | 0 | 214.100 ms | 0.624 ms | 2.581 ms | 5.521 ms（boat） | `DefaultDispatcher-worker-1` |
| EMF＋ETF＋Fresh Animations | 129/129 | 0 | 993.292 ms | 7.289 ms | 25.605 ms | 40.667 ms（wolf） | `DefaultDispatcher-worker-1` |

三档均无 Provider 异常、失败记录、线程异常或客户端退出错误。EMF/ETF 与 Fresh Animations 配置中，优化不再自动回退为同步；此次实测它们可在 worker 上完成全表 Provider 构造。

完整逐实体记录：
- [原版 CSV](renderer-async-stress-base-2026-12-13.csv)
- [EMF＋ETF CSV](renderer-async-stress-mods-2026-12-13.csv)
- [EMF＋ETF＋Fresh Animations CSV](renderer-async-stress-fresh-2026-12-13.csv)

测量口径：总时长是从发起整表任务到收齐结果的 wall-clock 时间，不是单纯构造时间总和。CSV 的 `construction_ns` 是每个 Provider 的调用耗时；P95 使用成功样本 nearest-rank。

边界：本压测启动真实游戏客户端并执行全部 129 个 Provider，但不进入存档、不渲染世界/实体，也没有刻意制造资源重载、并发主线程查询或快速退出。因此结果确认了全表异步构造及当前三种 Provider 组合未抛错，不证明完整世界渲染、重载竞争或全套模组兼容。Fresh Animations 单项耗时显著上升，应特别关注后续游戏内表现。
