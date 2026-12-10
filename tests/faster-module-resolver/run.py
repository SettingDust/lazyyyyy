"""Benchmark one JDK and its own transformed java.base; never invokes Gradle."""
import argparse, csv, hashlib, json, os, platform, subprocess, tempfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
p = argparse.ArgumentParser(description=__doc__)
p.add_argument("--jdk", type=Path, required=True)
p.add_argument("--cache", type=Path, required=True, help="Gradle modules-2/files-2.1 directory")
p.add_argument("--output", type=Path, required=True, help="New directory for raw results")
p.add_argument("--sizes", nargs="+", type=int, default=[32, 100, 200])
p.add_argument("--forks", type=int, default=3)
p.add_argument("--warmups", type=int, default=3)
p.add_argument("--samples", type=int, default=3)
a = p.parse_args()
if min(*a.sizes, a.forks, a.samples, a.warmups) < 1: p.error("counts must be positive")
java, javac = [a.jdk / "bin" / name for name in ("java", "javac")]
classes = ROOT / "build/classes/java/forgeBootstrap"
transformer = classes / "settingdust/lazyyyyy/faster_module_resolver/transformer/ResolverTransformer.class"
def artifact(group, name, version):
    matches = list((a.cache / group / name / version).glob(f"*/{name}-{version}.jar"))
    if len(matches) != 1: raise RuntimeError(f"Expected one {group}:{name}:{version}, got {matches}")
    return matches[0]

jars = [artifact("net.lenni0451.classtransform", "core", "1.15.1-SNAPSHOT"),
        artifact("net.lenni0451", "Reflect", "1.6.3")]
jars.extend(artifact("org.ow2.asm", name, "9.9.1") for name in
            ["asm", "asm-tree", "asm-commons", "asm-util", "asm-analysis"])
def sha(path): return hashlib.sha256(path.read_bytes()).hexdigest()
def run(*args): return subprocess.check_output(args, text=True)
flags = ["-Xshare:off", "-Xms256m", "-Xmx256m"]
a.output.mkdir(parents=True, exist_ok=False)
with tempfile.TemporaryDirectory() as tmp:
    cp = os.pathsep.join(map(str, [tmp, classes, *jars]))
    patch = Path(tmp) / "patch"
    run(javac, "-proc:none", "-cp", cp, "-d", tmp, HERE / "Generate.java", HERE / "ResolverBench.java")
    run(java, "-cp", cp, "Generate", patch)
    meta = dict(jdk=(a.jdk / "release").read_text(), flags=flags, os=platform.platform(),
                processor=platform.processor(), sizes=a.sizes, forks=a.forks, warmups=a.warmups, samples=a.samples,
                hashes={f.name:sha(f) for f in [*jars, transformer, patch / "java/lang/module/Resolver.class",
                       HERE / "Generate.java", HERE / "ResolverBench.java", HERE / "run.py"]})
    (a.output / "environment.json").write_text(json.dumps(meta, indent=2))
    with (a.output / "raw.csv").open("w", newline="") as raw:
        writer = csv.writer(raw)
        writer.writerow(["automatic_modules", "fork", "variant", "phase", "iteration", "ns", "read_edges"])
        for size in a.sizes:
            for fork in range(1, a.forks + 1):
                variants = ["stock", "patch"] if fork % 2 else ["patch", "stock"]
                for variant in variants:
                    options = ["--patch-module", f"java.base={patch}"] if variant == "patch" else []
                    output = run(java, *flags, *options, "-cp", tmp, "ResolverBench", str(size),
                                 str(a.warmups), str(a.samples))
                    for row in csv.reader(output.splitlines()):
                        writer.writerow([size, fork, variant, *row])
                    raw.flush()
