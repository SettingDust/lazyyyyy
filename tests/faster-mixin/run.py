"""Build and run the isolated refmap benchmark; no Gradle or game launcher."""
import argparse
import csv
import hashlib
import io
import json
import os
import platform
import statistics
import subprocess
import tempfile
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
SRC = HERE.parents[1] / "src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin"
p = argparse.ArgumentParser(description=__doc__)
p.add_argument("--jdk", type=Path, required=True)
p.add_argument("--cache", type=Path, required=True, help="Gradle modules-2/files-2.1 directory")
p.add_argument("--output", type=Path, required=True, help="New directory for results")
p.add_argument("--jars", type=int, default=128)
p.add_argument("--forks", type=int, default=5)
p.add_argument("--warmups", type=int, default=12)
p.add_argument("--samples", type=int, default=12)
a = p.parse_args()
if a.jars < 3 or min(a.forks, a.warmups, a.samples) < 1: p.error("need >=3 jars and positive counts")

def artifact(group, name, version):
    matches = list((a.cache / group / name / version).glob(f"*/{name}-{version}.jar"))
    if len(matches) != 1: raise ValueError(f"Expected one {group}:{name}:{version}, got {matches}")
    return matches[0]

def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()

def entry(archive, name, data):
    # ZipInfo has a fixed timestamp; fixture hashes are independent of wall-clock time.
    archive.writestr(zipfile.ZipInfo(name), data, compress_type=zipfile.ZIP_DEFLATED)

def fixtures(folder):
    for i in range(a.jars):
        with zipfile.ZipFile(folder / f"{i}.jar", "w") as z:
            entry(z, f"dummy/{i}", b"x")
            for case, location in [("same", a.jars // 2), ("other", a.jars - 1)]:
                if i == location:
                    for k in range(64):
                        value = f"{case}{k}"
                        payload = {"mappings": {"bench/Mixin": {"key": value}}, "data": {}}
                        entry(z, value + ".json", json.dumps(payload, separators=(",", ":")).encode("ascii"))

deps = [artifact(*coords) for coords in [
    ("org.spongepowered", "mixin", "0.8.7"), ("com.google.code.gson", "gson", "2.11.0"),
    ("com.google.guava", "guava", "33.2.1-jre"), ("org.jetbrains", "annotations", "24.1.0"),
    ("net.lenni0451", "Reflect", "1.6.3"), ("org.ow2.asm", "asm", "9.9.1"),
    ("org.ow2.asm", "asm-tree", "9.9.1"),
 ]]
sources = [HERE / "RefmapBench.java", SRC / "util/LazyyyyyEarlyConfigInvoker.java",
           SRC / "resource_provider/IResourceProvider.java", SRC / "resource_provider/ReferenceMapperCreator.java"]
flags = ["-Xms128m", "-Xmx128m", "-Dfile.encoding=UTF-8"]
java, javac = [a.jdk / "bin" / name for name in ("java", "javac")]
modes = ["stock", "off", "on"]
cells = {}
with tempfile.TemporaryDirectory(dir=HERE) as temp:
    tmp = Path(temp)
    cp = os.pathsep.join(map(str, [tmp, *deps]))
    subprocess.run([javac, "--release", "17", "-proc:none", "-cp", cp, "-d", tmp, *sources], check=True)
    fixtures(tmp)
    a.output.mkdir(parents=True, exist_ok=False)
    env = dict(os=platform.platform(), cpu=platform.processor(), logical_cpus=os.cpu_count(),
               java=subprocess.check_output([java, "-version"], stderr=subprocess.STDOUT, text=True).strip(),
               flags=flags, jars=a.jars, forks=a.forks, warmups=a.warmups, samples=a.samples, keys_per_case=64,
               fixture_sha256=hashlib.sha256("".join(sha(tmp / f"{i}.jar") for i in range(a.jars)).encode()).hexdigest(),
               sha256={f.name: sha(f) for f in [*deps, *sources, HERE / "run.py"]})
    (a.output / "environment.json").write_text(json.dumps(env, indent=2) + "\n", encoding="utf-8")
    with (a.output / "raw.csv").open("w", newline="") as raw:
        writer = csv.writer(raw)
        writer.writerow(["jar_count", "fork", "mode", "phase", "round", "case", "reads", "elapsed_ns",
                         "owner_lookups", "global_lookups", "parsed_mappers"])
        for fork in range(1, a.forks + 1):
            for n in range(3):
                mode = modes[(fork - 1 + n) % 3]
                print(f"fork {fork}/{a.forks}: {mode}", flush=True)
                output = subprocess.check_output([java, *flags, "-cp", cp,
                    "settingdust.lazyyyyy.faster_mixin.resource_provider.RefmapBench", tmp, str(a.jars),
                    mode, str(a.warmups), str(a.samples), str(fork)], text=True)
                rows = list(csv.reader(io.StringIO(output)))
                if len(rows) != 3 * (a.warmups + a.samples): raise ValueError("Missing rows")
                for row in rows:
                    phase, _, case, count, ns, *_ = row
                    writer.writerow([a.jars, fork, mode, *row])
                    if phase == "sample": cells.setdefault((mode, case, fork), []).append(int(ns) / int(count))
                raw.flush()
with (a.output / "summary.csv").open("w", newline="") as out:
    writer = csv.writer(out)
    writer.writerow(["case", "mode", "median_ns_per_read", "min_fork_median", "max_fork_median"])
    for case in ("same", "other", "absent"):
        for mode in modes:
            vals = [statistics.median(cells[mode, case, f]) for f in range(1, a.forks + 1)]
            writer.writerow([case, mode, *[round(v, 2) for v in [statistics.median(vals), min(vals), max(vals)]]])
