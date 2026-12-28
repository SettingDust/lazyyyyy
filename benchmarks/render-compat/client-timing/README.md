# Recalculate the in-game method timings

From the repository root, run:

```sh
python benchmarks/render-compat/client-timing/paired.py benchmarks/render-compat/client-timing/frames.csv.gz
```

`frames.csv.gz` contains the measured frames from the KeepRolling NeoForge 1.21.1 client capture, with warm-up rows and unrelated columns removed. `O`, `W`, `K`, and `X` mean neither optimization, Warium only, KubeJS only, and both. The raw method columns are milliseconds. The script reports microseconds. `start 4` is the five-round primary result; `start 0` includes all six rounds. P95 is the nearest-rank percentile. For KubeJS, sum clear and depth within the same frame before computing either statistic.
