"""Exercise the Forge #66 and #93 fixes in separate JVMs, without launching Minecraft."""
import argparse
import json
import os
import subprocess
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile

from verify_mixin_config import JAVA, dependency


def classpath(*paths):
    return os.pathsep.join(map(str, paths))


def config(path, package, mixin):
    path.write_text(json.dumps({
        "required": True, "compatibilityLevel": "JAVA_17", "package": package, "mixins": [mixin],
    }), encoding="utf-8")


def check_case(work, cp, mode, missing):
    scenario = "missing" if missing else "normal"
    result = subprocess.run([JAVA, "-Xverify:all", "-cp", cp, "JointProbe", scenario],
                            cwd=work, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                            encoding="utf-8", errors="replace")
    if missing and mode in ("stock", "ctor"):
        expected = "InvalidMixinException: @Mixin target sekelsta.horse_colors.entity.AbstractHorseGenetic was not found"
        passed = result.returncode != 0 and expected in result.stdout and "FAILED during PREPARE" in result.stdout
    elif mode in ("stock", "low"):
        expected = "InvalidInjectionException: Found cancellable @Inject targetting a constructor"
        passed = result.returncode != 0 and expected in result.stdout and "fixture/Target" in result.stdout
    else:
        expected = "callback executed once"
        passed = result.returncode == 0 and expected in result.stdout
    if not passed:
        raise AssertionError(f"{mode}/{scenario}: expected {expected}\n{result.stdout}")
    print(f"PASS {mode}/{scenario}: {expected.split(':')[0]}")


def verify(archive, horseman):
    sources = Path(__file__).resolve().with_name("joint")
    with TemporaryDirectory() as tmp, ZipFile(archive) as jar:
        work = Path(tmp)
        mixin = jar.extract("boot/forge/sponge-mixin.jar", work)
        manifest = json.loads(jar.read("lazyyyyy.forge.classtransform.json"))
        names = ["FabricUtilTransformer", "ConstructorCallbackTransformer"]
        for name in names:
            if manifest["transformers"].count(name) != 1:
                raise AssertionError(f"Missing or duplicate Forge transformer: {name}")
        transforms = [manifest["package"] + "." + name for name in names]
        libs = [dependency("org.ow2.asm", name, "9.9.1")
                for name in ("asm", "asm-tree", "asm-commons", "asm-util", "asm-analysis")]
        libs += [dependency("net.lenni0451.classtransform", name, "1.15.1-SNAPSHOT")
                 for name in ("core", "mixinstranslator")]
        libs += [dependency("com.google.guava", "guava", "31.1-jre"),
                 dependency("com.google.code.gson", "gson", "2.11.0")]
        cp = classpath(work, mixin, *libs)
        javac = Path(JAVA).with_name("javac")
        subprocess.run([javac, "-proc:none", "-encoding", "UTF-8", "-cp", cp, "-d", work,
                        *sorted(sources.glob("*.java"))], cwd=work, check=True)
        subprocess.run([JAVA, "-cp", classpath(cp, archive), "Patch", work, *transforms], cwd=work, check=True)

        services = work / "META-INF/services"
        services.mkdir(parents=True)
        for spi in ("IMixinService", "IGlobalPropertyService"):
            (services / ("org.spongepowered.asm.service." + spi)).write_text("OfflineService\n", encoding="ascii")
        config(work / "joint.json", "test", "Hooks")
        if horseman:
            package = "io.github.mortuusars.horseman.forge.mixin"
            hook = "realistic_horse_genetics.creative_taming.AbstractHorseGeneticMixin"
            with ZipFile(horseman) as mod:
                mod.getinfo((package + "." + hook).replace(".", "/") + ".class")
            config(work / "optional.json", package, hook)
            cp = classpath(cp, horseman)
        else:
            config(work / "optional.json", "optional", "Missing")

        for mode, roots in {"stock": [], "low": ["low"], "ctor": ["ctor"], "both": ["low", "ctor"]}.items():
            runtime = classpath(*(work / root for root in roots), cp)
            for missing in (False, True):
                check_case(work, runtime, mode, missing)
            if mode in ("stock", "both"):
                subprocess.run([JAVA, "-Xverify:all", "-cp", runtime, "ConstructorBoundary", mode],
                               cwd=work, check=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("archives", nargs="+", type=Path)
    parser.add_argument("--horseman", type=Path, help="Optional Horseman 1.3.17 Forge JAR")
    args = parser.parse_args()
    for path in args.archives:
        print(f"Testing {path}", flush=True)
        verify(path.resolve(), args.horseman.resolve() if args.horseman else None)
