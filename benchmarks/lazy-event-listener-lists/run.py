"""Isolated Forge ListenerList JVM benchmark. No game or Gradle invocation."""
import argparse
import csv
import hashlib
import os
from pathlib import Path
from statistics import median
import subprocess
from urllib.request import urlopen

HERE = Path(__file__).resolve().parent
WORK = HERE / ".work"
CACHE = Path(os.getenv("GRADLE_USER_HOME", Path.home() / ".gradle")) / "caches/modules-2/files-2.1"
JBR = Path("D:/Applications/Scoop/apps/intellij-jbr25-sdk-jcef/current")
JDK = JBR if JBR.is_dir() else Path(os.environ["JAVA_HOME"])
REV = "bf24e10974eb1686c5d29f014d03e4420c28f43c"
SOURCE = f"https://raw.githubusercontent.com/TauMC/Blacksmith/{REV}/main/src/main/java/org/embeddedt/blacksmith/impl/transformers/"
PIN = {
    "RuntimeTransformer.java": "1e4bff9c8a58f1547d7169054263c28eb3169ce84ce156dce6fcc72be2bfadd2",
    "ListenerListLazyAllocTransformer.java": "c7ed61c32f26c66f79cf5a1a97a511c24612af22bf2fa666939d00e54fcd4765",
}
MODES = ["vanilla", "capacity", "blacksmith"]
HEADER = {
    "matrix": "registered instances slots retained_B construct_B register_B construct_ns register_ns",
    "post": "ns_per_post B_per_post",
    "parallel": "register_ns",
}


def jar(group, name, version):
    path = CACHE / group / name / version
    matches = list(path.glob(f"*/{name}-{version}.jar"))
    if len(matches) != 1:
        raise RuntimeError(f"Expected one cached {name} {version} under {path}, got {matches}")
    return matches[0]


def prepare(modes):
    WORK.mkdir(exist_ok=True)
    bus = jar("net.minecraftforge", "eventbus", "6.2.33")
    deps = [bus, jar("net.jodah", "typetools", "0.6.3"),
            jar("org.apache.logging.log4j", "log4j-api", "2.17.1")]
    deps.extend(jar("org.ow2.asm", name, "9.7.1") for name in ("asm", "asm-tree", "asm-commons"))
    sources = [HERE / "Bench.java", HERE / "Transform.java"]
    if "capacity" in modes:
        libs = HERE.parents[1] / "build/libs/intermediates"
        deps.append(max(libs.glob("*-forge.jar"), key=lambda p: p.stat().st_mtime))
        deps.append(jar("net.lenni0451.classtransform", "core", "1.15.1-SNAPSHOT"))
    for name, digest in PIN.items():
        path = WORK / name
        if not path.exists():
            with urlopen(SOURCE + name, timeout=30) as response:
                data = response.read()
            if hashlib.sha256(data).hexdigest() != digest:
                raise ValueError(f"Unexpected upstream bytes: {name}")
            path.write_bytes(data)
        if hashlib.sha256(path.read_bytes()).hexdigest() != digest:
            raise ValueError(f"Unexpected cached bytes: {name}")
        sources.append(path)
    cp = os.pathsep.join(map(str, deps))
    subprocess.run([JDK / "bin/javac", "--release", "17", "-proc:none", "-cp", cp, "-d", WORK, *sources],
                   cwd=WORK, check=True)
    # Prefer the packaged transformer over stale prototypes left in .work.
    cp += os.pathsep + "."
    subprocess.run([JDK / "bin/java", "-cp", cp, "Transform", bus, *[m for m in modes if m != "vanilla"]],
                   cwd=WORK, check=True)
    return cp


def cases(check):
    for order in ["events", "buses", "mixed"]:
        sizes = [(16, 9, 0), (16, 9, 1), (16, 9, 100)] if check else [
            (552, 688, 0), (552, 688, 1), (552, 688, 10), (552, 688, 100),
            (552, 1, 100), (100, 100, 1), (1000, 1000, 1)]
        for events, buses, density in sizes:
            yield ("matrix", str(events), str(buses), str(density), order)
    for kind in ["empty", "active", "deep-empty", "deep-active", "second-empty", "second-active",
                 "hole", "deep-hole"]:
        yield ("post", kind)
    yield ("parallel",)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="Small correctness cases, no timings or CSV")
    parser.add_argument("--forks", type=int, default=3)
    parser.add_argument("--modes", nargs="+", choices=MODES, default=MODES)
    parser.add_argument("--groups", nargs="+", choices=HEADER, default=list(HEADER),
                        help="Run only these workload groups and leave other CSV files untouched")
    parser.add_argument("--out", type=Path, default=WORK / "results")
    args = parser.parse_args()
    if args.forks < 1:
        parser.error("--forks must be positive")
    cp = prepare(args.modes)
    rows = {}
    if not args.check:
        args.out.mkdir(parents=True, exist_ok=True)
        for group, fields in HEADER.items():
            if group not in args.groups:
                continue
            for suffix in ["raw", "median"]:
                with (args.out / f"{group}-{suffix}.csv").open("w", newline="") as f:
                    csv.writer(f).writerow(["mode", "case", "forks" if suffix == "median" else "fork", *fields.split()])
    for fork in range(1 if args.check else args.forks):
        for case in cases(args.check):
            if case[0] not in args.groups:
                continue
            offset = fork % len(args.modes)
            for mode in args.modes[offset:] + args.modes[:offset]:
                path = cp if mode == "vanilla" else mode + os.pathsep + cp
                cmd = [JDK / "bin/java", "-Xms256m", "-Xmx2g", "-XX:+UseG1GC", "-cp", path,
                       "Bench", str(args.check), mode, *case]
                run = subprocess.run(cmd, capture_output=True, text=True, cwd=WORK, timeout=120)
                if run.returncode:
                    raise RuntimeError(f"{mode} {case}: {run.stdout} {run.stderr}")
                if args.check:
                    continue
                group = case[0]
                key = (group, mode, "-".join(case[1:]) or "4x512x128")
                values = list(map(float, run.stdout.strip().splitlines()[-1].split(",")))
                if len(values) != len(HEADER[group].split()):
                    raise ValueError(run.stdout)
                rows.setdefault(key, []).append(values)
                with (args.out / f"{group}-raw.csv").open("a", newline="") as f:
                    csv.writer(f).writerow([*key[1:], fork + 1, *values])
            print(f"OK {fork + 1} {case}", flush=True)
    for (group, mode, case), runs in rows.items():
        with (args.out / f"{group}-median.csv").open("a", newline="") as f:
            csv.writer(f).writerow([mode, case, len(runs), *map(median, zip(*runs))])


if __name__ == "__main__":
    main()
